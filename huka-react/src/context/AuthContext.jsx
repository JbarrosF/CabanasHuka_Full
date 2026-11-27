import { createContext, useCallback, useContext, useEffect, useState } from 'react'
import { api } from '../api/client'
import { borrarSesion, guardarSesion, leerSesion, msHastaVencer } from '../utils/session'

const AuthContext = createContext(null)
export const useAuth = () => useContext(AuthContext)

export function AuthProvider({ children }) {
  // Al abrir el sitio se restaura la sesión guardada (si el token aún no vence).
  const [sesion, setSesion] = useState(leerSesion)
  const [aviso, setAviso] = useState('')

  const abrir = (data) => {
    const nueva = { token: data.token, user: { email: data.email, nombre: data.nombre, rol: data.rol } }
    guardarSesion(nueva)
    setSesion(nueva)
    setAviso('')
    return nueva.user
  }

  const logout = useCallback((mensaje = '') => {
    borrarSesion()
    setSesion(null)
    setAviso(mensaje)
  }, [])

  const login = async (email, password) => abrir(await api('/auth/login', { method: 'POST', body: { email, password } }))
  const registrar = async (nombre, email, password) =>
    abrir(await api('/auth/register', { method: 'POST', body: { nombre, email, password } }))

  // Cierra la sesión automáticamente cuando vence el token.
  useEffect(() => {
    if (!sesion) return
    const t = setTimeout(() => logout('Tu sesión expiró. Vuelve a ingresar.'), Math.max(msHastaVencer(sesion.token), 0))
    return () => clearTimeout(t)
  }, [sesion, logout])

  // El backend respondió 401: el token ya no sirve.
  useEffect(() => {
    const alInvalidar = () => logout('Tu sesión ya no es válida. Vuelve a ingresar.')
    window.addEventListener('huka:sesion-invalida', alInvalidar)
    return () => window.removeEventListener('huka:sesion-invalida', alInvalidar)
  }, [logout])

  // Si se cierra sesión en otra pestaña, esta pestaña también se cierra.
  useEffect(() => {
    const alCambiarStorage = (e) => {
      if (e.key === 'huka.session') setSesion(leerSesion())
    }
    window.addEventListener('storage', alCambiarStorage)
    return () => window.removeEventListener('storage', alCambiarStorage)
  }, [])

  const user = sesion?.user ?? null
  const hasRole = (...roles) => !!user && roles.includes(user.rol)
  // El rol viene del servidor (dentro del JWT firmado), ya no se deduce del dominio del correo.
  const isAdmin = hasRole('ADMIN')

  return (
    <AuthContext.Provider value={{ user, isAdmin, hasRole, login, registrar, logout, aviso }}>
      {children}
    </AuthContext.Provider>
  )
}
