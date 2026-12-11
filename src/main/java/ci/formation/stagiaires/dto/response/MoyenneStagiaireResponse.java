
package ci.formation.stagiaires.dto.response;

public record MoyenneStagiaireResponse(
        String nom,
        String prenom,
        String email,
        double moyenne
) {
}
