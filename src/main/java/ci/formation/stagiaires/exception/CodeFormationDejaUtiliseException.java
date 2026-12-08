
package ci.formation.stagiaires.exception;

public class CodeFormationDejaUtiliseException extends RuntimeException {

    public CodeFormationDejaUtiliseException(String code) {
        super("Le code de formation '" + code + "' est déjà utilisé.");
    }
}
