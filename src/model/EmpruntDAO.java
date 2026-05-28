package model;

import java.sql.*;
import java.time.LocalDate;

public class EmpruntDAO {
    // Ajoute un nouvel emprunt et retourne l'ID généré
    public int ajouterEmprunt(Emprunt emprunt) throws SQLException {
        String query = "INSERT INTO Emprunts (livre_id, adherent_id, date_emprunt, date_retour_prevue) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, emprunt.getLivre().getId());
            pstmt.setInt(2, emprunt.getAdherent().getId());
            pstmt.setDate(3, java.sql.Date.valueOf(emprunt.getDateEmprunt()));
            pstmt.setDate(4, java.sql.Date.valueOf(emprunt.getDateRetourPrevue()));
            pstmt.executeUpdate();

            // Récupérer l'ID généré
            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                } else {
                    throw new SQLException("Échec de la récupération de l'ID généré.");
                }
            }
        }
    }

    // Met à jour un emprunt pour indiquer le retour
    public void retournerEmprunt(int empruntId) throws SQLException {
        String query = "UPDATE Emprunts SET date_retour_reelle = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setDate(1, java.sql.Date.valueOf(LocalDate.now()));
            pstmt.setInt(2, empruntId);
            pstmt.executeUpdate();
        }
    }

    // Vérifie si un livre est emprunté
    public boolean estEmprunte(int livreId) throws SQLException {
        String query = "SELECT COUNT(*) FROM Emprunts WHERE livre_id = ? AND date_retour_reelle IS NULL";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setInt(1, livreId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    // Récupère les emprunts en cours pour un livre
    public Emprunt getEmpruntEnCours(int livreId) throws SQLException {
        String query = "SELECT * FROM Emprunts WHERE livre_id = ? AND date_retour_reelle IS NULL";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setInt(1, livreId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    LivreDAO livreDAO = new LivreDAO();
                    AdherentDAO adherentDAO = new AdherentDAO();
                    Livre livre = livreDAO.getLivreById(livreId);
                    Adherent adherent = adherentDAO.getAdherentById(rs.getInt("adherent_id"));
                    Emprunt emprunt = new Emprunt(
                        rs.getInt("id"),
                        livre,
                        adherent,
                        rs.getDate("date_emprunt").toLocalDate(),
                        rs.getDate("date_retour_prevue").toLocalDate()
                    );
                    return emprunt;
                }
            }
        }
        return null;
    }

    // Récupère un emprunt par son ID
    public Emprunt getEmpruntById(int empruntId) throws SQLException {
        String query = "SELECT * FROM Emprunts WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setInt(1, empruntId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    LivreDAO livreDAO = new LivreDAO();
                    AdherentDAO adherentDAO = new AdherentDAO();
                    Livre livre = livreDAO.getLivreById(rs.getInt("livre_id"));
                    Adherent adherent = adherentDAO.getAdherentById(rs.getInt("adherent_id"));
                    Emprunt emprunt = new Emprunt(
                        rs.getInt("id"),
                        livre,
                        adherent,
                        rs.getDate("date_emprunt").toLocalDate(),
                        rs.getDate("date_retour_prevue").toLocalDate()
                    );
                    if (rs.getDate("date_retour_reelle") != null) {
                        emprunt.setDateRetourReelle(rs.getDate("date_retour_reelle").toLocalDate());
                    }
                    return emprunt;
                }
            }
        }
        return null;
    }
}
