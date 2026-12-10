import { useEffect, useState } from 'react'
import { Link, Navigate, useNavigate } from 'react-router-dom'
import { ApiError } from '../api'
import { useAuth } from '../context/useAuth.js'
import { routeAccueil } from '../utils/roles.js'
import './Connexion.css'

export default function Connexion() {
  const { session, login } = useAuth()
  const navigate = useNavigate()

  // Champs contrôlés
  const [username, setUsername] = useState('')
  const [motDePasse, setMotDePasse] = useState('')
  const [voirMotDePasse, setVoirMotDePasse] = useState(false)
  // États d'interface
  const [envoiEnCours, setEnvoiEnCours] = useState(false)
  const [erreur, setErreur] = useState('')
  // Secondes de blocage demandées par l'API (429) : champs et bouton désactivés, puis réactivés
  const [blocageSecondes, setBlocageSecondes] = useState(0)
  const bloque = blocageSecondes > 0

  useEffect(() => {
    if (!bloque) return undefined
    const minuteur = setTimeout(() => setBlocageSecondes(0), blocageSecondes * 1000)
    return () => clearTimeout(minuteur)
  }, [bloque, blocageSecondes])

  // Déjà connecté : pas de formulaire
  if (session) return <Navigate to={routeAccueil(session.role)} replace />

  async function soumettre(evenement) {
    evenement.preventDefault() // évite le rechargement de la page
    if (envoiEnCours || bloque) return
    setErreur('')
    setEnvoiEnCours(true)
    try {
      const nouvelle = await login(username.trim(), motDePasse)
      navigate(routeAccueil(nouvelle.role), { replace: true })
    } catch (e) {
      setMotDePasse('') // après un échec, on ne garde jamais le mot de passe saisi
      if (e instanceof ApiError && e.status === 401) {
        setErreur('Identifiants incorrects')
      } else if (e instanceof ApiError && e.status === 429) {
        setBlocageSecondes(e.retryAfter ?? 60)
        setErreur('Trop de tentatives, réessayez dans une minute')
      } else {
        setErreur('Service indisponible, réessayez plus tard')
      }
      setEnvoiEnCours(false)
    }
  }

  return (
    <section className="connexion">
      <div className="connexion__bloc">
        <h1 className="connexion__titre">Bienvenue <br></br> chez <br></br> <span className="connexion__titre-gras">Food Truck!</span></h1>
        <p className="connexion__sous-titre">
          Vous n'avez pas de compte ? <Link to="/inscription">S'inscrire</Link>
        </p>

        <form onSubmit={soumettre} className="connexion__formulaire">
          <label className="connexion__champ">
            <span>Nom d'utilisateur</span>
            <input
              type="text"
              value={username}
              onChange={(e) => setUsername(e.target.value)}
              autoComplete="username"
              required
              disabled={bloque}
            />
          </label>

          <label className="connexion__champ">
            <span className="connexion__libelle">Mot de passe</span>
            <span className="connexion__saisie">
              <input
                type={voirMotDePasse ? 'text' : 'password'}
                value={motDePasse}
                onChange={(e) => setMotDePasse(e.target.value)}
                autoComplete="current-password"
                required
                disabled={bloque}
              />
              <button
                type="button"
                className="connexion__oeil"
                aria-label={voirMotDePasse ? 'Masquer le mot de passe' : 'Afficher le mot de passe'}
                onClick={() => setVoirMotDePasse((v) => !v)}
              >
                👁
              </button>
            </span>
            {/* Après le champ dans l'ordre de tabulation ; placé sur la ligne du libellé par CSS.
                Pas encore de fonctionnalité : lien sans destination */}
            <a href="#" className="connexion__oubli" onClick={(e) => e.preventDefault()}>
              Mot de passe oublié ?
            </a>
          </label>

          {erreur && <p role="alert" className="connexion__erreur">{erreur}</p>}

          <button type="submit" className="connexion__bouton" disabled={envoiEnCours || bloque}>
            {envoiEnCours ? 'Connexion…' : 'Se connecter'}
          </button>
        </form>
      </div>
    </section>
  )
}
