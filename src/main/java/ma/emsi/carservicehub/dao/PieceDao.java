package ma.emsi.carservicehub.dao;

import ma.emsi.carservicehub.models.Piece;

import java.util.List;

/**
 * Interface DAO pour la gestion des pièces.
 */
public interface PieceDao {
    /**
     * Charge toutes les pièces depuis le stockage.
     * @return Liste des pièces
     */
    List<Piece> chargerPieces();

    /**
     * Sauvegarde la liste des pièces dans le stockage.
     * @param pieces Liste des pièces à sauvegarder
     */
    void sauvegarderPieces(List<Piece> pieces);
}
