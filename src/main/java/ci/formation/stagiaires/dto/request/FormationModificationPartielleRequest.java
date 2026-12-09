
package ci.formation.stagiaires.dto.request;

import ci.formation.stagiaires.config.LocalDateDeserializer;
import tools.jackson.databind.annotation.JsonDeserialize;

import java.time.LocalDate;

public class FormationModificationPartielleRequest {

    private String code;
    private String titre;

    @JsonDeserialize(using = LocalDateDeserializer.class)
    private LocalDate dateDebut;

    @JsonDeserialize(using = LocalDateDeserializer.class)
    private LocalDate dateFin;

    private boolean codeFourni;
    private boolean titreFourni;
    private boolean dateDebutFournie;
    private boolean dateFinFournie;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
        this.codeFourni = true;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
        this.titreFourni = true;
    }

    public LocalDate getDateDebut() {
        return dateDebut;
    }

    public void setDateDebut(LocalDate dateDebut) {
        this.dateDebut = dateDebut;
        this.dateDebutFournie = true;
    }

    public LocalDate getDateFin() {
        return dateFin;
    }

    public void setDateFin(LocalDate dateFin) {
        this.dateFin = dateFin;
        this.dateFinFournie = true;
    }

    public boolean isCodeFourni() {
        return codeFourni;
    }

    public boolean isTitreFourni() {
        return titreFourni;
    }

    public boolean isDateDebutFournie() {
        return dateDebutFournie;
    }

    public boolean isDateFinFournie() {
        return dateFinFournie;
    }

    public boolean estVide() {
        return !codeFourni && !titreFourni
                && !dateDebutFournie && !dateFinFournie;
    }
}
