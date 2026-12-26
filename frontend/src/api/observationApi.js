import { observationsFictives } from './donneesFictives.js'

// Futur GET /api/etudiant/observations -> liste d'ObservationDTO
export async function getMesObservations() {
  return observationsFictives
}
