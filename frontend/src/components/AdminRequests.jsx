import { useCallback, useEffect, useRef, useState } from 'react'
import { fetchStatistics } from '../api/requests.js'
import { useToast } from '../context/ToastContext.jsx'
import { formatDateTime } from '../utils/format.js'
import { usePulse } from '../utils/motion.js'
import { usePagedList } from '../utils/usePagedList.js'
import { SearchIcon } from './Icons.jsx'
import Loading from './Loading.jsx'
import Notice from './Notice.jsx'
import { TableSkeleton } from './Skeleton.jsx'
import StatusBadge from './StatusBadge.jsx'
import TabBar from './TabBar.jsx'

/** How long a row stays highlighted after its status changed (matches .row-flash). */
const FLASH_MS = 800

/** Progress strip: done / current / upcoming steps; a cancelled or rejected request shows no progress. */
function Stages({ stages, labels, status }) {
  const current = stages.indexOf(status)
  return (
    <ol className={`stages${current < 0 ? ' stages--stopped' : ''}`} aria-label="Етапи заявки">
      {stages.map((stage, index) => {
        const state = current < 0 ? 'todo' : index < current ? 'done' : index === current ? 'current' : 'todo'
        return (
          <li key={stage} className={`stages__step stages__step--${state}`} aria-current={state === 'current' ? 'step' : undefined}>
            <span className="stages__bar">
              {state !== 'todo' && <span className="stages__fill" style={{ '--i': index }} />}
            </span>
            {labels[stage]}
          </li>
        )
      })}
    </ol>
  )
}

/**
 * Shared manager screen for one kind of request: status tabs with counts, client-side search,
 * a table with a selectable row and a details panel with the next actions.
 *
 * @param fetchPage    (status, page) => PageResponse
 * @param labels       status code -> Ukrainian name
 * @param tabs         [{value, label}] status tabs after «Усі»
 * @param countsKey    key of the per-status map in the statistics response
 * @param stages       statuses of the normal flow, for the progress strip
 * @param columns      [{title, render(item)}]
 * @param summary      (item) => {title, price}  heading of the details panel
 * @param details      (item) => [[label, value]] rows of the details panel
 * @param searchText   (item) => text the search field matches against
 * @param actionsFor   (item) => [{label, danger, run: () => Promise<updatedItem>}]
 */
