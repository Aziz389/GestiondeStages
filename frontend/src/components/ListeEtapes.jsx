import BadgeStatut from './BadgeStatut.jsx'
import { formaterDate } from '../utils/format.js'

// Carte des étapes. « actions » est facultatif : une fonction qui reçoit une étape
// et renvoie ce qu'il faut afficher dessous (les boutons de l'enseignant).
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
      <ol className="etapes">
        {etapes.map((etape) => (
          <li key={etape.id} className="etape">
            <span className="etape-ordre">{etape.ordre}</span>
            <div className="etape-corps">
              <h3>{etape.titre}</h3>
              <p className="discret">
                Date limite : {formaterDate(etape.dateLimite)}
                {etape.dateValidation && ` · Validée le ${formaterDate(etape.dateValidation)}`}
              </p>
              {etape.commentaireValidation && (
                <p className="commentaire">{etape.commentaireValidation}</p>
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
