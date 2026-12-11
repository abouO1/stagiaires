package ci.formation.stagiaires.exception;

public class UsernameDejaUtiliseException extends RuntimeException {

    public UsernameDejaUtiliseException(String username) {
        super("Le nom d'utilisateur '" + username + "' est déjà utilisé.");
    }
}
