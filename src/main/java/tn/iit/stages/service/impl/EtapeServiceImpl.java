package tn.iit.stages.service.impl;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import tn.iit.stages.entity.EtapeStage;
import tn.iit.stages.entity.Stage;
import tn.iit.stages.entity.StatutEtape;
import tn.iit.stages.entity.StatutStage;
import tn.iit.stages.exception.RegleMetierException;
import tn.iit.stages.exception.RessourceIntrouvableException;
import tn.iit.stages.repository.EtapeStageRepository;
import tn.iit.stages.service.EtapeService;

@Service
@RequiredArgsConstructor
@Transactional
public class EtapeServiceImpl implements EtapeService {

    private final EtapeStageRepository etapes;
    private final ReglesStage regles;

    @Override
    @Transactional(readOnly = true)
    public List<EtapeStage> findByStage(Long stageId) {
        regles.lire(stageId);
        return etapes.findByStageIdOrderByOrdreAsc(stageId);
    }

    @Override
    public EtapeStage soumettre(Long etapeId, Long etudiantId) {
        EtapeStage etape = trouver(etapeId);
        ReglesStage.verifierEtudiant(etape.getStage(), etudiantId);
        if (etape.getStatut() == StatutEtape.SOUMISE || etape.getStatut() == StatutEtape.VALIDEE) {
            throw new RegleMetierException("Cette étape est déjà soumise ou validée");
        }
        etape.setStatut(StatutEtape.SOUMISE);
        return etape;
    }

    @Override
    public EtapeStage valider(Long etapeId, Long enseignantId, String commentaire) {
        EtapeStage etape = trouverSoumise(etapeId, enseignantId);
        Stage stage = etape.getStage();
        boolean precedentesValidees = stage.getEtapes().stream()
                .filter(autre -> autre.getOrdre() < etape.getOrdre())
                .allMatch(autre -> autre.getStatut() == StatutEtape.VALIDEE);
        if (!precedentesValidees) {
            throw new RegleMetierException("L'étape précédente n'est pas encore validée");
        }
        etape.setStatut(StatutEtape.VALIDEE);
        etape.setDateValidation(LocalDate.now());
        etape.setCommentaireValidation(nettoyer(commentaire));
        if (StageServiceImpl.toutesLesEtapesValidees(stage)) {
            stage.setStatut(StatutStage.TERMINE);
        }
        return etape;
    }

    @Override
    public EtapeStage rejeter(Long etapeId, Long enseignantId, String commentaire) {
        EtapeStage etape = trouverSoumise(etapeId, enseignantId);
        etape.setStatut(StatutEtape.REJETEE);
        etape.setCommentaireValidation(nettoyer(commentaire));
        return etape;
    }

    private EtapeStage trouver(Long id) {
        return etapes.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Étape", id));
    }

    private EtapeStage trouverSoumise(Long etapeId, Long enseignantId) {
        EtapeStage etape = trouver(etapeId);
        ReglesStage.verifierEncadrant(etape.getStage(), enseignantId);
        if (etape.getStatut() != StatutEtape.SOUMISE) {
            throw new RegleMetierException("Cette étape n'est pas soumise");
        }
        return etape;
    }

    private static String nettoyer(String commentaire) {
        return commentaire == null || commentaire.isBlank() ? null : commentaire.strip();
    }
}
