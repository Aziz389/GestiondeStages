package tn.iit.stages.service.impl;

import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import tn.iit.stages.entity.Enseignant;
import tn.iit.stages.entity.Role;
import tn.iit.stages.exception.RegleMetierException;
import tn.iit.stages.exception.RessourceIntrouvableException;
import tn.iit.stages.repository.EnseignantRepository;
import tn.iit.stages.repository.EtudiantRepository;
import tn.iit.stages.service.EnseignantService;

@Service
@RequiredArgsConstructor
@Transactional
public class EnseignantServiceImpl implements EnseignantService {

    private final EnseignantRepository enseignants;
    private final EtudiantRepository etudiants;
    private final Comptes comptes;

    @Override
    @Transactional(readOnly = true)
    public List<Enseignant> findAll() {
        return enseignants.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Enseignant findById(Long id) {
        return enseignants.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Enseignant", id));
    }

    @Override
    public Enseignant create(Enseignant enseignant) {
        comptes.preparer(enseignant, Role.ENSEIGNANT);
        return enseignants.save(enseignant);
    }

    @Override
    public Enseignant update(Long id, Enseignant saisie) {
        Enseignant enseignant = findById(id);
        comptes.modifier(enseignant, saisie);
        enseignant.setGrade(saisie.getGrade());
        enseignant.setDepartement(saisie.getDepartement());
        enseignant.setSpecialite(saisie.getSpecialite());
        return enseignant;
    }

    @Override
    public void delete(Long id) {
        Enseignant enseignant = findById(id);
        if (!etudiants.findByEncadrantId(id).isEmpty()) {
            throw new RegleMetierException("Cet enseignant encadre encore des étudiants");
        }
        // Un ancien encadrant peut être l'auteur d'observations : la base refuse alors la suppression.
        try {
            enseignants.delete(enseignant);
            enseignants.flush();
        } catch (DataIntegrityViolationException e) {
            throw new RegleMetierException("Cet enseignant a écrit des observations sur un stage");
        }
    }
}
