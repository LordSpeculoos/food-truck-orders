import { API_URL } from './config.js'
import { effacerSession, lireToken } from './session.js'

// Délai maximum d'une requête (réponse et lecture du corps). Au-delà, requete() rejette avec DelaiDepasse.
const DELAI_REQUETE_MS = 10000

// Erreur renvoyée par l'API. Le backend répond avec un message texte (404, 400) ou vide (401, 403).
export class ApiError extends Error {
  constructor(status, message, retryAfter, code) {
    super(message)
    this.name = 'ApiError'
    this.status = status
    this.retryAfter = retryAfter // secondes (en-tête Retry-After, réponses 429)
    this.code = code // code métier, ex. OPERATION_INVALIDE (corps JSON { statut, code, message })
  }
}

// Pas de réponse de l'API dans le délai imparti
export class DelaiDepasse extends Error {
  constructor() {
    super('Délai dépassé')
    this.name = 'DelaiDepasse'
  }
}

// Callback appelé sur 401 d'une requête authentifiée (enregistré par AuthProvider)
let surNonAutorise = null
export function definirGestionnaire401(fn) {
  surNonAutorise = fn
}

// Appel HTTP générique : ajoute le JWT, envoie et lit le JSON.
// options : { method, body, auth (défaut true), query, timeout (ms, défaut 10 s) }
export async function requete(chemin, { method = 'GET', body, auth = true, query, timeout = DELAI_REQUETE_MS } = {}) {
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

  // Le minuteur annule la requête (réponse et corps) si l'API ne répond pas à temps
  const controleur = new AbortController()
  const minuteur = setTimeout(() => controleur.abort(), timeout)
  try {
    const reponse = await fetch(url, {
      method,
      headers: entetes,
      body: body !== undefined ? JSON.stringify(body) : undefined,
      signal: controleur.signal,
    })

    // Jeton expiré ou invalide : on oublie la session côté front et on prévient l'app
    if (reponse.status === 401 && auth) {
      effacerSession()
      surNonAutorise?.()
    }

    if (!reponse.ok) {
      const texte = await reponse.text()
      const retryAfter = Number(reponse.headers.get('Retry-After')) || undefined
      // Corps JSON d'erreur de l'API : on garde le message lisible et le code métier
      let message = texte || reponse.statusText
      let code
      try {
        const corps = JSON.parse(texte)
        if (corps?.message) {
          message = corps.message
          code = corps.code
        }
      } catch {
        // Corps texte brut (404, 400 ...) : le texte suffit
      }
      throw new ApiError(reponse.status, message, retryAfter, code)
    }

    if (reponse.status === 204) return null
    const texte = await reponse.text()
    return texte ? JSON.parse(texte) : null
  } catch (e) {
    // Annulation par le minuteur : fetch ou la lecture du corps lève une erreur d'annulation
    if (controleur.signal.aborted && !(e instanceof ApiError)) throw new DelaiDepasse()
    throw e
  } finally {
    clearTimeout(minuteur)
  }
}