export default function AdminRequests({
  title,
  fetchPage,
  labels,
  tabs,
  countsKey,
  stages,
  columns,
  summary,
  details,
  searchText,
  actionsFor,
}) {
  const [status, setStatus] = useState('')
  const [query, setQuery] = useState('')
  const [selectedId, setSelectedId] = useState(null)
  const [actionError, setActionError] = useState('')
  const [busyId, setBusyId] = useState(null)
  const [counts, setCounts] = useState(null)
  const [flashId, setFlashId] = useState(null)
  const list = usePagedList(useCallback((page) => fetchPage(status, page), [fetchPage, status]))
  const toast = useToast()
  const listRef = useRef(null)
  const flashTimer = useRef(null)
  usePulse(listRef, status)

  useEffect(() => () => clearTimeout(flashTimer.current), [])

  const loadCounts = useCallback(() => {
    fetchStatistics()
      .then((stats) => setCounts(stats[countsKey]))
      .catch(() => setCounts(null))
  }, [countsKey])

  useEffect(() => {
    loadCounts()
  }, [loadCounts])

  const needle = query.trim().toLowerCase()
  const items = needle ? list.items.filter((item) => searchText(item).toLowerCase().includes(needle)) : list.items
  const selected = items.find((item) => item.id === selectedId) || items[0] || null

  const perform = async (item, action) => {
    setBusyId(item.id)
    setActionError('')
    try {
      const updated = await action.run()
      list.replace(updated)
      toast.show(
        updated.status === item.status
          ? `Заявку №${updated.id} оновлено`
          : `Заявка №${updated.id}: ${labels[updated.status] || updated.status}`,
      )
      setFlashId(updated.id)
      clearTimeout(flashTimer.current)
      flashTimer.current = setTimeout(() => setFlashId(null), FLASH_MS)
    } catch (err) {
      setActionError(err.message)
      list.reload() // someone else may have changed it: show the actual state
    } finally {
      setBusyId(null)
      loadCounts()
    }
  }

  const total = counts ? Object.values(counts).reduce((sum, n) => sum + n, 0) : null
  const selectRow = (item) => setSelectedId(item.id)
  const onRowKey = (event, item) => {
    if (event.key === 'Enter' || event.key === ' ') {
      event.preventDefault()
      selectRow(item)
    }
  }

  return (
    <main className="admin-page">
      <header className="admin-head">
        <h1 className="admin-head__title">{title}</h1>
      </header>

      <div className="requests-toolbar">
        <TabBar
          className="tabs"
          label="Статус"
          items={[{ value: '', label: 'Усі', count: total }, ...tabs.map((tab) => ({ ...tab, count: counts?.[tab.value] }))]}
          value={status}
          onChange={(value) => {
            setStatus(value)
            setSelectedId(null)
          }}
        />
        <label className="search requests-toolbar__search">
          <SearchIcon />
          <span className="visually-hidden">Пошук за клієнтом або авто</span>
          <input
            type="search"
            placeholder="Клієнт або авто"
            value={query}
            onChange={(event) => setQuery(event.target.value)}
          />
        </label>
      </div>

      <Notice>{list.error || actionError}</Notice>

      <div className="requests">
        <div ref={listRef} className="requests__list">
          {items.length > 0 && (
            <div className="table-wrap">
              <table className="table table--select">
                <thead>
                  <tr>
                    <th>№</th>
                    {columns.map((column) => (
                      <th key={column.title}>{column.title}</th>
                    ))}
                    <th>Статус</th>
                  </tr>
                </thead>
                <tbody>
                  {items.map((item) => (
                    <tr
                      key={item.id}
                      className={flashId === item.id ? 'row-flash' : undefined}
                      tabIndex={0}
                      aria-current={selected?.id === item.id ? 'true' : undefined}
                      onClick={() => selectRow(item)}
                      onKeyDown={(event) => onRowKey(event, item)}
                    >
                      <td data-label="№" className="num">
                        {item.id}
                      </td>
                      {columns.map((column) => (
                        <td key={column.title} data-label={column.title}>
                          {column.render(item)}
                        </td>
                      ))}
                      <td data-label="Статус">
                        <StatusBadge status={item.status} labels={labels} />
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
          {list.loading && items.length === 0 && !needle && <TableSkeleton rows={6} cols={columns.length + 2} />}
          {list.loading && items.length > 0 && <Loading lines={2} />}
          {(!list.loading || needle) && !list.error && items.length === 0 && (
            <div className="empty">{needle ? 'Нічого не знайдено' : 'Заявок немає'}</div>
          )}
          {!list.loading && !list.last && (
            <button type="button" className="btn list-more" onClick={list.loadMore}>
              Показати ще
            </button>
          )}
        </div>

        {selected && (
          <aside key={selected.id} className="request-panel fade-swap" aria-label="Деталі заявки">
            <p className="muted">
              Заявка №{selected.id} · {formatDateTime(selected.createdAt)}
            </p>
            <div className="request-panel__head">
              <h2>{summary(selected).title}</h2>
              {summary(selected).price && <p className="request-panel__price">{summary(selected).price}</p>}
            </div>
            <Stages stages={stages} labels={labels} status={selected.status} />
            {!stages.includes(selected.status) && (
              <StatusBadge status={selected.status} labels={labels} />
            )}
            <dl className="request-panel__details">
              {details(selected).map(([label, value]) => (
                <div key={label}>
                  <dt>{label}</dt>
                  <dd>{value || '—'}</dd>
                </div>
              ))}
            </dl>
            {actionsFor(selected).length > 0 && (
              <div className="request-panel__actions">
                {actionsFor(selected).map((action) => (
                  <button
                    type="button"
                    key={action.label}
                    className={`btn ${action.danger ? 'btn--danger' : 'btn--primary'}`}
                    disabled={busyId === selected.id}
                    onClick={() => perform(selected, action)}
                  >
                    {action.label}
                  </button>
                ))}
              </div>
            )}
          </aside>
        )}
      </div>
    </main>
  )
}
