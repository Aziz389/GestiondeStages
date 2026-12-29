package tn.iit.stages.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import tn.iit.stages.entity.EtapeStage;
import tn.iit.stages.entity.Etudiant;
import tn.iit.stages.entity.Stage;
import tn.iit.stages.entity.StatutEtape;
import tn.iit.stages.entity.StatutStage;
import tn.iit.stages.exception.RegleMetierException;
import tn.iit.stages.exception.RessourceIntrouvableException;
import tn.iit.stages.repository.StageRepository;
import tn.iit.stages.service.EntrepriseService;
import tn.iit.stages.service.EtudiantService;
import tn.iit.stages.service.StageService;

@Service
@RequiredArgsConstructor
@Transactional
public class StageServiceImpl implements StageService {

    private static final List<String> ETAPES_PAR_DEFAUT =
            List.of("Cahier des charges", "Conception", "Réalisation", "Rapport final");

    private final StageRepository stages;
    private final EtudiantService etudiants;
    private final EntrepriseService entreprises;
    private final ReglesStage regles;

    @Override
    @Transactional(readOnly = true)
    public List<Stage> findAll() {
        return stages.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Stage findById(Long id) {
        return regles.lire(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Stage findByEtudiant(Long etudiantId) {
        return stages.findByEtudiantId(etudiantId)
                .map(regles::verifierLecture)
                .orElseThrow(() -> new RessourceIntrouvableException("Cet étudiant n'a pas de stage"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Stage> findByEncadrant(Long enseignantId) {
        return stages.findByEtudiantEncadrantId(enseignantId);
    }

    @Override
    public Stage create(Stage stage, Long etudiantId, Long entrepriseId) {
        verifierDates(stage);
        Etudiant etudiant = etudiants.findById(etudiantId);
        if (stages.findByEtudiantId(etudiantId).isPresent()) {
            throw new RegleMetierException("Cet étudiant a déjà un stage");
        }
        stage.setId(null); // toujours une création
        stage.setEtudiant(etudiant);
        stage.setEntreprise(entreprises.findById(entrepriseId));
        stage.setStatut(StatutStage.EN_ATTENTE);
        for (int i = 0; i < ETAPES_PAR_DEFAUT.size(); i++) {
            EtapeStage etape = new EtapeStage();
            etape.setTitre(ETAPES_PAR_DEFAUT.get(i));
            etape.setOrdre(i + 1);
            stage.ajouterEtape(etape);
        }
        return stages.save(stage);
    }

    @Override
    public Stage update(Long id, Stage saisie) {
        verifierDates(saisie);
        Stage stage = regles.trouver(id);
        if (saisie.getEntreprise() != null) {
            stage.setEntreprise(entreprises.findById(saisie.getEntreprise().getId()));
        }
        stage.setSujet(saisie.getSujet());
        stage.setDescription(saisie.getDescription());
        stage.setDateDebut(saisie.getDateDebut());
        stage.setDateFin(saisie.getDateFin());
        stage.setTuteurEntreprise(saisie.getTuteurEntreprise());
        return stage;
    }

    @Override
    public Stage changerStatut(Long id, StatutStage statut) {
        Stage stage = regles.trouver(id);
        switch (statut) {
            case EN_COURS -> {
                if (stage.getEtudiant().getEncadrant() == null) {
                    throw new RegleMetierException("Affectez un encadrant avant de démarrer le stage");
                }
            }
            case TERMINE, VALIDE -> {
                if (!toutesLesEtapesValidees(stage)) {
                    throw new RegleMetierException("Toutes les étapes du stage doivent être validées");
                }
            }
            case EN_ATTENTE, ANNULE -> { } // toujours possible
        }
        stage.setStatut(statut);
        return stage;
    }

    @Override
    public void delete(Long id) {
        stages.delete(regles.trouver(id));
    }

    static boolean toutesLesEtapesValidees(Stage stage) {
        return stage.getEtapes().stream().allMatch(etape -> etape.getStatut() == StatutEtape.VALIDEE);
    }

    private static void verifierDates(Stage stage) {
        if (stage.getDateDebut() == null || stage.getDateFin() == null) {
            throw new RegleMetierException("Les dates de début et de fin sont obligatoires");
        }
        if (!stage.getDateFin().isAfter(stage.getDateDebut())) {
            throw new RegleMetierException("La date de fin doit être après la date de début");
        }
    }
}
