
package ci.formation.stagiaires.dto.request;

public class EvaluationModificationPartielleRequest {

    private String matiere;
    private Double note;
    private Long stagiaireId;

    private boolean matiereFournie;
    private boolean noteFournie;
    private boolean stagiaireIdFourni;

    public String getMatiere() {
        return matiere;
    }

    public void setMatiere(String matiere) {
        this.matiere = matiere;
        this.matiereFournie = true;
    }

    public Double getNote() {
        return note;
    }

    public void setNote(Double note) {
        this.note = note;
        this.noteFournie = true;
    }

    public Long getStagiaireId() {
        return stagiaireId;
    }

    public void setStagiaireId(Long stagiaireId) {
        this.stagiaireId = stagiaireId;
        this.stagiaireIdFourni = true;
    }

    public boolean isMatiereFournie() {
        return matiereFournie;
    }

    public boolean isNoteFournie() {
        return noteFournie;
    }

    public boolean isStagiaireIdFourni() {
        return stagiaireIdFourni;
    }

    public boolean estVide() {
        return !matiereFournie
                && !noteFournie
                && !stagiaireIdFourni;
    }
}
