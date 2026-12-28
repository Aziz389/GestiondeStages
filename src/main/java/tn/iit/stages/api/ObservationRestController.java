package tn.iit.stages.api;

import java.util.List;

import org.springframework.context.annotation.Lazy;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import tn.iit.stages.dto.ObservationDTO;
import tn.iit.stages.dto.ObservationRequest;
import tn.iit.stages.mapper.SuiviMapper;
import tn.iit.stages.service.ObservationService;

/** Observations et recommandations de l'encadrant sur un stage. */
@Tag(name = "Observations")
@Lazy // provisoire, voir package-info
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ObservationRestController {

    private final ObservationService observationService;
    private final SuiviMapper suiviMapper;

    @GetMapping("/stages/{stageId}/observations")
    public List<ObservationDTO> lister(@PathVariable Long stageId) {
        return observationService.findByStage(stageId).stream().map(suiviMapper::toDto).toList();
    }

    @PostMapping("/stages/{stageId}/observations")
    @ResponseStatus(HttpStatus.CREATED)
    public ObservationDTO ajouter(@PathVariable Long stageId, @RequestParam Long enseignantId,
            @Valid @RequestBody ObservationRequest requete) {
        return suiviMapper.toDto(observationService.ajouter(
                stageId, enseignantId, suiviMapper.toEntity(requete), requete.reunionId()));
    }
}
