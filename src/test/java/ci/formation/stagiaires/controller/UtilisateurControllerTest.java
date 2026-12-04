
package ci.formation.stagiaires.controller;

import ci.formation.stagiaires.service.UtilisateurService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UtilisateurController.class)
@AutoConfigureMockMvc(addFilters = false)
class UtilisateurControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UtilisateurService utilisateurService;

    @Test
    void creerUtilisateurAvecDonneesValidesRetourne201() throws Exception {

        mockMvc.perform(post("/api/utilisateurs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "username": "Koffi",
                                    "motDePasse": "MotDePasse123",
                                    "role": "FORMATEUR"
                                }
                                """))
                .andExpect(status().isCreated());

        verify(utilisateurService).creerUtilisateur(
                "Koffi",
                "MotDePasse123",
                ci.formation.stagiaires.enums.Role.FORMATEUR
        );
    }

    @Test
    void creerUtilisateurSansMotDePasseRetourne400() throws Exception {

        mockMvc.perform(post("/api/utilisateurs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "username": "Koffi",
                                    "role": "FORMATEUR"
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(utilisateurService);
    }
}
