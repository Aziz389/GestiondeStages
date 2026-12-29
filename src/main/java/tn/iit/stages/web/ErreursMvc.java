package tn.iit.stages.web;

import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import tn.iit.stages.exception.*;

@ControllerAdvice(basePackageClasses = Annuaire.class)
class ErreursMvc {
    @ExceptionHandler(AccesRefuseException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    String interdit() { return "error/403"; }

    @ExceptionHandler(RessourceIntrouvableException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    String absent() { return "error/404"; }

    @ExceptionHandler({DoublonException.class, RegleMetierException.class})
    @ResponseStatus(HttpStatus.CONFLICT)
    String conflit(RuntimeException erreur, Model model) {
        model.addAttribute("motif", erreur.getMessage());
        return "error/409";
    }
}
