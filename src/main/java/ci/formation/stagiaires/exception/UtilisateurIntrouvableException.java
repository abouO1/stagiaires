
package ci.formation.stagiaires.exception;

public class UtilisateurIntrouvableException extends RuntimeException {

    public UtilisateurIntrouvableException(Long id) {
        super("Aucun utilisateur trouvé avec l'identifiant " + id + ".");
    }
}
