import { useId, useState } from 'react'
import { annulerReunion, marquerEffectuee, modifierReunion } from '../api/reunionApi.js'
import FormulaireReunion from './FormulaireReunion.jsx'

// Actions de l'enseignant sur une réunion planifiée.
// « ouvert » dit ce qui est affiché : null, 'modifier', 'effectuee' ou 'annuler'.
export default function ActionsReunion({ reunion, onChangement }) {
  const [ouvert, setOuvert] = useState(null)
  const [compteRendu, setCompteRendu] = useState('')
  const [erreur, setErreur] = useState(null)
  const [envoiEnCours, setEnvoiEnCours] = useState(false)
  const id = useId()

  function ouvrir(choix) {
    setErreur(null)
    setOuvert(choix)
  }

  async function executer(action) {
    setErreur(null)
    setEnvoiEnCours(true)
    try {
      onChangement(await action())
    } catch (e) {
      setErreur(e)
    } finally {
      setEnvoiEnCours(false)
    }
  }

  if (ouvert === 'modifier') {
    return (
      <div className="decision">
        <FormulaireReunion
          reunion={reunion}
          libelleBouton="Enregistrer"
          onEnvoyer={async (valeurs) => {
            onChangement(await modifierReunion(reunion.id, valeurs))
            setOuvert(null)
          }}
          onFermer={() => ouvrir(null)}
        />
      </div>
    )
  }

  return (
    <div className="decision">
      {erreur && (
        <p className="message message-erreur" role="alert">
          {erreur.message}
        </p>
      )}

      {ouvert === null && (
        <div className="boutons">
          <button type="button" onClick={() => ouvrir('effectuee')}>
            Marquer comme effectuée
          </button>
          <button type="button" className="bouton-secondaire" onClick={() => ouvrir('modifier')}>
            Modifier
          </button>
          <button type="button" className="bouton-rejet" onClick={() => ouvrir('annuler')}>
            Annuler la réunion
          </button>
        </div>
      )}

      {ouvert === 'effectuee' && (
        <>
          <div className="champ">
            <label htmlFor={id}>Compte rendu (facultatif)</label>
            <textarea
              id={id}
              rows="4"
              maxLength={4000}
              value={compteRendu}
              onChange={(evenement) => setCompteRendu(evenement.target.value)}
            />
          </div>
          <div className="boutons">
            <button
              type="button"
              disabled={envoiEnCours}
              onClick={() => executer(() => marquerEffectuee(reunion.id, compteRendu))}
            >
              Enregistrer le compte rendu
            </button>
            <button type="button" className="bouton-secondaire" onClick={() => ouvrir(null)}>
              Fermer
            </button>
          </div>
        </>
      )}

      {ouvert === 'annuler' && (
        <>
          <p>Annuler cette réunion ? Elle ne pourra plus être modifiée.</p>
          <div className="boutons">
            <button
              type="button"
              className="bouton-rejet"
              disabled={envoiEnCours}
              onClick={() => executer(() => annulerReunion(reunion.id))}
            >
              Oui, annuler la réunion
            </button>
            <button type="button" className="bouton-secondaire" onClick={() => ouvrir(null)}>
              Non, la garder
            </button>
          </div>
        </>
      )}
    </div>
  )
}
