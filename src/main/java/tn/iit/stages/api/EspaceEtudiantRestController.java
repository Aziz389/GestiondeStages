package tn.iit.stages.api;

import java.util.List;

import org.springframework.context.annotation.Lazy;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import tn.iit.stages.dto.AvancementDTO;
import tn.iit.stages.dto.AvancementRequest;
import tn.iit.stages.dto.LivrableDTO;
import tn.iit.stages.dto.LivrableRequest;
import tn.iit.stages.dto.ObservationDTO;
import tn.iit.stages.dto.StageDetailDTO;
import tn.iit.stages.mapper.StageMapper;
import tn.iit.stages.mapper.SuiviMapper;
import tn.iit.stages.service.ObservationService;
import tn.iit.stages.service.StageService;
import tn.iit.stages.service.SuiviEtudiantService;

/** Le stage de l'étudiant connecté et ce qu'il y déclare. */
@Tag(name = "Espace étudiant")
@Lazy // provisoire, voir package-info
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class EspaceEtudiantRestController {

    private final StageService stageService;
    private final SuiviEtudiantService suiviEtudiantService;
    private final ObservationService observationService;
    private final StageMapper stageMapper;
    private final SuiviMapper suiviMapper;

    @GetMapping("/etudiant/stage")
    public StageDetailDTO monStage(@RequestParam Long etudiantId) {
        return stageMapper.toDetailDto(stageService.findByEtudiant(etudiantId));
    }

    @GetMapping("/etudiant/avancements")
    public List<AvancementDTO> mesAvancements(@RequestParam Long etudiantId) {
        return suiviEtudiantService.findAvancements(idDeMonStage(etudiantId)).stream()
                .map(suiviMapper::toDto).toList();
    }

    @PostMapping("/etudiant/avancements")
    @ResponseStatus(HttpStatus.CREATED)
    public AvancementDTO declarerAvancement(@RequestParam Long etudiantId,
            @Valid @RequestBody AvancementRequest requete) {
        return suiviMapper.toDto(suiviEtudiantService.declarerAvancement(
                etudiantId, suiviMapper.toEntity(requete), requete.etapeId()));
    }

    @GetMapping("/etudiant/livrables")
    public List<LivrableDTO> mesLivrables(@RequestParam Long etudiantId) {
        return suiviEtudiantService.findLivrables(idDeMonStage(etudiantId)).stream()
                .map(suiviMapper::toDto).toList();
    }

    @PostMapping("/etudiant/livrables")
    @ResponseStatus(HttpStatus.CREATED)
    public LivrableDTO deposerLivrable(@RequestParam Long etudiantId,
            @Valid @RequestBody LivrableRequest requete) {
        return suiviMapper.toDto(suiviEtudiantService.deposerLivrable(
                etudiantId, suiviMapper.toEntity(requete), requete.etapeId()));
    }

    @GetMapping("/etudiant/observations")
    public List<ObservationDTO> mesObservations(@RequestParam Long etudiantId) {
        return observationService.findByStage(idDeMonStage(etudiantId)).stream()
                .map(suiviMapper::toDto).toList();
    }

    /** Le stage est retrouvé à partir de l'étudiant : il ne peut pas demander celui d'un autre. */
    private Long idDeMonStage(Long etudiantId) {
        return stageService.findByEtudiant(etudiantId).getId();
    }
}
