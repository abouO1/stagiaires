
package ci.formation.stagiaires.dto;

import ci.formation.stagiaires.enums.Role;

public record UtilisateurResponse(
        Long id,
        String username,
        Role role
) {
}
