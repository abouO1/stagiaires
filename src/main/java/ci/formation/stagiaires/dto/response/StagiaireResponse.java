
package ci.formation.stagiaires.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record StagiaireResponse(
        Long id,
        String nom,
        String prenom,
        String email,

        @JsonFormat(pattern = "yyyy-MM-dd")
        LocalDate dateNaissance,

        BigDecimal moyenne,
        boolean actif,
        FormationResponse formation,
        List<EvaluationDetailResponse> evaluations
) {

    public StagiaireResponse(
            Long id,
            String nom,
            String prenom,
            String email,
            LocalDate dateNaissance,
            BigDecimal moyenne,
            boolean actif,
            FormationResponse formation
    ) {
        this(
                id,
                nom,
                prenom,
                email,
                dateNaissance,
                moyenne,
                actif,
                formation,
                List.of()
        );
    }
}
