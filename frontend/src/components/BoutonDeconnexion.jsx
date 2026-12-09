import { useNavigate } from 'react-router-dom'
import { useAuth } from '../context/useAuth.js'

export default function BoutonDeconnexion() {
  const { logout } = useAuth()
  const navigate = useNavigate()

  function deconnecter() {
    logout()
    navigate('/login', { replace: true })
  }

  return (
    <button type="button" onClick={deconnecter}>
      Déconnexion
    </button>
  )
}
