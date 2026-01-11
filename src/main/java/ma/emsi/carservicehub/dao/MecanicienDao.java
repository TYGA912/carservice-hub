package ma.emsi.carservicehub.dao;

import ma.emsi.carservicehub.models.Mecanicien;

import java.util.List;

/**
 * Interface DAO pour la gestion des mécaniciens.
 */
public interface MecanicienDao {
    /**
     * Charge tous les mécaniciens depuis le stockage.
     * @return Liste des mécaniciens
     */
    List<Mecanicien> chargerMecaniciens();

    /**
     * Sauvegarde la liste des mécaniciens dans le stockage.
     * @param mecaniciens Liste des mécaniciens à sauvegarder
     */
    void sauvegarderMecaniciens(List<Mecanicien> mecaniciens);
}
