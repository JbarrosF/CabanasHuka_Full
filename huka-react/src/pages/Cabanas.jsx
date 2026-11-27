import { useEffect } from 'react'
import { Link, useLocation } from 'react-router-dom'
import useCabanas from '../hooks/useCabanas'
import Estado from '../components/Estado'
import ServiceIcons from '../components/ServiceIcons'
import { clp } from '../utils/helpers'

export default function Cabanas() {
  const { hash } = useLocation()
  const { cabins, loading, error, recargar } = useCabanas()

  useEffect(() => {
    if (hash) document.getElementById(hash.slice(1))?.scrollIntoView()
  }, [hash, cabins])

  return (
    <>
      <h2>Elige tu cabaña ideal</h2>
      <Estado loading={loading} error={error} onReintentar={recargar} />
      {cabins.map((c) => (
        <article key={c.id} id={c.id} className="cabin-detail">
          <img src={c.image} alt={c.name} loading="lazy" />
          <div>
            <h3>{c.name}</h3>
            <p>{c.capacity}</p>
            <p>{c.description}</p>
            <ServiceIcons keys={c.services} />
            <p><strong>{clp(c.price)}</strong> por noche</p>
            {c.estado === 'RESERVADA' && <p className="no">No disponible por ahora</p>}
            <Link to={`/reservar?cabana=${c.id}`} className="btn btn-reservar">Reservar esta cabaña</Link>
          </div>
        </article>
      ))}
    </>
  )
}
