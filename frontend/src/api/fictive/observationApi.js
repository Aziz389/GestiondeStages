import { observationsFictives } from './donneesFictives.js'
import { ErreurApi } from '../erreurApi.js'
import { getReunions } from './reunionApi.js'
import { getMonStage, getStage } from './stageApi.js'

// Version fictive : la liste vit en mémoire et revient à zéro au rechargement.
let observations = observationsFictives

// Futur GET /api/etudiant/observations -> liste d'ObservationDTO
export async function getMesObservations() {
  const stage = await getMonStage()
  return getObservations(stage.id)
}

// Futur GET /api/stages/{id}/observations -> liste d'ObservationDTO
export async function getObservations(stageId) {
  return observations.filter((o) => o.stageId === stageId)
}

// Futur POST /api/stages/{id}/observations
// ObservationRequest { type, contenu, reunionId } -> ObservationDTO
export async function ajouterObservation(stageId, { type, contenu, reunionId }) {
  // Imite le contrôle du serveur (voir avancementApi.js).
  if (!contenu.trim()) {
    throw new ErreurApi({
      status: 400,
      erreur: 'VALIDATION',
      message: 'Certains champs sont invalides',
      champs: { contenu: 'ne doit pas être vide' },
    })
  }

  const stage = await getStage(stageId)
  const reunion = (await getReunions(stageId)).find((r) => r.id === reunionId)
  const nouvelle = {
    id: Math.max(0, ...observations.map((o) => o.id)) + 1,
    stageId,
    date: new Date().toLocaleDateString('en-CA'), // format AAAA-MM-JJ
    type,
    contenu: contenu.trim(),
    auteurNom: stage.encadrantNom,
    reunionId: reunion?.id ?? null,
    reunionDate: reunion?.dateHeure ?? null,
  }
  observations = [...observations, nouvelle]
  return nouvelle
}
