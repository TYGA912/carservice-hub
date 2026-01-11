package ma.emsi.carservicehub.services.impl;

import ma.emsi.carservicehub.dao.RendezVousDao;
import ma.emsi.carservicehub.dao.csv.RendezVousCsvDao;
import ma.emsi.carservicehub.models.RendezVous;
import ma.emsi.carservicehub.exceptions.EntiteNonTrouveeException;
import ma.emsi.carservicehub.services.RendezVousService;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class RendezVousServiceImpl implements RendezVousService {

    private final RendezVousDao rendezVousDao = new RendezVousCsvDao();
    private List<RendezVous> rendezVous = new ArrayList<>();
    private boolean dataLoaded = false;

    private void ensureDataLoaded() {
        if (!dataLoaded) {
            rendezVous = new ArrayList<>(rendezVousDao.chargerRendezVous());
            dataLoaded = true;
        }
    }

    private void saveData() {
        rendezVousDao.sauvegarderRendezVous(rendezVous);
    }

    @Override
    public void ajouter(RendezVous rdv) {
        ensureDataLoaded();
        rendezVous.add(rdv);
        saveData();
    }

    @Override
    public void modifier(RendezVous rdv) {
        ensureDataLoaded();
        for (int i = 0; i < rendezVous.size(); i++) {
            if (rendezVous.get(i).getId() == rdv.getId()) {
                rendezVous.set(i, rdv);
                saveData();
                return;
            }
        }
        throw new EntiteNonTrouveeException(
                "Rendez-vous avec id " + rdv.getId() + " introuvable"
        );
    }

    @Override
    public void supprimer(int id) {
        ensureDataLoaded();
        boolean removed = rendezVous.removeIf(r -> r.getId() == id);
        if (removed) {
            saveData();
        } else {
            throw new EntiteNonTrouveeException("Rendez-vous avec id " + id + " introuvable");
        }
    }

    @Override
    public List<RendezVous> lister() {
        ensureDataLoaded();
        return new ArrayList<>(rendezVous);
    }

    @Override
    public List<RendezVous> listerRendezVousAVenir() {
        ensureDataLoaded();
        LocalDateTime maintenant = LocalDateTime.now();
        return rendezVous.stream()
                .filter(r -> r.getDateTime().isAfter(maintenant) || r.getDateTime().isEqual(maintenant))
                .sorted((r1, r2) -> r1.getDateTime().compareTo(r2.getDateTime()))
                .collect(Collectors.toList());
    }

    @Override
    public List<RendezVous> listerRendezVousParPeriode(LocalDateTime debut, LocalDateTime fin) {
        ensureDataLoaded();
        return rendezVous.stream()
                .filter(r -> !r.getDateTime().isBefore(debut) && !r.getDateTime().isAfter(fin))
                .sorted((r1, r2) -> r1.getDateTime().compareTo(r2.getDateTime()))
                .collect(Collectors.toList());
    }
}
