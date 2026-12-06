import { useEffect, useState } from 'react'
import { createPortal } from 'react-dom'
import { Link, useParams } from 'react-router-dom'
import { ChevronLeftIcon, ChevronRightIcon } from '../components/Icons.jsx'
import Loading from '../components/Loading.jsx'
import Notice from '../components/Notice.jsx'
import StatusBadge from '../components/StatusBadge.jsx'
import { useCar } from '../components/useCar.js'
import { useAuth } from '../context/AuthContext.jsx'
import { formatMileage, formatPrice } from '../utils/format.js'
import { BODY_TYPES, CAR_STATUSES, FUEL_TYPES, TRANSMISSIONS } from '../utils/labels.js'

const STEPS = ['Залиште заявку', 'Менеджер підтвердить', 'Статус у профілі']

function Breadcrumbs({ name }) {
  return (
    <nav className="breadcrumbs" aria-label="Навігація">
      <Link to="/">Каталог</Link>
      <span aria-hidden="true">/</span>
      {name ? <span aria-current="page">{name}</span> : <span>Автомобіль</span>}
    </nav>
  )
}

/**
 * Phones: the bottom bar slides in on the first scroll (or at once if the page cannot scroll).
 * Returns whether it should be visible.
 */
function useDockVisible(enabled) {
  const [visible, setVisible] = useState(false)
  useEffect(() => {
    if (!enabled || visible) return undefined
    const reveal = () => setVisible(true)
    const canScroll = document.documentElement.scrollHeight > window.innerHeight
    if (!canScroll || window.scrollY > 0) {
      const frame = requestAnimationFrame(reveal)
      return () => cancelAnimationFrame(frame)
    }
    window.addEventListener('scroll', reveal, { once: true, passive: true })
    return () => window.removeEventListener('scroll', reveal)
  }, [enabled, visible])
  return visible
}

