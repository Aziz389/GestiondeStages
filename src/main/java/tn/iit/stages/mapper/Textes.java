package tn.iit.stages.mapper;

/** Nettoyage des textes reçus des formulaires. */
final class Textes {

    private Textes() {
    }

    /** Retire les espaces autour ; un texte vide devient null (champ facultatif non rempli). */
    static String nettoyer(String texte) {
        return texte == null || texte.isBlank() ? null : texte.strip();
    }
}
