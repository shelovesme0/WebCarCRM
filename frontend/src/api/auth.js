import { api } from './client.js'

export const register = (data) => api('/auth/register', { method: 'POST', body: data })
export const login = (data) => api('/auth/login', { method: 'POST', body: data })
export const getProfile = () => api('/users/me')
export const updateProfile = (data) => api('/users/me', { method: 'PUT', body: data })
