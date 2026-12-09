
package ci.formation.stagiaires.dto.request;

import ci.formation.stagiaires.config.LocalDateDeserializer;
import tools.jackson.databind.annotation.JsonDeserialize;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record FormationCreationRequest(

        @NotBlank(message = "Le code est obligatoire.")
        @Size(max = 50, message = "Le code ne doit pas dépasser 50 caractères.")
        String code,

        @NotBlank(message = "Le titre est obligatoire.")
        String titre,

        @NotNull(message = "La date de début est obligatoire.")
        @FutureOrPresent(message = "La date de début ne peut pas être passée.")
        @JsonDeserialize(using = LocalDateDeserializer.class)
        LocalDate dateDebut,

        @JsonDeserialize(using = LocalDateDeserializer.class)
        LocalDate dateFin

) {}
