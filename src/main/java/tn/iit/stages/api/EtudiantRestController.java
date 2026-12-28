package tn.iit.stages.api;

import java.util.List;

import org.springframework.context.annotation.Lazy;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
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
import tn.iit.stages.dto.EtudiantDTO;
import tn.iit.stages.dto.EtudiantRequest;
import tn.iit.stages.mapper.EtudiantMapper;
import tn.iit.stages.service.EtudiantService;

/** Gestion des étudiants par l'administrateur. */
@Tag(name = "Étudiants")
@Lazy // provisoire, voir package-info
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class EtudiantRestController {

    private final EtudiantService etudiantService;
    private final EtudiantMapper etudiantMapper;

    @GetMapping("/etudiants")
    public List<EtudiantDTO> lister() {
        return etudiantService.findAll().stream().map(etudiantMapper::toDto).toList();
    }

    @PostMapping("/etudiants")
    @ResponseStatus(HttpStatus.CREATED)
    public EtudiantDTO creer(@Validated(Creation.class) @RequestBody EtudiantRequest requete) {
        return etudiantMapper.toDto(etudiantService.create(etudiantMapper.toEntity(requete)));
    }

    @GetMapping("/etudiants/{id}")
    public EtudiantDTO detail(@PathVariable Long id) {
        return etudiantMapper.toDto(etudiantService.findById(id));
    }

    @PutMapping("/etudiants/{id}")
    public EtudiantDTO modifier(@PathVariable Long id, @Valid @RequestBody EtudiantRequest requete) {
        return etudiantMapper.toDto(etudiantService.update(id, etudiantMapper.toEntity(requete)));
    }

    @DeleteMapping("/etudiants/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        etudiantService.delete(id);
    }

    @PutMapping("/etudiants/{id}/encadrant/{enseignantId}")
    public EtudiantDTO affecterEncadrant(@PathVariable Long id, @PathVariable Long enseignantId) {
        return etudiantMapper.toDto(etudiantService.affecterEncadrant(id, enseignantId));
    }
}
