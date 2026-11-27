import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { api } from '../api/client'
import { clp } from '../utils/helpers'

export default function MisReservas() {
  const [reservas, setReservas] = useState(null)
  const [error, setError] = useState('')

  const cargar = () => api('/reservas/mis').then(setReservas).catch((e) => setError(e.message))
  useEffect(() => { cargar() }, [])

  const cancelar = async (id) => {
    if (!window.confirm('¿Cancelar esta reserva?')) return
    try { await api(`/reservas/${id}/cancelar`, { method: 'PATCH' }); await cargar() } catch (e) { setError(e.message) }
  }

  return (
    <>
      <h2>Mis reservas</h2>
      {error && <p className="error-msg" role="alert">{error}</p>}
      {reservas === null && !error && <p>Cargando…</p>}
      {reservas?.length === 0 && <p>Aún no tienes reservas. <Link to="/reservar">Reserva ahora</Link>.</p>}
      {reservas?.length > 0 && (
        <table className="tabla-admin">
          <thead><tr><th>N°</th><th>Cabaña</th><th>Fechas</th><th>Total</th><th>Estado</th><th>Acción</th></tr></thead>
          <tbody>
            {reservas.map((r) => (
              <tr key={r.id}>
                <td>{r.id}</td><td>{r.cabanaNombre}</td><td>{r.checkin} → {r.checkout}</td><td>{clp(r.total)}</td>
                <td>{r.estado}</td>
                <td>{r.estado !== 'CANCELADA' && <button type="button" className="btn" onClick={() => cancelar(r.id)}>Cancelar</button>}</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </>
  )
}
