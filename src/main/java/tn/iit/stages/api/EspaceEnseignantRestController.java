package tn.iit.stages.api;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.context.annotation.Lazy;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

import tn.iit.stages.dto.EtudiantSuiviDTO;
import tn.iit.stages.entity.Stage;
import tn.iit.stages.mapper.EtudiantMapper;
import tn.iit.stages.service.EtudiantService;
import tn.iit.stages.service.StageService;

/** Ce que l'enseignant connecté voit en arrivant. */
@Tag(name = "Espace enseignant")
@Lazy // provisoire, voir package-info
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class EspaceEnseignantRestController {

    private final EtudiantService etudiantService;
    private final StageService stageService;
    private final EtudiantMapper etudiantMapper;

    /** Mes étudiants, chacun avec le résumé de son stage. */
    @GetMapping("/enseignant/etudiants")
    public List<EtudiantSuiviDTO> mesEtudiants(@RequestParam Long enseignantId) {
        // L'étudiant ne connaît pas son stage : on range les stages par id d'étudiant pour les retrouver.
        Map<Long, Stage> stages = stageService.findByEncadrant(enseignantId).stream()
                .collect(Collectors.toMap(stage -> stage.getEtudiant().getId(), Function.identity()));
        return etudiantService.findByEncadrant(enseignantId).stream()
                .map(etudiant -> etudiantMapper.toSuiviDto(etudiant, stages.get(etudiant.getId())))
                .toList();
    }
}
