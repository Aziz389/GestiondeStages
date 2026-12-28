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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import tn.iit.stages.dto.Creation;
import tn.iit.stages.dto.EntrepriseDTO;
import tn.iit.stages.dto.EntrepriseRequest;
import tn.iit.stages.entity.Entreprise;
import tn.iit.stages.mapper.EntrepriseMapper;
import tn.iit.stages.service.EntrepriseService;

/** Gestion des entreprises d'accueil par l'administrateur. */
@Tag(name = "Entreprises")
@Lazy // provisoire, voir package-info
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class EntrepriseRestController {

    private final EntrepriseService entrepriseService;
    private final EntrepriseMapper entrepriseMapper;

    /** Sans ?nom=, donne toutes les entreprises. */
    @GetMapping("/entreprises")
    public List<EntrepriseDTO> lister(@RequestParam(required = false) String nom) {
        List<Entreprise> entreprises = nom == null || nom.isBlank()
                ? entrepriseService.findAll()
                : entrepriseService.search(nom.strip());
        return entreprises.stream().map(entrepriseMapper::toDto).toList();
    }

    @PostMapping("/entreprises")
    @ResponseStatus(HttpStatus.CREATED)
    public EntrepriseDTO creer(@Validated(Creation.class) @RequestBody EntrepriseRequest requete) {
        return entrepriseMapper.toDto(entrepriseService.create(entrepriseMapper.toEntity(requete)));
    }

    @GetMapping("/entreprises/{id}")
    public EntrepriseDTO detail(@PathVariable Long id) {
        return entrepriseMapper.toDto(entrepriseService.findById(id));
    }

    @PutMapping("/entreprises/{id}")
    public EntrepriseDTO modifier(@PathVariable Long id, @Valid @RequestBody EntrepriseRequest requete) {
        return entrepriseMapper.toDto(entrepriseService.update(id, entrepriseMapper.toEntity(requete)));
    }

    @DeleteMapping("/entreprises/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        entrepriseService.delete(id);
    }
}
