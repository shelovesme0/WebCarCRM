import { useCallback, useEffect, useRef, useState } from 'react'
import { Link, useLocation } from 'react-router-dom'
import { fetchBrands, fetchCars } from '../api/cars.js'
import CarCard from '../components/CarCard.jsx'
import { SearchIcon } from '../components/Icons.jsx'
import Notice from '../components/Notice.jsx'
import { CardSkeletons, Skeleton } from '../components/Skeleton.jsx'
import TabBar from '../components/TabBar.jsx'
import { useAuth } from '../context/AuthContext.jsx'
import { formatMileage, formatPrice, pluralize } from '../utils/format.js'
import { BODY_TYPES, SORTS } from '../utils/labels.js'
import { prefersReducedMotion, usePulse } from '../utils/motion.js'

const EMPTY_FILTERS = { search: '', brand: '', bodyType: '', minPrice: '', maxPrice: '', year: '' }
const PAGE_SIZE = 12
/** Enough cars to describe a small dealership's stock in the hero (the API caps a page at 100). */
const HERO_SAMPLE = 100

const PRICE_RANGES = [
  { label: 'Будь-яка ціна', min: '', max: '' },
  { label: 'До 15 000 $', min: '', max: '15000' },
  { label: '15 000 – 30 000 $', min: '15000', max: '30000' },
  { label: '30 000 – 50 000 $', min: '30000', max: '50000' },
  { label: 'Від 50 000 $', min: '50000', max: '' },
]
const rangeKey = (min, max) => `${min}-${max}`
const YEARS = Array.from({ length: 21 }, (_, i) => new Date().getFullYear() - i)
const BODY_TABS = [{ value: '', label: 'Усі' }, ...Object.entries(BODY_TYPES).map(([value, label]) => ({ value, label }))]
/** Cards after the eighth of a page share the last entrance delay. */
const MAX_STAGGER = 8

/** Newest car, stock count and lowest price for the hero, computed from the catalogue itself (undefined while loading). */
function useHeroData() {
  const [hero, setHero] = useState(undefined)
  useEffect(() => {
    let active = true
    fetchCars({ sort: 'YEAR_DESC', page: 0, size: HERO_SAMPLE })
      .then((result) => {
        if (!active) return
        const available = result.content.filter((car) => car.status === 'AVAILABLE')
        setHero({
          newest: available[0] || result.content[0] || null,
          available: available.length,
          minPrice: available.length ? Math.min(...available.map((car) => Number(car.price))) : null,
        })
      })
      .catch(() => active && setHero(null))
    return () => {
      active = false
    }
  }, [])
  return hero
}

function HeroCard({ car }) {
  return (
    <Link to={`/cars/${car.id}`} className="hero-car">
      <div className="hero-car__photo">
        {car.mainPhotoUrl ? (
          <img src={car.mainPhotoUrl} alt={`${car.brand} ${car.model}`} />
        ) : (
          <span className="muted">Немає фото</span>
        )}
        <span className="hero-car__badge badge badge--accent">Найновіше в каталозі</span>
      </div>
      <div className="hero-car__body">
        <div>
          <h2 className="hero-car__name">
            {car.brand} {car.model}
          </h2>
          <p className="muted">
            {car.year} · {formatMileage(car.mileage)}
          </p>
        </div>
        <p className="hero-car__price">{formatPrice(car.price)}</p>
      </div>
    </Link>
  )
}

