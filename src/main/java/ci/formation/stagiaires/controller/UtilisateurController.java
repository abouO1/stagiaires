
package ci.formation.stagiaires.controller;

import ci.formation.stagiaires.dto.UtilisateurCreationRequest;
import ci.formation.stagiaires.dto.UtilisateurModificationPartielleRequest;
import ci.formation.stagiaires.dto.UtilisateurModificationRequest;
import ci.formation.stagiaires.dto.UtilisateurResponse;
import ci.formation.stagiaires.service.UtilisateurService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/utilisateurs")
public class UtilisateurController {

    private final UtilisateurService utilisateurService;

    public UtilisateurController(UtilisateurService utilisateurService) {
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

    @GetMapping
    public List<UtilisateurResponse> lister() {

        return utilisateurService.lister();
    }

    @GetMapping("/{id}")
    public UtilisateurResponse consulter(@PathVariable Long id) {

        return utilisateurService.consulter(id);
    }

    @PutMapping("/{id}")
    public UtilisateurResponse modifier(
            @PathVariable Long id,
            @Valid @RequestBody UtilisateurModificationRequest request) {

        return utilisateurService.modifier(id, request);
    }

    @PatchMapping("/{id}")
    public UtilisateurResponse modifierPartiellement(
            @PathVariable Long id,
            @RequestBody UtilisateurModificationPartielleRequest request) {

        return utilisateurService.modifierPartiellement(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {

        utilisateurService.supprimer(id);

        return ResponseEntity.noContent().build();
    }
}
