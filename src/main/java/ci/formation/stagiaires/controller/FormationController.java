
package ci.formation.stagiaires.controller;

import ci.formation.stagiaires.dto.request.FormationCreationRequest;
import ci.formation.stagiaires.dto.request.FormationModificationPartielleRequest;
import ci.formation.stagiaires.dto.request.FormationModificationRequest;
import ci.formation.stagiaires.dto.response.FormationResponse;
import ci.formation.stagiaires.dto.response.StagiaireResponse;
import ci.formation.stagiaires.service.FormationService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/formations")
public class FormationController {

    private final FormationService service;

    public FormationController(FormationService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<FormationResponse> creer(
            @Valid @RequestBody FormationCreationRequest request
    ) {
        FormationResponse response = service.creer(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public List<FormationResponse> lister() {
        return service.lister();
    }

    @GetMapping("/{id}")
    public FormationResponse consulter(@PathVariable Long id) {
        return service.consulter(id);
    }

    @PutMapping("/{id}")
    public FormationResponse modifier(
            @PathVariable Long id,
            @Valid @RequestBody FormationModificationRequest request
    ) {
        return service.modifier(id, request);
    }

    @PatchMapping("/{id}")
    public FormationResponse modifierPartiellement(
        @PathVariable Long id,
        @RequestBody FormationModificationPartielleRequest request
    ) {
    return service.modifierPartiellement(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        service.supprimer(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/stagiaires")
    public Page<StagiaireResponse> listerStagiaires(
            @PathVariable Long id,
            Pageable pageable
    ) {
        return service.listerStagiaires(id, pageable);
    }
}
