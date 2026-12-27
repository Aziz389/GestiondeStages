import { formaterDate } from '../utils/format.js'
import BadgeStatut from './BadgeStatut.jsx'

// Liste commune à l'étudiant (lecture) et à l'enseignant.
export default function ListeObservations({ observations }) {
  if (observations.length === 0) {
    return <p className="discret">Aucune observation pour le moment.</p>
  }

  const plusRecentesDAbord = [...observations].sort((a, b) => b.id - a.id)

  return (
    <ul className="etapes liste-badge">
      {plusRecentesDAbord.map((observation) => (
        <li key={observation.id} className="etape">
          <div className="etape-corps">
            <p>{observation.contenu}</p>
            <p className="discret">
              {observation.auteurNom} · {formaterDate(observation.date)}
              {observation.reunionDate &&
                ` · Réunion du ${formaterDate(observation.reunionDate)}`}
            </p>
          </div>
          <BadgeStatut statut={observation.type} />
        </li>
      ))}
    </ul>
  )
}
