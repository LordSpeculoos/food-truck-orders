import './QuantitePlat.css'

// « x2 » + bouton « - ». Rien n'est affiché tant que la quantité est inférieure à 1.
export default function QuantitePlat({ nom, quantite, onRetirer }) {
  if (quantite < 1) return null

  return (
    <div className="quantite-plat">
      <span className="quantite-plat__valeur">x{quantite}</span>
      <button
        type="button"
        className="quantite-plat__retirer"
        aria-label={`Retirer ${nom}`}
        onClick={onRetirer}
      >
        −
      </button>
    </div>
  )
}
