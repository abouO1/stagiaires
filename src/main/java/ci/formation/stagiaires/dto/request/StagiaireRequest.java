
package ci.formation.stagiaires.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import java.time.LocalDate;

public record StagiaireRequest(

        @NotBlank(message = "Le nom est obligatoire")
        String nom,

        @NotBlank(message = "Le prénom est obligatoire")
        String prenom,

        @NotBlank(message = "L'e-mail est obligatoire")
        @Email(message = "Adresse e-mail invalide")
        String email,

        @NotNull(message = "La date de naissance est obligatoire")
        @Past(message = "La date de naissance doit être passée")
        LocalDate dateNaissance,

        @NotNull(message = "La formation est obligatoire")
        Long formationId

) {
}
