import { useState } from 'react'
import { rejeterEtape, validerEtape } from '../api/index.js'

// Commentaire + boutons « Valider » et « Demander une correction » (rejeter), sous une étape soumise.
export default function DecisionEtape({ etape, onDecision }) {
  const [commentaire, setCommentaire] = useState('')
  const [erreur, setErreur] = useState(null)
  const [envoiEnCours, setEnvoiEnCours] = useState(false)

  // « action » est la fonction à appeler : validerEtape ou rejeterEtape.
  async function decider(action) {
    setErreur(null)
    setEnvoiEnCours(true)
    try {
      onDecision(await action(etape.id, commentaire))
    } catch (e) {
      setErreur(e)
    } finally {
      setEnvoiEnCours(false)
    }
  }

  const idCommentaire = `commentaire-${etape.id}`

  return (
    <div className="decision">
      {erreur && (
        <p className="message message-erreur" role="alert">
          {erreur.message}
        </p>
      )}
      <div className="champ">
        <label htmlFor={idCommentaire}>Commentaire pour l’étudiant (facultatif)</label>
        <textarea
          id={idCommentaire}
          rows="2"
          maxLength={2000}
          value={commentaire}
          onChange={(evenement) => setCommentaire(evenement.target.value)}
        />
      </div>
      <div className="boutons">
        <button type="button" disabled={envoiEnCours} onClick={() => decider(validerEtape)}>
          Valider l’étape
        </button>
        <button
          type="button"
          className="bouton-rejet"
          disabled={envoiEnCours}
          onClick={() => decider(rejeterEtape)}
        >
          Demander une correction
        </button>
      </div>
    </div>
  )
}
