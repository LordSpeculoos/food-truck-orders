import { useNavigate } from 'react-router-dom'
import CommandeCuisine from '../components/CommandeCuisine.jsx'
import StatistiqueStatut from '../components/StatistiqueStatut.jsx'
import { useFileCuisine } from '../hooks/useFileCuisine.js'
import { LIBELLES_STATUT } from '../utils/statuts.js'
import { STATUTS_DANS_LA_FILE } from '../utils/fileCuisine.js'
import './TableauDeBord.css'

export default function TableauDeBord() {
  const navigate = useNavigate()
  const { commandes, idsEnLivraison, chargement, erreur, enCours, avancer } = useFileCuisine()

  return (
    <>
    <section style={{ maxWidth: 720, margin: '0 auto', padding: '0 1rem', width: '100%', boxSizing: 'border-box' }}>
      <h1>Tableau de bord cuisine</h1>
      {chargement && <p>Chargement…</p>}
      {erreur && <p role="alert" style={{ color: 'crimson' }}>{erreur}</p>}
      {!chargement && !erreur && commandes.length === 0 && <p>Aucune commande en cours</p>}
      <div style={{ display: 'grid', gap: '0.75rem' }}>
        {commandes.map((commande) => (
          <CommandeCuisine
            key={commande.id}
            commande={commande}
            onAvancer={avancer}
            enCours={enCours === commande.id}
          />
        ))}
      </div>
    </section>
    <footer className="pied-tableau">
    <div className="barre-statistiques" aria-label="Statistiques des commandes">
      {STATUTS_DANS_LA_FILE.map((statut) => (
        <StatistiqueStatut
          key={statut}
          libelle={LIBELLES_STATUT[statut]}
          nombre={commandes.filter((c) => c.statut === statut).length}
        />
      ))}
      <StatistiqueStatut libelle="En livraison" nombre={idsEnLivraison.size} />
    </div>
    <nav className="barre-actions" aria-label="Actions de la carte">
      <button type="button" className="bouton-carre" onClick={() => navigate('/cuisine/plats/nouveau')}>
        Ajouter un plat à la carte
      </button>
      <button type="button" className="bouton-carre" onClick={() => navigate('/cuisine/stock')}>
        Gérer le stock
      </button>
    </nav>
    </footer>
    </>
  )
}
