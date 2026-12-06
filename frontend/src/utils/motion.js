import { useEffect, useRef, useState } from 'react'

/** Whether the user asked the system to minimise motion. */
export function prefersReducedMotion() {
  return typeof window !== 'undefined' && window.matchMedia?.('(prefers-reduced-motion: reduce)').matches
}

/**
 * Briefly dims the element (opacity 1 → 0.4 → 1, 180ms) whenever {@code key} changes,
 * e.g. after a filter or tab switch. Skips the first render; layout does not move.
 */
export function usePulse(ref, key) {
  const first = useRef(true)
  useEffect(() => {
    if (first.current) {
      first.current = false
      return
    }
    if (prefersReducedMotion() || !ref.current?.animate) return
    ref.current.animate([{ opacity: 1 }, { opacity: 0.4 }, { opacity: 1 }], { duration: 180, easing: 'ease-out' })
  }, [ref, key])
}

const easeOutCubic = (t) => 1 - (1 - t) ** 3

/**
 * Counts from 0 to {@code target} in {@code duration} ms with ease-out (later changes count on from
 * the value shown); shows the final value at once under reduced motion.
 */
export function useCountUp(target, duration = 600) {
  const reduced = prefersReducedMotion()
  const [value, setValue] = useState(0)
  const shown = useRef(0)

  useEffect(() => {
    if (reduced) return undefined
    let frame
    const from = shown.current
    const start = performance.now()
    const tick = (now) => {
      const progress = Math.min((now - start) / duration, 1)
      shown.current = Math.round(from + (target - from) * easeOutCubic(progress))
      setValue(shown.current)
      if (progress < 1) frame = requestAnimationFrame(tick)
    }
    frame = requestAnimationFrame(tick)
    return () => cancelAnimationFrame(frame)
  }, [target, duration, reduced])

  return reduced ? target : value
}
