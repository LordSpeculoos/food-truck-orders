import { requete } from './client.js'

export const getUtilisateurs = () => requete('/api/users')

export const getUtilisateur = (id) => requete(`/api/users/${id}`)

export const getUtilisateurParNom = (username) =>
  requete(`/api/users/by-username/${encodeURIComponent(username)}`)
