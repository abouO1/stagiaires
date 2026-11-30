
package ci.formation.stagiaires.dto.request;

import java.time.LocalDate;

public record StagiaireRequest(
        String nom,
        String prenom,
        String email,
        LocalDate dateNaissance
) {
}
