import view.BibliothequeFrame;
import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            BibliothequeFrame frame = new BibliothequeFrame();
            frame.setVisible(true);
        });
    }
}