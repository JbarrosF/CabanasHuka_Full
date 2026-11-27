import { getToken, borrarSesion } from '../utils/session'

const BASE = import.meta.env.VITE_API_URL || 'http://localhost:8080/api'

export class ApiError extends Error {
  constructor(status, message) {
    super(message)
    this.status = status
  }
}

// Todas las llamadas al backend pasan por aquí:
// 1) agrega "Authorization: Bearer <token>" si hay sesión
// 2) convierte los errores del servidor en ApiError con un mensaje legible
// 3) si el servidor responde 401 con una sesión guardada (token vencido o inválido), la cierra
export async function api(path, { method = 'GET', body } = {}) {
  const token = getToken()
  let res
  try {
    res = await fetch(`${BASE}${path}`, {
      method,
      headers: {
        ...(body !== undefined && { 'Content-Type': 'application/json' }),
        ...(token && { Authorization: `Bearer ${token}` }),
      },
      body: body !== undefined ? JSON.stringify(body) : undefined,
    })
  } catch {
    throw new ApiError(0, 'No se pudo conectar con el servidor. ¿Está encendido el backend?')
  }

  if (res.status === 204) return null
  const data = await res.json().catch(() => null)

  if (!res.ok) {
    if (res.status === 401 && token) {
      borrarSesion()
      window.dispatchEvent(new Event('huka:sesion-invalida'))
    }
    throw new ApiError(res.status, data?.mensaje || 'Ocurrió un error inesperado')
  }
  return data
}
