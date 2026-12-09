import PrixBadge from './PrixBadge.jsx'
import './PlatCarte.css'

// Carte d'un plat : titre, description, prix (ou épuisé) et bouton « + »
export default function PlatCarte({ plat, onAjouter }) {
  return (
    <div className="plat-carte">
      <div className="plat-carte__texte">
        <h3 className="plat-carte__titre">{plat.nom}</h3>
        {plat.description && <p className="plat-carte__description">{plat.description}</p>}
      </div>
      <PrixBadge prix={plat.prix} disponible={plat.disponible} />
      <button
        type="button"
        className="plat-carte__ajouter"
        aria-label={`Ajouter ${plat.nom}`}
        disabled={!plat.disponible}
        onClick={() => onAjouter(plat)}
      >
        +
      </button>
    </div>
  )
}
