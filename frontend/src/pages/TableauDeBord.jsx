import { useCallback, useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { changerStatut, getCommandesParStatut, getFileCuisine } from '../api'
import CommandeCuisine from '../components/CommandeCuisine.jsx'
import StatistiqueStatut from '../components/StatistiqueStatut.jsx'
import { useAbonnement } from '../hooks/useAbonnement.js'
import { LIBELLES_STATUT } from '../utils/statuts.js'
import './TableauDeBord.css'

// Statuts qui restent dans la file de la cuisine (comme /api/commandes/file-cuisine)
const STATUTS_DANS_LA_FILE = ['EN_ATTENTE', 'EN_PREPARATION']

export default function TableauDeBord() {
  const navigate = useNavigate()
  const [commandes, setCommandes] = useState([])
  const [idsEnLivraison, setIdsEnLivraison] = useState(() => new Set()) // commandes au statut PRETE
  const [chargement, setChargement] = useState(true)
  const [erreur, setErreur] = useState('')
  const [enCours, setEnCours] = useState(null) // id de la commande en cours de mise à jour

  // Chargement initial de la file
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
      .then((liste) => !annule && setIdsEnLivraison(new Set(liste.map((c) => c.id))))
      .catch(() => {})
    return () => {
      annule = true
    }
  }, [])

  // Intègre une commande reçue (réponse du PATCH ou message WebSocket). Idempotent : la même commande
  // appliquée deux fois donne le même résultat, donc aucun double comptage.
  const appliquer = useCallback((commande) => {
    setCommandes((liste) => {
      if (!STATUTS_DANS_LA_FILE.includes(commande.statut)) {
        return liste.filter((c) => c.id !== commande.id) // prête ou livrée : sort de la file
      }
      if (liste.some((c) => c.id === commande.id)) {
        return liste.map((c) => (c.id === commande.id ? commande : c))
      }
      return [...liste, commande].sort((a, b) => a.id - b.id) // nouvelle commande, plus anciennes d'abord
    })
    setIdsEnLivraison((ids) => {
      const suivants = new Set(ids)
      if (commande.statut === 'PRETE') suivants.add(commande.id)
      else suivants.delete(commande.id)
      return suivants
    })
  }, [])

  // Relecture silencieuse après une (re)connexion, pour rattraper les messages manqués
  const synchroniser = useCallback(() => {
    getFileCuisine().then(setCommandes).catch(() => {})
    getCommandesParStatut('PRETE')
      .then((liste) => setIdsEnLivraison(new Set(liste.map((c) => c.id))))
      .catch(() => {})
  }, [])

  // Temps réel : nouvelles commandes et changements de statut
  useAbonnement('/topic/cuisine', { onMessage: appliquer, onConnexion: synchroniser })

  async function avancer(commande, statut) {
    setErreur('')
    setEnCours(commande.id)
    try {
      const maj = await changerStatut(commande.id, statut)
      appliquer(maj)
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
      <StatistiqueStatut libelle="En livraison" nombre={idsEnLivraison.size} />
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
