import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { createServiceRequest } from '../api/requests.js'
import DatePicker from '../components/DatePicker.jsx'
import Field from '../components/Field.jsx'
import Notice from '../components/Notice.jsx'
import { toDateInput } from '../utils/format.js'
import { useForm } from '../utils/useForm.js'
import { required } from '../utils/validators.js'

const MAX_YEAR = new Date().getFullYear()

const RULES = {
  carBrand: required('Вкажіть марку'),
  carModel: required('Вкажіть модель'),
  carYear: (value) => {
    const year = Number(value)
    return Number.isInteger(year) && year >= 1950 && year <= MAX_YEAR ? '' : `Рік випуску: від 1950 до ${MAX_YEAR}`
  },
  vin: (value) =>
    !value || /^[A-HJ-NPR-Za-hj-npr-z0-9]{17}$/.test(value)
      ? ''
      : 'VIN має містити 17 латинських літер і цифр (без I, O, Q)',
  problemDescription: required('Опишіть проблему'),
  preferredAt: (value) => {
    if (!value) return 'Оберіть дату й час візиту'
    return new Date(value) > new Date() ? '' : 'Цей час уже минув, оберіть інший'
  },
}

/** Visits are booked on the hour within working hours, up to 30 days ahead (checked on the server too). */
const VISIT_HOURS = [9, 10, 11, 12, 13, 14, 15, 16, 17]
const HORIZON_DAYS = 30
const pad = (n) => String(n).padStart(2, '0')

/** Service request form (FR-15). */
export default function ServiceRequestPage() {
  const navigate = useNavigate()
  const form = useForm(
    { carBrand: '', carModel: '', carYear: '', vin: '', problemDescription: '', preferredAt: '' },
    RULES,
  )
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)
  const [bounds] = useState(() => {
    const max = new Date()
    max.setDate(max.getDate() + HORIZON_DAYS)
    return { min: toDateInput(new Date()), max: toDateInput(max) }
  })
  const [visitDate, setVisitDate] = useState('')
  const [now] = useState(() => new Date()) // past hours of today are disabled
  const chosenHour = form.values.preferredAt ? Number(form.values.preferredAt.slice(11, 13)) : null

  const chooseDate = (date) => {
    setVisitDate(date)
    form.setValue('preferredAt', '') // the hours available depend on the date
  }
  const chooseHour = (hour) => form.setValue('preferredAt', `${visitDate}T${pad(hour)}:00`)

  const handleSubmit = async (event) => {
    event.preventDefault()
    form.touchAll()
    if (!form.valid) return
    setBusy(true)
    setError('')
    try {
      const { values } = form
      await createServiceRequest({
        carBrand: values.carBrand.trim(),
        carModel: values.carModel.trim(),
        carYear: Number(values.carYear),
        vin: values.vin.trim() || null,
        problemDescription: values.problemDescription.trim(),
        preferredAt: values.preferredAt,
      })
      navigate('/profile', { state: { flash: 'Заявку на обслуговування надіслано' } })
    } catch (err) {
      form.setServerErrors(err.fieldErrors)
      setError(err.message)
      setBusy(false)
    }
  }

  return (
    <main className="page page--narrow">
      <header className="page-head">
        <h1 className="page-title">Заявка на обслуговування</h1>
      </header>
      <Notice>{error}</Notice>
      <form className="card form" onSubmit={handleSubmit} noValidate>
        <Field label="Марка автомобіля" error={form.errorOf('carBrand')}>
          <input {...form.bind('carBrand')} />
        </Field>
        <Field label="Модель" error={form.errorOf('carModel')}>
          <input {...form.bind('carModel')} />
        </Field>
        <Field label="Рік випуску" error={form.errorOf('carYear')}>
          <input type="number" min="1950" max={MAX_YEAR} {...form.bind('carYear')} />
        </Field>
        <Field label="VIN (необов’язково)" error={form.errorOf('vin')}>
          <input maxLength={17} {...form.bind('vin')} />
        </Field>
        <Field label="Опис проблеми" error={form.errorOf('problemDescription')}>
          <textarea rows={4} maxLength={2000} {...form.bind('problemDescription')} />
        </Field>
        <div className="field">
          <span className="field__label" id="visit-date">Дата візиту</span>
          <DatePicker
            labelId="visit-date"
            value={visitDate}
            min={bounds.min}
            max={bounds.max}
            onChange={chooseDate}
            invalid={Boolean(form.errorOf('preferredAt')) && !visitDate}
          />
        </div>
        <div className={`field${form.errorOf('preferredAt') ? ' field--invalid' : ''}`}>
          <span className="field__label">Час візиту</span>
          {visitDate ? (
            <div className="slots" role="group" aria-label="Час візиту">
              {VISIT_HOURS.map((hour) => {
                const value = `${visitDate}T${pad(hour)}:00`
                return (
                  <button
                    type="button"
                    key={hour}
                    className={`slot${chosenHour === hour ? ' slot--selected' : ''}`}
                    disabled={new Date(value) <= now}
                    aria-pressed={chosenHour === hour}
                    onClick={() => chooseHour(hour)}
                  >
                    {pad(hour)}:00
                  </button>
                )
              })}
            </div>
          ) : (
            <span className="field__hint">Спершу оберіть дату</span>
          )}
          {form.errorOf('preferredAt') && <span className="field__error">{form.errorOf('preferredAt')}</span>}
        </div>
        <div className="actions">
          <button type="submit" className="btn btn--primary" disabled={busy}>
            {busy ? 'Надсилання…' : 'Надіслати'}
          </button>
          <Link to="/" className="btn">
            Скасувати
          </Link>
        </div>
      </form>
    </main>
  )
}
