import { requete } from './client.js'
import { effacerSession, enregistrerSession, lireSession } from './session.js'

// POST /api/auth/login : enregistre le token et les infos de l'utilisateur
export async function connexion(username, motDePasse) {
  const reponse = await requete('/api/auth/login', {
    method: 'POST',
    body: { username, motDePasse },
    auth: false,
  })
  const session = {
    token: reponse.token,
    id: reponse.id,
    username: reponse.username,
    role: reponse.role,
  }
  enregistrerSession(session)
  return session
}

// POST /api/users/register : crée un compte client (le rôle est toujours CLIENT côté serveur)
export function inscription(username, motDePasse) {
  return requete('/api/users/register', {
    method: 'POST',
    body: { username, motDePasse },
    auth: false,
  })
}

export function deconnexion() {
  effacerSession()
}

export function sessionCourante() {
  return lireSession()
}
