
package ci.formation.stagiaires.repository;

import ci.formation.stagiaires.entity.Formation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FormationRepository extends JpaRepository<Formation, Long> {

    boolean existsByCodeIgnoreCase(String code);

    boolean existsByTitreIgnoreCase(String titre);

    boolean existsByCodeIgnoreCaseAndIdNot(String code, Long id);

    boolean existsByTitreIgnoreCaseAndIdNot(String titre, Long id);


}
