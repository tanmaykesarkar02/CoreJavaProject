import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/** Interface: anything that can check an answer. */
interface Gradable { boolean isCorrect(char answer); }

/** Abstraction + Encapsulation: base class for all users. */
abstract class User {
    private final int id;
    private final String username, fullName;
    protected User(int id, String username, String fullName) {
        this.id = id; this.username = username; this.fullName = fullName;
    }
    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getFullName() { return fullName; }
    public abstract String role();                       // polymorphism
    @Override public String toString() { return fullName + " (" + role() + ")"; }
}
/** Inheritance. */
class Admin extends User {
    Admin(int id, String u, String f) { super(id, u, f); }
    @Override public String role() { return "ADMIN"; }
}
class Student extends User {
    Student(int id, String u, String f) { super(id, u, f); }
    @Override public String role() { return "STUDENT"; }
}

class Question implements Gradable {
    private final int id, marks;
    private final String category, text;
    private final String[] options;                      // ARRAY
    private final char correct;
    Question(int id, String category, String text, String[] options, char correct, int marks) {
        this.id = id; this.category = category; this.text = text;
        this.options = options.clone(); this.correct = Character.toUpperCase(correct); this.marks = marks;
    }
    public int getId() { return id; }
    public String getCategory() { return category; }
    public String getText() { return text; }
    public String[] getOptions() { return options.clone(); }
    public char getCorrect() { return correct; }
    public int getMarks() { return marks; }
    @Override public boolean isCorrect(char a) { return Character.toUpperCase(a) == correct; }
}

class Result {
    private final int id, score, total;
    private final String username, fullName, takenAt;
    Result(int id, String username, String fullName, int score, int total, String takenAt) {
        this.id = id; this.username = username; this.fullName = fullName;
        this.score = score; this.total = total; this.takenAt = takenAt;
    }
    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getFullName() { return fullName; }
    public int getScore() { return score; }
    public int getTotal() { return total; }
    public String getTakenAt() { return takenAt; }
    public int percent() { return total == 0 ? 0 : score * 100 / total; }
}

/** Custom checked EXCEPTION. */
class QuizException extends Exception {
    QuizException(String msg) { super(msg); }
    QuizException(String msg, Throwable cause) { super(msg, cause); }
}

final class Util {
    private Util() {}
    static String sha256(String s) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            StringBuilder sb = new StringBuilder();
            for (byte b : md.digest(s.getBytes(StandardCharsets.UTF_8))) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (NoSuchAlgorithmException e) { throw new IllegalStateException(e); }
    }
}
