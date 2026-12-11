package champollion;

import java.util.Objects;

public class Salle {
    private final String intitule;
    private final int capacite;

    public Salle(String intitule, int capacite) {
        this.intitule = Objects.requireNonNull(intitule, "L'intitulé ne peut pas être null");
        if (capacite < 0) {
            throw new IllegalArgumentException("La capacité doit être positive ou nulle");
        }
        this.capacite = capacite;
    }

    public String getIntitule() {
        return intitule;
    }

    public int getCapacite() {
        return capacite;
    }
}
