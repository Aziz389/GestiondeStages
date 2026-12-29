package tn.iit.stages.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

import tn.iit.stages.entity.TypeObservation;

/** Observation de l'encadrant ; les champs réunion sont null si elle n'est liée à aucune. */
public record ObservationDTO(
        Long id,
        LocalDate date,
        TypeObservation type,
        String contenu,
        String auteurNom,
        Long reunionId,
        LocalDateTime reunionDate) {
}
