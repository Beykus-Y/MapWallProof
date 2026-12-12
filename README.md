# MapWallProof

Client-only Fabric mod for Minecraft **26.4** that audits a vertical vanilla
map wall from the item frames your client already has loaded/tracked.

## Install the alpha / Установка альфы

The public [v0.1.0-alpha.1 prerelease](https://github.com/Beykus-Y/MapWallProof/releases/tag/v0.1.0-alpha.1)
is for **Minecraft Java 26.4**, Java 25, Fabric Loader 0.20.1+ and Fabric API
0.169.3+26.4. This is not a stable release.

1. Download [MapWallProof-0.1.0+26.4.jar](https://github.com/Beykus-Y/MapWallProof/releases/download/v0.1.0-alpha.1/MapWallProof-0.1.0+26.4.jar)
   and its [SHA-256 checksum](https://github.com/Beykus-Y/MapWallProof/releases/download/v0.1.0-alpha.1/SHA256SUMS.txt).
2. Put the verified JAR and Fabric API in your **client's** `mods` folder.
   No server-side installation is needed.
3. The GitHub tag is `v0.1.0-alpha.1`; the unchanged file and in-game mod
   version are `MapWallProof-0.1.0+26.4.jar` and `0.1.0+26.4`, respectively.

Скачайте [JAR альфы](https://github.com/Beykus-Y/MapWallProof/releases/download/v0.1.0-alpha.1/MapWallProof-0.1.0+26.4.jar)
и [контрольную сумму](https://github.com/Beykus-Y/MapWallProof/releases/download/v0.1.0-alpha.1/SHA256SUMS.txt).
Нужны Minecraft Java **26.4**, Java 25, Fabric Loader 0.20.1+ и Fabric API
0.169.3+26.4. Поместите проверенный JAR и Fabric API в папку `mods` клиента.
На сервер мод ставить не нужно. Тег релиза — `v0.1.0-alpha.1`, версия внутри
JAR — `0.1.0+26.4`. Это альфа, не стабильная версия.

**What alpha.1 verified:** hosted JUnit and a real integrated Minecraft client
auditing an EAST-facing wall (three observed empty frames, one unknown cell),
including a same-save disconnect/reopen that clears a pending corner. See
[the exact alpha.1 client run](https://github.com/Beykus-Y/MapWallProof/actions/runs/48903109580).

**Что проверено в alpha.1:** JUnit и интегрированный клиент Minecraft: стена
EAST, три наблюдаемые пустые рамки и одна неизвестная ячейка. После отключения
и повторного открытия того же сохранения старая отметка угла сбрасывается.
См. [прогон клиента на теге alpha.1](https://github.com/Beykus-Y/MapWallProof/actions/runs/48903109580).

**Later CI on main, not a new release:** [PR #7's integrated-client run](https://github.com/Beykus-Y/MapWallProof/actions/runs/48913879503/job/150435848844)
also verifies NORTH, SOUTH and WEST with rotated/duplicate map IDs and viewer
order. It extends the test fixture, not the mod runtime or the published JAR.
A remote vanilla server and genuinely unloaded chunks are still untested.
The audit does not prove geographic alignment; see [the checklist](docs/ACCEPTANCE.md).

**Последующая проверка main, не новый релиз:** [клиентский прогон PR #7](https://github.com/Beykus-Y/MapWallProof/actions/runs/48913879503/job/150435848844)
дополнительно проверил стены NORTH, SOUTH и WEST, повороты, дубликаты ID
и порядок ячеек глазами игрока. Изменились тесты, а не код мода или
опубликованный JAR. Отдельный ванильный сервер и действительно выгруженный
чанк не проверялись. Аудит не подтверждает географическую стыковку карт.

## How it works / Как это работает

Aim at one corner frame and press the audit key (**P** by default), then aim
at the opposite corner frame and press again. The mod queries only the item
frames your client already tracks inside that bounded rectangle (max 16x16)
and prints compact chat rows:

- `12` map id · `12~2` rotated map · `.` observed empty frame ·
  `x` observed other item · `?` unknown/not tracked ·
  `!` facing mismatch · `*` multiple frames in a cell

Duplicate map ids are a **warning only** (copies can be legitimate). See
[`docs/USAGE.md`](docs/USAGE.md) (English/Русский) and
[`docs/ACCEPTANCE.md`](docs/ACCEPTANCE.md) for the exact manual acceptance
checklist and remaining release gates.

Наведите прицел на угловую рамку и нажмите клавишу аудита (**P** по
умолчанию), затем наведите на противоположный угол и нажмите ещё раз. Мод
запрашивает только уже отслеживаемые клиентом рамки внутри прямоугольника
(макс. 16×16) и печатает компактные строки в чат. Дубликаты ID карт — только
предупреждение. Подробности: [`docs/USAGE.md`](docs/USAGE.md).

## Guarantees / Ограничения

- Client-only: no server install, **no packets**, no persistence/export.
- A pending first corner belongs to the exact client level instance where it
  was marked; disconnecting or changing world/dimension clears it.
- No world reads beyond the marked rectangle; no map-art writes, no moving
  frames, no fetching tiles, no auto-placement.
- Only player-initiated audits (audit key), at most 16×16 per audit.
- `?` never means "absent"; geographic alignment is never claimed proved.

## Build / Сборка

Versions are pinned to official sources (Fabric/Gradle metadata, checked
2026-12-11): Minecraft 26.4 (stable), Java 25, Gradle 9.8.0 wrapper
(verified SHA-256 everywhere, see CI), Fabric Loader 0.20.1, Fabric Loom
1.19.7 (unobfuscated/Mojang names), Fabric API 0.169.3+26.4.

Builds run **only** on hosted GitHub Actions (default public runners):

```bash
./gradlew build   # in CI; do not run heavy Gradle builds on small panels
```

CI validates the wrapper checksums, builds, runs the deterministic pure
JUnit tests for the audit core and the corner-selection ownership lifecycle
(A→null→B and direct A→B level-instance switches), validates JAR
metadata/license/languages, prints the JAR SHA-256 and uploads the artifact.
A separate hosted workflow drives a real integrated client. See
[`docs/ACCEPTANCE.md`](docs/ACCEPTANCE.md) for what ran on the release tag
and what was added on main.

## License

MapWallProof uses AI-assisted development. Project source and assets are MIT —
see [`LICENSE`](LICENSE). The Gradle Wrapper has its own license; see
[`NOTICE.md`](NOTICE.md). Not affiliated with Mojang, Microsoft, or Fabric.
