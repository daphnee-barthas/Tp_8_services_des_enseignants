package champollion;

import java.util.Objects;

public class ServicePrevu {
    private final UE ue;
    private int volumeCM;
    private int volumeTD;
    private int volumeTP;

    public ServicePrevu(UE ue, int volumeCM, int volumeTD, int volumeTP) {
        this.ue = Objects.requireNonNull(ue, "L'UE ne peut pas être null");
        verifierVolumes(volumeCM, volumeTD, volumeTP);
        this.volumeCM = volumeCM;
        this.volumeTD = volumeTD;
        this.volumeTP = volumeTP;
    }

    public UE getUE() {
        return ue;
    }

    public int getVolumeCM() {
        return volumeCM;
    }

    public int getVolumeTD() {
        return volumeTD;
    }

    public int getVolumeTP() {
        return volumeTP;
    }

    void ajouteVolumes(int volumeCM, int volumeTD, int volumeTP) {
        verifierVolumes(volumeCM, volumeTD, volumeTP);
        this.volumeCM = Math.addExact(this.volumeCM, volumeCM);
        this.volumeTD = Math.addExact(this.volumeTD, volumeTD);
        this.volumeTP = Math.addExact(this.volumeTP, volumeTP);
    }

    int volumePour(TypeIntervention type) {
        return switch (type) {
            case CM -> volumeCM;
            case TD -> volumeTD;
            case TP -> volumeTP;
        };
    }

    private static void verifierVolumes(int volumeCM, int volumeTD, int volumeTP) {
        if (volumeCM < 0 || volumeTD < 0 || volumeTP < 0) {
            throw new IllegalArgumentException("Les volumes horaires doivent être positifs ou nuls");
        }
    }
}
