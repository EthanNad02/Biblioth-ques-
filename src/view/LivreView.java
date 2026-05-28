package view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import model.Livre;
import model.AdherentDAO;
import controller.LivreController;

public class LivreView extends JFrame {
    private JTable tableLivres;
    private LivreController controller;
    private JTextField txtTitre, txtAuteur, txtIsbn, txtCategorie;
    private JCheckBox chkDisponible;
    private JButton btnAjouter, btnModifier, btnSupprimer, btnQuitter, btnEmprunter, btnRetourner;
    private int selectedLivreId = -1;

    public LivreView() {
        initUI();
    }

    private void showMessage(String message, boolean isError) {
        SwingUtilities.invokeLater(() -> {
            JOptionPane optionPane = new JOptionPane(message,
                isError ? JOptionPane.ERROR_MESSAGE : JOptionPane.INFORMATION_MESSAGE);
            JDialog dialog = optionPane.createDialog(this, isError ? "Erreur" : "Succès");
            for (Component component : optionPane.getComponents()) {
                if (component instanceof JLabel) {
                    ((JLabel) component).setForeground(isError ? new Color(244, 67, 54) : new Color(76, 175, 80));
                }
            }
            dialog.setVisible(true);
        });
    }

    public void setController(LivreController controller) {
        if (controller == null) {
            throw new IllegalArgumentException("Le contrôleur ne peut pas être null");
        }
        this.controller = controller;
    }

    private void initUI() {
        setTitle("Gestion de Bibliothèque - Livres");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        getContentPane().setBackground(new Color(245, 245, 245));

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(BorderFactory.createLineBorder(new Color(224, 224, 224)));
        add(mainPanel, BorderLayout.CENTER);

        JLabel titleLabel = new JLabel("Gestion des Livres", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Roboto", Font.BOLD, 18));
        titleLabel.setForeground(new Color(63, 81, 181));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        tableLivres = new JTable() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tableLivres.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tableLivres.setFont(new Font("Roboto", Font.PLAIN, 14));
        tableLivres.setRowHeight(25);
        tableLivres.getTableHeader().setFont(new Font("Roboto", Font.BOLD, 14));
        tableLivres.getTableHeader().setBackground(new Color(63, 81, 181));
        tableLivres.getTableHeader().setForeground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(tableLivres);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(224, 224, 224)));
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        JPanel southPanel = new JPanel(new BorderLayout());
        southPanel.setBackground(new Color(245, 245, 245));
        southPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        mainPanel.add(southPanel, BorderLayout.SOUTH);

