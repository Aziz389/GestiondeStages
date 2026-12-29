// Appels à l'API REST de Spring Boot : une fonction par route du contrat.
import { appeler } from './client.js'

// --- Connexion : l'API garde l'utilisateur dans la session (cookie envoyé par le navigateur) ---

export const AIDE_CONNEXION = null

export const connecter = (identifiants) => appeler('POST', '/api/auth/login', identifiants)

// Ferme la session sur le serveur. Un 401 veut dire qu'elle l'était déjà : le but est atteint.
export async function deconnecter() {
  try {
    await appeler('POST', '/api/auth/logout')
  } catch (erreur) {
    if (erreur.status !== 401) throw erreur
  }
}

// L'utilisateur connecté, ou null.
export async function getMoi() {
  try {
    return await appeler('GET', '/api/auth/me')
  } catch (erreur) {
    if (erreur.status === 401) return null
    throw erreur
  }
}

// --- Étudiant ---

export const getMonStage = () => appeler('GET', '/api/etudiant/stage')

export const soumettreEtape = (etapeId) => appeler('PATCH', `/api/etapes/${etapeId}/soumettre`)

export const getAvancements = () => appeler('GET', '/api/etudiant/avancements')

export const declarerAvancement = (avancement) =>
  appeler('POST', '/api/etudiant/avancements', avancement)

export const getLivrables = () => appeler('GET', '/api/etudiant/livrables')

export const deposerLivrable = (livrable) =>
  appeler('POST', '/api/etudiant/livrables', livrable)

export const getMesObservations = () => appeler('GET', '/api/etudiant/observations')

// --- Enseignant ---

export const getMesEtudiants = () => appeler('GET', '/api/enseignant/etudiants')

export const getStage = (id) => appeler('GET', `/api/stages/${id}`)

export const validerEtape = (etapeId, commentaire) =>
  appeler('PATCH', `/api/etapes/${etapeId}/valider`, { commentaire })

export const rejeterEtape = (etapeId, commentaire) =>
  appeler('PATCH', `/api/etapes/${etapeId}/rejeter`, { commentaire })

export const getReunions = (stageId) => appeler('GET', `/api/stages/${stageId}/reunions`)

export const planifierReunion = (stageId, reunion) =>
  appeler('POST', `/api/stages/${stageId}/reunions`, reunion)

export const modifierReunion = (id, reunion) =>
  appeler('PUT', `/api/reunions/${id}`, reunion)

export const marquerEffectuee = (id, compteRendu) =>
  appeler('PATCH', `/api/reunions/${id}/effectuee`, { compteRendu })

export const annulerReunion = (id) => appeler('PATCH', `/api/reunions/${id}/annuler`)

export const getObservations = (stageId) => appeler('GET', `/api/stages/${stageId}/observations`)

export const ajouterObservation = (stageId, observation) =>
  appeler('POST', `/api/stages/${stageId}/observations`, observation)
