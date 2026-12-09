import { useEffect, useState } from 'react'
import { useParams } from 'react-router-dom'
import { getCommande, STATUTS_COMMANDE } from '../api'
import StatutBox from '../components/StatutBox.jsx'
import TempsLivraison from '../components/TempsLivraison.jsx'

const LIBELLES = {
  EN_ATTENTE: 'En attente',
  EN_PREPARATION: 'En préparation',
  PRETE: 'Prête',
  LIVREE: 'Livrée',
}

export default function Suivi() {
  const { id } = useParams()
  const [statut, setStatut] = useState(null)
  const [erreur, setErreur] = useState('')

  // Lecture unique du statut ; le temps réel (websocket) viendra plus tard
  useEffect(() => {
    let annule = false
    getCommande(id)
      .then((commande) => !annule && setStatut(commande.statut))
      .catch(() => !annule && setErreur('Impossible de charger la commande'))
    return () => {
      annule = true
    }
  }, [id])

  const rangActuel = STATUTS_COMMANDE.indexOf(statut)

  return (
    <section style={{ maxWidth: 480, margin: '0 auto', padding: '0 1rem', width: '100%', boxSizing: 'border-box' }}>
      <h1>Suivi de la commande</h1>
      <TempsLivraison />
      {erreur && <p role="alert" style={{ color: 'crimson' }}>{erreur}</p>}
      <div style={{ display: 'grid', gap: '0.75rem' }}>
        {STATUTS_COMMANDE.map((s, rang) => (
          <StatutBox key={s} libelle={LIBELLES[s]} atteint={rangActuel >= rang} />
        ))}
      </div>
    </section>
  )
}
