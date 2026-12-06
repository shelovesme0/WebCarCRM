import { useCallback, useMemo, useState } from 'react'
import { validate } from './validators.js'

/**
 * Form state with client-side validation and server field errors.
 * Errors are shown only for fields the user has touched (or after a submit attempt).
 */
export function useForm(initialValues, rules) {
  const [values, setValues] = useState(initialValues)
  const [touched, setTouched] = useState({})
  const [serverErrors, setServerErrors] = useState({})

  const clientErrors = useMemo(() => validate(values, rules), [values, rules])
  const valid = Object.keys(clientErrors).length === 0

  const setValue = useCallback((name, value) => {
    setValues((prev) => ({ ...prev, [name]: value }))
    setServerErrors((prev) => (prev[name] ? { ...prev, [name]: undefined } : prev))
  }, [])

  const bind = (name) => ({
    name,
    value: values[name] ?? '',
    onChange: (event) => setValue(name, event.target.value),
    onBlur: () => setTouched((prev) => ({ ...prev, [name]: true })),
    'aria-invalid': Boolean(touched[name] && (clientErrors[name] || serverErrors[name])),
  })

  const errorOf = (name) => (touched[name] && clientErrors[name]) || serverErrors[name] || ''

  /** Marks every field as touched so all problems become visible. */
  const touchAll = () => setTouched(Object.fromEntries(Object.keys(rules).map((key) => [key, true])))

  return { values, setValue, bind, errorOf, valid, touchAll, setServerErrors, setValues }
}
