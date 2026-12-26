import { etudiantsFictifs } from './donneesFictives.js'

// Futur GET /api/enseignant/etudiants
// -> étudiants de l'enseignant connecté, chacun avec un résumé de son stage
export async function getMesEtudiants() {
  return etudiantsFictifs
}
