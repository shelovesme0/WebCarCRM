import { useTheme } from '../context/ThemeContext.jsx'
import { MoonIcon, SunIcon } from './Icons.jsx'

/** Icon button that switches between the dark and the light theme; the icon turns and fades in. */
export default function ThemeToggle({ className = '' }) {
  const { theme, toggle } = useTheme()
  const dark = theme === 'dark'
  return (
    <button
      type="button"
      className={`btn btn--icon ${className}`.trim()}
      onClick={toggle}
      aria-label={dark ? 'Увімкнути світлу тему' : 'Увімкнути темну тему'}
      title={dark ? 'Світла тема' : 'Темна тема'}
    >
      <span key={theme} className="theme-icon">
        {dark ? <SunIcon /> : <MoonIcon />}
      </span>
    </button>
  )
}
