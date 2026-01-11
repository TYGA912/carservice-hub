package ma.emsi.carservicehub.services.impl;

import ma.emsi.carservicehub.dao.VehiculeDao;
import ma.emsi.carservicehub.dao.csv.VehiculeCsvDao;
import ma.emsi.carservicehub.models.Vehicule;
import ma.emsi.carservicehub.exceptions.EntiteNonTrouveeException;
import ma.emsi.carservicehub.services.VehiculeService;

import java.util.ArrayList;
import java.util.List;

public class VehiculeServiceImpl implements VehiculeService {

    private final VehiculeDao vehiculeDao = new VehiculeCsvDao();
    private List<Vehicule> vehicules = new ArrayList<>();
    private boolean dataLoaded = false;

    /**
     * Charge les données depuis le DAO si pas déjà chargées
     */
    private void ensureDataLoaded() {
        if (!dataLoaded) {
            vehicules = new ArrayList<>(vehiculeDao.chargerVehicules());
            dataLoaded = true;
        }
    }

    /**
     * Sauvegarde les données dans le DAO
     */
    private void saveData() {
        vehiculeDao.sauvegarderVehicules(vehicules);
    }

    @Override
    public void ajouter(Vehicule vehicule) {
        ensureDataLoaded();
        vehicules.add(vehicule);
        saveData();
    }

    @Override
    public void modifier(Vehicule vehicule) {
        ensureDataLoaded();
        for (int i = 0; i < vehicules.size(); i++) {
            if (vehicules.get(i).getId() == vehicule.getId()) {
                vehicules.set(i, vehicule);
                saveData();
                return;
            }
        }
        throw new EntiteNonTrouveeException(
                "Véhicule avec id " + vehicule.getId() + " introuvable"
        );
    }

    @Override
    public void supprimer(int id) {
        ensureDataLoaded();
        boolean removed = vehicules.removeIf(v -> v.getId() == id);
        if (removed) {
            saveData();
        } else {
            throw new EntiteNonTrouveeException("Véhicule avec id " + id + " introuvable");
        }
    }

    @Override
    public List<Vehicule> lister() {
        ensureDataLoaded();
        return new ArrayList<>(vehicules);
    }
}
