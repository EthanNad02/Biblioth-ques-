package model;

import java.time.LocalDate;

public class Emprunt {
    private int id;
    private Livre livre;
    private Adherent adherent;
    private LocalDate dateEmprunt;
    private LocalDate dateRetourPrevue;
    private LocalDate dateRetourReelle;

    // Constructeur complet
    public Emprunt(int id, Livre livre, Adherent adherent, LocalDate dateEmprunt, LocalDate dateRetourPrevue) {
        this.id = id;
        this.livre = livre;
        this.adherent = adherent;
        this.dateEmprunt = dateEmprunt;
        this.dateRetourPrevue = dateRetourPrevue;
    }

    // Constructeur pour les nouveaux emprunts (sans ID)
    public Emprunt(Livre livre, Adherent adherent, LocalDate dateEmprunt, LocalDate dateRetourPrevue) {
        this(0, livre, adherent, dateEmprunt, dateRetourPrevue);
    }

    // Getters et setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public Livre getLivre() { return livre; }
    public Adherent getAdherent() { return adherent; }
    public LocalDate getDateEmprunt() { return dateEmprunt; }
    public LocalDate getDateRetourPrevue() { return dateRetourPrevue; }
    public LocalDate getDateRetourReelle() { return dateRetourReelle; }
    public void setDateRetourReelle(LocalDate dateRetourReelle) { this.dateRetourReelle = dateRetourReelle; }
}
