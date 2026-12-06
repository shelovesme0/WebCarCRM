import { Link } from 'react-router-dom'
import { CAR_STATUSES, FUEL_TYPES, TRANSMISSIONS } from '../utils/labels.js'
import { formatMileage, formatPrice } from '../utils/format.js'
import StatusBadge from './StatusBadge.jsx'

/**
 * Car card in the catalogue grid: 16:10 photo, name and price in one row, four spec chips.
 * {@code index} (0..8) staggers the entrance animation.
 */
export default function CarCard({ car, index = 0 }) {
  const name = `${car.brand} ${car.model}`
  return (
    <Link to={`/cars/${car.id}`} className="car-card" style={{ '--i': index }}>
      <div className="car-card__photo">
        {car.mainPhotoUrl ? (
          <img src={car.mainPhotoUrl} alt={name} loading="lazy" />
        ) : (
          <span className="muted">Немає фото</span>
        )}
        {car.status !== 'AVAILABLE' && (
          <span className="car-card__status">
            <StatusBadge status={car.status} labels={CAR_STATUSES} />
          </span>
        )}
      </div>
      <div className="car-card__body">
        <div className="car-card__head">
          <h3 className="car-card__name">{name}</h3>
          <p className="car-card__price">{formatPrice(car.price)}</p>
        </div>
        <ul className="chips" aria-label="Характеристики">
          <li className="chip">{car.year}</li>
          <li className="chip">{formatMileage(car.mileage)}</li>
          <li className="chip">{FUEL_TYPES[car.fuelType]}</li>
          <li className="chip">{TRANSMISSIONS[car.transmission]}</li>
        </ul>
      </div>
    </Link>
  )
}
