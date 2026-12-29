package tn.iit.stages.dto;

import java.time.LocalDate;

import tn.iit.stages.entity.StatutEtape;

/** Étape du suivi d'un stage. */
public record EtapeDTO(
        Long id,
        String titre,
        int ordre,
        LocalDate dateLimite,
        StatutEtape statut,
        LocalDate dateValidation,
        String commentaireValidation) {
}
