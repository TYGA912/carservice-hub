package ma.emsi.carservicehub.services.impl;

import ma.emsi.carservicehub.dao.OrdreReparationDao;
import ma.emsi.carservicehub.dao.csv.OrdreReparationCsvDao;
import ma.emsi.carservicehub.models.OrdreReparation;
import ma.emsi.carservicehub.exceptions.EntiteNonTrouveeException;
import ma.emsi.carservicehub.services.OrdreReparationService;

import java.util.ArrayList;
import java.util.List;

public class OrdreReparationServiceImpl implements OrdreReparationService {

    private final OrdreReparationDao ordreDao = new OrdreReparationCsvDao();
    private List<OrdreReparation> ordres = new ArrayList<>();
    private boolean dataLoaded = false;

    private void ensureDataLoaded() {
        if (!dataLoaded) {
            ordres = new ArrayList<>(ordreDao.chargerOrdres());
            dataLoaded = true;
        }
    }

    private void saveData() {
        ordreDao.sauvegarderOrdres(ordres);
    }

    @Override
    public void ajouter(OrdreReparation ordre) {
        ensureDataLoaded();
        ordres.add(ordre);
        saveData();
    }

    @Override
    public void modifier(OrdreReparation ordre) {
        ensureDataLoaded();
        for (int i = 0; i < ordres.size(); i++) {
            if (ordres.get(i).getId() == ordre.getId()) {
                ordres.set(i, ordre);
                saveData();
                return;
            }
        }
        throw new EntiteNonTrouveeException(
                "Ordre avec id " + ordre.getId() + " introuvable"
        );
    }

    @Override
    public void supprimer(int id) {
        ensureDataLoaded();
        boolean removed = ordres.removeIf(o -> o.getId() == id);
        if (removed) {
            saveData();
        } else {
            throw new EntiteNonTrouveeException("Ordre avec id " + id + " introuvable");
        }
    }

    @Override
    public List<OrdreReparation> lister() {
        ensureDataLoaded();
        return new ArrayList<>(ordres);
    }
}
