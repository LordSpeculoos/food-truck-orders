import { useState } from 'react'
import { Link } from 'react-router-dom'
import { ApiError, inscrire } from '../api'

const MOT_DE_PASSE_MIN = 8

// Inscription publique : crée un compte client, puis propose de se connecter
export default function Inscription() {
  const [username, setUsername] = useState('')
  const [motDePasse, setMotDePasse] = useState('')
  const [envoiEnCours, setEnvoiEnCours] = useState(false)
  const [erreur, setErreur] = useState('')
  const [creeNom, setCreeNom] = useState('')

  async function soumettre(evenement) {
    evenement.preventDefault()
    if (envoiEnCours) return
    setErreur('')
    setEnvoiEnCours(true)
    try {
      const compte = await inscrire(username.trim(), motDePasse)
      setCreeNom(compte.username)
      setMotDePasse('')
    } catch (e) {
      // 400 : message métier renvoyé par l'API (nom pris, règles non respectées)
      setErreur(e instanceof ApiError && e.status === 400 ? e.message : 'Inscription impossible, réessayez plus tard')
      setMotDePasse('')
    } finally {
      setEnvoiEnCours(false)
    }
  }

  if (creeNom) {
    return (
      <section style={{ maxWidth: 320, margin: '4rem auto', display: 'grid', gap: '0.75rem' }}>
        <h1>Compte créé</h1>
        <p>Le compte « {creeNom} » a bien été créé.</p>
        <Link to="/login" role="button">Se connecter</Link>
      </section>
    )
  }

  return (
    <form onSubmit={soumettre} style={{ maxWidth: 320, margin: '4rem auto', display: 'grid', gap: '0.75rem' }}>
      <h1>Créer un compte</h1>

      <label>
        Nom d'utilisateur
        <input
          type="text"
          value={username}
          onChange={(e) => setUsername(e.target.value)}
          minLength={3}
          maxLength={50}
          autoComplete="username"
          required
        />
      </label>

      <label>
        Mot de passe ({MOT_DE_PASSE_MIN} caractères minimum)
        <input
          type="password"
          value={motDePasse}
          onChange={(e) => setMotDePasse(e.target.value)}
          minLength={MOT_DE_PASSE_MIN}
          autoComplete="new-password"
          required
        />
      </label>

      {erreur && <p role="alert" style={{ color: 'crimson', margin: 0 }}>{erreur}</p>}

      <button type="submit" disabled={envoiEnCours}>
        {envoiEnCours ? 'Création…' : 'Créer le compte'}
      </button>

      <Link to="/login" style={{ textAlign: 'center' }}>Retour à la connexion</Link>
    </form>
  )
}
