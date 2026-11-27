// Muestra "cargando" o el error de red mientras se esperan datos del backend.
export default function Estado({ loading, error, onReintentar }) {
  if (loading) return <p>Cargando…</p>
  if (error) {
    return (
      <p className="error-msg" role="alert">
        {error} {onReintentar && <button type="button" className="link-btn" onClick={onReintentar}>Reintentar</button>}
      </p>
    )
  }
  return null
}
