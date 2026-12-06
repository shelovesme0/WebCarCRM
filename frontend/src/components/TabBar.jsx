import { useLayoutEffect, useRef } from 'react'

/**
 * Row of toggle tabs with one highlight element that slides under the active tab.
 * The highlight is positioned by writing its style directly (measured from the DOM),
 * so resizing or switching does not re-render the tabs.
 *
 * @param items     [{value, label, count}]  count is optional
 * @param value     the active value
 * @param onChange  (value) => void
 * @param label     accessible name of the group
 * @param className extra classes of the container (e.g. "tabs" for the bordered segmented look)
 */
export default function TabBar({ items, value, onChange, label, className = '' }) {
  const containerRef = useRef(null)
  const indicatorRef = useRef(null)
  const activeIndex = items.findIndex((item) => item.value === value)

  useLayoutEffect(() => {
    const container = containerRef.current
    const indicator = indicatorRef.current
    if (!container || !indicator) return undefined
    const measure = () => {
      const tab = container.querySelectorAll('.tab')[activeIndex]
      indicator.style.visibility = tab ? 'visible' : 'hidden'
      if (!tab) return
      indicator.style.transform = `translate(${tab.offsetLeft}px, ${tab.offsetTop}px)`
      indicator.style.width = `${tab.offsetWidth}px`
      indicator.style.height = `${tab.offsetHeight}px`
    }
    measure()
    // Tab widths change with fonts loading, counts arriving and the window size.
    const observer = new ResizeObserver(measure)
    observer.observe(container)
    container.querySelectorAll('.tab').forEach((tab) => observer.observe(tab))
    return () => observer.disconnect()
  }, [activeIndex, items])

  const select = (next) => {
    // The first position is set without sliding in from the left edge; from now on it slides.
    indicatorRef.current?.classList.add('tabs-slide__indicator--animated')
    onChange(next)
  }

  return (
    <div ref={containerRef} className={`tabs-slide ${className}`.trim()} role="group" aria-label={label}>
      <span ref={indicatorRef} className="tabs-slide__indicator" aria-hidden="true" />
      {items.map((item) => (
        <button
          type="button"
          key={item.value || 'all'}
          className="tab"
          aria-pressed={item.value === value}
          onClick={() => select(item.value)}
        >
          {item.label}
          {item.count != null && <span className="tab__count">{item.count}</span>}
        </button>
      ))}
    </div>
  )
}
