package tn.iit.stages.dto;

import jakarta.validation.groups.Default;

/**
 * Groupe de validation : certains champs ne sont obligatoires qu'à la création.
 * POST : @Validated(Creation.class) vérifie tout ; PUT : @Valid ignore ces champs.
 */
public interface Creation extends Default {
}
