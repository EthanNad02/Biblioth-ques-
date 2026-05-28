package model;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AdherentDAO {

    // Récupérer un adhérent par son ID
    public Adherent getAdherentById(int id) throws SQLException {
        String query = "SELECT * FROM adherents WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new Adherent(
                        rs.getInt("id"),
                        rs.getString("nom"),
                        rs.getString("prenom"),
                        rs.getString("email"),
                        rs.getString("telephone")
                    );
                }
            }
        }
        return null;
    }

    // Récupérer tous les adhérents
    public List<Adherent> getAllAdherents() throws SQLException {
        List<Adherent> adherents = new ArrayList<>();
        String query = "SELECT * FROM adherents";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                adherents.add(new Adherent(
                    rs.getInt("id"),
                    rs.getString("nom"),
                    rs.getString("prenom"),
                    rs.getString("email"),
                    rs.getString("telephone")
                ));
            }
        }
        return adherents;
    }

    // Ajouter un adhérent
    public void addAdherent(Adherent adherent) throws SQLException {
        String query = "INSERT INTO adherents (nom, prenom, email, telephone) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, adherent.getNom());
            pstmt.setString(2, adherent.getPrenom());
            pstmt.setString(3, adherent.getEmail());
            pstmt.setString(4, adherent.getTelephone());
            pstmt.executeUpdate();
        }
    }

    // Modifier un adhérent
    public void updateAdherent(Adherent adherent) throws SQLException {
        String query = "UPDATE adherents SET nom = ?, prenom = ?, email = ?, telephone = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, adherent.getNom());
            pstmt.setString(2, adherent.getPrenom());
            pstmt.setString(3, adherent.getEmail());
            pstmt.setString(4, adherent.getTelephone());
            pstmt.setInt(5, adherent.getId());
            pstmt.executeUpdate();
        }
    }

    // Supprimer un adhérent
    public void deleteAdherent(int id) throws SQLException {
        String query = "DELETE FROM adherents WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        }
    }
}