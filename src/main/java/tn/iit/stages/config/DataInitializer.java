package tn.iit.stages.config;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import tn.iit.stages.entity.Admin;
import tn.iit.stages.entity.Avancement;
import tn.iit.stages.entity.Enseignant;
import tn.iit.stages.entity.Entreprise;
import tn.iit.stages.entity.EtapeStage;
import tn.iit.stages.entity.Etudiant;
import tn.iit.stages.entity.Livrable;
import tn.iit.stages.entity.Observation;
import tn.iit.stages.entity.Reunion;
import tn.iit.stages.entity.Role;
import tn.iit.stages.entity.Stage;
import tn.iit.stages.entity.StatutEtape;
import tn.iit.stages.entity.StatutReunion;
import tn.iit.stages.entity.StatutStage;
import tn.iit.stages.entity.TypeObservation;
import tn.iit.stages.entity.Utilisateur;
import tn.iit.stages.repository.AdminRepository;
import tn.iit.stages.repository.EnseignantRepository;
import tn.iit.stages.repository.EntrepriseRepository;
import tn.iit.stages.repository.EtudiantRepository;
import tn.iit.stages.repository.StageRepository;
import tn.iit.stages.repository.UtilisateurRepository;

/**
 * Données de démonstration, insérées au démarrage dans une base vide.
 * Désactivé pendant les tests (profil test).
 */