/** Catalogue (FR-6): hero with live numbers, filter panel above the grid, car cards and "load more". */
export default function CatalogPage() {
  const { isManager } = useAuth()
  const location = useLocation()
  const [draft, setDraft] = useState(EMPTY_FILTERS)
  const [applied, setApplied] = useState(EMPTY_FILTERS)
  const [sort, setSort] = useState('NEWEST')
  const [brands, setBrands] = useState([])
  const [cars, setCars] = useState([])
  const [page, setPage] = useState(0)
  const [last, setLast] = useState(true)
  const [total, setTotal] = useState(0)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [loadingMore, setLoadingMore] = useState(false)
  const hero = useHeroData()
  const catalogRef = useRef(null)
  const gridRef = useRef(null)
  usePulse(gridRef, `${JSON.stringify(applied)}|${sort}`)

  useEffect(() => {
    fetchBrands().then(setBrands).catch(() => setBrands([]))
  }, [])

  // The hero button links to #catalog: scroll the grid into view (smoothly unless motion is reduced).
  useEffect(() => {
    if (location.hash === '#catalog') catalogRef.current?.scrollIntoView({ behavior: prefersReducedMotion() ? 'auto' : 'smooth' })
  }, [location.hash, location.key])

  const load = useCallback(
    async (pageToLoad) => {
      setLoading(true)
      setError('')
      try {
        const result = await fetchCars({ ...applied, sort, page: pageToLoad, size: PAGE_SIZE })
        setCars((prev) => (pageToLoad === 0 ? result.content : [...prev, ...result.content]))
        setPage(result.page)
        setLast(result.last)
        setTotal(result.totalElements)
      } catch (err) {
        setError(err.fieldErrors && Object.values(err.fieldErrors)[0] ? Object.values(err.fieldErrors)[0] : err.message)
      } finally {
        setLoading(false)
      }
    },
    [applied, sort],
  )

  useEffect(() => {
    load(0)
  }, [load])

  /** Tabs and selects apply at once; the search text is applied on submit. */
  const applyFilters = (changes) => {
    setDraft((prev) => ({ ...prev, ...changes }))
    setApplied((prev) => ({ ...prev, ...changes }))
  }

  /** "Показати ще": placeholders are appended to the grid while the next page loads. */
  const loadMore = async () => {
    setLoadingMore(true)
    await load(page + 1)
    setLoadingMore(false)
  }

  const handleSearch = (event) => {
    event.preventDefault()
    setApplied((prev) => ({ ...prev, search: draft.search }))
  }

  const handleReset = () => {
    setDraft(EMPTY_FILTERS)
    setApplied(EMPTY_FILTERS)
  }

  const handlePrice = (event) => {
    const range = PRICE_RANGES.find((r) => rangeKey(r.min, r.max) === event.target.value) || PRICE_RANGES[0]
    applyFilters({ minPrice: range.min, maxPrice: range.max })
  }

  const filtersActive = Object.values(applied).some(Boolean)
  const priceValue = rangeKey(applied.minPrice, applied.maxPrice)
  const knownRange = PRICE_RANGES.some((r) => rangeKey(r.min, r.max) === priceValue)

  return (
    <main className="page">
      <section className="hero" aria-label="Про автосалон">
        <div className="hero__text">
          <span className="badge badge--green hero__stock">
            <span className="dot" />
            {hero ? `${hero.available} авто в наявності` : 'Авто в наявності'}
          </span>
          <h1 className="hero__title">
            Тест-драйв і купівля <span className="hero__accent">без дзвінків</span>
          </h1>
          <p className="hero__lead">
            Ціни, фото й характеристики всіх авто в наявності. Запис на тест-драйв і заявка на купівлю
            онлайн, угоду оформлює менеджер.
          </p>
          <div className="actions">
            <a href="#catalog" className="btn btn--primary btn--large">
              Дивитися каталог
            </a>
            {/* Service requests are for clients; a manager would only be sent back here. */}
            {!isManager && (
              <Link to="/service/new" className="btn btn--large">
                Записатись на сервіс
              </Link>
            )}
          </div>
          <dl className="hero__stats">
            <div>
              <dt>в наявності</dt>
              <dd>{hero ? hero.available : '—'}</dd>
            </div>
            <div>
              <dt>{pluralize(brands.length, ['марка', 'марки', 'марок'])}</dt>
              <dd>{brands.length || '—'}</dd>
            </div>
            <div>
              <dt>ціна</dt>
              <dd>{hero?.minPrice != null ? `від ${formatPrice(hero.minPrice)}` : '—'}</dd>
            </div>
          </dl>
        </div>
        <div className="hero__visual">
          {hero === undefined ? <Skeleton className="hero-car--skeleton" /> : hero?.newest && <HeroCard car={hero.newest} />}
        </div>
      </section>

      <section id="catalog" ref={catalogRef} className="catalog" aria-label="Каталог">
        <div className="filters">
          <TabBar
            className="filters__tabs"
            label="Тип кузова"
            items={BODY_TABS}
            value={applied.bodyType}
            onChange={(bodyType) => applyFilters({ bodyType })}
          />
          <div className="filters__row">
            <form className="search filters__search" role="search" onSubmit={handleSearch}>
              <SearchIcon />
              <label htmlFor="catalog-search" className="visually-hidden">
                Пошук авто за маркою або моделлю
              </label>
              <input
                id="catalog-search"
                type="search"
                placeholder="Пошук авто: марка або модель"
                value={draft.search}
                onChange={(event) => setDraft((prev) => ({ ...prev, search: event.target.value }))}
              />
            </form>
            <div className="filters__selects">
              <select aria-label="Марка" value={applied.brand} onChange={(e) => applyFilters({ brand: e.target.value })}>
                <option value="">Усі марки</option>
                {brands.map((brand) => (
                  <option key={brand} value={brand}>
                    {brand}
                  </option>
                ))}
              </select>
              <select aria-label="Ціна" value={knownRange ? priceValue : ''} onChange={handlePrice}>
                {PRICE_RANGES.map((range) => (
                  <option key={range.label} value={rangeKey(range.min, range.max)}>
                    {range.label}
                  </option>
                ))}
              </select>
              <select aria-label="Рік випуску" value={applied.year} onChange={(e) => applyFilters({ year: e.target.value })}>
                <option value="">Будь-який рік</option>
                {YEARS.map((year) => (
                  <option key={year} value={year}>
                    {year}
                  </option>
                ))}
              </select>
              <select aria-label="Сортування" value={sort} onChange={(event) => setSort(event.target.value)}>
                {Object.entries(SORTS).map(([value, label]) => (
                  <option key={value} value={value}>
                    {label}
                  </option>
                ))}
              </select>
            </div>
          </div>
        </div>

        <div className="results__bar">
          <p className="muted" aria-live="polite">
            {loading && cars.length === 0
              ? 'Шукаємо автомобілі…'
              : error && cars.length === 0
                ? ''
                : `${total} ${pluralize(total, ['автомобіль', 'автомобілі', 'автомобілів'])} ${filtersActive ? 'за вашим запитом' : 'в каталозі'}`}
          </p>
          {filtersActive && (
            <button type="button" className="btn btn--ghost btn--small" onClick={handleReset}>
              Скинути фільтри
            </button>
          )}
        </div>
        <Notice>{error}</Notice>
        <div ref={gridRef} className="car-grid" aria-busy={loading}>
          {cars.map((car, index) => (
            <CarCard key={car.id} car={car} index={Math.min(index % PAGE_SIZE, MAX_STAGGER)} />
          ))}
          {loading && cars.length === 0 && <CardSkeletons count={MAX_STAGGER} />}
          {loadingMore && <CardSkeletons count={3} />}
        </div>
        {!loading && !error && cars.length === 0 && (
          <div className="empty">
            <p>Немає автомобілів, що відповідають усім фільтрам. Спробуйте розширити діапазон ціни або року.</p>
            <button type="button" className="btn btn--primary" onClick={handleReset}>
              Скинути фільтри
            </button>
          </div>
        )}
        {!loading && !last && (
          <button type="button" className="btn list-more" onClick={loadMore}>
            Показати ще
          </button>
        )}
      </section>
    </main>
  )
}
