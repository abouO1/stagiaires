
package ci.formation.stagiaires.dto.response;

public record EvaluationResponse(
        Long id,
        String matiere,
        double note,
        Long stagiaireId
) {
}
