import { createContext, useCallback, useContext, useEffect, useMemo, useRef, useState } from 'react'
import { prefersReducedMotion } from '../utils/motion.js'
import { CheckIcon, CloseIcon } from '../components/Icons.jsx'

const VISIBLE_MS = 3000
/** Matches the exit transition of .toast (var(--dur)). */
const LEAVE_MS = 220
const ToastContext = createContext(null)

/** Short confirmation messages in the bottom-right corner; each one hides itself after 3 s. */
export function ToastProvider({ children }) {
  const [toasts, setToasts] = useState([])
  const nextId = useRef(1)
  const timers = useRef(new Map())

  const remove = useCallback((id) => {
    setToasts((list) => list.filter((toast) => toast.id !== id))
    timers.current.delete(id)
  }, [])

  const dismiss = useCallback(
    (id) => {
      clearTimeout(timers.current.get(id))
      setToasts((list) => list.map((toast) => (toast.id === id ? { ...toast, leaving: true } : toast)))
      timers.current.set(id, setTimeout(() => remove(id), prefersReducedMotion() ? 0 : LEAVE_MS))
    },
    [remove],
  )

  const show = useCallback(
    (message) => {
      const id = nextId.current++
      setToasts((list) => [...list, { id, message, leaving: false }])
      timers.current.set(id, setTimeout(() => dismiss(id), VISIBLE_MS))
    },
    [dismiss],
  )

  useEffect(() => {
    const pending = timers.current
    return () => pending.forEach((timer) => clearTimeout(timer))
  }, [])

  const value = useMemo(() => ({ show }), [show])

  return (
    <ToastContext.Provider value={value}>
      {children}
      <ol className="toasts" aria-live="polite">
        {toasts.map((toast) => (
          <li key={toast.id} className={`toast${toast.leaving ? ' toast--leaving' : ''}`} role="status">
            <span className="toast__mark">
              <CheckIcon />
            </span>
            <span className="toast__text">{toast.message}</span>
            <button
              type="button"
              className="btn btn--icon"
              aria-label="Закрити повідомлення"
              onClick={() => dismiss(toast.id)}
            >
              <CloseIcon />
            </button>
          </li>
        ))}
      </ol>
    </ToastContext.Provider>
  )
}

// eslint-disable-next-line react-refresh/only-export-components
export function useToast() {
  return useContext(ToastContext)
}
