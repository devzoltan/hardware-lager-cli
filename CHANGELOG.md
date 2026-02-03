# Changelog

Alle wesentlichen Änderungen an diesem Projekt werden in dieser Datei dokumentiert.

Das Format basiert auf [Keep a Changelog](https://keepachangelog.com/de/1.0.0/),
und dieses Projekt folgt der [Semantischen Versionierung](https://semver.org/lang/de/).

## [1.0.0] - 2026-02-03

### Hinzugefügt

- **Kernfunktionalität**
  - Komplette CRUD-Operationen für Hardware-Artikel (Create, Read, Update, Delete)
  - SQLite-Datenbankanbindung mit automatischer Initialisierung
  - Menügesteuertes CLI-Interface
  - Persistente Datenspeicherung

- **Datenmodell**
  - `HardwareItem` Model mit Feldern: ID, Name, Kategorie, Standort, Menge
  - Datenbankschema Version 2 mit `location`-Spalte
  - Automatische Schema-Migration von v1 zu v2

- **Validierung**
  - Datenbank-Constraints für nicht-leere Pflichtfelder
  - CHECK-Constraints für positive Mengenangaben
  - Eingabevalidierung in der CLI

- **Konfiguration**
  - Konfigurierbarer Datenbankpfad via JVM-Property oder Umgebungsvariable
  - Debug-Modus (`-Dlager.debug=true`)
  - DB-Selftest (`-Dlager.selftest=true`)
  - UTF-8 Encoding-Option (`-Dlager.forceUtf8=true`)

- **Tests**
  - JUnit 5 Unit-Tests für `DatabaseManager`
  - JUnit 5 Unit-Tests für `WarehouseDAO`
  - Temporäre Datenbank-Isolation mit `@TempDir`

- **Build & Deployment**
  - Maven-basiertes Build-System
  - Maven Wrapper für portables Bauen
  - Fat-JAR Erstellung via maven-shade-plugin

- **Dokumentation**
  - README.md mit Übersicht und Schnellstart
  - Detaillierte Installationsanleitung
  - Benutzeranleitung
  - Architekturdokumentation
  - Testdokumentation
  - Screenshots der Anwendung

### Technische Details

- **Java**: Version 17
- **SQLite JDBC**: Version 3.51.1.0
- **JUnit Jupiter**: Version 5.10.2
- **Maven Compiler Plugin**: Version 3.11.0
- **Maven Surefire Plugin**: Version 3.2.5
- **Maven Shade Plugin**: Version 3.5.1

---

## Versionsnummern-Format

- **MAJOR**: Inkompatible API-Änderungen
- **MINOR**: Neue Funktionalität, abwärtskompatibel
- **PATCH**: Fehlerbehebungen, abwärtskompatibel

## Links

- [GitHub Repository](https://github.com/devzoltan/hardware-lager-cli)
- [Issues](https://github.com/devzoltan/hardware-lager-cli/issues)
- [Releases](https://github.com/devzoltan/hardware-lager-cli/releases)
