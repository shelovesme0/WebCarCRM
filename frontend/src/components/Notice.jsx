/** Success / error message box. Renders nothing without a message. */
export default function Notice({ type = 'error', children }) {
  if (!children) return null
  return (
    <div className={`notice notice--${type}`} role={type === 'error' ? 'alert' : 'status'}>
      {children}
    </div>
  )
}
