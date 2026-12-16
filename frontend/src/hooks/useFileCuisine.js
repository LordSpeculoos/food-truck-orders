import { useCallback, useEffect, useState } from 'react'
import { changerStatut, getCommandesParStatut, getFileCuisine } from '../api'
import { useAbonnement } from './useAbonnement.js'
import { appliquerCommande, appliquerEnLivraison } from '../utils/fileCuisine.js'

// État et actions du tableau de bord cuisine : file des commandes, « en livraison », temps réel.
// Ne contient aucun rendu : le composant appelle ce hook et affiche le résultat.
export function useFileCuisine() {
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

  // Intègre une commande reçue dans la file et dans « en livraison »
  const appliquer = useCallback((commande) => {
    setCommandes((liste) => appliquerCommande(liste, commande))
    setIdsEnLivraison((ids) => appliquerEnLivraison(ids, commande))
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

  // Change le statut d'une commande et intègre la réponse
  const avancer = useCallback(async (commande, statut) => {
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
  }, [appliquer])

  return { commandes, idsEnLivraison, chargement, erreur, enCours, avancer }
}
