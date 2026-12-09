package ci.formation.stagiaires.integration;

import ci.formation.stagiaires.dto.request.EvaluationRequest;
import ci.formation.stagiaires.dto.request.StagiaireRequest;
import ci.formation.stagiaires.dto.response.EvaluationResponse;
import ci.formation.stagiaires.dto.response.StagiaireResponse;
import ci.formation.stagiaires.entity.Formation;
import ci.formation.stagiaires.repository.FormationRepository;
import ci.formation.stagiaires.service.EvaluationService;
import ci.formation.stagiaires.service.StagiaireService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class StagiaireIntegrationTest {

    @Autowired
    private FormationRepository formationRepository;

    @Autowired
    private StagiaireService stagiaireService;

    @Autowired
    private EvaluationService evaluationService;

    @Test
    void creerUnStagiairePuisAjouterEvaluationEtVerifierMoyenne() {

        // 1. Créer une formation
        Formation formation = new Formation();
        formation.setCode("FORM-TEST");
        formation.setTitre("Formation de test");
        formation.setDateDebut(LocalDate.of(2026, 1, 1));
        formation.setDateFin(LocalDate.of(2026, 12, 31));

        Formation formationEnregistree =
                formationRepository.save(formation);

        // 2. Créer un stagiaire
        StagiaireRequest requete = new StagiaireRequest(
                "Ouattara",
                "Aboubacar",
                "integration@test.com",
                LocalDate.of(2000, 5, 15),
                formationEnregistree.getId()
        );

        StagiaireResponse stagiaireCree =
                stagiaireService.creer(requete);

        assertNotNull(stagiaireCree.id());

        // 3. Relire le stagiaire
        StagiaireResponse stagiaireRelu =
                stagiaireService.trouver(stagiaireCree.id());

        assertEquals("Ouattara", stagiaireRelu.nom());
        assertEquals("Aboubacar", stagiaireRelu.prenom());

        // 4. Ajouter une évaluation
        EvaluationRequest evaluationRequest =
                new EvaluationRequest(
                        "Java",
                        16.0,
                        stagiaireCree.id()
                );

        EvaluationResponse evaluation =
                evaluationService.creer(evaluationRequest);

        assertNotNull(evaluation.id());

        // 5. Vérifier la moyenne
        StagiaireResponse stagiaireMisAJour =
        stagiaireService.trouver(stagiaireCree.id());

        assertEquals(
        0,
        new BigDecimal("16.00").compareTo(stagiaireMisAJour.moyenne())
        );

        assertEquals(1, stagiaireMisAJour.evaluations().size());
    }
}
