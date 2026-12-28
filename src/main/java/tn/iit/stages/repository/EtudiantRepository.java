package tn.iit.stages.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.iit.stages.entity.Etudiant;

public interface EtudiantRepository extends JpaRepository<Etudiant, Long> {

    List<Etudiant> findByEncadrantId(Long enseignantId);

    /** Étudiants pas encore affectés. */
    List<Etudiant> findByEncadrantIsNull();

    boolean existsByMatricule(String matricule);
}
