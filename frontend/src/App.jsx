import { Link, Route, Routes, useLocation } from 'react-router-dom'
import AdminLayout from './components/AdminLayout.jsx'
import Navbar from './components/Navbar.jsx'
import ProtectedRoute from './components/ProtectedRoute.jsx'
import AdminCarsPage from './pages/admin/AdminCarsPage.jsx'
import AdminPurchasesPage from './pages/admin/AdminPurchasesPage.jsx'
import AdminServicePage from './pages/admin/AdminServicePage.jsx'
import AdminTestDrivesPage from './pages/admin/AdminTestDrivesPage.jsx'
import DashboardPage from './pages/admin/DashboardPage.jsx'
import CarDetailsPage from './pages/CarDetailsPage.jsx'
import CatalogPage from './pages/CatalogPage.jsx'
import LoginPage from './pages/LoginPage.jsx'
import ProfilePage from './pages/ProfilePage.jsx'
import PurchasePage from './pages/PurchasePage.jsx'
import RegisterPage from './pages/RegisterPage.jsx'
import ServiceRequestPage from './pages/ServiceRequestPage.jsx'
import TestDrivePage from './pages/TestDrivePage.jsx'

const client = (page) => <ProtectedRoute role="CLIENT">{page}</ProtectedRoute>

/** Root component: client pages under the top bar, manager pages (/admin/*) inside their own layout. */
export default function App() {
  const { pathname } = useLocation()
  const adminArea = pathname === '/admin' || pathname.startsWith('/admin/')

  return (
    <>
      {!adminArea && <Navbar />}
      {/* Keyed by the path, so every client page plays the entrance; /admin animates inside its layout. */}
      <div key={adminArea ? 'admin' : pathname} className={adminArea ? undefined : 'page-enter'}>
        <Routes>
          <Route path="/" element={<CatalogPage />} />
          <Route path="/cars/:id" element={<CarDetailsPage />} />
          <Route path="/login" element={<LoginPage />} />
          <Route path="/register" element={<RegisterPage />} />

          <Route path="/cars/:id/purchase" element={client(<PurchasePage />)} />
          <Route path="/cars/:id/test-drive" element={client(<TestDrivePage />)} />
          <Route path="/service/new" element={client(<ServiceRequestPage />)} />
          <Route path="/profile" element={client(<ProfilePage />)} />

          <Route
            path="/admin"
            element={
              <ProtectedRoute role="MANAGER">
                <AdminLayout />
              </ProtectedRoute>
            }
          >
            <Route index element={<DashboardPage />} />
            <Route path="cars" element={<AdminCarsPage />} />
            <Route path="purchases" element={<AdminPurchasesPage />} />
            <Route path="test-drives" element={<AdminTestDrivesPage />} />
            <Route path="service" element={<AdminServicePage />} />
          </Route>

          <Route
            path="*"
            element={
              <main className="page">
                <header className="page-head">
                  <h1 className="page-title">Сторінку не знайдено</h1>
                  <p className="page-lead">Можливо, посилання застаріло. Перегляньте автомобілі в каталозі.</p>
                </header>
                <Link to="/" className="btn btn--primary">
                  До каталогу
                </Link>
              </main>
            }
          />
        </Routes>
      </div>
    </>
  )
}
