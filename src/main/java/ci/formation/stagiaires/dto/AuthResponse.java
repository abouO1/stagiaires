package ci.formation.stagiaires.dto;

public record AuthResponse(
        String accessToken,
        String tokenType,
        long expiresIn
) {}
