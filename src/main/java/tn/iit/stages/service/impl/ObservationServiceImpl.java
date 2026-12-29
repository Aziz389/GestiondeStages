package tn.iit.stages.service.impl;

import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import tn.iit.stages.entity.Observation;
import tn.iit.stages.entity.Reunion;
import tn.iit.stages.entity.Stage;
import tn.iit.stages.exception.AccesRefuseException;
import tn.iit.stages.exception.RegleMetierException;
import tn.iit.stages.exception.RessourceIntrouvableException;
import tn.iit.stages.repository.ObservationRepository;
import tn.iit.stages.service.ObservationService;

@Service
@RequiredArgsConstructor
@Transactional
public class ObservationServiceImpl implements ObservationService {

    private final ObservationRepository observations;
    private final ReglesStage regles;

    @Override
    public Observation ajouter(Long stageId, Long enseignantId, Observation observation, Long reunionId) {
        Stage stage = regles.trouver(stageId);
        ReglesStage.verifierEncadrant(stage, enseignantId);
        observation.setId(null);
        observation.setAuteur(stage.getEtudiant().getEncadrant());
        observation.setReunion(reunionDuStage(stage, reunionId));
        stage.ajouterObservation(observation);
        return observations.save(observation);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Observation> findByStage(Long stageId) {
        regles.lire(stageId);
        // À date égale, la dernière enregistrée d'abord.
        return observations.findByStageIdOrderByDateDesc(stageId).stream()
                .sorted(Comparator.comparing(Observation::getDate).thenComparing(Observation::getId).reversed())
                .toList();
    }

    @Override
    public void delete(Long id, Long enseignantId) {
        Observation observation = observations.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Observation", id));
        if (!observation.getAuteur().getId().equals(enseignantId)) {
            throw new AccesRefuseException("Seul l'auteur d'une observation peut la supprimer");
        }
        ReglesStage.verifierEnCours(observation.getStage());
        // orphanRemoval la supprime en base. Avec observations.delete, la cascade du stage
        // pourrait la réenregistrer.
        observation.getStage().getObservations().remove(observation);
    }

    private static Reunion reunionDuStage(Stage stage, Long reunionId) {
        if (reunionId == null) {
            return null;
        }
        return stage.getReunions().stream()
                .filter(reunion -> reunion.getId().equals(reunionId))
                .findFirst()
                .orElseThrow(() -> new RegleMetierException("Cette réunion n'appartient pas à ce stage"));
    }
}
