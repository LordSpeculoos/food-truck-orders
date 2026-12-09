import { useEffect, useState } from 'react'
import { changerStatut, getFileCuisine } from '../api'
import CommandeCuisine from '../components/CommandeCuisine.jsx'

// Statuts qui restent dans la file de la cuisine (comme /api/commandes/file-cuisine)
const STATUTS_DANS_LA_FILE = ['EN_ATTENTE', 'EN_PREPARATION']

export default function TableauDeBord() {
  const [commandes, setCommandes] = useState([])
  const [chargement, setChargement] = useState(true)
  const [erreur, setErreur] = useState('')
  const [enCours, setEnCours] = useState(null) // id de la commande en cours de mise à jour

  // Lecture unique ; le temps réel (websocket) viendra plus tard
  useEffect(() => {
    let annule = false
    getFileCuisine()
      .then((liste) => !annule && setCommandes(liste))
      .catch(() => !annule && setErreur('Impossible de charger les commandes'))
      .finally(() => !annule && setChargement(false))
    return () => {
      annule = true
    }
  }, [])

  async function avancer(commande, statut) {
    setErreur('')
    setEnCours(commande.id)
    try {
      const maj = await changerStatut(commande.id, statut)
      setCommandes((liste) =>
        STATUTS_DANS_LA_FILE.includes(maj.statut)
          ? liste.map((c) => (c.id === maj.id ? maj : c))
          : liste.filter((c) => c.id !== maj.id), // prête : sort de la file
      )
    } catch {
      setErreur('Impossible de changer le statut')
    } finally {
      setEnCours(null)
    }
  }

  return (
    <section style={{ maxWidth: 720, margin: '0 auto', padding: '0 1rem', width: '100%', boxSizing: 'border-box' }}>
      <h1>Tableau de bord cuisine</h1>
      {chargement && <p>Chargement…</p>}
      {erreur && <p role="alert" style={{ color: 'crimson' }}>{erreur}</p>}
      {!chargement && !erreur && commandes.length === 0 && <p>Aucune commande en cours</p>}
      <div style={{ display: 'grid', gap: '0.75rem' }}>
        {commandes.map((commande) => (
          <CommandeCuisine
            key={commande.id}
            commande={commande}
            onAvancer={avancer}
            enCours={enCours === commande.id}
          />
        ))}
      </div>
    </section>
  )
}
