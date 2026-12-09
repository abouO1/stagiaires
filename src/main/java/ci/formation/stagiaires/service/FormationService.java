
package ci.formation.stagiaires.service;

import ci.formation.stagiaires.dto.request.FormationCreationRequest;
import ci.formation.stagiaires.dto.request.FormationModificationRequest;
import ci.formation.stagiaires.dto.response.EvaluationDetailResponse;
import ci.formation.stagiaires.dto.response.FormationResponse;
import ci.formation.stagiaires.dto.response.StagiaireResponse;
import ci.formation.stagiaires.entity.Evaluation;
import ci.formation.stagiaires.entity.Formation;
import ci.formation.stagiaires.entity.Stagiaire;
import ci.formation.stagiaires.exception.CodeFormationDejaUtiliseException;
import ci.formation.stagiaires.exception.DatesFormationInvalidesException;
import ci.formation.stagiaires.exception.FormationAvecStagiairesException;
import ci.formation.stagiaires.exception.FormationIntrouvableException;
import ci.formation.stagiaires.exception.TitreFormationDejaUtiliseException;
import ci.formation.stagiaires.repository.EvaluationRepository;
import ci.formation.stagiaires.repository.FormationRepository;
import ci.formation.stagiaires.repository.StagiaireRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ci.formation.stagiaires.dto.request.FormationModificationPartielleRequest;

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

        verifierDates(request.dateDebut(), request.dateFin());
        verifierUnicite(request.code(), request.titre());

        Formation formation = new Formation();
        formation.setCode(request.code());
        formation.setTitre(request.titre());
        formation.setDateDebut(request.dateDebut());
        formation.setDateFin(request.dateFin());

        return versFormationResponse(formationRepository.save(formation));
    }

    @Transactional(readOnly = true)
    public List<FormationResponse> lister() {

        return formationRepository.findAll()
                .stream()
                .map(this::versFormationResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public FormationResponse consulter(Long id) {
        return versFormationResponse(trouverFormation(id));
    }

    @Transactional
    public FormationResponse modifier(
            Long id,
            FormationModificationRequest request
    ) {
        Formation formation = trouverFormation(id);

        verifierDates(request.dateDebut(), request.dateFin());

        if (formationRepository.existsByCodeIgnoreCaseAndIdNot(
                request.code(), id)) {
            throw new CodeFormationDejaUtiliseException(request.code());
        }

        if (formationRepository.existsByTitreIgnoreCaseAndIdNot(
                request.titre(), id)) {
            throw new TitreFormationDejaUtiliseException(request.titre());
        }

        formation.setCode(request.code());
        formation.setTitre(request.titre());
        formation.setDateDebut(request.dateDebut());
        formation.setDateFin(request.dateFin());

        return versFormationResponse(formationRepository.save(formation));
    }

    @Transactional
    public void supprimer(Long id) {

        Formation formation = trouverFormation(id);

        if (stagiaireRepository.existsByFormationId(id)) {
            throw new FormationAvecStagiairesException(id);
        }

        formationRepository.delete(formation);
    }


    @Transactional
    public FormationResponse modifierPartiellement(
        Long id,
        FormationModificationPartielleRequest request
) {
    Formation formation = trouverFormation(id);

    if (request.estVide()) {
        throw new IllegalArgumentException(
                "Au moins un champ doit être fourni pour la modification."
        );
    }

    if (request.isCodeFourni()) {
        if (request.getCode() == null
                || request.getCode().isBlank()) {
            throw new IllegalArgumentException(
                    "Le code ne peut pas être vide."
            );
        }

        if (formationRepository.existsByCodeIgnoreCaseAndIdNot(
                request.getCode(), id)) {
            throw new CodeFormationDejaUtiliseException(request.getCode());
        }

        formation.setCode(request.getCode());
    }

    if (request.isTitreFourni()) {
        if (request.getTitre() == null
                || request.getTitre().isBlank()) {
            throw new IllegalArgumentException(
                    "Le titre ne peut pas être vide."
            );
        }

        if (formationRepository.existsByTitreIgnoreCaseAndIdNot(
                request.getTitre(), id)) {
            throw new TitreFormationDejaUtiliseException(
                    request.getTitre()
            );
        }

        formation.setTitre(request.getTitre());
    }

    if (request.isDateDebutFournie()) {
        if (request.getDateDebut() == null) {
            throw new IllegalArgumentException(
                    "La date de début ne peut pas être vide."
            );
        }

        formation.setDateDebut(request.getDateDebut());
    }

    if (request.isDateFinFournie()) {
        formation.setDateFin(request.getDateFin());
    }

    verifierDates(formation.getDateDebut(), formation.getDateFin());

    return versFormationResponse(formationRepository.save(formation));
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

            FormationResponse formationResponse =
                    versFormationResponse(formation);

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

    private void verifierUnicite(String code, String titre) {

        if (formationRepository.existsByCodeIgnoreCase(code)) {
            throw new CodeFormationDejaUtiliseException(code);
        }

        if (formationRepository.existsByTitreIgnoreCase(titre)) {
            throw new TitreFormationDejaUtiliseException(titre);
        }
    }

    private void verifierDates(
            java.time.LocalDate dateDebut,
            java.time.LocalDate dateFin
    ) {
        if (dateDebut != null
                && dateFin != null
                && dateFin.isBefore(dateDebut)) {
            throw new DatesFormationInvalidesException();
        }
    }

    private Formation trouverFormation(Long id) {

        return formationRepository.findById(id)
                .orElseThrow(() -> new FormationIntrouvableException(id));
    }

    private FormationResponse versFormationResponse(Formation formation) {

        return new FormationResponse(
                formation.getId(),
                formation.getCode(),
                formation.getTitre()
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
