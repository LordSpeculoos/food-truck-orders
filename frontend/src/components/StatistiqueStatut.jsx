import './StatistiqueStatut.css'

// Une statistique : libellé du statut et nombre de commandes (ex. « En attente : 1 »)
export default function StatistiqueStatut({ libelle, nombre }) {
  return (
    <div className="statistique-statut">
      {libelle} : <strong>{nombre}</strong>
    </div>
  )
}
