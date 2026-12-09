
package ci.formation.stagiaires.exception;

public class TitreFormationDejaUtiliseException extends RuntimeException {

    public TitreFormationDejaUtiliseException(String titre) {
        super("Le titre de formation '" + titre + "' est déjà utilisé.");
    }
}
