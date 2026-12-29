package tn.iit.stages.service.impl;

import java.util.EnumMap;
import java.util.Map;
import java.util.TreeMap;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import tn.iit.stages.entity.StatutEtape;
import tn.iit.stages.entity.StatutStage;
import tn.iit.stages.repository.EtapeStageRepository;
import tn.iit.stages.repository.EtudiantRepository;
import tn.iit.stages.repository.StageRepository;
import tn.iit.stages.service.StatistiqueService;
import tn.iit.stages.service.Statistiques;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StatistiqueServiceImpl implements StatistiqueService {

    private final StageRepository stages;
    private final EtudiantRepository etudiants;
    private final EtapeStageRepository etapes;

    @Override
    public Statistiques getStatistiques() {
        Map<StatutStage, Long> parStatut = new EnumMap<>(StatutStage.class);
        for (StatutStage statut : StatutStage.values()) {
            parStatut.put(statut, stages.countByStatut(statut));
        }
        // Deux entreprises peuvent avoir le même nom : on additionne leurs stages.
        Map<String, Long> parEntreprise = new TreeMap<>();
        stages.compterParEntreprise()
                .forEach(ligne -> parEntreprise.merge(ligne.getEntreprise(), ligne.getTotal(), Long::sum));

        long nbEtapes = etapes.count();
        double tauxValidees = nbEtapes == 0 ? 0 : 100.0 * etapes.countByStatut(StatutEtape.VALIDEE) / nbEtapes;

        return new Statistiques(stages.count(), parStatut, parEntreprise,
                etudiants.findByEncadrantIsNull().size(), tauxValidees);
    }
}
