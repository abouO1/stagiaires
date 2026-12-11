
package ci.formation.stagiaires.controller;

import ci.formation.stagiaires.dto.request.FormationCreationRequest;
import ci.formation.stagiaires.dto.request.FormationModificationPartielleRequest;
import ci.formation.stagiaires.dto.request.FormationModificationRequest;
import ci.formation.stagiaires.dto.response.FormationResponse;
import ci.formation.stagiaires.dto.response.StagiaireResponse;
import ci.formation.stagiaires.service.FormationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/formations")
@Tag(name = "Gestion des formations",
     description = "API permettant de gérer les formations et les stagiaires qui y sont inscrits.")
public class FormationController {

    private final FormationService service;

    public FormationController(FormationService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(summary = "Créer une formation",
            description = "Enregistre une nouvelle formation avec son code, son titre, sa date de début et sa date de fin.")
    public ResponseEntity<FormationResponse> creer(
            @Valid @RequestBody FormationCreationRequest request
    ) {
        FormationResponse response = service.creer(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @Operation(summary = "Lister toutes les formations",
            description = "Récupère la liste de toutes les formations enregistrées dans l'application.")
    public List<FormationResponse> lister() {
        return service.lister();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter une formation",
            description = "Récupère les informations détaillées d'une formation à partir de son identifiant.")
    public FormationResponse consulter(
            @Parameter(description = "Identifiant de la formation")
            @PathVariable Long id
    ) {
        return service.consulter(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier une formation",
            description = "Remplace l'ensemble des informations d'une formation existante.")
    public FormationResponse modifier(
            @Parameter(description = "Identifiant de la formation")
            @PathVariable Long id,
            @Valid @RequestBody FormationModificationRequest request
    ) {
        return service.modifier(id, request);
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Modifier partiellement une formation",
            description = "Met à jour uniquement les informations fournies pour une formation existante.")
    public FormationResponse modifierPartiellement(
            @Parameter(description = "Identifiant de la formation")
            @PathVariable Long id,
            @RequestBody FormationModificationPartielleRequest request
    ) {
        return service.modifierPartiellement(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer une formation",
            description = "Supprime une formation. La suppression est refusée si des stagiaires y sont encore associés.")
    public ResponseEntity<Void> supprimer(
            @Parameter(description = "Identifiant de la formation")
            @PathVariable Long id
    ) {
        service.supprimer(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/stagiaires")
    @Operation(summary = "Lister les stagiaires d'une formation",
            description = "Affiche la liste paginée des stagiaires inscrits à une formation donnée.")
    public Page<StagiaireResponse> listerStagiaires(
            @Parameter(description = "Identifiant de la formation")
            @PathVariable Long id,
            Pageable pageable
    ) {
        return service.listerStagiaires(id, pageable);
    }
}
