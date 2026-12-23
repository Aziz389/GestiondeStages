package tn.iit.stages.entity;

import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Administrateur pédagogique : aucun champ en plus de ceux d'Utilisateur. */
@Entity
@Getter
@Setter
@NoArgsConstructor
public class Admin extends Utilisateur {
}
