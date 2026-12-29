package tn.iit.stages.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import tn.iit.stages.entity.Entreprise;
import tn.iit.stages.exception.RegleMetierException;
import tn.iit.stages.exception.RessourceIntrouvableException;
import tn.iit.stages.repository.EntrepriseRepository;
import tn.iit.stages.repository.StageRepository;
import tn.iit.stages.service.EntrepriseService;

@Service
@RequiredArgsConstructor
@Transactional
public class EntrepriseServiceImpl implements EntrepriseService {

    private final EntrepriseRepository entreprises;
    private final StageRepository stages;

    @Override
    @Transactional(readOnly = true)
    public List<Entreprise> findAll() {
        return entreprises.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Entreprise> search(String nom) {
        return entreprises.findByNomContainingIgnoreCase(nom);
    }

    @Override
    @Transactional(readOnly = true)
    public Entreprise findById(Long id) {
        return entreprises.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Entreprise", id));
    }

    @Override
    public Entreprise create(Entreprise entreprise) {
        entreprise.setId(null); // toujours une création
        return entreprises.save(entreprise);
    }

    @Override
    public Entreprise update(Long id, Entreprise saisie) {
        Entreprise entreprise = findById(id);
        entreprise.setNom(saisie.getNom());
        entreprise.setSecteur(saisie.getSecteur());
        entreprise.setAdresse(saisie.getAdresse());
        entreprise.setVille(saisie.getVille());
        entreprise.setEmail(saisie.getEmail());
        entreprise.setTelephone(saisie.getTelephone());
        return entreprise;
    }

    @Override
    public void delete(Long id) {
        Entreprise entreprise = findById(id);
        if (!stages.findByEntrepriseId(id).isEmpty()) {
            throw new RegleMetierException("Cette entreprise a des stages");
        }
        entreprises.delete(entreprise);
    }
}
