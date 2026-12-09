import './StatutBox.css'

// Une box par statut : verte une fois le statut atteint
export default function StatutBox({ libelle, atteint }) {
  return (
    <div className={atteint ? 'statut-box statut-box--atteint' : 'statut-box'}>
      {libelle}
    </div>
  )
}
