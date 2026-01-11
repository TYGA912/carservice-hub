package ma.emsi.carservicehub.dao;

import ma.emsi.carservicehub.models.RendezVous;

import java.util.List;

/**
 * Interface DAO pour la gestion des rendez-vous.
 */
public interface RendezVousDao {
    /**
     * Charge tous les rendez-vous depuis le stockage.
     * @return Liste des rendez-vous
     */
    List<RendezVous> chargerRendezVous();

    /**
     * Sauvegarde la liste des rendez-vous dans le stockage.
     * @param rendezVous Liste des rendez-vous à sauvegarder
     */
    void sauvegarderRendezVous(List<RendezVous> rendezVous);
}
