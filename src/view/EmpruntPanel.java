package view;

import model.Adherent;
import model.Database;
import model.Emprunt;
import model.Livre;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.util.List;

public class EmpruntPanel extends JPanel {
    private JTable tableEmprunts;
    private DefaultTableModel tableModel;
    private JComboBox<Livre> comboLivres;
    private JComboBox<Adherent> comboAdherents;
    private JButton btnEmprunter, btnRetourner;

    public EmpruntPanel() {
        setLayout(new BorderLayout());

        // Tableau des emprunts
        String[] columns = {"ID", "Livre", "Adhérent", "Date Emprunt", "Date Retour Prévue"};
        tableModel = new DefaultTableModel(columns, 0);
        tableEmprunts = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(tableEmprunts);
        add(scrollPane, BorderLayout.CENTER);

        // Panel des boutons et champs de saisie
        JPanel inputPanel = new JPanel(new GridLayout(3, 2, 5, 5));

        inputPanel.add(new JLabel("Livre:"));
        comboLivres = new JComboBox<>();
        loadLivresCombo();
        inputPanel.add(comboLivres);

        inputPanel.add(new JLabel("Adhérent:"));
        comboAdherents = new JComboBox<>();
        loadAdherentsCombo();
        inputPanel.add(comboAdherents);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        btnEmprunter = new JButton("Emprunter");
        btnRetourner = new JButton("Retourner");

        buttonPanel.add(btnEmprunter);
        buttonPanel.add(btnRetourner);

        add(inputPanel, BorderLayout.NORTH);
        add(buttonPanel, BorderLayout.SOUTH);

        // Charger les emprunts
        loadEmprunts();

        // Écouteurs pour les boutons
        btnEmprunter.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                emprunterLivre();
            }
        });

        btnRetourner.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                retournerLivre();
            }
        });
    }

    private void loadLivresCombo() {
    comboLivres.removeAllItems();
    List<Livre> livres = Database.getLivres();
    for (Livre livre : livres) {
        if (livre.isDisponible()) {
            comboLivres.addItem(livre);
        }
    }
}

    private void loadAdherentsCombo() {
        comboAdherents.removeAllItems();
        List<Adherent> adherents = Database.getAdherents();
        for (Adherent adherent : adherents) {
            comboAdherents.addItem(adherent);
        }
    }

    private void loadEmprunts() {
    tableModel.setRowCount(0); // Vider le tableau
    List<Emprunt> emprunts = Database.getEmprunts();
    for (Emprunt emprunt : emprunts) {
        Object[] row = {
            emprunt.getId(), // Assure-toi que cette valeur n'est pas nulle
            emprunt.getLivre().getTitre(),
            emprunt.getAdherent().getNom() + " " + emprunt.getAdherent().getPrenom(),
            emprunt.getDateEmprunt(),
            emprunt.getDateRetourPrevue()
        };
        tableModel.addRow(row);
    }
}

    private void emprunterLivre() {
        Livre livre = (Livre) comboLivres.getSelectedItem();
        Adherent adherent = (Adherent) comboAdherents.getSelectedItem();

        if (livre == null || adherent == null) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner un livre et un adhérent.", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Emprunt emprunt = new Emprunt(livre, adherent, LocalDate.now(), LocalDate.now().plusDays(14));
        Database.ajouterEmprunt(emprunt);
        loadEmprunts();
        loadLivresCombo();
    }

    private void retournerLivre() {
    int selectedRow = tableEmprunts.getSelectedRow();
    if (selectedRow == -1) {
        JOptionPane.showMessageDialog(this, "Veuillez sélectionner un emprunt.", "Erreur", JOptionPane.ERROR_MESSAGE);
        return;
    }

    int empruntId = (int) tableEmprunts.getValueAt(selectedRow, 0);
    Database.retournerLivre(empruntId);
    loadEmprunts();
    loadLivresCombo();
}
}