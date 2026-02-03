package com.lager.service;

import com.lager.model.HardwareItem;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class WarehouseDAOTest {

    @TempDir
    Path tempDir;

    private Path dbFile;
    private WarehouseDAO dao;

    @BeforeEach
    void setUp() throws Exception {
        dbFile = tempDir.resolve("lager-test.db");
        Files.deleteIfExists(dbFile);

        System.setProperty("lager.db.path", dbFile.toString());
        System.clearProperty("lager.selftest");
        System.clearProperty("lager.debug");

        DatabaseManager.initializeDatabase();
        dao = new WarehouseDAO();
    }

    @AfterEach
    void tearDown() {
        System.clearProperty("lager.db.path");
        System.clearProperty("lager.selftest");
        System.clearProperty("lager.debug");
    }

    @Test
    void createAndFindAll_roundtrip() throws Exception {
        int id = dao.createItem(new HardwareItem("Maus", "PC", "Regal01", 1));
        assertTrue(id > 0);

        List<HardwareItem> all = dao.findAllItems();
        assertEquals(1, all.size());

        HardwareItem it = all.get(0);
        assertEquals(id, it.getId());
        assertEquals("Maus", it.getName());
        assertEquals("PC", it.getCategory());
        assertEquals("Regal01", it.getLocation());
        assertEquals(1, it.getQuantity());
    }

    @Test
    void update_changesAllFields() throws Exception {
        int id = dao.createItem(new HardwareItem("Pendrive", "IT", "RegalA", 5));
        assertNotNull(dao.findById(id));

        boolean ok = dao.updateItem(new HardwareItem(id, "Pendrive32", "Storage", "RegalB", 7));
        assertTrue(ok);

        HardwareItem after = dao.findById(id);
        assertNotNull(after);
        assertEquals("Pendrive32", after.getName());
        assertEquals("Storage", after.getCategory());
        assertEquals("RegalB", after.getLocation());
        assertEquals(7, after.getQuantity());
    }

    @Test
    void delete_removesItem() throws Exception {
        int id = dao.createItem(new HardwareItem("Laptop", "PC", "Schrank1", 2));
        assertNotNull(dao.findById(id));

        assertTrue(dao.deleteItem(id));
        assertNull(dao.findById(id));

        assertFalse(dao.deleteItem(id));
    }
}
