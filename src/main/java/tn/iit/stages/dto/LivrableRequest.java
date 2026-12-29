package tn.iit.stages.dto;

import org.hibernate.validator.constraints.URL;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Livrable à déposer. Seul, @URL accepterait aussi ftp:// : regexp impose http ou https. */
public record LivrableRequest(
        @NotBlank(message = Messages.VIDE) @Size(max = 255, message = Messages.TROP_LONG) String titre,
        @NotBlank(message = Messages.VIDE)
        @URL(regexp = "^https?://.+", message = Messages.LIEN)
        @Size(max = 1000, message = Messages.TROP_LONG) String lien,
        @Size(max = 2000, message = Messages.TROP_LONG) String description,
        Long etapeId) {
}
