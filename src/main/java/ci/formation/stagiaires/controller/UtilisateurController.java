
package ci.formation.stagiaires.controller;

import ci.formation.stagiaires.dto.UtilisateurCreationRequest;
import ci.formation.stagiaires.dto.UtilisateurModificationPartielleRequest;
import ci.formation.stagiaires.dto.UtilisateurModificationRequest;
import ci.formation.stagiaires.dto.UtilisateurResponse;
import ci.formation.stagiaires.service.UtilisateurService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/utilisateurs")
@Tag(name = "Gestion des utilisateurs",
     description = "API permettant d'administrer les comptes utilisateurs et leurs rôles.")
public class UtilisateurController {

    private final UtilisateurService utilisateurService;

    public UtilisateurController(UtilisateurService utilisateurService) {
        this.utilisateurService = utilisateurService;
    }

    @PostMapping
    @Operation(summary = "Créer un utilisateur",
            description = "Crée un nouveau compte utilisateur avec un nom d'utilisateur, un mot de passe et un rôle.")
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
    @Operation(summary = "Lister tous les utilisateurs",
            description = "Récupère la liste des comptes utilisateurs enregistrés dans l'application, sans exposer leurs mots de passe.")
    public List<UtilisateurResponse> lister() {
        return utilisateurService.lister();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter un utilisateur",
            description = "Récupère les informations d'un compte utilisateur à partir de son identifiant.")
    public UtilisateurResponse consulter(
            @Parameter(description = "Identifiant de l'utilisateur")
            @PathVariable Long id) {

        return utilisateurService.consulter(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier un utilisateur",
            description = "Met à jour l'ensemble des informations d'un compte utilisateur existant.")
    public UtilisateurResponse modifier(
            @Parameter(description = "Identifiant de l'utilisateur")
            @PathVariable Long id,
            @Valid @RequestBody UtilisateurModificationRequest request) {

        return utilisateurService.modifier(id, request);
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Modifier partiellement un utilisateur",
            description = "Met à jour uniquement les informations fournies pour un compte utilisateur existant.")
    public UtilisateurResponse modifierPartiellement(
            @Parameter(description = "Identifiant de l'utilisateur")
            @PathVariable Long id,
            @RequestBody UtilisateurModificationPartielleRequest request) {

        return utilisateurService.modifierPartiellement(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un utilisateur",
            description = "Supprime un compte utilisateur. La suppression du dernier administrateur est refusée afin de préserver l'administration de l'application.")
    public ResponseEntity<Void> supprimer(
            @Parameter(description = "Identifiant de l'utilisateur")
            @PathVariable Long id) {

        utilisateurService.supprimer(id);

        return ResponseEntity.noContent().build();
    }
}
