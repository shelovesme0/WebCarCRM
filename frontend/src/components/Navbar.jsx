import { useState } from 'react'
import { Link, NavLink, useLocation, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext.jsx'
import { CloseIcon, MenuIcon } from './Icons.jsx'
import Logo from './Logo.jsx'
import ThemeToggle from './ThemeToggle.jsx'

/** Top bar of the client area: logo, main links, theme switch and account actions. Collapses on phones. */
export default function Navbar() {
  const { user, isManager, logout } = useAuth()
  const navigate = useNavigate()
  const { pathname } = useLocation()
  const [open, setOpen] = useState(false)
  const close = () => setOpen(false)

  const handleLogout = () => {
    close()
    logout()
    navigate('/')
  }

  return (
    <header className="topbar">
      <div className="topbar__inner">
        <Logo onClick={close} />
        <div className={`topbar__menu${open ? ' topbar__menu--open' : ''}`}>
          <nav className="topbar__links" aria-label="Основна навігація" onClick={close}>
            <Link to="/" className={pathname === '/' ? 'active' : undefined}>
              Каталог
            </Link>
            {/* Test drives are booked from a car's page. A manager cannot submit service requests. */}
            {!isManager && <NavLink to="/service/new">Сервіс</NavLink>}
          </nav>
          <div className="topbar__actions">
            <ThemeToggle />
            {user ? (
              <>
                {isManager ? (
                  <Link to="/admin" className="btn btn--ghost" onClick={close}>
                    Панель менеджера
                  </Link>
                ) : (
                  <NavLink to="/profile" className="btn btn--ghost" onClick={close}>
                    Профіль
                  </NavLink>
                )}
                <button type="button" className="btn" onClick={handleLogout}>
                  Вийти
                </button>
              </>
            ) : (
              <>
                <Link to="/login" className="btn btn--ghost" onClick={close}>
                  Вхід
                </Link>
                <Link to="/register" className="btn btn--primary" onClick={close}>
                  Реєстрація
                </Link>
              </>
            )}
          </div>
        </div>
        <button
          type="button"
          className="btn btn--icon topbar__toggle"
          aria-label={open ? 'Закрити меню' : 'Відкрити меню'}
          aria-expanded={open}
          onClick={() => setOpen((value) => !value)}
        >
          {open ? <CloseIcon /> : <MenuIcon />}
        </button>
      </div>
    </header>
  )
}
