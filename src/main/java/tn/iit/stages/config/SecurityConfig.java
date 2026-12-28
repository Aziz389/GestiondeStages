package tn.iit.stages.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Configuration TEMPORAIRE (Phase 0) : tout est ouvert pour que chacun puisse
 * développer ses pages et ses endpoints sans se connecter.
 *
 * Issue #6 : login par formulaire, 3 rôles (ADMIN, ENSEIGNANT, ETUDIANT),
 * règles d'accès sur /admin/**, /enseignant/**, /etudiant/** et /api/**.
 */
@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
            .csrf(csrf -> csrf.ignoringRequestMatchers("/api/**"));
        return http.build();
    }

    /** Hache les mots de passe. À injecter partout où un compte est créé, jamais de mot de passe en clair en base. */
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
