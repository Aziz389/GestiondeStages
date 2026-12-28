package tn.iit.stages.api;

import java.util.List;

import org.springframework.context.annotation.Lazy;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import tn.iit.stages.dto.CompteRenduRequest;
import tn.iit.stages.dto.ReunionDTO;
import tn.iit.stages.dto.ReunionRequest;
import tn.iit.stages.mapper.SuiviMapper;
import tn.iit.stages.service.ReunionService;

/** Réunions de suivi d'un stage. */
@Tag(name = "Réunions")
@Lazy // provisoire, voir package-info
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ReunionRestController {

    private final ReunionService reunionService;
    private final SuiviMapper suiviMapper;

    @GetMapping("/stages/{stageId}/reunions")
    public List<ReunionDTO> lister(@PathVariable Long stageId) {
        return reunionService.findByStage(stageId).stream().map(suiviMapper::toDto).toList();
    }

    @PostMapping("/stages/{stageId}/reunions")
    @ResponseStatus(HttpStatus.CREATED)
    public ReunionDTO planifier(@PathVariable Long stageId, @RequestParam Long enseignantId,
            @Valid @RequestBody ReunionRequest requete) {
        return suiviMapper.toDto(reunionService.planifier(stageId, enseignantId, suiviMapper.toEntity(requete)));
    }

    @PutMapping("/reunions/{id}")
    public ReunionDTO modifier(@PathVariable Long id, @RequestParam Long enseignantId,
            @Valid @RequestBody ReunionRequest requete) {
        return suiviMapper.toDto(reunionService.update(id, enseignantId, suiviMapper.toEntity(requete)));
    }

    @PatchMapping("/reunions/{id}/effectuee")
    public ReunionDTO marquerEffectuee(@PathVariable Long id, @RequestParam Long enseignantId,
            @Valid @RequestBody CompteRenduRequest requete) {
        return suiviMapper.toDto(reunionService.marquerEffectuee(id, enseignantId, requete.compteRendu()));
    }

    @PatchMapping("/reunions/{id}/annuler")
    public ReunionDTO annuler(@PathVariable Long id, @RequestParam Long enseignantId) {
        return suiviMapper.toDto(reunionService.annuler(id, enseignantId));
    }
}
