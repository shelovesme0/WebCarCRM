/** Client-side checks mirroring the server's Bean Validation rules. Each returns an error text or ''. */
export const required = (message) => (value) => (String(value ?? '').trim() ? '' : message)

export const email = (value) =>
  /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(value) ? '' : 'Введіть коректну електронну адресу'

export const password = (value) => {
  if (value.length < 8) return 'Пароль має містити щонайменше 8 символів'
  if (!/[A-Za-zА-Яа-яЁёІіЇїЄєҐґ]/.test(value) || !/\d/.test(value)) {
    return 'Пароль має містити літеру та цифру'
  }
  // BCrypt on the server uses at most 72 bytes; Cyrillic letters take 2 bytes each.
  if (new TextEncoder().encode(value).length > 72) {
    return 'Пароль задовгий: не більше 72 байтів (близько 36 літер кирилицею)'
  }
  return ''
}

export const phone = (value) =>
  /^\+?[0-9 ()-]{7,20}$/.test(value) ? '' : 'Некоректний номер телефону'

export const optionalPhone = (value) => (value ? phone(value) : '')

/** Runs validators for every field; returns {field: message} only for fields with an error. */
export function validate(values, rules) {
  const errors = {}
  Object.entries(rules).forEach(([field, check]) => {
    const message = check(values[field], values)
    if (message) errors[field] = message
  })
  return errors
}
