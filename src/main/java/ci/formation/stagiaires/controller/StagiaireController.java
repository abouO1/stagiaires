package ci.formation.stagiaires.controller;

import ci.formation.stagiaires.dto.response.MoyenneStagiaireResponse;
import ci.formation.stagiaires.service.StagiaireService;
import org.springframework.web.bind.annotation.*;
import ci.formation.stagiaires.dto.response.StagiaireResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import ci.formation.stagiaires.dto.request.StagiaireRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@RestController
@RequestMapping("/api/stagiaires")
public class StagiaireController {

    private final StagiaireService service;

    public StagiaireController(StagiaireService service) {
        this.service = service;
    }

    @GetMapping
    public Page<StagiaireResponse> lister(
            @RequestParam(required = false) String recherche,
            @RequestParam(defaultValue = "true") boolean actif,
            Pageable pageable
    ) {
        return service.lister(recherche, actif, pageable);
    }

    @GetMapping("/{id}")
    public StagiaireResponse trouver(@PathVariable Long id) {
        return service.trouver(id);
    }
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StagiaireResponse creer(@Valid @RequestBody StagiaireRequest requete) {
        return service.creer(requete);
    }
    @PutMapping("/{id}")
    public StagiaireResponse modifier(
            @PathVariable Long id,
            @Valid @RequestBody StagiaireRequest requete
    ) {
        return service.modifier(id, requete);
    }
    @PatchMapping("/{id}/desactiver")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desactiver(@PathVariable Long id) {
        service.desactiver(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        service.supprimer(id);
    }
    @GetMapping("/{id}/moyenne")
    public MoyenneStagiaireResponse calculerMoyenne(@PathVariable Long id) {
        return service.calculerMoyenne(id);
        }
}
