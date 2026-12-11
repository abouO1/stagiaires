package ci.formation.stagiaires.service;

import ci.formation.stagiaires.dto.request.StagiaireRequest;
import ci.formation.stagiaires.dto.response.EvaluationDetailResponse;
import ci.formation.stagiaires.dto.response.FormationResponse;
import ci.formation.stagiaires.dto.response.MoyenneStagiaireResponse;
import ci.formation.stagiaires.dto.response.StagiaireResponse;
import ci.formation.stagiaires.entity.Evaluation;
import ci.formation.stagiaires.entity.Formation;
import ci.formation.stagiaires.entity.Stagiaire;
import ci.formation.stagiaires.exception.EmailDejaUtiliseException;
import ci.formation.stagiaires.exception.FormationIntrouvableException;
import ci.formation.stagiaires.exception.StagiaireIntrouvableException;
import ci.formation.stagiaires.repository.EvaluationRepository;
import ci.formation.stagiaires.repository.FormationRepository;
import ci.formation.stagiaires.repository.StagiaireRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class StagiaireService {

    private final StagiaireRepository repository;
    private final FormationRepository formationRepository;
    private final EvaluationRepository evaluationRepository;

    public StagiaireService(
            StagiaireRepository repository,
            FormationRepository formationRepository,
            EvaluationRepository evaluationRepository
    ) {
        this.repository = repository;
        this.formationRepository = formationRepository;
        this.evaluationRepository = evaluationRepository;
    }

    @Transactional
    public StagiaireResponse creer(StagiaireRequest request) {
        if (repository.existsByEmailIgnoreCase(request.email())) {
            throw new EmailDejaUtiliseException(request.email());
        }

        Formation formation = trouverFormation(request.formationId());

        Stagiaire stagiaire = new Stagiaire();
        stagiaire.setNom(request.nom());
        stagiaire.setPrenom(request.prenom());
        stagiaire.setEmail(request.email());
        stagiaire.setDateNaissance(request.dateNaissance());
        stagiaire.setFormation(formation);
        stagiaire.setMoyenne(0.0);
        stagiaire.setActif(true);

        Stagiaire enregistre = repository.save(stagiaire);
        return versResponse(enregistre);
    }

    @Transactional(readOnly = true)
    public Page<StagiaireResponse> lister(
            String recherche,
            boolean actif,
            Pageable pageable
    ) {
        Page<Stagiaire> stagiaires;

        if (recherche == null || recherche.isBlank()) {
            stagiaires = repository.findByActif(actif, pageable);
        } else {
            stagiaires = repository.rechercherParNomPrenomOuEmail(
            recherche,
            actif,
            pageable
);
        }

        List<Long> identifiants = stagiaires.getContent()
                .stream()
                .map(Stagiaire::getId)
                .toList();

        List<Evaluation> evaluations = identifiants.isEmpty()
                ? List.of()
                : evaluationRepository.findByStagiaireIdIn(identifiants);

        Map<Long, List<EvaluationDetailResponse>> evaluationsParStagiaire =
                evaluations.stream()
                        .collect(Collectors.groupingBy(
                                evaluation -> evaluation.getStagiaire().getId(),
                                Collectors.mapping(
                                        this::versEvaluationResponse,
                                        Collectors.toList()
                                )
                        ));

        return stagiaires.map(stagiaire ->
                versResponse(
                        stagiaire,
                        evaluationsParStagiaire.getOrDefault(
                                stagiaire.getId(),
                                List.of()
                        )
                )
        );
    }

    @Transactional(readOnly = true)
    public StagiaireResponse trouver(Long id) {
        return versResponse(trouverEntite(id));
    }

    @Transactional
    public StagiaireResponse modifier(Long id, StagiaireRequest request) {
        Stagiaire stagiaire = trouverEntite(id);

        if (repository.existsByEmailIgnoreCaseAndIdNot(request.email(), id)) {
            throw new EmailDejaUtiliseException(request.email());
        }

        Formation formation = trouverFormation(request.formationId());

        stagiaire.setNom(request.nom());
        stagiaire.setPrenom(request.prenom());
        stagiaire.setEmail(request.email());
        stagiaire.setDateNaissance(request.dateNaissance());
        stagiaire.setFormation(formation);

        Stagiaire modifie = repository.save(stagiaire);
        return versResponse(modifie);
    }

    @Transactional
    public void desactiver(Long id) {
        Stagiaire stagiaire = trouverEntite(id);
        stagiaire.setActif(false);
        repository.save(stagiaire);
    }

    @Transactional
    public void supprimer(Long id) {
        Stagiaire stagiaire = trouverEntite(id);
        repository.delete(stagiaire);
    }


@Transactional
public MoyenneStagiaireResponse calculerMoyenne(Long id) {
    Stagiaire stagiaire = trouverEntite(id);

    List<Evaluation> evaluations =
            evaluationRepository.findByStagiaireId(id);

    double moyenne = evaluations.stream()
            .mapToDouble(Evaluation::getNote)
            .average()
            .orElse(0.0);

    moyenne = BigDecimal.valueOf(moyenne)
            .setScale(2, RoundingMode.HALF_UP)
            .doubleValue();

    stagiaire.setMoyenne(moyenne);
    repository.save(stagiaire);

    return new MoyenneStagiaireResponse(
            stagiaire.getNom(),
            stagiaire.getPrenom(),
            stagiaire.getEmail(),
            moyenne
    );
}


    private Stagiaire trouverEntite(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new StagiaireIntrouvableException(id));
    }

    private Formation trouverFormation(Long id) {
        return formationRepository.findById(id)
                .orElseThrow(() -> new FormationIntrouvableException(id));
    }

    private StagiaireResponse versResponse(Stagiaire stagiaire) {
        List<EvaluationDetailResponse> evaluations =
                evaluationRepository.findByStagiaireId(stagiaire.getId())
                        .stream()
                        .map(this::versEvaluationResponse)
                        .toList();

        return versResponse(stagiaire, evaluations);
    }

    private StagiaireResponse versResponse(
            Stagiaire stagiaire,
            List<EvaluationDetailResponse> evaluations
    ) {
        Formation formation = stagiaire.getFormation();

        FormationResponse formationResponse = formation == null
                ? null
                : new FormationResponse(
                        formation.getId(),
                        formation.getCode(),
                        formation.getTitre()
                );

        return new StagiaireResponse(
                stagiaire.getId(),
                stagiaire.getNom(),
                stagiaire.getPrenom(),
                stagiaire.getEmail(),
                stagiaire.getDateNaissance(),
                BigDecimal.valueOf(stagiaire.getMoyenne())
                .setScale(2, RoundingMode.HALF_UP),
                stagiaire.isActif(),
                formationResponse,
                evaluations
        );
    }

    private EvaluationDetailResponse versEvaluationResponse(
            Evaluation evaluation
    ) {
        return new EvaluationDetailResponse(
                evaluation.getId(),
                evaluation.getMatiere(),
                evaluation.getNote()
        );
    }
}
