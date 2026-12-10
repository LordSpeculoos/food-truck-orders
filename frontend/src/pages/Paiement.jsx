import { useEffect, useRef, useState } from 'react'
import { Link, Navigate, useLocation, useNavigate } from 'react-router-dom'
import { passerCommande } from '../api'
import { useAuth } from '../context/useAuth.js'

const DUREE_FAUX_PAIEMENT = 2000

// Faux paiement : 2 secondes d'attente, pendant lesquelles la commande est envoyée à l'API
export default function Paiement() {
  const navigate = useNavigate()
  const { session } = useAuth()
  const { state } = useLocation()
  const quantites = state?.quantites
  const [erreur, setErreur] = useState('')
  // La requête n'est lancée qu'une fois (StrictMode rejoue les effets en développement)
  const envoi = useRef(null)

  useEffect(() => {
    if (!quantites) return
    if (!envoi.current) {
      const lignes = Object.entries(quantites).map(([platId, quantite]) => ({
        platId: Number(platId),
        quantite,
      }))
      envoi.current = passerCommande(session.id, lignes)
    }
    let annule = false
    const attente = new Promise((resolve) => setTimeout(resolve, DUREE_FAUX_PAIEMENT))
    Promise.all([envoi.current, attente])
      .then(([commande]) => !annule && navigate(`/suivi/${commande.id}`, { replace: true }))
      .catch((e) => !annule && setErreur(e.message || 'La commande a échoué'))
    return () => {
      annule = true
    }
  }, [quantites, session.id, navigate])

  // Accès direct à l'URL sans commande en cours
  if (!quantites) return <Navigate to="/menu" replace />

  return (
    <div
      role="status"
      style={{ flex: 1, display: 'flex', flexDirection: 'column', alignItems: 'center', justifyContent: 'center', gap: '1rem' }}
    >
      {/* Icône placeholder */}
      <span aria-hidden="true" style={{ fontSize: '4rem' }}>💳</span>
      {erreur ? (
        <>
          <p role="alert" style={{ color: 'crimson' }}>La commande n'a pas pu être enregistrée : {erreur}</p>
          <Link to="/menu">Retour au menu</Link>
        </>
      ) : (
        <p>Paiement en cours de validation...</p>
      )}
    </div>
  )
}
