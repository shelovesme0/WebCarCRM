const TONES = {
  NEW: 'blue',
  PENDING: 'amber',
  IN_PROGRESS: 'amber',
  RESERVED: 'amber',
  AVAILABLE: 'green',
  CONFIRMED: 'green',
  COMPLETED: 'green',
  DONE: 'green',
  SOLD: 'gray',
  CANCELLED: 'gray',
  REJECTED: 'gray',
}

/** Status label tinted by its tone. {@code labels} maps status codes to Ukrainian text. */
export default function StatusBadge({ status, labels }) {
  return <span className={`badge badge--${TONES[status] || 'gray'}`}>{labels[status] || status}</span>
}
