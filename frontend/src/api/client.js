const TOKEN_KEY = 'webcarcrm.token'

/** Error returned by the API: HTTP status, message and per-field messages from the server. */
export class ApiError extends Error {
  constructor(status, message, fieldErrors = {}) {
    super(message)
    this.status = status
    this.fieldErrors = fieldErrors
  }
}

export function getToken() {
  try {
    return localStorage.getItem(TOKEN_KEY)
  } catch {
    return null
  }
}

export function setToken(token) {
  try {
    if (token) localStorage.setItem(TOKEN_KEY, token)
    else localStorage.removeItem(TOKEN_KEY)
  } catch {
    // storage unavailable: the session just will not survive a reload
  }
}

/** Called when the server answers 401 for a request that carried a token (expired session). */
let onUnauthorized = () => {}
export function setUnauthorizedHandler(handler) {
  onUnauthorized = handler
}

/** Builds a query string, skipping empty values. */
export function toQuery(params) {
  const query = new URLSearchParams()
  Object.entries(params).forEach(([key, value]) => {
    if (value !== undefined && value !== null && value !== '') query.set(key, value)
  })
  const text = query.toString()
  return text ? `?${text}` : ''
}

/**
 * Message for an error response without our JSON body. 502–504 come from the proxy
 * (Vite in development, Render in production) when the backend is down or restarting.
 */
function fallbackMessage(status) {
  if (status >= 502 && status <= 504) return 'Сервер недоступний. Спробуйте пізніше'
  if (status >= 500) return 'Помилка сервера. Спробуйте пізніше'
  return 'Не вдалося виконати запит'
}

/** fetch wrapper: adds the JWT, sends/reads JSON and converts error responses to {@link ApiError}. */
export async function api(path, { method = 'GET', body } = {}) {
  const token = getToken()
  const headers = {}
  if (body !== undefined) headers['Content-Type'] = 'application/json'
  if (token) headers.Authorization = `Bearer ${token}`

  let response
  try {
    response = await fetch(`/api${path}`, {
      method,
      headers,
      body: body === undefined ? undefined : JSON.stringify(body),
    })
  } catch {
    throw new ApiError(0, 'Сервер недоступний. Спробуйте пізніше')
  }

  if (response.status === 204) return null
  let data = null
  try {
    data = await response.json()
  } catch {
    // empty or non-JSON body
  }
  if (!response.ok) {
    if (response.status === 401 && token) onUnauthorized()
    throw new ApiError(
      response.status,
      data?.message || fallbackMessage(response.status),
      data?.fieldErrors || {},
    )
  }
  return data
}
