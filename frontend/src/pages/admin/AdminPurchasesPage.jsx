import { changePurchaseStatus, fetchPurchases } from '../../api/requests.js'
import AdminRequests from '../../components/AdminRequests.jsx'
import { formatDateTime, formatPrice, fullName } from '../../utils/format.js'
import { PAYMENT_METHODS, PURCHASE_STATUSES } from '../../utils/labels.js'

const fetchPage = (status, page) => fetchPurchases({ status, page, size: 20 })
const carName = (p) => `${p.car.brand} ${p.car.model} (${p.car.year})`

const TABS = [
  { value: 'NEW', label: 'Нові' },
  { value: 'IN_PROGRESS', label: 'В роботі' },
  { value: 'COMPLETED', label: 'Завершені' },
  { value: 'CANCELLED', label: 'Скасовані' },
]
const STAGES = ['NEW', 'IN_PROGRESS', 'COMPLETED']

const COLUMNS = [
  {
    title: 'Автомобіль',
    render: (p) => (
      <>
        {carName(p)}
        <span className="cell-sub">{formatPrice(p.car.price)}</span>
      </>
    ),
  },
  {
    title: 'Клієнт',
    render: (p) => (
      <>
        {fullName(p.client)}
        <span className="cell-sub">{p.client.email}</span>
      </>
    ),
  },
  { title: 'Оплата', render: (p) => PAYMENT_METHODS[p.paymentMethod] },
  { title: 'Створено', render: (p) => formatDateTime(p.createdAt) },
]

const summary = (p) => ({ title: carName(p), price: formatPrice(p.car.price) })
const details = (p) => [
  ['Клієнт', `${fullName(p.client)}, ${p.client.email}`],
  ['Телефон', p.contactPhone],
  ['Оплата', PAYMENT_METHODS[p.paymentMethod]],
  ['Менеджер', p.manager && fullName(p.manager)],
]
const searchText = (p) => `${fullName(p.client)} ${p.client.email} ${p.car.brand} ${p.car.model}`

function actionsFor(purchase) {
  const to = (label, status, danger) => ({
    label,
    danger,
    run: () => changePurchaseStatus(purchase.id, status),
  })
  if (purchase.status === 'NEW') return [to('Взяти в роботу', 'IN_PROGRESS'), to('Скасувати', 'CANCELLED', true)]
  if (purchase.status === 'IN_PROGRESS') return [to('Завершити продаж', 'COMPLETED'), to('Скасувати', 'CANCELLED', true)]
  return []
}

/** Purchase requests (FR-13). */
export default function AdminPurchasesPage() {
  return (
    <AdminRequests
      title="Заявки на купівлю"
      fetchPage={fetchPage}
      labels={PURCHASE_STATUSES}
      tabs={TABS}
      countsKey="purchasesByStatus"
      stages={STAGES}
      columns={COLUMNS}
      summary={summary}
      details={details}
      searchText={searchText}
      actionsFor={actionsFor}
    />
  )
}
