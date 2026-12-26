import { stageFictif } from './donneesFictives.js'

// Renvoie le stage de l'étudiant connecté.
// La fonction est déjà asynchrone, comme un vrai appel réseau : quand l'API
// existera, seul son contenu changera (fetch de GET /api/etudiant/stage).
export async function getMonStage() {
  return stageFictif
}
