import { api, toQuery } from './client.js'

export const fetchCars = (params) => api(`/cars${toQuery(params)}`)
export const fetchBrands = () => api('/cars/brands')
export const fetchCar = (id) => api(`/cars/${id}`)
export const createCar = (data) => api('/cars', { method: 'POST', body: data })
export const updateCar = (id, data) => api(`/cars/${id}`, { method: 'PUT', body: data })
export const deleteCar = (id) => api(`/cars/${id}`, { method: 'DELETE' })
