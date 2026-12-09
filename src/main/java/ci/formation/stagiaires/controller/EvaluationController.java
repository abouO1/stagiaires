
package ci.formation.stagiaires.controller;

import ci.formation.stagiaires.dto.request.EvaluationModificationPartielleRequest;
import ci.formation.stagiaires.dto.request.EvaluationRequest;
import ci.formation.stagiaires.dto.response.EvaluationResponse;
import ci.formation.stagiaires.service.EvaluationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/evaluations")
public class EvaluationController {

    private final EvaluationService service;

    public EvaluationController(EvaluationService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<EvaluationResponse> creer(
            @Valid @RequestBody EvaluationRequest request
    ) {
        EvaluationResponse response = service.creer(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public List<EvaluationResponse> lister() {
        return service.lister();
    }

    @GetMapping("/{id}")
    public EvaluationResponse consulter(@PathVariable Long id) {
        return service.consulter(id);
    }

    @PutMapping("/{id}")
    public EvaluationResponse modifier(
            @PathVariable Long id,
            @Valid @RequestBody EvaluationRequest request
    ) {
        return service.modifier(id, request);
    }

    @PatchMapping("/{id}")
    public EvaluationResponse modifierPartiellement(
            @PathVariable Long id,
            @RequestBody EvaluationModificationPartielleRequest request
    ) {
        return service.modifierPartiellement(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        service.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}
