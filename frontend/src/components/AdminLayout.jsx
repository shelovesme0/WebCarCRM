import { useEffect, useState } from 'react'
import { NavLink, Outlet, useLocation, useNavigate } from 'react-router-dom'
import { fetchStatistics } from '../api/requests.js'
import { useAuth } from '../context/AuthContext.jsx'
import {
  CalendarIcon,
  CarIcon,
  CartIcon,
  CloseIcon,
  GridIcon,
  LogoutIcon,
  MenuIcon,
  StoreIcon,
  WrenchIcon,
} from './Icons.jsx'
import Logo from './Logo.jsx'
import ThemeToggle from './ThemeToggle.jsx'

/** Waiting requests per section, from the statistics endpoint; reloaded on every page change. */
function useWaitingCounts(pathname) {
  const [counts, setCounts] = useState({})
  useEffect(() => {
    let active = true
    fetchStatistics()
      .then((stats) => {
        if (!active) return
        setCounts({
          purchases: stats.purchasesByStatus.NEW || 0,
          testDrives: stats.testDrivesByStatus.PENDING || 0,
          service: stats.serviceRequestsByStatus.NEW || 0,
        })
      })
      .catch(() => active && setCounts({}))
    return () => {
      active = false
    }
  }, [pathname])
  return counts
}

function Item({ to, icon, label, count, end }) {
  return (
    <NavLink to={to} end={end} className="side-nav__item">
      {icon}
      <span className="side-nav__label">{label}</span>
      {count > 0 && (
        <span className="badge badge--accent side-nav__count" aria-label={`нових: ${count}`}>
          {count}
        </span>
      )}
    </NavLink>
  )
}

/** Manager area: sticky side menu (collapses to a top bar on narrow screens) and the page on the right. */
export default function AdminLayout() {
  const { user, logout } = useAuth()
  const navigate = useNavigate()
  const { pathname } = useLocation()
  const counts = useWaitingCounts(pathname)
  const [open, setOpen] = useState(false)

  const handleLogout = () => {
    logout()
    navigate('/')
  }

  const initials = `${user.firstName?.[0] || ''}${user.lastName?.[0] || ''}`.toUpperCase()

  return (
    <div className="admin">
      <aside className={`sidebar${open ? ' sidebar--open' : ''}`}>
        <div className="sidebar__top">
          <Logo to="/admin" />
          <button
            type="button"
            className="btn btn--icon sidebar__toggle"
            aria-label={open ? 'Закрити меню' : 'Відкрити меню'}
            aria-expanded={open}
            onClick={() => setOpen((value) => !value)}
          >
            {open ? <CloseIcon /> : <MenuIcon />}
          </button>
        </div>

        <div className="sidebar__body">
          <nav className="side-nav" aria-label="Панель менеджера" onClick={() => setOpen(false)}>
            <p className="side-nav__group">Робота</p>
            <Item to="/admin" end icon={<GridIcon />} label="Огляд" />
            <Item to="/admin/purchases" icon={<CartIcon />} label="Заявки на купівлю" count={counts.purchases} />
            <Item to="/admin/test-drives" icon={<CalendarIcon />} label="Тест-драйви" count={counts.testDrives} />
            <Item to="/admin/service" icon={<WrenchIcon />} label="Сервіс" count={counts.service} />

            <p className="side-nav__group">Склад</p>
            <Item to="/admin/cars" icon={<CarIcon />} label="Автомобілі" />
            <Item to="/" end icon={<StoreIcon />} label="Каталог для клієнтів" />
          </nav>

          <div className="sidebar__user">
            <span className="avatar" aria-hidden="true">
              {initials}
            </span>
            <div className="sidebar__who">
              <strong>
                {user.firstName} {user.lastName}
              </strong>
              <span>Менеджер</span>
            </div>
            <ThemeToggle />
            <button type="button" className="btn btn--icon" onClick={handleLogout} aria-label="Вийти" title="Вийти">
              <LogoutIcon />
            </button>
          </div>
        </div>
      </aside>

      <div className="admin__main">
        <div key={pathname} className="page-enter">
          <Outlet />
        </div>
      </div>
    </div>
  )
}
