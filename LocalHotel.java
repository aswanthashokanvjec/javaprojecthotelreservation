import java.io.Console;
import java.sql.*;
import java.util.Arrays;
import java.util.UUID;

/** Local MySQL 8 setup. No secrets are stored in files or command-line arguments. */
public final class LocalHotel {
    private static final String SERVER = "jdbc:mysql://localhost:3306/";
    private static final String OPTIONS = "?sslMode=REQUIRED&connectTimeout=5000&useServerPrepStmts=false";
    private static final String DB = SERVER + "hotel_db" + OPTIONS;
    private static final String APP = "hotel_desktop";
    private static final Console terminal = System.console();

    static String read(String label) {
        char[] value = terminal.readPassword("%s: ", label);
        if (value == null) throw new IllegalArgumentException();
        try {
            if (value.length == 0) throw new IllegalArgumentException();
            return new String(value);
        } finally {
            Arrays.fill(value, '\0');
        }
    }

    static String fresh(String label) {
        String pass = read(label);
        if (pass.length() < 16 || !pass.equals(read("Confirm password"))) {
            throw new IllegalArgumentException();
        }
        return pass;
    }

    static boolean exists(Connection c, String table, String column) throws SQLException {
        String sql = "SELECT 1 FROM information_schema.columns WHERE table_schema='hotel_db' AND table_name=? AND column_name=?";
        try (PreparedStatement s = c.prepareStatement(sql)) {
            s.setString(1, table);
            s.setString(2, column);
            try (ResultSet r = s.executeQuery()) { return r.next(); }
        }
    }

    static void setup() throws SQLException {
        String admin = terminal.readLine("Local MySQL administrator username: ");
        if (admin == null || admin.isBlank()) throw new IllegalArgumentException();
        String old = read("Current administrator password");
        String adminPassword = old;
        try (Connection c = DriverManager.getConnection(SERVER + OPTIONS, admin, old);
             Statement s = c.createStatement()) {
            try (ResultSet r = s.executeQuery("SELECT CURRENT_USER()")) {
                r.next();
                System.out.println("Connected as " + r.getString(1));
            }
            if ("ROTATE".equals(terminal.readLine("Type ROTATE to change this account's password, or Enter if already rotated: "))) {
                String replacement = fresh("New administrator password (save it in your password manager first)");
                if (old.equals(replacement)) throw new IllegalArgumentException();
                try (PreparedStatement change = c.prepareStatement("ALTER USER USER() IDENTIFIED BY ?")) {
                    change.setString(1, replacement);
                    change.executeUpdate();
                }
                adminPassword = replacement;
                System.out.println("Administrator password changed. Update other applications that use this account.");
                try (Connection check = DriverManager.getConnection(SERVER + OPTIONS, admin, replacement)) {
                    if (!check.isValid(5)) throw new SQLException();
                }
                System.out.println("New administrator login verified.");
            }
            if (!"MIGRATE".equals(terminal.readLine("Back up hotel_db first. Type MIGRATE to prepare the schema and local app account: "))) return;
            s.executeUpdate("CREATE DATABASE IF NOT EXISTS hotel_db");
            if (exists(c,"reservations","id") && !exists(c,"reservations","owner_id")) {
                s.executeUpdate("ALTER TABLE hotel_db.reservations ADD COLUMN owner_id INT NULL");
            }
            if (exists(c,"users","password_hash") && exists(c,"users","status")) {
                try (PreparedStatement disable = c.prepareStatement(
                        "UPDATE hotel_db.users SET status='inactive', password_hash=? WHERE LEFT(password_hash,7)='hashed_'")) {
                    disable.setString(1, "reset-required-" + UUID.randomUUID());
                    System.out.println("Legacy accounts disabled and old password values cleared: " + disable.executeUpdate());
                }
            }
            boolean present;
            try (ResultSet r = s.executeQuery("SELECT 1 FROM mysql.user WHERE User='hotel_desktop' AND Host='localhost'")) {
                present = r.next();
            }
            if (present) {
                System.out.println("Existing hotel_desktop account left unchanged. Verify its grants before use.");
                return;
            }
            String pass = fresh("New hotel_desktop password (save separately)");
            if (pass.equals(old) || pass.equals(adminPassword)) throw new IllegalArgumentException();
            try (PreparedStatement create = c.prepareStatement("CREATE USER 'hotel_desktop'@'localhost' IDENTIFIED BY ? REQUIRE SSL")) {
                create.setString(1, pass);
                create.executeUpdate();
            }
            for (String table : new String[]{"users","available_rooms","reservations"}) {
                String permissions = table.equals("reservations") ? "CREATE, SELECT, INSERT, UPDATE" : "CREATE, SELECT, INSERT";
                s.executeUpdate("GRANT " + permissions + " ON hotel_db." + table + " TO 'hotel_desktop'@'localhost'");
            }
            try (Connection check = DriverManager.getConnection(DB, APP, pass)) {
                if (!check.isValid(5)) throw new SQLException();
            }
            System.out.println("Local application login verified.");
        }
    }

    public static void main(String[] args) {
        if (terminal == null) {
            System.err.println("Run from an interactive terminal. No passwords were read.");
            System.exit(1);
        }
        try {
            if (args.length == 1 && args[0].equals("setup")) {
                setup();
            } else if (args.length == 0) {
                String pass = read("hotel_desktop password");
                try (Connection check = DriverManager.getConnection(DB, APP, pass)) {
                    if (!check.isValid(5)) throw new SQLException();
                }
                Database.configureLocal(DB, APP, pass);
                LoginSystem.main(args);
            } else throw new IllegalArgumentException();
        } catch (SQLException e) {
            System.err.println("MySQL operation stopped. Check the driver, TLS, service and account privileges. Error code " + e.getErrorCode());
            System.exit(1);
        } catch (IllegalArgumentException e) {
            System.err.println("Input cancelled or invalid. New passwords must match and have at least 16 characters.");
            System.exit(1);
        }
    }
}
