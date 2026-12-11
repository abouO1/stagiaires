package ci.formation.stagiaires.dto;

import ci.formation.stagiaires.enums.Role;

public record UtilisateurModificationPartielleRequest(
        String username,
        String motDePasse,
        Role role
) {
}
