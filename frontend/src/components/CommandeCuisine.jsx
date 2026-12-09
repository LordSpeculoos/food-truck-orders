import './CommandeCuisine.css'

const SUIVANT = {
  EN_ATTENTE: { statut: 'EN_PREPARATION', libelle: 'Passer en préparation' },
  EN_PREPARATION: { statut: 'PRETE', libelle: 'Marquer prête' },
  PRETE: { statut: 'LIVREE', libelle: 'Marquer livrée' },
}

const LIBELLES = {
  EN_ATTENTE: 'En attente',
  EN_PREPARATION: 'En préparation',
  PRETE: 'Prête',
  LIVREE: 'Livrée',
}

// Une commande pour la cuisine : id, contenu, et bouton vers le statut suivant (à droite)
export default function CommandeCuisine({ commande, onAvancer, enCours }) {
  const suivant = SUIVANT[commande.statut]

  return (
    <article className="commande-cuisine">
      <div className="commande-cuisine__corps">
        <h2 className="commande-cuisine__id">Commande n°{commande.id}</h2>
        <p className="commande-cuisine__statut">{LIBELLES[commande.statut]}</p>
        <ul className="commande-cuisine__lignes">
          {commande.lignes.map((ligne) => (
            <li key={ligne.platId}>
              {ligne.quantite} × {ligne.nomPlat}
            </li>
          ))}
        </ul>
      </div>
      {suivant && (
        <button
          type="button"
          className="commande-cuisine__avancer"
          disabled={enCours}
          onClick={() => onAvancer(commande, suivant.statut)}
        >
          {suivant.libelle}
        </button>
      )}
    </article>
  )
}
