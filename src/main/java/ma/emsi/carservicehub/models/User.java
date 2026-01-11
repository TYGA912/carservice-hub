package ma.emsi.carservicehub.models;

/**
 * Modèle représentant un utilisateur du système.
 */
public class User {

    private int id;
    private String username;
    private String password;
    private String role; // "ADMIN" or "EMPLOYEE"
    private String nom;
    private String prenom;
    private String email;

    public User(int id, String username, String password, String role, String nom, String prenom, String email) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.role = role;
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
    }

    public int getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public String getRole() {
        return role;
    }

    public String getNom() {
        return nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public String getEmail() {
        return email;
    }

    // === SETTERS ===

    public void setId(int id) {
        this.id = id;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    // === BUSINESS METHODS ===

    public boolean isAdmin() {
        return "ADMIN".equalsIgnoreCase(role);
    }

    public boolean isEmployee() {
        return "EMPLOYEE".equalsIgnoreCase(role);
    }

    @Override
    public String toString() {
        return nom + " " + prenom + " (" + username + ") - " + role;
    }
}
