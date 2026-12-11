package ci.formation.stagiaires.dto;

import ci.formation.stagiaires.enums.Role;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UtilisateurModificationRequest(

        @NotBlank(message = "Le nom d'utilisateur est obligatoire.")
        @Size(max = 50, message = "Le nom d'utilisateur ne doit pas dépasser 50 caractères.")
        String username,

        @NotBlank(message = "Le mot de passe est obligatoire.")
        @Size(min = 8, message = "Le mot de passe doit contenir au moins 8 caractères.")
        String motDePasse,

        @NotNull(message = "Le rôle est obligatoire.")
        Role role

) {
}
