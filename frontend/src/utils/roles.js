// Page d'accueil selon le rôle : le cuisinier (et l'admin) vont au tableau de bord, le client au menu.
export function routeAccueil(role) {
  return role === 'COOK' || role === 'ADMIN' ? '/cuisine' : '/menu'
}
