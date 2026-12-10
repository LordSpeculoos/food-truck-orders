import { Outlet } from 'react-router-dom'
import { useAuth } from '../context/useAuth.js'
import BoutonDeconnexion from './BoutonDeconnexion.jsx'

export default function MiseEnPage() {
  const { session } = useAuth()

  return (
    <>
      <header style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', padding: '0.5rem 1rem' }}>
        <strong>Food Truck</strong>
        <span>
          {session?.username} <BoutonDeconnexion />
        </span>
      </header>
      <main style={{ flex: 1, display: 'flex', flexDirection: 'column' }}>
        <Outlet />
      </main>
    </>
  )
}
