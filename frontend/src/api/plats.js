import { requete } from './client.js'

// Menu : tous les plats, les épuisés ont disponible=false (tout utilisateur connecté)
export const getMenu = () => requete('/api/plats')

// Tous les plats, y compris les indisponibles (cuisine)
export const getTousLesPlats = () => requete('/api/plats/tous')

export const getPlat = (id) => requete(`/api/plats/${id}`)

// Cuisinier ou admin. plat : { nom, description, prix }
export const creerPlat = (plat) => requete('/api/plats', { method: 'POST', body: plat })

export const modifierPlat = (id, plat) => requete(`/api/plats/${id}`, { method: 'PUT', body: plat })

// Met le plat en ligne ou hors menu sans le supprimer
export const changerDisponibilite = (id, disponible) =>
  requete(`/api/plats/${id}/disponibilite`, { method: 'PATCH', query: { disponible } })
