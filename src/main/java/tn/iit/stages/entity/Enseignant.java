package tn.iit.stages.entity;

import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Enseignant encadrant. */
@Entity
@Getter
@Setter
@NoArgsConstructor
public class Enseignant extends Utilisateur {

    private String grade;

    private String departement;

    private String specialite;
}
