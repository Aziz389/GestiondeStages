package tn.iit.stages.exception;

/** L'email ou le matricule est déjà utilisé (409 côté REST). */
public class DoublonException extends RuntimeException {

    public DoublonException(String message) {
        super(message);
    }
}
