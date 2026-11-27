import useCabanas from '../hooks/useCabanas'
import Slider from '../components/Slider'
import CabinCard from '../components/CabinCard'
import Chatbot from '../components/Chatbot'
import Estado from '../components/Estado'

export default function Home() {
  const { cabins, loading, error, recargar } = useCabanas()
  const slides = cabins.map((c) => ({ image: c.image, caption: c.name }))
  return (
    <>
      <section className="hero">
        <h2>Tu refugio soñado en medio de la naturaleza</h2>
        <p>Disfruta de la comodidad, tranquilidad y paisajes únicos que Cabañas Huka tiene para ti.</p>
      </section>
      <Estado loading={loading} error={error} onReintentar={recargar} />
      {slides.length > 0 && <Slider slides={slides} />}
      <div className="cards">
        {cabins.map((c) => <CabinCard key={c.id} cabin={c} />)}
      </div>
      <section className="media-box" style={{ marginTop: 20 }}>
        <h3>¿Tienes dudas?</h3>
        <Chatbot />
      </section>
    </>
  )
}
