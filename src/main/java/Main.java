import javax.swing.SwingUtilities;

/**
 * Entry point for the AWT/Swing port of BioShock 2D.
 *
 * Creates the window and starts the game. The window, input and key map live
 * in {@link GameWindow}.
 */
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            GameWindow window = new GameWindow();
            window.show();
        });
    }
}
