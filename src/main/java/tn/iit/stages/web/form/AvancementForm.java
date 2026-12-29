package tn.iit.stages.web.form;

import jakarta.validation.constraints.*;

public record AvancementForm(
    @NotNull(message = "Indiquez un pourcentage.")
    @Min(value = 0, message = "Le minimum est 0 %.")
    @Max(value = 100, message = "Le maximum est 100 %.") Integer pourcentage,
    @NotBlank(message = "Décrivez le travail réalisé.") @Size(max = 2000) String description,
    Integer etapeId
) {}
