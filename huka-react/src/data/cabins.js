// Las cabañas (nombre, precio, fotos, etc.) ahora vienen de la base de datos vía GET /api/cabanas.
// Aquí solo queda el catálogo de iconos de servicios: el backend guarda las claves (wifi, tv...).
export const SERVICES = {
  wifi: { icon: '📶', label: 'WiFi' },
  tv: { icon: '📺', label: 'TV' },
  cocina: { icon: '🍳', label: 'Cocina completa' },
  chimenea: { icon: '🔥', label: 'Chimenea' },
  tinaja: { icon: '♨️', label: 'Tinaja caliente' },
  parrilla: { icon: '🥩', label: 'Parrilla' },
  estacionamiento: { icon: '🚗', label: 'Estacionamiento' },
}
