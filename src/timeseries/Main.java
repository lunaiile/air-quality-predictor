package timeseries;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Application entry point.
 * Sets the system look-and-feel then opens the main window on the EDT.
 */
public class Main {

    public static void main(String[] args) {
        // Use the native OS look-and-feel so fonts and controls look right
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Falls back to default Metal L&F — still works fine
        }

        SwingUtilities.invokeLater(() -> {
            MainWindow window = new MainWindow();
            window.setVisible(true);
        });
    }
}
