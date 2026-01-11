package ma.emsi.carservicehub.services.impl;

import ma.emsi.carservicehub.dao.MecanicienDao;
import ma.emsi.carservicehub.dao.csv.MecanicienCsvDao;
import ma.emsi.carservicehub.models.Mecanicien;
import ma.emsi.carservicehub.exceptions.EntiteNonTrouveeException;
import ma.emsi.carservicehub.services.MecanicienService;

import java.util.ArrayList;
import java.util.List;

public class MecanicienServiceImpl implements MecanicienService {

    private final MecanicienDao mecanicienDao = new MecanicienCsvDao();
    private List<Mecanicien> mecaniciens = new ArrayList<>();
    private boolean dataLoaded = false;

    private void ensureDataLoaded() {
        if (!dataLoaded) {
            mecaniciens = new ArrayList<>(mecanicienDao.chargerMecaniciens());
            dataLoaded = true;
        }
    }

    private void saveData() {
        mecanicienDao.sauvegarderMecaniciens(mecaniciens);
    }

    @Override
    public void ajouter(Mecanicien mecanicien) {
        ensureDataLoaded();
        mecaniciens.add(mecanicien);
        saveData();
    }

    @Override
    public void modifier(Mecanicien mecanicien) {
        ensureDataLoaded();
        for (int i = 0; i < mecaniciens.size(); i++) {
            if (mecaniciens.get(i).getId() == mecanicien.getId()) {
                mecaniciens.set(i, mecanicien);
                saveData();
                return;
            }
        }
        throw new EntiteNonTrouveeException(
                "Mécanicien avec id " + mecanicien.getId() + " introuvable"
        );
    }

    @Override
    public void supprimer(int id) {
        ensureDataLoaded();
        boolean removed = mecaniciens.removeIf(m -> m.getId() == id);
        if (removed) {
            saveData();
        } else {
            throw new EntiteNonTrouveeException("Mécanicien avec id " + id + " introuvable");
        }
    }

    @Override
    public List<Mecanicien> lister() {
        ensureDataLoaded();
        return new ArrayList<>(mecaniciens);
    }
}
