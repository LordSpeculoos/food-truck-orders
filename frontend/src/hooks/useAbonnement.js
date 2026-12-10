import { useEffect, useRef } from 'react'
import { creerClientTempsReel } from '../api'

// Reçoit en direct les messages (JSON) d'une destination STOMP tant que le composant est affiché.
// - onMessage(contenu) : à chaque message reçu
// - onConnexion() : à la connexion et à chaque reconnexion (utile pour rattraper les messages manqués)
export function useAbonnement(destination, { onMessage, onConnexion }) {
  // Les rappels les plus récents, sans rouvrir la connexion à chaque rendu
  const rappels = useRef({ onMessage, onConnexion })
  useEffect(() => {
    rappels.current = { onMessage, onConnexion }
  })

  useEffect(() => {
    const client = creerClientTempsReel()
    // Rappelé après chaque reconnexion : l'abonnement doit être refait à chaque fois
    client.onConnect = () => {
      rappels.current.onConnexion?.()
      client.subscribe(destination, (message) => rappels.current.onMessage(JSON.parse(message.body)))
    }
    client.activate()
    return () => {
      client.deactivate()
    }
  }, [destination])
}
