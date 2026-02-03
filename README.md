# Hardware-Lager CLI

Eine professionelle Kommandozeilen-Anwendung zur Verwaltung von Hardware-Beständen mit SQLite-Datenbankanbindung.

![Java](https://img.shields.io/badge/Java-17+-orange?style=flat-square&logo=openjdk)
![Maven](https://img.shields.io/badge/Maven-3.8+-C71A36?style=flat-square&logo=apache-maven)
![SQLite](https://img.shields.io/badge/SQLite-3.x-003B57?style=flat-square&logo=sqlite)
![License](https://img.shields.io/badge/Lizenz-MIT-green?style=flat-square)
![CI](https://github.com/devzoltan/hardware-lager-cli/actions/workflows/ci.yml/badge.svg)
![CodeQL](https://github.com/devzoltan/hardware-lager-cli/actions/workflows/codeql.yml/badge.svg)
![Tests](https://img.shields.io/badge/Tests-6%20bestanden-brightgreen?style=flat-square)

## Übersicht

**Hardware-Lager CLI** ist eine leichtgewichtige Java-Anwendung zur Verwaltung von Hardware-Artikeln in einem lokalen Lager. Die Anwendung bietet vollständige CRUD-Funktionalität (Create, Read, Update, Delete) und speichert alle Daten persistent in einer SQLite-Datenbank.

### Hauptfunktionen

- **Artikelverwaltung**: Anlegen, Anzeigen, Bearbeiten und Löschen von Hardware-Artikeln
- **Kategorisierung**: Zuweisung von Kategorien zu jedem Artikel
- **Standortverwaltung**: Erfassung des Lagerorts (z.B. "Regal A1")
- **Mengenerfassung**: Verwaltung von Bestandsmengen
- **Persistente Speicherung**: Automatische SQLite-Datenbank mit Schema-Migration
- **Validierung**: Datenbank-Constraints verhindern ungültige Eingaben

## Screenshots

### Build & Tests

| Maven Test Build | Maven Package Build |
|------------------|---------------------|
| ![Test Build](docs/screenshots/01_maven_test_build.png) | ![Package Build](docs/screenshots/02_maven_package_build.png) |

### Anwendung in Aktion

| CRUD-Operationen | Test mit Log-Ausgabe |
|------------------|----------------------|
| ![CRUD](docs/screenshots/03_anwendung_crud_operationen.png) | ![Test Log](docs/screenshots/04_test_mit_logausgabe.png) |

### Testberichte

| Surefire-Reports (Explorer) | Surefire-Reports (Terminal) |
|-----------------------------|------------------------------|
| ![Reports Explorer](docs/screenshots/05_surefire_reports_ordner.png) | ![Reports Terminal](docs/screenshots/06_surefire_reports_terminal.png) |

## Schnellstart

### Voraussetzungen

- **Java 17** oder höher
- **Maven 3.8+** (oder den integrierten Maven Wrapper verwenden)

### Installation & Ausführung

```bash
# Repository klonen
git clone https://github.com/devzoltan/hardware-lager-cli.git
cd hardware-lager-cli

# Projekt bauen
./mvnw clean package

# Anwendung starten
java -jar target/hardware-lager.jar
```

Für Windows-Nutzer:
```cmd
mvnw.cmd clean package
java -jar target\hardware-lager.jar
```

## Verwendung

Nach dem Start erscheint das Hauptmenü:

```
=== Hardware-Lager v1.0.0 (SQL Edition) ===
[DB] Datenbank bereit. Pfad: /home/user/.hardware-lager-cli/lager.db

--- Menu ---
1. Neuen Artikel anlegen
2. Lagerbestand anzeigen
3. Artikel ändern
4. Artikel löschen
5. Beenden

Auswahl:
```

### Beispiel: Artikel anlegen

```
Auswahl: 1
Name (z.B. HDMI-Kabel): Logitech Maus
Kategorie (z.B. Kabel): Peripherie
Ort/Platz (z.B. Regal A1): Regal B2
Menge: 15
[OK] Artikel gespeichert (ID 1): Logitech Maus
```

### Beispiel: Lagerbestand anzeigen

```
--- LAGERBESTAND ---
ID: 1 | Name: Logitech Maus        | Kat: Peripherie   | Ort/Platz: Regal B2       | Menge: 15
ID: 2 | Name: HDMI-Kabel 2m        | Kat: Kabel        | Ort/Platz: Regal A1       | Menge: 50
```

## Projektstruktur

```
hardware-lager-cli/
├── src/
│   ├── main/java/com/lager/
│   │   ├── Main.java                 # Einstiegspunkt & CLI-Menü
│   │   ├── model/
│   │   │   └── HardwareItem.java     # Datenmodell
│   │   ├── service/
│   │   │   ├── DatabaseManager.java  # DB-Verbindung & Migration
│   │   │   └── WarehouseDAO.java     # CRUD-Operationen
│   │   └── ui/
│   │       └── ConsolePrinter.java   # Konsolen-Ausgabe
│   └── test/java/com/lager/service/
│       ├── DatabaseManagerTest.java  # DB-Tests
│       └── WarehouseDAOTest.java     # DAO-Tests
├── docs/
│   ├── ARCHITEKTUR.md
│   ├── INSTALLATION.md
│   ├── NUTZUNG.md
│   ├── TESTS.md
│   └── screenshots/
├── pom.xml
├── LICENSE
└── README.md
```

## Konfiguration

### Umgebungsvariablen & JVM-Parameter

| Parameter | Beschreibung | Standardwert |
|-----------|--------------|--------------|
| `lager.db.path` | Benutzerdefinierter Datenbankpfad | `~/.hardware-lager-cli/lager.db` |
| `lager.debug` | Debug-Ausgabe aktivieren | `false` |
| `lager.selftest` | DB-Constraint-Selftest | `false` |
| `lager.forceUtf8` | UTF-8 Encoding erzwingen | `false` |

### Beispiele

```bash
# Eigenen Datenbankpfad verwenden
java -Dlager.db.path=/pfad/zur/datenbank.db -jar target/hardware-lager.jar

# Debug-Modus aktivieren
java -Dlager.debug=true -jar target/hardware-lager.jar

# Mit DB-Selftest starten
java -Dlager.selftest=true -jar target/hardware-lager.jar
```

## Tests

```bash
# Alle Tests ausführen
./mvnw test

# Tests mit Log-Ausgabe
./mvnw test | tee test-run.log
```

**Testabdeckung:**
- `DatabaseManagerTest`: Schema-Initialisierung, Constraints, Selftest
- `WarehouseDAOTest`: CRUD-Operationen (Create, Read, Update, Delete)

**Ergebnis:** 6 Tests erfolgreich, 0 Fehler

## Technologien

- **Java 17** - Programmiersprache
- **Maven** - Build-Management & Dependency-Management
- **SQLite** (via xerial/sqlite-jdbc) - Eingebettete Datenbank
- **JUnit 5** - Unit-Testing Framework
- **Maven Shade Plugin** - Fat-JAR Erstellung

## Dokumentation

Ausführliche Dokumentation ist im `docs/`-Verzeichnis verfügbar:

- [Installation](docs/INSTALLATION.md) - Detaillierte Installationsanleitung
- [Nutzung](docs/NUTZUNG.md) - Vollständige Benutzeranleitung
- [Architektur](docs/ARCHITEKTUR.md) - Technische Architektur & Design
- [Tests](docs/TESTS.md) - Testdokumentation & Teststrategien
- [Release](docs/RELEASE.md) - Release-Checkliste
- [Security](SECURITY.md) - Sicherheitsrichtlinie

## Mitwirken

Beiträge sind willkommen! Bitte lies zuerst [CONTRIBUTING.md](CONTRIBUTING.md).

## Lizenz

Dieses Projekt ist unter der MIT-Lizenz lizenziert - siehe [LICENSE](LICENSE) für Details.

## Autor

**Zoltan Lung** ([@devzoltan](https://github.com/devzoltan))

---

⭐ Wenn dir dieses Projekt gefällt, gib ihm einen Stern auf GitHub!
