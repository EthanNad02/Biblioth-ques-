package model;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LivreDAO {
    // ... (votre code existant)

    // Ajouter un livre
    public void addLivre(Livre livre) throws SQLException {
        String query = "INSERT INTO Livres (titre, auteur, isbn, disponible, categorie) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, livre.getTitre());
            pstmt.setString(2, livre.getAuteur());
            pstmt.setString(3, livre.getIsbn());
            pstmt.setBoolean(4, livre.isDisponible());
            pstmt.setString(5, livre.getCategorie());

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Échec de l'ajout du livre.");
            }

            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    livre.setId(generatedKeys.getInt(1)); // Mettre à jour l'ID du livre
                }
            }
        }
    }

    // Modifier un livre
    public void updateLivre(Livre livre) throws SQLException {
        String query = "UPDATE Livres SET titre = ?, auteur = ?, isbn = ?, disponible = ?, categorie = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, livre.getTitre());
            pstmt.setString(2, livre.getAuteur());
            pstmt.setString(3, livre.getIsbn());
            pstmt.setBoolean(4, livre.isDisponible());
            pstmt.setString(5, livre.getCategorie());
            pstmt.setInt(6, livre.getId());

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Aucun livre trouvé avec l'ID: " + livre.getId());
            }
        }
    }

    // Supprimer un livre
    public void deleteLivre(int id) throws SQLException {
        String query = "DELETE FROM Livres WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(query)) {
  
            pstmt.setInt(1, id);
            int affectedRows = pstmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Aucun livre trouvé avec l'ID: " + id);
            }
        }
    }

    // Vérifier si un livre est emprunté
    public boolean isLivreEmprunte(int livreId) throws SQLException {
        String query = "SELECT COUNT(*) FROM Emprunts WHERE livre_id = ? AND date_retour_reelle IS NULL";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, livreId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0; // True si le livre est emprunté
                }
            }
        }
        return false;
    }

    // Récupérer un livre par ID
    public Livre getLivreById(int id) throws SQLException {
        String query = "SELECT * FROM Livres WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new Livre(
                            rs.getInt("id"),
                            rs.getString("titre"),
                            rs.getString("auteur"),
                            rs.getString("isbn"),
                            rs.getBoolean("disponible"),
                            rs.getString("categorie"));
                }
                return null; // Livre non trouvé
            }
        }
    }

    // Récupérer tous les livres
    public List<Livre> getAllLivres() throws SQLException {
        List<Livre> livres = new ArrayList<>();
        String query = "SELECT * FROM Livres";

        try (Connection conn = DatabaseConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                livres.add(new Livre(
                        rs.getInt("id"),
                        rs.getString("titre"),
                        rs.getString("auteur"),
                        rs.getString("isbn"),
                        rs.getBoolean("disponible"),
                        rs.getString("categorie")));
            }
        }
        return livres;
    }
}
