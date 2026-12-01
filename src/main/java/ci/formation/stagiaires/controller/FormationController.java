
package ci.formation.stagiaires.controller;

import ci.formation.stagiaires.dto.response.FormationResponse;
import ci.formation.stagiaires.dto.response.StagiaireResponse;
import ci.formation.stagiaires.service.FormationService;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/formations")
public class FormationController {

    private final FormationService service;

    public FormationController(FormationService service) {
        this.service = service;
    }

    @GetMapping
    public List<FormationResponse> lister() {
        return service.lister();
    }

    @GetMapping("/{id}/stagiaires")
    public Page<StagiaireResponse> listerStagiaires(
            @PathVariable Long id,
            Pageable pageable
    ) {
        return service.listerStagiaires(id, pageable);
    }
}
