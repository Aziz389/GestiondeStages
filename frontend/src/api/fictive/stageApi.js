import { stagesFictifs } from './donneesFictives.js'
import { ErreurApi } from '../erreurApi.js'

// Version fictive : les stages vivent en mémoire et reviennent à zéro au rechargement.
let stages = stagesFictifs

// Futur GET /api/etudiant/stage -> StageDetailDTO de l'étudiant connecté
export async function getMonStage() {
  return stages[0]
}

// Futur GET /api/stages/{id} -> StageDetailDTO
export async function getStage(id) {
  const stage = stages.find((s) => s.id === id)
  if (!stage) {
    throw new ErreurApi({
      status: 404,
      erreur: 'RESSOURCE_INTROUVABLE',
      message: 'Ce stage n’existe pas',
    })
  }
  return stage
}

// Futur PATCH /api/etapes/{id}/soumettre -> EtapeDTO
export async function soumettreEtape(etapeId) {
  const { stage, etape } = trouverEtape(etapeId)
  if (!['A_FAIRE', 'EN_COURS', 'REJETEE'].includes(etape.statut)) {
    throw regleMetier('L’étape est déjà soumise ou validée')
  }
  return enregistrer(stage, { ...etape, statut: 'SOUMISE' })
}

// Futur PATCH /api/etapes/{id}/valider : { commentaire } -> EtapeDTO
export async function validerEtape(etapeId, commentaire) {
  const { stage, etape } = trouverEtapeSoumise(etapeId)
  // Règle métier 5 : l'étape précédente doit être validée.
  const precedente = stage.etapes.find((e) => e.ordre === etape.ordre - 1)
  if (precedente && precedente.statut !== 'VALIDEE') {
    throw regleMetier('L’étape précédente n’est pas encore validée')
  }
  return enregistrer(stage, {
    ...etape,
    statut: 'VALIDEE',
    dateValidation: new Date().toLocaleDateString('en-CA'), // format AAAA-MM-JJ
    commentaireValidation: commentaire.trim() || null,
  })
}

// Futur PATCH /api/etapes/{id}/rejeter : { commentaire } -> EtapeDTO
export async function rejeterEtape(etapeId, commentaire) {
  const { stage, etape } = trouverEtapeSoumise(etapeId)
  return enregistrer(stage, {
    ...etape,
    statut: 'REJETEE',
    commentaireValidation: commentaire.trim() || null,
  })
}

// --- Tout ce qui suit imite le serveur et disparaîtra avec la vraie API ---

function trouverEtape(etapeId) {
  const stage = stages.find((s) => s.etapes.some((e) => e.id === etapeId))
  if (!stage) {
    throw new ErreurApi({
      status: 404,
      erreur: 'RESSOURCE_INTROUVABLE',
      message: 'Cette étape n’existe pas',
    })
  }
  return { stage, etape: stage.etapes.find((e) => e.id === etapeId) }
}

function trouverEtapeSoumise(etapeId) {
  const resultat = trouverEtape(etapeId)
  if (resultat.etape.statut !== 'SOUMISE') throw regleMetier('L’étape n’est pas soumise')
  return resultat
}

function enregistrer(stage, etapeModifiee) {
  const etapes = stage.etapes.map((e) => (e.id === etapeModifiee.id ? etapeModifiee : e))
  // Règle métier 6 : toutes les étapes validées -> le stage est terminé.
  const statut = etapes.every((e) => e.statut === 'VALIDEE') ? 'TERMINE' : stage.statut
  stages = stages.map((s) => (s.id === stage.id ? { ...stage, etapes, statut } : s))
  return etapeModifiee
}

function regleMetier(message) {
  return new ErreurApi({ status: 409, erreur: 'REGLE_METIER', message })
}
