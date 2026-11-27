import { useEffect, useState } from 'react'
import useCabanas from '../hooks/useCabanas'
import { useAuth } from '../context/AuthContext'
import { api } from '../api/client'
import Estado from '../components/Estado'
import { clp } from '../utils/helpers'

export default function Admin() {
  const { user } = useAuth()
  const { cabins, loading, error, recargar } = useCabanas()
  const [reservas, setReservas] = useState([])
  const [errorReservas, setErrorReservas] = useState('')

  const cargarReservas = () =>
    api('/reservas').then(setReservas).catch((e) => setErrorReservas(e.message))

  useEffect(() => { cargarReservas() }, [])

  const accion = async (fn) => {
    setErrorReservas('')
    try { await fn() } catch (e) { setErrorReservas(e.message) }
  }

  const cambiarCabana = (c) => accion(async () => {
    await api(`/cabanas/${c.dbId}/estado`, { method: 'PATCH', body: { estado: c.estado === 'DISPONIBLE' ? 'RESERVADA' : 'DISPONIBLE' } })
    await recargar()
  })

  const cambiarReserva = (id, estado) => accion(async () => {
    await api(`/reservas/${id}/estado`, { method: 'PATCH', body: { estado } })
    await cargarReservas()
  })

  const borrarReserva = (id) => {
    if (!window.confirm('¿Eliminar esta reserva definitivamente?')) return
    accion(async () => { await api(`/reservas/${id}`, { method: 'DELETE' }); await cargarReservas() })
  }

  return (
    <>
      <h2>Panel de administración</h2>
      <p>Bienvenido/a {user.nombre || user.email}</p>
      {errorReservas && <p className="error-msg" role="alert">{errorReservas}</p>}

      <h3>Estado de las cabañas</h3>
      <Estado loading={loading} error={error} onReintentar={recargar} />
      <table className="tabla-admin">
        <thead><tr><th>Cabaña</th><th>Estado</th><th>Capacidad</th><th>Acción</th></tr></thead>
        <tbody>
          {cabins.map((c) => (
            <tr key={c.id}>
              <td>{c.name}</td>
              <td className={c.estado === 'DISPONIBLE' ? 'ok' : 'no'}>{c.estado === 'DISPONIBLE' ? 'Disponible' : 'Reservada'}</td>
              <td>{c.capacity}</td>
              <td><button type="button" className="btn" onClick={() => cambiarCabana(c)}>Cambiar estado</button></td>
            </tr>
          ))}
        </tbody>
      </table>

      <h3 style={{ marginTop: 24 }}>Reservas recibidas</h3>
      {reservas.length === 0 ? <p>Aún no hay reservas.</p> : (
        <table className="tabla-admin">
          <thead><tr><th>N°</th><th>Cliente</th><th>Cabaña</th><th>Fechas</th><th>Total</th><th>Estado</th><th>Acción</th></tr></thead>
          <tbody>
            {reservas.map((r) => (
              <tr key={r.id}>
                <td>{r.id}</td>
                <td>{r.nombre}<br /><small>{r.email}</small></td>
                <td>{r.cabanaNombre}</td>
                <td>{r.checkin} → {r.checkout}</td>
                <td>{clp(r.total)}</td>
                <td>
                  <select value={r.estado} onChange={(e) => cambiarReserva(r.id, e.target.value)} aria-label={`Estado de la reserva ${r.id}`}>
                    <option value="PENDIENTE">Pendiente</option>
                    <option value="CONFIRMADA">Confirmada</option>
                    <option value="CANCELADA">Cancelada</option>
                  </select>
                </td>
                <td><button type="button" className="btn" onClick={() => borrarReserva(r.id)}>Eliminar</button></td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </>
  )
}
