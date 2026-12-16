import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { ApiError, DelaiDepasse, getMenu, passerCommande } from '../api'
import PlatCarte from '../components/PlatCarte.jsx'
import QuantitePlat from '../components/QuantitePlat.jsx'
import { useAuth } from '../context/useAuth.js'
import './Menu.css'

// Retire les quantités des plats qui ne sont plus disponibles dans le menu rechargé
function retirerIndisponibles(quantites, plats) {
  const disponibles = new Set(plats.filter((p) => p.disponible).map((p) => String(p.id)))
  return Object.fromEntries(Object.entries(quantites).filter(([platId]) => disponibles.has(platId)))
}

// Message affiché au client : celui de l'API (ex. « Le plat n'est pas disponible : Burger »), sans le code technique
function messageErreur(e) {
  if (e instanceof DelaiDepasse) return 'Connexion trop longue, réessayez'
  return (e instanceof ApiError && e.message) || "La commande n'a pas pu être enregistrée"
}

export default function Menu() {
  const navigate = useNavigate()
  const { session } = useAuth()
  const [plats, setPlats] = useState([])
  const [chargement, setChargement] = useState(true)
  const [erreur, setErreur] = useState('')
  // Quantités choisies : { [platId]: nombre }
  const [quantites, setQuantites] = useState({})
  const [envoi, setEnvoi] = useState(false)
  // Erreur renvoyée à la validation de la commande, affichée au-dessus du bouton
  const [erreurCommande, setErreurCommande] = useState(null)

  // Chargement du menu, et rechargement après une erreur de commande (les plats épuisés se mettent à jour)
  function chargerMenu() {
    return getMenu()
      .then((liste) => {
        setPlats(liste)
        setQuantites((q) => retirerIndisponibles(q, liste))
        setErreur('')
      })
      .catch(() => setErreur('Impossible de charger le menu'))
  }

  useEffect(() => {
    let annule = false
    getMenu()
      .then((liste) => {
        if (annule) return
        setPlats(liste)
      })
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

  // La disponibilité est vérifiée par l'API au moment de valider : si un plat a été épuisé entre-temps, on l'affiche
  async function valider() {
    setErreurCommande(null)
    setEnvoi(true)
    const lignes = Object.entries(quantites).map(([platId, quantite]) => ({
      platId: Number(platId),
      quantite,
    }))
    try {
      const commande = await passerCommande(session.id, lignes)
      navigate('/paiement', { state: { commande } })
    } catch (e) {
      setErreurCommande(messageErreur(e))
      setEnvoi(false)
      chargerMenu()
    }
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
      <div className="menu-pied">
        {erreurCommande && (
          <p role="alert" className="menu-erreur">{erreurCommande}</p>
        )}
        <button
          type="button"
          className="bouton-valider"
          disabled={!aDesPlats || envoi}
          onClick={valider}
        >
          {envoi ? 'Envoi de la commande…' : 'Valider la commande'}
        </button>
      </div>
    </>
  )
}
