import { api, toQuery } from './client.js'

export const createPurchase = (data) => api('/purchases', { method: 'POST', body: data })
export const fetchMyPurchases = (params) => api(`/purchases/my${toQuery(params)}`)
export const fetchPurchases = (params) => api(`/purchases${toQuery(params)}`)
export const changePurchaseStatus = (id, status) =>
  api(`/purchases/${id}/status`, { method: 'PATCH', body: { status } })

export const fetchSlots = (carId, date) => api(`/test-drives/slots${toQuery({ carId, date })}`)
export const bookTestDrive = (data) => api('/test-drives', { method: 'POST', body: data })
export const fetchMyTestDrives = (params) => api(`/test-drives/my${toQuery(params)}`)
export const fetchTestDrives = (params) => api(`/test-drives${toQuery(params)}`)
export const changeTestDriveStatus = (id, status) =>
  api(`/test-drives/${id}/status`, { method: 'PATCH', body: { status } })

export const createServiceRequest = (data) => api('/service-requests', { method: 'POST', body: data })
export const fetchMyServiceRequests = (params) => api(`/service-requests/my${toQuery(params)}`)
export const fetchServiceRequests = (params) => api(`/service-requests${toQuery(params)}`)
export const updateServiceRequest = (id, data) =>
  api(`/service-requests/${id}`, { method: 'PATCH', body: data })

export const fetchStatistics = () => api('/statistics')
