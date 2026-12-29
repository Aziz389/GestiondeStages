package tn.iit.stages.web.form;

import jakarta.validation.constraints.*;

public record ObservationForm(
    @NotNull @Pattern(regexp = "OBSERVATION|RECOMMANDATION") String type,
    @NotBlank(message = "Saisissez un message.") @Size(max = 2000) String contenu,
    Long reunionId
) {}
