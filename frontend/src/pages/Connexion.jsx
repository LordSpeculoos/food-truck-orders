import { useState } from 'react'
import { Navigate, useNavigate } from 'react-router-dom'
import { ApiError } from '../api'
import { useAuth } from '../context/useAuth.js'
import { routeAccueil } from '../utils/roles.js'

export default function Connexion() {
  const { session, login } = useAuth()
  const navigate = useNavigate()

  // Champs contrôlés
  const [username, setUsername] = useState('')
  const [motDePasse, setMotDePasse] = useState('')
  // États d'interface
  const [envoiEnCours, setEnvoiEnCours] = useState(false)
  const [erreur, setErreur] = useState('')

  // Déjà connecté : pas de formulaire
  if (session) return <Navigate to={routeAccueil(session.role)} replace />

  async function soumettre(evenement) {
    evenement.preventDefault() // évite le rechargement de la page
    if (envoiEnCours) return
    setErreur('')
    setEnvoiEnCours(true)
    try {
      const nouvelle = await login(username.trim(), motDePasse)
      navigate(routeAccueil(nouvelle.role), { replace: true })
    } catch (e) {
      setErreur(
        e instanceof ApiError && e.status === 401
          ? 'Identifiants incorrects'
          : 'Service indisponible, réessayez plus tard',
      )
      setEnvoiEnCours(false)
    }
  }

  return (
    <form onSubmit={soumettre} style={{ maxWidth: 320, margin: '4rem auto', display: 'grid', gap: '0.75rem' }}>
      <h1>Connexion</h1>

      <label>
        Nom d'utilisateur
        <input
          type="text"
          value={username}
          onChange={(e) => setUsername(e.target.value)}
          autoComplete="username"
          required
        />
      </label>

      <label>
        Mot de passe
        <input
          type="password"
          value={motDePasse}
          onChange={(e) => setMotDePasse(e.target.value)}
          autoComplete="current-password"
          required
        />
      </label>

      {erreur && <p role="alert" style={{ color: 'crimson', margin: 0 }}>{erreur}</p>}

      <button type="submit" disabled={envoiEnCours}>
        {envoiEnCours ? 'Connexion…' : 'Se connecter'}
      </button>
    </form>
  )
}
