import { useState } from 'react'

// Temps de livraison factice : tiré une fois au montage (10 à 25 min), puis figé
export default function TempsLivraison() {
  const [minutes] = useState(() => 10 + Math.floor(Math.random() * 16))

  return (
    <div style={{ paddingBottom: '1.5rem' }}>
      <h2 style={{ fontSize: '1.1rem' }}>Temps de livraison estimée :</h2>
      <p>0:{String(minutes).padStart(2, '0')} minutes</p>
    </div>
  )
}
