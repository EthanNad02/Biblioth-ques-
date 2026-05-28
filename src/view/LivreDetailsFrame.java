package view;

import javax.swing.*;
import java.awt.*;
import model.Livre;

public class LivreDetailsFrame extends JDialog {
    public LivreDetailsFrame(JFrame parent, Livre livre) {
        super(parent, "Détails du Livre", true);
        setSize(500, 450);
        setLocationRelativeTo(parent);
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        mainPanel.setBackground(Color.WHITE);
        add(mainPanel);

        // En-tête
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(63, 81, 181));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        JLabel titleLabel = new JLabel(livre.getTitre(), SwingConstants.CENTER);
        titleLabel.setFont(new Font("Roboto", Font.BOLD, 18));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel, BorderLayout.CENTER);

        // Détails
        JPanel detailsPanel = new JPanel(new GridLayout(6, 2, 5, 5));
        detailsPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        detailsPanel.setBackground(Color.WHITE);

        detailsPanel.add(createStyledLabel("ID:", new Font("Roboto", Font.BOLD, 14)));
        detailsPanel.add(createStyledLabel(String.valueOf(livre.getId()), new Font("Roboto", Font.PLAIN, 14)));

        detailsPanel.add(createStyledLabel("Auteur:", new Font("Roboto", Font.BOLD, 14)));
        detailsPanel.add(createStyledLabel(livre.getAuteur(), new Font("Roboto", Font.PLAIN, 14)));

        detailsPanel.add(createStyledLabel("ISBN:", new Font("Roboto", Font.BOLD, 14)));
        detailsPanel.add(createStyledLabel(livre.getIsbn(), new Font("Roboto", Font.PLAIN, 14)));

        detailsPanel.add(createStyledLabel("Catégorie:", new Font("Roboto", Font.BOLD, 14)));
        detailsPanel.add(createStyledLabel(livre.getCategorie(), new Font("Roboto", Font.PLAIN, 14)));

        detailsPanel.add(createStyledLabel("Disponible:", new Font("Roboto", Font.BOLD, 14)));
        JLabel disponibleLabel = createStyledLabel(
            livre.isDisponible() ? "Oui" : "Non",
            new Font("Roboto", Font.PLAIN, 14));
        disponibleLabel.setForeground(livre.isDisponible() ? new Color(76, 175, 80) : new Color(244, 67, 54));
        detailsPanel.add(disponibleLabel);

        // Panel couverture
        JPanel coverPanel = new JPanel(new BorderLayout());
        coverPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        coverPanel.setBackground(Color.WHITE);

        // Chargement de la couverture depuis Open Library
        JLabel coverLabel = new JLabel("Chargement...", SwingConstants.CENTER);
        coverLabel.setPreferredSize(new Dimension(120, 180));
        coverLabel.setBorder(BorderFactory.createLineBorder(new Color(224, 224, 224)));
        coverPanel.add(coverLabel, BorderLayout.CENTER);

        // Chargement en arrière-plan pour ne pas bloquer l'interface
        new Thread(() -> {
            try {
                String imageUrl = "https://covers.openlibrary.org/b/isbn/" + livre.getIsbn() + "-M.jpg";
                ImageIcon cover = new ImageIcon(new java.net.URL(imageUrl));

                // Vérifie que l'image est valide (Open Library renvoie une image vide si pas trouvée)
                if (cover.getIconWidth() > 1) {
                    Image img = cover.getImage().getScaledInstance(120, 180, Image.SCALE_SMOOTH);
                    SwingUtilities.invokeLater(() -> {
                        coverLabel.setIcon(new ImageIcon(img));
                        coverLabel.setText("");
                    });
                } else {
                    SwingUtilities.invokeLater(() -> {
                        coverLabel.setText("Pas de couverture");
                    });
                }
            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> {
                    coverLabel.setText("Pas de couverture");
                });
            }
        }).start();

        // Organisation couverture + détails
        JPanel contentPanel = new JPanel(new BorderLayout(15, 0));
        contentPanel.setBackground(Color.WHITE);
        contentPanel.add(coverPanel, BorderLayout.WEST);
        contentPanel.add(detailsPanel, BorderLayout.CENTER);
        mainPanel.add(contentPanel, BorderLayout.CENTER);

        // Bouton fermer
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 10));
        JButton closeButton = new JButton("Fermer");
        closeButton.setBackground(new Color(63, 81, 181));
        closeButton.setForeground(Color.WHITE);
        closeButton.setFont(new Font("Roboto", Font.BOLD, 14));
        closeButton.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        closeButton.addActionListener(e -> dispose());
        buttonPanel.add(closeButton);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        setVisible(true);
    }

    private JLabel createStyledLabel(String text, Font font) {
        JLabel label = new JLabel(text, SwingConstants.LEFT);
        label.setFont(font);
        label.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        return label;
    }
}