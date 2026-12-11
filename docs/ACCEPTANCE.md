# Manual acceptance / Ручная приёмка

No rendered-client or GameTest result is claimed by this PR. The pure audit
core is covered by deterministic JUnit tests in CI; the client workflow below
must be checked by a human on a real Minecraft 26.4 client before any release.

Этот PR не заявляет результатов рендер-клиента или GameTest. Ядро аудита
покрыто детерминированными JUnit-тестами в CI; клиентский сценарий ниже нужно
проверить человеку на настоящем клиенте Minecraft 26.4 перед любым релизом.

## Hosted CI (automatic)

- `ubuntu-24.04` default public runner, Microsoft JDK 25.
- Gradle wrapper validation + exact published Gradle 9.8.0 checksums
  (wrapper jar `238e777f…`, distribution `bafd5ce9…`).
- `./gradlew build` (compiles client+core, runs pure JUnit tests).
- JAR validation: `fabric.mod.json` id/version/license/environment/icon and
  client entrypoint, LICENSE file, EN/RU lang files, icon, client/core classes;
  prints the artifact SHA-256 and uploads `build/libs/` as an artifact.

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

Record: Minecraft/loader versions, wall facings tested, screenshots or chat
logs for steps 4-10, and any deviations, on the PR before review/merge.

## Known gaps before release

- No automated rendered-client/GameTest coverage yet (not claimed above).
- No in-world rendered highlight of the marked rectangle yet (chat audit only).
- Walls larger than 16x16 must be audited in sections (intentional cap).
