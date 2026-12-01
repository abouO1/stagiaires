
package ci.formation.stagiaires.exception;

public class FormationIntrouvableException extends RuntimeException {

    public FormationIntrouvableException(Long id) {
        super("Formation introuvable avec l'identifiant : " + id);
    }
}
