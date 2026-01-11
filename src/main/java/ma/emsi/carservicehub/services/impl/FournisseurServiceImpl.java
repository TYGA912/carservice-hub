package ma.emsi.carservicehub.services.impl;

import ma.emsi.carservicehub.dao.FournisseurDao;
import ma.emsi.carservicehub.dao.csv.FournisseurCsvDao;
import ma.emsi.carservicehub.models.Fournisseur;
import ma.emsi.carservicehub.exceptions.EntiteNonTrouveeException;
import ma.emsi.carservicehub.services.FournisseurService;

import java.util.ArrayList;
import java.util.List;

public class FournisseurServiceImpl implements FournisseurService {

    private final FournisseurDao fournisseurDao = new FournisseurCsvDao();
    private List<Fournisseur> fournisseurs = new ArrayList<>();
    private boolean dataLoaded = false;

    private void ensureDataLoaded() {
        if (!dataLoaded) {
            fournisseurs = new ArrayList<>(fournisseurDao.chargerFournisseurs());
            dataLoaded = true;
        }
    }

    private void saveData() {
        fournisseurDao.sauvegarderFournisseurs(fournisseurs);
    }

    @Override
    public void ajouter(Fournisseur fournisseur) {
        ensureDataLoaded();
        fournisseurs.add(fournisseur);
        saveData();
    }

    @Override
    public void modifier(Fournisseur fournisseur) {
        ensureDataLoaded();
        for (int i = 0; i < fournisseurs.size(); i++) {
            if (fournisseurs.get(i).getId() == fournisseur.getId()) {
                fournisseurs.set(i, fournisseur);
                saveData();
                return;
            }
        }
        throw new EntiteNonTrouveeException(
                "Fournisseur avec id " + fournisseur.getId() + " introuvable"
        );
    }

    @Override
    public void supprimer(int id) {
        ensureDataLoaded();
        boolean removed = fournisseurs.removeIf(f -> f.getId() == id);
        if (removed) {
            saveData();
        } else {
            throw new EntiteNonTrouveeException("Fournisseur avec id " + id + " introuvable");
        }
    }

    @Override
    public List<Fournisseur> lister() {
        ensureDataLoaded();
        return new ArrayList<>(fournisseurs);
    }
}
