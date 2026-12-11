package ci.formation.stagiaires.service;

import ci.formation.stagiaires.entity.Utilisateur;
import ci.formation.stagiaires.enums.Role;
import ci.formation.stagiaires.exception.UsernameDejaUtiliseException;
import ci.formation.stagiaires.repository.UtilisateurRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UtilisateurServiceTest {

    @Mock
    private UtilisateurRepository utilisateurRepository;

    private BCryptPasswordEncoder passwordEncoder;
    private UtilisateurService utilisateurService;

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder();

        utilisateurService = new UtilisateurService(
                utilisateurRepository,
                passwordEncoder
        );
    }

    @Test
    void creerUtilisateurAvecSuccesEtHacherMotDePasse() {

        when(utilisateurRepository.existsByUsername("Koffi"))
                .thenReturn(false);

        when(utilisateurRepository.save(any(Utilisateur.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Utilisateur utilisateur = utilisateurService.creerUtilisateur(
                "Koffi",
                "MotDePasse123",
                Role.FORMATEUR
        );

        assertEquals("Koffi", utilisateur.getUsername());
        assertEquals(Role.FORMATEUR, utilisateur.getRole());

        assertNotEquals(
                "MotDePasse123",
                utilisateur.getMotDePasse()
        );

        assertTrue(
                passwordEncoder.matches(
                        "MotDePasse123",
                        utilisateur.getMotDePasse()
                )
        );

        verify(utilisateurRepository).save(any(Utilisateur.class));
    }

    @Test
    void creerUtilisateurAvecUsernameExistantDeclencheErreur() {

        when(utilisateurRepository.existsByUsername("Koffi"))
                .thenReturn(true);

        assertThrows(
                UsernameDejaUtiliseException.class,
                () -> utilisateurService.creerUtilisateur(
                        "Koffi",
                        "MotDePasse123",
                        Role.FORMATEUR
                )
        );

        verify(utilisateurRepository, never()).save(any());
    }
}
