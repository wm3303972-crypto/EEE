# AdvancedMute

Paper-Plugin für Java 21 mit SQLite, permanenten und temporären Text-Mutes sowie optionaler Simple-Voice-Chat-Integration.

## Funktionen

- `/mute <player> [reason]`
- `/unmute <player>`
- `/tempmute <player> <duration> [reason]` — sperrt Textchat und Simple Voice Chat gemeinsam
- `/tempunmute <player>` — entfernt ausschließlich temporäre Mutes
- Dauerformate: `10s`, `5m`, `2h`, `3d`, `1w`
- SQLite speichert UUID, Spielernamen, Moderator, Grund, Startzeit und Ablaufzeit.
- Offline-Spieler werden über gespeicherte Offline-Spielerprofile unterstützt.
- Ablauf wird nach Neustart anhand des gespeicherten Unix-Zeitstempels neu bewertet.
- `advancedmute.bypass` umgeht Text- und Voice-Chat-Mute-Prüfungen.

## Bauen

Voraussetzungen: JDK 21 und Maven 3.9+.

```bash
mvn clean package
```

Die fertige Datei liegt unter `target/AdvancedMute-1.0.0.jar`.

## Installation

1. Paper 1.21.8 oder kompatibel mit Java 21 verwenden.
2. `AdvancedMute-1.0.0.jar` in den Ordner `plugins/` kopieren.
3. Für Voice-Chat-Mutes zusätzlich Simple Voice Chat (Bukkit/Paper-Serverversion) installieren.
4. Server starten.
5. Nachrichten in `plugins/AdvancedMute/messages.yml` anpassen und bei Bedarf den Server neu starten.

Ohne Simple Voice Chat funktioniert AdvancedMute weiterhin mit Text-Mutes. Ist Simple Voice Chat vorhanden, registriert AdvancedMute einen `MicrophonePacketEvent`-Listener und verwirft Mikrofonpakete gemuteter UUIDs. Die Voice-Chat-API ist `provided` und wird nicht in das Plugin-JAR eingebettet; `softdepend` hält die Integration optional.

## Permissions

| Permission | Zweck |
|---|---|
| `advancedmute.mute` | permanent muten |
| `advancedmute.unmute` | jeden Mute entfernen |
| `advancedmute.tempmute` | temporär muten |
| `advancedmute.tempunmute` | ausschließlich temporäre Mutes entfernen |
| `advancedmute.bypass` | Chat-/Voice-Mute umgehen |
| `advancedmute.admin` | alle Moderator-Permissions |

## Nachrichtenformat

`messages.yml` unterstützt MiniMessage-Tags (z. B. `<red>Text</red>`) sowie klassische `&`-Farbcodes. Sobald ein Eintrag MiniMessage-Tags enthält, wird er als MiniMessage interpretiert. `%prefix%`, `%player%`, `%reason%` und `%time%` sind Platzhalter.

## Hinweise zur Datenhaltung

Die SQLite-Datei `plugins/AdvancedMute/mutes.db` wird automatisch angelegt. Datenbank-Schreibvorgänge laufen über einen einzelnen Hintergrundthread; der aktive Mute-Zustand wird thread-safe im Speicher gehalten. Abgelaufene Einträge werden beim Start und anschließend jede Sekunde entfernt.

Die Simple Voice Chat API bietet das serverseitige `MicrophonePacketEvent`; AdvancedMute storniert diese Pakete für gemutete Spieler. Der Event-Handler prüft dieselbe UUID-/Ablaufzeitquelle wie der Textchat, daher gibt es keine getrennte Voice-Mute-Laufzeit.


## GitHub Actions: JAR automatisch bauen

Das Repository enthält `.github/workflows/build.yml`. So verwendest du es:

1. Erstelle auf GitHub ein neues Repository.
2. Lade den gesamten Inhalt dieses Projekts hoch (einschließlich des versteckten Ordners `.github`).
3. Öffne im Repository den Tab **Actions**.
4. Wähle **Build AdvancedMute** und klicke bei Bedarf auf **Run workflow**. Ein Build startet außerdem automatisch bei Pushes und Pull Requests auf `main` oder `master`.
5. Öffne den abgeschlossenen Workflow-Lauf.
6. Unter **Artifacts** findest du `AdvancedMute-JAR`. Lade das ZIP herunter und entpacke darin die `AdvancedMute-1.0.0.jar`.

Bei einem roten Build öffne den Workflow-Lauf und prüfe den Schritt **Build plugin**. Dort zeigt Maven den konkreten Kompilier- oder Abhängigkeitsfehler.
