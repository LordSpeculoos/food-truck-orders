import { API_URL } from './config.js'
import { effacerSession, lireToken } from './session.js'

// Erreur renvoyée par l'API. Le backend répond avec un message texte (404, 400) ou vide (401, 403).
export class ApiError extends Error {
  constructor(status, message, retryAfter) {
    super(message)
    this.name = 'ApiError'
    this.status = status
    this.retryAfter = retryAfter // secondes (en-tête Retry-After, réponses 429)
  }
}

// Callback appelé sur 401 d'une requête authentifiée (enregistré par AuthProvider)
let surNonAutorise = null
export function definirGestionnaire401(fn) {
  surNonAutorise = fn
}

// Appel HTTP générique : ajoute le JWT, envoie et lit le JSON.
// options : { method, body, auth (défaut true), query }
export async function requete(chemin, { method = 'GET', body, auth = true, query } = {}) {
  const url = new URL(API_URL + chemin)
  if (query) {
    Object.entries(query).forEach(([cle, valeur]) => url.searchParams.set(cle, valeur))
  }

  const entetes = { Accept: 'application/json' }
  if (body !== undefined) entetes['Content-Type'] = 'application/json'
  if (auth) {
    const token = lireToken()
    if (token) entetes.Authorization = `Bearer ${token}`
  }

  const reponse = await fetch(url, {
    method,
    headers: entetes,
    body: body !== undefined ? JSON.stringify(body) : undefined,
  })

  // Jeton expiré ou invalide : on oublie la session côté front et on prévient l'app
  if (reponse.status === 401 && auth) {
    effacerSession()
    surNonAutorise?.()
  }

  if (!reponse.ok) {
    const message = (await reponse.text()) || reponse.statusText
    const retryAfter = Number(reponse.headers.get('Retry-After')) || undefined
    throw new ApiError(reponse.status, message, retryAfter)
  }

  if (reponse.status === 204) return null
  const texte = await reponse.text()
  return texte ? JSON.parse(texte) : null
}
