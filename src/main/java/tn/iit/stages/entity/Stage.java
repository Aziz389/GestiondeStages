package tn.iit.stages.entity;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.OrderBy;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Stage d'un étudiant dans une entreprise. */
@Entity
@Getter
@Setter
@NoArgsConstructor
public class Stage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false)
    private String sujet;

    @Column(length = 2000)
    private String description;

    @NotNull
    @Column(nullable = false)
    private LocalDate dateDebut;

    @NotNull
    @Column(nullable = false)
    private LocalDate dateFin;

    private String tuteurEntreprise;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutStage statut = StatutStage.EN_ATTENTE;

    /** unique = true : un étudiant a au plus un stage. */
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "etudiant_id", nullable = false, unique = true)
    private Etudiant etudiant;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "entreprise_id", nullable = false)
    private Entreprise entreprise;

    // Les avancements, livrables et observations sont déclarés en premier : ils
    // référencent des étapes ou des réunions et doivent être supprimés avant elles.

    @Setter(AccessLevel.NONE)
    @OneToMany(mappedBy = "stage", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Avancement> avancements = new ArrayList<>();

    @Setter(AccessLevel.NONE)
    @OneToMany(mappedBy = "stage", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Livrable> livrables = new ArrayList<>();

    @Setter(AccessLevel.NONE)
    @OneToMany(mappedBy = "stage", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Observation> observations = new ArrayList<>();

    @Setter(AccessLevel.NONE)
    @OneToMany(mappedBy = "stage", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("ordre ASC")
    private List<EtapeStage> etapes = new ArrayList<>();

    @Setter(AccessLevel.NONE)
    @OneToMany(mappedBy = "stage", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Reunion> reunions = new ArrayList<>();

    // Ces méthodes règlent les deux côtés de la relation.

    public void ajouterEtape(EtapeStage etape) {
        etapes.add(etape);
        etape.setStage(this);
    }

    public void ajouterAvancement(Avancement avancement) {
        avancements.add(avancement);
        avancement.setStage(this);
    }

    public void ajouterLivrable(Livrable livrable) {
        livrables.add(livrable);
        livrable.setStage(this);
    }

    public void ajouterReunion(Reunion reunion) {
        reunions.add(reunion);
        reunion.setStage(this);
    }

    public void ajouterObservation(Observation observation) {
        observations.add(observation);
        observation.setStage(this);
    }
}
