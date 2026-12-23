import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class Database {
    private static final Properties CONFIG = load();

    private Database() { }

    private static Properties load() {
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(Path.of("db.properties"))) {
            p.load(in);
        } catch (IOException e) {
            System.err.println("db.properties tidak ditemukan, memakai pengaturan default.");
        }
        return p;
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                CONFIG.getProperty("db.url",
                        "jdbc:mysql://localhost:3306/thread_db"),
                CONFIG.getProperty("db.user", "root"),
                CONFIG.getProperty("db.password", ""));
    }
}
