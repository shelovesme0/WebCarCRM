import { changeTestDriveStatus, fetchTestDrives } from '../../api/requests.js'
import AdminRequests from '../../components/AdminRequests.jsx'
import { formatDateTime, formatPrice, fullName } from '../../utils/format.js'
import { TEST_DRIVE_STATUSES } from '../../utils/labels.js'

const fetchPage = (status, page) => fetchTestDrives({ status, page, size: 20 })
const carName = (t) => `${t.car.brand} ${t.car.model} (${t.car.year})`

const TABS = [
  { value: 'PENDING', label: 'Очікують' },
  { value: 'CONFIRMED', label: 'Підтверджені' },
  { value: 'REJECTED', label: 'Відхилені' },
  { value: 'CANCELLED', label: 'Скасовані' },
]
const STAGES = ['PENDING', 'CONFIRMED']

const COLUMNS = [
  {
    title: 'Автомобіль',
    render: (t) => (
      <>
        {carName(t)}
        <span className="cell-sub">{formatPrice(t.car.price)}</span>
      </>
    ),
  },
  {
    title: 'Клієнт',
    render: (t) => (
      <>
        {fullName(t.client)}
        <span className="cell-sub">{t.client.email}</span>
      </>
    ),
  },
  { title: 'Час тест-драйву', render: (t) => formatDateTime(t.scheduledAt) },
  { title: 'Створено', render: (t) => formatDateTime(t.createdAt) },
]

const summary = (t) => ({ title: carName(t), price: formatPrice(t.car.price) })
const details = (t) => [
  ['Клієнт', `${fullName(t.client)}, ${t.client.email}`],
  ['Час тест-драйву', formatDateTime(t.scheduledAt)],
  ['Менеджер', t.manager && fullName(t.manager)],
]
const searchText = (t) => `${fullName(t.client)} ${t.client.email} ${t.car.brand} ${t.car.model}`

function actionsFor(testDrive) {
  const to = (label, status, danger) => ({
    label,
    danger,
    run: () => changeTestDriveStatus(testDrive.id, status),
  })
  if (testDrive.status === 'PENDING') return [to('Підтвердити', 'CONFIRMED'), to('Відхилити', 'REJECTED', true)]
  if (testDrive.status === 'CONFIRMED') return [to('Скасувати', 'CANCELLED', true)]
  return []
}

/** Test-drive requests (FR-10). */
export default function AdminTestDrivesPage() {
  return (
    <AdminRequests
      title="Тест-драйви"
      fetchPage={fetchPage}
      labels={TEST_DRIVE_STATUSES}
      tabs={TABS}
      countsKey="testDrivesByStatus"
      stages={STAGES}
      columns={COLUMNS}
      summary={summary}
      details={details}
      searchText={searchText}
      actionsFor={actionsFor}
    />
  )
}
