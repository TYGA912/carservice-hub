package ma.emsi.carservicehub.services.impl;

import ma.emsi.carservicehub.dao.FactureDao;
import ma.emsi.carservicehub.dao.csv.FactureCsvDao;
import ma.emsi.carservicehub.models.Facture;
import ma.emsi.carservicehub.models.OrdreReparation;
import ma.emsi.carservicehub.exceptions.EntiteNonTrouveeException;
import ma.emsi.carservicehub.services.FactureService;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class FactureServiceImpl implements FactureService {

    private final FactureDao factureDao = new FactureCsvDao();
    private List<Facture> factures = new ArrayList<>();
    private boolean dataLoaded = false;

    private void ensureDataLoaded() {
        if (!dataLoaded) {
            factures = new ArrayList<>(factureDao.chargerFactures());
            dataLoaded = true;
        }
    }

    private void saveData() {
        factureDao.sauvegarderFactures(factures);
    }

    @Override
    public void ajouter(Facture facture) {
        ensureDataLoaded();
        factures.add(facture);
        saveData();
    }

    @Override
    public void modifier(Facture facture) {
        ensureDataLoaded();
        for (int i = 0; i < factures.size(); i++) {
            if (factures.get(i).getId() == facture.getId()) {
                factures.set(i, facture);
                saveData();
                return;
            }
        }
        throw new EntiteNonTrouveeException(
                "Facture avec id " + facture.getId() + " introuvable"
        );
    }

    @Override
    public void supprimer(int id) {
        ensureDataLoaded();
        boolean removed = factures.removeIf(f -> f.getId() == id);
        if (removed) {
            saveData();
        } else {
            throw new EntiteNonTrouveeException("Facture avec id " + id + " introuvable");
        }
    }

    @Override
    public List<Facture> lister() {
        ensureDataLoaded();
        return new ArrayList<>(factures);
    }

    @Override
    public Facture genererFacture(OrdreReparation ordre) {
        ensureDataLoaded();
        int nouvelId = factures.stream().mapToInt(Facture::getId).max().orElse(0) + 1;
        String numeroFacture = Facture.genererNumeroFacture(nouvelId);
        Facture facture = new Facture(
                nouvelId,
                LocalDate.now(),
                ordre.getCoutTotal(),
                false,
                numeroFacture,
                ordre
        );
        ajouter(facture);
        return facture;
    }

    @Override
    public void marquerCommePayee(int id) {
        ensureDataLoaded();
        Facture facture = factures.stream()
                .filter(f -> f.getId() == id)
                .findFirst()
                .orElseThrow(() -> new EntiteNonTrouveeException("Facture avec id " + id + " introuvable"));
        facture.setPaid(true);
        saveData();
    }

    @Override
    public List<Facture> listerFacturesParPeriode(LocalDate debut, LocalDate fin) {
        ensureDataLoaded();
        return factures.stream()
                .filter(f -> !f.getDate().isBefore(debut) && !f.getDate().isAfter(fin))
                .sorted((f1, f2) -> f2.getDate().compareTo(f1.getDate()))
                .collect(Collectors.toList());
    }
}
