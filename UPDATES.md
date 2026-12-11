# Updates

Neuester Eintrag oben.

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

- **Mod Protocol API** (seit Fabric API 0.167): Sie prüft beim Beitritt, ob Client und Server passende Protokollversionen haben, deklariert in `fabric.mod.json`. Sie könnte den eigenen Handshake ersetzen. Das betrifft das gemeinsame Grundgerüst aller Mods und ist noch nicht umgesetzt.
- **Key-Mapping-Kontexte** (seit Fabric API 0.167): Tasten, die nur im Spiel oder nur in Menüs wirken, würden sich dann nicht mehr gegenseitig als Konflikt melden. Noch nicht umgesetzt.
- `Item.appendHoverText` ist als veraltet markiert, wird von Minecraft aber selbst noch überschrieben (z. B. Schmiedevorlagen). Die Elytra-Rüstung nutzt es weiter.
- Minecraft 26.4.1 ist als Release Candidate angekündigt.
