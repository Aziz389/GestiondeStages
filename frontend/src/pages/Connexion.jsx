import { useState } from 'react'
import { AIDE_CONNEXION, connecter } from '../api/index.js'

// onConnexion reçoit l'utilisateur renvoyé par l'API : c'est App qui choisit son espace.
export default function Connexion({ onConnexion }) {
  const [valeurs, setValeurs] = useState({ email: '', motDePasse: '' })
  const [erreur, setErreur] = useState(null)
  const [envoiEnCours, setEnvoiEnCours] = useState(false)

  function modifier(evenement) {
    const { name, value } = evenement.target
    setValeurs({ ...valeurs, [name]: value })
  }

  async function envoyer(evenement) {
    evenement.preventDefault()
    setErreur(null)
    setEnvoiEnCours(true)
    try {
      onConnexion(await connecter(valeurs))
    } catch (e) {
      setErreur(e)
      setEnvoiEnCours(false)
    }
  }

  return (
    <main className="contenu connexion">
      <h1>Gestion des stages</h1>
      <form className="carte" onSubmit={envoyer}>
        <h2>Se connecter</h2>
        {AIDE_CONNEXION && <p className="commentaire">{AIDE_CONNEXION}</p>}
        {erreur && (
          <p className="message message-erreur" role="alert">
            {erreur.message}
          </p>
        )}

        <div className="champ">
          <label htmlFor="email">Email ou identifiant</label>
          <input
            id="email"
            name="email"
            type="text"
            autoComplete="username"
            autoCapitalize="none"
            spellCheck={false}
            required
            value={valeurs.email}
            onChange={modifier}
          />
          {erreur?.champs?.email && (
            <span className="champ-erreur">Ce champ {erreur.champs.email}</span>
          )}
        </div>

        <div className="champ">
          <label htmlFor="motDePasse">Mot de passe</label>
          <input
            id="motDePasse"
            name="motDePasse"
            type="password"
            autoComplete="current-password"
            required
            value={valeurs.motDePasse}
            onChange={modifier}
          />
          {erreur?.champs?.motDePasse && (
            <span className="champ-erreur">Ce champ {erreur.champs.motDePasse}</span>
          )}
        </div>

        <button type="submit" disabled={envoiEnCours}>
          {envoiEnCours ? 'Connexion…' : 'Se connecter'}
        </button>
      </form>
    </main>
  )
}
