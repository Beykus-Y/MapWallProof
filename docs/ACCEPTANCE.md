# Manual acceptance / Ручная приёмка

The pure audit core is covered by deterministic JUnit tests. Hosted CI drives
a real integrated Minecraft 26.4 client. The
[public alpha.1 tag](https://github.com/Beykus-Y/MapWallProof/releases/tag/v0.1.0-alpha.1)
proved the EAST fixture and same-save reopen. Post-tag main adds scripted
fixtures for NORTH, SOUTH and WEST without changing the product runtime.
None of these runs used a separate remote server.

Ядро аудита покрыто детерминированными JUnit-тестами. Hosted CI запускает
интегрированный клиент Minecraft 26.4. На теге alpha.1 проверены стена EAST
и повторное открытие того же сохранения. После тега в main добавлены проверки
стен NORTH, SOUTH и WEST без изменения кода самого мода. Отдельный сетевой
сервер в этих прогонах не использовался.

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
- **Released alpha.1** (`67af0a81a41be19a2409031a2b79e5e3ea09403b`):
  [exact client smoke](https://github.com/Beykus-Y/MapWallProof/actions/runs/48903109580)
  used a real integrated 26.4 client under Xvfb with no online authentication.
  It audited a 2×2 EAST wall and asserted rows `. .` / `? .`: three observed
  empty frames and one deliberately unobserved cell with no fixture frame.
  The fixture spans a loaded chunk boundary; it did not test a genuinely
  unloaded neighboring chunk or independently check for incidental chunk loads.
- **Post-tag main**: [PR #7's exact client job](https://github.com/Beykus-Y/MapWallProof/actions/runs/48913879503/job/150435848844)
  passed EAST again and verified NORTH, SOUTH and WEST using actual framed
  map items and distinct server-allocated map IDs. Each of those three
  fixtures checks viewer order, one rotation, duplicate warning, a non-map
  item and an unobserved cell. SOUTH and WEST select the opposite corner
  first. The harness drives the real audit key mapping, with a binding-level
  fallback if Xvfb's native injection does not reach it, and checks fresh
  messages rather than prior chat history. This does not change the alpha JAR.
- **World-owner transition** (alpha.1 and post-tag integrated-client runs):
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
Fabric API 0.169.3+26.4, and the checksum-verified JAR from the
[public alpha.1](https://github.com/Beykus-Y/MapWallProof/releases/tag/v0.1.0-alpha.1).
Use a scratch single-player world or a server you own. A separate vanilla
server is a manual acceptance target, not a verified environment.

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
    steps 3-4. Expect the same audit output and no disconnect or kick on
    either corner press. No server mod installation is needed.
13. **World switch:** mark corner 1 in one world/dimension, then disconnect
    (or change dimension/world) and press the audit key aimed at a same-facing
    frame in the new world: it must mark a new corner 1 there, not audit the
    previous world's corner.

Record: Minecraft/loader versions, wall facings tested, screenshots or chat
logs for steps 4-10, and any deviations, alongside the tested JAR version.

## Known gaps before stable

- The exact release only has the EAST integrated fixture. The later main
  fixture covers all four facings in bounded scenarios; it does not prove
  every arrangement (e.g. live mixed frame facings) or server environment.
- Still unverified: a separate remote vanilla server and a genuinely unloaded
  neighboring chunk. The direct A→B switch without a disconnect is tested
  at the JUnit ownership seam only, not in a live world transition.
- Geographic alignment is outside scope: map IDs and frame observations do
  not prove which geography a map depicts or how adjacent tiles align.
- No in-world rendered highlight of the marked rectangle yet (chat audit only).
- Walls larger than 16x16 must be audited in sections (intentional cap).
