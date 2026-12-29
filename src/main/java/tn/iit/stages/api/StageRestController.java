package tn.iit.stages.api;

import java.util.List;

import org.springframework.context.annotation.Lazy;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import tn.iit.stages.dto.Creation;
import tn.iit.stages.dto.StageDTO;
import tn.iit.stages.dto.StageDetailDTO;
import tn.iit.stages.dto.StageRequest;
import tn.iit.stages.dto.StatutStageRequest;
import tn.iit.stages.mapper.StageMapper;
import tn.iit.stages.service.StageService;

/** Gestion des stages. */
@Tag(name = "Stages")
@Lazy // provisoire, voir package-info
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class StageRestController {

    private final StageService stageService;
    private final StageMapper stageMapper;
    private final Acces acces;

    @GetMapping("/stages")
    public List<StageDTO> lister() {
        return stageService.findAll().stream().map(stageMapper::toDto).toList();
    }

    @PostMapping("/stages")
    @ResponseStatus(HttpStatus.CREATED)
    public StageDTO creer(@Validated(Creation.class) @RequestBody StageRequest requete) {
        return stageMapper.toDto(stageService.create(
                stageMapper.toEntity(requete), requete.etudiantId(), requete.entrepriseId()));
    }

    /** Stage complet, avec ses étapes. */
    @GetMapping("/stages/{id}")
    public StageDetailDTO detail(@PathVariable Long id) {
        return stageMapper.toDetailDto(acces.stageLisible(id));
    }

    @PutMapping("/stages/{id}")
    public StageDTO modifier(@PathVariable Long id, @Valid @RequestBody StageRequest requete) {
        return stageMapper.toDto(stageService.update(id, stageMapper.toEntity(requete)));
    }

    @PatchMapping("/stages/{id}/statut")
    public StageDTO changerStatut(@PathVariable Long id, @Valid @RequestBody StatutStageRequest requete) {
        return stageMapper.toDto(stageService.changerStatut(id, requete.statut()));
    }

    @DeleteMapping("/stages/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        stageService.delete(id);
    }
}
