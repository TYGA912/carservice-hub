package ma.emsi.carservicehub.services;

import ma.emsi.carservicehub.models.Facture;
import ma.emsi.carservicehub.models.OrdreReparation;

import java.time.LocalDate;
import java.util.List;

public interface FactureService extends CrudService<Facture> {
    /**
     * Génère une facture à partir d'un ordre de réparation.
     * @param ordre Ordre de réparation
     * @return Facture générée
     */
    Facture genererFacture(OrdreReparation ordre);
    
    /**
     * Marque une facture comme payée.
     * @param id ID de la facture
     */
    void marquerCommePayee(int id);
    
    /**
     * Liste les factures dans une période donnée.
     * @param debut Date de début
     * @param fin Date de fin
     * @return Liste des factures
     */
    List<Facture> listerFacturesParPeriode(LocalDate debut, LocalDate fin);
}
