package tn.iit.stages.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import tn.iit.stages.entity.Etudiant;
import tn.iit.stages.entity.Role;
import tn.iit.stages.exception.DoublonException;
import tn.iit.stages.exception.RegleMetierException;
import tn.iit.stages.exception.RessourceIntrouvableException;
import tn.iit.stages.repository.EtudiantRepository;
import tn.iit.stages.repository.StageRepository;
import tn.iit.stages.service.EnseignantService;
import tn.iit.stages.service.EtudiantService;

@Service
@RequiredArgsConstructor
@Transactional
public class EtudiantServiceImpl implements EtudiantService {

    private final EtudiantRepository etudiants;
    private final StageRepository stages;
    private final EnseignantService enseignants;
    private final Comptes comptes;

    @Override
    @Transactional(readOnly = true)
    public List<Etudiant> findAll() {
        return etudiants.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Etudiant findById(Long id) {
        return etudiants.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Étudiant", id));
    }

    @Override
    public Etudiant create(Etudiant etudiant) {
        verifierMatricule(etudiant.getMatricule());
        comptes.preparer(etudiant, Role.ETUDIANT);
        return etudiants.save(etudiant);
    }

    @Override
    public Etudiant update(Long id, Etudiant saisie) {
        Etudiant etudiant = findById(id);
        // Comme MySQL, on ne distingue pas les majuscules : corriger m12 en M12 n'est pas un doublon.
        if (!etudiant.getMatricule().equalsIgnoreCase(saisie.getMatricule())) {
            verifierMatricule(saisie.getMatricule());
        }
        comptes.modifier(etudiant, saisie);
        etudiant.setMatricule(saisie.getMatricule());
        etudiant.setFiliere(saisie.getFiliere());
        etudiant.setNiveau(saisie.getNiveau());
        return etudiant;
    }

    @Override
    public void delete(Long id) {
        Etudiant etudiant = findById(id);
        if (stages.findByEtudiantId(id).isPresent()) {
            throw new RegleMetierException("Cet étudiant a un stage : supprimez d'abord le stage");
        }
        etudiants.delete(etudiant);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Etudiant> findByEncadrant(Long enseignantId) {
        return etudiants.findByEncadrantId(enseignantId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Etudiant> findNonAffectes() {
        return etudiants.findByEncadrantIsNull();
    }

    @Override
    public Etudiant affecterEncadrant(Long etudiantId, Long enseignantId) {
        Etudiant etudiant = findById(etudiantId);
        etudiant.setEncadrant(enseignants.findById(enseignantId));
        return etudiant;
    }

    private void verifierMatricule(String matricule) {
        if (etudiants.existsByMatricule(matricule)) {
            throw new DoublonException("Le matricule " + matricule + " est déjà utilisé");
        }
    }
}
