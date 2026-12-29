package tn.iit.stages.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Réunion à planifier ou à modifier. */
public record ReunionRequest(
        @NotNull(message = Messages.OBLIGATOIRE) LocalDateTime dateHeure,
        @Size(max = 255, message = Messages.TROP_LONG) String lieu,
        @Size(max = 2000, message = Messages.TROP_LONG) String ordreDuJour) {
}
