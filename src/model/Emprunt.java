package model;

import java.time.LocalDate;

public class Emprunt {
    private int id;
    private Livre livre;
    private Adherent adherent;
    private LocalDate dateEmprunt;
    private LocalDate dateRetourPrevue;

    // Constructeur complet
    public Emprunt(int id, Livre livre, Adherent adherent, LocalDate dateEmprunt, LocalDate dateRetourPrevue) {
        this.id = id;
        this.livre = livre;
        this.adherent = adherent;
        this.dateEmprunt = dateEmprunt;
        this.dateRetourPrevue = dateRetourPrevue;
    }

    // Constructeur sans ID (pour les nouveaux emprunts)
    public Emprunt(Livre livre, Adherent adherent, LocalDate dateEmprunt, LocalDate dateRetourPrevue) {
        this(0, livre, adherent, dateEmprunt, dateRetourPrevue);
    }

    // Getters et Setters
    public int getId() { return id; }
    public Livre getLivre() { return livre; }
    public Adherent getAdherent() { return adherent; }
    public LocalDate getDateEmprunt() { return dateEmprunt; }
    public LocalDate getDateRetourPrevue() { return dateRetourPrevue; }

    public void setId(int id) { this.id = id; }

    @Override
    public String toString() {
        return "Emprunt [ID: " + id + ", Livre: " + livre.getTitre() + ", Adhérent: " + adherent.getNom() + " " + adherent.getPrenom() +
               ", Date d'emprunt: " + dateEmprunt + ", Date de retour prévue: " + dateRetourPrevue + "]";
    }
}