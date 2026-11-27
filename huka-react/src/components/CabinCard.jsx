import { Link } from 'react-router-dom'
import { clp } from '../utils/helpers'

export default function CabinCard({ cabin }) {
  return (
    <article className="cabin-card">
      <img src={cabin.image} alt={cabin.name} loading="lazy" />
      <div className="cabin-card-body">
        <h3>{cabin.name}</h3>
        <p>{cabin.capacity}</p>
        <p><strong>{clp(cabin.price)}</strong> por noche</p>
        <div className="acciones">
          <Link to={`/cabanas#${cabin.id}`} className="btn">Ver</Link>
          <Link to={`/reservar?cabana=${cabin.id}`} className="btn btn-reservar">Reservar</Link>
        </div>
      </div>
    </article>
  )
}
