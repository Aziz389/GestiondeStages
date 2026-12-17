package tn.iit.stages.web.form;

import java.time.LocalDateTime;
import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;

public record ReunionForm(
    @NotNull(message = "Indiquez la date et l’heure.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dateHeure,
    @NotBlank(message = "Précisez le lieu.") @Size(max = 180) String lieu,
    @NotBlank(message = "Précisez l’ordre du jour.") @Size(max = 1000) String ordreDuJour
) {}
