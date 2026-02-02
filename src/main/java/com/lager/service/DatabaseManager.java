package com.lager.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.*;

/**
 * Diese Klasse kümmert sich um die technische Verbindung zur Datenbank.
 */
public class DatabaseManager {

    private static final String APP_DIR_NAME = ".hardware-lager-cli";
    private static final String DB_FILE_NAME = "lager.db";

    private static final String TABLE_NAME = "hardware";
    private static final String TABLE_NEW_NAME = "hardware_new";

    // Schema-Versionierung via PRAGMA user_version (einfach, deterministisch)
    private static final int SCHEMA_VERSION = 1;

    // Ziel-Schema mit Constraints (IHK-tauglich: Datenintegrität)
    private static final String CREATE_TABLE_SQL = "CREATE TABLE IF NOT EXISTS " + TABLE_NAME + " (" +
            " id INTEGER PRIMARY KEY AUTOINCREMENT," +
            " name TEXT NOT NULL CHECK (length(trim(name)) > 0)," +
            " category TEXT NOT NULL CHECK (length(trim(category)) > 0)," +
            " quantity INTEGER NOT NULL CHECK (quantity >= 0)" +
            ");";

    private DatabaseManager() {
        // Utility class
    }

    /**
     * Liefert den stabilen Pfad zur DB-Datei (unabhängig vom aktuellen Working
     * Directory).
     *
     * Override möglich via:
     * - JVM Property: -Dlager.db.path=...
     * - Environment: LAGER_DB_PATH=...
     *
     * Wenn ein Verzeichnis angegeben wird, wird automatisch "lager.db" verwendet.
     */
    public static Path resolveDbPath() {
        String override = System.getProperty("lager.db.path");
        if (override == null || override.isBlank()) {
            override = System.getenv("LAGER_DB_PATH");
        }

        if (override != null && !override.isBlank()) {
            Path p = Paths.get(override.trim());
            String fileName = p.getFileName() != null ? p.getFileName().toString().toLowerCase() : "";

            boolean looksLikeFile = fileName.endsWith(".db")
                    || fileName.endsWith(".sqlite")
                    || fileName.endsWith(".sqlite3");

            if (!looksLikeFile) {
                p = p.resolve(DB_FILE_NAME);
            }
            return p.toAbsolutePath().normalize();
        }

        return Paths.get(System.getProperty("user.home"), APP_DIR_NAME, DB_FILE_NAME);
    }

    private static String buildJdbcUrl(Path dbPath) {
        // SQLite JDBC akzeptiert unter Windows zuverlässiger "C:/..." als "C:\\...".
        String normalized = dbPath.toAbsolutePath().toString().replace('\\', '/');
        return "jdbc:sqlite:" + normalized;
    }

    public static Connection connect() throws SQLException {
        Path dbPath = resolveDbPath();
        try {
            Path parent = dbPath.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
        } catch (IOException e) {
            throw new SQLException("Konnte DB-Verzeichnis nicht erstellen: " + dbPath.getParent(), e);
        }
        return DriverManager.getConnection(buildJdbcUrl(dbPath));
    }

    /**
     * Erstellt die Tabelle, falls sie noch nicht existiert.
     * Migration wird nur durchgeführt, wenn sie tatsächlich nötig ist (idempotent).
     */
    public static void initializeDatabase() throws SQLException {
        try (Connection conn = connect();
                Statement stmt = conn.createStatement()) {

            stmt.execute("PRAGMA foreign_keys = ON");

            int userVersion = getUserVersion(conn);
            debug("user_version=" + userVersion);

            boolean tableExists = tableExists(conn, TABLE_NAME);

            if (!tableExists) {
                debug("table not found -> creating with constraints");
                stmt.execute(CREATE_TABLE_SQL);
                setUserVersion(conn, SCHEMA_VERSION);
                return;
            }

            boolean constrained = isConstrainedSchema(conn);
            debug("schema constrained=" + constrained);

            if (userVersion >= SCHEMA_VERSION) {
                debug("schema version ok -> no migration");
                return;
            }

            // user_version < SCHEMA_VERSION: nur dann anfassen
            if (!constrained) {
                debug("migration required -> running migration");
                migrateToConstrainedSchema(conn);
            } else {
                debug("constraints already present -> skip migration, set version only");
            }

            setUserVersion(conn, SCHEMA_VERSION);
        }
    }

