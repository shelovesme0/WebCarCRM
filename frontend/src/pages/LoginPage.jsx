import { useState } from 'react'
import { Link, useLocation, useNavigate } from 'react-router-dom'
import Field from '../components/Field.jsx'
import Notice from '../components/Notice.jsx'
import { useAuth } from '../context/AuthContext.jsx'
import { useForm } from '../utils/useForm.js'
import { email, required } from '../utils/validators.js'

const RULES = {
  email: email,
  password: required('Введіть пароль'),
}

/** Login form (FR-3). */
export default function LoginPage() {
  const { login } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()
  const form = useForm({ email: '', password: '' }, RULES)
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  const handleSubmit = async (event) => {
    event.preventDefault()
    form.touchAll()
    if (!form.valid) return
    setBusy(true)
    setError('')
    try {
      const user = await login({ email: form.values.email.trim(), password: form.values.password })
      navigate(user.role === 'MANAGER' ? '/admin' : location.state?.from || '/', { replace: true })
    } catch (err) {
      setError(err.status === 401 ? 'Невірна електронна адреса або пароль' : err.message)
      setBusy(false)
    }
  }

  return (
    <main className="page page--narrow">
      <header className="page-head">
        <h1 className="page-title">Вхід</h1>
      </header>
      <Notice type="success">{location.state?.registered && 'Реєстрацію завершено. Увійдіть у свій акаунт'}</Notice>
      <Notice>{error}</Notice>
      <form className="card form" onSubmit={handleSubmit} noValidate>
        <Field label="Електронна адреса" error={form.errorOf('email')}>
          <input type="email" autoComplete="email" {...form.bind('email')} />
        </Field>
        <Field label="Пароль" error={form.errorOf('password')}>
          <input type="password" autoComplete="current-password" {...form.bind('password')} />
        </Field>
        <button type="submit" className="btn btn--primary" disabled={busy}>
          {busy ? 'Вхід…' : 'Увійти'}
        </button>
        <p className="muted form-footer">
          Немає акаунта? <Link to="/register">Зареєструватися</Link>
        </p>
      </form>
    </main>
  )
}
