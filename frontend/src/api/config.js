// URL de base de l'API, lue depuis .env.local (VITE_API_URL). Voir .env.example.
export const API_URL = (import.meta.env.VITE_API_URL ?? 'http://localhost:8080').replace(/\/$/, '')
