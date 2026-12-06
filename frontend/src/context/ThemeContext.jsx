import { createContext, useCallback, useContext, useEffect, useMemo, useRef, useState } from 'react'

const STORAGE_KEY = 'webcarcrm.theme'
/** How long colours cross-fade after a switch (matches .theme-transition in motion.css). */
const TRANSITION_MS = 250
const ThemeContext = createContext(null)

function readTheme() {
  try {
    const saved = localStorage.getItem(STORAGE_KEY)
    if (saved === 'light' || saved === 'dark') return saved
  } catch {
    // storage unavailable: fall back to the default theme
  }
  return 'dark'
}

/** Colour theme (dark by default). Sets data-theme on <html> and remembers the choice in localStorage. */
export function ThemeProvider({ children }) {
  const [theme, setTheme] = useState(readTheme)
  const timer = useRef(null)

  useEffect(() => {
    document.documentElement.dataset.theme = theme
    try {
      localStorage.setItem(STORAGE_KEY, theme)
    } catch {
      // the choice just will not survive a reload
    }
  }, [theme])

  useEffect(() => () => clearTimeout(timer.current), [])

  /** Switches the theme; colours cross-fade for a moment via the .theme-transition class on <html>. */
  const toggle = useCallback(() => {
    const root = document.documentElement
    root.classList.add('theme-transition')
    clearTimeout(timer.current)
    timer.current = setTimeout(() => root.classList.remove('theme-transition'), TRANSITION_MS)
    setTheme((value) => (value === 'dark' ? 'light' : 'dark'))
  }, [])

  const value = useMemo(() => ({ theme, toggle }), [theme, toggle])
  return <ThemeContext.Provider value={value}>{children}</ThemeContext.Provider>
}

// eslint-disable-next-line react-refresh/only-export-components
export function useTheme() {
  return useContext(ThemeContext)
}
