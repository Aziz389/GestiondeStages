package tn.iit.stages.web;

import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.Errors;
import org.springframework.web.server.ResponseStatusException;
import tn.iit.stages.entity.*;
import tn.iit.stages.repository.*;
import tn.iit.stages.web.form.*;

/** Adaptation des données JPA aux formulaires et vues SSR. */
@Component
@Profile("!maquette")
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class Annuaire {
    private final EtudiantRepository etudiants;
    private final EnseignantRepository enseignants;
    private final UtilisateurRepository utilisateurs;
    private final EntrepriseRepository entreprises;
    private final StageRepository stages;
    private final ActionsSuivi actions;

    public record Fiche(long id, EtudiantForm infos, Prof prof) {
        public String encadrant() { return prof == null ? null : prof.infos().nomComplet(); }
        public String nomComplet() { return infos.prenom() + " " + infos.nom(); }
    }
    public record Prof(long id, EnseignantForm infos) {}
    public record Societe(long id, EntrepriseForm infos, long nbStages) {}
    public record VueStage(long id, StageForm infos, String statut, List<String> etapes,
                           Fiche etudiant, EntrepriseForm entreprise) {}

    private static <T> T obtenir(Optional<T> valeur) {
        return valeur.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private final PasswordEncoder encodeur;
    private final AccesMvc acces;

    void verifierAdmin() { acces.verifier(Role.ADMIN, null); }

    Fiche etudiantConnecte(Long id) { return lire(acces.verifier(Role.ETUDIANT, id)); }
    Prof profConnecte(Long id) { return enseignant(acces.verifier(Role.ENSEIGNANT, id)); }

    private Prof prof(Enseignant e) {
        return e == null ? null : new Prof(e.getId(), new EnseignantForm(e.getPrenom(), e.getNom(),
                e.getEmail(), e.getGrade(), e.getDepartement(), e.getSpecialite()));
    }

    private Fiche fiche(Etudiant e) {
        return new Fiche(e.getId(), new EtudiantForm(e.getMatricule(), e.getPrenom(), e.getNom(),
                e.getEmail(), e.getFiliere(), e.getNiveau()), prof(e.getEncadrant()));
    }

    List<Fiche> tous() { return etudiants.findAll().stream().map(this::fiche).toList(); }
    Fiche lire(long id) { return fiche(obtenir(etudiants.findById(id))); }
    List<Prof> enseignants() { return enseignants.findAll().stream().map(this::prof).toList(); }
    Prof enseignant(long id) { return prof(obtenir(enseignants.findById(id))); }
    List<Fiche> encadres(long id) {
        return etudiants.findByEncadrantId(id).stream().map(this::fiche).toList();
    }

    private boolean emailPris(String email, Long id) {
        return utilisateurs.findAll().stream().anyMatch(u ->
                !u.getId().equals(id) && u.getEmail().equalsIgnoreCase(email));
    }

    private void compte(Utilisateur u, Role role, String prenom, String nom, String email, String motDePasse) {
        if (u.getId() == null) {
            u.setRole(role);
            u.setActif(true);
            u.setMotDePasse(encodeur.encode(motDePasse));
        }
        u.setPrenom(prenom);
        u.setNom(nom);
        u.setEmail(email);
    }

    @Transactional
    void enregistrer(Long id, EtudiantForm f, String motDePasse, Errors erreurs) {
        var e = id == null ? new Etudiant() : obtenir(etudiants.findById(id));
        if (emailPris(f.email(), id))
            erreurs.rejectValue("email", "doublon", "Cette adresse est déjà utilisée.");
        if (etudiants.findAll().stream().anyMatch(a -> !a.getId().equals(id)
                && a.getMatricule().equalsIgnoreCase(f.matricule())))
            erreurs.rejectValue("matricule", "doublon", "Ce matricule est déjà utilisé.");
        if (erreurs.hasErrors()) return;
        compte(e, Role.ETUDIANT, f.prenom(), f.nom(), f.email(), motDePasse);
        e.setMatricule(f.matricule());
        e.setFiliere(f.filiere());
        e.setNiveau(f.niveau());
        etudiants.save(e);
    }

    @Transactional
    boolean sauverEnseignant(Long id, EnseignantForm f, String motDePasse) {
        var e = id == null ? new Enseignant() : obtenir(enseignants.findById(id));
        if (emailPris(f.email(), id)) return false;
        compte(e, Role.ENSEIGNANT, f.prenom(), f.nom(), f.email(), motDePasse);
        e.setGrade(f.grade());
        e.setDepartement(f.departement());
        e.setSpecialite(f.specialite());
        enseignants.save(e);
        return true;
    }

    @Transactional
    void affecter(long id, long profId) {
        obtenir(etudiants.findById(id)).setEncadrant(obtenir(enseignants.findById(profId)));
    }

    @Transactional
    boolean supprimer(long id) {
        if (stages.findByEtudiantId(id).isPresent()) return false;
        etudiants.delete(obtenir(etudiants.findById(id)));
        return true;
    }

    private final ObservationRepository observations;

    @Transactional
    boolean supprimerEnseignant(long id) {
        if (!encadres(id).isEmpty() || observations.findAll().stream()
                .anyMatch(o -> o.getAuteur().getId().equals(id))) return false;
        enseignants.delete(obtenir(enseignants.findById(id)));
        return true;
    }

    private EntrepriseForm infos(Entreprise e) {
        return new EntrepriseForm(e.getNom(), e.getSecteur(), e.getAdresse(), e.getVille(), e.getEmail(), e.getTelephone());
    }

    List<Societe> entreprises() {
        var comptes = stages.findAll().stream().collect(Collectors.groupingBy(
                s -> s.getEntreprise().getId(), Collectors.counting()));
        return entreprises.findAll().stream()
                .map(e -> new Societe(e.getId(), infos(e), comptes.getOrDefault(e.getId(), 0L))).toList();
    }

    Societe entreprise(long id) {
        return new Societe(id, infos(obtenir(entreprises.findById(id))), stages.findByEntrepriseId(id).size());
    }

    List<Fiche> stagesEntreprise(long id) {
        return stages.findByEntrepriseId(id).stream().map(s -> fiche(s.getEtudiant())).toList();
    }

    @Transactional
    boolean sauverEntreprise(Long id, EntrepriseForm f) {
        var e = id == null ? new Entreprise() : obtenir(entreprises.findById(id));
        if (entreprises.findByNomContainingIgnoreCase(f.nom()).stream()
                .anyMatch(a -> !a.getId().equals(id) && a.getNom().equalsIgnoreCase(f.nom()))) return false;
        e.setNom(f.nom());
        e.setSecteur(f.secteur());
        e.setAdresse(f.adresse());
        e.setVille(f.ville());
        e.setEmail(f.email());
        e.setTelephone(f.telephone());
        entreprises.save(e);
        return true;
    }

    @Transactional
    boolean supprimerEntreprise(long id) {
        if (!stages.findByEntrepriseId(id).isEmpty()) return false;
        entreprises.delete(obtenir(entreprises.findById(id)));
        return true;
    }

    List<Fiche> disponibles() {
        var occupes = stages.findAll().stream().map(s -> s.getEtudiant().getId()).collect(Collectors.toSet());
        return tous().stream().filter(e -> !occupes.contains(e.id())).toList();
    }

    @Transactional
    long creerStage(StageForm f) {
        var e = etudiants.findById(f.etudiantId());
        if (e.isEmpty() || stages.findByEtudiantId(f.etudiantId()).isPresent()) return -1;
        var entreprise = entreprises.findById(f.entrepriseId());
        if (entreprise.isEmpty()) return -2;
        Stage s = new Stage();
        s.setEtudiant(e.get());
        remplir(s, f, entreprise.get());
        initialiserEtapes(s);
        return stages.save(s).getId();
    }

    private void remplir(Stage s, StageForm f, Entreprise entreprise) {
        s.setEntreprise(entreprise);
        s.setSujet(f.sujet());
        s.setDescription(f.description());
        s.setDateDebut(f.dateDebut());
        s.setDateFin(f.dateFin());
        s.setTuteurEntreprise(f.tuteurEntreprise());
    }

    @Transactional
    void modifierStage(long id, StageForm f, Errors erreurs) {
        Stage s = obtenir(stages.findById(id));
        if (!s.getEtudiant().getId().equals(f.etudiantId()))
            erreurs.rejectValue("etudiantId", "titulaire", "Le stage doit rester associé à son étudiant.");
        var entreprise = entreprises.findById(f.entrepriseId());
        if (entreprise.isEmpty())
            erreurs.rejectValue("entrepriseId", "introuvable", "Entreprise introuvable.");
        if (!erreurs.hasErrors()) remplir(s, f, entreprise.orElseThrow());
    }

    @Transactional
    boolean changerStatut(long id, StatutStage cible) {
        var s = obtenir(stages.findById(id));
        boolean possible = switch (cible) {
            case ANNULE -> s.getStatut() == StatutStage.EN_ATTENTE || s.getStatut() == StatutStage.EN_COURS;
            case VALIDE -> s.getStatut() == StatutStage.TERMINE;
            default -> false;
        };
        if (possible) s.setStatut(cible);
        return possible;
    }

    @Transactional
    void supprimerStage(long id) {
        stages.delete(obtenir(stages.findById(id)));
    }

    private void initialiserEtapes(Stage s) {
        for (String titre : List.of("Cahier des charges", "Conception", "Réalisation", "Rapport final")) {
            var etape = new EtapeStage();
            etape.setOrdre(s.getEtapes().size() + 1);
            etape.setTitre(titre);
            s.ajouterEtape(etape);
        }
    }

    @Transactional
    boolean demarrer(long id) {
        var s = obtenir(stages.findById(id));
        if (s.getStatut() != StatutStage.EN_ATTENTE || s.getEtudiant().getEncadrant() == null) return false;
        s.setStatut(StatutStage.EN_COURS);
        return true;
    }

    private VueStage vue(Stage s) {
        var f = new StageForm(s.getEtudiant().getId(), s.getEntreprise().getId(), s.getSujet(),
                s.getDescription(), s.getDateDebut(), s.getDateFin(), s.getTuteurEntreprise());
        var titres = s.getEtapes().stream().sorted(Comparator.comparingInt(EtapeStage::getOrdre))
                .map(EtapeStage::getTitre).toList();
        return new VueStage(s.getId(), f, s.getStatut().name(), titres, fiche(s.getEtudiant()), infos(s.getEntreprise()));
    }

    VueStage stage(long id) { return vue(obtenir(stages.findById(id))); }
    List<VueStage> stages() { return stages.findAll().stream().map(this::vue).toList(); }
    Optional<VueStage> stageEtudiant(long id) { return stages.findByEtudiantId(id).map(this::vue); }
    List<VueStage> stagesProf(long id) {
        return stages.findByEtudiantEncadrantId(id).stream().map(this::vue).toList();
    }
    Suivi suivi(long id) { return new Suivi(obtenir(stages.findById(id)), actions); }
}
