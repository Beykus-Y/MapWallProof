# Manual acceptance / Ручная приёмка

The pure audit core is covered by deterministic JUnit tests in CI, and one
bounded scenario is covered by an automated Fabric client gametest on a real
integrated Minecraft 26.4 client in hosted CI (see below). That automated
scenario does not replace the manual checklist: filled/rotated/duplicate maps
and the vanilla-server check still need a human on a real client before any
stable release.

Scoped public alpha: once hosted CI (JUnit + real-client gametest) is green
on this exact commit, this draft-PR state is the scoped public-alpha scope.
It is not stable and no tag/release is created by it. NORTH/SOUTH/WEST
in-world audits, filled/rotated/duplicate maps and the remote vanilla-server
check remain manual before stable.

Ядро аудита покрыто детерминированными JUnit-тестами в CI, а один ограниченный
сценарий покрыт автоматическим клиентским GameTest на настоящем интегрированном
клиенте Minecraft 26.4 в hosted CI (см. ниже). Этот автоматический сценарий не
заменяет ручной чеклист: заполненные/повёрнутые/дублирующиеся карты и проверка
на ванильном сервере по-прежнему требуют человека на настоящем клиенте перед
стабильной версией. При зелёном hosted CI для этого коммита состояние draft PR —
ограниченная публичная альфа; NORTH/SOUTH/WEST в мире, заполненные карты и
удалённая проверка на ванильном сервере остаются ручными перед stable.

## Hosted CI (automatic)

- `ubuntu-24.04` default public runner, Microsoft JDK 25.
- Gradle wrapper validation + exact published Gradle 9.8.0 checksums
  (wrapper jar `238e777f…`, distribution `bafd5ce9…`).
- `./gradlew build` (compiles client+core, runs pure JUnit tests including the
  deterministic corner-selection ownership lifecycle: same-level retention and
  A→null→B / direct A→B clearing, where A/B are identity tokens for successive
  client level instances).
- JAR validation: `fabric.mod.json` id/version/license/environment/icon and
  client entrypoint, LICENSE file, EN/RU lang files, icon, client/core classes;
  prints the artifact SHA-256 and uploads `build/libs/` as an artifact.
- Fabric client smoke (`client-smoke.yml`): a real integrated 26.4 client
  under Xvfb (software rendering, no session/auth involved) places a bounded
  EAST-facing item-frame wall (3 tracked empty frames, 1 cell with no frame),
  marks both corners with the native audit key, and asserts the chat report:
  `2×2 facing EAST`, rows `. .` / `? .`, empty frames 3, unknown 1. Screenshots
  and the client log are uploaded as artifacts.
- World-owner transition (same client gametest, after the EAST audit above):
  a new first corner is left pending in the first integrated session, the
  world is closed (disconnect, level `null`), and the same save is reopened
  via `TestWorldSave.open()` as a second successive integrated session — a
  new `ClientLevel` instance (the proven successive-context pattern in Fabric
  API 0.169.3+26.4; not a distinct save/dimension/server). The first
  audit-key press in the reopened world, aimed at a same-facing EAST frame,
  must mark corner 1 and produce no new audit message; a second press in that
  same reopened level audits the wall normally. The direct A→B instance
  switch with no `null` gap is covered deterministically by the JUnit
  ownership seam above, since the gametest harness can only close/reopen
  through disconnect.

## Manual client checklist / Чеклист ручной проверки

Environment: Minecraft 26.4 (stable), Java 25, Fabric Loader 0.20.1,
Fabric API 0.169.3+26.4, MapWallProof jar from the CI artifact of this PR.
Single-player or a server you own; client-only behaviour must also work
connected to a vanilla server (no server install).

1. **Load:** game starts, mod shows in the mod list, no crash on joining a
   world; key `P` (or the rebound audit key) is listed under Controls/Misc.
2. **Aim feedback:** pressing the key without aiming at a frame prints the
   "aim at an item frame" message and changes nothing.
3. **Corner marking:** aiming at a frame on a vertical map wall marks corner 1
   with its coordinates; aiming at a frame facing UP/DOWN prints the
   vertical-only message.
4. **Audit output:** aiming at the opposite corner frame of a small (e.g.
   3x2) complete map wall prints rows top-first/left-to-right matching the
   on-screen wall; map ids match the framed maps.
5. **Empty vs unknown:** remove one map so a frame is empty (expect `.`) and
   leave one cell without any frame inside the rectangle (expect `?`, not
   `.`); confirm the chat note says `?` is not proof of absence.
6. **Rotation:** rotate one framed map (expect `~n` and a rotated count).
7. **Duplicate warning:** place two copies of the same map id (expect the
   duplicate warning line, worded as a warning, not an error).
8. **Other item / facing:** frame a non-map item (`x`); if a frame with a
   different facing can be placed in the rectangle, expect `!`.
9. **Cap and geometry rejection:** marking corners 17 cells apart, or corners
   on different planes/facings, is rejected and clears the selection.
10. **Directions:** repeat a compact audit on NORTH-, SOUTH-, EAST- and
    WEST-facing walls; left-to-right order must match what the player sees
    facing each wall.
11. **Restart:** after an audit, pressing the key on a new frame starts a new
    corner-1 selection.
12. **Vanilla server:** connect to a vanilla (no Fabric) server and repeat
    steps 3-4; the game must behave identically, with no disconnects or
    kicked-client errors, because no packets are sent.
13. **World switch:** mark corner 1 in one world/dimension, then disconnect
    (or change dimension/world) and press the audit key aimed at a same-facing
    frame in the new world: it must mark a new corner 1 there, not audit the
    previous world's corner.

Record: Minecraft/loader versions, wall facings tested, screenshots or chat
logs for steps 4-10, and any deviations, on the PR before review/merge.

## Known gaps before stable

- Scoped public alpha only, once hosted CI is green on this exact commit; no
  tag or release is created by the alpha state.
- Automated client coverage is one EAST-wall scenario (empty vs unknown) plus
  the reopened-world (disconnect → new `ClientLevel` instance) selection
  transition in the same gametest; the direct A→B switch with no disconnect
  gap is covered by the deterministic JUnit ownership seam only.
- Manual before stable: NORTH-, SOUTH- and WEST-facing in-world audits (step
  10), filled/rotated/duplicate maps (steps 4, 6-8) and the remote
  vanilla-server check (step 12) are not automated yet.
- No in-world rendered highlight of the marked rectangle yet (chat audit only).
- Walls larger than 16x16 must be audited in sections (intentional cap).
