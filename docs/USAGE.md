# Usage / Использование

## English

MapWallProof is a **client-only** Fabric mod for Minecraft 26.4. It never
installs on a server, sends no packets, writes no map art, moves no frames,
fetches no tiles and stores nothing (no persistence or export).

### Audit workflow

1. Install the mod on the client together with Fabric Loader 0.20.1 and
   Fabric API 0.169.3+26.4 for Minecraft 26.4 (Java 25).
2. Stand in front of a vertical vanilla map wall so item frames are loaded and
   tracked by your client.
3. Aim at one corner item frame and press the audit key
   (**P** by default; rebindable in Options → Controls under Miscellaneous,
   `key.mapwallproof.audit`). The chat confirms corner 1.
4. Aim at the opposite corner frame on the **same** wall (same facing,
   coplanar; each side at most 16 cells) and press the key again. The audit
   runs immediately and prints compact rows in chat.
5. Pressing the key again starts a new selection. Invalid pairs (different
   facing, not coplanar, larger than 16x16) are rejected with an explanation
   and the selection is cleared. A pending first corner only lives in the
   world/dimension instance where it was marked: disconnecting or changing
   world/dimension clears it, so the next press in the new world marks a new
   corner 1 instead of auditing the old corner.

### Reading the output

Rows are printed top-first, left-to-right as you see the wall. Tokens:

| Token | Meaning |
|---|---|
| `12` | observed map with id 12, upright for this wall |
| `12~2` | observed map id 12, rotated 2 eighth-turns vs the upright expectation |
| `.` | **observed** empty frame |
| `x` | observed frame holding a non-map item |
| `?` | **unknown** — no frame tracked for this cell in loaded client data |
| suffix `!` | observed frame faces a different direction than the wall |
| suffix `*` | multiple frames observed in one cell |

Important limits, printed by the mod itself:

- `?` is **not** proof that a frame is absent; it only means your client did
  not track a frame for that cell in the queried rectangle.
- Duplicate map ids are reported as a **warning only**. Copies of the same map
  are legitimate, so a duplicate is not automatically an error.
- Rotation is judged relative to the upright (rotation 0) expectation for a
  vertical wall.
- The audit never claims **geographic** map alignment is proved: it compares
  only the frames/ids/rotations tracked on screen, inside the rectangle you
  marked.

## Русский

MapWallProof — **клиентский** мод для Minecraft 26.4 (Fabric). Он не
устанавливается на сервер, не отправляет пакеты, не пишет карты, не двигает
рамки, не запрашивает тайлы и ничего не сохраняет (без экспорта и
персистентности).

### Порядок аудита

1. Установите мод на клиенте вместе с Fabric Loader 0.20.1 и Fabric API
   0.169.3+26.4 для Minecraft 26.4 (Java 25).
2. Встаньте перед вертикальной ванильной стеной карт так, чтобы клиент
   загрузил и отслеживал рамки.
3. Наведите прицел на одну угловую рамку и нажмите клавишу аудита (**P** по
   умолчанию; переназначается в Настройки → Управление, категория
   «Разное», `key.mapwallproof.audit`). Чат подтвердит первый угол.
4. Наведите прицел на противоположную угловую рамку **той же** стены (та же
   ориентация, одна плоскость; каждая сторона не более 16 ячеек) и нажмите
   клавишу ещё раз. Аудит выполнится сразу и напечатает компактные ряды в чат.
5. Следующее нажатие начинает новый выбор. Неверные пары (разная ориентация,
   не одна плоскость, больше 16x16) отклоняются с пояснением, выбор очищается.
   Отмеченный первый угол живёт только в том экземпляре мира/измерения, где
   был отмечен: отключение или смена мира/измерения очищает его, поэтому
   следующее нажатие в новом мире отмечает новый первый угол, а не аудирует
   старый.

### Как читать вывод

Ряды печатаются сверху вниз, слева направо так, как видит стену игрок:

| Токен | Значение |
|---|---|
| `12` | наблюдённая карта с ID 12, ровно для этой стены |
| `12~2` | наблюдённая карта ID 12, повёрнута на 2 восьмых оборота от нормы |
| `.` | **наблюдённая** пустая рамка |
| `x` | наблюдённая рамка с посторонним предметом |
| `?` | **неизвестно** — клиент не отслеживает рамку в этой ячейке |
| суффикс `!` | наблюдённая рамка смотрит не в ту сторону |
| суффикс `*` | в ячейке наблюдено несколько рамок |

Важные ограничения (мод печатает их сам):

- `?` — **не доказательство отсутствия** рамки, а только отсутствие её в
  отслеживаемых клиентских данных внутри отмеченного прямоугольника.
- Повторяющиеся ID карт — только **предупреждение**: копии одной карты
  законны, дубликат сам по себе не ошибка.
- Поворот оценивается относительно ровного (rotation 0) положения для
  вертикальной стены.
- Аудит никогда не утверждает, что доказано **географическое** выравнивание
  карт: проверяются только рамки/ID/повороты, отслеживаемые на экране внутри
  отмеченного прямоугольника.
