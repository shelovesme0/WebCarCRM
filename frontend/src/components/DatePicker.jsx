import { useEffect, useId, useRef, useState } from 'react'
import { CalendarIcon, ChevronLeftIcon, ChevronRightIcon } from './Icons.jsx'

const MONTHS = ['Січень', 'Лютий', 'Березень', 'Квітень', 'Травень', 'Червень',
  'Липень', 'Серпень', 'Вересень', 'Жовтень', 'Листопад', 'Грудень']
const MONTHS_GENITIVE = ['січня', 'лютого', 'березня', 'квітня', 'травня', 'червня',
  'липня', 'серпня', 'вересня', 'жовтня', 'листопада', 'грудня']
const WEEKDAYS = ['Пн', 'Вт', 'Ср', 'Чт', 'Пт', 'Сб', 'Нд']

const pad = (n) => String(n).padStart(2, '0')
/** 'yyyy-MM-dd' → local Date (no time-zone shift). */
const parse = (text) => {
  const [y, m, d] = text.split('-').map(Number)
  return new Date(y, m - 1, d)
}
const format = (date) => `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}`
/** Human form shown on the button, e.g. «5 грудня 2026». */
const formatLongDate = (text) => {
  const date = parse(text)
  return `${date.getDate()} ${MONTHS_GENITIVE[date.getMonth()]} ${date.getFullYear()}`
}

/**
 * Date field in the site's style instead of the browser's native picker (which cannot be styled
 * and follows the OS language). Value, min and max are 'yyyy-MM-dd' strings, like the API uses.
 * The calendar opens under the button; it closes on a pick, on Escape and on a click outside.
 */
export default function DatePicker({ value, onChange, min, max, invalid = false, placeholder = 'Оберіть дату', labelId }) {
  const [open, setOpen] = useState(false)
  const [view, setView] = useState(() => {
    const start = parse(value || min)
    return new Date(start.getFullYear(), start.getMonth(), 1)
  })
  const rootRef = useRef(null)
  const triggerRef = useRef(null)
  const popoverId = useId()
  const [today] = useState(() => format(new Date()))

  useEffect(() => {
    if (!open) return undefined
    const onPointer = (event) => {
      if (!rootRef.current?.contains(event.target)) setOpen(false)
    }
    const onKey = (event) => {
      if (event.key === 'Escape') {
        setOpen(false)
        triggerRef.current?.focus()
      }
    }
    document.addEventListener('mousedown', onPointer)
    document.addEventListener('keydown', onKey)
    return () => {
      document.removeEventListener('mousedown', onPointer)
      document.removeEventListener('keydown', onKey)
    }
  }, [open])

  const toggle = () => {
    if (!open && value) {
      // Reopen on the month of the chosen date.
      const chosen = parse(value)
      setView(new Date(chosen.getFullYear(), chosen.getMonth(), 1))
    }
    setOpen((was) => !was)
  }

  const pick = (date) => {
    onChange(format(date))
    setOpen(false)
    triggerRef.current?.focus()
  }

  const minDate = parse(min)
  const maxDate = parse(max)
  const firstWeekday = (view.getDay() + 6) % 7 // Monday-first
  const daysInMonth = new Date(view.getFullYear(), view.getMonth() + 1, 0).getDate()
  const canPrev = view > new Date(minDate.getFullYear(), minDate.getMonth(), 1)
  const canNext = new Date(view.getFullYear(), view.getMonth() + 1, 1) <= maxDate
  const shiftMonth = (delta) => setView(new Date(view.getFullYear(), view.getMonth() + delta, 1))

  return (
    <div className="datepicker" ref={rootRef}>
      <button
        type="button"
        ref={triggerRef}
        className={`datepicker__trigger${value ? '' : ' datepicker__trigger--empty'}`}
        aria-haspopup="dialog"
        aria-expanded={open}
        aria-controls={open ? popoverId : undefined}
        aria-labelledby={labelId}
        aria-invalid={invalid || undefined}
        onClick={toggle}
      >
        <span>{value ? formatLongDate(value) : placeholder}</span>
        <CalendarIcon size={18} />
      </button>

      {open && (
        <div className="datepicker__popover" id={popoverId} role="dialog" aria-label="Вибір дати">
          <div className="datepicker__nav">
            <button type="button" className="datepicker__arrow" onClick={() => shiftMonth(-1)} disabled={!canPrev}
              aria-label="Попередній місяць">
              <ChevronLeftIcon />
            </button>
            <span className="datepicker__month" aria-live="polite">
              {MONTHS[view.getMonth()]} {view.getFullYear()}
            </span>
            <button type="button" className="datepicker__arrow" onClick={() => shiftMonth(1)} disabled={!canNext}
              aria-label="Наступний місяць">
              <ChevronRightIcon />
            </button>
          </div>
          <div className="datepicker__grid">
            {WEEKDAYS.map((day) => (
              <span key={day} className="datepicker__weekday" aria-hidden="true">{day}</span>
            ))}
            {Array.from({ length: firstWeekday }, (_, i) => <span key={`gap-${i}`} />)}
            {Array.from({ length: daysInMonth }, (_, i) => {
              const date = new Date(view.getFullYear(), view.getMonth(), i + 1)
              const text = format(date)
              const selected = text === value
              return (
                <button
                  type="button"
                  key={text}
                  className={`datepicker__day${selected ? ' datepicker__day--selected' : ''}${text === today ? ' datepicker__day--today' : ''}`}
                  disabled={date < minDate || date > maxDate}
                  aria-pressed={selected}
                  aria-current={text === today ? 'date' : undefined}
                  aria-label={formatLongDate(text)}
                  onClick={() => pick(date)}
                >
                  {i + 1}
                </button>
              )
            })}
          </div>
        </div>
      )}
    </div>
  )
}
