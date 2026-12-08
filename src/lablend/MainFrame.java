package lablend;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public final class MainFrame extends JFrame {
    private static final long serialVersionUID = 1L;

    MainFrame() {
        super("LabLend");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 500);
        setLocationRelativeTo(null);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}
