import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { getMenu } from '../api'
import PlatCarte from '../components/PlatCarte.jsx'
import QuantitePlat from '../components/QuantitePlat.jsx'
import './Menu.css'

export default function Menu() {
  const navigate = useNavigate()
  const [plats, setPlats] = useState([])
  const [chargement, setChargement] = useState(true)
  const [erreur, setErreur] = useState('')
  // Quantités choisies : { [platId]: nombre }
  const [quantites, setQuantites] = useState({})

  useEffect(() => {
    let annule = false
    getMenu()
      .then((liste) => !annule && setPlats(liste))
      .catch(() => !annule && setErreur('Impossible de charger le menu'))
      .finally(() => !annule && setChargement(false))
    return () => {
      annule = true
    }
  }, [])

  const aDesPlats = Object.keys(quantites).length > 0

  function ajouter(plat) {
    setQuantites((q) => ({ ...q, [plat.id]: (q[plat.id] ?? 0) + 1 }))
  }

  function retirer(plat) {
    setQuantites((q) => {
      const { [plat.id]: courante = 0, ...autres } = q
      return courante > 1 ? { ...q, [plat.id]: courante - 1 } : autres
    })
  }

  return (
    <>
      <section style={{ padding: '0 1rem 1rem' }}>
        <h1>Menu du jour</h1>
        {chargement && <p>Chargement…</p>}
        {erreur && <p role="alert" style={{ color: 'crimson' }}>{erreur}</p>}
        <ul className="menu-liste">
          {plats.map((plat) => (
            <li key={plat.id} className="menu-ligne">
              <PlatCarte plat={plat} onAjouter={ajouter} />
              <QuantitePlat nom={plat.nom} quantite={quantites[plat.id] ?? 0} onRetirer={() => retirer(plat)} />
            </li>
          ))}
        </ul>
      </section>
      <button
        type="button"
        className="bouton-valider"
        disabled={!aDesPlats}
        onClick={() => navigate('/paiement', { state: { quantites } })}
      >
        Valider la commande
      </button>
    </>
  )
}
