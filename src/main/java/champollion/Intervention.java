package champollion;

import java.util.Date;
import java.util.Objects;

public class Intervention {
    private final Date debut;
    private final int duree;
    private boolean annulee;
    private final int heureDebut;
    private final UE ue;
    private final Salle salle;
    private final TypeIntervention type;
    private Enseignant intervenant;

    public Intervention(Date debut, int heureDebut, int duree, UE ue, Salle salle, TypeIntervention type) {
        this.debut = new Date(Objects.requireNonNull(debut, "La date ne peut pas être null").getTime());
        if (heureDebut < 0 || heureDebut > 23) {
            throw new IllegalArgumentException("L'heure de début doit être comprise entre 0 et 23");
        }
        if (duree <= 0) {
            throw new IllegalArgumentException("La durée doit être strictement positive");
        }
        this.heureDebut = heureDebut;
        this.duree = duree;
        this.ue = Objects.requireNonNull(ue, "L'UE ne peut pas être null");
        this.salle = Objects.requireNonNull(salle, "La salle ne peut pas être null");
        this.type = Objects.requireNonNull(type, "Le type ne peut pas être null");
    }

    public Date getDebut() {
        return new Date(debut.getTime());
    }

    public int getDuree() {
        return duree;
    }

    public boolean isAnnulee() {
        return annulee;
    }

    public void setAnnulee(boolean annulee) {
        this.annulee = annulee;
    }

    public int getHeureDebut() {
        return heureDebut;
    }

    public UE getUE() {
        return ue;
    }

    public Salle getSalle() {
        return salle;
    }

    public TypeIntervention getType() {
        return type;
    }

    public Enseignant getIntervenant() {
        return intervenant;
    }

    void affecteA(Enseignant enseignant) {
        if (intervenant != null && intervenant != enseignant) {
            throw new IllegalArgumentException("L'intervention est déjà affectée à un autre enseignant");
        }
        intervenant = enseignant;
    }
}
