package ma.emsi.carservicehub.services.impl;

import ma.emsi.carservicehub.models.Facture;
import ma.emsi.carservicehub.models.Mecanicien;
import ma.emsi.carservicehub.models.OrdreReparation;
import ma.emsi.carservicehub.services.FactureService;
import ma.emsi.carservicehub.services.OrdreReparationService;
import ma.emsi.carservicehub.services.StatistiqueService;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class StatistiqueServiceImpl implements StatistiqueService {

    // Create fresh service instances for each calculation to ensure we get the latest data
    // This bypasses the caching mechanism in the services
    private OrdreReparationService getOrdreService() {
        return new OrdreReparationServiceImpl();
    }
    
    private FactureService getFactureService() {
        return new FactureServiceImpl();
    }

    @Override
    public int getNombreReparationsParPeriode(LocalDate debut, LocalDate fin) {
        // Create fresh service instance to get latest data from CSV
        OrdreReparationService service = getOrdreService();
        List<OrdreReparation> ordres = service.lister();
        // Pour simplifier, on compte tous les ordres (on pourrait ajouter une date dans OrdreReparation)
        return ordres.size();
    }

    @Override
    public double getCoutTotalReparations(LocalDate debut, LocalDate fin) {
        // Create fresh service instance to get latest data from CSV
        OrdreReparationService service = getOrdreService();
        List<OrdreReparation> ordres = service.lister();
        return ordres.stream()
                .mapToDouble(OrdreReparation::getCoutTotal)
                .sum();
    }

    @Override
    public List<Map.Entry<Mecanicien, Long>> getClassementMecaniciens() {
        // Create fresh service instance to get latest data from CSV
        OrdreReparationService service = getOrdreService();
        List<OrdreReparation> ordres = service.lister();
        Map<Mecanicien, Long> classement = ordres.stream()
                .filter(o -> o.getMecanicien() != null)
                .collect(Collectors.groupingBy(
                        OrdreReparation::getMecanicien,
                        Collectors.counting()
                ));
        
        return classement.entrySet().stream()
                .sorted(Map.Entry.<Mecanicien, Long>comparingByValue().reversed())
                .collect(Collectors.toList());
    }

    @Override
    public Map<String, Long> getReparationsParEtat() {
        // Create fresh service instance to get latest data from CSV
        OrdreReparationService service = getOrdreService();
        List<OrdreReparation> ordres = service.lister();
        return ordres.stream()
                .collect(Collectors.groupingBy(
                        OrdreReparation::getEtat,
                        Collectors.counting()
                ));
    }

    @Override
    public double getRevenusParPeriode(LocalDate debut, LocalDate fin) {
        // Create fresh service instance to get latest data from CSV
        FactureService service = getFactureService();
        List<Facture> factures = service.lister();
        return factures.stream()
                .filter(f -> f.isPaid() && 
                        !f.getDate().isBefore(debut) && 
                        !f.getDate().isAfter(fin))
                .mapToDouble(Facture::getAmount)
                .sum();
    }
}
