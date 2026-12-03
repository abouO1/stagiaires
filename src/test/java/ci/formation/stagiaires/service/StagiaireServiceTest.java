package ci.formation.stagiaires.service;

import ci.formation.stagiaires.repository.StagiaireRepository;
import ci.formation.stagiaires.repository.FormationRepository;
import ci.formation.stagiaires.repository.EvaluationRepository;
import ci.formation.stagiaires.dto.request.StagiaireRequest;
import ci.formation.stagiaires.entity.Formation;
import ci.formation.stagiaires.entity.Stagiaire;
import ci.formation.stagiaires.exception.EmailDejaUtiliseException;
import ci.formation.stagiaires.exception.FormationIntrouvableException;
import ci.formation.stagiaires.exception.StagiaireIntrouvableException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StagiaireServiceTest {

    @Mock
    private StagiaireRepository repository;

    @Mock
    private FormationRepository formationRepository;

    @Mock
    private EvaluationRepository evaluationRepository;

    @InjectMocks
    private StagiaireService service;

    private StagiaireRequest creerRequete() {
        return new StagiaireRequest(
                "Ouattara",
                "Aboubacar",
                "aboubacar@test.com",
                LocalDate.of(2000, 5, 15),
                1L
        );
    }

    private Stagiaire creerStagiaire() {
        Formation formation = new Formation();
        formation.setId(1L);
        formation.setCode("JAVA");
        formation.setTitre("Java");

        Stagiaire stagiaire = new Stagiaire();
        stagiaire.setId(1L);
        stagiaire.setNom("Ouattara");
        stagiaire.setPrenom("Aboubacar");
        stagiaire.setEmail("aboubacar@test.com");
        stagiaire.setDateNaissance(LocalDate.of(2000, 5, 15));
        stagiaire.setFormation(formation);
        stagiaire.setActif(true);

        return stagiaire;
    }

    @Test
    void creerAvecSucces() {
        StagiaireRequest requete = creerRequete();

        Formation formation = new Formation();
        formation.setId(1L);
        formation.setCode("JAVA");
        formation.setTitre("Java");

        when(repository.existsByEmailIgnoreCase(requete.email()))
                .thenReturn(false);

        when(formationRepository.findById(1L))
                .thenReturn(Optional.of(formation));

        when(repository.save(any(Stagiaire.class)))
                .thenAnswer(invocation -> {
                    Stagiaire stagiaire = invocation.getArgument(0);
                    stagiaire.setId(1L);
                    return stagiaire;
                });

        when(evaluationRepository.findByStagiaireId(1L))
                .thenReturn(List.of());

        var resultat = service.creer(requete);

        assertNotNull(resultat);
        assertEquals(1L, resultat.id());
        assertEquals(requete.email(), resultat.email());
        assertEquals("Ouattara", resultat.nom());
        assertTrue(resultat.actif());

        verify(repository).save(any(Stagiaire.class));
    }

    @Test
    void creerAvecEmailDejaUtiliseDeclencheUneException() {
        StagiaireRequest requete = creerRequete();

        when(repository.existsByEmailIgnoreCase(requete.email()))
                .thenReturn(true);

        assertThrows(
                EmailDejaUtiliseException.class,
                () -> service.creer(requete)
        );

        verify(repository, never()).save(any(Stagiaire.class));
    }

    @Test
    void creerAvecFormationInexistanteDeclencheUneException() {
        StagiaireRequest requete = creerRequete();

        when(repository.existsByEmailIgnoreCase(requete.email()))
                .thenReturn(false);
        when(formationRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                FormationIntrouvableException.class,
                () -> service.creer(requete)
        );

        verify(repository, never()).save(any(Stagiaire.class));
    }

    @Test
    void desactiverUnStagiaireAvecSucces() {
        Stagiaire stagiaire = creerStagiaire();

        when(repository.findById(1L))
                .thenReturn(Optional.of(stagiaire));
        when(repository.save(stagiaire))
                .thenReturn(stagiaire);

        service.desactiver(1L);

        assertFalse(stagiaire.isActif());
        verify(repository).save(stagiaire);
    }

    @Test
    void modifierAvecSucces() {
        Stagiaire stagiaire = creerStagiaire();
        StagiaireRequest requete = new StagiaireRequest(
                "Kouassi",
                "Jean",
                "jean@test.com",
                LocalDate.of(2001, 3, 10),
                1L
        );

        when(repository.findById(1L))
                .thenReturn(Optional.of(stagiaire));
        when(repository.existsByEmailIgnoreCaseAndIdNot(
                requete.email(), 1L))
                .thenReturn(false);
        when(formationRepository.findById(1L))
                .thenReturn(Optional.of(stagiaire.getFormation()));
        when(repository.save(stagiaire))
                .thenReturn(stagiaire);
        when(evaluationRepository.findByStagiaireId(1L))
                .thenReturn(List.of());

        var resultat = service.modifier(1L, requete);

        assertEquals("Kouassi", resultat.nom());
        assertEquals("Jean", resultat.prenom());
        assertEquals("jean@test.com", resultat.email());

        verify(repository).save(stagiaire);
    }

    @Test
    void modifierAvecEmailDejaUtiliseDeclencheUneException() {
        Stagiaire stagiaire = creerStagiaire();
        StagiaireRequest requete = creerRequete();

        when(repository.findById(1L))
                .thenReturn(Optional.of(stagiaire));
        when(repository.existsByEmailIgnoreCaseAndIdNot(
                requete.email(), 1L))
                .thenReturn(true);

        assertThrows(
                EmailDejaUtiliseException.class,
                () -> service.modifier(1L, requete)
        );

        verify(repository, never()).save(any(Stagiaire.class));
    }

    @Test
    void trouverUnStagiaireAvecSucces() {
        Stagiaire stagiaire = creerStagiaire();

        when(repository.findById(1L))
                .thenReturn(Optional.of(stagiaire));
        when(evaluationRepository.findByStagiaireId(1L))
                .thenReturn(List.of());

        var resultat = service.trouver(1L);

        assertNotNull(resultat);
        assertEquals(1L, resultat.id());
        assertEquals("Ouattara", resultat.nom());
    }

    @Test
    void trouverUnStagiaireInexistantDeclencheUneException() {
        when(repository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                StagiaireIntrouvableException.class,
                () -> service.trouver(99L)
        );
    }

    @Test
    void supprimerUnStagiaireAvecSucces() {
        Stagiaire stagiaire = creerStagiaire();

        when(repository.findById(1L))
                .thenReturn(Optional.of(stagiaire));

        service.supprimer(1L);

        verify(repository).delete(stagiaire);
    }
}
