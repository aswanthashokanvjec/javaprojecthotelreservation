import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

final class Database {
    private Database() {}
    private static volatile java.util.Properties local;

    static void configureLocal(String url, String user, String password) {
        java.util.Properties settings = new java.util.Properties();
        settings.setProperty("HOTEL_DB_URL", url);
        settings.setProperty("HOTEL_DB_USER", user);
        settings.setProperty("HOTEL_DB_PASSWORD", password);
        local = settings;
    }

    private static String required(String name) throws SQLException {
        String value = local == null ? System.getenv(name) : local.getProperty(name);
        if (value == null || value.isBlank()) throw new SQLException("Missing " + name);
        return value;
    }

    static Connection open() throws SQLException {
        return DriverManager.getConnection(required("HOTEL_DB_URL"),
                required("HOTEL_DB_USER"), required("HOTEL_DB_PASSWORD"));
    }
}
