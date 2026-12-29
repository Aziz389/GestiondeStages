package tn.iit.stages.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Avancement à déclarer. Integer et non int : un pourcentage oublié vaudrait 0 sans erreur. */
public record AvancementRequest(
        @NotBlank(message = Messages.VIDE) @Size(max = 2000, message = Messages.TROP_LONG) String description,
        @NotNull(message = Messages.OBLIGATOIRE)
        @Min(value = 0, message = Messages.POURCENTAGE)
        @Max(value = 100, message = Messages.POURCENTAGE) Integer pourcentage,
        Long etapeId) {
}
