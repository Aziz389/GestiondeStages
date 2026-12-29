package tn.iit.stages.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import tn.iit.stages.entity.Enseignant;
import tn.iit.stages.exception.AccesRefuseException;
import tn.iit.stages.repository.UtilisateurRepository;
import tn.iit.stages.service.impl.UtilisateurCourantServiceImpl;

@ExtendWith(MockitoExtension.class)
class UtilisateurCourantServiceTest {

    private static final String EMAIL = "prof@test.tn";

    @Mock
    private UtilisateurRepository utilisateurs;
    @InjectMocks
    private UtilisateurCourantServiceImpl service;

    private final Enseignant prof = new Enseignant();

    @BeforeEach
    void connecter() {
        prof.setEmail(EMAIL);
        SecurityContextHolder.getContext().setAuthentication(new TestingAuthenticationToken(EMAIL, null));
    }

    @AfterEach
    void deconnecter() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void renvoieLeCompteConnecte() {
        when(utilisateurs.findByEmail(EMAIL)).thenReturn(Optional.of(prof));

        assertEquals(prof, assertInstanceOf(Enseignant.class, service.getUtilisateurCourant()));
    }

    @Test
    void refuseUnCompteDesactivePendantSaSession() {
        prof.setActif(false);
        when(utilisateurs.findByEmail(EMAIL)).thenReturn(Optional.of(prof));

        assertThrows(AccesRefuseException.class, service::getUtilisateurCourant);
    }

    @Test
    void refuseSiPersonneNEstConnecte() {
        SecurityContextHolder.clearContext();

        assertThrows(AccesRefuseException.class, service::getUtilisateurCourant);
    }
}
