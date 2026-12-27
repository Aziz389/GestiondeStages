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
// ObservationDTO + stageId, pour retrouver les observations d'un stage.
export const observationsFictives = [
  {
    id: 1,
    date: '2026-10-28',
    type: 'OBSERVATION',
    contenu: 'Le périmètre est clair et les besoins sont bien décrits.',
    stageId: 1,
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
    stageId: 1,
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
      statut: 'EN_COURS',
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
  {
    id: 4,
    nom: 'Essai',
    prenom: 'Salma',
    email: 'salma@example.com',
    matricule: 'ETU-004',
    filiere: 'Réseaux',
    niveau: '3e année',
    stage: {
      id: 3,
      sujet: 'Supervision d’un réseau d’entreprise',
      entrepriseNom: 'Société Test',
      statut: 'EN_COURS',
    },
  },
]
// Stage 2 : l'étape 2 est soumise alors que l'étape 1 est rejetée (règle métier 5).
// Stage 3 : il ne reste que la dernière étape à valider (règle métier 6).
export const stagesFictifs = [
  stageFictif,
  {
    id: 2,
    sujet: 'Tableau de bord des ventes',
    description: 'Créer un tableau de bord pour suivre les ventes par région.',
    dateDebut: '2026-10-12',
    dateFin: '2027-02-26',
    tuteurEntreprise: null,
    statut: 'EN_COURS',
    etudiantNom: 'Ines Modèle',
    entrepriseNom: 'Société Test',
    encadrantNom: 'Leila Exemple',
    etapes: [
      etapeFictive(5, 1, 'Cahier des charges', '2026-10-30', 'REJETEE', null, 'Les besoins des utilisateurs manquent.'),
      etapeFictive(6, 2, 'Conception', '2026-11-30', 'SOUMISE'),
      etapeFictive(7, 3, 'Réalisation', '2027-01-29', 'A_FAIRE'),
      etapeFictive(8, 4, 'Rapport final', '2027-02-19', 'A_FAIRE'),
    ],
  },
  {
    id: 3,
    sujet: 'Supervision d’un réseau d’entreprise',
    description: 'Mettre en place un outil de supervision et des alertes.',
    dateDebut: '2026-09-07',
    dateFin: '2026-12-31',
    tuteurEntreprise: 'Hedi Exemple',
    statut: 'EN_COURS',
    etudiantNom: 'Salma Essai',
    entrepriseNom: 'Société Test',
    encadrantNom: 'Leila Exemple',
    etapes: [
      etapeFictive(9, 1, 'Cahier des charges', '2026-09-25', 'VALIDEE', '2026-09-24'),
      etapeFictive(10, 2, 'Conception', '2026-10-16', 'VALIDEE', '2026-10-15'),
      etapeFictive(11, 3, 'Réalisation', '2026-12-04', 'VALIDEE', '2026-12-03'),
      etapeFictive(12, 4, 'Rapport final', '2026-12-28', 'SOUMISE'),
    ],
  },
]

function etapeFictive(id, ordre, titre, dateLimite, statut, dateValidation = null, commentaireValidation = null) {
  return { id, ordre, titre, dateLimite, statut, dateValidation, commentaireValidation }
}

// ReunionDTO + stageId, pour retrouver les réunions d'un stage.
export const reunionsFictives = [
  {
    id: 1,
    stageId: 1,
    dateHeure: '2026-11-18T10:00:00',
    lieu: 'Bureau B12',
    ordreDuJour: 'Relecture du dossier de conception.',
    compteRendu: 'Conception bien avancée, diagramme de séquence à compléter.',
    statut: 'EFFECTUEE',
  },
  {
    id: 2,
    stageId: 1,
    dateHeure: '2027-01-08T14:00:00',
    lieu: 'Visioconférence',
    ordreDuJour: 'Démonstration de la première version.',
    compteRendu: null,
    statut: 'PLANIFIEE',
  },
]
