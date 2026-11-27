import { useEffect, useRef, useState } from 'react'

const norm = (s) => s.toLowerCase().normalize('NFD').replace(/[\u0300-\u036f]/g, '')

function responder(texto) {
  const t = norm(texto)
  if (/precio|valor|reserva/.test(t)) return 'Puedes cotizar e iniciar tu reserva en la sección "Reservar" del menú superior.'
  if (/ubicacion|donde|llegar/.test(t)) return 'Estamos en Pucón, Región de La Araucanía. En "Contacto" encontrarás el mapa.'
  if (/contacto|telefono|whatsapp/.test(t)) return 'Escríbenos por WhatsApp al +56 9 8180 0828 o desde la sección "Contacto".'
  return '¡Gracias por escribirnos! Un encargado de Cabañas Huka te responderá a la brevedad.'
}

export default function Chatbot() {
  const [msgs, setMsgs] = useState([{ de: 'bot', texto: '¡Hola! 🌲 ¿Tienes dudas sobre ubicación, servicios o reservas en Pucón?' }])
  const [texto, setTexto] = useState('')
  const fin = useRef(null)

  useEffect(() => { fin.current?.scrollIntoView({ block: 'nearest' }) }, [msgs])

  const enviar = (e) => {
    e.preventDefault()
    const t = texto.trim()
    if (!t) return
    setMsgs((m) => [...m, { de: 'user', texto: t }])
    setTexto('')
    setTimeout(() => setMsgs((m) => [...m, { de: 'bot', texto: responder(t) }]), 600)
  }

  return (
    <div className="chat-box">
      <div className="chat-header">🤖 Asistente virtual Huka</div>
      <div className="chat-messages" aria-live="polite">
        {msgs.map((m, i) => <p key={i} className={m.de === 'bot' ? 'bot-msg' : 'user-msg'}>{m.texto}</p>)}
        <span ref={fin} />
      </div>
      <form className="chat-input-area" onSubmit={enviar}>
        <input value={texto} onChange={(e) => setTexto(e.target.value)} placeholder="Escribe tu consulta aquí..." aria-label="Tu consulta" />
        <button type="submit">Enviar</button>
      </form>
    </div>
  )
}
