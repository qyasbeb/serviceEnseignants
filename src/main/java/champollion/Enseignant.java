package champollion;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Un enseignant est caractérisé par les informations suivantes : son nom, son adresse email, et son service prévu,
 * et son emploi du temps.
 */
public class Enseignant extends Personne {

    private static final int SEUIL_SOUS_SERVICE = 192;

    private final Map<UE, ServicePrevu> services = new HashMap<>();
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
        double total = services.values().stream()
                .mapToDouble(ServicePrevu::heuresEquivalentTD)
                .sum();
        return (int) Math.round(total);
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
        ServicePrevu service = services.get(ue);
        return service == null ? 0 : (int) Math.round(service.heuresEquivalentTD());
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
        services.computeIfAbsent(ue, k -> new ServicePrevu()).ajoute(volumeCM, volumeTD, volumeTP);
    }

    /**
     * Un enseignant est en sous-service si son nombre d'heures prévues est inférieur à 192.
     *
     * @return true si l'enseignant est en sous-service
     */
    public boolean enSousService() {
        return heuresPrevues() < SEUIL_SOUS_SERVICE;
    }

    /**
     * Ajoute une intervention planifiée pour cet enseignant.
     *
     * @param inter l'intervention à ajouter
     * @throws IllegalArgumentException si l'intervention dépasse le service prévu pour cette UE et ce type
     */
    public void ajouteIntervention(Intervention inter) {
        int reste = resteAPlanifier(inter.getMatiere(), inter.getType());
        if (inter.getDuree() > reste) {
            throw new IllegalArgumentException("Le service prévu est dépassé pour " + inter.getType()
                    + " en " + inter.getMatiere().getIntitule()
                    + " : reste " + reste + "h, intervention de " + inter.getDuree() + "h");
        }
        inter.setIntervenant(this);
        interventions.add(inter);
    }

    /**
     * Différence entre le volume prévu et le volume planifié (interventions non annulées).
     *
     * @param ue l'UE concernée
     * @param type le type d'intervention concerné
     * @return le nombre d'heures restant à planifier
     */
    public int resteAPlanifier(UE ue, TypeIntervention type) {
        ServicePrevu service = services.get(ue);
        int prevu = service == null ? 0 : service.getVolume(type);
        int planifie = interventions.stream()
                .filter(i -> !i.isAnnulee() && i.getMatiere().equals(ue) && i.getType() == type)
                .mapToInt(Intervention::getDuree)
                .sum();
        return prevu - planifie;
    }

}
