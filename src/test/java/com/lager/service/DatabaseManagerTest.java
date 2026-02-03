package com.lager.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class DatabaseManagerTest {

    @TempDir
    Path tempDir;

    private Path dbFile;

    @BeforeEach
    void setUp() throws Exception {
        dbFile = tempDir.resolve("lager-test.db");
        Files.deleteIfExists(dbFile);

        System.setProperty("lager.db.path", dbFile.toString());
        System.clearProperty("lager.selftest");
        System.clearProperty("lager.debug");
    }

    @AfterEach
    void tearDown() {
        System.clearProperty("lager.db.path");
        System.clearProperty("lager.selftest");
        System.clearProperty("lager.debug");
    }

    @Test
    void initialize_setsSchemaVersionAndCreatesColumns() throws Exception {
        DatabaseManager.initializeDatabase();

        assertEquals(2, readUserVersion(), "user_version muss 2 sein (Schema v2)");

        Set<String> cols = readColumnNames("hardware");
        assertTrue(cols.contains("id"));
        assertTrue(cols.contains("name"));
        assertTrue(cols.contains("category"));
        assertTrue(cols.contains("location"));
        assertTrue(cols.contains("quantity"));
    }

    @Test
    void selfTest_passesWhenEnabled() throws Exception {
        System.setProperty("lager.selftest", "true");
        DatabaseManager.initializeDatabase();
        assertDoesNotThrow(DatabaseManager::runSelfTestIfEnabled);
    }

    @Test
    void constraints_rejectInvalidData() throws Exception {
        DatabaseManager.initializeDatabase();

        try (Connection conn = DatabaseManager.connect()) {
            assertThrows(SQLException.class, () -> exec(conn,
                    "INSERT INTO hardware(name, category, location, quantity) VALUES('', 'X', 'Y', 1)"));

            assertThrows(SQLException.class, () -> exec(conn,
                    "INSERT INTO hardware(name, category, location, quantity) VALUES('X', '', 'Y', 1)"));

            assertThrows(SQLException.class, () -> exec(conn,
                    "INSERT INTO hardware(name, category, location, quantity) VALUES('X', 'Y', '', 1)"));

            assertThrows(SQLException.class, () -> exec(conn,
                    "INSERT INTO hardware(name, category, location, quantity) VALUES('X', 'Y', 'Z', -1)"));
        }
    }

    private static void exec(Connection conn, String sql) throws SQLException {
        try (Statement st = conn.createStatement()) {
            st.executeUpdate(sql);
        }
    }

    private int readUserVersion() throws Exception {
        try (Connection conn = DatabaseManager.connect();
                Statement st = conn.createStatement();
                ResultSet rs = st.executeQuery("PRAGMA user_version")) {
            assertTrue(rs.next());
            return rs.getInt(1);
        }
    }

    private Set<String> readColumnNames(String table) throws Exception {
        Set<String> cols = new HashSet<>();
        try (Connection conn = DatabaseManager.connect();
                Statement st = conn.createStatement();
                ResultSet rs = st.executeQuery("PRAGMA table_info(" + table + ")")) {
            while (rs.next()) {
                cols.add(rs.getString("name").toLowerCase());
            }
        }
        return cols;
    }
}
