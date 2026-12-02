package ci.formation.stagiaires.controller;

import ci.formation.stagiaires.dto.AuthRequest;
import ci.formation.stagiaires.dto.AuthResponse;
import ci.formation.stagiaires.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/connexion")
    public ResponseEntity<AuthResponse> connecter(
            @Valid @RequestBody AuthRequest request) {

        AuthResponse response = authService.connecter(
                request.username(),
                request.password()
        );

        return ResponseEntity.ok(response);
    }
}
