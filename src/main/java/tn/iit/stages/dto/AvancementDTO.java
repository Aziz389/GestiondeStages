package tn.iit.stages.dto;

import java.time.LocalDate;

/** Avancement déclaré ; les champs étape sont null si aucune étape n'est concernée. */
public record AvancementDTO(
        Long id,
        LocalDate date,
        String description,
        int pourcentage,
        Long etapeId,
        String etapeTitre) {
}
