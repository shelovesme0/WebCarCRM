import { useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { createPurchase } from '../api/requests.js'
import CarSummary from '../components/CarSummary.jsx'
import Field from '../components/Field.jsx'
import Loading from '../components/Loading.jsx'
import Notice from '../components/Notice.jsx'
import { useCar } from '../components/useCar.js'
import { useAuth } from '../context/AuthContext.jsx'
import { PAYMENT_METHODS } from '../utils/labels.js'
import { useForm } from '../utils/useForm.js'
import { phone } from '../utils/validators.js'

const RULES = {
  contactPhone: (value) => (value?.trim() ? phone(value) : 'Вкажіть контактний телефон'),
  paymentMethod: (value) => (value ? '' : 'Оберіть спосіб оплати'),
}

/** Purchase request form (FR-12): car summary, contact check and payment method. */
export default function PurchasePage() {
  const { id } = useParams()
  const { car, error: loadError } = useCar(id)
  const { user } = useAuth()
  const navigate = useNavigate()
  const form = useForm({ contactPhone: user?.phone || '', paymentMethod: '' }, RULES)
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  const handleSubmit = async (event) => {
    event.preventDefault()
    form.touchAll()
    if (!form.valid) return
    setBusy(true)
    setError('')
    try {
      await createPurchase({
        carId: Number(id),
        paymentMethod: form.values.paymentMethod,
        contactPhone: form.values.contactPhone.trim(),
      })
      navigate('/profile', { state: { flash: 'Заявку на купівлю надіслано. Менеджер зв’яжеться з вами' } })
    } catch (err) {
      form.setServerErrors(err.fieldErrors)
      setError(err.message)
      setBusy(false)
    }
  }

  if (loadError) return <main className="page page--narrow"><div className="page-head" /><Notice>{loadError}</Notice></main>
  if (!car) return <main className="page page--narrow"><div className="page-head" /><Loading /></main>

  return (
    <main className="page page--narrow">
      <header className="page-head">
        <h1 className="page-title">Заявка на купівлю</h1>
      </header>
      <CarSummary car={car} />
      <Notice>{error}</Notice>
      <form className="card form" onSubmit={handleSubmit} noValidate>
        <p className="muted">
          Перевірте контактні дані: {user.firstName} {user.lastName}, {user.email}
        </p>
        <Field label="Контактний телефон" error={form.errorOf('contactPhone')}>
          <input type="tel" autoComplete="tel" {...form.bind('contactPhone')} />
        </Field>
        <Field label="Спосіб оплати" error={form.errorOf('paymentMethod')}>
          <select {...form.bind('paymentMethod')}>
            <option value="">Оберіть…</option>
            {Object.entries(PAYMENT_METHODS).map(([value, label]) => (
              <option key={value} value={value}>
                {label}
              </option>
            ))}
          </select>
        </Field>
        <p className="muted">Оплата онлайн не здійснюється: угоду оформлює менеджер.</p>
        <div className="actions">
          <button type="submit" className="btn btn--primary" disabled={busy}>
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
