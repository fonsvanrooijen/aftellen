# Aftellen

Android-app met een widget (1 breed × 3 hoog) die aftelt naar drie zelfgekozen datums.

- Per moment: naam en datum, ingesteld in de app.
- Widget: drie ringen onder elkaar met het aantal dagen in het midden. De ring loopt
  voller naarmate de datum dichterbij komt (vanaf de dag waarop je de datum koos).
- Kleuren volgen de accentkleur van je telefoon (Material You), met per ring een eigen tint
  en een iets donkerder midden. Licht/donker volgt het systeem.
- Op de dag zelf staat er "Vandaag!", daarna "Voorbij".
- De widget ververst kort na middernacht.

Vereist Android 12 of nieuwer.

## Bouwen

```bash
cd aftel-app
./gradlew assembleRelease
# APK: app/build/outputs/apk/release/app-release.apk
```

Elke push naar `aftel-app/` bouwt de APK ook via GitHub Actions (tab *Actions* → artifact *Aftellen-apk*).
