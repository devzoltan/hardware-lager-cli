# Architektur

Dieses Dokument beschreibt die technische Architektur von Hardware-Lager CLI.

## Inhaltsverzeichnis

- [Übersicht](#übersicht)
- [Schichtenarchitektur](#schichtenarchitektur)
- [Komponenten](#komponenten)
- [Datenbankdesign](#datenbankdesign)
- [Designentscheidungen](#designentscheidungen)
- [Erweiterbarkeit](#erweiterbarkeit)

## Übersicht

Hardware-Lager CLI folgt einer klassischen 3-Schichten-Architektur mit klarer Trennung der Verantwortlichkeiten:

```
┌─────────────────────────────────────────────────────────────┐
│                    Präsentationsschicht                      │
│              (Main.java, ConsolePrinter.java)               │
├─────────────────────────────────────────────────────────────┤
│                     Geschäftslogik                          │
│                   (WarehouseDAO.java)                        │
├─────────────────────────────────────────────────────────────┤
│                     Datenschicht                            │
│           (DatabaseManager.java, SQLite)                     │
└─────────────────────────────────────────────────────────────┘
```

## Schichtenarchitektur

### 1. Präsentationsschicht (UI Layer)

**Verantwortung:** Benutzerinteraktion und Darstellung

**Klassen:**
- `Main.java` - Einstiegspunkt, Menüsteuerung, Eingabeverarbeitung
- `ConsolePrinter.java` - Zentralisierte Konsolenausgabe

**Merkmale:**
- Trennung von Eingabe und Ausgabe
- Konsistente Formatierung aller Meldungen
- Fehlerbehandlung auf Benutzerebene

### 2. Geschäftslogik (Business Layer)

**Verantwortung:** CRUD-Operationen, Datenvalidierung

**Klassen:**
- `WarehouseDAO.java` - Data Access Object für Hardware-Artikel

**Merkmale:**
- DAO-Pattern für Datenbankzugriff
- SQL-Injection-Schutz durch PreparedStatements
- Transaktionslose Einzeloperationen (SQLite Autocommit)

### 3. Datenschicht (Data Layer)

**Verantwortung:** Datenbankverbindung, Schema-Management

**Klassen:**
- `DatabaseManager.java` - DB-Initialisierung, Migration, Verbindungsverwaltung
- `HardwareItem.java` - Datenmodell (POJO)

**Merkmale:**
- Schema-Versionierung via `PRAGMA user_version`
- Automatische Migration
- Konfigurierbare Datenbankpfade

## Komponenten

### Main.java

```
┌────────────────────────────────────────────────────────────┐
│                        Main.java                            │
├────────────────────────────────────────────────────────────┤
│ + main(args)                                                │
│ - initializeDatabaseOrExit(): boolean                       │
│ - runMenuLoop(scanner, dao): void                           │
│ - printMenu(): void                                         │
│ - handleCreateItem(scanner, dao): void                      │
│ - handleListItems(dao): void                                │
│ - handleUpdateItem(scanner, dao): void                      │
│ - handleDeleteItem(scanner, dao): void                      │
│ - handleExit(): boolean                                     │
│ - readLineNullable(scanner, prompt): String                 │
│ - readNonBlank(scanner, prompt): String                     │
│ - readNonNegativeInt(scanner, prompt): Integer              │
│ - readPositiveInt(scanner, prompt): Integer                 │
│ - createScanner(): Scanner                                  │
└────────────────────────────────────────────────────────────┘
```

**Verantwortlichkeiten:**
- Anwendungsstart und -initialisierung
- Menüschleife und Benutzerführung
- Eingabevalidierung (Typ, Bereich)
- Delegation an DAO und Printer

### HardwareItem.java

```
┌────────────────────────────────────────────────────────────┐
│                     HardwareItem                            │
├────────────────────────────────────────────────────────────┤
│ - id: int                                                   │
│ - name: String                                              │
│ - category: String                                          │
│ - location: String                                          │
│ - quantity: int                                             │
├────────────────────────────────────────────────────────────┤
│ + HardwareItem(id, name, category, location, quantity)     │
│ + HardwareItem(name, category, location, quantity)         │
│ + getId(): int                                              │
│ + getName(): String                                         │
│ + getCategory(): String                                     │
│ + getLocation(): String                                     │
│ + getQuantity(): int                                        │
│ + toString(): String                                        │
└────────────────────────────────────────────────────────────┘
```

**Merkmale:**
- Immutable nach Konstruktion (nur Getter)
- Zwei Konstruktoren: mit/ohne ID (für Neuanlage vs. Update)
- Formatierte `toString()` für Listenausgabe

### WarehouseDAO.java

```
┌────────────────────────────────────────────────────────────┐
│                      WarehouseDAO                           │
├────────────────────────────────────────────────────────────┤
│ + createItem(item): int                                     │
│ + findAllItems(): List<HardwareItem>                       │
│ + findById(id): HardwareItem                               │
│ + updateItem(item): boolean                                 │
│ + deleteItem(id): boolean                                   │
└────────────────────────────────────────────────────────────┘
```

**SQL-Operationen:**

| Methode | SQL-Statement |
|---------|---------------|
| `createItem` | `INSERT INTO hardware(name, category, location, quantity) VALUES(?, ?, ?, ?)` |
| `findAllItems` | `SELECT ... FROM hardware ORDER BY id ASC` |
| `findById` | `SELECT ... FROM hardware WHERE id = ?` |
| `updateItem` | `UPDATE hardware SET ... WHERE id = ?` |
| `deleteItem` | `DELETE FROM hardware WHERE id = ?` |

### DatabaseManager.java

```
┌────────────────────────────────────────────────────────────┐
│                    DatabaseManager                          │
├────────────────────────────────────────────────────────────┤
│ - APP_DIR_NAME: String = ".hardware-lager-cli"             │
│ - DB_FILE_NAME: String = "lager.db"                        │
│ - SCHEMA_VERSION: int = 2                                   │
├────────────────────────────────────────────────────────────┤
│ + resolveDbPath(): Path                                     │
│ + connect(): Connection                                     │
│ + initializeDatabase(): void                                │
│ + runSelfTestIfEnabled(): void                              │
│ - buildJdbcUrl(path): String                                │
│ - tableExists(conn, name): boolean                          │
│ - columnExists(conn, table, column): boolean                │
│ - getUserVersion(conn): int                                 │
│ - setUserVersion(conn, version): void                       │
│ - migrateToSchemaV2(conn): void                             │
│ - assertFails(conn, sql): void                              │
│ - debug(msg): void                                          │
└────────────────────────────────────────────────────────────┘
```

**Konfigurationslogik:**
```
Pfadauflösung:
1. JVM-Property: -Dlager.db.path=...
2. Environment: LAGER_DB_PATH=...
3. Standard: $HOME/.hardware-lager-cli/lager.db
```

### ConsolePrinter.java

```
┌────────────────────────────────────────────────────────────┐
│                     ConsolePrinter                          │
├────────────────────────────────────────────────────────────┤
│ - DEBUG: boolean                                            │
│ - FORCE_UTF8: boolean                                       │
│ - OUT: PrintWriter                                          │
│ - ERR: PrintWriter                                          │
├────────────────────────────────────────────────────────────┤
│ + info(msg): void                                           │
│ + success(msg): void        → "[OK] ..."                    │
│ + warn(msg): void           → "[WARN] ..."                  │
│ + error(msg): void          → "[FEHLER] ..."                │
│ + prompt(msg): void         → Ohne Zeilenumbruch            │
│ + dbError(msg, ex): void    → Fehler + Debug-Stack          │
└────────────────────────────────────────────────────────────┘
```

## Datenbankdesign

### Schema (Version 2)

```sql
CREATE TABLE hardware (
    id       INTEGER PRIMARY KEY AUTOINCREMENT,
    name     TEXT NOT NULL CHECK (length(trim(name)) > 0),
    category TEXT NOT NULL CHECK (length(trim(category)) > 0),
    location TEXT NOT NULL CHECK (length(trim(location)) > 0),
    quantity INTEGER NOT NULL CHECK (quantity >= 0)
);
```

### Constraints

| Constraint | Typ | Beschreibung |
|------------|-----|--------------|
| `id` | PRIMARY KEY | Auto-inkrement, eindeutig |
| `name` | NOT NULL + CHECK | Nicht leer, nicht nur Whitespace |
| `category` | NOT NULL + CHECK | Nicht leer, nicht nur Whitespace |
| `location` | NOT NULL + CHECK | Nicht leer, nicht nur Whitespace |
| `quantity` | NOT NULL + CHECK | Nicht negativ (≥ 0) |

### Schema-Migration

**Version 1 → Version 2:**
- Neue Spalte `location` hinzugefügt
- Bestehende Daten erhalten Standardwert "Unbekannt"
- Migration via Table-Rebuild (SQLite-typisch)

```sql
-- Migrationsprozess
CREATE TABLE hardware_new (...);
INSERT INTO hardware_new SELECT ..., 'Unbekannt' AS location, ... FROM hardware;
DROP TABLE hardware;
ALTER TABLE hardware_new RENAME TO hardware;
PRAGMA user_version = 2;
```

## Designentscheidungen

### Warum SQLite?

| Vorteil | Erklärung |
|---------|-----------|
| Zero Configuration | Keine Serverinstallation nötig |
| Portabel | Einzelne Datei, leicht zu sichern |
| Leichtgewichtig | <1MB Bibliothek |
| ACID-konform | Transaktionssicherheit |
| Verbreitet | Gut dokumentiert, stabil |

### Warum DAO-Pattern?

- **Abstraktion**: SQL-Details gekapselt
- **Testbarkeit**: DAO kann gemockt werden
- **Wartbarkeit**: SQL-Änderungen an einer Stelle
- **Austauschbarkeit**: Andere DB möglich

### Warum keine ORM-Bibliothek?

- **Einfachheit**: Projekt ist überschaubar
- **Lernprojekt**: Direktes SQL-Verständnis
- **Keine Abhängigkeiten**: Nur sqlite-jdbc benötigt
- **Performance**: Kein ORM-Overhead

### Warum PreparedStatements?

- **SQL-Injection-Schutz**: Parameter werden escaped
- **Performance**: Statements werden gecacht
- **Lesbarkeit**: Klar strukturiert

## Erweiterbarkeit

### Neue Felder hinzufügen

1. `HardwareItem.java` erweitern
2. Schema-Version in `DatabaseManager.java` erhöhen
3. Migrationsmethode implementieren
4. DAO-Methoden anpassen
5. UI in `Main.java` anpassen

### Neue Funktionen hinzufügen

**Beispiel: Suche implementieren**

1. DAO-Methode:
```java
public List<HardwareItem> searchByName(String term) throws SQLException {
    String sql = "SELECT ... FROM hardware WHERE name LIKE ?";
    // ...
}
```

2. Main.java:
```java
case "6" -> handleSearchItems(scanner, dao);
```

### Andere Datenbank verwenden

1. JDBC-Treiber als Dependency hinzufügen
2. `buildJdbcUrl()` anpassen
3. Ggf. SQL-Syntax anpassen (SQLite-spezifisch entfernen)

## Klassendiagramm

```
┌─────────────┐       ┌─────────────────┐       ┌──────────────┐
│    Main     │──────>│  WarehouseDAO   │──────>│HardwareItem  │
└─────────────┘       └─────────────────┘       └──────────────┘
      │                       │
      │                       │
      v                       v
┌─────────────┐       ┌─────────────────┐
│ConsolePrinter│       │DatabaseManager  │
└─────────────┘       └─────────────────┘
                              │
                              v
                      ┌─────────────────┐
                      │     SQLite      │
                      │    (lager.db)   │
                      └─────────────────┘
```

## Sequenzdiagramm: Artikel anlegen

```
Benutzer        Main           WarehouseDAO    DatabaseManager    SQLite
   │              │                  │                │             │
   │──"1"────────>│                  │                │             │
   │              │                  │                │             │
   │<──Prompts────│                  │                │             │
   │──Eingaben───>│                  │                │             │
   │              │                  │                │             │
   │              │──createItem()───>│                │             │
   │              │                  │──connect()────>│             │
   │              │                  │<──Connection───│             │
   │              │                  │                │             │
   │              │                  │──INSERT────────────────────>│
   │              │                  │<──Generated ID──────────────│
   │              │<──ID─────────────│                │             │
   │              │                  │                │             │
   │<──[OK]───────│                  │                │             │
   │              │                  │                │             │
```

## Weitere Dokumentation

- [Installation](INSTALLATION.md) - Einrichtung der Entwicklungsumgebung
- [Nutzung](NUTZUNG.md) - Benutzeranleitung
- [Tests](TESTS.md) - Teststrategie und -durchführung
