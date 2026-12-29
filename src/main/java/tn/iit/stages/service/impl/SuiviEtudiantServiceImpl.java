package tn.iit.stages.service.impl;

import java.net.URI;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import tn.iit.stages.entity.Avancement;
import tn.iit.stages.entity.EtapeStage;
import tn.iit.stages.entity.Livrable;
import tn.iit.stages.entity.Stage;
import tn.iit.stages.exception.RegleMetierException;
import tn.iit.stages.exception.RessourceIntrouvableException;
import tn.iit.stages.repository.AvancementRepository;
import tn.iit.stages.repository.LivrableRepository;
import tn.iit.stages.repository.StageRepository;
import tn.iit.stages.service.SuiviEtudiantService;

@Service
@RequiredArgsConstructor
@Transactional
public class SuiviEtudiantServiceImpl implements SuiviEtudiantService {

    private final StageRepository stages;
    private final AvancementRepository avancements;
    private final LivrableRepository livrables;
    private final ReglesStage regles;

    @Override
    public Avancement declarerAvancement(Long etudiantId, Avancement avancement, Long etapeId) {
        Stage stage = stageModifiable(etudiantId);
        int pourcentage = avancement.getPourcentage();
        if (pourcentage < 0 || pourcentage > 100) {
            throw new RegleMetierException("Le pourcentage doit être entre 0 et 100");
        }
        // Il ne baisse jamais : le dernier déclaré est donc aussi le plus grand.
        int dernier = stage.getAvancements().stream().mapToInt(Avancement::getPourcentage).max().orElse(0);
        if (pourcentage < dernier) {
            throw new RegleMetierException(
                    "Le pourcentage ne peut pas baisser : le dernier déclaré est " + dernier + " %");
        }
        avancement.setId(null);
        avancement.setEtape(etapeDuStage(stage, etapeId));
        stage.ajouterAvancement(avancement);
        return avancements.save(avancement);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Avancement> findAvancements(Long stageId) {
        regles.lire(stageId);
        // À date égale, le dernier enregistré d'abord.
        return avancements.findByStageIdOrderByDateDesc(stageId).stream()
                .sorted(Comparator.comparing(Avancement::getDate).thenComparing(Avancement::getId).reversed())
                .toList();
    }

    @Override
    public Livrable deposerLivrable(Long etudiantId, Livrable livrable, Long etapeId) {
        Stage stage = stageModifiable(etudiantId);
        if (!estUneAdresseWeb(livrable.getLien())) {
            throw new RegleMetierException("Le lien doit être une adresse http ou https valide");
        }
        livrable.setId(null);
        livrable.setEtape(etapeDuStage(stage, etapeId));
        stage.ajouterLivrable(livrable);
        return livrables.save(livrable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Livrable> findLivrables(Long stageId) {
        regles.lire(stageId);
        return livrables.findByStageIdOrderByDateDepotDesc(stageId).stream()
                .sorted(Comparator.comparing(Livrable::getDateDepot).thenComparing(Livrable::getId).reversed())
                .toList();
    }

    private Stage stageModifiable(Long etudiantId) {
        Stage stage = stages.findByEtudiantId(etudiantId)
                .orElseThrow(() -> new RessourceIntrouvableException("Cet étudiant n'a pas de stage"));
        ReglesStage.verifierEnCours(stage);
        return stage;
    }

    private static EtapeStage etapeDuStage(Stage stage, Long etapeId) {
        if (etapeId == null) {
            return null;
        }
        return stage.getEtapes().stream()
                .filter(etape -> etape.getId().equals(etapeId))
                .findFirst()
                .orElseThrow(() -> new RegleMetierException("Cette étape n'appartient pas à ce stage"));
    }

    /** Refuse aussi javascript: et les adresses avec identifiants (https://site-connu@autre-site). */
    private static boolean estUneAdresseWeb(String lien) {
        if (lien == null) {
            return false;
        }
        try {
            URI uri = URI.create(lien);
            boolean http = "http".equalsIgnoreCase(uri.getScheme()) || "https".equalsIgnoreCase(uri.getScheme());
            return http && uri.getHost() != null && uri.getUserInfo() == null;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
