import { Client } from '@stomp/stompjs'
import { API_URL } from './config.js'
import { lireToken } from './session.js'

// Le endpoint STOMP de l'API : /ws, en WebSocket natif (http -> ws, https -> wss)
const URL_WEBSOCKET = API_URL.replace(/^http/, 'ws') + '/ws'

// Client STOMP authentifié. Le JWT est relu à chaque (re)connexion, et la reconnexion est automatique.
export function creerClientTempsReel() {
  const client = new Client({
    brokerURL: URL_WEBSOCKET,
    reconnectDelay: 5000,
  })
  client.beforeConnect = () => {
    client.connectHeaders = { Authorization: `Bearer ${lireToken()}` }
  }
  return client
}
