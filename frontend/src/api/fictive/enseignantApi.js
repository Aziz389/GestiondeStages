import { etudiantsFictifs } from './donneesFictives.js'
import { getStage } from './stageApi.js'

// Futur GET /api/enseignant/etudiants
// -> étudiants de l'enseignant connecté, chacun avec un résumé de son stage
export async function getMesEtudiants() {
  // Version fictive : on relit le statut, il a pu changer après une validation.
  return Promise.all(
    etudiantsFictifs.map(async (etudiant) => {
      if (!etudiant.stage) return etudiant
      const { statut } = await getStage(etudiant.stage.id)
      return { ...etudiant, stage: { ...etudiant.stage, statut } }
    }),
  )
}
