// Appels à l'API REST de Spring Boot : une fonction par route du contrat.
import { appeler } from './client.js'

// --- Étudiant ---

export const getMonStage = () => appeler('GET', etudiant('/api/etudiant/stage'))

export const soumettreEtape = (etapeId) =>
  appeler('PATCH', etudiant(`/api/etapes/${etapeId}/soumettre`))

export const getAvancements = () => appeler('GET', etudiant('/api/etudiant/avancements'))

export const declarerAvancement = (avancement) =>
  appeler('POST', etudiant('/api/etudiant/avancements'), avancement)

export const getLivrables = () => appeler('GET', etudiant('/api/etudiant/livrables'))

export const deposerLivrable = (livrable) =>
  appeler('POST', etudiant('/api/etudiant/livrables'), livrable)

export const getMesObservations = () => appeler('GET', etudiant('/api/etudiant/observations'))

// --- Enseignant ---

export const getMesEtudiants = () => appeler('GET', enseignant('/api/enseignant/etudiants'))

export const getStage = (id) => appeler('GET', enseignant(`/api/stages/${id}`))

export const validerEtape = (etapeId, commentaire) =>
  appeler('PATCH', enseignant(`/api/etapes/${etapeId}/valider`), { commentaire })

export const rejeterEtape = (etapeId, commentaire) =>
  appeler('PATCH', enseignant(`/api/etapes/${etapeId}/rejeter`), { commentaire })

export const getReunions = (stageId) =>
  appeler('GET', enseignant(`/api/stages/${stageId}/reunions`))

export const planifierReunion = (stageId, reunion) =>
  appeler('POST', enseignant(`/api/stages/${stageId}/reunions`), reunion)

export const modifierReunion = (id, reunion) =>
  appeler('PUT', enseignant(`/api/reunions/${id}`), reunion)

export const marquerEffectuee = (id, compteRendu) =>
  appeler('PATCH', enseignant(`/api/reunions/${id}/effectuee`), { compteRendu })

export const annulerReunion = (id) =>
  appeler('PATCH', enseignant(`/api/reunions/${id}/annuler`))

export const getObservations = (stageId) =>
  appeler('GET', enseignant(`/api/stages/${stageId}/observations`))

export const ajouterObservation = (stageId, observation) =>
  appeler('POST', enseignant(`/api/stages/${stageId}/observations`), observation)

// --- Provisoire : avant le login (issue #6), l'API reçoit l'identité en paramètre. ---
// Après, elle la lira dans la session et ces deux fonctions disparaîtront.

function etudiant(url) {
  return avecId(url, 'etudiantId', import.meta.env?.VITE_ETUDIANT_ID)
}

function enseignant(url) {
  return avecId(url, 'enseignantId', import.meta.env?.VITE_ENSEIGNANT_ID)
}

function avecId(url, nom, id) {
  return id ? `${url}?${nom}=${encodeURIComponent(id)}` : url
}
