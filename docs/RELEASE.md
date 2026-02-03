# Release-Checkliste

Diese Checkliste ist für ein sauberes, reproduzierbares Release gedacht.

## 1) Vorbereitungen

- [ ] Working Tree sauber (keine uncommitted Änderungen)
- [ ] CI grün (GitHub Actions: CI Workflow)
- [ ] `CHANGELOG.md` aktualisiert (Keep a Changelog)
- [ ] Version konsistent:
  - `pom.xml` `<version>`
  - CLI Banner (`Main.APP_TITLE`)
  - `CHANGELOG.md`

## 2) Build lokal prüfen

```bash
./mvnw clean test
./mvnw clean package
java -jar target/hardware-lager.jar
```

## 3) Git Tag erstellen

```bash
git tag -a v1.0.0 -m "Release v1.0.0"
git push origin v1.0.0
```

## 4) GitHub Release (optional)

- Release Notes aus dem `CHANGELOG.md` übernehmen
- `target/hardware-lager.jar` als Asset hochladen

