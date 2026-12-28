package tn.iit.stages.config;

import org.springframework.boot.autoconfigure.security.servlet.PathRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;

import tn.iit.stages.entity.Role;

/**
 * Sécurité de l'application : deux chaînes de filtres, une pour l'API et une pour les pages.
 * Elles partagent la même session : un utilisateur connecté d'un côté l'est aussi de l'autre.
 *
 * Les règles d'ici portent sur le rôle. Vérifier qu'un stage appartient bien à l'étudiant
 * ou à l'encadrant connecté est une règle métier, contrôlée plus bas dans l'application.
 */
@Configuration
public class SecurityConfig {

    private static final String ADMIN = Role.ADMIN.name();
    private static final String ENSEIGNANT = Role.ENSEIGNANT.name();
    private static final String ETUDIANT = Role.ETUDIANT.name();

    /** API REST : les refus sont renvoyés en JSON (401 ou 403), jamais par une redirection. */
    @Bean
    @Order(1)
    SecurityFilterChain apiFilterChain(HttpSecurity http, ErreursSecuriteApi erreurs) throws Exception {
        http
            .securityMatcher("/api/**")
            .csrf(csrf -> csrf.disable())
            .requestCache(cache -> cache.disable())
            .exceptionHandling(e -> e.authenticationEntryPoint(erreurs).accessDeniedHandler(erreurs))
            // La première règle qui correspond s'applique : les plus précises sont en haut.
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll()

                .requestMatchers("/api/etudiant/**").hasRole(ETUDIANT)
                .requestMatchers("/api/enseignant/**").hasRole(ENSEIGNANT)
                .requestMatchers("/api/etudiants/**", "/api/enseignants/**", "/api/entreprises/**",
                        "/api/statistiques").hasRole(ADMIN)

                .requestMatchers(HttpMethod.GET, "/api/stages/*/reunions", "/api/stages/*/observations")
                        .hasAnyRole(ENSEIGNANT, ETUDIANT)
                .requestMatchers(HttpMethod.POST, "/api/stages/*/reunions", "/api/stages/*/observations")
                        .hasRole(ENSEIGNANT)
                .requestMatchers(HttpMethod.GET, "/api/stages/*").hasAnyRole(ADMIN, ENSEIGNANT, ETUDIANT)
                .requestMatchers("/api/stages/**").hasRole(ADMIN)

                .requestMatchers("/api/etapes/*/soumettre").hasRole(ETUDIANT)
                .requestMatchers("/api/etapes/**", "/api/reunions/**").hasRole(ENSEIGNANT)

                .anyRequest().authenticated());
        return http.build();
    }

    /** Pages Thymeleaf : connexion par formulaire, puis redirection vers l'espace du rôle. */
    @Bean
    @Order(2)
    SecurityFilterChain pagesFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(PathRequest.toStaticResources().atCommonLocations()).permitAll()
                .requestMatchers("/", "/login", "/error").permitAll()
                .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
                .requestMatchers("/admin/**").hasRole(ADMIN)
                .requestMatchers("/enseignant/**").hasRole(ENSEIGNANT)
                .requestMatchers("/etudiant/**").hasRole(ETUDIANT)
                .anyRequest().authenticated())
            // Après la connexion, on va toujours vers l'espace du rôle : pas de page à mémoriser.
            .requestCache(cache -> cache.disable())
            .formLogin(form -> form
                .loginPage("/login")
                .successHandler((request, response, authentication) ->
                        response.sendRedirect(request.getContextPath() + espace(authentication))))
            .logout(logout -> logout.logoutSuccessUrl("/login?logout"));
        return http.build();
    }

    private static String espace(Authentication authentication) {
        String autorite = authentication.getAuthorities().iterator().next().getAuthority();
        return switch (Role.valueOf(autorite.substring("ROLE_".length()))) {
            case ADMIN -> "/admin";
            case ENSEIGNANT -> "/enseignant";
            case ETUDIANT -> "/etudiant";
        };
    }

    /** Hache les mots de passe. À injecter partout où un compte est créé, jamais de mot de passe en clair en base. */
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /** Pour POST /api/auth/login : vérifie l'email et le mot de passe. */
    @Bean
    AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    /** Pour POST /api/auth/login : enregistre l'utilisateur connecté dans la session. */
    @Bean
    SecurityContextRepository securityContextRepository() {
        return new HttpSessionSecurityContextRepository();
    }
}
