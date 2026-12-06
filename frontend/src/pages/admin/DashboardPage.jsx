import { useCallback, useEffect, useRef, useState } from 'react'
import { Link } from 'react-router-dom'
import {
  changePurchaseStatus,
  changeTestDriveStatus,
  fetchPurchases,
  fetchServiceRequests,
  fetchStatistics,
  fetchTestDrives,
  updateServiceRequest,
} from '../../api/requests.js'
import { PlusIcon, SearchIcon } from '../../components/Icons.jsx'
import Notice from '../../components/Notice.jsx'
import { KpiSkeletons, TableSkeleton } from '../../components/Skeleton.jsx'
import StatusBadge from '../../components/StatusBadge.jsx'
import { formatDateTime, fullName } from '../../utils/format.js'
import { PURCHASE_STATUSES, SERVICE_STATUSES, TEST_DRIVE_STATUSES } from '../../utils/labels.js'
import { useCountUp } from '../../utils/motion.js'
import { useToast } from '../../context/ToastContext.jsx'

const QUEUE_SIZE = 5
/** A handled row stays highlighted this long before the queue reloads (matches .row-flash). */
const FLASH_MS = 800
// Weekday and date are formatted apart: combined, some browsers put the weekday in the
// accusative («середу») and CSS capitalisation would also capitalise the month.
const weekdayFormat = new Intl.DateTimeFormat('uk-UA', { weekday: 'long' })
const dayFormat = new Intl.DateTimeFormat('uk-UA', { day: 'numeric', month: 'long' })
const todayLabel = (date) => {
  const weekday = weekdayFormat.format(date)
  return `${weekday.charAt(0).toUpperCase()}${weekday.slice(1)}, ${dayFormat.format(date)}`
}

/** Waiting requests of all three kinds, as uniform rows for the «Потребує дії» list. */
async function loadQueue() {
  const [purchases, testDrives, services] = await Promise.all([
    fetchPurchases({ status: 'NEW', page: 0, size: QUEUE_SIZE }),
    fetchTestDrives({ status: 'PENDING', page: 0, size: QUEUE_SIZE }),
    fetchServiceRequests({ status: 'NEW', page: 0, size: QUEUE_SIZE }),
  ])
  const rows = [
    ...purchases.content.map((p) => ({
      key: `p${p.id}`,
      kind: 'Купівля',
      status: p.status,
      labels: PURCHASE_STATUSES,
      title: `${p.car.brand} ${p.car.model} (${p.car.year})`,
      client: fullName(p.client),
      when: p.createdAt,
      action: 'Взяти в роботу',
      done: `заявку №${p.id} взято в роботу`,
      run: () => changePurchaseStatus(p.id, 'IN_PROGRESS'),
      to: '/admin/purchases',
    })),
    ...testDrives.content.map((t) => ({
      key: `t${t.id}`,
      kind: 'Тест-драйв',
      status: t.status,
      labels: TEST_DRIVE_STATUSES,
      title: `${t.car.brand} ${t.car.model} · ${formatDateTime(t.scheduledAt)}`,
      client: fullName(t.client),
      when: t.createdAt,
      action: 'Підтвердити',
      done: `запис №${t.id} підтверджено`,
      run: () => changeTestDriveStatus(t.id, 'CONFIRMED'),
      to: '/admin/test-drives',
    })),
    ...services.content.map((s) => ({
      key: `s${s.id}`,
      kind: 'Сервіс',
      status: s.status,
      labels: SERVICE_STATUSES,
      title: `${s.carBrand} ${s.carModel}: ${s.problemDescription}`,
      client: fullName(s.client),
      when: s.createdAt,
      action: 'Взяти в роботу',
      done: `заявку №${s.id} взято в роботу`,
      run: () => updateServiceRequest(s.id, { status: 'IN_PROGRESS' }),
      to: '/admin/service',
    })),
  ]
  return rows.sort((a, b) => String(b.when).localeCompare(String(a.when)))
}

/** A number that counts up to its value. */
function CountUp({ value }) {
  return useCountUp(value)
}

function Kpi({ label, value, children }) {
  return (
    <section className="kpi">
      <p className="kpi__label">{label}</p>
      <p className="kpi__value">{value}</p>
      {children}
    </section>
  )
}

