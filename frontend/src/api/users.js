import { requete } from './client.js'

export const getUtilisateurs = () => requete('/api/users')

export const getUtilisateur = (id) => requete(`/api/users/${id}`)

export const getUtilisateurParNom = (username) =>
  requete(`/api/users/by-username/${encodeURIComponent(username)}`)

// Inscription publique : crée un compte CLIENT (route sans authentification)
export const inscrire = (username, motDePasse) =>
  requete('/api/users/register', { method: 'POST', body: { username, motDePasse }, auth: false })
