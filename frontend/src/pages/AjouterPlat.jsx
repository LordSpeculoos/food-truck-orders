import { useState } from 'react'
import { Link } from 'react-router-dom'
import { ApiError, creerPlat } from '../api'

const NOM_MIN = 2
const NOM_MAX = 50
const DESCRIPTION_MAX = 500

export default function AjouterPlat() {
  // Champs contrôlés
  const [nom, setNom] = useState('')
  const [description, setDescription] = useState('')
  const [prix, setPrix] = useState('')
  // États d'interface
  const [envoiEnCours, setEnvoiEnCours] = useState(false)
  const [erreur, setErreur] = useState('')
  const [confirmation, setConfirmation] = useState('')

  async function soumettre(evenement) {
    evenement.preventDefault()
    if (envoiEnCours) return
    setErreur('')
    setConfirmation('')

    // Accepte la virgule française (9,50) comme le point (9.50)
    const prixNumerique = Number(prix.trim().replace(',', '.'))
    if (!Number.isFinite(prixNumerique) || prixNumerique <= 0) {
      setErreur('Le prix doit être un nombre supérieur à 0')
      return
    }

    setEnvoiEnCours(true)
    try {
      const plat = await creerPlat({
        nom: nom.trim(),
        description: description.trim(),
        prix: prixNumerique,
      })
      setConfirmation(`« ${plat.nom} » a été ajouté à la carte`)
      setNom('')
      setDescription('')
      setPrix('')
    } catch (e) {
      setErreur(e instanceof ApiError && e.status === 400 ? e.message : "Impossible d'ajouter le plat")
    } finally {
      setEnvoiEnCours(false)
    }
  }

  // Libellé au-dessus de son champ, aligné à gauche
  const etiquette = { display: 'grid', gap: '0.4rem', textAlign: 'left' }
  const champ = { width: '100%', boxSizing: 'border-box' }

  // Prix : chiffres uniquement, avec un seul séparateur décimal (virgule ou point)
  function filtrerPrix(valeur) {
    const chiffres = valeur.replace(/[^0-9.,]/g, '')
    const position = chiffres.search(/[.,]/)
    if (position < 0) return chiffres
    return chiffres.slice(0, position + 1) + chiffres.slice(position + 1).replace(/[.,]/g, '')
  }

  // Bouton actif seulement si le nom et un prix positif sont saisis
  const prixValide = Number(prix.trim().replace(',', '.')) > 0
  const formulaireComplet = nom.trim() !== '' && prixValide

  return (
    <section style={{ padding: '0 1rem 1rem', width: '100%', boxSizing: 'border-box' }}>
      <p style={{ margin: 0, textAlign: 'left' }}>
        <Link to="/cuisine">← Tableau de bord</Link>
      </p>

      {/* Titre et formulaire centrés ; le titre (56px) tient sur une seule ligne */}
      <div style={{ maxWidth: 720, margin: '0 auto' }}>
      <h1 style={{ whiteSpace: 'nowrap', textAlign: 'center' }}>Ajouter un plat à la carte</h1>

      <form onSubmit={soumettre} style={{ maxWidth: 420, margin: '0 auto', display: 'grid', gap: '0.75rem' }}>
        <label style={etiquette}>
          Nom
          <input
            type="text"
            style={champ}
            value={nom}
            onChange={(e) => setNom(e.target.value)}
            minLength={NOM_MIN}
            maxLength={NOM_MAX}
            required
          />
        </label>

        <label style={etiquette}>
          Description
          <textarea
            style={champ}
            value={description}
            onChange={(e) => setDescription(e.target.value)}
            maxLength={DESCRIPTION_MAX}
            rows={3}
          />
        </label>

        <label style={etiquette}>
          Prix (€)
          <input
            type="text"
            style={champ}
            inputMode="decimal"
            value={prix}
            onChange={(e) => setPrix(filtrerPrix(e.target.value))}
            placeholder="9,50"
            required
          />
        </label>

        {erreur && <p role="alert" style={{ color: 'crimson', margin: 0 }}>{erreur}</p>}
        {confirmation && <p role="status" style={{ color: '#16a34a', margin: 0 }}>{confirmation}</p>}

        <button type="submit" disabled={envoiEnCours || !formulaireComplet}>
          {envoiEnCours ? 'Ajout…' : 'Ajouter le plat'}
        </button>
      </form>
      </div>
    </section>
  )
}
