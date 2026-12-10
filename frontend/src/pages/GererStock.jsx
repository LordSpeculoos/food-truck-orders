import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { changerDisponibilite, getTousLesPlats } from '../api'
import PlatCarte from '../components/PlatCarte.jsx'
import './Menu.css'

export default function GererStock() {
  const [plats, setPlats] = useState([])
  const [chargement, setChargement] = useState(true)
  const [erreur, setErreur] = useState('')

  useEffect(() => {
    let annule = false
    getTousLesPlats()
      .then((liste) => !annule && setPlats(liste))
      .catch(() => !annule && setErreur('Impossible de charger les plats'))
      .finally(() => !annule && setChargement(false))
    return () => {
      annule = true
    }
  }, [])

  function remplacer(id, modification) {
    setPlats((liste) => liste.map((p) => (p.id === id ? { ...p, ...modification } : p)))
  }

  // Application immédiate : l'écran change tout de suite, et revient en arrière si l'API refuse
  async function basculer(plat) {
    const disponible = !plat.disponible
    setErreur('')
    remplacer(plat.id, { disponible })
    try {
      remplacer(plat.id, await changerDisponibilite(plat.id, disponible))
    } catch {
      remplacer(plat.id, { disponible: plat.disponible })
      setErreur(`Impossible de modifier « ${plat.nom} »`)
    }
  }

  return (
    <section style={{ padding: '0 1rem 1rem' }}>
      <p style={{ margin: 0, textAlign: 'left' }}>
        <Link to="/cuisine">← Tableau de bord</Link>
      </p>
      <h1>Gérer le stock</h1>
      {chargement && <p>Chargement…</p>}
      {erreur && <p role="alert" style={{ color: 'crimson' }}>{erreur}</p>}
      {!chargement && plats.length === 0 && !erreur && <p>Aucun plat à la carte</p>}
      <ul className="menu-liste">
        {plats.map((plat) => (
          <li key={plat.id} className="menu-ligne">
            <PlatCarte
              plat={plat}
              action={
                <button type="button" className="plat-carte__stock" onClick={() => basculer(plat)}>
                  {plat.disponible ? 'Marquer épuisé' : 'Remettre en vente'}
                </button>
              }
            />
          </li>
        ))}
      </ul>
    </section>
  )
}