/** Car details (FR-6): gallery, spec tiles and description, and a sticky price panel with the actions. */
export default function CarDetailsPage() {
  const { id } = useParams()
  const { car, error } = useCar(id)
  const { user, isManager } = useAuth()
  const [photoIndex, setPhotoIndex] = useState(0)
  const canOrder = Boolean(car) && !isManager && car.status === 'AVAILABLE'
  const dockVisible = useDockVisible(canOrder)

  if (error || !car) {
    return (
      <main className="page">
        <Breadcrumbs />
        {error ? <Notice>{error}</Notice> : <Loading />}
      </main>
    )
  }

  const photos = car.photoUrls || []
  const available = car.status === 'AVAILABLE'
  const name = `${car.brand} ${car.model}`
  const specs = [
    ['Рік випуску', car.year],
    ['Пробіг', formatMileage(car.mileage)],
    ['Пальне', FUEL_TYPES[car.fuelType]],
    ['Коробка передач', TRANSMISSIONS[car.transmission]],
    ['Двигун', car.engine || '—'],
    ['Тип кузова', BODY_TYPES[car.bodyType]],
    ['Колір', car.color || '—'],
    ['У каталозі з', car.createdAt ? new Date(car.createdAt).toLocaleDateString('uk-UA') : '—'],
  ]
  const showPhoto = (index) => setPhotoIndex((index + photos.length) % photos.length)
  const target = (path) => (user ? { to: path } : { to: '/login', state: { from: path } })

  return (
    <main className={`page${canOrder ? ' page--with-dock' : ''}`}>
      <Breadcrumbs name={name} />

      <header className="vehicle-head">
        <div>
          <h1 className="vehicle-head__title">{name}</h1>
          <p className="vehicle-head__meta">
            {car.year} · {formatMileage(car.mileage)} · {FUEL_TYPES[car.fuelType]} · {TRANSMISSIONS[car.transmission]}
          </p>
        </div>
        <StatusBadge status={car.status} labels={CAR_STATUSES} />
      </header>

      <div className="vehicle">
        <div className="vehicle__main">
          <section className="gallery" aria-label="Фото">
            <div className="gallery__main">
              {/* All photos are stacked; the active one fades in over the previous one (crossfade). */}
              {photos.length > 0 ? (
                photos.map((url, index) => (
                  <img
                    key={url}
                    src={url}
                    className={`gallery__photo${index === photoIndex ? ' is-active' : ''}`}
                    alt={index === photoIndex ? `${name}, фото ${index + 1} з ${photos.length}` : ''}
                    aria-hidden={index === photoIndex ? undefined : true}
                  />
                ))
              ) : (
                <span className="muted">Немає фото</span>
              )}
              {photos.length > 1 && (
                <>
                  <button
                    type="button"
                    className="btn btn--icon gallery__nav gallery__nav--prev"
                    aria-label="Попереднє фото"
                    onClick={() => showPhoto(photoIndex - 1)}
                  >
                    <ChevronLeftIcon />
                  </button>
                  <button
                    type="button"
                    className="btn btn--icon gallery__nav gallery__nav--next"
                    aria-label="Наступне фото"
                    onClick={() => showPhoto(photoIndex + 1)}
                  >
                    <ChevronRightIcon />
                  </button>
                </>
              )}
            </div>
            {photos.length > 1 && (
              <div className="gallery__thumbs">
                {photos.map((url, index) => (
                  <button
                    type="button"
                    key={url}
                    className="gallery__thumb"
                    onClick={() => setPhotoIndex(index)}
                    aria-label={`Фото ${index + 1}`}
                    aria-pressed={index === photoIndex}
                  >
                    <img src={url} alt="" loading="lazy" />
                  </button>
                ))}
              </div>
            )}
          </section>

          <section className="vehicle__section">
            <h2>Характеристики</h2>
            <dl className="spec-grid">
              {specs.map(([label, value]) => (
                <div key={label} className="spec">
                  <dt>{label}</dt>
                  <dd>{value}</dd>
                </div>
              ))}
            </dl>
          </section>

          {car.description && (
            <section className="vehicle__section">
              <h2>Опис</h2>
              <p className="vehicle__description pre-line">{car.description}</p>
            </section>
          )}
        </div>

        <aside className="offer" aria-label="Ціна і замовлення">
          <p className="offer__label">Ціна</p>
          <p className="offer__price">{formatPrice(car.price)}</p>
          {!isManager &&
            (available ? (
              <>
                <div className="offer__actions">
                  <Link {...target(`/cars/${car.id}/purchase`)} className="btn btn--primary btn--large btn--block">
                    Купити
                  </Link>
                  <Link {...target(`/cars/${car.id}/test-drive`)} className="btn btn--large btn--block">
                    Записатись на тест-драйв
                  </Link>
                </div>
                {!user && <p className="muted">Щоб купити авто або записатись на тест-драйв, увійдіть в акаунт.</p>}
              </>
            ) : (
              <Notice type="info">Цей автомобіль зараз недоступний для замовлення</Notice>
            ))}
          <ol className="steps">
            {STEPS.map((step, index) => (
              <li key={step}>
                <span className="steps__num">{index + 1}</span>
                {step}
              </li>
            ))}
          </ol>
        </aside>
      </div>

      {/* Rendered into <body>: a transformed ancestor (page entrance) would break position: fixed. */}
      {canOrder &&
        createPortal(
          <div className={`dock${dockVisible ? ' dock--visible' : ''}`} inert={!dockVisible}>
            <p className="dock__price">{formatPrice(car.price)}</p>
            <Link {...target(`/cars/${car.id}/test-drive`)} className="btn">
              Тест-драйв
            </Link>
            <Link {...target(`/cars/${car.id}/purchase`)} className="btn btn--primary">
              Купити
            </Link>
          </div>,
          document.body,
        )}
    </main>
  )
}
