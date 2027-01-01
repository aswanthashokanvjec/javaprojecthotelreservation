import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

final class Database {
    private Database() {}

    private static String required(String name) throws SQLException {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) throw new SQLException("Missing " + name);
        return value;
    }

    static Connection open() throws SQLException {
        return DriverManager.getConnection(required("HOTEL_DB_URL"),
                required("HOTEL_DB_USER"), required("HOTEL_DB_PASSWORD"));
    }
}
