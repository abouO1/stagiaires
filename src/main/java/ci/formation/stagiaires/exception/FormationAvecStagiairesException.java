
package ci.formation.stagiaires.exception;

public class FormationAvecStagiairesException extends RuntimeException {

    public FormationAvecStagiairesException(Long id) {
        super(
                "Impossible de supprimer la formation "
                + id
                + " car elle est associée à des stagiaires."
        );
    }
}
