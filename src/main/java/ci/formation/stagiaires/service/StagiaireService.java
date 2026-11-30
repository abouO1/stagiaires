package ci.formation.stagiaires.service;

import ci.formation.stagiaires.dto.request.StagiaireRequest;
import ci.formation.stagiaires.dto.response.StagiaireResponse;
import ci.formation.stagiaires.entity.Stagiaire;
import ci.formation.stagiaires.exception.EmailDejaUtiliseException;
import ci.formation.stagiaires.exception.StagiaireIntrouvableException;
import ci.formation.stagiaires.repository.StagiaireRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class StagiaireService {

    private final StagiaireRepository repository;

    public StagiaireService(StagiaireRepository repository) {
        this.repository = repository;
    }

    public StagiaireResponse creer(StagiaireRequest requete) {

        if (repository.existsByEmailIgnoreCase(requete.email())) {
            throw new EmailDejaUtiliseException(requete.email());
        }

        Stagiaire stagiaire = new Stagiaire();

        stagiaire.setNom(requete.nom());
        stagiaire.setPrenom(requete.prenom());
        stagiaire.setEmail(requete.email());
        stagiaire.setDateNaissance(requete.dateNaissance());

        stagiaire.setMoyenne(0.0);
        stagiaire.setActif(true);

        Stagiaire stagiaireEnregistre = repository.save(stagiaire);

        return versResponse(stagiaireEnregistre);
    }

    public Page<StagiaireResponse> lister(
            String recherche,
            boolean actif,
            Pageable pageable
    ) {
        Page<Stagiaire> stagiaires;

        if (recherche == null || recherche.isBlank()) {
            stagiaires = repository.findByActif(actif, pageable);
        } else {
            stagiaires = repository.findByNomContainingIgnoreCaseAndActif(
                    recherche,
                    actif,
                    pageable
            );
        }

        return stagiaires.map(this::versResponse);
    }

    public StagiaireResponse trouver(Long id) {
        Stagiaire stagiaire = trouverEntite(id);
        return versResponse(stagiaire);
    }

    public StagiaireResponse modifier(Long id, StagiaireRequest requete) {

        Stagiaire stagiaire = trouverEntite(id);

        if (repository.existsByEmailIgnoreCaseAndIdNot(
                requete.email(),
                id
        )) {
            throw new EmailDejaUtiliseException(requete.email());
        }

        stagiaire.setNom(requete.nom());
        stagiaire.setPrenom(requete.prenom());
        stagiaire.setEmail(requete.email());
        stagiaire.setDateNaissance(requete.dateNaissance());

        Stagiaire stagiaireModifie = repository.save(stagiaire);

        return versResponse(stagiaireModifie);
    }

    public void desactiver(Long id) {

        Stagiaire stagiaire = trouverEntite(id);

        stagiaire.setActif(false);
        repository.save(stagiaire);
    }

    public void supprimer(Long id) {

        Stagiaire stagiaire = trouverEntite(id);

        repository.delete(stagiaire);
    }

    private Stagiaire trouverEntite(Long id) {

        return repository.findById(id)
                .orElseThrow(() -> new StagiaireIntrouvableException(id));
    }

    private StagiaireResponse versResponse(Stagiaire stagiaire) {

        return new StagiaireResponse(
                stagiaire.getId(),
                stagiaire.getNom(),
                stagiaire.getPrenom(),
                stagiaire.getEmail(),
                stagiaire.getDateNaissance(),
                stagiaire.getMoyenne(),
                stagiaire.isActif(),
                null
        );
    }
}
