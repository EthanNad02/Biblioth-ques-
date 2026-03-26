package model;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Database {
    private static final String DB_URL = "jdbc:mysql://localhost:8889/bibliotheque";
    private static final String USER = "root"; // Remplace par ton utilisateur MySQL
    private static final String PASS = "root"; // Remplace par ton mot de passe MySQL
    private static Connection connection;

    // Initialisation de la connexion à la base de données
    static {
        try {
            connection = DriverManager.getConnection(DB_URL, USER, PASS);
        } catch (SQLException e) {
            System.err.println("Erreur lors de la connexion à la base de données: " + e.getMessage());
        }
    }

    // Méthodes pour gérer les livres
    public static List<Livre> getLivres() {
    List<Livre> livres = new ArrayList<>();
    try (Statement stmt = connection.createStatement();
         ResultSet rs = stmt.executeQuery("SELECT * FROM Livres")) {
        while (rs.next()) {
            LocalDate dateAjout = rs.getDate("date_ajout") != null ?
                rs.getDate("date_ajout").toLocalDate() : null;
            livres.add(new Livre(
                rs.getInt("id"),
                rs.getString("titre"),
                rs.getString("auteur"),
                rs.getString("isbn"),
                rs.getBoolean("disponible"),
                rs.getString("categorie"),
                dateAjout
            ));
        }
    } catch (SQLException e) {
        System.err.println("Erreur lors de la récupération des livres: " + e.getMessage());
    }
    return livres;
}

    public static Livre getLivreById(int id) {
    try (PreparedStatement stmt = connection.prepareStatement("SELECT * FROM Livres WHERE id = ?")) {
        stmt.setInt(1, id);
        ResultSet rs = stmt.executeQuery();
        if (rs.next()) {
            LocalDate dateAjout = rs.getDate("date_ajout") != null ?
                rs.getDate("date_ajout").toLocalDate() : null;
            return new Livre(
                rs.getInt("id"),
                rs.getString("titre"),
                rs.getString("auteur"),
                rs.getString("isbn"),
                rs.getBoolean("disponible"),
                rs.getString("categorie"),
                dateAjout
            );
        }
    } catch (SQLException e) {
        System.err.println("Erreur lors de la récupération du livre: " + e.getMessage());
    }
    return null;
}

    public static void ajouterLivre(Livre livre) {
    try (PreparedStatement stmt = connection.prepareStatement(
        "INSERT INTO Livres (titre, auteur, isbn, categorie, disponible, date_ajout) VALUES (?, ?, ?, ?, ?, ?)",
        Statement.RETURN_GENERATED_KEYS)) {
        stmt.setString(1, livre.getTitre());
        stmt.setString(2, livre.getAuteur());
        stmt.setString(3, livre.getIsbn());
        stmt.setString(4, livre.getCategorie());
        stmt.setBoolean(5, livre.isDisponible());
        stmt.setDate(6, java.sql.Date.valueOf(livre.getDateAjout()));
        stmt.executeUpdate();

        // Récupération de l'ID généré
        ResultSet rs = stmt.getGeneratedKeys();
        if (rs.next()) {
            livre.setId(rs.getInt(1));
        }
    } catch (SQLException e) {
        System.err.println("Erreur lors de l'ajout du livre: " + e.getMessage());
    }
}

    public static void supprimerLivre(int id) {
        try (PreparedStatement stmt = connection.prepareStatement("DELETE FROM Livres WHERE id = ?")) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Erreur lors de la suppression du livre: " + e.getMessage());
        }
    }

    public static void updateLivre(Livre livre) {
    try (PreparedStatement stmt = connection.prepareStatement(
        "UPDATE Livres SET titre = ?, auteur = ?, isbn = ?, categorie = ?, disponible = ?, date_ajout = ? WHERE id = ?")) {
        stmt.setString(1, livre.getTitre());
        stmt.setString(2, livre.getAuteur());
        stmt.setString(3, livre.getIsbn());
        stmt.setString(4, livre.getCategorie());
        stmt.setBoolean(5, livre.isDisponible());
        stmt.setDate(6, livre.getDateAjout() != null ? java.sql.Date.valueOf(livre.getDateAjout()) : null);
        stmt.setInt(7, livre.getId());
        stmt.executeUpdate();
    } catch (SQLException e) {
        System.err.println("Erreur lors de la mise à jour du livre: " + e.getMessage());
    }
}

    // Méthodes pour gérer les adherents
    public static List<Adherent> getAdherents() {
        List<Adherent> adherents = new ArrayList<>();
        try (Statement stmt = connection.createStatement();
                ResultSet rs = stmt.executeQuery("SELECT * FROM Adherents")) {
            while (rs.next()) {
                adherents.add(new Adherent(
                        rs.getInt("id"),
                        rs.getString("nom"),
                        rs.getString("prenom")));
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la récupération des adherents: " + e.getMessage());
        }
        return adherents;
    }

    public static Adherent getAdherentById(int id) {
        try (PreparedStatement stmt = connection.prepareStatement("SELECT * FROM Adherents WHERE id = ?")) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new Adherent(
                        rs.getInt("id"),
                        rs.getString("nom"),
                        rs.getString("prenom"));
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la récupération de l'adhérent: " + e.getMessage());
        }
        return null;
    }

    // Méthodes pour gérer les emprunts
    public static List<Emprunt> getEmprunts() {
    List<Emprunt> emprunts = new ArrayList<>();
    try (Statement stmt = connection.createStatement();
         ResultSet rs = stmt.executeQuery("SELECT * FROM Emprunts")) {
        while (rs.next()) {
            Livre livre = getLivreById(rs.getInt("livre_id"));
            Adherent adherent = getAdherentById(rs.getInt("adherent_id"));
            LocalDate dateEmprunt = rs.getDate("date_emprunt").toLocalDate();
            LocalDate dateRetourPrevue = rs.getDate("date_retour_prevue").toLocalDate();
            emprunts.add(new Emprunt(
                rs.getInt("id"), // Assure-toi que cette colonne existe dans ta table Emprunts
                livre,
                adherent,
                dateEmprunt,
                dateRetourPrevue
            ));
        }
    } catch (SQLException e) {
        System.err.println("Erreur lors de la récupération des emprunts: " + e.getMessage());
    }
    return emprunts;
}

    public static void ajouterEmprunt(Emprunt emprunt) {
    try (PreparedStatement stmt = connection.prepareStatement(
        "INSERT INTO Emprunts (livre_id, adherent_id, date_emprunt, date_retour_prevue) VALUES (?, ?, ?, ?)",
        Statement.RETURN_GENERATED_KEYS)) {
        stmt.setInt(1, emprunt.getLivre().getId());
        stmt.setInt(2, emprunt.getAdherent().getId());
        stmt.setDate(3, java.sql.Date.valueOf(emprunt.getDateEmprunt()));
        stmt.setDate(4, java.sql.Date.valueOf(emprunt.getDateRetourPrevue()));
        stmt.executeUpdate();

        // Récupération de l'ID généré
        ResultSet rs = stmt.getGeneratedKeys();
        if (rs.next()) {
            emprunt.setId(rs.getInt(1));
        }
    } catch (SQLException e) {
        System.err.println("Erreur lors de l'ajout de l'emprunt: " + e.getMessage());
    }
}

    public static void retournerLivre(int empruntId) {
    try {
        // Récupérer l'emprunt pour obtenir le livre
        Emprunt emprunt = getEmpruntById(empruntId);
        if (emprunt != null) {
            // Mettre à jour la disponibilité du livre
            Livre livre = emprunt.getLivre();
            livre.setDisponible(true);
            updateLivre(livre);

            // Supprimer l'emprunt
            try (PreparedStatement stmt = connection.prepareStatement("DELETE FROM Emprunts WHERE id = ?")) {
                stmt.setInt(1, empruntId);
                stmt.executeUpdate();
            }
        }
    } catch (SQLException e) {
        System.err.println("Erreur lors du retour du livre: " + e.getMessage());
    }
}

    // Fermeture de la connexion
    public static void closeConnection() {
        try {
            if (connection != null) {
                connection.close();
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la fermeture de la connexion: " + e.getMessage());
        }
    }

    // Méthodes pour gérer les adhérents
public static void ajouterAdherent(Adherent adherent) {
    try (PreparedStatement stmt = connection.prepareStatement(
        "INSERT INTO Adherents (nom, prenom) VALUES (?, ?)",
        Statement.RETURN_GENERATED_KEYS)) {
        stmt.setString(1, adherent.getNom());
        stmt.setString(2, adherent.getPrenom());
        stmt.executeUpdate();

        // Récupération de l'ID généré
        ResultSet rs = stmt.getGeneratedKeys();
        if (rs.next()) {
            adherent.setId(rs.getInt(1));
        }
    } catch (SQLException e) {
        System.err.println("Erreur lors de l'ajout de l'adhérent: " + e.getMessage());
    }
}

public static void updateAdherent(Adherent adherent) {
    try (PreparedStatement stmt = connection.prepareStatement(
        "UPDATE Adherents SET nom = ?, prenom = ? WHERE id = ?")) {
        stmt.setString(1, adherent.getNom());
        stmt.setString(2, adherent.getPrenom());
        stmt.setInt(3, adherent.getId());
        stmt.executeUpdate();
    } catch (SQLException e) {
        System.err.println("Erreur lors de la mise à jour de l'adhérent: " + e.getMessage());
    }
}

public static void supprimerAdherent(int id) {
    try (PreparedStatement stmt = connection.prepareStatement("DELETE FROM Adherents WHERE id = ?")) {
        stmt.setInt(1, id);
        stmt.executeUpdate();
    } catch (SQLException e) {
        System.err.println("Erreur lors de la suppression de l'adhérent: " + e.getMessage());
    }
}

public static Emprunt getEmpruntById(int id) {
    try (PreparedStatement stmt = connection.prepareStatement("SELECT * FROM Emprunts WHERE id = ?")) {
        stmt.setInt(1, id);
        ResultSet rs = stmt.executeQuery();
        if (rs.next()) {
            Livre livre = getLivreById(rs.getInt("livre_id"));
            Adherent adherent = getAdherentById(rs.getInt("adherent_id"));
            LocalDate dateEmprunt = rs.getDate("date_emprunt").toLocalDate();
            LocalDate dateRetourPrevue = rs.getDate("date_retour_prevue").toLocalDate();
            Emprunt emprunt = new Emprunt(
                rs.getInt("id"),
                livre,
                adherent,
                dateEmprunt,
                dateRetourPrevue
            );
            return emprunt;
        }
    } catch (SQLException e) {
        System.err.println("Erreur lors de la récupération de l'emprunt: " + e.getMessage());
    }
    return null;
}
}