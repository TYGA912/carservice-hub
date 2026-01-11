package ma.emsi.carservicehub.services;

import ma.emsi.carservicehub.models.Mecanicien;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Interface pour les services de statistiques.
 */
public interface StatistiqueService {
    /**
     * Retourne le nombre de réparations dans une période donnée.
     */
    int getNombreReparationsParPeriode(LocalDate debut, LocalDate fin);
    
    /**
     * Retourne le coût total des réparations dans une période donnée.
     */
    double getCoutTotalReparations(LocalDate debut, LocalDate fin);
    
    /**
     * Retourne le classement des mécaniciens par nombre d'interventions.
     */
    List<Map.Entry<Mecanicien, Long>> getClassementMecaniciens();
    
    /**
     * Retourne le nombre de réparations par état.
     */
    Map<String, Long> getReparationsParEtat();
    
    /**
     * Retourne les revenus (factures payées) dans une période donnée.
     */
    double getRevenusParPeriode(LocalDate debut, LocalDate fin);
}
