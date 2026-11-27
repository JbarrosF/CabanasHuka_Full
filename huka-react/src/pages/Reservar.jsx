import { useState } from 'react'
import { useSearchParams } from 'react-router-dom'
import useCabanas from '../hooks/useCabanas'
import { useAuth } from '../context/AuthContext'
import { api } from '../api/client'
import Field from '../components/Field'
import Estado from '../components/Estado'
import { emailValido, abrirWhatsApp, clp } from '../utils/helpers'

const hoy = () => new Date(Date.now() - new Date().getTimezoneOffset() * 60000).toISOString().slice(0, 10)
const calcNoches = (a, b) => (a && b ? Math.round((new Date(b) - new Date(a)) / 86400000) : 0)

export default function Reservar() {
  const [params] = useSearchParams()
  const { user } = useAuth()
  const { cabins, loading, error, recargar } = useCabanas()
  const [f, setF] = useState({
    nombre: user?.nombre || '', email: user?.email || '', telefono: '',
    checkin: '', checkout: '', cabana: params.get('cabana') || '', personas: '',
  })
  const [errores, setErrores] = useState({})
  const [errorServidor, setErrorServidor] = useState('')
  const [enviando, setEnviando] = useState(false)
  const [enviado, setEnviado] = useState(false)
  const set = (e) => setF({ ...f, [e.target.name]: e.target.value })

  if (loading || error || cabins.length === 0) return <Estado loading={loading} error={error} onReintentar={recargar} />

  const cabana = cabins.find((c) => c.id === f.cabana) ?? cabins[0]
  const noches = calcNoches(f.checkin, f.checkout)
  const total = noches > 0 ? noches * cabana.price : 0

  // Validación rápida en el navegador (mejor experiencia). El backend vuelve a validar todo.
  const validar = () => {
    const e = {}
    const p = Number(f.personas)
    if (!f.nombre.trim()) e.nombre = 'Ingresa tu nombre'
    if (!emailValido(f.email)) e.email = 'Ingresa un correo válido, por ejemplo nombre@correo.cl'
    if (!/^\d{9}$/.test(f.telefono.trim())) e.telefono = 'Ingresa exactamente 9 números'
    if (!f.checkin || f.checkin < hoy()) e.checkin = 'Elige una fecha desde hoy'
    if (noches < 1) e.checkout = 'La salida debe ser posterior a la llegada'
    if (!p || p < 1) e.personas = 'Ingresa al menos 1 persona'
    else if (p > cabana.maxGuests) e.personas = `${cabana.name} admite hasta ${cabana.maxGuests} personas`
    return e
  }

  const enviar = async (ev) => {
    ev.preventDefault()
    setErrorServidor('')
    const err = validar()
    setErrores(err)
    if (Object.keys(err).length) return
    setEnviando(true)
    try {
      // 1) se guarda la reserva en la base de datos (el servidor calcula el total real)
      const r = await api('/reservas', {
        method: 'POST',
        body: {
          cabanaId: cabana.dbId, nombre: f.nombre.trim(), email: f.email.trim(),
          telefono: f.telefono.trim(), checkin: f.checkin, checkout: f.checkout, personas: Number(f.personas),
        },
      })
      // 2) se avisa al negocio por WhatsApp, como antes
      abrirWhatsApp([
        `Hola Cabañas Huka, quiero confirmar mi reserva N° ${r.id}:`,
        `- Nombre: ${r.nombre}`,
        `- Teléfono: +56${r.telefono}`,
        `- Cabaña: ${r.cabanaNombre}`,
        `- Llegada: ${r.checkin} / Salida: ${r.checkout} (${r.noches} noches)`,
        `- Huéspedes: ${r.personas}`,
        `- Total: ${clp(r.total)}`,
      ])
      setEnviado(true)
    } catch (e) {
      setErrorServidor(e.message)
    } finally {
      setEnviando(false)
    }
  }

  return (
    <>
      <h2>Reservar</h2>
      <form onSubmit={enviar} noValidate>
        <Field label="Nombre completo" id="nombre" error={errores.nombre}>
          <input id="nombre" name="nombre" value={f.nombre} onChange={set} />
        </Field>
        <Field label="Correo electrónico" id="email" error={errores.email}>
          <input id="email" name="email" type="email" value={f.email} onChange={set} />
        </Field>
        <Field label="Teléfono (+56)" id="telefono" error={errores.telefono}>
          <input id="telefono" name="telefono" type="tel" maxLength="9" placeholder="912345678" value={f.telefono} onChange={set} />
        </Field>
        <div className="fila">
          <Field label="Check-in" id="checkin" error={errores.checkin}>
            <input id="checkin" name="checkin" type="date" min={hoy()} value={f.checkin} onChange={set} />
          </Field>
          <Field label="Check-out" id="checkout" error={errores.checkout}>
            <input id="checkout" name="checkout" type="date" min={f.checkin || hoy()} value={f.checkout} onChange={set} />
          </Field>
        </div>
        <Field label="Cabaña" id="cabana">
          <select id="cabana" name="cabana" value={cabana.id} onChange={set}>
            {cabins.map((c) => (
              <option key={c.id} value={c.id} disabled={c.estado === 'RESERVADA'}>
                {c.name} ({c.capacity}){c.estado === 'RESERVADA' ? ' - no disponible' : ''}
              </option>
            ))}
          </select>
        </Field>
        <Field label="Cantidad de personas" id="personas" error={errores.personas}>
          <input id="personas" name="personas" type="number" min="1" max={cabana.maxGuests} value={f.personas} onChange={set} />
        </Field>
        <p className="total">
          Total reserva: {clp(total)}
          {noches > 0 && <small> ({noches} {noches === 1 ? 'noche' : 'noches'} × {clp(cabana.price)})</small>}
        </p>
        <button type="submit" className="btn btn-reservar" disabled={enviando}>{enviando ? 'Enviando…' : 'Reservar'}</button>
        {errorServidor && <span className="error-msg" role="alert">{errorServidor}</span>}
        {enviado && <p className="exito-msg">Reserva registrada. Abrimos WhatsApp para que confirmes con el encargado.</p>}
      </form>
    </>
  )
}
