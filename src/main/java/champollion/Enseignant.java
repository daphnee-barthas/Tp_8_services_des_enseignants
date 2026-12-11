package champollion;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Un enseignant est caractérisé par les informations suivantes : son nom, son adresse email, et son service prévu,
 * et son emploi du temps.
 */
public class Enseignant extends Personne {

    private static final int SERVICE_ANNUEL = 192;
    private final List<ServicePrevu> servicesPrevus = new ArrayList<>();
    private final List<Intervention> interventions = new ArrayList<>();

    public Enseignant(String nom, String email) {
        super(nom, email);
    }

    /**
     * Calcule le nombre total d'heures prévues pour cet enseignant en "heures équivalent TD" Pour le calcul : 1 heure
     * de cours magistral vaut 1,5 h "équivalent TD" 1 heure de TD vaut 1h "équivalent TD" 1 heure de TP vaut 0,75h
     * "équivalent TD"
     *
     * @return le nombre total d'heures "équivalent TD" prévues pour cet enseignant, arrondi à l'entier le plus proche
     *
     */
    public int heuresPrevues() {
        double heuresEquivalentTD = 0;
        for (ServicePrevu service : servicesPrevus) {
            heuresEquivalentTD += heuresEquivalentes(service);
        }
        return (int) Math.round(heuresEquivalentTD);
    }

    /**
     * Calcule le nombre total d'heures prévues pour cet enseignant dans l'UE spécifiée en "heures équivalent TD" Pour
     * le calcul : 1 heure de cours magistral vaut 1,5 h "équivalent TD" 1 heure de TD vaut 1h "équivalent TD" 1 heure
     * de TP vaut 0,75h "équivalent TD"
     *
     * @param ue l'UE concernée
     * @return le nombre total d'heures "équivalent TD" prévues pour cet enseignant, arrondi à l'entier le plus proche
     *
     */
    public int heuresPrevuesPourUE(UE ue) {
        Objects.requireNonNull(ue, "L'UE ne peut pas être null");
        for (ServicePrevu service : servicesPrevus) {
            if (service.getUE() == ue) {
                return (int) Math.round(heuresEquivalentes(service));
            }
        }
        return 0;
    }

    /**
     * Ajoute un enseignement au service prévu pour cet enseignant
     *
     * @param ue l'UE concernée
     * @param volumeCM le volume d'heures de cours magistral
     * @param volumeTD le volume d'heures de TD
     * @param volumeTP le volume d'heures de TP
     */
    public void ajouteEnseignement(UE ue, int volumeCM, int volumeTD, int volumeTP) {
        Objects.requireNonNull(ue, "L'UE ne peut pas être null");
        for (ServicePrevu service : servicesPrevus) {
            if (service.getUE() == ue) {
                service.ajouteVolumes(volumeCM, volumeTD, volumeTP);
                return;
            }
        }
        servicesPrevus.add(new ServicePrevu(ue, volumeCM, volumeTD, volumeTP));
    }

    public boolean enSousService() {
        return heuresPrevues() < SERVICE_ANNUEL;
    }

    public void ajouteIntervention(Intervention intervention) {
        Objects.requireNonNull(intervention, "L'intervention ne peut pas être null");
        if (interventions.contains(intervention)) {
            throw new IllegalArgumentException("Cette intervention est déjà planifiée");
        }
        int heuresRestantes = resteAPlanifier(intervention.getUE(), intervention.getType());
        if (!intervention.isAnnulee() && intervention.getDuree() > heuresRestantes) {
            throw new IllegalArgumentException("Le service prévu pour cette UE et ce type est dépassé");
        }
        intervention.affecteA(this);
        interventions.add(intervention);
    }

    public int resteAPlanifier(UE ue, TypeIntervention type) {
        Objects.requireNonNull(ue, "L'UE ne peut pas être null");
        Objects.requireNonNull(type, "Le type d'intervention ne peut pas être null");

        int heuresPrevues = 0;
        for (ServicePrevu service : servicesPrevus) {
            if (service.getUE() == ue) {
                heuresPrevues = service.volumePour(type);
                break;
            }
        }

        int heuresPlanifiees = 0;
        for (Intervention intervention : interventions) {
            if (intervention.getUE() == ue
                    && intervention.getType() == type
                    && !intervention.isAnnulee()) {
                heuresPlanifiees = Math.addExact(heuresPlanifiees, intervention.getDuree());
            }
        }
        return heuresPrevues - heuresPlanifiees;
    }

    private static double heuresEquivalentes(ServicePrevu service) {
        return service.getVolumeCM() * 1.5
                + service.getVolumeTD()
                + service.getVolumeTP() * 0.75;
    }

}
