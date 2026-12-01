
package ci.formation.stagiaires.controller;

import ci.formation.stagiaires.dto.request.EvaluationRequest;
import ci.formation.stagiaires.dto.response.EvaluationResponse;
import ci.formation.stagiaires.service.EvaluationService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/evaluations")
public class EvaluationController {

    private final EvaluationService service;

    public EvaluationController(EvaluationService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EvaluationResponse creer(
            @Valid @RequestBody EvaluationRequest requete
    ) {
        return service.creer(requete);
    }
}
