package ma.emsi.carservicehub.services;

import ma.emsi.carservicehub.models.RendezVous;

import java.time.LocalDateTime;
import java.util.List;

public interface RendezVousService extends CrudService<RendezVous> {
    /**
     * Liste les rendez-vous à venir (date >= aujourd'hui).
     * @return Liste des rendez-vous à venir
     */
    List<RendezVous> listerRendezVousAVenir();
    
    /**
     * Liste les rendez-vous dans une période donnée.
     * @param debut Date de début
     * @param fin Date de fin
     * @return Liste des rendez-vous dans la période
     */
    List<RendezVous> listerRendezVousParPeriode(LocalDateTime debut, LocalDateTime fin);
}
