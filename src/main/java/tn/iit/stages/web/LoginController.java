package tn.iit.stages.web;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LoginController {
    @GetMapping("/")
    public String accueil(Authentication utilisateur) {
        if (utilisateur == null) return "index";
        for (var autorite : utilisateur.getAuthorities()) {
            switch (autorite.getAuthority()) {
                case "ROLE_ADMIN": return "redirect:/admin";
                case "ROLE_ENSEIGNANT": return "redirect:/enseignant";
                case "ROLE_ETUDIANT": return "redirect:/etudiant";
            }
        }
        return "index";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }
}
