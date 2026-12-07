package champollion;

import java.time.LocalDateTime;

public class Intervention {
    private final UE matiere;
    private final TypeIntervention type;
    private final Salle lieu;
    private final LocalDateTime debut;
    private final int duree; // en heures
    private boolean annulee = false;
    private Enseignant intervenant;

    public Intervention(UE matiere, TypeIntervention type, Salle lieu, LocalDateTime debut, int duree) {
        this.matiere = matiere;
        this.type = type;
        this.lieu = lieu;
        this.debut = debut;
        this.duree = duree;
    }

    public UE getMatiere() { return matiere; }
    public TypeIntervention getType() { return type; }
    public Salle getLieu() { return lieu; }
    public LocalDateTime getDebut() { return debut; }
    public int getDuree() { return duree; }
    public boolean isAnnulee() { return annulee; }
    public void setAnnulee(boolean annulee) { this.annulee = annulee; }
    public Enseignant getIntervenant() { return intervenant; }
    void setIntervenant(Enseignant intervenant) { this.intervenant = intervenant; }
}
