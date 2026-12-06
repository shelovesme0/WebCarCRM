import { useCallback, useState } from 'react'
import { useLocation } from 'react-router-dom'
import { updateProfile } from '../api/auth.js'
import { fetchMyPurchases, fetchMyServiceRequests, fetchMyTestDrives } from '../api/requests.js'
import Field from '../components/Field.jsx'
import Loading from '../components/Loading.jsx'
import Notice from '../components/Notice.jsx'
import StatusBadge from '../components/StatusBadge.jsx'
import { useAuth } from '../context/AuthContext.jsx'
import { formatDateTime, formatPrice } from '../utils/format.js'
import { PAYMENT_METHODS, PURCHASE_STATUSES, SERVICE_STATUSES, TEST_DRIVE_STATUSES } from '../utils/labels.js'
import { useForm } from '../utils/useForm.js'
import { optionalPhone, required } from '../utils/validators.js'
import { usePagedList } from '../utils/usePagedList.js'

const RULES = {
  firstName: required('Вкажіть ім’я'),
  lastName: required('Вкажіть прізвище'),
  phone: optionalPhone,
}

function ProfileForm() {
  const { user, setUser } = useAuth()
  const form = useForm(
    { firstName: user.firstName, lastName: user.lastName, phone: user.phone || '' },
    RULES,
  )
  const [message, setMessage] = useState('')
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  const handleSubmit = async (event) => {
    event.preventDefault()
    form.touchAll()
    if (!form.valid) return
    setBusy(true)
    setMessage('')
    setError('')
    try {
      const { firstName, lastName, phone } = form.values
      setUser(await updateProfile({ firstName: firstName.trim(), lastName: lastName.trim(), phone: phone.trim() }))
      setMessage('Дані збережено')
    } catch (err) {
      form.setServerErrors(err.fieldErrors)
      setError(err.message)
    } finally {
      setBusy(false)
    }
  }

  return (
    <form className="card form" onSubmit={handleSubmit} noValidate>
      <h2>Особисті дані</h2>
      <Notice type="success">{message}</Notice>
      <Notice>{error}</Notice>
      <Field label="Електронна адреса">
        <input value={user.email} disabled />
      </Field>
      <Field label="Ім’я" error={form.errorOf('firstName')}>
        <input {...form.bind('firstName')} />
      </Field>
      <Field label="Прізвище" error={form.errorOf('lastName')}>
        <input {...form.bind('lastName')} />
      </Field>
      <Field label="Телефон" error={form.errorOf('phone')}>
        <input type="tel" {...form.bind('phone')} />
      </Field>
      <button type="submit" className="btn btn--primary" disabled={busy}>
        Зберегти
      </button>
    </form>
  )
}

/** One history section: title, list rendered by {@code renderItem}, "load more". */
function HistorySection({ title, list, renderItem, empty }) {
  return (
    <section className="card">
      <h2>{title}</h2>
      <Notice>{list.error}</Notice>
      {list.items.length > 0 && <ul className="history">{list.items.map(renderItem)}</ul>}
      {list.loading && <Loading />}
      {!list.loading && !list.error && list.items.length === 0 && <p className="muted">{empty}</p>}
      {!list.loading && !list.last && (
        <button type="button" className="btn" onClick={list.loadMore}>
          Показати ще
        </button>
      )}
    </section>
  )
}

const carName = (car) => (car ? `${car.brand} ${car.model} (${car.year})` : '—')

/** Profile (FR-4): editable personal data and history of the client's requests. */
export default function ProfilePage() {
  const location = useLocation()
  const purchases = usePagedList(useCallback((page) => fetchMyPurchases({ page, size: 10 }), []))
  const testDrives = usePagedList(useCallback((page) => fetchMyTestDrives({ page, size: 10 }), []))
  const services = usePagedList(useCallback((page) => fetchMyServiceRequests({ page, size: 10 }), []))

  return (
    <main className="page">
      <header className="page-head">
        <h1 className="page-title">Профіль</h1>
      </header>
      <Notice type="success">{location.state?.flash}</Notice>
      <div className="profile">
        <ProfileForm />
        <div className="profile__history">
          <HistorySection
            title="Мої заявки на купівлю"
            list={purchases}
            empty="Заявок на купівлю ще немає"
            renderItem={(p) => (
              <li key={p.id}>
                <div>
                  <strong>{carName(p.car)}</strong>
                  <div className="muted">
                    {formatPrice(p.car.price)} · {PAYMENT_METHODS[p.paymentMethod]} · {formatDateTime(p.createdAt)}
                  </div>
                </div>
                <StatusBadge status={p.status} labels={PURCHASE_STATUSES} />
              </li>
            )}
          />
          <HistorySection
            title="Мої тест-драйви"
            list={testDrives}
            empty="Записів на тест-драйв ще немає"
            renderItem={(t) => (
              <li key={t.id}>
                <div>
                  <strong>{carName(t.car)}</strong>
                  <div className="muted">{formatDateTime(t.scheduledAt)}</div>
                </div>
                <StatusBadge status={t.status} labels={TEST_DRIVE_STATUSES} />
              </li>
            )}
          />
          <HistorySection
            title="Мої заявки на обслуговування"
            list={services}
            empty="Заявок на обслуговування ще немає"
            renderItem={(s) => (
              <li key={s.id}>
                <div>
                  <strong>
                    {s.carBrand} {s.carModel} ({s.carYear})
                  </strong>
                  <div className="muted">
                    {s.problemDescription} · {formatDateTime(s.preferredAt)}
                  </div>
                </div>
                <StatusBadge status={s.status} labels={SERVICE_STATUSES} />
              </li>
            )}
          />
        </div>
      </div>
    </main>
  )
}
