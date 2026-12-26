package tn.iit.stages.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.json.JsonTest;
import org.springframework.test.context.ActiveProfiles;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import tn.iit.stages.entity.Enseignant;
import tn.iit.stages.entity.TypeObservation;
import tn.iit.stages.mapper.EnseignantMapper;

/** Vérifie le JSON réellement envoyé au front, avec la configuration Jackson de Spring Boot. */
@JsonTest
@ActiveProfiles("test")
class DtoJsonTest {

    @Autowired
    private ObjectMapper json;

    @Test
    void lesDatesSontEnvoyeesEnTexteIso() {
        JsonNode resultat = json.valueToTree(new ObservationDTO(
                1L, LocalDate.of(2026, 11, 18), TypeObservation.OBSERVATION, "Contenu", "Leila Exemple",
                2L, LocalDateTime.of(2026, 11, 18, 10, 0)));

        assertThat(resultat.get("date").asText()).isEqualTo("2026-11-18");
        assertThat(resultat.get("reunionDate").asText()).isEqualTo("2026-11-18T10:00:00");
        assertThat(resultat.get("type").asText()).isEqualTo("OBSERVATION");
    }

    @Test
    void leMotDePasseNEstJamaisEnvoye() {
        Enseignant enseignant = new Enseignant();
        enseignant.setEmail("prof@example.com");
        enseignant.setMotDePasse("valeur-de-test");

        String resultat = json.valueToTree(new EnseignantMapper().toDto(enseignant)).toString();

        assertThat(resultat).contains("prof@example.com").doesNotContain("motDePasse", "valeur-de-test");
    }
}
