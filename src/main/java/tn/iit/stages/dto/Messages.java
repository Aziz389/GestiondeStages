package tn.iit.stages.dto;

/** Messages de validation, à lire après « Ce champ » dans le front. {max} est rempli par @Size. */
final class Messages {

    static final String VIDE = "ne doit pas être vide";
    static final String OBLIGATOIRE = "est obligatoire";
    static final String EMAIL = "doit être une adresse email valide";
    static final String TROP_LONG = "ne doit pas dépasser {max} caractères";
    static final String POURCENTAGE = "doit être entre 0 et 100";
    static final String LIEN = "doit être une adresse http:// ou https:// valide";

    private Messages() {
    }
}
