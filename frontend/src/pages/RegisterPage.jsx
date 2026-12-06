import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { register } from '../api/auth.js'
import Field from '../components/Field.jsx'
import Notice from '../components/Notice.jsx'
import { useForm } from '../utils/useForm.js'
import { email, password, required } from '../utils/validators.js'

const RULES = {
  firstName: required('Вкажіть ім’я'),
  lastName: required('Вкажіть прізвище'),
  email: email,
  password: password,
  passwordConfirmation: (value, all) => (value === all.password ? '' : 'Паролі не збігаються'),
}

/** Registration form (FR-2). The submit button stays disabled while any field is invalid. */
export default function RegisterPage() {
  const navigate = useNavigate()
  const form = useForm(
    { firstName: '', lastName: '', email: '', password: '', passwordConfirmation: '' },
    RULES,
  )
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  const handleSubmit = async (event) => {
    event.preventDefault()
    form.touchAll()
    if (!form.valid) return
    setBusy(true)
    setError('')
    try {
      await register({ ...form.values, email: form.values.email.trim() })
      navigate('/login', { state: { registered: true } })
    } catch (err) {
      form.setServerErrors(err.fieldErrors)
      setError(err.message)
      setBusy(false)
    }
  }

  return (
    <main className="page page--narrow">
      <header className="page-head">
        <h1 className="page-title">Реєстрація</h1>
      </header>
      <Notice>{error}</Notice>
      <form className="card form" onSubmit={handleSubmit} noValidate>
        <Field label="Ім’я" error={form.errorOf('firstName')}>
          <input autoComplete="given-name" {...form.bind('firstName')} />
        </Field>
        <Field label="Прізвище" error={form.errorOf('lastName')}>
          <input autoComplete="family-name" {...form.bind('lastName')} />
        </Field>
        <Field label="Електронна адреса" error={form.errorOf('email')}>
          <input type="email" autoComplete="email" {...form.bind('email')} />
        </Field>
        <Field
          label="Пароль"
          error={form.errorOf('password')}
          hint="Щонайменше 8 символів, літера та цифра"
        >
          <input type="password" autoComplete="new-password" {...form.bind('password')} />
        </Field>
        <Field label="Підтвердження пароля" error={form.errorOf('passwordConfirmation')}>
          <input type="password" autoComplete="new-password" {...form.bind('passwordConfirmation')} />
        </Field>
        <button type="submit" className="btn btn--primary" disabled={!form.valid || busy}>
          {busy ? 'Реєстрація…' : 'Зареєструватися'}
        </button>
        <p className="muted form-footer">
          Вже є акаунт? <Link to="/login">Увійти</Link>
        </p>
      </form>
    </main>
  )
}
