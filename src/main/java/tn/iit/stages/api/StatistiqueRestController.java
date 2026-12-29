package tn.iit.stages.api;

import org.springframework.context.annotation.Lazy;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

import tn.iit.stages.dto.StatistiquesDTO;
import tn.iit.stages.mapper.StatistiquesMapper;
import tn.iit.stages.service.StatistiqueService;

/** Tableau de bord de l'administrateur. */
@Tag(name = "Statistiques")
@Lazy // provisoire, voir package-info
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class StatistiqueRestController {

    private final StatistiqueService statistiqueService;
    private final StatistiquesMapper statistiquesMapper;

    @GetMapping("/statistiques")
    public StatistiquesDTO statistiques() {
        return statistiquesMapper.toDto(statistiqueService.getStatistiques());
    }
}
