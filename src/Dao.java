import java.sql.*;
import java.util.*;

/** All MySQL access (JDBC). Edit USER / PASS below. */
final class Dao {
    private static final String URL =
        "jdbc:mysql://localhost:3306/quizdb?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String USER = "root", PASS = "root";
    private Dao() {}

    static Connection conn() throws QuizException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            return DriverManager.getConnection(URL, USER, PASS);

        } catch (ClassNotFoundException e) {
            throw new QuizException(
                    "MySQL JDBC Driver not found. Check mysql-connector-j-9.0.0.jar",
                    e
            );

        } catch (SQLException e) {
            throw new QuizException(
                    "Cannot connect to MySQL: " + e.getMessage(),
                    e
            );
        }
    }

    /** Creates default admin (admin / admin123) on first run. */
    static void init() throws QuizException {
        try (Connection c = conn();
             PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM users WHERE username='admin'");
             ResultSet rs = ps.executeQuery()) {
            if (rs.next() && rs.getInt(1) == 0) register("admin", "admin123", "Administrator", "ADMIN");
        } catch (SQLException e) { throw new QuizException("Database error: " + e.getMessage(), e); }
    }

    static void register(String user, String pass, String name, String role) throws QuizException {
        if (user.isEmpty() || pass.length() < 4 || name.isEmpty())
            throw new QuizException("Fill all fields (password min 4 chars).");
        String sql = "INSERT INTO users(username,password,full_name,role) VALUES(?,?,?,?)";
        try (Connection c = conn(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, user); ps.setString(2, Util.sha256(pass)); ps.setString(3, name); ps.setString(4, role);
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) { throw new QuizException("Username already exists.");
        } catch (SQLException e) { throw new QuizException("Register failed: " + e.getMessage(), e); }
    }

    static User login(String user, String pass) throws QuizException {
        String sql = "SELECT id,full_name,role FROM users WHERE username=? AND password=?";
        try (Connection c = conn(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, user); ps.setString(2, Util.sha256(pass));
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) throw new QuizException("Invalid username or password.");
                return "ADMIN".equals(rs.getString("role"))
                    ? new Admin(rs.getInt(1), user, rs.getString(2))
                    : new Student(rs.getInt(1), user, rs.getString(2));
            }
        } catch (SQLException e) { throw new QuizException("Login failed: " + e.getMessage(), e); }
    }

    static List<Question> questions(String category) throws QuizException {
        boolean all = category == null || category.equals("All");
        String sql = "SELECT * FROM questions" + (all ? "" : " WHERE category=?") + " ORDER BY id";
        List<Question> list = new ArrayList<>();
        try (Connection c = conn(); PreparedStatement ps = c.prepareStatement(sql)) {
            if (!all) ps.setString(1, category);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(new Question(rs.getInt("id"), rs.getString("category"), rs.getString("q_text"),
                    new String[]{rs.getString("opt_a"), rs.getString("opt_b"), rs.getString("opt_c"), rs.getString("opt_d")},
                    rs.getString("correct").charAt(0), rs.getInt("marks")));
            }
        } catch (SQLException e) { throw new QuizException("Could not load questions: " + e.getMessage(), e); }
        return list;
    }

    static List<String> categories() throws QuizException {
        List<String> list = new ArrayList<>(List.of("All"));
        try (Connection c = conn(); Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT DISTINCT category FROM questions ORDER BY category")) {
            while (rs.next()) list.add(rs.getString(1));
        } catch (SQLException e) { throw new QuizException("Could not load categories.", e); }
        return list;
    }

    static void saveQuestion(Question q, boolean isNew) throws QuizException {
        String sql = isNew
            ? "INSERT INTO questions(category,q_text,opt_a,opt_b,opt_c,opt_d,correct,marks) VALUES(?,?,?,?,?,?,?,?)"
            : "UPDATE questions SET category=?,q_text=?,opt_a=?,opt_b=?,opt_c=?,opt_d=?,correct=?,marks=? WHERE id=?";
        try (Connection c = conn(); PreparedStatement ps = c.prepareStatement(sql)) {
            String[] o = q.getOptions();
            ps.setString(1, q.getCategory()); ps.setString(2, q.getText());
            for (int i = 0; i < 4; i++) ps.setString(3 + i, o[i]);
            ps.setString(7, String.valueOf(q.getCorrect())); ps.setInt(8, q.getMarks());
            if (!isNew) ps.setInt(9, q.getId());
            ps.executeUpdate();
        } catch (SQLException e) { throw new QuizException("Save failed: " + e.getMessage(), e); }
    }

    static void deleteQuestion(int id) throws QuizException {
        try (Connection c = conn(); PreparedStatement ps = c.prepareStatement("DELETE FROM questions WHERE id=?")) {
            ps.setInt(1, id); ps.executeUpdate();
        } catch (SQLException e) { throw new QuizException("Delete failed: " + e.getMessage(), e); }
    }

    static void saveResult(int userId, int score, int total) throws QuizException {
        try (Connection c = conn();
             PreparedStatement ps = c.prepareStatement("INSERT INTO results(user_id,score,total) VALUES(?,?,?)")) {
            ps.setInt(1, userId); ps.setInt(2, score); ps.setInt(3, total); ps.executeUpdate();
        } catch (SQLException e) { throw new QuizException("Could not save result.", e); }
    }

    /** userId == null -> all results (admin). */
    static List<Result> results(Integer userId) throws QuizException {
        String sql = "SELECT r.id,u.username,u.full_name,r.score,r.total,r.taken_at FROM results r "
            + "JOIN users u ON u.id=r.user_id" + (userId == null ? "" : " WHERE u.id=?") + " ORDER BY r.taken_at DESC";
        List<Result> list = new ArrayList<>();
        try (Connection c = conn(); PreparedStatement ps = c.prepareStatement(sql)) {
            if (userId != null) ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(new Result(rs.getInt(1), rs.getString(2), rs.getString(3),
                    rs.getInt(4), rs.getInt(5), rs.getTimestamp(6).toString().substring(0, 16)));
            }
        } catch (SQLException e) { throw new QuizException("Could not load results.", e); }
        return list;
    }
}
