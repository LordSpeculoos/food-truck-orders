// Règles de la file cuisine, sans React : elles sont pures et testables seules.

// Statuts qui restent dans la file de la cuisine (comme /api/commandes/file-cuisine)
export const STATUTS_DANS_LA_FILE = ['EN_ATTENTE', 'EN_PREPARATION']

// Intègre une commande reçue dans la file (réponse du PATCH ou message WebSocket).
// Idempotent : la même commande appliquée deux fois donne le même résultat, donc aucun double comptage.
export function appliquerCommande(commandes, commande) {
  if (!STATUTS_DANS_LA_FILE.includes(commande.statut)) {
    return commandes.filter((c) => c.id !== commande.id) // prête ou livrée : sort de la file
  }
  if (commandes.some((c) => c.id === commande.id)) {
    return commandes.map((c) => (c.id === commande.id ? commande : c))
  }
  return [...commandes, commande].sort((a, b) => a.id - b.id) // nouvelle commande, plus anciennes d'abord
}

// Met à jour l'ensemble des commandes « en livraison » (statut PRETE). Retourne un nouveau Set.
export function appliquerEnLivraison(ids, commande) {
  const suivants = new Set(ids)
  if (commande.statut === 'PRETE') suivants.add(commande.id)
  else suivants.delete(commande.id)
  return suivants
}
