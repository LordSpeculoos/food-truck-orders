// Session de l'utilisateur connecté, conservée dans le localStorage du navigateur.
const CLE = 'foodtruck.session'

export function lireSession() {
  try {
    return JSON.parse(localStorage.getItem(CLE)) ?? null
  } catch {
    return null
  }
}

export function enregistrerSession(session) {
  localStorage.setItem(CLE, JSON.stringify(session))
}

export function effacerSession() {
  localStorage.removeItem(CLE)
}

export function lireToken() {
  return lireSession()?.token ?? null
}
