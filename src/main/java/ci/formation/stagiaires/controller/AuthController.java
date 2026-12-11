
package ci.formation.stagiaires.controller;

import ci.formation.stagiaires.dto.AuthRequest;
import ci.formation.stagiaires.dto.AuthResponse;
import ci.formation.stagiaires.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentification",
     description = "API permettant aux utilisateurs de s'authentifier auprès de l'application.")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/connexion")
    @Operation(
            summary = "Connecter un utilisateur",
            description = "Vérifie les identifiants de connexion et retourne un jeton JWT permettant d'accéder aux API protégées."
    )
    public ResponseEntity<AuthResponse> connecter(
            @Valid @RequestBody AuthRequest request) {

        AuthResponse response = authService.connecter(
                request.username(),
                request.password()
        );

        return ResponseEntity.ok(response);
    }
}
