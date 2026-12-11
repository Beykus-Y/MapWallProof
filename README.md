# MapWallProof

Client-only Fabric mod for Minecraft **26.4** that audits a vertical vanilla
map wall from the item frames your client already has loaded/tracked.

> **Status:** scoped public-alpha candidate on this draft PR branch, once
> hosted CI is green on this exact commit (pure JUnit audit/ownership tests +
> the real-client EAST gametest including its reopened-world transition).
> No tag or release is created by this change and it is not stable yet:
> NORTH/SOUTH/WEST in-world audits, filled/rotated/duplicate maps and a
> remote vanilla-server check remain manual items before stable (see
> [`docs/ACCEPTANCE.md`](docs/ACCEPTANCE.md)). An unknown cell is **not**
> proof that a frame is absent, and this mod never claims geographic map
> alignment is proved.
>
> Клиентский Fabric-мод для Minecraft **26.4**: аудит вертикальной стены карт
> по уже загруженным/отслеживаемым клиентским рамкам. Ограниченный кандидат в
> публичную альфу при зелёном hosted CI для этого коммита; не стабильная
> версия, тег/релиз этим изменением не создаются; проверки NORTH/SOUTH/WEST
> в мире, заполненных карт и удалённого ванильного сервера остаются ручными
> перед стабильной версией. Неизвестная ячейка — **не** доказательство
> отсутствия рамки; географическое выравнивание мод никогда не заявляет
> доказанным.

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
checklist — no rendered-client result is claimed until that passes.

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
A separate hosted workflow also runs a real integrated-client gametest
(EAST-facing wall: observed empty frames vs an unknown cell, plus a pending
corner left in one integrated session that must not complete after
disconnect/reopen in a new client level instance) — see
`docs/ACCEPTANCE.md` for its exact scope.

## License

MIT — see [`LICENSE`](LICENSE). Original icon (no third-party art).
Not an official Minecraft or Fabric product.
