// Les clés sont les valeurs des enums Java StatutStage, StatutEtape,
// TypeObservation et StatutReunion.
const STATUTS = {
  // StatutStage
  EN_ATTENTE: { libelle: 'En attente', couleur: 'gris' },
  EN_COURS: { libelle: 'En cours', couleur: 'bleu' }, // aussi dans StatutEtape
  TERMINE: { libelle: 'Terminé', couleur: 'vert' },
  VALIDE: { libelle: 'Validé', couleur: 'vert' },
  ANNULE: { libelle: 'Annulé', couleur: 'rouge' },
  // StatutEtape
  A_FAIRE: { libelle: 'À faire', couleur: 'gris' },
  SOUMISE: { libelle: 'En attente de validation', couleur: 'orange' },
  VALIDEE: { libelle: 'Validée', couleur: 'vert' },
  REJETEE: { libelle: 'À corriger', couleur: 'rouge' },
  // TypeObservation
  OBSERVATION: { libelle: 'Observation', couleur: 'bleu' },
  RECOMMANDATION: { libelle: 'Recommandation', couleur: 'orange' },
  // StatutReunion
  PLANIFIEE: { libelle: 'Planifiée', couleur: 'bleu' },
  EFFECTUEE: { libelle: 'Effectuée', couleur: 'vert' },
  ANNULEE: { libelle: 'Annulée', couleur: 'rouge' },
}

export default function BadgeStatut({ statut }) {
  const { libelle, couleur } = STATUTS[statut] ?? { libelle: statut, couleur: 'gris' }
  return <span className={`badge badge-${couleur}`}>{libelle}</span>
}
