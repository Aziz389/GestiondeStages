import BadgeStatut from './BadgeStatut.jsx'
import { estPassee, formaterDate } from '../utils/format.js'

// Parcours du stage. « actions » est facultatif : une fonction qui reçoit une étape
// et renvoie ce qu'il faut afficher dessous (les boutons de l'étudiant ou de l'enseignant).
export default function ListeEtapes({ etapes, actions }) {
  const nbValidees = etapes.filter((etape) => etape.statut === 'VALIDEE').length

  return (
    <section className="carte">
      <div className="carte-titre">
        <h2>Étapes du stage</h2>
        <span className="discret">
          Étapes validées : {nbValidees} sur {etapes.length}
        </span>
      </div>
      <ol className="etapes parcours">
        {etapes.map((etape) => (
          <li key={etape.id} className={`etape etape-${etape.statut}`}>
            <span className="etape-ordre">{etape.statut === 'VALIDEE' ? '✓' : etape.ordre}</span>
            <div className="etape-corps">
              <h3>{etape.titre}</h3>
              <DateEtape etape={etape} />
              {etape.commentaireValidation && (
                <p className="commentaire">
                  <strong>Commentaire de l’encadrant :</strong> {etape.commentaireValidation}
                </p>
              )}
              {actions?.(etape)}
            </div>
            <BadgeStatut statut={etape.statut} />
          </li>
        ))}
      </ol>
    </section>
  )
}

// Une seule date utile par étape : la validation si elle est faite, sinon la limite.
function DateEtape({ etape }) {
  if (etape.dateValidation) {
    return <p className="discret">Validée le {formaterDate(etape.dateValidation)}</p>
  }
  if (!etape.dateLimite) return null
  const enRetard =
    ['A_FAIRE', 'EN_COURS', 'REJETEE'].includes(etape.statut) && estPassee(etape.dateLimite)
  return (
    <p className={enRetard ? 'retard' : 'discret'}>
      {enRetard && 'En retard. '}Date limite : {formaterDate(etape.dateLimite)}
    </p>
  )
}
