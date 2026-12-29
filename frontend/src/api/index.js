// Point d'entrée unique : les écrans importent d'ici et ignorent d'où viennent les données.
//   npm run dev      -> données fictives, sans Spring Boot
//   npm run dev:api  -> vraie API (réglages dans .env.api)
//   npm run build    -> vraie API (réglages dans .env.production)
import * as fictive from './fictive/index.js'
import * as reelle from './reelle.js'

const source = import.meta.env.VITE_API === 'reelle' ? reelle : fictive

export { surSessionExpiree } from './client.js'

export const {
  AIDE_CONNEXION,
  connecter,
  deconnecter,
  getMoi,
  getMonStage,
  getStage,
  soumettreEtape,
  validerEtape,
  rejeterEtape,
  getAvancements,
  declarerAvancement,
  getLivrables,
  deposerLivrable,
  getMesObservations,
  getObservations,
  ajouterObservation,
  getMesEtudiants,
  getReunions,
  planifierReunion,
  modifierReunion,
  marquerEffectuee,
  annulerReunion,
} = source
