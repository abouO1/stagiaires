
package ci.formation.stagiaires.repository;

import ci.formation.stagiaires.entity.Formation;
import ci.formation.stagiaires.entity.Stagiaire;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class StagiaireRepositoryTest {

    @Autowired
    private StagiaireRepository repository;

    @Autowired
    private FormationRepository formationRepository;

    private Formation formation;

    @BeforeEach
    void initialiserDonnees() {
        repository.deleteAll();
        formationRepository.deleteAll();

        formation = new Formation();
        formation.setCode("JAVA");
        formation.setTitre("Formation Java");
        formation.setDateDebut(LocalDate.of(2026, 1, 1));
        formation.setDateFin(LocalDate.of(2026, 6, 30));

        formation = formationRepository.save(formation);

        Stagiaire stagiaire1 = creerStagiaire(
                "Ouattara", "Aboubacar",
                "aboubacar@test.com", true
        );

        Stagiaire stagiaire2 = creerStagiaire(
                "Kouassi", "Jean",
                "jean@test.com", true
        );

        Stagiaire stagiaire3 = creerStagiaire(
                "Ouattara", "Aminata",
                "aminata@test.com", false
        );

        repository.save(stagiaire1);
        repository.save(stagiaire2);
        repository.save(stagiaire3);
    }

    private Stagiaire creerStagiaire(
            String nom,
            String prenom,
            String email,
            boolean actif
    ) {
        Stagiaire stagiaire = new Stagiaire();

        stagiaire.setNom(nom);
        stagiaire.setPrenom(prenom);
        stagiaire.setEmail(email);
        stagiaire.setDateNaissance(LocalDate.of(2000, 5, 15));
        stagiaire.setMoyenne(0.0);
        stagiaire.setActif(actif);
        stagiaire.setFormation(formation);

        return stagiaire;
    }

    @Test
    void rechercherStagiairesActifs() {
        Page<Stagiaire> resultat =
                repository.findByActif(true, PageRequest.of(0, 10));

        assertEquals(2, resultat.getTotalElements());
        assertTrue(resultat.getContent()
                .stream()
                .allMatch(Stagiaire::isActif));
    }

    @Test
    void rechercherParNomSansTenirCompteDeLaCasse() {
        Page<Stagiaire> resultat =
                repository.rechercherParNomPrenomOuEmail(
                        "ouat", true, PageRequest.of(0, 10)
                );

        assertEquals(1, resultat.getTotalElements());
        assertEquals("Ouattara", resultat.getContent().get(0).getNom());
    }

    @Test
    void rechercherParPrenom() {
        Page<Stagiaire> resultat =
                repository.rechercherParNomPrenomOuEmail(
                        "abou", true, PageRequest.of(0, 10)
                );

        assertEquals(1, resultat.getTotalElements());
        assertEquals("Aboubacar", resultat.getContent().get(0).getPrenom());
    }

    @Test
    void rechercherParEmail() {
        Page<Stagiaire> resultat =
                repository.rechercherParNomPrenomOuEmail(
                        "aboubacar@test.com", true, PageRequest.of(0, 10)
                );

        assertEquals(1, resultat.getTotalElements());
        assertEquals(
                "aboubacar@test.com",
                resultat.getContent().get(0).getEmail()
        );
    }

    @Test
    void verifierExistenceEmailSansTenirCompteDeLaCasse() {
        assertTrue(repository.existsByEmailIgnoreCase(
                "ABOUBACAR@TEST.COM"
        ));

        assertFalse(repository.existsByEmailIgnoreCase(
                "inconnu@test.com"
        ));
    }

    @Test
    void verifierExistenceEmailPourUnAutreStagiaire() {
        Stagiaire stagiaire = repository.findAll().stream()
                .filter(s -> s.getEmail().equals("aboubacar@test.com"))
                .findFirst()
                .orElseThrow();

        assertTrue(repository.existsByEmailIgnoreCaseAndIdNot(
                "jean@test.com",
                stagiaire.getId()
        ));

        assertFalse(repository.existsByEmailIgnoreCaseAndIdNot(
                "aboubacar@test.com",
                stagiaire.getId()
        ));
    }

    @Test
    void rechercherStagiairesParFormation() {
        Page<Stagiaire> resultat =
                repository.findByFormationId(
                        formation.getId(),
                        PageRequest.of(0, 10)
                );

        assertEquals(3, resultat.getTotalElements());
        assertTrue(resultat.getContent()
                .stream()
                .allMatch(s ->
                        s.getFormation().getId().equals(formation.getId())
                ));
    }

    @Test
    void verifierPaginationDesResultats() {
        Page<Stagiaire> premierePage =
                repository.findByActif(true, PageRequest.of(0, 1));

        assertEquals(1, premierePage.getNumberOfElements());
        assertEquals(2, premierePage.getTotalElements());
        assertTrue(premierePage.hasNext());
    }
}
