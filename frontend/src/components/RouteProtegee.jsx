import { Navigate, Outlet } from 'react-router-dom'
import { useAuth } from '../context/useAuth.js'
import { routeAccueil } from '../utils/roles.js'

// Garde de routes : `roles` (optionnel) restreint l'accès à certains rôles.
export default function RouteProtegee({ roles }) {
  const { session } = useAuth()

  if (!session) return <Navigate to="/login" replace />
  if (roles && !roles.includes(session.role)) {
    return <Navigate to={routeAccueil(session.role)} replace />
  }
  return <Outlet />
}
