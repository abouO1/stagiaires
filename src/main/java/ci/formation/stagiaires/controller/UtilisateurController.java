
package ci.formation.stagiaires.controller;

import ci.formation.stagiaires.dto.UtilisateurCreationRequest;
import ci.formation.stagiaires.service.UtilisateurService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/utilisateurs")
public class UtilisateurController {

    private final UtilisateurService utilisateurService;

    public UtilisateurController(
            UtilisateurService utilisateurService) {
        this.utilisateurService = utilisateurService;
    }

    @PostMapping
    public ResponseEntity<Void> creerUtilisateur(
            @Valid @RequestBody UtilisateurCreationRequest request) {

        utilisateurService.creerUtilisateur(
                request.username(),
                request.motDePasse(),
                request.role()
        );

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
}
