import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.*;

/** Java I/O: CSV export, question import, activity log. */
final class FileService {
    private FileService() {}

    static void exportResults(File f, List<Result> list) throws QuizException {
        try (BufferedWriter w = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(f), StandardCharsets.UTF_8))) {
            w.write("ID,Username,Name,Score,Total,Percent,Date"); w.newLine();
            for (Result r : list) {
                w.write(String.join(",", String.valueOf(r.getId()), r.getUsername(), "\"" + r.getFullName() + "\"",
                    String.valueOf(r.getScore()), String.valueOf(r.getTotal()), r.percent() + "%", r.getTakenAt()));
                w.newLine();
            }
        } catch (IOException e) { throw new QuizException("Export failed: " + e.getMessage(), e); }
    }

    /** Line format: category|question|A|B|C|D|correct(A-D)|marks   ('#' = comment). */
    static List<Question> importQuestions(File f) throws QuizException {
        List<Question> list = new ArrayList<>();
        try (BufferedReader r = new BufferedReader(new FileReader(f, StandardCharsets.UTF_8))) {
            String line; int n = 0;
            while ((line = r.readLine()) != null) {
                n++;
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                String[] p = line.split("\\|");
                if (p.length != 8) throw new QuizException("Line " + n + ": expected 8 fields, found " + p.length);
                try {
                    list.add(new Question(0, p[0].trim(), p[1].trim(),
                        new String[]{p[2].trim(), p[3].trim(), p[4].trim(), p[5].trim()},
                        p[6].trim().charAt(0), Integer.parseInt(p[7].trim())));
                } catch (NumberFormatException e) { throw new QuizException("Line " + n + ": marks must be a number"); }
            }
        } catch (IOException e) { throw new QuizException("Import failed: " + e.getMessage(), e); }
        return list;
    }

    /** Thread-safe append to quiz.log (called from UI and timer threads). */
    static synchronized void log(String msg) {
        try (PrintWriter pw = new PrintWriter(new FileWriter("quiz.log", true))) {
            pw.println(LocalDateTime.now().withNano(0) + "  " + msg);
        } catch (IOException ignored) { /* logging must never crash the app */ }
    }
}
