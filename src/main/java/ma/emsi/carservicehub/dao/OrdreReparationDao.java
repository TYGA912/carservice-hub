package ma.emsi.carservicehub.dao;

import ma.emsi.carservicehub.models.OrdreReparation;

import java.util.List;

/**
 * Interface DAO pour la gestion des ordres de réparation.
 */
public interface OrdreReparationDao {
    /**
     * Charge tous les ordres depuis le stockage.
     * @return Liste des ordres de réparation
     */
    List<OrdreReparation> chargerOrdres();

    /**
     * Sauvegarde la liste des ordres dans le stockage.
     * @param ordres Liste des ordres à sauvegarder
     */
    void sauvegarderOrdres(List<OrdreReparation> ordres);
}
