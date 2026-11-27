import javax.swing.*;
import java.awt.*;

/** Shared look & feel helpers. */
final class Theme {
    static final Color BG = new Color(0xF4F6FB), PRIMARY = new Color(0x4F46E5), DARK = new Color(0x1E1B4B),
        OK = new Color(0x16A34A), DANGER = new Color(0xDC2626), GRAY = new Color(0x64748B);
    static final Font TITLE = new Font("Segoe UI", Font.BOLD, 24), BODY = new Font("Segoe UI", Font.PLAIN, 15);
    private Theme() {}

    static JButton button(String text, Color color) {
        JButton b = new JButton(text);
        b.setBackground(color); b.setForeground(Color.WHITE); b.setFont(BODY.deriveFont(Font.BOLD));
        b.setFocusPainted(false); b.setOpaque(true); b.setBorderPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(10, 22, 10, 22));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    static JPanel header(String title, String sub) {
        JPanel p = new JPanel(new GridLayout(0, 1));
        p.setBackground(DARK); p.setBorder(BorderFactory.createEmptyBorder(18, 26, 18, 26));
        JLabel t = new JLabel(title); t.setFont(TITLE); t.setForeground(Color.WHITE);
        JLabel s = new JLabel(sub); s.setFont(BODY); s.setForeground(new Color(0xC7D2FE));
        p.add(t); p.add(s);
        return p;
    }

    static JPanel card() {
        JPanel p = new JPanel();
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0xE2E8F0)), BorderFactory.createEmptyBorder(20, 24, 20, 24)));
        return p;
    }

    static void style(JTable t) {
        t.setRowHeight(30); t.setFont(BODY); t.setGridColor(new Color(0xE2E8F0));
        t.setSelectionBackground(new Color(0xE0E7FF)); t.setSelectionForeground(Color.BLACK);
        t.getTableHeader().setFont(BODY.deriveFont(Font.BOLD));
        t.getTableHeader().setBackground(PRIMARY); t.getTableHeader().setForeground(Color.WHITE);
    }

    static void error(Component c, Exception e) {
        JOptionPane.showMessageDialog(c, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
}
