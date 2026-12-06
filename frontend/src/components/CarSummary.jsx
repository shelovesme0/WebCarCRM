import { formatMileage, formatPrice } from '../utils/format.js'

/** Compact row with the car being ordered, shown at the top of the purchase and test-drive forms. */
export default function CarSummary({ car }) {
  return (
    <div className="car-summary">
      {car.photoUrls?.[0] && <img src={car.photoUrls[0]} alt={`${car.brand} ${car.model}`} />}
      <div className="car-summary__info">
        <h2>
          {car.brand} {car.model}
        </h2>
        <p className="muted">
          {car.year} · {formatMileage(car.mileage)}
        </p>
      </div>
      <p className="car-summary__price">{formatPrice(car.price)}</p>
    </div>
  )
}
