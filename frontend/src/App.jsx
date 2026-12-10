import './App.css'
import { Navigate, Route, Routes } from 'react-router-dom'
import MiseEnPage from './components/MiseEnPage.jsx'
import RouteProtegee from './components/RouteProtegee.jsx'
import { useAuth } from './context/useAuth.js'
import AjouterPlat from './pages/AjouterPlat.jsx'
import Connexion from './pages/Connexion.jsx'
import Inscription from './pages/Inscription.jsx'
import GererStock from './pages/GererStock.jsx'
import Menu from './pages/Menu.jsx'
import Paiement from './pages/Paiement.jsx'
import Panier from './pages/Panier.jsx'
import Suivi from './pages/Suivi.jsx'
import TableauDeBord from './pages/TableauDeBord.jsx'
import { routeAccueil } from './utils/roles.js'

function Accueil() {
  const { session } = useAuth()
  return <Navigate to={session ? routeAccueil(session.role) : '/login'} replace />
}

function App() {
  return (
    <Routes>
      {/* Publique */}
      <Route path="/login" element={<Connexion />} />
      <Route path="/inscription" element={<Inscription />} />

      {/* Utilisateurs connectés */}
      <Route element={<RouteProtegee />}>
        {/* Écran plein page, sans en-tête */}
        <Route path="/paiement" element={<Paiement />} />
        <Route element={<MiseEnPage />}>
          <Route path="/menu" element={<Menu />} />
          <Route path="/panier" element={<Panier />} />
          <Route path="/suivi/:id" element={<Suivi />} />
        </Route>
      </Route>

      {/* Cuisinier (et admin) */}
      <Route element={<RouteProtegee roles={['COOK', 'ADMIN']} />}>
        <Route element={<MiseEnPage />}>
          <Route path="/cuisine" element={<TableauDeBord />} />
          <Route path="/cuisine/plats/nouveau" element={<AjouterPlat />} />
          <Route path="/cuisine/stock" element={<GererStock />} />
        </Route>
      </Route>

      <Route path="*" element={<Accueil />} />
    </Routes>
  )
}

export default App
