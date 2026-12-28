package tn.iit.stages.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import tn.iit.stages.entity.Stage;
import tn.iit.stages.entity.StatutStage;

public interface StageRepository extends JpaRepository<Stage, Long> {

    Optional<Stage> findByEtudiantId(Long etudiantId);

    List<Stage> findByEtudiantEncadrantId(Long enseignantId);

    List<Stage> findByEntrepriseId(Long entrepriseId);

    long countByStatut(StatutStage statut);

    /** Nombre de stages de chaque entreprise qui en a au moins un. */
    @Query("""
            select s.entreprise.nom as entreprise, count(s) as total
            from Stage s
            group by s.entreprise.id, s.entreprise.nom
            """)
    List<StagesParEntreprise> compterParEntreprise();

    /** Une ligne du résultat de compterParEntreprise(). */
    interface StagesParEntreprise {
        String getEntreprise();

        long getTotal();
    }
}
