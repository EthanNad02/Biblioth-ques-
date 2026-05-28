package controller;

import view.LivreView;
import model.Adherent;
import model.AdherentDAO;
import model.Emprunt;
import model.EmpruntDAO;
import model.Livre;
import model.LivreDAO;
import javax.swing.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class LivreController {
    private LivreView view;
    private LivreDAO livreDAO;
    private EmpruntDAO empruntDAO;

   /*  public LivreController(LivreView view) throws SQLException {
        if (view == null) {
            throw new IllegalArgumentException("La vue ne peut pas être null");
        }
        this.view = view;
        this.livreDAO = new LivreDAO();
    }*/

    public void afficherLivres() {
        try {
            List<Livre> livres = livreDAO.getAllLivres();
            view.afficherLivres(livres);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(view,
                "Erreur lors de la récupération des livres: " + e.getMessage(),
                "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void ajouterLivre(String titre, String auteur, String isbn, String categorie) {
        try {
            Livre nouveauLivre = new Livre(0, titre, auteur, isbn, true, categorie);
            livreDAO.addLivre(nouveauLivre);
            JOptionPane.showMessageDialog(view, "Livre ajouté avec succès!", "Succès", JOptionPane.INFORMATION_MESSAGE);
            afficherLivres();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(view, "Erreur lors de l'ajout du livre: " + e.getMessage(),
                "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void modifierLivre(int id, String titre, String auteur, String isbn, boolean disponible, String categorie) {
        try {
            Livre livre = new Livre(id, titre, auteur, isbn, disponible, categorie);
            livreDAO.updateLivre(livre);
            JOptionPane.showMessageDialog(view, "Livre modifié avec succès!", "Succès", JOptionPane.INFORMATION_MESSAGE);
            afficherLivres();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(view, "Erreur lors de la modification du livre: " + e.getMessage(),
                "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void supprimerLivre(int id) {
        try {
            if (livreDAO.isLivreEmprunte(id)) {
                JOptionPane.showMessageDialog(view, "Impossible de supprimer: ce livre est actuellement emprunté!",
                    "Erreur", JOptionPane.ERROR_MESSAGE);
                return;
            }
            livreDAO.deleteLivre(id);
            JOptionPane.showMessageDialog(view, "Livre supprimé avec succès!", "Succès", JOptionPane.INFORMATION_MESSAGE);
            afficherLivres();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(view, "Erreur lors de la suppression du livre: " + e.getMessage(),
                "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    public Livre getLivreById(int id) {
        try {
            return livreDAO.getLivreById(id);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(view, "Erreur lors de la récupération du livre: " + e.getMessage(),
                "Erreur", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }

    public LivreController(LivreView view) throws SQLException {
    if (view == null) {
        throw new IllegalArgumentException("La vue ne peut pas être null");
    }
    this.view = view;
    this.livreDAO = new LivreDAO();
    this.empruntDAO = new EmpruntDAO();
}

// Méthode pour emprunter un livre
public void emprunterLivre(int livreId, int adherentId) {
    try {
        Livre livre = livreDAO.getLivreById(livreId);
        if (livre == null) {
            JOptionPane.showMessageDialog(view, "Livre non trouvé!", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!livre.isDisponible()) {
            JOptionPane.showMessageDialog(view, "Ce livre n'est pas disponible!", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }

        AdherentDAO adherentDAO = new AdherentDAO();
        Adherent adherent = adherentDAO.getAdherentById(adherentId);
        if (adherent == null) {
            JOptionPane.showMessageDialog(view, "Adhérent non trouvé!", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Créer un nouvel emprunt
        Emprunt emprunt = new Emprunt(
            livre,
            adherent,
            LocalDate.now(),
            LocalDate.now().plusDays(14) // Date de retour prévue dans 14 jours
        );

        // Ajouter l'emprunt à la base de données
        EmpruntDAO empruntDAO = new EmpruntDAO();
        int empruntId = empruntDAO.ajouterEmprunt(emprunt);
        emprunt.setId(empruntId); // Mettre à jour l'ID de l'emprunt

        // Mettre à jour la disponibilité du livre
        livre.setDisponible(false);
        livreDAO.updateLivre(livre);

        JOptionPane.showMessageDialog(view, "Livre emprunté avec succès!", "Succès", JOptionPane.INFORMATION_MESSAGE);
        afficherLivres();
    } catch (SQLException e) {
        JOptionPane.showMessageDialog(view, "Erreur lors de l'emprunt: " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
    }
}

// Méthode pour retourner un livre
public void retournerLivre(int livreId) {
    try {
        EmpruntDAO empruntDAO = new EmpruntDAO();
        Emprunt emprunt = empruntDAO.getEmpruntEnCours(livreId);
        if (emprunt == null) {
            JOptionPane.showMessageDialog(view, "Aucun emprunt en cours pour ce livre!", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }

        empruntDAO.retournerEmprunt(emprunt.getId());

        // Mettre à jour la disponibilité du livre
        Livre livre = livreDAO.getLivreById(livreId);
        livre.setDisponible(true);
        livreDAO.updateLivre(livre);

        JOptionPane.showMessageDialog(view, "Livre retourné avec succès!", "Succès", JOptionPane.INFORMATION_MESSAGE);
        afficherLivres();
    } catch (SQLException e) {
        JOptionPane.showMessageDialog(view, "Erreur lors du retour: " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
    }
}

// Méthode pour afficher les emprunts en cours
public void afficherEmpruntsEnCours() {
    try {
        EmpruntDAO empruntDAO = new EmpruntDAO();
        LivreDAO livreDAO = new LivreDAO();
        List<Livre> livres = livreDAO.getAllLivres();
        List<Livre> livresEmpruntes = new ArrayList<>();

        for (Livre livre : livres) {
            if (!livre.isDisponible()) {
                livresEmpruntes.add(livre);
            }
        }

        if (livresEmpruntes.isEmpty()) {
            JOptionPane.showMessageDialog(view, "Aucun livre emprunté actuellement.", "Information", JOptionPane.INFORMATION_MESSAGE);
        } else {
            StringBuilder message = new StringBuilder("Livres actuellement empruntés:\n\n");
            for (Livre livre : livresEmpruntes) {
                Emprunt emprunt = empruntDAO.getEmpruntEnCours(livre.getId());
                message.append("Titre: ").append(livre.getTitre())
                       .append("\nEmprunté par: ").append(emprunt.getAdherent().getPrenom()).append(" ").append(emprunt.getAdherent().getNom())
                       .append("\nDate d'emprunt: ").append(emprunt.getDateEmprunt())
                       .append("\nDate de retour prévue: ").append(emprunt.getDateRetourPrevue())
                       .append("\n\n");
            }
            JOptionPane.showMessageDialog(view, message.toString(), "Livres empruntés", JOptionPane.INFORMATION_MESSAGE);
        }
    } catch (SQLException e) {
        JOptionPane.showMessageDialog(view, "Erreur lors de la récupération des emprunts: " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
    }
}

}
