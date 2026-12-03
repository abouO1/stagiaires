package ci.formation.stagiaires.controller;

import ci.formation.stagiaires.dto.request.EvaluationRequest;
import ci.formation.stagiaires.dto.response.EvaluationResponse;
import ci.formation.stagiaires.exception.StagiaireIntrouvableException;
import ci.formation.stagiaires.service.EvaluationService;

import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;

@WebMvcTest(EvaluationController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(EvaluationControllerTest.TestConfig.class)
class EvaluationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper =
            new ObjectMapper().findAndRegisterModules();

    @Autowired
    private EvaluationService evaluationService;

    @TestConfiguration
    static class TestConfig {
        @Bean
        EvaluationService evaluationService() {
            return org.mockito.Mockito.mock(EvaluationService.class);
        }
    }

    @Test
    void creerUneEvaluationAvecSucces() throws Exception {

        EvaluationRequest requete =
                new EvaluationRequest("Java", 16.0, 1L);

        EvaluationResponse reponse =
                new EvaluationResponse(10L, "Java", 16.0, 1L);

        when(evaluationService.creer(any(EvaluationRequest.class)))
                .thenReturn(reponse);

        mockMvc.perform(post("/api/evaluations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requete)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.matiere").value("Java"))
                .andExpect(jsonPath("$.note").value(16.0))
                .andExpect(jsonPath("$.stagiaireId").value(1));
    }

    @Test
    void refuserUneEvaluationInvalide() throws Exception {

        EvaluationRequest requete =
                new EvaluationRequest("", 25.0, null);

        mockMvc.perform(post("/api/evaluations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requete)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void retourner404SiLeStagiaireEstIntrouvable() throws Exception {

        EvaluationRequest requete =
                new EvaluationRequest("Java", 16.0, 99L);

        when(evaluationService.creer(any(EvaluationRequest.class)))
                .thenThrow(new StagiaireIntrouvableException(99L));

        mockMvc.perform(post("/api/evaluations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requete)))
                .andExpect(status().isNotFound());
    }
}
