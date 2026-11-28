# Step by Step – Android-App

**Deine Schritte. Dein Tempo.** Speichere Tanzfiguren mit eigenen Videos, Beschreibungen und Tags. Die Android-App ab **Android 8 (API 26)** kann lokal gespeicherte Figuren offline abspielen und auf Cloud-Bibliotheken zugreifen.

## APK installieren

1. Öffne den [Workflow Android APK](https://github.com/rodriges17/StepByStepCloudAndroid/actions/workflows/android-apk.yml) und wähle einen erfolgreichen Lauf auf `main`.
2. Lade unter **Artifacts** das Archiv **StepByStep-Android-debug-apk** herunter. Für den Download kann eine GitHub-Anmeldung nötig sein. Die APK-Artefakte sind 30 Tage verfügbar.
3. Entpacke das Archiv und öffne `app-debug.apk` auf deinem Android-Gerät. Android kann dich auffordern, die Installation aus dieser Quelle zu erlauben.

Die verteilten APKs verwenden dieselbe Signatur, damit Android sie als Updates installieren kann.

## App nutzen

- **Figuren verwalten.** Speichere mehrere Videos je Figur und organisiere deine Sammlung mit Beschreibungen, Tags und Lernständen. Neue Videos kannst du beim Import in der Vorschau prüfen.
- **Offline üben.** Der Lernplayer bietet Videowahl, Wiedergabetempo von 0,25× bis 1×, Zeitleiste, 5-Sekunden-Sprünge, Fit/Crop und eine A–B-Schleife. Eigene und heruntergeladene Figuren findest du unter **Figuren**.
- **Cloud-Bibliotheken nutzen.** Öffentliche Bibliotheken sind ohne Konto zugänglich, private nach Freigabe. Einzelne Figuren oder ganze Bibliotheken lassen sich lokal verfügbar machen. Eine Cloud-Figur hat einen aktuellen Inhalt, den mehrere Bibliotheken referenzieren können.
- **Speichern, teilen und sichern.** Verwende den App-Speicher oder einen verbundenen Geräteordner. Über das Android-Teilen-Menü kann die App Videos und Figuren-ZIPs empfangen. Figuren-ZIPs sind mit den PWAs kompatibel. Vollständige Backups sichern zusätzlich die persönlichen Lernstände.

[Bibliotheken teilen](https://rodriges17.github.io/StepByStepCloudPWA/anleitungen/teilen.html) · [Personen und Zugriff verwalten](https://rodriges17.github.io/StepByStepCloudPWA/anleitungen/benutzerverwaltung.html)

## Entwicklung

[CloudUiActivity](app/src/main/java/com/stepbystep/salsa/CloudUiActivity.kt) lädt die mitgelieferte WebView-Oberfläche aus [`app/src/main/assets/`](app/src/main/assets/). Die Kotlin-Brücken binden Android-Dateiauswahl, Ordnerzugriff, Teilen und Vollbild an. Die Supabase-Migrationen und die Edge Function liegen im [Cloud-PWA-Repository](https://github.com/rodriges17/StepByStepCloudPWA/tree/main/supabase).

Für die lokalen Prüfungen brauchst du Node.js 22, JDK 17, Gradle 8.9, Android SDK 35 und Build Tools 35.0.0.

```sh
npm ci
npm test
npx playwright install chromium
npm run test:bridge
gradle :app:testDebugUnitTest :app:assembleDebug
# Mit gestartetem Emulator oder verbundenem Android-Gerät
gradle :app:connectedDebugAndroidTest
```

Der [APK-Workflow](.github/workflows/android-apk.yml) führt JavaScript-, Bridge-, Gradle- und Emulatorprüfungen aus. Pull Requests prüfen den Build. Reguläre Markdown-Änderungen lösen keinen APK-Lauf aus. Die Verteilungs-APK wird mit dem hinterlegten Schlüssel gebaut und ihr Zertifikat vor dem Upload geprüft.

### Signierung der Verteilungs-APK

Die GitHub Actions Secrets `STEPBYSTEP_SIGNING_KEYSTORE_BASE64` und `STEPBYSTEP_SIGNING_PASSWORD` enthalten den privaten PKCS12-Keystore mit Alias `stepbystep` und das zugehörige Passwort. Die Actions-Variable `STEPBYSTEP_SIGNING_CERT_SHA256` enthält den Fingerabdruck des öffentlichen Signierzertifikats.

- [Android-Teilen-Empfang](docs/NATIVE-EINGEHENDE-UEBERGABE.md)
- [Speichern und Teilen unter Android](docs/NATIVE-DATEIUEBERGABE.md)
- [Geräteordner-Schreibvorgänge](docs/NATIVE-ORDNERSCHREIBEN.md)

## Weitere Varianten

- [Cloud-PWA für Browser und Startbildschirm](https://github.com/rodriges17/StepByStepCloudPWA)
- [Lokale PWA ohne Cloud-Speicher](https://github.com/rodriges17/StepByStepLocalPWA)
- [Native iPhone-App](https://github.com/rodriges17/StepByStepCloudIOS)
