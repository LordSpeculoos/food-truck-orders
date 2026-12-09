import { useCallback, useEffect, useMemo, useState } from 'react'
import { connexion, deconnexion, lireSession } from '../api'
import { definirGestionnaire401 } from '../api/client.js'
import { AuthContext } from './authContexte.js'


export function AuthProvider({ children }) {
  // Lecture synchrone du localStorage : la session est connue dès le 1er rendu,
  // donc aucune redirection à tort vers /login au rechargement de la page.
  const [session, setSession] = useState(() => lireSession())

  const login = useCallback(async (username, motDePasse) => {
    const nouvelle = await connexion(username, motDePasse)
    setSession(nouvelle)
    return nouvelle
  }, [])

  const logout = useCallback(() => {
    deconnexion()
    setSession(null)
  }, [])

  // 401 sur une requête authentifiée : le client API a déjà vidé le localStorage,
  // on vide l'état et les routes protégées redirigent vers /login.
  useEffect(() => {
    definirGestionnaire401(() => setSession(null))
    return () => definirGestionnaire401(null)
  }, [])

  const valeur = useMemo(() => ({ session, login, logout }), [session, login, logout])

  return <AuthContext.Provider value={valeur}>{children}</AuthContext.Provider>
}
