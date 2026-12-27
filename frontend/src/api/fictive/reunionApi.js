import { reunionsFictives } from './donneesFictives.js'
import { ErreurApi } from '../erreurApi.js'

// Version fictive : les réunions vivent en mémoire et reviennent à zéro au rechargement.
let reunions = reunionsFictives

// Futur GET /api/stages/{id}/reunions -> liste de ReunionDTO
export async function getReunions(stageId) {
  return reunions.filter((r) => r.stageId === stageId)
}

// Futur POST /api/stages/{id}/reunions
// ReunionRequest { dateHeure, lieu, ordreDuJour } -> ReunionDTO
export async function planifierReunion(stageId, demande) {
  const nouvelle = {
    id: Math.max(0, ...reunions.map((r) => r.id)) + 1,
    stageId,
    ...nettoyer(demande),
    compteRendu: null,
    statut: 'PLANIFIEE',
  }
  reunions = [...reunions, nouvelle]
  return nouvelle
}

// Futur PUT /api/reunions/{id} : ReunionRequest -> ReunionDTO
export async function modifierReunion(id, demande) {
  return changer(id, nettoyer(demande))
}

// Futur PATCH /api/reunions/{id}/effectuee : { compteRendu } -> ReunionDTO
export async function marquerEffectuee(id, compteRendu) {
  return changer(id, { statut: 'EFFECTUEE', compteRendu: compteRendu.trim() || null })
}

// Futur PATCH /api/reunions/{id}/annuler -> ReunionDTO
export async function annulerReunion(id) {
  return changer(id, { statut: 'ANNULEE' })
}

// --- Tout ce qui suit imite le serveur et disparaîtra avec la vraie API ---

function nettoyer({ dateHeure, lieu, ordreDuJour }) {
  return { dateHeure, lieu: lieu.trim() || null, ordreDuJour: ordreDuJour.trim() || null }
}

function changer(id, modifications) {
  const reunion = reunions.find((r) => r.id === id)
  if (!reunion) {
    throw new ErreurApi({
      status: 404,
      erreur: 'RESSOURCE_INTROUVABLE',
      message: 'Cette réunion n’existe pas',
    })
  }
  if (reunion.statut !== 'PLANIFIEE') {
    throw new ErreurApi({
      status: 409,
      erreur: 'REGLE_METIER',
      message: 'Seule une réunion planifiée peut être modifiée',
    })
  }
  const modifiee = { ...reunion, ...modifications }
  reunions = reunions.map((r) => (r.id === id ? modifiee : r))
  return modifiee
}
