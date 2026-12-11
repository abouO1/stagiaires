package ci.formation.stagiaires.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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

    private static final Logger logger =
            LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private ProblemDetail creerProblemDetail(
            HttpStatus status,
            String type,
            String titre,
            String detail,
            HttpServletRequest request
    ) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                status,
                detail
        );

        problem.setType(URI.create(type));
        problem.setTitle(titre);
        problem.setInstance(URI.create(request.getRequestURI()));
        problem.setProperty("timestamp", OffsetDateTime.now());

        return problem;
    }

    @ExceptionHandler(StagiaireIntrouvableException.class)
    public ProblemDetail gererStagiaireIntrouvable(
            StagiaireIntrouvableException exception,
            HttpServletRequest request
    ) {
        return creerProblemDetail(
                HttpStatus.NOT_FOUND,
                "urn:stagiaires:stagiaire-introuvable",
                "Stagiaire introuvable",
                exception.getMessage(),
                request
        );
    }

    @ExceptionHandler(FormationIntrouvableException.class)
    public ProblemDetail gererFormationIntrouvable(
            FormationIntrouvableException exception,
            HttpServletRequest request
    ) {
        return creerProblemDetail(
                HttpStatus.NOT_FOUND,
                "urn:stagiaires:formation-introuvable",
                "Formation introuvable",
                exception.getMessage(),
                request
        );
    }

    @ExceptionHandler(EvaluationIntrouvableException.class)
    public ProblemDetail gererEvaluationIntrouvable(
            EvaluationIntrouvableException exception,
            HttpServletRequest request
    ) {
        return creerProblemDetail(
                HttpStatus.NOT_FOUND,
                "urn:stagiaires:evaluation-introuvable",
                "Évaluation introuvable",
                exception.getMessage(),
                request
        );
    }

    @ExceptionHandler(EmailDejaUtiliseException.class)
    public ProblemDetail gererEmailDejaUtilise(
            EmailDejaUtiliseException exception,
            HttpServletRequest request
    ) {
        return creerProblemDetail(
                HttpStatus.CONFLICT,
                "urn:stagiaires:email-deja-utilise",
                "Adresse e-mail déjà utilisée",
                exception.getMessage(),
                request
        );
    }

    @ExceptionHandler(CodeFormationDejaUtiliseException.class)
    public ProblemDetail gererCodeFormationDejaUtilise(
            CodeFormationDejaUtiliseException exception,
            HttpServletRequest request
    ) {
        return creerProblemDetail(
                HttpStatus.CONFLICT,
                "urn:stagiaires:code-formation-deja-utilise",
                "Code de formation déjà utilisé",
                exception.getMessage(),
                request
        );
    }

    @ExceptionHandler(TitreFormationDejaUtiliseException.class)
    public ProblemDetail gererTitreFormationDejaUtilise(
            TitreFormationDejaUtiliseException exception,
            HttpServletRequest request
    ) {
        return creerProblemDetail(
                HttpStatus.CONFLICT,
                "urn:stagiaires:titre-formation-deja-utilise",
                "Titre de formation déjà utilisé",
                exception.getMessage(),
                request
        );
    }

    @ExceptionHandler(DatesFormationInvalidesException.class)
    public ProblemDetail gererDatesFormationInvalides(
            DatesFormationInvalidesException exception,
            HttpServletRequest request
    ) {
        return creerProblemDetail(
                HttpStatus.BAD_REQUEST,
                "urn:stagiaires:dates-formation-invalides",
                "Dates de formation invalides",
                exception.getMessage(),
                request
        );
    }

    @ExceptionHandler(FormationAvecStagiairesException.class)
    public ProblemDetail gererFormationAvecStagiaires(
            FormationAvecStagiairesException exception,
            HttpServletRequest request
    ) {
        return creerProblemDetail(
                HttpStatus.CONFLICT,
                "urn:stagiaires:formation-avec-stagiaires",
                "Suppression impossible",
                exception.getMessage(),
                request
        );
    }

    @ExceptionHandler(EvaluationInvalideException.class)
    public ProblemDetail gererEvaluationInvalide(
            EvaluationInvalideException exception,
            HttpServletRequest request
    ) {
        return creerProblemDetail(
                HttpStatus.BAD_REQUEST,
                "urn:stagiaires:evaluation-invalide",
                "Évaluation invalide",
                exception.getMessage(),
                request
        );
    }


    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail gererErreursValidation(
        MethodArgumentNotValidException exception,
        HttpServletRequest request
    ) {
        String detail = exception.getBindingResult()
            .getFieldErrors()
            .stream()
            .filter(erreur -> erreur.getField().equals("dateDebut"))
            .map(erreur -> Objects.requireNonNullElse(
                    erreur.getDefaultMessage(),
                    "Valeur invalide"
            ))
            .findFirst()
            .orElse("Les données fournies sont invalides.");

    ProblemDetail problem = creerProblemDetail(
            HttpStatus.BAD_REQUEST,
            "urn:stagiaires:erreur-validation",
            "Erreur de validation",
            detail,
            request
    );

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



    @ExceptionHandler(UtilisateurIntrouvableException.class)
    public ProblemDetail gererUtilisateurIntrouvable(
        UtilisateurIntrouvableException exception,
        HttpServletRequest request
    ) {
    return creerProblemDetail(
            HttpStatus.NOT_FOUND,
            "urn:stagiaires:utilisateur-introuvable",
            "Utilisateur introuvable",
            exception.getMessage(),
            request
    );
    }

    @ExceptionHandler(UsernameDejaUtiliseException.class)
    public ProblemDetail gererUsernameDejaUtilise(
        UsernameDejaUtiliseException exception,
        HttpServletRequest request
    ) {
    return creerProblemDetail(
            HttpStatus.CONFLICT,
            "urn:stagiaires:username-deja-utilise",
            "Nom d'utilisateur déjà utilisé",
            exception.getMessage(),
            request
    );
}

    @ExceptionHandler(DernierAdministrateurException.class)
    public ProblemDetail gererDernierAdministrateur(
        DernierAdministrateurException exception,
        HttpServletRequest request
    ) {
    return creerProblemDetail(
            HttpStatus.CONFLICT,
            "urn:stagiaires:dernier-administrateur",
            "Opération impossible",
            exception.getMessage(),
            request
    );
    }

    @ExceptionHandler(UtilisateurInvalideException.class)
    public ProblemDetail gererUtilisateurInvalide(
        UtilisateurInvalideException exception,
        HttpServletRequest request
    ) {
    return creerProblemDetail(
            HttpStatus.BAD_REQUEST,
            "urn:stagiaires:utilisateur-invalide",
            "Utilisateur invalide",
            exception.getMessage(),
            request
    );
}

    @ExceptionHandler(DateDebutFormationInvalideException.class)
    public ProblemDetail gererDateDebutFormationInvalide(
        DateDebutFormationInvalideException exception,
        HttpServletRequest request
    ) {
        return creerProblemDetail(
            HttpStatus.BAD_REQUEST,
            "urn:stagiaires:date-debut-formation-invalide",
            "Date de début invalide",
            exception.getMessage(),
            request
    );
}
    @ExceptionHandler(Exception.class)
    public ProblemDetail gererErreurGenerale(
            Exception exception,
            HttpServletRequest request
    ) {
        logger.error(
                "Erreur inattendue sur la requête {}",
                request.getRequestURI(),
                exception
        );

        return creerProblemDetail(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "urn:stagiaires:erreur-interne",
                "Erreur interne du serveur",
                "Une erreur inattendue s'est produite. Veuillez réessayer ultérieurement.",
                request
        );
    }
}
