
package ci.formation.stagiaires.repository;

import ci.formation.stagiaires.entity.Evaluation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EvaluationRepository extends JpaRepository<Evaluation, Long> {

    List<Evaluation> findByStagiaireId(Long stagiaireId);

    List<Evaluation> findByStagiaireIdIn(List<Long> stagiaireIds);
}
