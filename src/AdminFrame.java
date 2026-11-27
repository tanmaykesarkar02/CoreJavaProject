import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.util.*;
import java.util.List;

class AdminFrame extends JFrame {
    private final DefaultTableModel qModel = new DefaultTableModel(new String[]{"ID", "Category", "Question", "Answer", "Marks"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final DefaultTableModel rModel = new DefaultTableModel(new String[]{"ID", "Username", "Name", "Score", "Percent", "Date"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable qTable = new JTable(qModel), rTable = new JTable(rModel);
    private List<Question> questions = new ArrayList<>();
    private List<Result> results = new ArrayList<>();

    AdminFrame(User admin) {
        super("Admin Dashboard");
        setDefaultCloseOperation(EXIT_ON_CLOSE); setSize(980, 620); setLocationRelativeTo(null);
        add(Theme.header("Admin Dashboard", "Welcome, " + admin.getFullName()), BorderLayout.NORTH);
        Theme.style(qTable); Theme.style(rTable);

        JTabbedPane tabs = new JTabbedPane(); tabs.setFont(Theme.BODY);
        tabs.addTab("Questions", questionTab());
        tabs.addTab("Results", resultTab());
        add(tabs, BorderLayout.CENTER);

        JButton logout = Theme.button("Logout", Theme.GRAY);
        logout.addActionListener(e -> { new LoginFrame().setVisible(true); dispose(); });
        JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT)); south.add(logout);
        add(south, BorderLayout.SOUTH);
        reload();
    }

    private JPanel questionTab() {
        JButton add = Theme.button("Add", Theme.OK), edit = Theme.button("Edit", Theme.PRIMARY),
                del = Theme.button("Delete", Theme.DANGER), imp = Theme.button("Import .txt", Theme.GRAY);
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        bar.add(add); bar.add(edit); bar.add(del); bar.add(imp);
        add.addActionListener(e -> { Question q = ask(null); if (q != null) save(q, true); });
        edit.addActionListener(e -> {
            int r = qTable.getSelectedRow();
            if (r < 0) { JOptionPane.showMessageDialog(this, "Select a question first."); return; }
            Question q = ask(questions.get(r)); if (q != null) save(q, false);
        });
        del.addActionListener(e -> {
            int r = qTable.getSelectedRow(); if (r < 0) return;
            if (JOptionPane.showConfirmDialog(this, "Delete this question?", "Confirm", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
            try { Dao.deleteQuestion(questions.get(r).getId()); reload(); } catch (QuizException ex) { Theme.error(this, ex); }
        });
        imp.addActionListener(e -> importFile());
        JPanel p = new JPanel(new BorderLayout()); p.add(bar, BorderLayout.NORTH); p.add(new JScrollPane(qTable));
        qTable.getColumnModel().getColumn(2).setPreferredWidth(450);
        return p;
    }

    private JPanel resultTab() {
        JButton exp = Theme.button("Export CSV", Theme.PRIMARY), ref = Theme.button("Refresh", Theme.GRAY);
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10)); bar.add(exp); bar.add(ref);
        ref.addActionListener(e -> reload());
        exp.addActionListener(e -> {
            JFileChooser fc = new JFileChooser(); fc.setSelectedFile(new File("results.csv"));
            if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
            try { FileService.exportResults(fc.getSelectedFile(), results);
                  JOptionPane.showMessageDialog(this, "Exported " + results.size() + " rows."); }
            catch (QuizException ex) { Theme.error(this, ex); }
        });
        JPanel p = new JPanel(new BorderLayout()); p.add(bar, BorderLayout.NORTH); p.add(new JScrollPane(rTable));
        return p;
    }

    /** MULTITHREADING: DB work runs off the Swing thread via SwingWorker. */
    private void reload() {
        new SwingWorker<Void, Void>() {
            List<Question> q; List<Result> r; QuizException err;
            @Override protected Void doInBackground() {
                try { q = Dao.questions(null); r = Dao.results(null); } catch (QuizException e) { err = e; }
                return null;
            }
            @Override protected void done() {
                if (err != null) { Theme.error(AdminFrame.this, err); return; }
                questions = q; results = r;
                qModel.setRowCount(0); rModel.setRowCount(0);
                for (Question x : q) qModel.addRow(new Object[]{x.getId(), x.getCategory(), x.getText(), x.getCorrect(), x.getMarks()});
                for (Result x : r) rModel.addRow(new Object[]{x.getId(), x.getUsername(), x.getFullName(),
                    x.getScore() + "/" + x.getTotal(), x.percent() + "%", x.getTakenAt()});
            }
        }.execute();
    }

    private void save(Question q, boolean isNew) {
        try { Dao.saveQuestion(q, isNew); FileService.log("Question " + (isNew ? "added" : "updated")); reload(); }
        catch (QuizException ex) { Theme.error(this, ex); }
    }

    private void importFile() {
        JFileChooser fc = new JFileChooser(new File("."));
        if (fc.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try {
            List<Question> list = FileService.importQuestions(fc.getSelectedFile());
            for (Question q : list) Dao.saveQuestion(q, true);
            JOptionPane.showMessageDialog(this, "Imported " + list.size() + " questions.");
            reload();
        } catch (QuizException ex) { Theme.error(this, ex); }
    }

    /** Add/Edit dialog. Returns null if cancelled or invalid. */
    private Question ask(Question q) {
        JTextField cat = new JTextField(q == null ? "" : q.getCategory()), text = new JTextField(q == null ? "" : q.getText(), 30);
        JTextField[] opt = new JTextField[4];
        JPanel p = new JPanel(new GridLayout(0, 2, 8, 8));
        p.add(new JLabel("Category")); p.add(cat); p.add(new JLabel("Question")); p.add(text);
        for (int i = 0; i < opt.length; i++) {
            opt[i] = new JTextField(q == null ? "" : q.getOptions()[i]);
            p.add(new JLabel("Option " + (char) ('A' + i))); p.add(opt[i]);
        }
        JComboBox<String> ans = new JComboBox<>(new String[]{"A", "B", "C", "D"});
        if (q != null) ans.setSelectedIndex(q.getCorrect() - 'A');
        JSpinner marks = new JSpinner(new SpinnerNumberModel(q == null ? 1 : q.getMarks(), 1, 10, 1));
        p.add(new JLabel("Correct answer")); p.add(ans); p.add(new JLabel("Marks")); p.add(marks);

        if (JOptionPane.showConfirmDialog(this, p, q == null ? "Add question" : "Edit question",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return null;
        String[] o = new String[4];
        for (int i = 0; i < 4; i++) o[i] = opt[i].getText().trim();
        if (cat.getText().isBlank() || text.getText().isBlank() || Arrays.asList(o).contains("")) {
            JOptionPane.showMessageDialog(this, "All fields are required."); return null;
        }
        return new Question(q == null ? 0 : q.getId(), cat.getText().trim(), text.getText().trim(), o,
            ((String) ans.getSelectedItem()).charAt(0), (Integer) marks.getValue());
    }
}
