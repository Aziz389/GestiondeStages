package tn.iit.stages.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.Map;
import java.util.stream.Collectors;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import tn.iit.stages.entity.TypeObservation;

/** Vérifie les règles des ...Request, sans Spring. */
class RequestValidationTest {

    private static ValidatorFactory fabrique;
    private static Validator validateur;

    @BeforeAll
    static void ouvrir() {
        fabrique = Validation.buildDefaultValidatorFactory();
        validateur = fabrique.getValidator();
    }

    @AfterAll
    static void fermer() {
        fabrique.close();
    }

    @ParameterizedTest
    @ValueSource(ints = { 0, 55, 100 })
    void unPourcentageEntre0Et100EstAccepte(int pourcentage) {
        assertThat(erreurs(new AvancementRequest("Travail", pourcentage, null))).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(ints = { -1, 101 })
    void unPourcentageHorsLimitesEstRefuse(int pourcentage) {
        assertThat(erreurs(new AvancementRequest("Travail", pourcentage, null)))
                .containsExactly(Map.entry("pourcentage", "doit être entre 0 et 100"));
    }

    @Test
    void lesChampsObligatoiresDUnAvancementSontVerifies() {
        assertThat(erreurs(new AvancementRequest("   ", null, null))).containsOnly(
                Map.entry("description", "ne doit pas être vide"),
                Map.entry("pourcentage", "est obligatoire"));
    }

    @ParameterizedTest
    @ValueSource(strings = { "http://example.com", "https://example.com/rapport.pdf?v=2" })
    void unLienHttpOuHttpsEstAccepte(String lien) {
        assertThat(erreurs(new LivrableRequest("Rapport", lien, null, null))).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(strings = { "mon-rapport", "ftp://example.com/rapport.pdf", "javascript:alert(1)" })
    void unAutreLienEstRefuse(String lien) {
        assertThat(erreurs(new LivrableRequest("Rapport", lien, null, null)))
                .containsExactly(Map.entry("lien", "doit être une adresse http:// ou https:// valide"));
    }

    @Test
    void unTexteTropLongEstRefuseAvecSaLimite() {
        String contenu = "a".repeat(2001);

        assertThat(erreurs(new ObservationRequest(TypeObservation.OBSERVATION, contenu, null)))
                .containsExactly(Map.entry("contenu", "ne doit pas dépasser 2000 caractères"));
    }

    @Test
    void leMotDePasseEstObligatoireSeulementALaCreation() {
        EtudiantRequest requete = new EtudiantRequest(
                "Modele", "Amine", "amine@example.com", null, "ETU-001", null, null);

        assertThat(erreurs(requete, Creation.class)).containsOnlyKeys("motDePasse");
        assertThat(erreurs(requete)).isEmpty();
    }

    @Test
    void laCreationVerifieAussiLesReglesHabituelles() {
        EtudiantRequest requete = new EtudiantRequest(
                "Modele", "Amine", "pas-un-email", "valeur-de-test", "ETU-001", null, null);

        assertThat(erreurs(requete, Creation.class))
                .containsExactly(Map.entry("email", "doit être une adresse email valide"));
    }

    @Test
    void lEtudiantEtLEntrepriseSontObligatoiresSeulementALaCreationDUnStage() {
        StageRequest requete = new StageRequest(
                "Sujet", null, LocalDate.of(2026, 10, 5), LocalDate.of(2027, 2, 26), null, null, null);

        assertThat(erreurs(requete, Creation.class)).containsOnlyKeys("etudiantId", "entrepriseId");
        assertThat(erreurs(requete)).isEmpty();
    }

    /** Erreurs trouvées : nom du champ -> message. */
    private static Map<String, String> erreurs(Object requete, Class<?>... groupes) {
        return validateur.validate(requete, groupes).stream()
                .collect(Collectors.toMap(v -> v.getPropertyPath().toString(), v -> v.getMessage()));
    }
}
