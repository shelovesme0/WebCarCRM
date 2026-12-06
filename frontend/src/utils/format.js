const priceFormat = new Intl.NumberFormat('uk-UA', { maximumFractionDigits: 0 })
const dateTimeFormat = new Intl.DateTimeFormat('uk-UA', { dateStyle: 'short', timeStyle: 'short' })

/** Prices are stored in US dollars. */
export const formatPrice = (value) => `${priceFormat.format(value)} $`
export const formatMileage = (value) => `${priceFormat.format(value)} км`
export const formatDateTime = (value) => (value ? dateTimeFormat.format(new Date(value)) : '—')
export const fullName = (person) => (person ? `${person.firstName} ${person.lastName}` : '—')

/** Local date as yyyy-MM-dd (what <input type="date"> and the API use). */
export function toDateInput(date) {
  const pad = (n) => String(n).padStart(2, '0')
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}`
}

/** Local date-time as yyyy-MM-ddTHH:mm (for <input type="datetime-local">). */
export function toDateTimeInput(date) {
  return `${toDateInput(date)}T${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}`
}

/** Ukrainian plural form: pluralize(5, ['автомобіль', 'автомобілі', 'автомобілів']). */
export function pluralize(count, [one, few, many]) {
  const mod10 = count % 10
  const mod100 = count % 100
  if (mod10 === 1 && mod100 !== 11) return one
  if (mod10 >= 2 && mod10 <= 4 && (mod100 < 12 || mod100 > 14)) return few
  return many
}
