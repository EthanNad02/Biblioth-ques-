package model;

public class Adherent {
    private int id;
    private String nom;
    private String prenom;

    public Adherent(int id, String nom, String prenom) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
    }

    // Getters
    public int getId() { return id; }
    public String getNom() { return nom; }
    public String getPrenom() { return prenom; }


    //Setter
    public void setId(int id){
        this.id = id;
    }

    @Override
    public String toString() {
        return "Adhérent [ID: " + id + ", Nom: " + nom + ", Prénom: " + prenom + "]";
    }
}