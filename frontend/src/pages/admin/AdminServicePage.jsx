import { fetchServiceRequests, updateServiceRequest } from '../../api/requests.js'
import AdminRequests from '../../components/AdminRequests.jsx'
import { useAuth } from '../../context/AuthContext.jsx'
import { formatDateTime, fullName } from '../../utils/format.js'
import { SERVICE_STATUSES } from '../../utils/labels.js'

const fetchPage = (status, page) => fetchServiceRequests({ status, page, size: 20 })
const carName = (s) => `${s.carBrand} ${s.carModel} (${s.carYear})`

const TABS = [
  { value: 'NEW', label: 'Нові' },
  { value: 'IN_PROGRESS', label: 'В роботі' },
  { value: 'DONE', label: 'Виконані' },
  { value: 'REJECTED', label: 'Відхилені' },
]
const STAGES = ['NEW', 'IN_PROGRESS', 'DONE']

const COLUMNS = [
  {
    title: 'Автомобіль',
    render: (s) => (
      <>
        {carName(s)}
        {s.vin && <span className="cell-sub">VIN {s.vin}</span>}
      </>
    ),
  },
  {
    title: 'Клієнт',
    render: (s) => (
      <>
        {fullName(s.client)}
        <span className="cell-sub">{s.client.email}</span>
      </>
    ),
  },
  { title: 'Бажаний час', render: (s) => formatDateTime(s.preferredAt) },
  { title: 'Створено', render: (s) => formatDateTime(s.createdAt) },
]

const summary = (s) => ({ title: carName(s) })
const details = (s) => [
  ['Проблема', s.problemDescription],
  ['Клієнт', `${fullName(s.client)}, ${s.client.email}`],
  ['VIN', s.vin],
  ['Бажаний час', formatDateTime(s.preferredAt)],
  ['Відповідальний', s.assignee && fullName(s.assignee)],
]
const searchText = (s) => `${fullName(s.client)} ${s.client.email} ${s.carBrand} ${s.carModel} ${s.vin || ''}`

/** Service requests (FR-16): assign a responsible manager, take in work, finish or reject. */
export default function AdminServicePage() {
  const { user } = useAuth()

  const actionsFor = (request) => {
    const patch = (label, data, danger) => ({
      label,
      danger,
      run: () => updateServiceRequest(request.id, data),
    })
    if (request.status !== 'NEW' && request.status !== 'IN_PROGRESS') return []
    const actions = []
    if (request.assignee?.id !== user.id) actions.push(patch('Призначити мене', { assigneeId: user.id }))
    if (request.status === 'NEW') actions.push(patch('Взяти в роботу', { status: 'IN_PROGRESS' }))
    if (request.status === 'IN_PROGRESS') actions.push(patch('Виконано', { status: 'DONE' }))
    actions.push(patch('Відхилити', { status: 'REJECTED' }, true))
    return actions
  }

  return (
    <AdminRequests
      title="Заявки на обслуговування"
      fetchPage={fetchPage}
      labels={SERVICE_STATUSES}
      tabs={TABS}
      countsKey="serviceRequestsByStatus"
      stages={STAGES}
      columns={COLUMNS}
      summary={summary}
      details={details}
      searchText={searchText}
      actionsFor={actionsFor}
    />
  )
}
