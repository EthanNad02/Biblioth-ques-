import view.LivreView;
import controller.LivreController;
import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                // 1. Créez la vue
                LivreView view = new LivreView();

                // 2. Créez le contrôleur en passant la vue
                LivreController controller = new LivreController(view);

                // 3. Définissez le contrôleur dans la vue
                view.setController(controller);

                // 4. Affichez la vue
                view.setVisible(true);

                // 5. Chargez les livres
                controller.afficherLivres();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null,
                    "Erreur lors du démarrage: " + e.getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        });
    }
}
