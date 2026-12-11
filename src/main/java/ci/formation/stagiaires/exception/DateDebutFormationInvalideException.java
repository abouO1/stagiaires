
package ci.formation.stagiaires.exception;

public class DateDebutFormationInvalideException extends RuntimeException {

    public DateDebutFormationInvalideException() {
        super("La date de début ne peut pas être passée.");
    }
}
