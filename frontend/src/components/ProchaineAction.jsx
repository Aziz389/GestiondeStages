import { formaterDate } from '../utils/format.js'

// Bandeau de l'étudiant : dit en une phrase ce qu'il doit faire maintenant.
export default function ProchaineAction({ etapes }) {
  const { couleur, titre, detail } = choisir(etapes)
  return (
    <section className={`a-faire a-faire-${couleur}`} aria-label="À faire maintenant">
      <strong>{titre}</strong>
      <p>{detail}</p>
    </section>
  )
}

// Du plus urgent au moins urgent.
function choisir(etapes) {
  const rejetee = etapes.find((e) => e.statut === 'REJETEE')
  if (rejetee) {
    return {
      couleur: 'rouge',
      titre: `À corriger : ${rejetee.titre}`,
      detail: 'Corrigez cette étape, puis soumettez-la à nouveau.',
    }
  }

  const soumise = etapes.find((e) => e.statut === 'SOUMISE')
  if (soumise) {
    return {
      couleur: 'orange',
      titre: `En attente : ${soumise.titre}`,
      detail: 'Votre encadrant doit vous répondre.',
    }
  }

  const suivante = etapes.find((e) => e.statut !== 'VALIDEE')
  if (suivante) {
    return {
      couleur: 'principal',
      titre: `À faire : ${suivante.titre}`,
      detail: suivante.dateLimite
        ? `Date limite : ${formaterDate(suivante.dateLimite)}.`
        : 'Soumettez cette étape quand elle est prête.',
    }
  }

  return {
    couleur: 'vert',
    titre: 'Toutes les étapes sont validées',
    detail: 'Vous n’avez plus rien à soumettre.',
  }
}
