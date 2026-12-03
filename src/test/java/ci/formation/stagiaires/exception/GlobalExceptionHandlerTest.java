package ci.formation.stagiaires.exception;

import jakarta.servlet.http.HttpServletRequest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ProblemDetail;
import org.springframework.mock.web.MockHttpServletRequest;

import static org.junit.jupiter.api.Assertions.*;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
    }

    @Test
    void doitRetournerErreur500PourUneExceptionInattendue() {

        // Arrange : préparer une exception inattendue.
        Exception exception = new RuntimeException(
                "Détail technique confidentiel"
        );

        HttpServletRequest request = new MockHttpServletRequest(
                "GET",
                "/api/stagiaires"
        );

        // Act : appeler le gestionnaire général.
        ProblemDetail resultat = handler.gererErreurGenerale(
                exception,
                request
        );

        // Assert : vérifier la réponse.
        assertEquals(500, resultat.getStatus());

        assertEquals(
                "Erreur interne du serveur",
                resultat.getTitle()
        );

        assertEquals(
                "Une erreur inattendue s'est produite. Veuillez réessayer ultérieurement.",
                resultat.getDetail()
        );

        assertEquals(
                "urn:stagiaires:erreur-interne",
                resultat.getType().toString()
        );

        assertEquals(
                "/api/stagiaires",
                resultat.getInstance().toString()
        );

        assertFalse(
                resultat.getDetail().contains("Détail technique confidentiel")
        );
    }
}
