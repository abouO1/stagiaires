package ci.formation.stagiaires.service;

import ci.formation.stagiaires.dto.request.EvaluationRequest;
import ci.formation.stagiaires.dto.response.EvaluationResponse;
import ci.formation.stagiaires.entity.Evaluation;
import ci.formation.stagiaires.entity.Stagiaire;
import ci.formation.stagiaires.exception.StagiaireIntrouvableException;
import ci.formation.stagiaires.repository.EvaluationRepository;
import ci.formation.stagiaires.repository.StagiaireRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
    public EvaluationResponse creer(EvaluationRequest requete) {

        Stagiaire stagiaire = stagiaireRepository.findById(
                requete.stagiaireId()
        ).orElseThrow(() ->
                new StagiaireIntrouvableException(requete.stagiaireId())
        );

        Evaluation evaluation = new Evaluation();

        evaluation.setMatiere(requete.matiere());
        evaluation.setNote(requete.note());
        evaluation.setStagiaire(stagiaire);

        Evaluation evaluationEnregistree =
                evaluationRepository.save(evaluation);

        // Recalculer la moyenne du stagiaire
        var evaluations = evaluationRepository.findByStagiaireId(
                stagiaire.getId()
        );

        double moyenne = evaluations.stream()
                .mapToDouble(Evaluation::getNote)
                .average()
                .orElse(0.0);

        stagiaire.setMoyenne(moyenne);
        stagiaireRepository.save(stagiaire);

        return new EvaluationResponse(
                evaluationEnregistree.getId(),
                evaluationEnregistree.getMatiere(),
                evaluationEnregistree.getNote(),
                stagiaire.getId()
        );
    }
}
