import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        // SwingUtilities.invokeLater ensures thread safety (best practice)
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}