package com.lager;

import com.lager.model.HardwareItem;
import com.lager.service.DatabaseManager;
import com.lager.service.WarehouseDAO;
import com.lager.ui.ConsolePrinter;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public class Main {

    private static final String APP_TITLE = "=== Hardware-Lager v1.0 (SQL Edition) ===";

    public static void main(String[] args) {
        if (!initializeDatabaseOrExit()) {
            return;
        }

        WarehouseDAO dao = new WarehouseDAO();
        ConsolePrinter.info(APP_TITLE);

        try (Scanner scanner = new Scanner(System.in)) {
            runMenuLoop(scanner, dao);
        }
    }

    private static boolean initializeDatabaseOrExit() {
        try {
            DatabaseManager.initializeDatabase();
            ConsolePrinter.info("[DB] Datenbank bereit. Pfad: " + DatabaseManager.resolveDbPath());
            return true;
        } catch (SQLException e) {
            ConsolePrinter.dbError("Datenbank konnte nicht initialisiert werden.", e);
            return false;
        }
    }

    private static void runMenuLoop(Scanner scanner, WarehouseDAO dao) {
        boolean running = true;

        while (running) {
            printMenu();
            String choice = readLine(scanner, "Auswahl: ");

            switch (choice) {
                case "1" -> handleCreateItem(scanner, dao);
                case "2" -> handleListItems(dao);
                case "3" -> running = handleExit();
                default -> ConsolePrinter.error("Ungültige Eingabe.");
            }
        }
    }

    private static void printMenu() {
        ConsolePrinter.info("");
        ConsolePrinter.info("--- Menu ---");
        ConsolePrinter.info("1. Neuen Artikel anlegen");
        ConsolePrinter.info("2. Lagerbestand anzeigen");
        ConsolePrinter.info("3. Beenden");
    }

    private static void handleCreateItem(Scanner scanner, WarehouseDAO dao) {
        String name = readLine(scanner, "Name (z.B. HDMI-Kabel): ");
        String category = readLine(scanner, "Kategorie (z.B. Kabel): ");
        Integer quantity = readInt(scanner, "Menge: ");

        if (quantity == null) {
            return;
        }

        HardwareItem newItem = new HardwareItem(name, category, quantity);

        try {
            int id = dao.createItem(newItem);
            if (id > 0) {
                ConsolePrinter.success("Artikel gespeichert (ID " + id + "): " + name);
            } else {
                ConsolePrinter.success("Artikel gespeichert: " + name);
            }
        } catch (SQLException e) {
            ConsolePrinter.dbError("Fehler beim Speichern des Artikels.", e);
        }
    }

    private static void handleListItems(WarehouseDAO dao) {
        try {
            List<HardwareItem> items = dao.findAllItems();

            ConsolePrinter.info("");
            ConsolePrinter.info("--- LAGERBESTAND ---");

            if (items.isEmpty()) {
                ConsolePrinter.info("(Lager ist leer)");
                return;
            }

            for (HardwareItem item : items) {
                ConsolePrinter.info(item.toString());
            }
        } catch (SQLException e) {
            ConsolePrinter.dbError("Fehler beim Lesen des Lagerbestands.", e);
        }
    }

    private static boolean handleExit() {
        ConsolePrinter.info("Programm beendet.");
        return false;
    }

    private static String readLine(Scanner scanner, String prompt) {
        ConsolePrinter.prompt(prompt);
        return scanner.nextLine().trim();
    }

    private static Integer readInt(Scanner scanner, String prompt) {
        String raw = readLine(scanner, prompt);

        if (raw.isBlank()) {
            ConsolePrinter.error("Bitte eine Zahl eingeben.");
            return null;
        }

        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException e) {
            ConsolePrinter.error("Bitte eine gültige Zahl eingeben.");
            return null;
        }
    }
}
