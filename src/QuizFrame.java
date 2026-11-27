import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.List;

class QuizFrame extends JFrame {
    private final User user;
    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);
    private final JComboBox<String> catBox = new JComboBox<>();
    private final JLabel qLabel = new JLabel(), timeLbl = new JLabel("", SwingConstants.RIGHT), progLbl = new JLabel();
    private final JRadioButton[] opts = new JRadioButton[4];
    private final ButtonGroup group = new ButtonGroup();
    private final JProgressBar bar = new JProgressBar();
    private final JButton prev = Theme.button("Previous", Theme.GRAY), next = Theme.button("Next", Theme.PRIMARY),
                          submit = Theme.button("Submit", Theme.OK);
    private List<Question> quiz = new ArrayList<>();
    private final Map<Integer, Character> answers = new HashMap<>();   // question index -> chosen option
    private int idx;
    private volatile boolean running;                                   // shared with timer thread
    private boolean submitted;

    QuizFrame(User user) {
        super("Quiz - " + user.getFullName());
        this.user = user;
        setDefaultCloseOperation(EXIT_ON_CLOSE); setSize(900, 600); setLocationRelativeTo(null);
        add(Theme.header("Welcome, " + user.getFullName(), "Test your knowledge"), BorderLayout.NORTH);
        root.setBackground(Theme.BG);
        root.add(startPanel(), "start"); root.add(quizPanel(), "quiz");
        add(root, BorderLayout.CENTER);
        loadCategories();
    }

    private JPanel startPanel() {
        JPanel card = Theme.card(); card.setLayout(new GridLayout(0, 1, 0, 10));
        JLabel l = new JLabel("Choose a category"); l.setFont(Theme.BODY.deriveFont(Font.BOLD, 18f));
        JButton start = Theme.button("Start Quiz", Theme.PRIMARY), hist = Theme.button("My History", Theme.GRAY),
                out = Theme.button("Logout", Theme.DANGER);
        card.add(l); card.add(catBox); card.add(start); card.add(hist); card.add(out);
        start.addActionListener(e -> startQuiz());
        hist.addActionListener(e -> showHistory());
        out.addActionListener(e -> { running = false; new LoginFrame().setVisible(true); dispose(); });
        JPanel wrap = new JPanel(new GridBagLayout()); wrap.setBackground(Theme.BG); card.setPreferredSize(new Dimension(360, 300));
        wrap.add(card);
        return wrap;
    }

    private JPanel quizPanel() {
        JPanel p = new JPanel(new BorderLayout(0, 12)); p.setBackground(Theme.BG);
        p.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));
        JPanel top = new JPanel(new BorderLayout()); top.setOpaque(false);
        progLbl.setFont(Theme.BODY.deriveFont(Font.BOLD)); timeLbl.setFont(Theme.BODY.deriveFont(Font.BOLD, 18f));
        top.add(progLbl, BorderLayout.WEST); top.add(timeLbl, BorderLayout.EAST); top.add(bar, BorderLayout.SOUTH);

        JPanel card = Theme.card(); card.setLayout(new GridLayout(0, 1, 0, 10));
        qLabel.setFont(Theme.BODY.deriveFont(Font.BOLD, 18f)); card.add(qLabel);
        for (int i = 0; i < opts.length; i++) {
            opts[i] = new JRadioButton(); opts[i].setFont(Theme.BODY); opts[i].setBackground(Color.WHITE);
            group.add(opts[i]); card.add(opts[i]);
        }
        JPanel nav = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0)); nav.setOpaque(false);
        nav.add(prev); nav.add(next); nav.add(submit);
        p.add(top, BorderLayout.NORTH); p.add(card, BorderLayout.CENTER); p.add(nav, BorderLayout.SOUTH);

        prev.addActionListener(e -> { saveCurrent(); show(idx - 1); });
        next.addActionListener(e -> { saveCurrent(); show(idx + 1); });
        submit.addActionListener(e -> {
            saveCurrent();
            int left = quiz.size() - answers.size();
            String msg = left > 0 ? left + " question(s) unanswered. Submit anyway?" : "Submit your answers?";
            if (JOptionPane.showConfirmDialog(this, msg, "Submit", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) submit();
        });
        return p;
    }

    private void loadCategories() {
        new SwingWorker<List<String>, Void>() {
            @Override protected List<String> doInBackground() throws Exception { return Dao.categories(); }
            @Override protected void done() {
                try { for (String c : get()) catBox.addItem(c); } catch (Exception e) { Theme.error(QuizFrame.this, new Exception("Could not load categories")); }
            }
        }.execute();
    }

    private void startQuiz() {
        String cat = (String) catBox.getSelectedItem();
        new SwingWorker<List<Question>, Void>() {
            @Override protected List<Question> doInBackground() throws Exception { return Dao.questions(cat); }
            @Override protected void done() {
                try {
                    List<Question> list = get();
                    if (list.isEmpty()) { JOptionPane.showMessageDialog(QuizFrame.this, "No questions in this category."); return; }
                    Collections.shuffle(list);
                    quiz = list; answers.clear(); submitted = false; bar.setMaximum(list.size());
                    show(0); cards.show(root, "quiz"); startTimer(list.size() * 30);
                } catch (Exception e) { Theme.error(QuizFrame.this, new Exception("Could not load questions")); }
            }
        }.execute();
    }

    private void show(int i) {
        idx = i; Question q = quiz.get(i);
        qLabel.setText("<html><body style='width:640px'>Q" + (i + 1) + ". " + q.getText() + "</body></html>");
        group.clearSelection();
        String[] o = q.getOptions();
        for (int j = 0; j < opts.length; j++) opts[j].setText((char) ('A' + j) + ".   " + o[j]);
        Character a = answers.get(i);
        if (a != null) opts[a - 'A'].setSelected(true);
        prev.setEnabled(i > 0); next.setEnabled(i < quiz.size() - 1);
        bar.setValue(i + 1); progLbl.setText("Question " + (i + 1) + " of " + quiz.size());
    }

    private void saveCurrent() {
        for (int j = 0; j < opts.length; j++) if (opts[j].isSelected()) answers.put(idx, (char) ('A' + j));
    }

    /** MULTITHREADING: countdown runs in its own thread, UI updates go through invokeLater. */
    private void startTimer(int seconds) {
        running = true;
        Thread t = new Thread(() -> {
            for (int left = seconds; running && left >= 0; left--) {
                final int s = left;
                SwingUtilities.invokeLater(() -> {
                    timeLbl.setText(String.format("Time left %02d:%02d", s / 60, s % 60));
                    timeLbl.setForeground(s <= 10 ? Theme.DANGER : Color.BLACK);
                });
                try { Thread.sleep(1000); } catch (InterruptedException e) { return; }
            }
            if (running) SwingUtilities.invokeLater(() -> { saveCurrent(); submit(); });   // time up
        }, "quiz-timer");
        t.setDaemon(true); t.start();
    }

    private void submit() {
        if (submitted) return;
        submitted = true; running = false;
        int score = 0, total = 0;
        for (int i = 0; i < quiz.size(); i++) {
            Question q = quiz.get(i); total += q.getMarks();
            if (q.isCorrect(answers.getOrDefault(i, ' '))) score += q.getMarks();
        }
        try { Dao.saveResult(user.getId(), score, total); } catch (QuizException e) { Theme.error(this, e); }
        FileService.log(user.getUsername() + " scored " + score + "/" + total);
        int pct = total == 0 ? 0 : score * 100 / total;
        String grade;
        switch (pct / 10) {                                    // control statement: switch
            case 10: case 9: grade = "A+  Excellent!"; break;
            case 8: grade = "A  Great job"; break;
            case 7: case 6: grade = "B  Good"; break;
            case 5: grade = "C  Fair"; break;
            default: grade = "Keep practising"; break;
        }
        JOptionPane.showMessageDialog(this, "Score: " + score + " / " + total + "  (" + pct + "%)\n" + grade, "Result", JOptionPane.INFORMATION_MESSAGE);
        cards.show(root, "start");
    }

    private void showHistory() {
        try {
            StringBuilder sb = new StringBuilder(String.format("%-18s %-10s %s%n", "Date", "Score", "Percent"));
            sb.append("-".repeat(40)).append('\n');
            for (Result r : Dao.results(user.getId()))
                sb.append(String.format("%-18s %-10s %d%%%n", r.getTakenAt(), r.getScore() + "/" + r.getTotal(), r.percent()));
            JTextArea ta = new JTextArea(sb.toString(), 14, 40); ta.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14)); ta.setEditable(false);
            JOptionPane.showMessageDialog(this, new JScrollPane(ta), "My History", JOptionPane.PLAIN_MESSAGE);
        } catch (QuizException e) { Theme.error(this, e); }
    }
}
