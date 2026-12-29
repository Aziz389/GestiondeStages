package tn.iit.stages.web;

import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.Errors;
import org.springframework.web.server.ResponseStatusException;
import tn.iit.stages.entity.*;
import tn.iit.stages.web.form.*;

/** Adaptation des données JPA aux formulaires et vues SSR. */
@Component
@Profile("!maquette")
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class Annuaire {
    private final ActionsSuivi actions;
    private final ServicesSsr services;
    private final AccesMvc acces;

    private List<Stage> dossiers() { return services.stages().findAll(); }
    private Stage dossier(long id) { return services.stages().findById(id); }

    private List<Stage> parEntreprise(long id) {
        return dossiers().stream().filter(s -> s.getEntreprise().getId().equals(id)).toList();
    }

    public record Fiche(long id, EtudiantForm infos, Prof prof) {
        public String encadrant() { return prof == null ? null : prof.infos().nomComplet(); }
        public String nomComplet() { return infos.prenom() + " " + infos.nom(); }
    }
    public record Prof(long id, EnseignantForm infos) {}
    public record Societe(long id, EntrepriseForm infos, long nbStages) {}
    public record VueStage(long id, StageForm infos, String statut, List<String> etapes,
                           Fiche etudiant, EntrepriseForm entreprise) {}

    tn.iit.stages.service.Statistiques statistiques() {
        return services.statistiques().getStatistiques();
    }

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

    List<Fiche> tous() { return services.etudiants().findAll().stream().map(this::fiche).toList(); }
    Fiche lire(long id) { return fiche(services.etudiants().findById(id)); }
    List<Prof> enseignants() { return services.enseignants().findAll().stream().map(this::prof).toList(); }
    Prof enseignant(long id) { return prof(services.enseignants().findById(id)); }
    List<Fiche> encadres(long id) {
        return services.etudiants().findByEncadrant(id).stream().map(this::fiche).toList();
    }

    private void compte(Utilisateur u, String prenom, String nom, String email, String motDePasse) {
        u.setMotDePasse(motDePasse);
        u.setPrenom(prenom);
        u.setNom(nom);
        u.setEmail(email);
    }

    @Transactional
    void enregistrer(Long id, EtudiantForm f, String motDePasse) {
        var e = new Etudiant();
        compte(e, f.prenom(), f.nom(), f.email(), id == null ? motDePasse : null);
        e.setMatricule(f.matricule());
        e.setFiliere(f.filiere());
        e.setNiveau(f.niveau());
        if (id == null) services.etudiants().create(e);
        else services.etudiants().update(id, e);
    }

    @Transactional
    void sauverEnseignant(Long id, EnseignantForm f, String motDePasse) {
        var e = new Enseignant();
        compte(e, f.prenom(), f.nom(), f.email(), id == null ? motDePasse : null);
        e.setGrade(f.grade());
        e.setDepartement(f.departement());
        e.setSpecialite(f.specialite());
        if (id == null) services.enseignants().create(e);
        else services.enseignants().update(id, e);
    }

    @Transactional
    void affecter(long id, long profId) { services.etudiants().affecterEncadrant(id, profId); }

    @Transactional
    boolean supprimer(long id) {
        if (dossiers().stream().anyMatch(s -> s.getEtudiant().getId().equals(id))) return false;
        services.etudiants().delete(id);
        return true;
    }

    @Transactional
    boolean supprimerEnseignant(long id) {
        if (!encadres(id).isEmpty()) return false;
        services.enseignants().delete(id);
        return true;
    }

    private EntrepriseForm infos(Entreprise e) {
        return new EntrepriseForm(e.getNom(), e.getSecteur(), e.getAdresse(), e.getVille(), e.getEmail(), e.getTelephone());
    }

    List<Societe> entreprises() {
        var comptes = dossiers().stream().collect(Collectors.groupingBy(
                s -> s.getEntreprise().getId(), Collectors.counting()));
        return services.entreprises().findAll().stream()
                .map(e -> new Societe(e.getId(), infos(e), comptes.getOrDefault(e.getId(), 0L))).toList();
    }

    Societe entreprise(long id) {
        return new Societe(id, infos(services.entreprises().findById(id)), parEntreprise(id).size());
    }

    List<Fiche> stagesEntreprise(long id) {
        return parEntreprise(id).stream().map(s -> fiche(s.getEtudiant())).toList();
    }

    @Transactional
    void sauverEntreprise(Long id, EntrepriseForm f) {
        var e = new Entreprise();
        e.setNom(f.nom());
        e.setSecteur(f.secteur());
        e.setAdresse(f.adresse());
        e.setVille(f.ville());
        e.setEmail(f.email());
        e.setTelephone(f.telephone());
        if (id == null) services.entreprises().create(e);
        else services.entreprises().update(id, e);
    }

    @Transactional
    boolean supprimerEntreprise(long id) {
        if (!parEntreprise(id).isEmpty()) return false;
        services.entreprises().delete(id);
        return true;
    }

    List<Fiche> disponibles() {
        var occupes = dossiers().stream().map(s -> s.getEtudiant().getId()).collect(Collectors.toSet());
        return tous().stream().filter(e -> !occupes.contains(e.id())).toList();
    }

    @Transactional
    long creerStage(StageForm f) {
        var stage = new Stage();
        remplir(stage, f, null);
        return services.stages().create(stage, f.etudiantId(), f.entrepriseId()).getId();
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
        Stage s = dossier(id);
        if (!s.getEtudiant().getId().equals(f.etudiantId()))
            erreurs.rejectValue("etudiantId", "titulaire", "Le stage doit rester associé à son étudiant.");
        if (erreurs.hasErrors()) return;
        var cible = new Stage();
        remplir(cible, f, services.entreprises().findById(f.entrepriseId()));
        services.stages().update(id, cible);
    }

    @Transactional
    boolean changerStatut(long id, StatutStage cible) {
        var s = dossier(id);
        boolean possible = switch (cible) {
            case ANNULE -> s.getStatut() == StatutStage.EN_ATTENTE || s.getStatut() == StatutStage.EN_COURS;
            case VALIDE -> s.getStatut() == StatutStage.TERMINE;
            default -> false;
        };
        if (possible) services.stages().changerStatut(id, cible);
        return possible;
    }

    @Transactional
    void supprimerStage(long id) { services.stages().delete(id); }

    @Transactional
    boolean demarrer(long id) {
        var s = dossier(id);
        if (s.getStatut() != StatutStage.EN_ATTENTE || s.getEtudiant().getEncadrant() == null) return false;
        services.stages().changerStatut(id, StatutStage.EN_COURS);
        return true;
    }

    private VueStage vue(Stage s) {
        var f = new StageForm(s.getEtudiant().getId(), s.getEntreprise().getId(), s.getSujet(),
                s.getDescription(), s.getDateDebut(), s.getDateFin(), s.getTuteurEntreprise());
        var titres = services.etapes(s).stream().sorted(Comparator.comparingInt(EtapeStage::getOrdre))
                .map(EtapeStage::getTitre).toList();
        return new VueStage(s.getId(), f, s.getStatut().name(), titres, fiche(s.getEtudiant()), infos(s.getEntreprise()));
    }

    VueStage stage(long id) { return vue(dossier(id)); }
    List<VueStage> stages() { return dossiers().stream().map(this::vue).toList(); }
    @Transactional(propagation = org.springframework.transaction.annotation.Propagation.SUPPORTS, readOnly = true)
    VueStage stageEtudiant(long id) {
        Stage stage;
        try {
            stage = services.stages().findByEtudiant(id);
        } catch (tn.iit.stages.exception.RessourceIntrouvableException absent) {
            return null;
        }
        if (!stage.getEtudiant().getId().equals(id)) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        return vue(stage);
    }

    List<VueStage> stagesProf(long id) {
        return services.stages().findByEncadrant(id).stream().map(this::vue).toList();
    }
    Suivi suivi(long id) { return new Suivi(dossier(id), actions, services); }
}
