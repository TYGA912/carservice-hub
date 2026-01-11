package ma.emsi.carservicehub.services.impl;

import ma.emsi.carservicehub.dao.PieceDao;
import ma.emsi.carservicehub.dao.csv.PieceCsvDao;
import ma.emsi.carservicehub.models.Piece;
import ma.emsi.carservicehub.exceptions.EntiteNonTrouveeException;
import ma.emsi.carservicehub.services.PieceService;

import java.util.ArrayList;
import java.util.List;

public class PieceServiceImpl implements PieceService {

    private final PieceDao pieceDao = new PieceCsvDao();
    private List<Piece> pieces = new ArrayList<>();
    private boolean dataLoaded = false;

    private void ensureDataLoaded() {
        if (!dataLoaded) {
            pieces = new ArrayList<>(pieceDao.chargerPieces());
            dataLoaded = true;
        }
    }

    private void saveData() {
        pieceDao.sauvegarderPieces(pieces);
    }

    @Override
    public void ajouter(Piece piece) {
        ensureDataLoaded();
        pieces.add(piece);
        saveData();
    }

    @Override
    public void modifier(Piece piece) {
        ensureDataLoaded();
        for (int i = 0; i < pieces.size(); i++) {
            if (pieces.get(i).getId() == piece.getId()) {
                pieces.set(i, piece);
                saveData();
                return;
            }
        }
        throw new EntiteNonTrouveeException(
                "Pièce avec id " + piece.getId() + " introuvable"
        );
    }

    @Override
    public void supprimer(int id) {
        ensureDataLoaded();
        boolean removed = pieces.removeIf(p -> p.getId() == id);
        if (removed) {
            saveData();
        } else {
            throw new EntiteNonTrouveeException("Pièce avec id " + id + " introuvable");
        }
    }

    @Override
    public List<Piece> lister() {
        ensureDataLoaded();
        return new ArrayList<>(pieces);
    }
}
