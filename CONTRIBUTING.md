# Mitwirken an Hardware-Lager CLI

Vielen Dank für dein Interesse, zu diesem Projekt beizutragen! Dieses Dokument erklärt, wie du dich beteiligen kannst.

## Inhaltsverzeichnis

- [Verhaltenskodex](#verhaltenskodex)
- [Wie kann ich beitragen?](#wie-kann-ich-beitragen)
- [Entwicklungsumgebung einrichten](#entwicklungsumgebung-einrichten)
- [Code-Stil](#code-stil)
- [Commit-Nachrichten](#commit-nachrichten)
- [Pull Request Prozess](#pull-request-prozess)

## Verhaltenskodex

Dieses Projekt und alle Beteiligten unterliegen unserem [Verhaltenskodex](CODE_OF_CONDUCT.md). Durch deine Teilnahme wird erwartet, dass du diesen Kodex einhältst.

## Wie kann ich beitragen?

### Fehler melden

Bevor du einen Fehler meldest:

1. Überprüfe die [bestehenden Issues](https://github.com/devzoltan/hardware-lager-cli/issues), ob der Fehler bereits gemeldet wurde
2. Stelle sicher, dass du die neueste Version verwendest
3. Erstelle ein minimales, reproduzierbares Beispiel

Wenn du einen neuen Fehler melden möchtest, erstelle ein Issue mit folgenden Informationen:

- **Beschreibung**: Klare Beschreibung des Fehlers
- **Schritte zur Reproduktion**: Detaillierte Schritte, um den Fehler zu reproduzieren
- **Erwartetes Verhalten**: Was sollte passieren?
- **Tatsächliches Verhalten**: Was passiert stattdessen?
- **Umgebung**: Java-Version, Betriebssystem, etc.
- **Logs/Screenshots**: Falls relevant

### Feature-Anfragen

Feature-Anfragen sind willkommen! Bitte beschreibe:

- **Anwendungsfall**: Warum wird dieses Feature benötigt?
- **Vorgeschlagene Lösung**: Wie könnte das Feature aussehen?
- **Alternativen**: Hast du alternative Lösungen in Betracht gezogen?

### Code beitragen

1. Fork das Repository
2. Erstelle einen Feature-Branch (`git checkout -b feature/MeinFeature`)
3. Implementiere deine Änderungen
4. Schreibe oder aktualisiere Tests
5. Stelle sicher, dass alle Tests bestehen
6. Committe deine Änderungen
7. Push zum Branch (`git push origin feature/MeinFeature`)
8. Erstelle einen Pull Request

## Entwicklungsumgebung einrichten

### Voraussetzungen

- Java 17 oder höher
- Maven 3.8+ (oder den integrierten Maven Wrapper verwenden)
- Git

### Projekt klonen und bauen

```bash
# Repository klonen
git clone https://github.com/devzoltan/hardware-lager-cli.git
cd hardware-lager-cli

# Projekt bauen
./mvnw clean compile

# Tests ausführen
./mvnw test

# JAR erstellen
./mvnw package
```

### IDE-Empfehlungen

- **IntelliJ IDEA** (Community oder Ultimate)
- **Eclipse** mit Maven-Integration
- **VS Code** mit Java Extension Pack

## Code-Stil

### Java-Konventionen

- **Einrückung**: 4 Leerzeichen (keine Tabs)
- **Zeilenlänge**: Maximal 120 Zeichen
- **Sprache**: Code und Kommentare auf Englisch, UI-Texte auf Deutsch
- **Klammern**: Öffnende Klammer am Ende der Zeile

### Beispiel

```java
public class BeispielKlasse {

    private static final int KONSTANTE = 42;

    public void meineMethode(String parameter) {
        if (parameter != null) {
            // Logik hier
        }
    }
}
```

### Dokumentation

- Alle öffentlichen Klassen und Methoden sollten Javadoc haben
- Komplexe Algorithmen sollten Inline-Kommentare enthalten
- README und Dokumentation auf Deutsch

## Commit-Nachrichten

Verwende aussagekräftige Commit-Nachrichten im folgenden Format:

```
<typ>: <kurze Beschreibung>

[optionaler Hauptteil]

[optionaler Footer]
```

### Typen

- `feat`: Neues Feature
- `fix`: Fehlerbehebung
- `docs`: Nur Dokumentation
- `style`: Formatierung, keine Code-Änderung
- `refactor`: Code-Refactoring
- `test`: Tests hinzufügen oder korrigieren
- `chore`: Build-Prozess oder Hilfswerkzeuge

### Beispiele

```
feat: Suchfunktion für Artikel implementiert

fix: NullPointerException bei leerer Datenbank behoben

docs: README mit Installationsanleitung aktualisiert

test: Unit-Tests für WarehouseDAO hinzugefügt
```

## Pull Request Prozess

1. **Vor dem PR**:
   - Stelle sicher, dass alle Tests bestehen (`./mvnw test`)
   - Aktualisiere die Dokumentation falls nötig
   - Halte den PR fokussiert auf eine Änderung

2. **PR-Beschreibung**:
   - Beschreibe die Änderungen klar
   - Verlinke relevante Issues (z.B. "Fixes #123")
   - Füge Screenshots hinzu, falls UI betroffen ist

3. **Code Review**:
   - Sei offen für Feedback
   - Beantworte Fragen zeitnah
   - Nimm gewünschte Änderungen vor

4. **Nach dem Merge**:
   - Lösche deinen Feature-Branch
   - Feiere deinen Beitrag! 🎉

## Fragen?

Bei Fragen kannst du:

- Ein Issue erstellen
- Den Maintainer kontaktieren: [@devzoltan](https://github.com/devzoltan)

---

Nochmals vielen Dank für deinen Beitrag! 🙏
