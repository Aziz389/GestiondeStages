import { livrablesFictifs, stageFictif } from './donneesFictives.js'
import { ErreurApi } from '../erreurApi.js'

// Version fictive : la liste vit en mémoire et revient à zéro au rechargement.
let livrables = [...livrablesFictifs]

// Futur GET /api/etudiant/livrables -> liste de LivrableDTO
export async function getLivrables() {
  return livrables
}

// Futur POST /api/etudiant/livrables
// LivrableRequest { titre, lien, description, etapeId } -> LivrableDTO
export async function deposerLivrable({ titre, lien, description, etapeId }) {
  // Imite les contrôles du serveur (voir avancementApi.js).
  const champs = {}
  if (!titre.trim()) champs.titre = 'ne doit pas être vide'
  if (!estLienWeb(lien)) champs.lien = 'doit être une adresse http:// ou https:// valide'
  if (Object.keys(champs).length > 0) {
    throw new ErreurApi({
      status: 400,
      erreur: 'VALIDATION',
      message: 'Certains champs sont invalides',
      champs,
    })
  }

  const etape = stageFictif.etapes.find((e) => e.id === etapeId)
  const nouveau = {
    id: Math.max(0, ...livrables.map((l) => l.id)) + 1,
    titre: titre.trim(),
    lien: lien.trim(),
    description: description.trim() || null,
    dateDepot: new Date().toLocaleDateString('en-CA'), // format AAAA-MM-JJ
    etapeId: etape?.id ?? null,
    etapeTitre: etape?.titre ?? null,
  }
  livrables = [...livrables, nouveau]
  return nouveau
}

// Règle métier 8 : seuls les liens http et https sont acceptés.
function estLienWeb(texte) {
  try {
    return ['http:', 'https:'].includes(new URL(texte.trim()).protocol)
  } catch {
    return false // new URL() lève une erreur si le texte n'est pas une adresse
  }
}
