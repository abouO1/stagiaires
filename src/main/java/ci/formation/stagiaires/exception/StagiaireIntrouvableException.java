
package ci.formation.stagiaires.exception;

public class StagiaireIntrouvableException extends RuntimeException {

    public StagiaireIntrouvableException(Long id) {
        super("Stagiaire introuvable avec l'identifiant : " + id);
    }
}
