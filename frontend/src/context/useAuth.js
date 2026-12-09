import { useContext } from 'react'
import { AuthContext } from './authContexte.js'

export function useAuth() {
  const contexte = useContext(AuthContext)
  if (!contexte) throw new Error('useAuth doit être utilisé dans un <AuthProvider>')
  return contexte
}
