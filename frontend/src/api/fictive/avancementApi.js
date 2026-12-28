import { avancementsFictifs, stageFictif } from './donneesFictives.js'
import { ErreurApi } from '../erreurApi.js'

// Version fictive : la liste vit en mémoire et revient à zéro au rechargement.
let avancements = [...avancementsFictifs]

// Futur GET /api/etudiant/avancements -> liste d'AvancementDTO
export async function getAvancements() {
  return avancements
}

// Futur POST /api/etudiant/avancements
// AvancementRequest { description, pourcentage, etapeId } -> AvancementDTO
export async function declarerAvancement({ description, pourcentage, etapeId }) {
  // Ces deux contrôles imitent le serveur. Avec la vraie API, ils disparaîtront
  // d'ici : Bean Validation et SuiviEtudiantService s'en chargeront.
  if (!description.trim()) {
    throw new ErreurApi({
      status: 400,
      erreur: 'VALIDATION',
      message: 'Certains champs sont invalides',
      champs: { description: 'ne doit pas être vide' },
    })
  }
  const dernier = Math.max(0, ...avancements.map((a) => a.pourcentage))
  if (pourcentage < dernier) {
    throw new ErreurApi({
      status: 409,
      erreur: 'REGLE_METIER',
      message: `Le pourcentage ne peut pas baisser : le dernier déclaré est ${dernier} %`,
    })
  }

  const etape = stageFictif.etapes.find((e) => e.id === etapeId)
  const nouveau = {
    id: Math.max(0, ...avancements.map((a) => a.id)) + 1,
    date: new Date().toLocaleDateString('en-CA'), // date du jour, format AAAA-MM-JJ
    description: description.trim(),
    pourcentage,
    etapeId: etape?.id ?? null,
    etapeTitre: etape?.titre ?? null,
  }
  avancements = [...avancements, nouveau]
  return nouveau
}
