import { useEffect, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { bookTestDrive, fetchSlots } from '../api/requests.js'
import CarSummary from '../components/CarSummary.jsx'
import DatePicker from '../components/DatePicker.jsx'
import Loading from '../components/Loading.jsx'
import Notice from '../components/Notice.jsx'
import { useCar } from '../components/useCar.js'
import { toDateInput } from '../utils/format.js'

const HORIZON_DAYS = 30

/** Test-drive booking (FR-9): pick a date, then one of the free hourly slots. */
export default function TestDrivePage() {
  const { id } = useParams()
  const { car, error: loadError } = useCar(id)
  const navigate = useNavigate()
  const [bounds] = useState(() => {
    const max = new Date()
    max.setDate(max.getDate() + HORIZON_DAYS)
    return { min: toDateInput(new Date()), max: toDateInput(max) }
  })

  const [date, setDate] = useState(bounds.min)
  const [slots, setSlots] = useState([])
  const [slotsLoading, setSlotsLoading] = useState(true)
  const [selected, setSelected] = useState('')
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  useEffect(() => {
    let active = true
    setSelected('')
    setSlotsLoading(true)
    setError('')
    fetchSlots(id, date)
      .then((result) => active && setSlots(result))
      .catch((err) => {
        if (!active) return
        setSlots([])
        setError(err.fieldErrors?.date || err.message)
      })
      .finally(() => active && setSlotsLoading(false))
    return () => {
      active = false
    }
  }, [id, date])

  const handleSubmit = async (event) => {
    event.preventDefault()
    if (!selected) return
    setBusy(true)
    setError('')
    try {
      await bookTestDrive({ carId: Number(id), scheduledAt: selected })
      navigate('/profile', { state: { flash: 'Запис на тест-драйв надіслано. Очікуйте підтвердження менеджера' } })
    } catch (err) {
      setError(err.fieldErrors?.scheduledAt || err.message)
      setBusy(false)
      fetchSlots(id, date).then(setSlots).catch(() => {}) // the slot may have just been taken
      setSelected('')
    }
  }

  if (loadError) return <main className="page page--narrow"><div className="page-head" /><Notice>{loadError}</Notice></main>
  if (!car) return <main className="page page--narrow"><div className="page-head" /><Loading /></main>

  return (
    <main className="page page--narrow">
      <header className="page-head">
        <h1 className="page-title">Запис на тест-драйв</h1>
      </header>
      <CarSummary car={car} />
      <Notice>{error}</Notice>
      <form className="card form" onSubmit={handleSubmit}>
        <div className="field">
          <span className="field__label" id="test-drive-date">Дата</span>
          <DatePicker labelId="test-drive-date" value={date} min={bounds.min} max={bounds.max} onChange={setDate} />
        </div>
        <div>
          <span className="field__label">Вільний час</span>
          {slotsLoading ? (
            <Loading />
          ) : (
            <div className="slots">
              {slots.map((slot) => (
                <button
                  type="button"
                  key={slot.startsAt}
                  className={`slot${selected === slot.startsAt ? ' slot--selected' : ''}`}
                  disabled={!slot.available}
                  aria-pressed={selected === slot.startsAt}
                  onClick={() => setSelected(slot.startsAt)}
                >
                  {slot.startsAt.slice(11, 16)}
                </button>
              ))}
              {slots.length > 0 && !slots.some((slot) => slot.available) && (
                <p className="muted">На цю дату вільного часу немає</p>
              )}
            </div>
          )}
        </div>
        <div className="actions">
          <button type="submit" className="btn btn--primary" disabled={!selected || busy}>
            {busy ? 'Надсилання…' : 'Підтвердити'}
          </button>
          <Link to={`/cars/${id}`} className="btn">
            Скасувати
          </Link>
        </div>
      </form>
    </main>
  )
}
