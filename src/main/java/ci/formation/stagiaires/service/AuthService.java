package ci.formation.stagiaires.service;

import ci.formation.stagiaires.dto.AuthResponse;
import ci.formation.stagiaires.entity.Utilisateur;
import ci.formation.stagiaires.repository.UtilisateurRepository;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
public class AuthService {

    private static final long DUREE_VALIDITE = 3600;

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;

    public AuthService(
            UtilisateurRepository utilisateurRepository,
            PasswordEncoder passwordEncoder,
            JwtEncoder jwtEncoder) {
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtEncoder = jwtEncoder;
    }

    public AuthResponse connecter(String username, String password) {

        Utilisateur utilisateur = utilisateurRepository
                .findByUsername(username)
                .orElseThrow(() -> new BadCredentialsException(
                        "Identifiants incorrects."
                ));

        if (!passwordEncoder.matches(
                password, utilisateur.getMotDePasse())) {
            throw new BadCredentialsException(
                    "Identifiants incorrects."
            );
        }

        Instant maintenant = Instant.now();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("stagiaires-api")
                .issuedAt(maintenant)
                .expiresAt(maintenant.plus(
                        DUREE_VALIDITE, ChronoUnit.SECONDS))
                .subject(utilisateur.getUsername())
                .claim("role", utilisateur.getRole().name())
                .build();

        String token = jwtEncoder.encode(
                JwtEncoderParameters.from(
                        org.springframework.security.oauth2.jwt
                                .JwsHeader.with(MacAlgorithm.HS256)
                                .build(),
                        claims
                )
        ).getTokenValue();

        return new AuthResponse(token, "Bearer", DUREE_VALIDITE);
    }
}
