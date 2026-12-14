import gui.FrameUtama;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FrameUtama().setVisible(true));
    }
}
