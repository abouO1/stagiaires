
package ci.formation.stagiaires.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDate;
import java.util.List;

public record StagiaireResponse(
        Long id,
        String nom,
        String prenom,
        String email,

        @JsonFormat(pattern = "dd/MM/yyyy")
        LocalDate dateNaissance,

        double moyenne,
        boolean actif,
        FormationResponse formation,
        List<EvaluationDetailResponse> evaluations
) {

        // Ancien constructeur conservé pour ne pas casser
        // les services qui utilisent encore l'ancien format.
        public StagiaireResponse(
                Long id,
                String nom,
                String prenom,
                String email,
                LocalDate dateNaissance,
                double moyenne,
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
