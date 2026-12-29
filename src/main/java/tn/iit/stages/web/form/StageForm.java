package tn.iit.stages.web.form;

import java.time.LocalDate;
import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;

public record StageForm(
    @NotNull(message = "Choisissez un étudiant.") Long etudiantId,
    @NotNull(message = "Choisissez une entreprise.") Long entrepriseId,
    @NotBlank(message = "Indiquez le sujet.") @Size(max = 160) String sujet,
    @Size(max = 2000) String description,
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) @NotNull LocalDate dateDebut,
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) @NotNull LocalDate dateFin,
    @Size(max = 120) String tuteurEntreprise
) {}
