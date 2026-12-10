import { useEffect, useState } from 'react'
import { useParams } from 'react-router-dom'
import { getCommande, STATUTS_COMMANDE, validerLivraison } from '../api'
import { useAbonnement } from '../hooks/useAbonnement.js'
import StatutBox from '../components/StatutBox.jsx'
import TempsLivraison from '../components/TempsLivraison.jsx'
import '../components/StatutBox.css'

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
  const [validationEnCours, setValidationEnCours] = useState(false)

  // Statut au chargement de la page
  useEffect(() => {
    let annule = false
    getCommande(id)
      .then((commande) => !annule && setStatut(commande.statut))
      .catch(() => !annule && setErreur('Impossible de charger la commande'))
    return () => {
      annule = true
    }
  }, [id])

  // Temps réel : le statut change dès que la cuisine fait avancer la commande.
  // À chaque (re)connexion on relit la commande, pour rattraper un message manqué.
  useAbonnement(`/topic/commandes/${id}`, {
    onMessage: (commande) => setStatut(commande.statut),
    onConnexion: () => {
      getCommande(id)
        .then((commande) => setStatut(commande.statut))
        .catch(() => {})
    },
  })

  async function validerReception() {
    setErreur('')
    setValidationEnCours(true)
    try {
      const commande = await validerLivraison(id)
      setStatut(commande.statut)
    } catch {
      setErreur('Impossible de valider la livraison')
    } finally {
      setValidationEnCours(false)
    }
  }

  const rangActuel = STATUTS_COMMANDE.indexOf(statut)

  return (
    <section style={{ maxWidth: 480, margin: '0 auto', padding: '0 1rem', width: '100%', boxSizing: 'border-box' }}>
      <h1>Suivi de la commande</h1>
      <TempsLivraison />
      {erreur && <p role="alert" style={{ color: 'crimson' }}>{erreur}</p>}
      <div style={{ display: 'grid', gap: '0.75rem' }}>
        {STATUTS_COMMANDE.map((s, rang) =>
          // « Livrée » est remplacé par un bouton tant que le client n'a pas confirmé la réception
          s === 'LIVREE' && statut !== 'LIVREE' ? (
            <button
              key={s}
              type="button"
              className="bouton-livraison"
              disabled={statut !== 'PRETE' || validationEnCours}
              onClick={validerReception}
            >
              Valider la livraison
            </button>
          ) : (
            <StatutBox key={s} libelle={LIBELLES[s]} atteint={rangActuel >= rang} />
          ),
        )}
      </div>
    </section>
  )
}
