package tn.iit.stages.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.iit.stages.entity.Reunion;

public interface ReunionRepository extends JpaRepository<Reunion, Long> {

    List<Reunion> findByStageIdOrderByDateHeureDesc(Long stageId);

    /** Réunions d'un encadrant après une date, quel que soit leur statut. */
    List<Reunion> findByStageEtudiantEncadrantIdAndDateHeureAfter(Long enseignantId, LocalDateTime date);
}
