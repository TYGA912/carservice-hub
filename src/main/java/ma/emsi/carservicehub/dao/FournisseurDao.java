package ma.emsi.carservicehub.dao;

import ma.emsi.carservicehub.models.Fournisseur;

import java.util.List;

/**
 * Interface DAO pour la gestion des fournisseurs.
 */
public interface FournisseurDao {
    /**
     * Charge tous les fournisseurs depuis le stockage.
     * @return Liste des fournisseurs
     */
    List<Fournisseur> chargerFournisseurs();

    /**
     * Sauvegarde la liste des fournisseurs dans le stockage.
     * @param fournisseurs Liste des fournisseurs à sauvegarder
     */
    void sauvegarderFournisseurs(List<Fournisseur> fournisseurs);
}
