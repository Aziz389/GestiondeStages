import { useState } from 'react'
import { soumettreEtape } from '../api/stageApi.js'

// Bouton de l'étudiant, sous une étape pas encore soumise ou rejetée.
export default function SoumettreEtape({ etape, onSoumission }) {
  const [erreur, setErreur] = useState(null)
  const [envoiEnCours, setEnvoiEnCours] = useState(false)

  async function soumettre() {
    setErreur(null)
    setEnvoiEnCours(true)
    try {
      onSoumission(await soumettreEtape(etape.id))
    } catch (e) {
      setErreur(e)
    } finally {
      setEnvoiEnCours(false)
    }
  }

  return (
    <div className="decision">
      {erreur && (
        <p className="message message-erreur" role="alert">
          {erreur.message}
        </p>
      )}
      <button type="button" disabled={envoiEnCours} onClick={soumettre}>
        {etape.statut === 'REJETEE' ? 'Soumettre à nouveau' : 'Soumettre l’étape'}
      </button>
    </div>
  )
}
