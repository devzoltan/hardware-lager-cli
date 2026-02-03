package com.lager;

import com.lager.model.HardwareItem;
import com.lager.service.DatabaseManager;
import com.lager.service.WarehouseDAO;
import com.lager.ui.ConsolePrinter;

import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public class Main {

    private static final String APP_TITLE = "=== Hardware-Lager v1.0.0 (SQL Edition) ===";

    public static void main(String[] args) {
        if (!initializeDatabaseOrExit()) {
            return;
        }

        WarehouseDAO dao = new WarehouseDAO();
        ConsolePrinter.info(APP_TITLE);

        try (Scanner scanner = createScanner()) {
            runMenuLoop(scanner, dao);
        }
    }

    private static Scanner createScanner() {
        boolean forceUtf8 = Boolean.getBoolean("lager.forceUtf8");
        Charset cs = forceUtf8 ? StandardCharsets.UTF_8 : Charset.defaultCharset();
        return new Scanner(new InputStreamReader(System.in, cs));
    }

    private static boolean initializeDatabaseOrExit() {
        try {
            DatabaseManager.initializeDatabase();
            DatabaseManager.runSelfTestIfEnabled();

            ConsolePrinter.info("[DB] Datenbank bereit. Pfad: " + DatabaseManager.resolveDbPath());

            if (Boolean.getBoolean("lager.selftest")) {
                ConsolePrinter.success("DB Selftest OK (Constraints aktiv).");
            }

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

            String choice = readLineNullable(scanner, "Auswahl: ");
            if (choice == null) {
                ConsolePrinter.warn("Eingabe beendet (EOF). Programm wird beendet.");
                break;
            }

            switch (choice) {
                case "1" -> handleCreateItem(scanner, dao);
                case "2" -> handleListItems(dao);
                case "3" -> handleUpdateItem(scanner, dao);
                case "4" -> handleDeleteItem(scanner, dao);
                case "5" -> running = handleExit();
                default -> ConsolePrinter.error("Ungültige Eingabe.");
            }
        }
    }

    private static void printMenu() {
        ConsolePrinter.info("");
        ConsolePrinter.info("--- Menu ---");
        ConsolePrinter.info("1. Neuen Artikel anlegen");
        ConsolePrinter.info("2. Lagerbestand anzeigen");
        ConsolePrinter.info("3. Artikel ändern");
        ConsolePrinter.info("4. Artikel löschen");
        ConsolePrinter.info("5. Beenden");
    }

    private static void handleCreateItem(Scanner scanner, WarehouseDAO dao) {
        String name = readNonBlank(scanner, "Name (z.B. HDMI-Kabel): ");
        if (name == null) {
            ConsolePrinter.warn("Eingabe abgebrochen (EOF).");
            return;
        }

        String category = readNonBlank(scanner, "Kategorie (z.B. Kabel): ");
        if (category == null) {
            ConsolePrinter.warn("Eingabe abgebrochen (EOF).");
            return;
        }

        String location = readNonBlank(scanner, "Ort/Platz (z.B. Regal A1): ");
        if (location == null) {
            ConsolePrinter.warn("Eingabe abgebrochen (EOF).");
            return;
        }

        Integer quantity = readNonNegativeInt(scanner, "Menge: ");
        if (quantity == null) {
            ConsolePrinter.warn("Eingabe abgebrochen (EOF).");
            return;
        }

        HardwareItem newItem = new HardwareItem(name, category, location, quantity);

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

    private static void handleUpdateItem(Scanner scanner, WarehouseDAO dao) {
        Integer id = readPositiveInt(scanner, "ID des Artikels zum Ändern: ");
        if (id == null) {
            ConsolePrinter.warn("Eingabe abgebrochen (EOF).");
            return;
        }

        try {
            HardwareItem existing = dao.findById(id);
            if (existing == null) {
                ConsolePrinter.error("Artikel nicht gefunden (ID " + id + ").");
                return;
            }

            ConsolePrinter.info("Aktuell: " + existing);

            String name = readNonBlank(scanner, "Neuer Name: ");
            if (name == null) {
                ConsolePrinter.warn("Eingabe abgebrochen (EOF).");
                return;
            }

            String category = readNonBlank(scanner, "Neue Kategorie: ");
            if (category == null) {
                ConsolePrinter.warn("Eingabe abgebrochen (EOF).");
                return;
            }

            String location = readNonBlank(scanner, "Neuer Ort/Platz: ");
            if (location == null) {
                ConsolePrinter.warn("Eingabe abgebrochen (EOF).");
                return;
            }

            Integer quantity = readNonNegativeInt(scanner, "Neue Menge: ");
            if (quantity == null) {
                ConsolePrinter.warn("Eingabe abgebrochen (EOF).");
                return;
            }

            HardwareItem updated = new HardwareItem(id, name, category, location, quantity);

            boolean ok = dao.updateItem(updated);
            if (ok) {
                ConsolePrinter.success("Artikel geändert (ID " + id + ").");
            } else {
                ConsolePrinter.error("Änderung fehlgeschlagen (ID " + id + ").");
            }

        } catch (SQLException e) {
            ConsolePrinter.dbError("Fehler beim Ändern des Artikels.", e);
        }
    }

    private static void handleDeleteItem(Scanner scanner, WarehouseDAO dao) {
        Integer id = readPositiveInt(scanner, "ID des Artikels zum Löschen: ");
        if (id == null) {
            ConsolePrinter.warn("Eingabe abgebrochen (EOF).");
            return;
        }

        try {
            HardwareItem existing = dao.findById(id);
            if (existing == null) {
                ConsolePrinter.error("Artikel nicht gefunden (ID " + id + ").");
                return;
            }

            boolean ok = dao.deleteItem(id);
            if (ok) {
                ConsolePrinter.success("Artikel gelöscht (ID " + id + "): " + existing.getName());
            } else {
                ConsolePrinter.error("Löschen fehlgeschlagen (ID " + id + ").");
            }

        } catch (SQLException e) {
            ConsolePrinter.dbError("Fehler beim Löschen des Artikels.", e);
        }
    }

    private static boolean handleExit() {
        ConsolePrinter.info("Programm beendet.");
        return false;
    }

    private static String readLineNullable(Scanner scanner, String prompt) {
        ConsolePrinter.prompt(prompt);
        if (!scanner.hasNextLine()) {
            return null;
        }
        return scanner.nextLine().trim();
    }

    private static String readNonBlank(Scanner scanner, String prompt) {
        while (true) {
            String value = readLineNullable(scanner, prompt);
            if (value == null) {
                return null;
            }
            if (value.isBlank()) {
                ConsolePrinter.error("Bitte nicht leer lassen.");
                continue;
            }
            return value.trim();
        }
    }

    private static Integer readNonNegativeInt(Scanner scanner, String prompt) {
        while (true) {
            String raw = readLineNullable(scanner, prompt);
            if (raw == null) {
                return null;
            }
            if (raw.isBlank()) {
                ConsolePrinter.error("Bitte eine Zahl eingeben.");
                continue;
            }
            try {
                int v = Integer.parseInt(raw.trim());
                if (v < 0) {
                    ConsolePrinter.error("Bitte eine Zahl >= 0 eingeben.");
                    continue;
                }
                return v;
            } catch (NumberFormatException e) {
                ConsolePrinter.error("Bitte eine gültige Zahl eingeben.");
            }
        }
    }

    private static Integer readPositiveInt(Scanner scanner, String prompt) {
        while (true) {
            Integer v = readNonNegativeInt(scanner, prompt);
            if (v == null) {
                return null;
            }
            if (v <= 0) {
                ConsolePrinter.error("Bitte eine Zahl > 0 eingeben.");
                continue;
            }
            return v;
        }
    }
}