        JPanel inputPanel = new JPanel(new GridLayout(2, 6, 5, 5));
        inputPanel.setBackground(new Color(245, 245, 245));
        inputPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));

        Font labelFont = new Font("Roboto", Font.PLAIN, 14);

        inputPanel.add(createStyledLabel("Titre:", labelFont));
        txtTitre = createStyledTextField(15);
        inputPanel.add(txtTitre);

        inputPanel.add(createStyledLabel("Auteur:", labelFont));
        txtAuteur = createStyledTextField(15);
        inputPanel.add(txtAuteur);

        inputPanel.add(createStyledLabel("ISBN:", labelFont));
        txtIsbn = createStyledTextField(15);
        inputPanel.add(txtIsbn);

        inputPanel.add(createStyledLabel("Catégorie:", labelFont));
        txtCategorie = createStyledTextField(15);
        inputPanel.add(txtCategorie);

        inputPanel.add(createStyledLabel("Disponible:", labelFont));
        JPanel checkBoxPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        checkBoxPanel.setBackground(new Color(240, 240, 240));
        chkDisponible = new JCheckBox();
        chkDisponible.setSelected(true);
        checkBoxPanel.add(chkDisponible);
        inputPanel.add(checkBoxPanel);

        southPanel.add(inputPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        buttonPanel.setBackground(new Color(240, 240, 240));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));

        Dimension buttonSize = new Dimension(120, 30);

        btnAjouter = createStyledButton("Ajouter", new Color(63, 81, 181), Color.ORANGE, buttonSize);
        btnModifier = createStyledButton("Modifier", new Color(33, 150, 243), Color.ORANGE, buttonSize);
        btnSupprimer = createStyledButton("Supprimer", new Color(244, 67, 54), Color.ORANGE, buttonSize);
        btnEmprunter = createStyledButton("Emprunter", new Color(255, 152, 0), Color.ORANGE, buttonSize);
        btnRetourner = createStyledButton("Retourner", new Color(76, 175, 80), Color.ORANGE, buttonSize);
        btnQuitter = createStyledButton("Quitter", new Color(150, 150, 150), Color.ORANGE, buttonSize);

        buttonPanel.add(btnAjouter);
        buttonPanel.add(btnModifier);
        buttonPanel.add(btnSupprimer);
        buttonPanel.add(btnQuitter);
        buttonPanel.add(btnEmprunter);
        buttonPanel.add(btnRetourner);

        JButton btnEmpruntsEnCours = createStyledButton("Emprunts en cours", new Color(156, 39, 176), Color.WHITE, buttonSize);
        buttonPanel.add(btnEmpruntsEnCours);

        btnEmpruntsEnCours.addActionListener(e -> {
            if (controller != null) {
                controller.afficherEmpruntsEnCours();
            }
        });

        southPanel.add(buttonPanel, BorderLayout.SOUTH);

        // Écouteurs boutons
        btnAjouter.addActionListener(e -> {
            if (controller != null) ajouterLivre();
        });

        btnModifier.addActionListener(e -> {
            if (controller != null) modifierLivre();
        });

        btnSupprimer.addActionListener(e -> {
            if (controller != null) supprimerLivre();
        });

        btnQuitter.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(
                LivreView.this,
                "Voulez-vous vraiment quitter l'application ?",
                "Confirmation",
                JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                System.exit(0);
            }
        });

        // Bouton Emprunter avec liste déroulante des adhérents
        btnEmprunter.addActionListener(e -> {
            if (controller != null && selectedLivreId != -1) {
                try {
                    AdherentDAO adherentDAO = new AdherentDAO();
                    List<model.Adherent> adherents = adherentDAO.getAllAdherents();

                    if (adherents.isEmpty()) {
                        JOptionPane.showMessageDialog(LivreView.this,
                            "Aucun adhérent disponible!", "Erreur", JOptionPane.ERROR_MESSAGE);
                        return;
                    }

                    String[] noms = adherents.stream()
                        .map(a -> a.getId() + " - " + a.getPrenom() + " " + a.getNom())
                        .toArray(String[]::new);

                    String choix = (String) JOptionPane.showInputDialog(
                        LivreView.this,
                        "Choisissez un adhérent :",
                        "Emprunt",
                        JOptionPane.QUESTION_MESSAGE,
                        null,
                        noms,
                        noms[0]
                    );

                    if (choix != null) {
                        int adherentId = Integer.parseInt(choix.split(" - ")[0]);
                        controller.emprunterLivre(selectedLivreId, adherentId);
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(LivreView.this,
                        "Erreur: " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                JOptionPane.showMessageDialog(LivreView.this,
                    "Veuillez sélectionner un livre!", "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnRetourner.addActionListener(e -> {
            if (controller != null && selectedLivreId != -1) {
                int confirm = JOptionPane.showConfirmDialog(LivreView.this,
                    "Voulez-vous vraiment retourner ce livre?", "Retour", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    controller.retournerLivre(selectedLivreId);
                }
            } else {
                JOptionPane.showMessageDialog(LivreView.this,
                    "Veuillez sélectionner un livre!", "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        });

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                int confirm = JOptionPane.showConfirmDialog(
                    LivreView.this,
                    "Voulez-vous vraiment quitter l'application ?",
                    "Confirmation",
                    JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    System.exit(0);
                }
            }
        });

        tableLivres.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 1) {
                    int selectedRow = tableLivres.getSelectedRow();
                    if (selectedRow != -1) {
                        selectedLivreId = (int) tableLivres.getValueAt(selectedRow, 0);
                        Livre livre = controller.getLivreById(selectedLivreId);
                        if (livre != null) {
                            txtTitre.setText(livre.getTitre());
                            txtAuteur.setText(livre.getAuteur());
                            txtIsbn.setText(livre.getIsbn());
                            txtCategorie.setText(livre.getCategorie());
                            chkDisponible.setSelected(livre.isDisponible());
                        }
                    }
                }
                if (e.getClickCount() == 2) {
                    int selectedRow = tableLivres.getSelectedRow();
                    if (selectedRow != -1) {
                        try {
                            int livreId = (int) tableLivres.getValueAt(selectedRow, 0);
                            Livre livre = controller.getLivreById(livreId);
                            if (livre != null) {
                                SwingUtilities.invokeLater(() -> {
                                    new LivreDetailsFrame(LivreView.this, livre);
                                });
                            } else {
                                showMessage("Livre non trouvé!", true);
                            }
                        } catch (Exception ex) {
                            showMessage("Erreur lors de l'ouverture des détails: " + ex.getMessage(), true);
                        }
                    } else {
                        showMessage("Veuillez sélectionner un livre!", true);
                    }
                }
            }
        });
    }

    private JLabel createStyledLabel(String text, Font font) {
        JLabel label = new JLabel(text, SwingConstants.RIGHT);
        label.setFont(font);
        return label;
    }

    private JTextField createStyledTextField(int columns) {
        JTextField textField = new JTextField(columns);
        textField.setFont(new Font("Arial", Font.PLAIN, 14));
        textField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(2, 5, 2, 5)));
        return textField;
    }

    private JButton createStyledButton(String text, Color bgColor, Color fgColor, Dimension size) {
        JButton button = new JButton(text);
        button.setPreferredSize(size);
        button.setBackground(bgColor);
        button.setForeground(fgColor);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        return button;
    }

    private void ajouterLivre() {
        String titre = txtTitre.getText().trim();
        String auteur = txtAuteur.getText().trim();
        String isbn = txtIsbn.getText().trim();
        String categorie = txtCategorie.getText().trim();

        if (titre.isEmpty() || auteur.isEmpty() || isbn.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Veuillez remplir tous les champs obligatoires!",
                "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            controller.ajouterLivre(titre, auteur, isbn, categorie);
            viderChamps();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erreur lors de l'ajout: " + ex.getMessage(),
                "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void modifierLivre() {
        if (selectedLivreId == -1) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner un livre à modifier!",
                "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String titre = txtTitre.getText().trim();
        String auteur = txtAuteur.getText().trim();
        String isbn = txtIsbn.getText().trim();
        boolean disponible = chkDisponible.isSelected();
        String categorie = txtCategorie.getText().trim();

        if (titre.isEmpty() || auteur.isEmpty() || isbn.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Veuillez remplir tous les champs obligatoires!",
                "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            controller.modifierLivre(selectedLivreId, titre, auteur, isbn, disponible, categorie);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erreur lors de la modification: " + ex.getMessage(),
                "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void supprimerLivre() {
        if (selectedLivreId == -1) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner un livre à supprimer!",
                "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
            "Voulez-vous vraiment supprimer ce livre?", "Confirmation", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                controller.supprimerLivre(selectedLivreId);
                viderChamps();
                selectedLivreId = -1;
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Erreur lors de la suppression: " + ex.getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void viderChamps() {
        txtTitre.setText("");
        txtAuteur.setText("");
        txtIsbn.setText("");
        txtCategorie.setText("");
        chkDisponible.setSelected(true);
    }

    public void afficherLivres(List<Livre> livres) {
        String[] columns = {"ID", "Titre", "Auteur", "Disponible", "Catégorie"};
        Object[][] data = new Object[livres.size()][5];

        for (int i = 0; i < livres.size(); i++) {
            Livre livre = livres.get(i);
            data[i] = new Object[]{
                livre.getId(),
                livre.getTitre(),
                livre.getAuteur(),
                livre.isDisponible() ? "Oui" : "Non",
                livre.getCategorie()
            };
        }
        tableLivres.setModel(new DefaultTableModel(data, columns) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
    }
}