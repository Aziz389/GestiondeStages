// Données fictives, en attendant l'API (issue #13).
// Même forme que le futur StageDetailDTO : noms à plat et liste d'étapes.
export const stageFictif = {
  id: 1,
  sujet: 'Application de suivi des interventions techniques',
  description:
    'Concevoir et développer une application web pour planifier et suivre les interventions des techniciens.',
  dateDebut: '2026-10-05',
  dateFin: '2027-02-26',
  tuteurEntreprise: 'Sami Exemple',
  statut: 'EN_COURS',
  etudiantNom: 'Amine Exemple',
  entrepriseNom: 'Entreprise Démo',
  encadrantNom: 'Leila Exemple',
  etapes: [
    {
      id: 1,
      titre: 'Cahier des charges',
      ordre: 1,
      dateLimite: '2026-10-30',
      statut: 'VALIDEE',
      dateValidation: '2026-10-28',
      commentaireValidation: 'Périmètre clair, bon travail.',
    },
    {
      id: 2,
      titre: 'Conception',
      ordre: 2,
      dateLimite: '2026-11-30',
      statut: 'SOUMISE',
      dateValidation: null,
      commentaireValidation: null,
    },
    {
      id: 3,
      titre: 'Réalisation',
      ordre: 3,
      dateLimite: '2027-01-29',
      statut: 'A_FAIRE',
      dateValidation: null,
      commentaireValidation: null,
    },
    {
      id: 4,
      titre: 'Rapport final',
      ordre: 4,
      dateLimite: '2027-02-19',
      statut: 'A_FAIRE',
      dateValidation: null,
      commentaireValidation: null,
    },
  ],
}

// Même forme que le futur AvancementDTO.
export const avancementsFictifs = [
  {
    id: 1,
    date: '2026-10-26',
    description: 'Besoins recueillis auprès du tuteur et cahier des charges rédigé.',
    pourcentage: 20,
    etapeId: 1,
    etapeTitre: 'Cahier des charges',
  },
  {
    id: 2,
    date: '2026-11-27',
    description: 'Diagrammes de classes et de séquence terminés, maquettes validées.',
    pourcentage: 40,
    etapeId: 2,
    etapeTitre: 'Conception',
  },
]
// Même forme que le futur LivrableDTO.
export const livrablesFictifs = [
  {
    id: 1,
    titre: 'Cahier des charges v1',
    lien: 'https://example.com/cahier-des-charges.pdf',
    description: 'Version validée par le tuteur.',
    dateDepot: '2026-10-27',
    etapeId: 1,
    etapeTitre: 'Cahier des charges',
  },
  {
    id: 2,
    titre: 'Dossier de conception',
    lien: 'https://example.com/conception.pdf',
    description: null,
    dateDepot: '2026-11-28',
    etapeId: 2,
    etapeTitre: 'Conception',
  },
]
// Même forme que le futur ObservationDTO.
export const observationsFictives = [
  {
    id: 1,
    date: '2026-10-28',
    type: 'OBSERVATION',
    contenu: 'Le périmètre est clair et les besoins sont bien décrits.',
    auteurNom: 'Leila Exemple',
    reunionId: null,
    reunionDate: null,
  },
  {
    id: 2,
    date: '2026-11-18',
    type: 'RECOMMANDATION',
    contenu:
      'Avant de coder :\n- ajouter un diagramme de séquence pour la planification ;\n- préciser les cas d’erreur.',
    auteurNom: 'Leila Exemple',
    reunionId: 1,
    reunionDate: '2026-11-18T10:00:00',
  },
]
// Forme prévue : EtudiantDTO + résumé du stage (null si l'étudiant n'en a pas).
export const etudiantsFictifs = [
  {
    id: 1,
    nom: 'Exemple',
    prenom: 'Amine',
    email: 'amine@example.com',
    matricule: 'ETU-001',
    filiere: 'Génie logiciel',
    niveau: '3e année',
    stage: {
      id: 1,
      sujet: 'Application de suivi des interventions techniques',
      entrepriseNom: 'Entreprise Démo',
      statut: 'EN_COURS',
    },
  },
  {
    id: 2,
    nom: 'Modèle',
    prenom: 'Ines',
    email: 'ines@example.com',
    matricule: 'ETU-002',
    filiere: 'Génie logiciel',
    niveau: null,
    stage: {
      id: 2,
      sujet: 'Tableau de bord des ventes',
      entrepriseNom: 'Société Test',
      statut: 'EN_ATTENTE',
    },
  },
  {
    id: 3,
    nom: 'Fictif',
    prenom: 'Karim',
    email: 'karim@example.com',
    matricule: 'ETU-003',
    filiere: 'Réseaux',
    niveau: '3e année',
    stage: null,
  },
]