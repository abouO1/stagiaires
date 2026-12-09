
package ci.formation.stagiaires.service;

import ci.formation.stagiaires.dto.request.FormationCreationRequest;
import ci.formation.stagiaires.dto.response.EvaluationDetailResponse;
import ci.formation.stagiaires.dto.response.FormationResponse;
import ci.formation.stagiaires.dto.response.StagiaireResponse;
import ci.formation.stagiaires.entity.Evaluation;
import ci.formation.stagiaires.entity.Formation;
import ci.formation.stagiaires.entity.Stagiaire;
import ci.formation.stagiaires.exception.FormationIntrouvableException;
import ci.formation.stagiaires.exception.CodeFormationDejaUtiliseException;
import ci.formation.stagiaires.exception.DatesFormationInvalidesException;
import ci.formation.stagiaires.exception.TitreFormationDejaUtiliseException;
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
public class FormationService {

    private final FormationRepository formationRepository;
    private final StagiaireRepository stagiaireRepository;
    private final EvaluationRepository evaluationRepository;

    public FormationService(
            FormationRepository formationRepository,
            StagiaireRepository stagiaireRepository,
            EvaluationRepository evaluationRepository
    ) {
        this.formationRepository = formationRepository;
        this.stagiaireRepository = stagiaireRepository;
        this.evaluationRepository = evaluationRepository;
    }

    @Transactional
    public FormationResponse creer(FormationCreationRequest request) {

        if (formationRepository.existsByCodeIgnoreCase(request.code())) {
            throw new CodeFormationDejaUtiliseException(request.code());
        }

        if (formationRepository.existsByTitreIgnoreCase(request.titre())) {
            throw new TitreFormationDejaUtiliseException(request.titre());
        }

        if (request.dateDebut() != null
                && request.dateFin() != null
                && request.dateFin().isBefore(request.dateDebut())) {
            throw new DatesFormationInvalidesException();
        }

        Formation formation = new Formation();
        formation.setCode(request.code());
        formation.setTitre(request.titre());
        formation.setDateDebut(request.dateDebut());
        formation.setDateFin(request.dateFin());

        Formation formationEnregistree =
                formationRepository.save(formation);

        return new FormationResponse(
                formationEnregistree.getId(),
                formationEnregistree.getCode(),
                formationEnregistree.getTitre()
        );
    }

    @Transactional(readOnly = true)
    public List<FormationResponse> lister() {

        return formationRepository.findAll()
                .stream()
                .map(formation -> new FormationResponse(
                        formation.getId(),
                        formation.getCode(),
                        formation.getTitre()
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public Page<StagiaireResponse> listerStagiaires(
            Long formationId,
            Pageable pageable
    ) {

        Formation formation = trouverFormation(formationId);

        Page<Stagiaire> stagiaires =
                stagiaireRepository.findByFormationId(formationId, pageable);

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

        return stagiaires.map(stagiaire -> {

            FormationResponse formationResponse = new FormationResponse(
                    formation.getId(),
                    formation.getCode(),
                    formation.getTitre()
            );

            List<EvaluationDetailResponse> evaluationsDuStagiaire =
                    evaluationsParStagiaire.getOrDefault(
                            stagiaire.getId(),
                            List.of()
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
                    evaluationsDuStagiaire
            );
        });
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

    private Formation trouverFormation(Long id) {

        return formationRepository.findById(id)
                .orElseThrow(() -> new FormationIntrouvableException(id));
    }
}
