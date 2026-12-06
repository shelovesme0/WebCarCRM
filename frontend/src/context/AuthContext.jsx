import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react'
import { getProfile, login as loginRequest } from '../api/auth.js'
import { getToken, setToken, setUnauthorizedHandler } from '../api/client.js'

const AuthContext = createContext(null)

/** Keeps the current user and JWT; restores the session from the stored token on load. */
export function AuthProvider({ children }) {
  const [user, setUser] = useState(null)
  const [loading, setLoading] = useState(() => Boolean(getToken()))

  const logout = useCallback(() => {
    setToken(null)
    setUser(null)
  }, [])

  useEffect(() => {
    setUnauthorizedHandler(logout)
    if (!getToken()) return
    getProfile()
      .then(setUser)
      .catch(logout)
      .finally(() => setLoading(false))
  }, [logout])

  const login = useCallback(async (credentials) => {
    const result = await loginRequest(credentials)
    setToken(result.token)
    setUser(result.user)
    return result.user
  }, [])

  const value = useMemo(
    () => ({
      user,
      loading,
      isManager: user?.role === 'MANAGER',
      isClient: user?.role === 'CLIENT',
      login,
      logout,
      setUser,
    }),
    [user, loading, login, logout],
  )
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

// eslint-disable-next-line react-refresh/only-export-components
export function useAuth() {
  return useContext(AuthContext)
}
