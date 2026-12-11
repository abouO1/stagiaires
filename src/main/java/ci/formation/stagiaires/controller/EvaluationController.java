
package ci.formation.stagiaires.controller;

import ci.formation.stagiaires.dto.request.EvaluationModificationPartielleRequest;
import ci.formation.stagiaires.dto.request.EvaluationRequest;
import ci.formation.stagiaires.dto.response.EvaluationResponse;
import ci.formation.stagiaires.service.EvaluationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/evaluations")
@Tag(name = "Gestion des évaluations",
     description = "API permettant de gérer les évaluations des stagiaires.")
public class EvaluationController {

    private final EvaluationService service;

    public EvaluationController(EvaluationService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(summary = "Créer une évaluation",
            description = "Enregistre une nouvelle évaluation et l'associe au stagiaire concerné.")
    public ResponseEntity<EvaluationResponse> creer(
            @Valid @RequestBody EvaluationRequest request
    ) {
        EvaluationResponse response = service.creer(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @Operation(summary = "Lister toutes les évaluations",
            description = "Récupère la liste de toutes les évaluations enregistrées dans l'application.")
    public List<EvaluationResponse> lister() {
        return service.lister();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter une évaluation",
            description = "Récupère les détails d'une évaluation à partir de son identifiant.")
    public EvaluationResponse consulter(
            @Parameter(description = "Identifiant de l'évaluation")
            @PathVariable Long id
    ) {
        return service.consulter(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier une évaluation",
            description = "Remplace l'ensemble des informations d'une évaluation existante.")
    public EvaluationResponse modifier(
            @Parameter(description = "Identifiant de l'évaluation")
            @PathVariable Long id,
            @Valid @RequestBody EvaluationRequest request
    ) {
        return service.modifier(id, request);
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Modifier partiellement une évaluation",
            description = "Met à jour uniquement les informations fournies pour une évaluation existante.")
    public EvaluationResponse modifierPartiellement(
            @Parameter(description = "Identifiant de l'évaluation")
            @PathVariable Long id,
            @RequestBody EvaluationModificationPartielleRequest request
    ) {
        return service.modifierPartiellement(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer une évaluation",
            description = "Supprime définitivement une évaluation à partir de son identifiant et actualise la moyenne du stagiaire concerné.")
    public ResponseEntity<Void> supprimer(
            @Parameter(description = "Identifiant de l'évaluation")
            @PathVariable Long id
    ) {
        service.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}
