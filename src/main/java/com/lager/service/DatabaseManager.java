package com.lager.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Diese Klasse kümmert sich um die technische Verbindung zur Datenbank.
 */
public class DatabaseManager {

    private static final String APP_DIR_NAME = ".hardware-lager-cli";
    private static final String DB_FILE_NAME = "lager.db";

    private DatabaseManager() {
        // Utility class
    }

    /**
     * Liefert den stabilen Pfad zur DB-Datei (unabhängig vom aktuellen Working Directory).
     *
     * Override möglich via:
     * - JVM Property: -Dlager.db.path=...
     * - Environment:  LAGER_DB_PATH=...
     *
     * Wenn ein Verzeichnis angegeben wird, wird automatisch "lager.db" verwendet.
     *
     * Windows: C:\Users\<user>\.hardware-lager-cli\lager.db
     * Linux/macOS: ~/.hardware-lager-cli/lager.db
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
     * Das ist SQL-Code (CREATE TABLE...).
     */
    public static void initializeDatabase() throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS hardware (" +
                " id INTEGER PRIMARY KEY AUTOINCREMENT," +
                " name TEXT NOT NULL," +
                " category TEXT," +
                " quantity INTEGER" +
                ");";

        try (Connection conn = connect();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        }
    }
}
