import { requete } from './client.js'

// Réservé à l'admin
export const creerCuisinier = (username, motDePasse) =>
  requete('/api/admin/cuisiniers', { method: 'POST', body: { username, motDePasse } })

export const listerCuisiniers = () => requete('/api/admin/cuisiniers')
