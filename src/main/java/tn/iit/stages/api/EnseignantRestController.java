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
import tn.iit.stages.dto.EnseignantDTO;
import tn.iit.stages.dto.EnseignantRequest;
import tn.iit.stages.mapper.EnseignantMapper;
import tn.iit.stages.service.EnseignantService;

/** Gestion des enseignants par l'administrateur. */
@Tag(name = "Enseignants")
@Lazy // provisoire, voir package-info
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class EnseignantRestController {

    private final EnseignantService enseignantService;
    private final EnseignantMapper enseignantMapper;

    @GetMapping("/enseignants")
    public List<EnseignantDTO> lister() {
        return enseignantService.findAll().stream().map(enseignantMapper::toDto).toList();
    }

    @PostMapping("/enseignants")
    @ResponseStatus(HttpStatus.CREATED)
    public EnseignantDTO creer(@Validated(Creation.class) @RequestBody EnseignantRequest requete) {
        return enseignantMapper.toDto(enseignantService.create(enseignantMapper.toEntity(requete)));
    }

    @GetMapping("/enseignants/{id}")
    public EnseignantDTO detail(@PathVariable Long id) {
        return enseignantMapper.toDto(enseignantService.findById(id));
    }

    @PutMapping("/enseignants/{id}")
    public EnseignantDTO modifier(@PathVariable Long id, @Valid @RequestBody EnseignantRequest requete) {
        return enseignantMapper.toDto(enseignantService.update(id, enseignantMapper.toEntity(requete)));
    }

    @DeleteMapping("/enseignants/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        enseignantService.delete(id);
    }
}
