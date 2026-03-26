package view;

import javax.swing.*;
import java.awt.*;

public class BibliothequeFrame extends JFrame {
    private JTabbedPane tabbedPane;
    private LivrePanel livrePanel;
    private AdherentPanel adherentPanel;
    private EmpruntPanel empruntPanel;

    public BibliothequeFrame() {
        setTitle("Gestion de Bibliothèque");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        tabbedPane = new JTabbedPane();

        livrePanel = new LivrePanel();
        adherentPanel = new AdherentPanel();
        empruntPanel = new EmpruntPanel();

        tabbedPane.addTab("Livres", livrePanel);
        tabbedPane.addTab("Adhérents", adherentPanel);
        tabbedPane.addTab("Emprunts", empruntPanel);

        add(tabbedPane, BorderLayout.CENTER);
    }
}