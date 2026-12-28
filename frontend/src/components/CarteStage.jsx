import BadgeStatut from './BadgeStatut.jsx'
import { formaterDate } from '../utils/format.js'

// Informations d'un stage, communes à l'étudiant et à l'enseignant.
export default function CarteStage({ stage }) {
  return (
    <section className="carte">
      <div className="carte-titre">
        <h2>{stage.sujet}</h2>
        <BadgeStatut statut={stage.statut} />
      </div>
      {stage.description && <p>{stage.description}</p>}
      <dl className="infos">
        <div>
          <dt>Entreprise</dt>
          <dd>{stage.entrepriseNom}</dd>
        </div>
        <div>
          <dt>Tuteur en entreprise</dt>
          <dd>{stage.tuteurEntreprise ?? '—'}</dd>
        </div>
        <div>
          <dt>Encadrant</dt>
          <dd>{stage.encadrantNom ?? 'Pas encore affecté'}</dd>
        </div>
        <div>
          <dt>Période</dt>
          <dd>
            {formaterDate(stage.dateDebut)} – {formaterDate(stage.dateFin)}
          </dd>
        </div>
      </dl>
    </section>
  )
}
