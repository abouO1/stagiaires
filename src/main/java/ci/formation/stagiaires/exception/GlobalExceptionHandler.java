
package ci.formation.stagiaires.exception;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // Gestion des stagiaires introuvables : HTTP 404
    @ExceptionHandler(StagiaireIntrouvableException.class)
    public ProblemDetail gererStagiaireIntrouvable(
            StagiaireIntrouvableException exception,
            HttpServletRequest request
    ) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.NOT_FOUND,
                exception.getMessage()
        );

        problem.setTitle("Stagiaire introuvable");
        problem.setInstance(URI.create(request.getRequestURI()));
        problem.setProperty("timestamp", OffsetDateTime.now());

        return problem;
    }

    // Gestion des e-mails déjà utilisés : HTTP 409
    @ExceptionHandler(EmailDejaUtiliseException.class)
    public ProblemDetail gererEmailDejaUtilise(
            EmailDejaUtiliseException exception,
            HttpServletRequest request
    ) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT,
                exception.getMessage()
        );

        problem.setTitle("Adresse e-mail déjà utilisée");
        problem.setInstance(URI.create(request.getRequestURI()));
        problem.setProperty("timestamp", OffsetDateTime.now());

        return problem;
    }

    // Gestion des erreurs de validation : HTTP 400
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail gererErreursValidation(
            MethodArgumentNotValidException exception,
            HttpServletRequest request
    ) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "Les données fournies sont invalides."
        );

        problem.setTitle("Erreur de validation");
        problem.setInstance(URI.create(request.getRequestURI()));
        problem.setProperty("timestamp", OffsetDateTime.now());

        List<Map<String, String>> erreurs = exception
                .getBindingResult()
                .getFieldErrors()
                .stream()
                .map(erreur -> Map.of(
                        "champ", erreur.getField(),
                        "message", Objects.requireNonNullElse(
                                erreur.getDefaultMessage(),
                                "Valeur invalide"
                        )
                ))
                .toList();

        problem.setProperty("erreurs", erreurs);

        return problem;
    }
}
