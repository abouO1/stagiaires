
package ci.formation.stagiaires.service;

import ci.formation.stagiaires.dto.request.EvaluationModificationPartielleRequest;
import ci.formation.stagiaires.dto.request.EvaluationRequest;
import ci.formation.stagiaires.dto.response.EvaluationResponse;
import ci.formation.stagiaires.entity.Evaluation;
import ci.formation.stagiaires.entity.Stagiaire;
import ci.formation.stagiaires.exception.EvaluationIntrouvableException;
import ci.formation.stagiaires.exception.EvaluationInvalideException;
import ci.formation.stagiaires.exception.StagiaireIntrouvableException;
import ci.formation.stagiaires.repository.EvaluationRepository;
import ci.formation.stagiaires.repository.StagiaireRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class EvaluationService {

    private final EvaluationRepository evaluationRepository;
    private final StagiaireRepository stagiaireRepository;

    public EvaluationService(
            EvaluationRepository evaluationRepository,
            StagiaireRepository stagiaireRepository
    ) {
        this.evaluationRepository = evaluationRepository;
        this.stagiaireRepository = stagiaireRepository;
    }

    @Transactional
    public EvaluationResponse creer(EvaluationRequest request) {

        Stagiaire stagiaire = trouverStagiaire(request.stagiaireId());

        Evaluation evaluation = new Evaluation();
        evaluation.setMatiere(request.matiere());
        evaluation.setNote(request.note());
        evaluation.setStagiaire(stagiaire);

        Evaluation enregistree = evaluationRepository.save(evaluation);

        recalculerMoyenne(stagiaire);

        return versResponse(enregistree);
    }

    @Transactional(readOnly = true)
    public List<EvaluationResponse> lister() {

        return evaluationRepository.findAll()
                .stream()
                .map(this::versResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public EvaluationResponse consulter(Long id) {
        return versResponse(trouverEvaluation(id));
    }

    @Transactional
    public EvaluationResponse modifier(
            Long id,
            EvaluationRequest request
    ) {
        Evaluation evaluation = trouverEvaluation(id);

        Stagiaire ancienStagiaire = evaluation.getStagiaire();
        Stagiaire nouveauStagiaire =
                trouverStagiaire(request.stagiaireId());

        evaluation.setMatiere(request.matiere());
        evaluation.setNote(request.note());
        evaluation.setStagiaire(nouveauStagiaire);

        Evaluation modifiee = evaluationRepository.save(evaluation);

        recalculerMoyenne(ancienStagiaire);

        if (!ancienStagiaire.getId().equals(nouveauStagiaire.getId())) {
            recalculerMoyenne(nouveauStagiaire);
        }

        return versResponse(modifiee);
    }

    @Transactional
    public EvaluationResponse modifierPartiellement(
            Long id,
            EvaluationModificationPartielleRequest request
    ) {
        Evaluation evaluation = trouverEvaluation(id);

        if (request.estVide()) {
            throw new EvaluationInvalideException(
                    "Au moins un champ doit être fourni pour la modification."
            );
        }

        Stagiaire ancienStagiaire = evaluation.getStagiaire();

        if (request.isMatiereFournie()) {
            String matiere = request.getMatiere();

            if (matiere == null || matiere.isBlank()) {
                throw new EvaluationInvalideException(
                        "La matière ne peut pas être vide."
                );
            }

            if (matiere.length() > 100) {
                throw new EvaluationInvalideException(
                        "La matière ne doit pas dépasser 100 caractères."
                );
            }

            evaluation.setMatiere(matiere);
        }

        if (request.isNoteFournie()) {
            Double note = request.getNote();

            if (note == null
                    || !Double.isFinite(note)
                    || note < 0
                    || note > 20) {
                throw new EvaluationInvalideException(
                        "La note doit être comprise entre 0 et 20."
                );
            }

            evaluation.setNote(note);
        }

        if (request.isStagiaireIdFourni()) {
            Long stagiaireId = request.getStagiaireId();

            if (stagiaireId == null || stagiaireId <= 0) {
                throw new EvaluationInvalideException(
                        "L'identifiant du stagiaire est invalide."
                );
            }

            evaluation.setStagiaire(trouverStagiaire(stagiaireId));
        }

        Evaluation modifiee = evaluationRepository.save(evaluation);

        Stagiaire nouveauStagiaire = evaluation.getStagiaire();

        recalculerMoyenne(ancienStagiaire);

        if (!ancienStagiaire.getId().equals(nouveauStagiaire.getId())) {
            recalculerMoyenne(nouveauStagiaire);
        }

        return versResponse(modifiee);
    }

    @Transactional
    public void supprimer(Long id) {

        Evaluation evaluation = trouverEvaluation(id);
        Stagiaire stagiaire = evaluation.getStagiaire();

        evaluationRepository.delete(evaluation);

        recalculerMoyenne(stagiaire);
    }

    private void recalculerMoyenne(Stagiaire stagiaire) {

        List<Evaluation> evaluations =
                evaluationRepository.findByStagiaireId(stagiaire.getId());

        double moyenne = evaluations.stream()
                .mapToDouble(Evaluation::getNote)
                .average()
                .orElse(0.0);

        moyenne = BigDecimal.valueOf(moyenne)
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();

        stagiaire.setMoyenne(moyenne);
        stagiaireRepository.save(stagiaire);
    }

    private Evaluation trouverEvaluation(Long id) {

        return evaluationRepository.findById(id)
                .orElseThrow(() -> new EvaluationIntrouvableException(id));
    }

    private Stagiaire trouverStagiaire(Long id) {

        return stagiaireRepository.findById(id)
                .orElseThrow(() -> new StagiaireIntrouvableException(id));
    }

    private EvaluationResponse versResponse(Evaluation evaluation) {

        return new EvaluationResponse(
                evaluation.getId(),
                evaluation.getMatiere(),
                evaluation.getNote(),
                evaluation.getStagiaire().getId()
        );
    }
}
