package ma.emsi.carservicehub.dao;

import ma.emsi.carservicehub.models.Vehicule;

import java.util.List;

/**
 * Interface DAO pour la gestion des véhicules.
 */
public interface VehiculeDao {
    /**
     * Charge tous les véhicules depuis le stockage.
     * @return Liste des véhicules
     */
    List<Vehicule> chargerVehicules();

    /**
     * Sauvegarde la liste des véhicules dans le stockage.
     * @param vehicules Liste des véhicules à sauvegarder
     */
    void sauvegarderVehicules(List<Vehicule> vehicules);

    /**
     * Ajoute un véhicule au stockage.
     * @param vehicule Véhicule à ajouter
     */
    void ajouterVehicule(Vehicule vehicule);

    /**
     * Supprime un véhicule par son ID.
     * @param id ID du véhicule à supprimer
     */
    void supprimerVehicule(int id);
}
