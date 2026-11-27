import { useCallback, useEffect, useState } from 'react'
import { api } from '../api/client'

// Traduce la respuesta del backend a la forma que ya usaban los componentes (id = código legible).
const adaptar = (c) => ({
  id: c.codigo,
  dbId: c.id,
  name: c.nombre,
  capacity: c.capacidad,
  maxGuests: c.maxHuespedes,
  price: c.precio,
  description: c.descripcion,
  services: c.servicios,
  image: c.imagen,
  estado: c.estado, // DISPONIBLE | RESERVADA
})

export default function useCabanas() {
  const [cabins, setCabins] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  const cargar = useCallback(async () => {
    setLoading(true)
    setError('')
    try {
      setCabins((await api('/cabanas')).map(adaptar))
    } catch (e) {
      setError(e.message)
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => { cargar() }, [cargar])

  return { cabins, loading, error, recargar: cargar }
}
