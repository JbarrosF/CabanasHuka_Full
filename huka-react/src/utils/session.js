// Manejo de la sesión en el navegador.
// Se guarda { token, user } en localStorage para que sobreviva a recargas y a cerrar la pestaña.
// (Alternativa más estricta: sessionStorage, que se borra al cerrar la pestaña.)
const KEY = 'huka.session'

// Lee el payload del JWT. Solo sirve para saber cuándo vence (UX);
// la validación real de la firma SIEMPRE la hace el servidor.
export function leerPayload(token) {
  try {
    const base64 = token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/')
    return JSON.parse(decodeURIComponent(escape(atob(base64))))
  } catch {
    return null
  }
}

export const msHastaVencer = (token) => {
  const p = leerPayload(token)
  return p?.exp ? p.exp * 1000 - Date.now() : 0
}

export function guardarSesion(sesion) {
  localStorage.setItem(KEY, JSON.stringify(sesion))
}

export function borrarSesion() {
  localStorage.removeItem(KEY)
}

// Devuelve la sesión guardada o null si no existe, está corrupta o el token ya venció.
export function leerSesion() {
  try {
    const s = JSON.parse(localStorage.getItem(KEY))
    if (!s?.token || !s?.user) return null
    if (msHastaVencer(s.token) <= 0) {
      borrarSesion()
      return null
    }
    return s
  } catch {
    return null
  }
}

export const getToken = () => leerSesion()?.token ?? null
