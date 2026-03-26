package view;

import model.Database;
import model.Livre;

import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.util.List;

public class LivrePanel extends JPanel {
    private JTable tableLivres;
    private DefaultTableModel tableModel;
    private JTextField txtTitre, txtAuteur, txtIsbn, txtCategorie;
    private JButton btnAjouter, btnModifier, btnSupprimer;

    public LivrePanel() {
        setLayout(new BorderLayout());

        // Tableau des livres
        String[] columns = {"ID", "Titre", "Auteur", "ISBN", "Catégorie", "Disponible"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Toutes les cellules sont non éditables
            }
        };
        tableLivres = new JTable(tableModel);
        tableLivres.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(tableLivres);
        add(scrollPane, BorderLayout.CENTER);

        // Panel des boutons et champs de saisie
        JPanel inputPanel = new JPanel(new GridLayout(5, 2, 5, 5));

        inputPanel.add(new JLabel("Titre:"));
        txtTitre = new JTextField();
        inputPanel.add(txtTitre);

        inputPanel.add(new JLabel("Auteur:"));
        txtAuteur = new JTextField();
        inputPanel.add(txtAuteur);

        inputPanel.add(new JLabel("ISBN:"));
        txtIsbn = new JTextField();
        inputPanel.add(txtIsbn);

        inputPanel.add(new JLabel("Catégorie:"));
        txtCategorie = new JTextField();
        inputPanel.add(txtCategorie);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        btnAjouter = new JButton("Ajouter");
        btnModifier = new JButton("Modifier");
        btnSupprimer = new JButton("Supprimer");

        buttonPanel.add(btnAjouter);
        buttonPanel.add(btnModifier);
        buttonPanel.add(btnSupprimer);

        add(inputPanel, BorderLayout.NORTH);
        add(buttonPanel, BorderLayout.SOUTH);

        // Charger les livres
        loadLivres();

        // Écouteur pour la sélection dans la table
        tableLivres.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting() && tableLivres.getSelectedRow() != -1) {
                    fillFieldsFromSelectedRow();
                }
            }
        });

        // Écouteurs pour les boutons
        btnAjouter.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                ajouterLivre();
            }
        });

        btnModifier.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                modifierLivre();
            }
        });

        btnSupprimer.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                supprimerLivre();
            }
        });
    }

    private void loadLivres() {
        tableModel.setRowCount(0); // Vider le tableau
        List<Livre> livres = Database.getLivres();
        for (Livre livre : livres) {
            Object[] row = {
                livre.getId(),
                livre.getTitre(),
                livre.getAuteur(),
                livre.getIsbn(),
                livre.getCategorie(),
                livre.isDisponible() ? "Oui" : "Non"
            };
            tableModel.addRow(row);
        }
    }

    private void fillFieldsFromSelectedRow() {
        int selectedRow = tableLivres.getSelectedRow();
        if (selectedRow != -1) {
            int id = (int) tableLivres.getValueAt(selectedRow, 0);
            Livre livre = Database.getLivreById(id);
            if (livre != null) {
                txtTitre.setText(livre.getTitre());
                txtAuteur.setText(livre.getAuteur());
                txtIsbn.setText(livre.getIsbn());
                txtCategorie.setText(livre.getCategorie());
            }
        }
    }

    private void ajouterLivre() {
        String titre = txtTitre.getText();
        String auteur = txtAuteur.getText();
        String isbn = txtIsbn.getText();
        String categorie = txtCategorie.getText();

        if (titre.isEmpty() || auteur.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Veuillez remplir au moins le titre et l'auteur.", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Livre livre = new Livre(0, titre, auteur, isbn, true, categorie, LocalDate.now());
        Database.ajouterLivre(livre);
        loadLivres();
        viderChamps();
    }

    private void modifierLivre() {
        int selectedRow = tableLivres.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner un livre.", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int id = (int) tableLivres.getValueAt(selectedRow, 0);
        String titre = txtTitre.getText();
        String auteur = txtAuteur.getText();
        String isbn = txtIsbn.getText();
        String categorie = txtCategorie.getText();

        if (titre.isEmpty() || auteur.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Veuillez remplir au moins le titre et l'auteur.", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Livre livre = new Livre(id, titre, auteur, isbn, true, categorie, LocalDate.now());
        Database.updateLivre(livre);
        loadLivres();
    }

    private void supprimerLivre() {
        int selectedRow = tableLivres.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner un livre.", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int id = (int) tableLivres.getValueAt(selectedRow, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Voulez-vous vraiment supprimer ce livre ?", "Confirmation", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            Database.supprimerLivre(id);
            loadLivres();
            viderChamps();
        }
    }

    private void viderChamps() {
        txtTitre.setText("");
        txtAuteur.setText("");
        txtIsbn.setText("");
        txtCategorie.setText("");
    }
}