/** Manager overview (FR-18): KPI tiles and the queue of requests waiting for a decision. */
export default function DashboardPage() {
  const [stats, setStats] = useState(null)
  const [queue, setQueue] = useState(null)
  const [error, setError] = useState('')
  const [busyKey, setBusyKey] = useState(null)
  const [query, setQuery] = useState('')
  const [today] = useState(() => todayLabel(new Date()))
  const [flashKey, setFlashKey] = useState(null)
  const flashTimer = useRef(null)
  const toast = useToast()

  useEffect(() => () => clearTimeout(flashTimer.current), [])

  const reload = useCallback(() => {
    fetchStatistics().then(setStats).catch((err) => setError(err.message))
    loadQueue().then(setQueue).catch((err) => setError(err.message))
  }, [])

  useEffect(() => {
    reload()
  }, [reload])

  const perform = async (row) => {
    setBusyKey(row.key)
    setError('')
    try {
      await row.run()
      toast.show(`${row.kind}: ${row.done}`)
      // Highlight the handled row for a moment, then reload the queue (it drops out of it).
      setFlashKey(row.key)
      clearTimeout(flashTimer.current)
      flashTimer.current = setTimeout(() => {
        setFlashKey(null)
        setBusyKey(null)
        reload()
      }, FLASH_MS)
    } catch (err) {
      setError(err.message)
      setBusyKey(null)
      reload()
    }
  }

  const needle = query.trim().toLowerCase()
  const rows = (queue || []).filter(
    (row) => !needle || `${row.title} ${row.client} ${row.kind}`.toLowerCase().includes(needle),
  )

  const cars = stats?.carsByStatus || {}
  const newRequests = stats
    ? {
        purchases: stats.purchasesByStatus.NEW || 0,
        testDrives: stats.testDrivesByStatus.PENDING || 0,
        service: stats.serviceRequestsByStatus.NEW || 0,
      }
    : null
  const share = (n) => (stats?.totalCars ? `${(n / stats.totalCars) * 100}%` : '0%')

  return (
    <main className="admin-page">
      <header className="admin-head">
        <div>
          <p className="eyebrow admin-head__date">{today}</p>
          <h1 className="admin-head__title">Огляд</h1>
        </div>
        <div className="admin-head__tools">
          <label className="search">
            <SearchIcon />
            <span className="visually-hidden">Пошук у заявках, що потребують дії</span>
            <input
              type="search"
              placeholder="Пошук у заявках"
              value={query}
              onChange={(event) => setQuery(event.target.value)}
            />
          </label>
          <Link to="/admin/cars" className="btn btn--primary">
            <PlusIcon />
            Додати авто
          </Link>
        </div>
      </header>

      <Notice>{error}</Notice>
      {!stats && !error && <KpiSkeletons />}

      {stats && (
        <div className="kpis">
          <Kpi
            label="Нові заявки"
            value={<CountUp value={newRequests.purchases + newRequests.testDrives + newRequests.service} />}
          >
            <p className="kpi__note">
              купівля {newRequests.purchases} · тест-драйв {newRequests.testDrives} · сервіс {newRequests.service}
            </p>
          </Kpi>
          <Kpi
            label="В наявності"
            value={
              <>
                <CountUp value={cars.AVAILABLE || 0} />
                <span className="kpi__of"> / {stats.totalCars}</span>
              </>
            }
          >
            <div className="meter" aria-label={`В наявності ${cars.AVAILABLE || 0}, зарезервовано ${cars.RESERVED || 0}`}>
              <div className="meter__fill">
                <span className="meter__part meter__part--green" style={{ width: share(cars.AVAILABLE || 0) }} />
                <span className="meter__part meter__part--amber" style={{ width: share(cars.RESERVED || 0) }} />
              </div>
            </div>
          </Kpi>
          <Kpi label="Зарезервовано" value={<CountUp value={cars.RESERVED || 0} />}>
            <p className="kpi__note">чекають на завершення продажу</p>
          </Kpi>
          <Kpi
            label="Продано · клієнтів"
            value={
              <>
                <CountUp value={stats.soldCars} /> · <CountUp value={stats.users} />
              </>
            }
          >
            <p className="kpi__note">за весь час роботи</p>
          </Kpi>
        </div>
      )}

      <section className="panel">
        <header className="panel__head">
          <h2>Потребує дії</h2>
          {queue && <span className="muted">{rows.length}</span>}
        </header>
        {!queue && !error && <TableSkeleton rows={4} cols={4} />}
        {queue && rows.length === 0 && (
          <p className="panel__empty muted">{needle ? 'Нічого не знайдено' : 'Нових заявок немає'}</p>
        )}
        {rows.length > 0 && (
          <ul className="queue">
            {rows.map((row) => (
              <li key={row.key} className={`queue__row${flashKey === row.key ? ' row-flash' : ''}`}>
                <div className="queue__badges">
                  <StatusBadge status={row.status} labels={row.labels} />
                  <span className="badge badge--outline">{row.kind}</span>
                </div>
                <div className="queue__info">
                  <strong className="queue__title">{row.title}</strong>
                  <span className="muted">{row.client}</span>
                </div>
                <div className="queue__actions">
                  <button
                    type="button"
                    className="btn btn--small btn--primary"
                    disabled={busyKey === row.key}
                    onClick={() => perform(row)}
                  >
                    {row.action}
                  </button>
                  <Link to={row.to} className="queue__link">
                    Усі заявки →
                  </Link>
                </div>
              </li>
            ))}
          </ul>
        )}
      </section>
    </main>
  )
}
