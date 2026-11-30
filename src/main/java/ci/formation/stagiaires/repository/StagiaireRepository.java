package ci.formation.stagiaires.repository;

import ci.formation.stagiaires.entity.Stagiaire;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StagiaireRepository extends JpaRepository<Stagiaire, Long> {

    Page<Stagiaire> findByActif(boolean actif, Pageable pageable);

    Page<Stagiaire> findByNomContainingIgnoreCaseAndActif(
            String recherche,
            boolean actif,
            Pageable pageable
    );

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

}
