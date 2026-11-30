
package ci.formation.stagiaires.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDate;

public record StagiaireResponse(
        Long id,
        String nom,
        String prenom,
        String email,
        @JsonFormat(pattern = "dd/MM/yyyy")
        LocalDate dateNaissance,
        double moyenne,
        boolean actif,
        FormationResponse formation
) {
}
