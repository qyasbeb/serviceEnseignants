package champollion;

public class ServicePrevu {
    private int volumeCM;
    private int volumeTD;
    private int volumeTP;

    public void ajoute(int cm, int td, int tp) {
        volumeCM += cm;
        volumeTD += td;
        volumeTP += tp;
    }

    public int getVolumeCM() { return volumeCM; }
    public int getVolumeTD() { return volumeTD; }
    public int getVolumeTP() { return volumeTP; }

    public int getVolume(TypeIntervention type) {
        return switch (type) {
            case CM -> volumeCM;
            case TD -> volumeTD;
            case TP -> volumeTP;
        };
    }

    /** Heures "équivalent TD", non arrondies : CM x 1,5 ; TD x 1 ; TP x 0,75. */
    public double heuresEquivalentTD() {
        return volumeCM * 1.5 + volumeTD + volumeTP * 0.75;
    }
}
