# Testdokumentation

Dieses Dokument beschreibt die Teststrategie, Testfälle und Testausführung für Hardware-Lager CLI.

## Inhaltsverzeichnis

- [Testübersicht](#testübersicht)
- [Testframework](#testframework)
- [Testklassen](#testklassen)
- [Testausführung](#testausführung)
- [Testberichte](#testberichte)
- [Testabdeckung](#testabdeckung)
- [Manuelle Tests](#manuelle-tests)

## Testübersicht

### Teststatus

| Kategorie | Anzahl Tests | Status |
|-----------|--------------|--------|
| DatabaseManagerTest | 3 | ✅ Bestanden |
| WarehouseDAOTest | 3 | ✅ Bestanden |
| **Gesamt** | **6** | **✅ Alle bestanden** |

### Testpyramide

```
          ┌───────────┐
          │  Manuell  │  ← Explorative Tests
          ├───────────┤
          │Integration│  ← DAO + DB Tests
          ├───────────┤
          │   Unit    │  ← Komponententests
          └───────────┘
```

## Testframework

### Verwendete Technologien

| Komponente | Version | Beschreibung |
|------------|---------|--------------|
| JUnit 5 (Jupiter) | 5.10.2 | Test-Framework |
| Maven Surefire | 3.2.5 | Test-Runner für Maven |
| @TempDir | JUnit 5 | Temporäre Verzeichnisse |

### Maven-Konfiguration

```xml
<dependency>
    <groupId>org.junit.jupiter</groupId>
    <artifactId>junit-jupiter</artifactId>
    <version>5.10.2</version>
    <scope>test</scope>
</dependency>
```

## Testklassen

### DatabaseManagerTest

**Pfad:** `src/test/java/com/lager/service/DatabaseManagerTest.java`

**Testmethoden:**

#### 1. initialize_setsSchemaVersionAndCreatesColumns

**Testziel:** Schema-Initialisierung korrekt

**Prüfungen:**
- `user_version` ist 2 (Schema v2)
- Tabelle `hardware` existiert
- Alle Spalten vorhanden: id, name, category, location, quantity

```java
@Test
void initialize_setsSchemaVersionAndCreatesColumns() throws Exception {
    DatabaseManager.initializeDatabase();

    assertEquals(2, readUserVersion(), "user_version muss 2 sein");

    Set<String> cols = readColumnNames("hardware");
    assertTrue(cols.contains("id"));
    assertTrue(cols.contains("name"));
    assertTrue(cols.contains("category"));
    assertTrue(cols.contains("location"));
    assertTrue(cols.contains("quantity"));
}
```

#### 2. selfTest_passesWhenEnabled

**Testziel:** DB-Selftest funktioniert

**Prüfungen:**
- Selftest wirft keine Exception wenn aktiviert
- Constraints sind funktionsfähig

```java
@Test
void selfTest_passesWhenEnabled() throws Exception {
    System.setProperty("lager.selftest", "true");
    DatabaseManager.initializeDatabase();
    assertDoesNotThrow(DatabaseManager::runSelfTestIfEnabled);
}
```

#### 3. constraints_rejectInvalidData

**Testziel:** Datenbank-Constraints aktiv

**Prüfungen:**
- Leerer Name wird abgelehnt
- Leere Kategorie wird abgelehnt
- Leerer Standort wird abgelehnt
- Negative Menge wird abgelehnt

```java
@Test
void constraints_rejectInvalidData() throws Exception {
    DatabaseManager.initializeDatabase();

    try (Connection conn = DatabaseManager.connect()) {
        // Leerer Name → SQLException
        assertThrows(SQLException.class, () -> exec(conn,
            "INSERT INTO hardware(...) VALUES('', 'X', 'Y', 1)"));

        // Leere Kategorie → SQLException
        assertThrows(SQLException.class, () -> exec(conn,
            "INSERT INTO hardware(...) VALUES('X', '', 'Y', 1)"));

        // Leerer Standort → SQLException
        assertThrows(SQLException.class, () -> exec(conn,
            "INSERT INTO hardware(...) VALUES('X', 'Y', '', 1)"));

        // Negative Menge → SQLException
        assertThrows(SQLException.class, () -> exec(conn,
            "INSERT INTO hardware(...) VALUES('X', 'Y', 'Z', -1)"));
    }
}
```

---

### WarehouseDAOTest

**Pfad:** `src/test/java/com/lager/service/WarehouseDAOTest.java`

**Testmethoden:**

#### 1. createAndFindAll_roundtrip

**Testziel:** Artikel erstellen und abrufen

**Prüfungen:**
- `createItem` gibt positive ID zurück
- `findAllItems` liefert den angelegten Artikel
- Alle Felder korrekt gespeichert

```java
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
```

#### 2. update_changesAllFields

**Testziel:** Artikel-Update funktioniert

**Prüfungen:**
- `updateItem` gibt true zurück
- Alle Felder werden aktualisiert
- ID bleibt unverändert

```java
@Test
void update_changesAllFields() throws Exception {
    int id = dao.createItem(new HardwareItem("Pendrive", "IT", "RegalA", 5));
    assertNotNull(dao.findById(id));

    boolean ok = dao.updateItem(new HardwareItem(id, "Pendrive32", "Storage", "RegalB", 7));
    assertTrue(ok);

    HardwareItem after = dao.findById(id);
    assertEquals("Pendrive32", after.getName());
    assertEquals("Storage", after.getCategory());
    assertEquals("RegalB", after.getLocation());
    assertEquals(7, after.getQuantity());
}
```

#### 3. delete_removesItem

**Testziel:** Artikel-Löschung funktioniert

**Prüfungen:**
- `deleteItem` gibt true zurück für existierenden Artikel
- `findById` gibt null für gelöschten Artikel
- `deleteItem` gibt false für nicht-existierenden Artikel

```java
@Test
void delete_removesItem() throws Exception {
    int id = dao.createItem(new HardwareItem("Laptop", "PC", "Schrank1", 2));
    assertNotNull(dao.findById(id));

    assertTrue(dao.deleteItem(id));     // Erstes Löschen erfolgreich
    assertNull(dao.findById(id));       // Artikel nicht mehr findbar
    assertFalse(dao.deleteItem(id));    // Zweites Löschen fehlgeschlagen
}
```

## Testausführung

### Alle Tests ausführen

```bash
./mvnw test
```

### Einzelne Testklasse ausführen

```bash
# DatabaseManager Tests
./mvnw test -Dtest=DatabaseManagerTest

# WarehouseDAO Tests
./mvnw test -Dtest=WarehouseDAOTest
```

### Einzelne Testmethode ausführen

```bash
./mvnw test -Dtest=WarehouseDAOTest#createAndFindAll_roundtrip
```

### Tests mit Log-Ausgabe

```bash
# Ausgabe in Datei speichern
./mvnw test | tee test-run.log

# Oder unter Windows (PowerShell)
.\mvnw.cmd test | Tee-Object -FilePath .\test-run.log
```

### Tests im Debug-Modus

```bash
./mvnw test -Dlager.debug=true
```

## Testberichte

### Standardausgabe

```
[INFO] -------------------------------------------------------
[INFO]  T E S T S
[INFO] -------------------------------------------------------
[INFO] Running com.lager.service.DatabaseManagerTest
[INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.249 s
[INFO] Running com.lager.service.WarehouseDAOTest
[INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.063 s
[INFO] 
[INFO] Results:
[INFO] 
[INFO] Tests run: 6, Failures: 0, Errors: 0, Skipped: 0
[INFO] 
[INFO] BUILD SUCCESS
```

### Surefire-Reports

Nach Testausführung in `target/surefire-reports/`:

| Datei | Beschreibung |
|-------|--------------|
| `com.lager.service.DatabaseManagerTest.txt` | Text-Bericht |
| `com.lager.service.WarehouseDAOTest.txt` | Text-Bericht |
| `TEST-com.lager.service.DatabaseManagerTest.xml` | JUnit XML |
| `TEST-com.lager.service.WarehouseDAOTest.xml` | JUnit XML |

### XML-Report Struktur

```xml
<?xml version="1.0" encoding="UTF-8"?>
<testsuite name="com.lager.service.WarehouseDAOTest" 
           tests="3" 
           skipped="0" 
           failures="0" 
           errors="0" 
           time="0.063">
    <testcase name="createAndFindAll_roundtrip" time="0.042"/>
    <testcase name="update_changesAllFields" time="0.011"/>
    <testcase name="delete_removesItem" time="0.010"/>
</testsuite>
```

## Testabdeckung

### Abgedeckte Bereiche

| Komponente | Abdeckung | Bemerkung |
|------------|-----------|-----------|
| DatabaseManager | ✅ Hoch | Init, Migration, Selftest, Constraints |
| WarehouseDAO | ✅ Hoch | Create, Read, Update, Delete |
| HardwareItem | ✅ Mittel | Indirekt durch DAO-Tests |
| Main | ⚠️ Niedrig | Manuelle Tests empfohlen |
| ConsolePrinter | ⚠️ Niedrig | Manuelle Tests empfohlen |

### Nicht automatisiert getestet

- CLI-Interaktion (Eingabe/Ausgabe)
- UTF-8 Encoding-Probleme
- Parallele Zugriffe
- Datenbankkorruption

## Manuelle Tests

### Testszenarien

#### 1. Erststart

| Schritt | Erwartung |
|---------|-----------|
| JAR ausführen | Keine Fehler, DB wird angelegt |
| Lagerbestand anzeigen | "(Lager ist leer)" |

#### 2. CRUD-Zyklus

| Schritt | Erwartung |
|---------|-----------|
| Artikel anlegen | "[OK] Artikel gespeichert (ID x)" |
| Lagerbestand anzeigen | Artikel wird angezeigt |
| Artikel ändern | "[OK] Artikel geändert" |
| Artikel löschen | "[OK] Artikel gelöscht" |

#### 3. Fehlerbehandlung

| Eingabe | Erwartung |
|---------|-----------|
| Leerer Name | "[FEHLER] Bitte nicht leer lassen." |
| Negative Menge | "[FEHLER] Bitte eine Zahl >= 0 eingeben." |
| Ungültige ID | "[FEHLER] Artikel nicht gefunden" |

#### 4. Konfiguration

| Test | Erwartung |
|------|-----------|
| `-Dlager.db.path=/tmp/test.db` | DB wird unter /tmp/test.db angelegt |
| `-Dlager.debug=true` | Debug-Ausgaben sichtbar |
| `-Dlager.selftest=true` | "DB Selftest OK" Meldung |

### Manueller Test-Checklist

```markdown
[ ] Erststart ohne bestehende Datenbank
[ ] Artikel mit Umlauten anlegen (ä, ö, ü, ß)
[ ] Artikel mit Sonderzeichen anlegen
[ ] Mengenänderung auf 0
[ ] Sehr lange Namen/Kategorien
[ ] Programm mit Strg+C beenden
[ ] Programm mit "5" ordentlich beenden
[ ] Anwendung nach Neustart → Daten persistent
```

## Teststrategien

### Isolation

Jeder Test verwendet eine eigene temporäre Datenbank:

```java
@TempDir
Path tempDir;

@BeforeEach
void setUp() throws Exception {
    dbFile = tempDir.resolve("lager-test.db");
    System.setProperty("lager.db.path", dbFile.toString());
}
```

### Aufräumen

Properties werden nach jedem Test zurückgesetzt:

```java
@AfterEach
void tearDown() {
    System.clearProperty("lager.db.path");
    System.clearProperty("lager.selftest");
    System.clearProperty("lager.debug");
}
```

### Keine Abhängigkeiten zwischen Tests

- Jeder Test ist unabhängig ausführbar
- Keine geteilte Datenbank zwischen Tests
- Reihenfolge der Tests ist irrelevant

## Screenshots

### Maven Test Build

![Maven Test Build](screenshots/01_maven_test_build.png)

### Test mit Log-Ausgabe

![Test mit Log](screenshots/04_test_mit_logausgabe.png)

### Surefire Reports

![Surefire Ordner](screenshots/05_surefire_reports_ordner.png)

![Surefire Terminal](screenshots/06_surefire_reports_terminal.png)

## Weiterführende Dokumentation

- [Installation](INSTALLATION.md) - Testumgebung einrichten
- [Architektur](ARCHITEKTUR.md) - Technische Details
- [CONTRIBUTING](../CONTRIBUTING.md) - Tests für neue Features
