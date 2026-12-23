import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class StudentDAO {

    public List<Student> search(String keyword) throws SQLException {
        String sql = "SELECT id, nim, name, major, gpa FROM students "
                   + "WHERE nim LIKE ? OR name LIKE ? OR major LIKE ? ORDER BY id DESC";
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            String like = "%" + keyword + "%";
            ps.setString(1, like);
            ps.setString(2, like);
            ps.setString(3, like);
            try (ResultSet rs = ps.executeQuery()) {
                List<Student> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(new Student(rs.getInt("id"), rs.getString("nim"),
                            rs.getString("name"), rs.getString("major"), rs.getDouble("gpa")));
                }
                return list;
            }
        }
    }

    public void insert(Student s) throws SQLException {
        inTransaction(con -> {
            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO students (nim, name, major, gpa) VALUES (?, ?, ?, ?)")) {
                bind(ps, s);
                ps.executeUpdate();
            }
            log(con, "INSERT", s.nim());
        });
    }

    public void update(Student s) throws SQLException {
        inTransaction(con -> {
            try (PreparedStatement ps = con.prepareStatement(
                    "UPDATE students SET nim = ?, name = ?, major = ?, gpa = ? WHERE id = ?")) {
                bind(ps, s);
                ps.setInt(5, s.id());
                requireOneRow(ps.executeUpdate());
            }
            log(con, "UPDATE", s.nim());
        });
    }

    public void delete(Student s) throws SQLException {
        inTransaction(con -> {
            try (PreparedStatement ps = con.prepareStatement("DELETE FROM students WHERE id = ?")) {
                ps.setInt(1, s.id());
                requireOneRow(ps.executeUpdate());
            }
            log(con, "DELETE", s.nim());
        });
    }

    @FunctionalInterface
    private interface SqlWork {
        void run(Connection con) throws SQLException;
    }

    private void inTransaction(SqlWork work) throws SQLException {
        try (Connection con = Database.getConnection()) {
            con.setAutoCommit(false);
            try {
                work.run(con);
                con.commit();
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        }
    }

    private void bind(PreparedStatement ps, Student s) throws SQLException {
        ps.setString(1, s.nim());
        ps.setString(2, s.name());
        ps.setString(3, s.major());
        ps.setDouble(4, s.gpa());
    }

    private void log(Connection con, String action, String nim) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "INSERT INTO activity_log (action, nim) VALUES (?, ?)")) {
            ps.setString(1, action);
            ps.setString(2, nim);
            ps.executeUpdate();
        }
    }

    private void requireOneRow(int rows) throws SQLException {
        if (rows != 1) {
            throw new SQLException("Data sudah tidak ada. Klik Refresh.");
        }
    }
}
