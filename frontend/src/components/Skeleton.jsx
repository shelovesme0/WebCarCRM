/** Grey placeholder blocks with a shimmer, shaped like the content that is loading. */

/** One shimmering block; size it with className or style. */
export function Skeleton({ className = '', style }) {
  return <span className={`skeleton ${className}`.trim()} style={style} aria-hidden="true" />
}

function Busy({ label = 'Завантаження…' }) {
  return <span className="visually-hidden">{label}</span>
}

/** Placeholders shaped like catalogue car cards; rendered as grid items. */
export function CardSkeletons({ count = 6 }) {
  return Array.from({ length: count }, (_, i) => (
    <div key={i} className="car-card car-card--skeleton" role={i === 0 ? 'status' : undefined}>
      {i === 0 && <Busy label="Завантаження автомобілів…" />}
      <Skeleton className="car-card__photo" />
      <div className="car-card__body">
        <div className="car-card__head">
          <Skeleton className="sk-line" style={{ width: '55%' }} />
          <Skeleton className="sk-line" style={{ width: '22%' }} />
        </div>
        <div className="chips">
          {[38, 52, 44, 48].map((w) => (
            <Skeleton key={w} className="sk-chip" style={{ width: w }} />
          ))}
        </div>
      </div>
    </div>
  ))
}

/** Placeholder table: a header row and {@code rows} rows of {@code cols} cells. */
export function TableSkeleton({ rows = 5, cols = 5 }) {
  return (
    <div className="table-wrap" role="status">
      <Busy />
      <table className="table table--skeleton" aria-hidden="true">
        <thead>
          <tr>
            {Array.from({ length: cols }, (_, c) => (
              <th key={c}>
                <Skeleton className="sk-line sk-line--sm" style={{ width: c === 0 ? 20 : 64 }} />
              </th>
            ))}
          </tr>
        </thead>
        <tbody>
          {Array.from({ length: rows }, (_, r) => (
            <tr key={r}>
              {Array.from({ length: cols }, (_, c) => (
                <td key={c}>
                  <Skeleton className="sk-line" style={{ width: c === 0 ? 24 : `${60 + ((r + c) % 3) * 12}%` }} />
                </td>
              ))}
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}

/** Four placeholders shaped like the overview KPI tiles. */
export function KpiSkeletons() {
  return (
    <div className="kpis" role="status">
      <Busy />
      {Array.from({ length: 4 }, (_, i) => (
        <div key={i} className="kpi" aria-hidden="true">
          <Skeleton className="sk-line sk-line--sm" style={{ width: '45%' }} />
          <Skeleton className="sk-number" />
          <Skeleton className="sk-line sk-line--sm" style={{ width: '70%' }} />
        </div>
      ))}
    </div>
  )
}

/** Generic placeholder: a few text lines. */
export function LinesSkeleton({ lines = 3 }) {
  return (
    <div className="sk-lines" role="status">
      <Busy />
      {Array.from({ length: lines }, (_, i) => (
        <Skeleton key={i} className="sk-line" style={{ width: `${90 - i * 18}%` }} />
      ))}
    </div>
  )
}