@Component
@Profile("!test")
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    // Comptes fictifs, notés dans le README : jamais de vrais mots de passe.
    private static final String MOT_DE_PASSE_ADMIN = "Admin@123";
    private static final String MOT_DE_PASSE_ENSEIGNANT = "Prof@123";
    private static final String MOT_DE_PASSE_ETUDIANT = "Etud@123";

    private static final List<String> TITRES_ETAPES =
            List.of("Cahier des charges", "Conception", "Réalisation", "Rapport final");

    private final UtilisateurRepository utilisateurs;
    private final AdminRepository admins;
    private final EnseignantRepository enseignants;
    private final EtudiantRepository etudiants;
    private final EntrepriseRepository entreprises;
    private final StageRepository stages;
    private final ObjectProvider<PasswordEncoder> encodeurs;

    @Override
    @Transactional
    public void run(String... args) {
        if (utilisateurs.count() > 0) {
            return;
        }

        // Le bean d'Aziz est utilisé dès qu'il existe ; sinon BCrypt directement.
        PasswordEncoder encodeur = encodeurs.getIfAvailable(BCryptPasswordEncoder::new);

        admins.save(compte(new Admin(), "Sonia", "Trabelsi", Role.ADMIN, "admin",
                encodeur.encode(MOT_DE_PASSE_ADMIN)));

        String hacheEnseignant = encodeur.encode(MOT_DE_PASSE_ENSEIGNANT);
        Enseignant karim = enseignant("Karim", "Ben Salah", "Génie logiciel", hacheEnseignant);
        Enseignant leila = enseignant("Leila", "Gharbi", "Réseaux", hacheEnseignant);
        Enseignant mehdi = enseignant("Mehdi", "Jaziri", "Science des données", hacheEnseignant);

        String hacheEtudiant = encodeur.encode(MOT_DE_PASSE_ETUDIANT);
        Etudiant ali = etudiant("Ali", "Mansouri", "ETU001", karim, hacheEtudiant);
        Etudiant sami = etudiant("Sami", "Haddad", "ETU002", karim, hacheEtudiant);
        Etudiant mona = etudiant("Mona", "Kefi", "ETU003", leila, hacheEtudiant);
        Etudiant yasmine = etudiant("Yasmine", "Mejri", "ETU004", leila, hacheEtudiant);
        Etudiant omar = etudiant("Omar", "Sassi", "ETU005", mehdi, hacheEtudiant);
        // Sans encadrant : sert à tester l'affectation.
        Etudiant nour = etudiant("Nour", "Ayari", "ETU006", null, hacheEtudiant);

        Entreprise alpha = entreprise("Alpha Logiciels", "Édition de logiciels", "Sfax", "alpha");
        Entreprise beta = entreprise("Beta Data", "Analyse de données", "Tunis", "beta");
        Entreprise gamma = entreprise("Gamma Réseaux", "Télécommunications", "Sousse", "gamma");
        Entreprise delta = entreprise("Delta Énergie", "Énergie", "Sfax", "delta");

        // Dates relatives à aujourd'hui : la démonstration reste cohérente plus tard.
        LocalDate aujourdhui = LocalDate.now();

        Stage stageAli = stage(ali, alpha, "Application de gestion des congés",
                aujourdhui.minusMonths(2), StatutStage.EN_COURS,
                StatutEtape.VALIDEE, StatutEtape.SOUMISE, StatutEtape.A_FAIRE, StatutEtape.A_FAIRE);
        suivreStageAli(stageAli, karim, aujourdhui);

        Stage stageSami = stage(sami, beta, "Tableau de bord des ventes",
                aujourdhui.minusMonths(3), StatutStage.EN_COURS,
                StatutEtape.VALIDEE, StatutEtape.VALIDEE, StatutEtape.EN_COURS, StatutEtape.A_FAIRE);
        stageSami.ajouterAvancement(avancement(aujourdhui.minusDays(7), 65,
                "Les graphiques principaux sont terminés.", stageSami.getEtapes().get(2)));
        stageSami.ajouterObservation(observation(aujourdhui.minusDays(5), TypeObservation.OBSERVATION,
                "Bon rythme de travail.", karim));

        Stage stageMona = stage(mona, gamma, "Supervision d'un réseau d'entreprise",
                aujourdhui.minusMonths(5), StatutStage.TERMINE,
                StatutEtape.VALIDEE, StatutEtape.VALIDEE, StatutEtape.VALIDEE, StatutEtape.VALIDEE);
        stageMona.ajouterLivrable(livrable(aujourdhui.minusMonths(1), "Rapport final",
                "https://example.com/demo/mona/rapport", stageMona.getEtapes().get(3)));

        Stage stageYasmine = stage(yasmine, alpha, "Portail client",
                aujourdhui.minusMonths(1), StatutStage.EN_COURS,
                StatutEtape.REJETEE, StatutEtape.A_FAIRE, StatutEtape.A_FAIRE, StatutEtape.A_FAIRE);

        Stage stageOmar = stage(omar, delta, "Prévision de la consommation électrique",
                aujourdhui.minusMonths(8), StatutStage.VALIDE,
                StatutEtape.VALIDEE, StatutEtape.VALIDEE, StatutEtape.VALIDEE, StatutEtape.VALIDEE);

        Stage stageNour = stage(nour, beta, "Nettoyage de données clients",
                aujourdhui.plusMonths(1), StatutStage.EN_ATTENTE,
                StatutEtape.A_FAIRE, StatutEtape.A_FAIRE, StatutEtape.A_FAIRE, StatutEtape.A_FAIRE);

        stages.saveAll(List.of(stageAli, stageSami, stageMona, stageYasmine, stageOmar, stageNour));
    }

    /** Le stage le plus complet : avancements, livrables, réunions et observations. */
    private void suivreStageAli(Stage stage, Enseignant encadrant, LocalDate aujourdhui) {
        EtapeStage cahierDesCharges = stage.getEtapes().get(0);
        EtapeStage conception = stage.getEtapes().get(1);

        stage.ajouterAvancement(avancement(aujourdhui.minusDays(45), 25,
                "Cahier des charges rédigé.", cahierDesCharges));
        stage.ajouterAvancement(avancement(aujourdhui.minusDays(10), 45,
                "Diagrammes de classes en cours.", conception));

        stage.ajouterLivrable(livrable(aujourdhui.minusDays(35), "Cahier des charges",
                "https://example.com/demo/ali/cahier-des-charges", cahierDesCharges));
        stage.ajouterLivrable(livrable(aujourdhui.minusDays(5), "Dossier de conception",
                "https://example.com/demo/ali/conception", conception));

        Reunion passee = new Reunion();
        passee.setDateHeure(aujourdhui.minusDays(20).atTime(10, 0));
        passee.setLieu("Bureau des enseignants");
        passee.setOrdreDuJour("Validation du cahier des charges");
        passee.setCompteRendu("Cahier des charges accepté, passage à la conception.");
        passee.setStatut(StatutReunion.EFFECTUEE);
        stage.ajouterReunion(passee);

        Reunion prochaine = new Reunion();
        prochaine.setDateHeure(aujourdhui.plusDays(7).atTime(14, 0));
        prochaine.setLieu("En ligne");
        prochaine.setOrdreDuJour("Revue de la conception");
        stage.ajouterReunion(prochaine);

        Observation observation = observation(aujourdhui.minusDays(20), TypeObservation.OBSERVATION,
                "Besoins bien compris.", encadrant);
        observation.setReunion(passee);
        stage.ajouterObservation(observation);
        stage.ajouterObservation(observation(aujourdhui.minusDays(3), TypeObservation.RECOMMANDATION,
                "Ajouter un diagramme de séquence.", encadrant));
    }

    private <T extends Utilisateur> T compte(T utilisateur, String prenom, String nom, Role role,
            String identifiant, String motDePasseHache) {
        utilisateur.setPrenom(prenom);
        utilisateur.setNom(nom);
        utilisateur.setEmail(identifiant + "@stages.test");
        utilisateur.setMotDePasse(motDePasseHache);
        utilisateur.setRole(role);
        return utilisateur;
    }

    private Enseignant enseignant(String prenom, String nom, String specialite, String motDePasseHache) {
        Enseignant enseignant = compte(new Enseignant(), prenom, nom, Role.ENSEIGNANT,
                prenom.toLowerCase(), motDePasseHache);
        enseignant.setGrade("Maître assistant");
        enseignant.setDepartement("Informatique");
        enseignant.setSpecialite(specialite);
        return enseignants.save(enseignant);
    }

    private Etudiant etudiant(String prenom, String nom, String matricule, Enseignant encadrant,
            String motDePasseHache) {
        Etudiant etudiant = compte(new Etudiant(), prenom, nom, Role.ETUDIANT,
                prenom.toLowerCase(), motDePasseHache);
        etudiant.setMatricule(matricule);
        etudiant.setFiliere("Génie informatique");
        etudiant.setNiveau("3e année");
        etudiant.setEncadrant(encadrant);
        return etudiants.save(etudiant);
    }

    private Entreprise entreprise(String nom, String secteur, String ville, String identifiant) {
        Entreprise entreprise = new Entreprise();
        entreprise.setNom(nom);
        entreprise.setSecteur(secteur);
        entreprise.setAdresse("Zone industrielle");
        entreprise.setVille(ville);
        entreprise.setEmail("contact@" + identifiant + ".test");
        entreprise.setTelephone("70 000 000");
        return entreprises.save(entreprise);
    }

    /** Crée un stage de 4 mois avec ses 4 étapes, une par statut reçu. */
    private Stage stage(Etudiant etudiant, Entreprise entreprise, String sujet, LocalDate dateDebut,
            StatutStage statut, StatutEtape... statutsEtapes) {
        Stage stage = new Stage();
        stage.setEtudiant(etudiant);
        stage.setEntreprise(entreprise);
        stage.setSujet(sujet);
        stage.setDescription("Stage de démonstration chez " + entreprise.getNom() + ".");
        stage.setTuteurEntreprise("Tuteur " + entreprise.getNom());
        stage.setDateDebut(dateDebut);
        stage.setDateFin(dateDebut.plusMonths(4));
        stage.setStatut(statut);

        for (int i = 0; i < TITRES_ETAPES.size(); i++) {
            EtapeStage etape = new EtapeStage();
            etape.setTitre(TITRES_ETAPES.get(i));
            etape.setOrdre(i + 1);
            etape.setDateLimite(dateDebut.plusMonths(i + 1));
            etape.setStatut(statutsEtapes[i]);
            if (statutsEtapes[i] == StatutEtape.VALIDEE) {
                etape.setDateValidation(etape.getDateLimite());
                etape.setCommentaireValidation("Étape validée.");
            }
            if (statutsEtapes[i] == StatutEtape.REJETEE) {
                etape.setCommentaireValidation("Les besoins sont à préciser.");
            }
            stage.ajouterEtape(etape);
        }
        return stage;
    }

    private Avancement avancement(LocalDate date, int pourcentage, String description, EtapeStage etape) {
        Avancement avancement = new Avancement();
        avancement.setDate(date);
        avancement.setPourcentage(pourcentage);
        avancement.setDescription(description);
        avancement.setEtape(etape);
        return avancement;
    }

    private Livrable livrable(LocalDate date, String titre, String lien, EtapeStage etape) {
        Livrable livrable = new Livrable();
        livrable.setDateDepot(date);
        livrable.setTitre(titre);
        livrable.setLien(lien);
        livrable.setEtape(etape);
        return livrable;
    }

    private Observation observation(LocalDate date, TypeObservation type, String contenu, Enseignant auteur) {
        Observation observation = new Observation();
        observation.setDate(date);
        observation.setType(type);
        observation.setContenu(contenu);
        observation.setAuteur(auteur);
        return observation;
    }
}
