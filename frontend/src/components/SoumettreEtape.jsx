import { useState } from 'react'
import { soumettreEtape } from '../api/index.js'

// Bouton de l'étudiant, sous une étape pas encore soumise ou rejetée.
// « principale » : bouton plein pour l'étape à faire maintenant, discret pour les autres.
// On demande une confirmation, car l'étudiant ne peut pas annuler une soumission.
export default function SoumettreEtape({ etape, principale, onSoumission }) {
  const [confirmation, setConfirmation] = useState(false)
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

  if (!confirmation) {
    return (
      <div className="decision">
        <button
          type="button"
          className={principale ? undefined : 'bouton-secondaire'}
          onClick={() => setConfirmation(true)}
        >
          {etape.statut === 'REJETEE' ? 'Soumettre à nouveau' : 'Soumettre l’étape'}
        </button>
      </div>
    )
  }

  return (
    <div className="decision confirmation">
      {erreur && (
        <p className="message message-erreur" role="alert">
          {erreur.message}
        </p>
      )}
      <p>
        <strong>Envoyer « {etape.titre} » à votre encadrant ?</strong> Vous ne pourrez pas annuler.
      </p>
      <div className="boutons">
        <button type="button" autoFocus disabled={envoiEnCours} onClick={soumettre}>
          {envoiEnCours ? 'Envoi…' : 'Oui, envoyer'}
        </button>
        <button
          type="button"
          className="bouton-secondaire"
          disabled={envoiEnCours}
          onClick={() => setConfirmation(false)}
        >
          Pas maintenant
        </button>
      </div>
    </div>
  )
}
