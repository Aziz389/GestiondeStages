package tn.iit.stages.api;

import org.springframework.context.annotation.Lazy;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import tn.iit.stages.dto.DecisionEtapeRequest;
import tn.iit.stages.dto.EtapeDTO;
import tn.iit.stages.mapper.StageMapper;
import tn.iit.stages.service.EtapeService;

/** Étapes d'un stage : l'étudiant soumet, l'encadrant valide ou rejette. */
@Tag(name = "Étapes")
@Lazy // provisoire, voir package-info
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class EtapeRestController {

    private final EtapeService etapeService;
    private final StageMapper stageMapper;
    private final Acces acces;

    @PatchMapping("/etapes/{id}/soumettre")
    public EtapeDTO soumettre(@PathVariable Long id) {
        return stageMapper.toDto(etapeService.soumettre(id, acces.monId()));
    }

    @PatchMapping("/etapes/{id}/valider")
    public EtapeDTO valider(@PathVariable Long id,
            @Valid @RequestBody DecisionEtapeRequest requete) {
        return stageMapper.toDto(etapeService.valider(id, acces.monId(), requete.commentaire()));
    }

    @PatchMapping("/etapes/{id}/rejeter")
    public EtapeDTO rejeter(@PathVariable Long id,
            @Valid @RequestBody DecisionEtapeRequest requete) {
        return stageMapper.toDto(etapeService.rejeter(id, acces.monId(), requete.commentaire()));
    }
}
