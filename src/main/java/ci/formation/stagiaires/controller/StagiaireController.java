
package ci.formation.stagiaires.controller;

import ci.formation.stagiaires.dto.request.StagiaireRequest;
import ci.formation.stagiaires.dto.response.MoyenneStagiaireResponse;
import ci.formation.stagiaires.dto.response.StagiaireResponse;
import ci.formation.stagiaires.service.StagiaireService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/stagiaires")
@Tag(name = "Gestion des stagiaires", description = "API permettant de gérer les stagiaires.")
public class StagiaireController {

    private final StagiaireService service;

    public StagiaireController(StagiaireService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Lister tous les stagiaires",
            description = "Affiche la liste paginée des stagiaires avec possibilité de rechercher par nom, prénom ou email et de filtrer selon leur statut actif.")
    public Page<StagiaireResponse> lister(
            @Parameter(description = "Nom, prénom ou email à rechercher")
            @RequestParam(required = false) String recherche,

            @Parameter(description = "Filtrer les stagiaires actifs (true par défaut)")
            @RequestParam(defaultValue = "true") boolean actif,

            Pageable pageable
    ) {
        return service.lister(recherche, actif, pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter un stagiaire",
            description = "Récupère les informations d'un stagiaire à partir de son identifiant.")
    public StagiaireResponse trouver(
            @Parameter(description = "Identifiant du stagiaire")
            @PathVariable Long id
    ) {
        return service.trouver(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Créer un stagiaire",
            description = "Enregistre un nouveau stagiaire et l'associe à une formation.")
    public StagiaireResponse creer(@Valid @RequestBody StagiaireRequest requete) {
        return service.creer(requete);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier un stagiaire",
            description = "Met à jour l'ensemble des informations d'un stagiaire identifié par son ID.")
    public StagiaireResponse modifier(
            @Parameter(description = "Identifiant du stagiaire")
            @PathVariable Long id,
            @Valid @RequestBody StagiaireRequest requete
    ) {
        return service.modifier(id, requete);
    }

    @PatchMapping("/{id}/desactiver")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Désactiver un stagiaire",
            description = "Désactive un stagiaire sans supprimer définitivement ses données.")
    public void desactiver(
            @Parameter(description = "Identifiant du stagiaire")
            @PathVariable Long id
    ) {
        service.desactiver(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer un stagiaire",
            description = "Supprime définitivement un stagiaire à partir de son identifiant.")
    public void supprimer(
            @Parameter(description = "Identifiant du stagiaire")
            @PathVariable Long id
    ) {
        service.supprimer(id);
    }

    @GetMapping("/{id}/moyenne")
    @Operation(summary = "Calculer la moyenne d'un stagiaire",
            description = "Calcule et retourne la moyenne du stagiaire avec son nom, son prénom et son adresse email.")
    public MoyenneStagiaireResponse calculerMoyenne(
            @Parameter(description = "Identifiant du stagiaire")
            @PathVariable Long id
    ) {
        return service.calculerMoyenne(id);
    }
}
