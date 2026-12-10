import { useState } from 'react'
import { LIBELLES_STATUT } from '../utils/statuts.js'
import './CommandeCuisine.css'

const SUIVANT = {
  EN_ATTENTE: { statut: 'EN_PREPARATION', libelle: 'Accepter la commande' },
  EN_PREPARATION: { statut: 'PRETE', libelle: 'Marquer prête' },
  PRETE: { statut: 'LIVREE', libelle: 'Marquer livrée' },
}

// Une commande pour la cuisine : id, contenu, et bouton vers le statut suivant (à droite).
// Tant qu'elle est en attente : badge « NEW » à gauche, et seulement le numéro + « Accepter la commande ».
export default function CommandeCuisine({ commande, onAvancer, enCours }) {
  const suivant = SUIVANT[commande.statut]
  const enAttente = commande.statut === 'EN_ATTENTE'
  // Plats cochés par le cuisinier (simple repère visuel, non enregistré)
  const [coches, setCoches] = useState(() => new Set())

  // « Marquer prête » reste bloqué tant que tous les plats ne sont pas cochés
  const toutCoche = commande.lignes.every((ligne) => coches.has(ligne.platId))
  const bloque = commande.statut === 'EN_PREPARATION' && !toutCoche

  function basculer(platId) {
    setCoches((actuels) => {
      const suivants = new Set(actuels)
      if (!suivants.delete(platId)) suivants.add(platId)
      return suivants
    })
  }

  return (
    <div className="commande-ligne">
      {enAttente && <span className="commande-cuisine__badge">NEW</span>}
      <article className="commande-cuisine">
        <div className="commande-cuisine__corps">
          <h2 className="commande-cuisine__id">Commande n°{commande.id}</h2>
          {!enAttente && (
            <>
              <p className="commande-cuisine__statut">{LIBELLES_STATUT[commande.statut]}</p>
              <ul className="commande-cuisine__lignes">
                {commande.lignes.map((ligne) => (
                  <li key={ligne.platId} className="commande-cuisine__ligne">
                    <button
                      type="button"
                      className={coches.has(ligne.platId) ? 'commande-cuisine__coche commande-cuisine__coche--active' : 'commande-cuisine__coche'}
                      aria-label={`Marquer ${ligne.nomPlat} comme fait`}
                      aria-pressed={coches.has(ligne.platId)}
                      onClick={() => basculer(ligne.platId)}
                    >
                      v
                    </button>
                    <span>
                      {ligne.quantite} × {ligne.nomPlat}
                    </span>
                  </li>
                ))}
              </ul>
            </>
          )}
        </div>
        {suivant && (
          <button
            type="button"
            className="commande-cuisine__avancer"
            disabled={enCours || bloque}
            title={bloque ? 'Veuillez valider tous les plats de la commande' : undefined}
            onClick={() => onAvancer(commande, suivant.statut)}
          >
            {suivant.libelle}
          </button>
        )}
      </article>
    </div>
  )
}
