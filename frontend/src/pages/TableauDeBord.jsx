import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { changerStatut, getCommandesParStatut, getFileCuisine } from '../api'
import CommandeCuisine from '../components/CommandeCuisine.jsx'
import StatistiqueStatut from '../components/StatistiqueStatut.jsx'
import { LIBELLES_STATUT } from '../utils/statuts.js'
import './TableauDeBord.css'

// Statuts qui restent dans la file de la cuisine (comme /api/commandes/file-cuisine)
const STATUTS_DANS_LA_FILE = ['EN_ATTENTE', 'EN_PREPARATION']

export default function TableauDeBord() {
  const navigate = useNavigate()
  const [commandes, setCommandes] = useState([])
  const [nbEnLivraison, setNbEnLivraison] = useState(0) // commandes au statut PRETE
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

  // « En livraison » = commandes prêtes ; un échec ici ne bloque pas le tableau de bord
  useEffect(() => {
    let annule = false
    getCommandesParStatut('PRETE')
      .then((liste) => !annule && setNbEnLivraison(liste.length))
      .catch(() => {})
    return () => {
      annule = true
    }
  }, [])

  async function avancer(commande, statut) {
    setErreur('')
    setEnCours(commande.id)
    try {
      const maj = await changerStatut(commande.id, statut)
      if (maj.statut === 'PRETE') setNbEnLivraison((n) => n + 1)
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
    <>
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
    <footer className="pied-tableau">
    <div className="barre-statistiques" aria-label="Statistiques des commandes">
      {STATUTS_DANS_LA_FILE.map((statut) => (
        <StatistiqueStatut
          key={statut}
          libelle={LIBELLES_STATUT[statut]}
          nombre={commandes.filter((c) => c.statut === statut).length}
        />
      ))}
      <StatistiqueStatut libelle="En livraison" nombre={nbEnLivraison} />
    </div>
    <nav className="barre-actions" aria-label="Actions de la carte">
      <button type="button" className="bouton-carre" onClick={() => navigate('/cuisine/plats/nouveau')}>
        Ajouter un plat à la carte
      </button>
      <button type="button" className="bouton-carre" onClick={() => navigate('/cuisine/stock')}>
        Gérer le stock
      </button>
    </nav>
    </footer>
    </>
  )
}
