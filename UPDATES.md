# Updates

Neuester Eintrag oben.

## 2026-12-11 (2)

Mod-Version 2.8.0 → 2.9.0. Abhängigkeiten unverändert.

### Versionsprüfung über die Mod Protocol API

- Der eigene Handshake (Paket `feature/handshake`, Versions-Payloads, Konfigurations-Task) ist entfallen. Stattdessen steht in
  `fabric.mod.json` unter `custom` → `fabric:mod_protocol_v1` die Bedingung `"require_client": "${version}"`.
- Der Server lässt weiterhin nur Clients mit genau derselben Mod-Version ein. Clients ohne die Mod oder mit Vanilla-Minecraft
  lehnt er ab. Die Meldung ist übersetzt und listet alle abweichenden Mods auf einmal, nicht mehr nur die erste.
- Wie bisher verlangt nur der Server die Mod. Ein Client mit der Mod kann weiterhin andere Server betreten.
- Der Gametest gegen den dedizierten Server prüft jetzt, dass der Server die Protokollversion des Clients kennt.
- Die Mod Protocol API ist in der Fabric API noch als experimentell markiert. Sie ist aber Teil der Fabric API und wird mit ihr ausgeliefert.

### Kontexte für Tasten (Key Mapping API)

- V (Raketenstart) und N (Nachtsicht) wirken nur im Spiel (`IN_GAME`).
- Die Steuerung zeigt Konflikte damit nur noch, wenn beide Tasten in derselben Situation wirken.

## 2026-12-11

Update auf Minecraft 26.4, Mod-Version 2.7.0 → 2.8.0.

| | Alt | Neu |
|---|---|---|
| Minecraft | 26.3 | 26.4 |
| Fabric API | 0.165.0+26.3 | 0.169.3+26.4 |
| Fabric Loom | 1.19.3 | 1.20.1 |
| Gradle (Wrapper) | 9.8.2 | 9.9.4 |
| Fabric Loader | 0.20.1 | 0.20.1 (weiterhin aktuell) |
| Java | 25 | 25 (unverändert, auch 26.4 verlangt Java 25) |

Loom 1.20 braucht mindestens Gradle 9.9.

### Auswirkungen

- Server und alle Mitspieler brauchen Minecraft 26.4 und diese Mod-Version. Der Handshake lehnt ältere Versionen beim Beitritt ab.
- Im Launcher gilt jetzt das Profil **fabric-loader-26.4**. `installieren.cmd` richtet es ein.
- Eine Welt, die einmal mit 26.4 geöffnet wurde, lässt sich mit 26.3 nicht mehr öffnen.

### Anpassungen am Code

- `Mth.clamp` gibt es nicht mehr, ersetzt durch `Math.clamp` aus Java (Baumschubser).
- Blockgeräusche sind datengetrieben (`BlockState.getSounds(level)`), `SoundType` ist entfallen (Baumschubser, Fallgeräusch und Hackgeräusch).
- `spawnAfterBreak` braucht den abbauenden Spieler (Bergmann).
- Ladebalken der Elytra-Rüstung: `RenderPipelines` ist entfallen, `fill` ohne Pipeline nutzt den Standard.
- Nachtsicht: `AttachmentRegistry.builder()` ist veraltet, ersetzt durch `AttachmentRegistry.create(id, builder -> ...)`.

### Offene Punkte und Empfehlungen

- **Mod Protocol API** (seit Fabric API 0.167): umgesetzt, siehe Eintrag „2026-12-11 (2)“.
- **Key-Mapping-Kontexte** (seit Fabric API 0.167): umgesetzt, siehe Eintrag „2026-12-11 (2)“.
- `Item.appendHoverText` ist als veraltet markiert, wird von Minecraft aber selbst noch überschrieben (z. B. Schmiedevorlagen). Die Elytra-Rüstung nutzt es weiter.
- Minecraft 26.4.1 ist als Release Candidate angekündigt.
