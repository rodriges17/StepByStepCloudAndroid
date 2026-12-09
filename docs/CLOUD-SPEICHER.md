# Figuren und Cloud-Speicher

Bibliotheken enthalten Zuordnungen zu Figuren, keine Figurenkopien. Eine freigegebene Zuordnung folgt immer dem aktuellen gemeinsamen Inhalt. Moderation betrifft die erste Aufnahme, nicht unabhängige Inhaltsstände pro Bibliothek.

## Wiederverwenden und Varianten

Beim Hochladen prüft die App SHA-256-Hashes der Originaldateien. Zugängliche Treffer können direkt referenziert werden. Für bewusst unabhängige Inhalte gibt es „Eigene Variante erstellen“. Das erstellt eigene Metadaten, verwendet Videos und JPEG-Vorschaubilder jedoch gemeinsam.

Nur eine exakt identische Datei ist ein Treffer. Neu komprimierte oder gekürzte Videos sind andere Dateien. Private fremde Figuren werden durch die Suche nicht offengelegt. Deshalb werden unbekannte Dateien zunächst in einen privaten Uploadbereich übertragen: Der Server berechnet den Hash selbst, führt identische Dateien zusammen und entfernt den temporären Upload. Ein vom Client behaupteter Hash gewährt niemals Zugriff. Auch parallele Finalisierungen werden serialisiert. Die Kontingentberechnung zählt einen Dateipfad pro Konto bzw. global einmal.

## Entfernen und Löschen

„Aus Bibliothek entfernen“ entfernt ausschliesslich die Zuordnung. Beim Löschen einer Cloud-Figur entfernt die App auch ihre Bibliothekszuordnungen. Lokale Kopien bleiben erhalten. Die App bietet keine Wiederherstellung gelöschter Cloud-Figuren an.

Die Wartung bereinigt gelöschte Inhalte nach der Schutzfrist. Dateien bleiben erhalten, solange sie von anderen Figuren oder laufenden Uploads referenziert werden.

Das Widerrufen öffentlicher Freigaben entfernt nach Bestätigung die öffentlichen Bibliothekszuordnungen. Private Zuordnungen bleiben bestehen. Das erneute Erlauben stellt entfernte Zuordnungen nicht automatisch wieder her.

## Betrieb

Migrationen in Reihenfolge anwenden, dann die Edge Function `cloud` aktualisieren. Die Migration `shared_media_maintenance` richtet mit pg_cron/pg_net einen durch ein Vault-Geheimnis geschützten Wartungsaufruf ein. Lokale Postgres-Distributionen ohne diese Erweiterungen überspringen ausschließlich die Zeitplanung. Die Wartung ergänzt fehlende serverseitig verifizierte Video-Hashes in kleinen Stapeln und bereinigt den Bestand. Die Plattformverwaltung bietet zusätzlich „Bestehende Videos auf Duplikate prüfen“.

Sämtliche öffentlich erreichbaren Tabellen bleiben für direkte Clientzugriffe gesperrt. Hash- und Wartungs-RPCs sind ausschließlich für die Serverrolle freigegeben. Medien-URLs erfordern weiterhin eine zugängliche Figurenrevision.

## Besitzerrechte und aktueller Cloudstand

Eine Cloudfigur hat genau einen aktuellen Inhalt. Speichern ersetzt diesen Inhalt in allen referenzierenden Bibliotheken; frühere Inhalte werden nicht als Versionen angeboten oder aufbewahrt. Eine technische Änderungskennung verhindert, dass gleichzeitige Uploads einander unbemerkt überschreiben. Alte Versions-IDs bleiben ausschließlich als Herkunftszuordnung lokaler Kopien erhalten.

Nur Besitzer und Plattformadministratoren dürfen eine Cloudfigur bearbeiten oder löschen. Bibliotheksbesitz, Mitgliedschaft und Beitragsrechte verleihen keine Bearbeitungsrechte an fremden Figuren.

Die lokale App kennzeichnet Herkunft und Verfügbarkeit einer Cloud-Figur. Details stehen unter [Lokale Cloud-Verfügbarkeit](LOKALE-CLOUD-VERFUEGBARKEIT.md).

## Bibliothek lesen und bearbeiten

Die Bibliothek öffnet als kompakte, nummerierte Figurenliste. Eine Zeile zeigt Vorschaubild, Titel und lokalen Status. Durch Antippen klappt die Figur mit Beschreibung, Tags, Vorschau und lokaler Übernahme auf; die zuvor geöffnete Figur klappt zu. Unter der Liste stehen Bibliothekslink und „Link kopieren“. Der Sammeldownload bleibt oberhalb der Liste.

Besitzer und Plattform-Administratoren öffnen „Bibliothek bearbeiten“. Unter „Figuren“ lassen sich Zuordnungen hinzufügen, entfernen und per Griff oder Pfeilen sortieren. „Einstellungen“ enthält Name, Beschreibung, Sichtbarkeit und Zugriff. „Bibliothek speichern“ übernimmt Metadaten, Figurenzuordnungen und Reihenfolge gemeinsam. Bei einem Konflikt bleibt der Entwurf erhalten; der aktuelle Stand kann neu geladen werden. Beim Verlassen stehen Speichern, Verwerfen und Weiter bearbeiten zur Wahl.

„Figuren hinzufügen“ bietet eine Mehrfachauswahl aus Meine Cloud-Figuren. Bereits enthaltene Figuren sind markiert. „Neue Figur hochladen“ verwendet eine lokale Figur und den normalen Upload-Ablauf. Der Upload speichert zunächst nur in Meine Cloud-Figuren. Die Bibliothekszuordnung bleibt bis zum Speichern ein Entwurf; beim Abbrechen der Bibliotheksbearbeitung bleibt die hochgeladene Cloud-Figur erhalten.

### Eigene Cloud-Figuren

Die Übersicht zeigt Vorschaubild, Name und lokalen Status. Ein Klick klappt eine Figur auf und schließt die zuvor geöffnete. Im Tab **Figur** findest du die Videovorschau und die lokale Übernahme. **Verwalten** enthält Bibliothekszuordnung, eigene Variante, öffentliche Freigabe und Löschen. Beim Schließen oder Tabwechsel stoppt eine laufende Vorschau. Rechte und Bestätigungen bleiben unverändert.


### Zurück, Anmeldung und Metadaten

Aus einer Bibliothek führen der obere Zurück-Pfeil, der Link „Zurück zu allen Bibliotheken“ und Android-Zurück zur Bibliotheksübersicht. Aus der Bearbeitung geht es zunächst zur Bibliotheksansicht; offene Änderungen werden vorher abgefragt. Gäste öffnen die Anmeldung über das Icon rechts neben „Cloud-Speicher“. Nach erfolgreicher Anmeldung bleibt die aktuelle Bibliothek oder Übersicht geöffnet.

Downloads übernehmen Beschreibung und Tags. Bereits vorhandene lokale Figuren erhalten nur fehlende Angaben; eigene Angaben und Lernstatus bleiben erhalten. Nur ausdrücklich bestätigtes Ersetzen übernimmt die Cloud-Angaben vollständig.

Die Kartendarstellung und Videovorschauen beschreibt [Gemeinsame Figurenkarten](FIGURENKARTEN.md).
