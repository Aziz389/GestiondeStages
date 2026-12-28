package tn.iit.stages.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.iit.stages.entity.Avancement;

public interface AvancementRepository extends JpaRepository<Avancement, Long> {

    List<Avancement> findByStageIdOrderByDateDesc(Long stageId);
}
