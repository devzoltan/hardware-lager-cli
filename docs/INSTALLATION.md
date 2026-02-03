# Installationsanleitung

Diese Anleitung beschreibt die Installation und Einrichtung von Hardware-Lager CLI auf verschiedenen Betriebssystemen.

## Inhaltsverzeichnis

- [Systemvoraussetzungen](#systemvoraussetzungen)
- [Installation unter Windows](#installation-unter-windows)
- [Installation unter Linux](#installation-unter-linux)
- [Installation unter macOS](#installation-unter-macos)
- [Build aus Quellcode](#build-aus-quellcode)
- [Problembehandlung](#problembehandlung)

## Systemvoraussetzungen

### Mindestanforderungen

| Komponente | Version | Hinweis |
|------------|---------|---------|
| **Java** | 17+ | JDK oder JRE |
| **Maven** | 3.8+ | Optional, Maven Wrapper enthalten |
| **Festplatte** | ~50 MB | Für JAR und Datenbank |
| **RAM** | 256 MB | Für die Anwendung |

### Java-Installation überprüfen

```bash
java -version
```

Erwartete Ausgabe (Beispiel):
```
openjdk version "17.0.2" 2022-01-18
OpenJDK Runtime Environment (build 17.0.2+8-86)
OpenJDK 64-Bit Server VM (build 17.0.2+8-86, mixed mode, sharing)
```

## Installation unter Windows

### 1. Java installieren (falls nicht vorhanden)

1. Lade das JDK von [Adoptium](https://adoptium.net/) herunter
2. Führe den Installer aus
3. Setze die Umgebungsvariable `JAVA_HOME`:
   - Systemsteuerung → System → Erweiterte Systemeinstellungen
   - Umgebungsvariablen → Neue Systemvariable
   - Name: `JAVA_HOME`, Wert: `C:\Program Files\Eclipse Adoptium\jdk-17.x.x`
4. Füge `%JAVA_HOME%\bin` zur PATH-Variable hinzu

### 2. Projekt herunterladen

**Option A: Mit Git**
```cmd
git clone https://github.com/devzoltan/hardware-lager-cli.git
cd hardware-lager-cli
```

**Option B: Als ZIP**
1. Lade das Repository als ZIP herunter
2. Entpacke in einen Ordner deiner Wahl
3. Öffne PowerShell oder Eingabeaufforderung im Projektordner

### 3. Projekt bauen

```cmd
mvnw.cmd clean package
```

### 4. Anwendung starten

```cmd
java -jar target\hardware-lager.jar
```

### Optionale Windows-Verknüpfung

Erstelle eine Batch-Datei `start-lager.bat`:
```batch
@echo off
cd /d %~dp0
java -jar target\hardware-lager.jar
pause
```

## Installation unter Linux

### 1. Java installieren

**Debian/Ubuntu:**
```bash
sudo apt update
sudo apt install openjdk-17-jdk
```

**Fedora/RHEL:**
```bash
sudo dnf install java-17-openjdk-devel
```

**Arch Linux:**
```bash
sudo pacman -S jdk17-openjdk
```

### 2. Projekt klonen und bauen

```bash
git clone https://github.com/devzoltan/hardware-lager-cli.git
cd hardware-lager-cli
chmod +x mvnw
./mvnw clean package
```

### 3. Anwendung starten

```bash
java -jar target/hardware-lager.jar
```

### Optionales Shell-Alias

Füge zu `~/.bashrc` oder `~/.zshrc` hinzu:
```bash
alias lager='java -jar /pfad/zu/hardware-lager-cli/target/hardware-lager.jar'
```

## Installation unter macOS

### 1. Java installieren

**Mit Homebrew:**
```bash
brew install openjdk@17
```

**Oder Adoptium-Installer verwenden**

### 2. Projekt klonen und bauen

```bash
git clone https://github.com/devzoltan/hardware-lager-cli.git
cd hardware-lager-cli
chmod +x mvnw
./mvnw clean package
```

### 3. Anwendung starten

```bash
java -jar target/hardware-lager.jar
```

## Build aus Quellcode

### Vollständiger Build-Prozess

```bash
# Repository klonen
git clone https://github.com/devzoltan/hardware-lager-cli.git
cd hardware-lager-cli

# Abhängigkeiten herunterladen und kompilieren
./mvnw clean compile

# Tests ausführen
./mvnw test

# Fat-JAR erstellen
./mvnw package

# JAR-Größe überprüfen
ls -lh target/hardware-lager.jar
```

### Build ohne Tests

```bash
./mvnw package -DskipTests
```

### Projekt bereinigen

```bash
./mvnw clean
```

## Datenbankpfad

Die Datenbank wird standardmäßig hier angelegt:

| Betriebssystem | Standardpfad |
|----------------|--------------|
| Windows | `C:\Users\<Benutzername>\.hardware-lager-cli\lager.db` |
| Linux | `/home/<Benutzername>/.hardware-lager-cli/lager.db` |
| macOS | `/Users/<Benutzername>/.hardware-lager-cli/lager.db` |

### Benutzerdefinierten Pfad setzen

```bash
# Via JVM-Property
java -Dlager.db.path=/mein/pfad/lager.db -jar target/hardware-lager.jar

# Via Umgebungsvariable
export LAGER_DB_PATH=/mein/pfad/lager.db
java -jar target/hardware-lager.jar
```

## Problembehandlung

### "java: command not found"

**Ursache:** Java ist nicht installiert oder nicht im PATH.

**Lösung:**
1. Java installieren (siehe oben)
2. PATH-Variable überprüfen
3. Terminal/Eingabeaufforderung neu öffnen

### "Error: Invalid or corrupt jarfile"

**Ursache:** JAR nicht vollständig gebaut.

**Lösung:**
```bash
./mvnw clean package
```

### Umlaute werden falsch angezeigt

**Ursache:** Terminal verwendet nicht UTF-8.

**Lösung Windows (PowerShell):**
```powershell
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8
```

**Lösung mit JVM-Flag:**
```bash
java -Dlager.forceUtf8=true -jar target/hardware-lager.jar
```

### Datenbank ist gesperrt

**Ursache:** Eine andere Instanz läuft noch.

**Lösung:**
1. Alle Instanzen der Anwendung beenden
2. Ggf. `.lck`-Dateien im DB-Verzeichnis löschen
3. Anwendung neu starten

### Maven-Download-Fehler

**Ursache:** Netzwerkprobleme oder Firewall.

**Lösung:**
```bash
# Mit verbose Output
./mvnw clean package -X

# Offline-Modus (falls Abhängigkeiten bereits vorhanden)
./mvnw package -o
```

## Nächste Schritte

Nach erfolgreicher Installation:

1. Lies die [Nutzungsanleitung](NUTZUNG.md)
2. Führe die Anwendung aus und lege erste Artikel an
3. Bei Fragen: [Issues](https://github.com/devzoltan/hardware-lager-cli/issues) erstellen
