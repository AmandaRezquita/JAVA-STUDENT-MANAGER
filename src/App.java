import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class App {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignored) {
            }
            UIManager.put("OptionPane.background", Theme.WHITE);
            UIManager.put("Panel.background", Theme.WHITE);
            UIManager.put("Button.background", Theme.PASTEL_SOFT);
            UIManager.put("Button.foreground", Theme.ACCENT_TEXT);
            UIManager.put("ScrollBar.thumb", Theme.PASTEL);
            UIManager.put("ScrollBar.track", Theme.WHITE);
            new MainFrame().setVisible(true);
        });
    }
}
