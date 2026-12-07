package ci.formation.stagiaires.exception;

public class DatesFormationInvalidesException extends RuntimeException {

    public DatesFormationInvalidesException() {
        super("La date de fin doit être postérieure ou égale à la date de début.");
    }
}
