
package ci.formation.stagiaires.dto.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record EvaluationRequest(

        @NotBlank(message = "La matière est obligatoire")
        String matiere,

        @NotNull(message = "La note est obligatoire")
        @DecimalMin(value = "0.0", message = "La note minimale est 0")
        @DecimalMax(value = "20.0", message = "La note maximale est 20")
        Double note,

        @NotNull(message = "L'identifiant du stagiaire est obligatoire")
        Long stagiaireId

) {
}
