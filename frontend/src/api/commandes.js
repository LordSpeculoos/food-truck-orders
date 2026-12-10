import { requete } from './client.js'

// Passer une commande. lignes : [{ platId, quantite }]
// userId doit être celui de l'utilisateur connecté (un client ne peut commander que pour lui-même)
export const passerCommande = (userId, lignes) =>
  requete('/api/commandes', { method: 'POST', body: { userId, lignes } })

export const getCommande = (id) => requete(`/api/commandes/${id}`)

// File de la cuisine (cuisinier ou admin)
export const getFileCuisine = () => requete('/api/commandes/file-cuisine')

// Commandes d'un seul statut (cuisinier ou admin), les plus anciennes d'abord
export const getCommandesParStatut = (statut) => requete(`/api/commandes/statut/${statut}`)

export const getHistorique = (userId) => requete(`/api/commandes/utilisateurs/${userId}`)

// statut : 'EN_ATTENTE' | 'EN_PREPARATION' | 'PRETE' | 'LIVREE' (cuisinier ou admin)
export const changerStatut = (id, statut) =>
  requete(`/api/commandes/${id}/statut`, { method: 'PATCH', body: { statut } })

export const STATUTS_COMMANDE = ['EN_ATTENTE', 'EN_PREPARATION', 'PRETE', 'LIVREE']
