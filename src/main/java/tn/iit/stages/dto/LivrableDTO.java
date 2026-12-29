package tn.iit.stages.dto;

import java.time.LocalDate;

/** Livrable déposé ; les champs étape sont null si aucune étape n'est concernée. */
public record LivrableDTO(
        Long id,
        String titre,
        String lien,
        String description,
        LocalDate dateDepot,
        Long etapeId,
        String etapeTitre) {
}
