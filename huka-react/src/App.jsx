import { Routes, Route } from 'react-router-dom'
import Navbar from './components/Navbar'
import Footer from './components/Footer'
import RequireRole from './components/RequireRole'
import Home from './pages/Home'
import Nosotros from './pages/Nosotros'
import Cabanas from './pages/Cabanas'
import Contacto from './pages/Contacto'
import Reservar from './pages/Reservar'
import Login from './pages/Login'
import Admin from './pages/Admin'
import MisReservas from './pages/MisReservas'

export default function App() {
  return (
    <>
      <Navbar />
      <main>
        <Routes>
          <Route path="/" element={<Home />} />
          <Route path="/nosotros" element={<Nosotros />} />
          <Route path="/cabanas" element={<Cabanas />} />
          <Route path="/contacto" element={<Contacto />} />
          <Route path="/reservar" element={<Reservar />} />
          <Route path="/login" element={<Login />} />
          <Route path="/mis-reservas" element={<RequireRole><MisReservas /></RequireRole>} />
          <Route path="/admin" element={<RequireRole roles={['ADMIN']}><Admin /></RequireRole>} />
          <Route path="*" element={<p>Esta página no existe.</p>} />
        </Routes>
      </main>
      <Footer />
    </>
  )
}
