# Benutzeranleitung

Diese Anleitung erklärt die vollständige Nutzung von Hardware-Lager CLI.

## Inhaltsverzeichnis

- [Anwendung starten](#anwendung-starten)
- [Hauptmenü](#hauptmenü)
- [Funktionen im Detail](#funktionen-im-detail)
- [Konfigurationsoptionen](#konfigurationsoptionen)
- [Tipps & Best Practices](#tipps--best-practices)

## Anwendung starten

### Standardstart

```bash
java -jar target/hardware-lager.jar
```

### Mit Optionen

```bash
# Debug-Modus (detaillierte Ausgaben)
java -Dlager.debug=true -jar target/hardware-lager.jar

# Eigener Datenbankpfad
java -Dlager.db.path=/pfad/zur/datenbank.db -jar target/hardware-lager.jar

# UTF-8 erzwingen (bei Umlaut-Problemen)
java -Dlager.forceUtf8=true -jar target/hardware-lager.jar

# Alle Optionen kombiniert
java -Dlager.debug=true -Dlager.forceUtf8=true -jar target/hardware-lager.jar
```

## Hauptmenü

Nach dem Start erscheint das Hauptmenü:

```
=== Hardware-Lager v1.0 (SQL Edition) ===
[DB] Datenbank bereit. Pfad: /home/user/.hardware-lager-cli/lager.db

--- Menu ---
1. Neuen Artikel anlegen
2. Lagerbestand anzeigen
3. Artikel ändern
4. Artikel löschen
5. Beenden

Auswahl:
```

Gib die Nummer der gewünschten Aktion ein und drücke Enter.

## Funktionen im Detail

### 1. Neuen Artikel anlegen

Legt einen neuen Hardware-Artikel im Lager an.

**Ablauf:**
```
Auswahl: 1
Name (z.B. HDMI-Kabel): Logitech MX Master 3
Kategorie (z.B. Kabel): Maus
Ort/Platz (z.B. Regal A1): Schrank B, Fach 2
Menge: 5
[OK] Artikel gespeichert (ID 1): Logitech MX Master 3
```

**Felder:**

| Feld | Beschreibung | Beispiele |
|------|--------------|-----------|
| **Name** | Bezeichnung des Artikels | "USB-C Kabel 2m", "Dell Monitor 27 Zoll" |
| **Kategorie** | Produktkategorie | "Kabel", "Monitor", "Peripherie", "Speicher" |
| **Ort/Platz** | Lagerstandort | "Regal A1", "Schrank B, Fach 2", "Lager Nord" |
| **Menge** | Anzahl (≥ 0) | 0, 5, 100 |

**Validierung:**
- Name, Kategorie und Ort dürfen nicht leer sein
- Menge muss eine nicht-negative Ganzzahl sein
- Leere Eingaben werden abgelehnt

### 2. Lagerbestand anzeigen

Zeigt alle Artikel im Lager sortiert nach ID.

**Beispielausgabe:**
```
--- LAGERBESTAND ---
ID: 1 | Name: Logitech MX Master 3  | Kat: Maus         | Ort/Platz: Schrank B, Fach 2 | Menge: 5
ID: 2 | Name: USB-C Kabel 2m       | Kat: Kabel        | Ort/Platz: Regal A1          | Menge: 50
ID: 3 | Name: Dell Monitor 27"     | Kat: Monitor      | Ort/Platz: Lager Nord        | Menge: 3
```

**Bei leerem Lager:**
```
--- LAGERBESTAND ---
(Lager ist leer)
```

### 3. Artikel ändern

Bearbeitet einen bestehenden Artikel anhand seiner ID.

**Ablauf:**
```
Auswahl: 3
ID des Artikels zum Ändern: 1
Aktuell: ID: 1 | Name: Logitech MX Master 3  | Kat: Maus         | Ort/Platz: Schrank B, Fach 2 | Menge: 5
Neuer Name: Logitech MX Master 3S
Neue Kategorie: Peripherie
Neuer Ort/Platz: Schrank A, Fach 1
Neue Menge: 3
[OK] Artikel geändert (ID 1).
```

**Hinweise:**
- Es müssen alle Felder neu eingegeben werden
- Die ID kann nicht geändert werden
- Bei nicht existierender ID erscheint eine Fehlermeldung

**Fehlermeldung bei ungültiger ID:**
```
[FEHLER] Artikel nicht gefunden (ID 99).
```

### 4. Artikel löschen

Entfernt einen Artikel permanent aus dem Lager.

**Ablauf:**
```
Auswahl: 4
ID des Artikels zum Löschen: 2
[OK] Artikel gelöscht (ID 2): USB-C Kabel 2m
```

**Fehlermeldung bei ungültiger ID:**
```
[FEHLER] Artikel nicht gefunden (ID 99).
```

**Wichtig:** Gelöschte Artikel können nicht wiederhergestellt werden!

### 5. Beenden

Beendet die Anwendung ordnungsgemäß.

```
Auswahl: 5
Programm beendet.
```

Die Datenbank wird automatisch gespeichert.

## Konfigurationsoptionen

### JVM-Properties

| Property | Beschreibung | Standard |
|----------|--------------|----------|
| `lager.db.path` | Pfad zur Datenbankdatei | `~/.hardware-lager-cli/lager.db` |
| `lager.debug` | Debug-Ausgaben aktivieren | `false` |
| `lager.selftest` | DB-Constraint-Test beim Start | `false` |
| `lager.forceUtf8` | UTF-8 Encoding erzwingen | `false` |

### Umgebungsvariablen

| Variable | Beschreibung |
|----------|--------------|
| `LAGER_DB_PATH` | Alternative zu `lager.db.path` |

### Beispielkonfigurationen

**Entwicklung/Debugging:**
```bash
java -Dlager.debug=true -Dlager.selftest=true -jar target/hardware-lager.jar
```

**Produktion mit separater Datenbank:**
```bash
java -Dlager.db.path=/var/data/lager-produktion.db -jar target/hardware-lager.jar
```

**Test mit temporärer Datenbank:**
```bash
java -Dlager.db.path=/tmp/lager-test.db -jar target/hardware-lager.jar
```

## Tipps & Best Practices

### Kategorien konsistent halten

Verwende einheitliche Kategorienamen:

| Empfohlen | Vermeiden |
|-----------|-----------|
| Peripherie | peripherie, PERIPHERIE, Periperie |
| Kabel | kabel, Cables, Kabeln |
| Monitor | Monitore, Screen, Display |

### Standorte strukturieren

Verwende ein konsistentes Schema für Standorte:

```
Regal A1        - Regal A, Fach 1
Schrank B, F2   - Schrank B, Fach 2
Lager Nord, R3  - Lager Nord, Reihe 3
```

### Regelmäßige Backups

Sichere die Datenbankdatei regelmäßig:

```bash
# Backup erstellen
cp ~/.hardware-lager-cli/lager.db ~/backups/lager-$(date +%Y%m%d).db
```

### Datenbank zurücksetzen

Falls ein Neuanfang gewünscht ist:

```bash
# Datenbank löschen (VORSICHT: Alle Daten gehen verloren!)
rm ~/.hardware-lager-cli/lager.db

# Anwendung erstellt automatisch neue, leere Datenbank
java -jar target/hardware-lager.jar
```

## Fehlermeldungen

| Meldung | Ursache | Lösung |
|---------|---------|--------|
| `[FEHLER] Bitte nicht leer lassen.` | Leere Eingabe | Text eingeben |
| `[FEHLER] Bitte eine Zahl eingeben.` | Ungültige Zahl | Ganzzahl eingeben |
| `[FEHLER] Bitte eine Zahl >= 0 eingeben.` | Negative Menge | 0 oder positive Zahl |
| `[FEHLER] Artikel nicht gefunden` | Ungültige ID | ID aus Lagerbestand prüfen |
| `[FEHLER] Datenbank konnte nicht initialisiert werden.` | DB-Problem | Pfad und Berechtigungen prüfen |

## Tastaturkürzel

| Taste | Aktion |
|-------|--------|
| Strg+C | Anwendung sofort beenden |
| Strg+D (Unix) / Strg+Z (Windows) | EOF senden, Anwendung beenden |

## Nächste Schritte

- [Architektur](ARCHITEKTUR.md) - Technische Details verstehen
- [Tests](TESTS.md) - Testverfahren kennenlernen
- [CONTRIBUTING](../CONTRIBUTING.md) - Zum Projekt beitragen