    /**
     * Optionaler DB-Selftest: aktivierbar via -Dlager.selftest=true
     * Prüft, ob Constraints wirklich greifen (Blank/Negativ muss scheitern) UND ob
     * user_version gesetzt ist.
     */
    public static void runSelfTestIfEnabled() throws SQLException {
        if (!Boolean.getBoolean("lager.selftest")) {
            return;
        }

        try (Connection conn = connect()) {
            int v = getUserVersion(conn);
            if (v < SCHEMA_VERSION) {
                throw new SQLException("DB Selftest: user_version < " + SCHEMA_VERSION + " (ist " + v + ")");
            }

            conn.setAutoCommit(false);
            try {
                assertFails(conn, "INSERT INTO " + TABLE_NAME + "(name, category, quantity) VALUES('', 'X', 1)");
                assertFails(conn, "INSERT INTO " + TABLE_NAME + "(name, category, quantity) VALUES('X', '', 1)");
                assertFails(conn, "INSERT INTO " + TABLE_NAME + "(name, category, quantity) VALUES('X', 'Y', -1)");
            } finally {
                conn.rollback(); // garantiert keine Testdaten
                conn.setAutoCommit(true);
            }
        }
    }

    private static void assertFails(Connection conn, String sql) throws SQLException {
        try (Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(sql);
        } catch (SQLException expected) {
            return; // ok: sollte fehlschlagen
        }
        throw new SQLException("DB Selftest fehlgeschlagen: Statement hätte scheitern müssen, lief aber durch: " + sql);
    }

    private static boolean tableExists(Connection conn, String tableName) throws SQLException {
        String sql = "SELECT name FROM sqlite_master WHERE type='table' AND name=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tableName);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private static boolean isConstrainedSchema(Connection conn) throws SQLException {
        String sql = "SELECT sql FROM sqlite_master WHERE type='table' AND name=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, TABLE_NAME);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return false;
                }
                String ddl = rs.getString(1);
                if (ddl == null) {
                    return false;
                }
                String d = ddl.toLowerCase().replaceAll("\\s+", " ").trim();

                // sehr bewusst "contains"-Checks: deterministisch, robust genug für dieses
                // Projekt
                return d.contains("name text not null")
                        && d.contains("category text not null")
                        && d.contains("quantity integer not null")
                        && d.contains("check (length(trim(name)) > 0)")
                        && d.contains("check (length(trim(category)) > 0)")
                        && d.contains("check (quantity >= 0)");
            }
        }
    }

    private static int getUserVersion(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery("PRAGMA user_version")) {
            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        }
    }

    private static void setUserVersion(Connection conn, int version) throws SQLException {
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA user_version = " + version);
        }
        debug("user_version set to " + version);
    }

    private static void migrateToConstrainedSchema(Connection conn) throws SQLException {
        // Simpel, deterministisch, ohne Magie: recreate + copy + drop + rename.
        // Für dieses Projekt gibt's keine Indizes/Trigger, daher safe.
        conn.setAutoCommit(false);

        try (Statement stmt = conn.createStatement()) {
            stmt.execute("DROP TABLE IF EXISTS " + TABLE_NEW_NAME);

            String createNew = "CREATE TABLE " + TABLE_NEW_NAME + " (" +
                    " id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    " name TEXT NOT NULL CHECK (length(trim(name)) > 0)," +
                    " category TEXT NOT NULL CHECK (length(trim(category)) > 0)," +
                    " quantity INTEGER NOT NULL CHECK (quantity >= 0)" +
                    ");";
            stmt.execute(createNew);

            // Copy + Normalisierung: NULL/blank abfangen, negative/NULL Menge -> 0
            String copy = "INSERT INTO " + TABLE_NEW_NAME + "(id, name, category, quantity) " +
                    "SELECT " +
                    " id, " +
                    " COALESCE(NULLIF(TRIM(name), ''), 'Unbenannt') AS name, " +
                    " COALESCE(NULLIF(TRIM(category), ''), 'Unbekannt') AS category, " +
                    " CASE " +
                    "   WHEN quantity IS NULL THEN 0 " +
                    "   WHEN quantity < 0 THEN 0 " +
                    "   ELSE quantity " +
                    " END AS quantity " +
                    "FROM " + TABLE_NAME + ";";
            stmt.executeUpdate(copy);

            stmt.execute("DROP TABLE " + TABLE_NAME);
            stmt.execute("ALTER TABLE " + TABLE_NEW_NAME + " RENAME TO " + TABLE_NAME);

            conn.commit();
        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException ignored) {
                // egal
            }
            throw e;
        } finally {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException ignored) {
                // egal
            }
        }
    }

    private static void debug(String msg) {
        if (Boolean.getBoolean("lager.debug")) {
            System.out.println("[DB][DEBUG] " + msg);
        }
    }
}
