package ma.emsi.carservicehub.dao;

import ma.emsi.carservicehub.models.Facture;

import java.util.List;

/**
 * Interface DAO pour la gestion des factures.
 */
public interface FactureDao {
    /**
     * Charge toutes les factures depuis le stockage.
     * @return Liste des factures
     */
    List<Facture> chargerFactures();

    /**
     * Sauvegarde la liste des factures dans le stockage.
     * @param factures Liste des factures à sauvegarder
     */
    void sauvegarderFactures(List<Facture> factures);
}
