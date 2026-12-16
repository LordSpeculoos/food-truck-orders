import { useEffect } from 'react'
import { Navigate, useLocation, useNavigate } from 'react-router-dom'

const DUREE_FAUX_PAIEMENT = 2000

// Faux paiement : la commande est déjà enregistrée (page Menu). On attend 2 secondes, puis on va au suivi.
export default function Paiement() {
  const navigate = useNavigate()
  const { state } = useLocation()
  const commande = state?.commande

  useEffect(() => {
    if (!commande) return
    const minuteur = setTimeout(() => navigate(`/suivi/${commande.id}`, { replace: true }), DUREE_FAUX_PAIEMENT)
    return () => clearTimeout(minuteur)
  }, [commande, navigate])

  // Accès direct à l'URL sans commande en cours
  if (!commande) return <Navigate to="/menu" replace />

  return (
    <div
      role="status"
      style={{ flex: 1, display: 'flex', flexDirection: 'column', alignItems: 'center', justifyContent: 'center', gap: '1rem' }}
    >
      {/* Icône placeholder */}
      <span aria-hidden="true" style={{ fontSize: '4rem' }}>💳</span>
      <p>Paiement en cours de validation...</p>
    </div>
  )
}
