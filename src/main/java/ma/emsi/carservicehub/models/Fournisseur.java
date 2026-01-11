package ma.emsi.carservicehub.models;

import java.util.ArrayList;
import java.util.List;

public class Fournisseur {

    private int id;
    private String nom;
    private String telephone;
    private String reference;

    // Association : un fournisseur fournit plusieurs pièces
    private List<Piece> pieces = new ArrayList<>();

    public Fournisseur(int id, String nom, String telephone, String reference) {
        this.id = id;
        this.nom = nom;
        this.telephone = telephone;
        this.reference = reference;
    }

    public int getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public String getTelephone() {
        return telephone;
    }

    public String getReference() {
        return reference;
    }

    public List<Piece> getPieces() {
        return pieces;
    }

    // === SETTERS ===
    public void setId(int id) {
        this.id = id;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public void setReference(String reference) {
        this.reference = reference;
    }

    // Méthode métier
    public void ajouterPiece(Piece piece) {
        pieces.add(piece);
    }

    @Override
    public String toString() {
        return nom + " (" + reference + ")";
    }
}
