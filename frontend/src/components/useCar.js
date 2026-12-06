import { useEffect, useState } from 'react'
import { fetchCar } from '../api/cars.js'

const NOT_FOUND = { car: null, error: 'Автомобіль не знайдено' }

/** Loads one car; returns {car, error}. Both null while loading. */
export function useCar(id) {
  const [state, setState] = useState({ car: null, error: null })
  // A hand-typed URL like /cars/abc is "not found" for the user, not a malformed request.
  const validId = /^[1-9]\d{0,17}$/.test(String(id))
  useEffect(() => {
    if (!validId) return undefined
    let active = true
    fetchCar(id)
      .then((car) => active && setState({ car, error: null }))
      .catch((error) => active && setState({ car: null, error: error.message }))
    return () => {
      active = false
    }
  }, [id, validId])
  return validId ? state : NOT_FOUND
}
