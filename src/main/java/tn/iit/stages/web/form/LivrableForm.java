package tn.iit.stages.web.form;

import java.net.URI;
import jakarta.validation.constraints.*;

public record LivrableForm(
    @NotBlank(message = "Indiquez un titre.") @Size(max = 150) String titre,
    @NotBlank(message = "Indiquez un lien.") @Size(max = 2048) String lien,
    @Size(max = 2000) String description,
    Integer etapeId
) {
    public boolean lienValide() {
        if (lien == null) return false;
        try {
            URI uri = URI.create(lien);
            return ("https".equalsIgnoreCase(uri.getScheme()) || "http".equalsIgnoreCase(uri.getScheme()))
                && uri.getHost() != null && uri.getUserInfo() == null && uri.getPort() <= 65535;
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }
}
