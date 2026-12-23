import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import javax.swing.*;
import javax.swing.border.AbstractBorder;

public final class Theme {
    public static final Color WHITE = Color.WHITE;
    public static final Color SURFACE = new Color(0xFAFAFE);
    public static final Color LINE = new Color(0xE7E8F2);
    public static final Color TEXT = new Color(0x2F3147);
    public static final Color MUTED = new Color(0x8B8EA6);
    public static final Color PASTEL = new Color(0xC5CCF7);
    public static final Color PASTEL_HOVER = new Color(0xB3BCF3);
    public static final Color PASTEL_SOFT = new Color(0xF0F2FD);
    public static final Color ACCENT_TEXT = new Color(0x3F4A8F);

    private Theme() { }

    public static Font font(int style, int size) {
        return new Font("Segoe UI", style, size);
    }

    static Graphics2D smooth(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        return g2;
    }

    public static JLabel label(String text, int style, int size, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font(style, size));
        l.setForeground(color);
        return l;
    }

    public static class Card extends JPanel {
        public Card(LayoutManager layout) {
            super(layout);
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = smooth(g);
            g2.setColor(SURFACE);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
            g2.setColor(LINE);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static class AppButton extends JButton {
        private final boolean primary;

        public AppButton(String text, boolean primary) {
            super(text);
            this.primary = primary;
            setFont(font(Font.BOLD, 13));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(11, 18, 11, 18));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = smooth(g);
            boolean on = isEnabled();
            boolean hover = on && getModel().isRollover();
            Color fill = !on ? SURFACE
                    : primary ? (hover ? PASTEL_HOVER : PASTEL)
                    : (hover ? PASTEL_SOFT : WHITE);
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
            g2.setColor(!on ? LINE : PASTEL);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
            g2.setFont(getFont());
            g2.setColor(on ? ACCENT_TEXT : MUTED);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(getText(), (getWidth() - fm.stringWidth(getText())) / 2,
                    (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }
    }

    private static class GlowBorder extends AbstractBorder {
        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = smooth(g);
            g2.setColor(c.hasFocus() ? PASTEL_HOVER : LINE);
            g2.setStroke(new BasicStroke(c.hasFocus() ? 2f : 1f));
            g2.drawRoundRect(x + 1, y + 1, w - 3, h - 3, 12, 12);
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(9, 12, 9, 12);
        }
    }

    public static JTextField field() {
        JTextField f = new JTextField();
        f.setFont(font(Font.PLAIN, 14));
        f.setBackground(WHITE);
        f.setForeground(TEXT);
        f.setCaretColor(ACCENT_TEXT);
        f.setBorder(new GlowBorder());
        f.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { f.repaint(); }
            @Override public void focusLost(FocusEvent e) { f.repaint(); }
        });
        return f;
    }

    public static class Spinner extends JComponent {
        private int angle;
        private final Timer timer = new Timer(16, e -> {
            angle = (angle + 8) % 360;
            repaint();
        });

        public Spinner() {
            setPreferredSize(new Dimension(20, 20));
            setVisible(false);
        }

        public void setSpinning(boolean on) {
            setVisible(on);
            if (on) timer.start(); else timer.stop();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = smooth(g);
            g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(LINE);
            g2.drawOval(2, 2, 15, 15);
            g2.setColor(ACCENT_TEXT);
            g2.drawArc(2, 2, 15, 15, -angle, 100);
            g2.dispose();
        }
    }
}
