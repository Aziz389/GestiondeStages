package tn.iit.stages.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Étudiant stagiaire. */
@Entity
@Getter
@Setter
@NoArgsConstructor
public class Etudiant extends Utilisateur {

    @NotBlank
    @Column(nullable = false, unique = true)
    private String matricule;

    private String filiere;

    private String niveau;

    /** Null tant que l'administrateur n'a pas affecté d'encadrant. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "encadrant_id")
    private Enseignant encadrant;
}
