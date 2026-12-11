package ci.formation.stagiaires.controller;

import ci.formation.stagiaires.dto.request.StagiaireRequest;
import ci.formation.stagiaires.dto.response.MoyenneStagiaireResponse;
import ci.formation.stagiaires.dto.response.StagiaireResponse;
import ci.formation.stagiaires.exception.GlobalExceptionHandler;
import ci.formation.stagiaires.service.StagiaireService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class StagiaireControllerTest {

    @Mock
    private StagiaireService service;

    @InjectMocks
    private StagiaireController controller;

    private MockMvc mockMvc;

    @BeforeEach
    void initialiser() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(controller)
                .setCustomArgumentResolvers(
                        new PageableHandlerMethodArgumentResolver()
                )
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    private StagiaireResponse creerResponse() {
        return new StagiaireResponse(
                1L,
                "Ouattara",
                "Aboubacar",
                "aboubacar@test.com",
                LocalDate.of(2000, 5, 15),
                BigDecimal.valueOf(15.0),
                true,
                null,
                List.of()
        );
    }

    private String creerRequeteJson() {
        return """
                {
                    "nom": "Ouattara",
                    "prenom": "Aboubacar",
                    "email": "aboubacar@test.com",
                    "dateNaissance": "2000-05-15",
                    "formationId": 1
                }
                """;
    }

    @Test
    void listerLesStagiaires() throws Exception {
        StagiaireResponse stagiaire = creerResponse();
        Page<StagiaireResponse> page = new PageImpl<>(
                List.of(stagiaire),
                PageRequest.of(0, 10),
                1
        );
        when(service.lister(isNull(), eq(true), any(Pageable.class)))
                .thenReturn(page);

        MvcResult resultat = mockMvc.perform(get("/api/stagiaires"))
                .andDo(print())
                .andReturn();

        System.out.println("EXCEPTION RESOLUE : "
                + resultat.getResolvedException());

        if (resultat.getResolvedException() != null) {
            resultat.getResolvedException().printStackTrace();
        }

        assertEquals(200, resultat.getResponse().getStatus());
    }

    @Test
    void trouverUnStagiaire() throws Exception {
        when(service.trouver(1L)).thenReturn(creerResponse());

        mockMvc.perform(get("/api/stagiaires/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nom").value("Ouattara"))
                .andExpect(jsonPath("$.email").value("aboubacar@test.com"));

        verify(service).trouver(1L);
    }

    @Test
    void creerUnStagiaire() throws Exception {
        when(service.creer(any(StagiaireRequest.class)))
                .thenReturn(creerResponse());

        mockMvc.perform(post("/api/stagiaires")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(creerRequeteJson()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nom").value("Ouattara"));

        verify(service).creer(any(StagiaireRequest.class));
    }

    @Test
    void modifierUnStagiaire() throws Exception {
        when(service.modifier(
                eq(1L),
                any(StagiaireRequest.class)
        )).thenReturn(creerResponse());

        mockMvc.perform(put("/api/stagiaires/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(creerRequeteJson()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("Ouattara"));

        verify(service).modifier(
                eq(1L),
                any(StagiaireRequest.class)
        );
    }

    @Test
    void desactiverUnStagiaire() throws Exception {
        doNothing().when(service).desactiver(1L);

        mockMvc.perform(patch("/api/stagiaires/1/desactiver"))
                .andExpect(status().isNoContent());

        verify(service).desactiver(1L);
    }

    @Test
    void supprimerUnStagiaire() throws Exception {
        doNothing().when(service).supprimer(1L);

        mockMvc.perform(delete("/api/stagiaires/1"))
                .andExpect(status().isNoContent());

        verify(service).supprimer(1L);
    }


    @Test
    void calculerMoyenneUnStagiaire() throws Exception {
        when(service.calculerMoyenne(1L)).thenReturn(
                new MoyenneStagiaireResponse(
                        "KOUADIO",
                        "Paul",
                        "paul.kouadio@example.com",
                        15.0
                )
        );

        mockMvc.perform(get("/api/stagiaires/1/moyenne"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("KOUADIO"))
                .andExpect(jsonPath("$.prenom").value("Paul"))
                .andExpect(jsonPath("$.email").value("paul.kouadio@example.com"))
                .andExpect(jsonPath("$.moyenne").value(15.0));

        verify(service).calculerMoyenne(1L);
    }
}
