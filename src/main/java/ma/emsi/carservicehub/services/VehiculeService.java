package ma.emsi.carservicehub.services;

import ma.emsi.carservicehub.models.Vehicule;

import java.util.ArrayList;
import java.util.List;
import ma.emsi.carservicehub.exceptions.EntiteNonTrouveeException;


public class VehiculeService implements CrudService<Vehicule> {

    private List<Vehicule> vehicules = new ArrayList<>();

    @Override
    public void ajouter(Vehicule vehicule) {
        vehicules.add(vehicule);
    }

    @Override
    public void modifier(Vehicule vehicule) {
        for (int i = 0; i < vehicules.size(); i++) {
            if (vehicules.get(i).getId() == vehicule.getId()) {
                vehicules.set(i, vehicule);
                return;
            }
        }
        throw new EntiteNonTrouveeException(
                "Véhicule avec id " + vehicule.getId() + " introuvable"
        );
    }


    @Override
    public void supprimer(int id) {
        vehicules.removeIf(v -> v.getId() == id);
    }

    @Override
    public List<Vehicule> lister() {
        return vehicules;
    }
}
