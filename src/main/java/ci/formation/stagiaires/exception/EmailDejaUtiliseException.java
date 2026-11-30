
package ci.formation.stagiaires.exception;

public class EmailDejaUtiliseException extends RuntimeException {

    public EmailDejaUtiliseException(String email) {
        super("L'adresse e-mail est déjà utilisée : " + email);
    }
}
