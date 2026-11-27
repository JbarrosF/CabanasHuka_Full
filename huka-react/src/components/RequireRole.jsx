import { Navigate, useLocation } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'

// Protege una ruta. Sin `roles`, basta con haber iniciado sesión.
//   <RequireRole>                      -> cualquier usuario logueado
//   <RequireRole roles={['ADMIN']}>    -> solo administradores
// OJO: esto solo oculta pantallas. La seguridad real está en el backend (403 si no corresponde).
export default function RequireRole({ roles, children }) {
  const { user, hasRole } = useAuth()
  const location = useLocation()
  if (!user) return <Navigate to="/login" replace state={{ desde: location.pathname }} />
  if (roles && !hasRole(...roles)) return <Navigate to="/" replace />
  return children
}
