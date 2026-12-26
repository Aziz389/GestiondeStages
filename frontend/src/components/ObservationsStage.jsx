import { useEffect, useState } from 'react'
import { getObservations } from '../api/observationApi.js'
import FormulaireObservation from './FormulaireObservation.jsx'
import ListeObservations from './ListeObservations.jsx'

// Observations d'un stage, côté enseignant : la liste et l'ajout.
export default function ObservationsStage({ stageId }) {
  const [observations, setObservations] = useState(null)
  const [erreur, setErreur] = useState(null)
  const [formulaireOuvert, setFormulaireOuvert] = useState(false)

  useEffect(() => {
    getObservations(stageId)
      .then(setObservations)
      .catch((e) => setErreur(e.message))
  }, [stageId])

  function ajouter(nouvelle) {
    setObservations([...observations, nouvelle])
    setFormulaireOuvert(false)
  }

  if (erreur) return <p role="alert">Impossible de charger les observations : {erreur}</p>
  if (!observations) return <p>Chargement…</p>

  return (
    <section className="carte">
      <div className="carte-titre">
        <h2>Observations et recommandations</h2>
        {!formulaireOuvert && (
          <button type="button" onClick={() => setFormulaireOuvert(true)}>
            Ajouter une observation
          </button>
        )}
      </div>
      {formulaireOuvert && (
        <FormulaireObservation
          stageId={stageId}
          onAjout={ajouter}
          onFermer={() => setFormulaireOuvert(false)}
        />
      )}
      <ListeObservations observations={observations} />
    </section>
  )
}
