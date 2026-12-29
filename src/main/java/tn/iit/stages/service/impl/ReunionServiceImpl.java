package tn.iit.stages.service.impl;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import tn.iit.stages.entity.Reunion;
import tn.iit.stages.entity.Stage;
import tn.iit.stages.entity.StatutReunion;
import tn.iit.stages.exception.RegleMetierException;
import tn.iit.stages.exception.RessourceIntrouvableException;
import tn.iit.stages.repository.ReunionRepository;
import tn.iit.stages.service.ReunionService;

@Service
@RequiredArgsConstructor
@Transactional
public class ReunionServiceImpl implements ReunionService {

    private final ReunionRepository reunions;
    private final ReglesStage regles;

    @Override
    @Transactional(readOnly = true)
    public List<Reunion> findByStage(Long stageId) {
        regles.lire(stageId);
        return reunions.findByStageIdOrderByDateHeureDesc(stageId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Reunion> findAVenir(Long enseignantId) {
        return reunions.findByStageEtudiantEncadrantIdAndDateHeureAfter(enseignantId, LocalDateTime.now()).stream()
                .filter(reunion -> reunion.getStatut() == StatutReunion.PLANIFIEE)
                .sorted(Comparator.comparing(Reunion::getDateHeure))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Reunion findById(Long id) {
        Reunion reunion = trouver(id);
        regles.verifierLecture(reunion.getStage());
        return reunion;
    }

    @Override
    public Reunion planifier(Long stageId, Long enseignantId, Reunion reunion) {
        Stage stage = regles.trouver(stageId);
        ReglesStage.verifierEncadrant(stage, enseignantId);
        reunion.setId(null);
        reunion.setStatut(StatutReunion.PLANIFIEE);
        reunion.setCompteRendu(null);
        stage.ajouterReunion(reunion);
        return reunions.save(reunion);
    }

    @Override
    public Reunion update(Long id, Long enseignantId, Reunion saisie) {
        Reunion reunion = trouverPlanifiee(id, enseignantId);
        reunion.setDateHeure(saisie.getDateHeure());
        reunion.setLieu(saisie.getLieu());
        reunion.setOrdreDuJour(saisie.getOrdreDuJour());
        return reunion;
    }

    @Override
    public Reunion marquerEffectuee(Long id, Long enseignantId, String compteRendu) {
        Reunion reunion = trouverPlanifiee(id, enseignantId);
        reunion.setStatut(StatutReunion.EFFECTUEE);
        reunion.setCompteRendu(compteRendu);
        return reunion;
    }

    @Override
    public Reunion annuler(Long id, Long enseignantId) {
        Reunion reunion = trouverPlanifiee(id, enseignantId);
        reunion.setStatut(StatutReunion.ANNULEE);
        return reunion;
    }

    private Reunion trouver(Long id) {
        return reunions.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Réunion", id));
    }

    private Reunion trouverPlanifiee(Long id, Long enseignantId) {
        Reunion reunion = trouver(id);
        ReglesStage.verifierEncadrant(reunion.getStage(), enseignantId);
        if (reunion.getStatut() != StatutReunion.PLANIFIEE) {
            throw new RegleMetierException("Seule une réunion planifiée peut être modifiée");
        }
        return reunion;
    }
}
