package ma.emsi.carservicehub.models;

import java.time.LocalDateTime;

/**
 * Modèle représentant un rendez-vous.
 */
public class RendezVous {

    private int id;
    private LocalDateTime dateTime;
    private int duration; // en minutes
    private String status; // Planifié, Confirmé, Annulé, Terminé
    private String description;
    
    // Association : un rendez-vous est associé à un véhicule
    private Vehicule vehicule;
    
    // Utilisateur qui a créé le rendez-vous (username)
    private String createdBy;
    
    // Client accessible via le véhicule (vehicule.getClient())

    public RendezVous(int id, LocalDateTime dateTime, int duration, String status, String description, Vehicule vehicule) {
        this.id = id;
        this.dateTime = dateTime;
        this.duration = duration;
        this.status = status;
        this.description = description;
        this.vehicule = vehicule;
    }

    public RendezVous(int id, LocalDateTime dateTime, int duration, String status, String description, Vehicule vehicule, String createdBy) {
        this.id = id;
        this.dateTime = dateTime;
        this.duration = duration;
        this.status = status;
        this.description = description;
        this.vehicule = vehicule;
        this.createdBy = createdBy;
    }

    public int getId() {
        return id;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public int getDuration() {
        return duration;
    }

    public String getStatus() {
        return status;
    }

    public String getDescription() {
        return description;
    }

    public Vehicule getVehicule() {
        return vehicule;
    }

    public Client getClient() {
        return vehicule != null ? vehicule.getClient() : null;
    }

    // === SETTERS ===

    public void setId(int id) {
        this.id = id;
    }

    public void setDateTime(LocalDateTime dateTime) {
        this.dateTime = dateTime;
    }

    public void setDuration(int duration) {
        this.duration = duration;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setVehicule(Vehicule vehicule) {
        this.vehicule = vehicule;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    @Override
    public String toString() {
        return "Rendez-vous #" + id + " - " + (vehicule != null ? vehicule.getMarque() + " " + vehicule.getModele() : "") + " - " + dateTime;
    }
}
