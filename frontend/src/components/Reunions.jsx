import { useEffect, useState } from 'react'
import { getReunions, planifierReunion } from '../api/index.js'
import { formaterDateHeure } from '../utils/format.js'
import ActionsReunion from './ActionsReunion.jsx'
import BadgeStatut from './BadgeStatut.jsx'
import FormulaireReunion from './FormulaireReunion.jsx'

// Réunions de suivi d'un stage, gérées par l'enseignant.
export default function Reunions({ stageId }) {
  const [reunions, setReunions] = useState(null)
  const [erreur, setErreur] = useState(null)
  const [formulaireOuvert, setFormulaireOuvert] = useState(false)

  useEffect(() => {
    getReunions(stageId)
      .then(setReunions)
      .catch((e) => setErreur(e.message))
  }, [stageId])

  async function planifier(valeurs) {
    const nouvelle = await planifierReunion(stageId, valeurs)
    setReunions([...reunions, nouvelle])
    setFormulaireOuvert(false)
  }

  function remplacer(modifiee) {
    setReunions(reunions.map((r) => (r.id === modifiee.id ? modifiee : r)))
  }

  if (erreur) return <p role="alert">Impossible de charger les réunions : {erreur}</p>
  if (!reunions) return <p>Chargement…</p>

  // Les dates 'AAAA-MM-JJTHH:mm' se trient comme du texte, la plus récente d'abord.
  const triees = [...reunions].sort((a, b) => b.dateHeure.localeCompare(a.dateHeure))

  return (
    <section className="carte">
      <div className="carte-titre">
        <h2>Réunions de suivi</h2>
        {!formulaireOuvert && (
          <button type="button" onClick={() => setFormulaireOuvert(true)}>
            Planifier une réunion
          </button>
        )}
      </div>

      {formulaireOuvert && (
        <FormulaireReunion
          libelleBouton="Planifier"
          onEnvoyer={planifier}
          onFermer={() => setFormulaireOuvert(false)}
        />
      )}

      {triees.length === 0 ? (
        <p className="discret">Aucune réunion pour le moment.</p>
      ) : (
        <ul className="etapes liste-badge">
          {triees.map((reunion) => (
            <li key={reunion.id} className="etape">
              <div className="etape-corps">
                <h3>{formaterDateHeure(reunion.dateHeure)}</h3>
                {reunion.lieu && <p className="discret">{reunion.lieu}</p>}
                {reunion.ordreDuJour && <p>Ordre du jour : {reunion.ordreDuJour}</p>}
                {reunion.compteRendu && <p>Compte rendu : {reunion.compteRendu}</p>}
                {reunion.statut === 'PLANIFIEE' && (
                  <ActionsReunion reunion={reunion} onChangement={remplacer} />
                )}
              </div>
              <BadgeStatut statut={reunion.statut} />
            </li>
          ))}
        </ul>
      )}
    </section>
  )
}
