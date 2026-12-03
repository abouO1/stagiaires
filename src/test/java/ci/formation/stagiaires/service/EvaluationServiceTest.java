package ci.formation.stagiaires.service;

import ci.formation.stagiaires.dto.request.EvaluationRequest;
import ci.formation.stagiaires.dto.response.EvaluationResponse;
import ci.formation.stagiaires.entity.Evaluation;
import ci.formation.stagiaires.entity.Stagiaire;
import ci.formation.stagiaires.exception.StagiaireIntrouvableException;
import ci.formation.stagiaires.repository.EvaluationRepository;
import ci.formation.stagiaires.repository.StagiaireRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EvaluationServiceTest {

    @Mock
    private EvaluationRepository evaluationRepository;

    @Mock
    private StagiaireRepository stagiaireRepository;

    @InjectMocks
    private EvaluationService evaluationService;

    @Test
    void creerUneEvaluationEtCalculerLaMoyenne() {

        Stagiaire stagiaire = new Stagiaire();
        stagiaire.setId(1L);

        when(stagiaireRepository.findById(1L))
                .thenReturn(Optional.of(stagiaire));

        when(evaluationRepository.save(any(Evaluation.class)))
                .thenAnswer(invocation -> {
                    Evaluation evaluation = invocation.getArgument(0);
                    evaluation.setId(10L);
                    return evaluation;
                });

        Evaluation evaluationExistante = new Evaluation();
        evaluationExistante.setNote(12.0);

        Evaluation nouvelleEvaluation = new Evaluation();
        nouvelleEvaluation.setNote(16.0);

        when(evaluationRepository.findByStagiaireId(1L))
                .thenReturn(List.of(
                        evaluationExistante,
                        nouvelleEvaluation
                ));

        EvaluationRequest requete =
                new EvaluationRequest("Java", 16.0, 1L);

        EvaluationResponse resultat =
                evaluationService.creer(requete);

        assertNotNull(resultat);
        assertEquals(10L, resultat.id());
        assertEquals("Java", resultat.matiere());
        assertEquals(16.0, resultat.note());
        assertEquals(1L, resultat.stagiaireId());

        assertEquals(14.0, stagiaire.getMoyenne());

        verify(evaluationRepository).save(any(Evaluation.class));
        verify(stagiaireRepository).save(stagiaire);
    }

    @Test
    void creerUneEvaluationPourUnStagiaireInexistant() {

        when(stagiaireRepository.findById(99L))
                .thenReturn(Optional.empty());

        EvaluationRequest requete =
                new EvaluationRequest("Java", 16.0, 99L);

        assertThrows(
                StagiaireIntrouvableException.class,
                () -> evaluationService.creer(requete)
        );

        verify(evaluationRepository, never())
                .save(any(Evaluation.class));

        verify(stagiaireRepository, never())
                .save(any(Stagiaire.class));
    }
}
