/**
 * API REST : @RestController et gestion des erreurs, appelée par le front CSR.
 * Responsable : Mariem.
 *
 * Provisoire :
 * - @Lazy sur les contrôleurs, pour que l'application démarre sans les implémentations des
 *   services. Jusque-là, appeler l'API ou Swagger donne une erreur 500. À retirer après l'issue #5.
 * - ?etudiantId= et ?enseignantId=, remplacés par UtilisateurCourantService après l'issue #6.
 */
package tn.iit.stages.api;
