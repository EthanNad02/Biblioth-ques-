package view;

import model.Adherent;
import model.Database;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class AdherentPanel extends JPanel {
    private JTable tableAdherents;
    private DefaultTableModel tableModel;
    private JTextField txtNom, txtPrenom;
    private JButton btnAjouter, btnModifier, btnSupprimer;

    public AdherentPanel() {
        setLayout(new BorderLayout());

        // Tableau des adhérents
        String[] columns = {"ID", "Nom", "Prénom"};
        tableModel = new DefaultTableModel(columns, 0);
        tableAdherents = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(tableAdherents);
        add(scrollPane, BorderLayout.CENTER);

        // Panel des boutons et champs de saisie
        JPanel inputPanel = new JPanel(new GridLayout(3, 2, 5, 5));

        inputPanel.add(new JLabel("Nom:"));
        txtNom = new JTextField();
        inputPanel.add(txtNom);

        inputPanel.add(new JLabel("Prénom:"));
        txtPrenom = new JTextField();
        inputPanel.add(txtPrenom);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        btnAjouter = new JButton("Ajouter");
        btnModifier = new JButton("Modifier");
        btnSupprimer = new JButton("Supprimer");

        buttonPanel.add(btnAjouter);
        buttonPanel.add(btnModifier);
        buttonPanel.add(btnSupprimer);

        add(inputPanel, BorderLayout.NORTH);
        add(buttonPanel, BorderLayout.SOUTH);

        // Charger les adhérents
        loadAdherents();

        // Écouteurs pour les boutons
        btnAjouter.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                ajouterAdherent();
            }
        });

        btnModifier.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                modifierAdherent();
            }
        });

        btnSupprimer.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                supprimerAdherent();
            }
        });
    }

    private void loadAdherents() {
        tableModel.setRowCount(0); // Vider le tableau
        List<Adherent> adherents = Database.getAdherents();
        for (Adherent adherent : adherents) {
            Object[] row = {
                adherent.getId(),
                adherent.getNom(),
                adherent.getPrenom()
            };
            tableModel.addRow(row);
        }
    }

    private void ajouterAdherent() {
        String nom = txtNom.getText();
        String prenom = txtPrenom.getText();

        if (nom.isEmpty() || prenom.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Veuillez remplir le nom et le prénom.", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Adherent adherent = new Adherent(0, nom, prenom);
        Database.ajouterAdherent(adherent);
        loadAdherents();
        viderChamps();
    }

    private void modifierAdherent() {
        int selectedRow = tableAdherents.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner un adhérent.", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int id = (int) tableAdherents.getValueAt(selectedRow, 0);
        String nom = txtNom.getText();
        String prenom = txtPrenom.getText();

        if (nom.isEmpty() || prenom.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Veuillez remplir le nom et le prénom.", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Adherent adherent = new Adherent(id, nom, prenom);
        Database.updateAdherent(adherent);
        loadAdherents();
    }

    private void supprimerAdherent() {
        int selectedRow = tableAdherents.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner un adhérent.", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int id = (int) tableAdherents.getValueAt(selectedRow, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Voulez-vous vraiment supprimer cet adhérent ?", "Confirmation", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            Database.supprimerAdherent(id);
            loadAdherents();
        }
    }

    private void viderChamps() {
        txtNom.setText("");
        txtPrenom.setText("");
    }
}