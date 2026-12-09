const formatPrix = new Intl.NumberFormat('fr-FR', { style: 'currency', currency: 'EUR' })

// Boîte affichant le prix, ou « Épuisé » si le plat n'est plus disponible
export default function PrixBadge({ prix, disponible }) {
  return (
    <span className={disponible ? 'prix-badge' : 'prix-badge prix-badge--epuise'}>
      {disponible ? formatPrix.format(prix) : 'Épuisé'}
    </span>
  )
}
