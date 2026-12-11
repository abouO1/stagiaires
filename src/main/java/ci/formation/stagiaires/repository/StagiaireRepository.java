package ci.formation.stagiaires.repository;

import ci.formation.stagiaires.entity.Stagiaire;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.web.bind.annotation.RequestParam;

public interface StagiaireRepository extends JpaRepository<Stagiaire, Long> {

    @EntityGraph(attributePaths = {"formation"})
    Page<Stagiaire> findByActif(boolean actif, Pageable pageable);

    @EntityGraph(attributePaths = {"formation"})
    @Query("""
        SELECT s FROM Stagiaire s
        WHERE s.actif = :actif
        AND (
            LOWER(s.nom) LIKE LOWER(CONCAT('%', :recherche, '%'))
            OR LOWER(s.prenom) LIKE LOWER(CONCAT('%', :recherche, '%'))
            OR LOWER(s.email) LIKE LOWER(CONCAT('%', :recherche, '%'))
        )
        """)
Page<Stagiaire> rechercherParNomPrenomOuEmail(
        @Param("recherche") String recherche,
        @Param("actif") boolean actif,
        Pageable pageable
);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    @EntityGraph(attributePaths = {"formation"})
    Page<Stagiaire> findByFormationId(Long formationId, Pageable pageable);

    boolean existsByFormationId(Long formationId);
}
