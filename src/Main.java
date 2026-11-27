import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); }
        catch (Exception ignored) { }
        try { Dao.init(); }
        catch (QuizException e) {
            JOptionPane.showMessageDialog(null, e.getMessage() + "\n\nRun sql/schema.sql and check USER/PASS in Dao.java",
                "Startup error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        FileService.log("Application started");
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
