package ma.emsi.carservicehub.services;

import java.util.List;

public interface CrudService<T> {

    void ajouter(T objet);

    void modifier(T objet);

    void supprimer(int id);

    List<T> lister();
}
