import BadgeStatut from './BadgeStatut.jsx'
import { formaterDate } from '../utils/format.js'

export default function ListeEtapes({ etapes }) {
  return (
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
          </div>
          <BadgeStatut statut={etape.statut} />
        </li>
      ))}
    </ol>
  )
}
