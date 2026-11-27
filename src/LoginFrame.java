import javax.swing.*;
import java.awt.*;

class LoginFrame extends JFrame {
    private final JTextField user = new JTextField();
    private final JPasswordField pass = new JPasswordField();

    LoginFrame() {
        super("Quiz Management System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(460, 520); setLocationRelativeTo(null); setResizable(false);
        getContentPane().setBackground(Theme.BG);
        add(Theme.header("Quiz Management System", "Sign in to continue"), BorderLayout.NORTH);

        JPanel card = Theme.card();
        card.setLayout(new GridLayout(0, 1, 0, 8));
        for (JTextField f : new JTextField[]{user, pass}) { f.setFont(Theme.BODY); f.setPreferredSize(new Dimension(300, 38)); }
        card.add(new JLabel("Username")); card.add(user);
        card.add(new JLabel("Password")); card.add(pass);
        JButton login = Theme.button("Login", Theme.PRIMARY), reg = Theme.button("Create student account", Theme.GRAY);
        card.add(new JLabel(" ")); card.add(login); card.add(reg);

        JPanel wrap = new JPanel(new GridBagLayout()); wrap.setOpaque(false); wrap.add(card);
        add(wrap, BorderLayout.CENTER);
        add(new JLabel("  Default admin: admin / admin123", SwingConstants.CENTER), BorderLayout.SOUTH);

        login.addActionListener(e -> doLogin());
        pass.addActionListener(e -> doLogin());
        reg.addActionListener(e -> doRegister());
    }

    private void doLogin() {
        try {
            User u = Dao.login(user.getText().trim(), new String(pass.getPassword()));
            FileService.log(u.getUsername() + " logged in as " + u.role());
            if (u instanceof Admin) new AdminFrame(u).setVisible(true);   // polymorphism / instanceof
            else new QuizFrame(u).setVisible(true);
            dispose();
        } catch (QuizException ex) { Theme.error(this, ex); }
    }

    private void doRegister() {
        JTextField n = new JTextField(), u = new JTextField(); JPasswordField p = new JPasswordField();
        Object[] form = {"Full name", n, "Username", u, "Password (min 4)", p};
        if (JOptionPane.showConfirmDialog(this, form, "Register", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        try {
            Dao.register(u.getText().trim(), new String(p.getPassword()), n.getText().trim(), "STUDENT");
            JOptionPane.showMessageDialog(this, "Account created. You can log in now.");
        } catch (QuizException ex) { Theme.error(this, ex); }
    }
}
