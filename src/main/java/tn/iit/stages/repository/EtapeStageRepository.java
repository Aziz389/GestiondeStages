package tn.iit.stages.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.iit.stages.entity.EtapeStage;
import tn.iit.stages.entity.StatutEtape;

public interface EtapeStageRepository extends JpaRepository<EtapeStage, Long> {

    List<EtapeStage> findByStageIdOrderByOrdreAsc(Long stageId);

    long countByStatut(StatutEtape statut);
}
