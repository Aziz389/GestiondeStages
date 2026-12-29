package tn.iit.stages.api;

import java.util.List;

import org.springframework.context.annotation.Lazy;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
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
    private final Acces acces;

    @GetMapping("/etudiant/stage")
    public StageDetailDTO monStage() {
        return stageMapper.toDetailDto(stageService.findByEtudiant(acces.monId()));
    }

    @GetMapping("/etudiant/avancements")
    public List<AvancementDTO> mesAvancements() {
        return suiviEtudiantService.findAvancements(idDeMonStage()).stream()
                .map(suiviMapper::toDto).toList();
    }

    @PostMapping("/etudiant/avancements")
    @ResponseStatus(HttpStatus.CREATED)
    public AvancementDTO declarerAvancement(@Valid @RequestBody AvancementRequest requete) {
        return suiviMapper.toDto(suiviEtudiantService.declarerAvancement(
                acces.monId(), suiviMapper.toEntity(requete), requete.etapeId()));
    }

    @GetMapping("/etudiant/livrables")
    public List<LivrableDTO> mesLivrables() {
        return suiviEtudiantService.findLivrables(idDeMonStage()).stream()
                .map(suiviMapper::toDto).toList();
    }

    @PostMapping("/etudiant/livrables")
    @ResponseStatus(HttpStatus.CREATED)
    public LivrableDTO deposerLivrable(@Valid @RequestBody LivrableRequest requete) {
        return suiviMapper.toDto(suiviEtudiantService.deposerLivrable(
                acces.monId(), suiviMapper.toEntity(requete), requete.etapeId()));
    }

    @GetMapping("/etudiant/observations")
    public List<ObservationDTO> mesObservations() {
        return observationService.findByStage(idDeMonStage()).stream()
                .map(suiviMapper::toDto).toList();
    }

    /** Le stage est retrouvé à partir de l'étudiant connecté : il ne peut pas demander celui d'un autre. */
    private Long idDeMonStage() {
        return stageService.findByEtudiant(acces.monId()).getId();
    }
}
