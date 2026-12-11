package ci.formation.stagiaires.exception;

public class DernierAdministrateurException extends RuntimeException {

    public DernierAdministrateurException() {
        super("Impossible de supprimer ou de rétrograder le dernier administrateur.");
    }
}
