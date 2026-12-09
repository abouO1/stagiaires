
package ci.formation.stagiaires.exception;

public class EvaluationIntrouvableException extends RuntimeException {

    public EvaluationIntrouvableException(Long id) {
        super("Aucune évaluation trouvée avec l'identifiant " + id + ".");
    }
}
