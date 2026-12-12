# MapWallProof listing draft (not submitted)

**Summary (EN):** Check a vanilla map wall for rotated maps, duplicate IDs and unobserved cells without leaving the game.

**Description (EN)**

Aim at a frame in one corner of a vertical wall and press **P** (the
default audit key). Aim at the opposite corner and press it again.
MapWallProof prints a chat grid for a rectangle up to **16×16**, using
only frames your Minecraft client already tracks. It reports map IDs,
rotation, observed empty frames, other items and facing mismatches.

A `?` means **unknown**, not that a frame is absent. Duplicate IDs
are a warning, not a verdict: copies may be intentional. The tool does
not verify geographic alignment, export images or move any frames.

**Alpha.1:** Minecraft Java **26.4**, Java 25, Fabric Loader 0.20.1+ and
Fabric API 0.169.3+26.4. Install MapWallProof and Fabric API in your
client's `mods` folder. There is no MapWallProof server component;
this alpha was verified in an integrated client, not on a separate
remote multiplayer server.

**Кратко (RU):** Проверка стены карт в игре: повороты рамок, повторяющиеся ID карт и неизвестные ячейки.

**Описание (RU)**

Наведите прицел на рамку в углу вертикальной стены и нажмите **P**
(клавиша проверки по умолчанию). Наведите прицел на противоположный угол
и нажмите ещё раз. Мод выведет в чат сетку до **16×16** по рамкам, которые
клиент уже отслеживает: ID карт, повороты, наблюдаемые пустые рамки,
другие предметы и несовпадения ориентации.

`?` означает **«неизвестно»**, а не отсутствие рамки. Повторяющийся ID
вызывает предупреждение, но не считается ошибкой: это может быть
намеренная копия. Мод не подтверждает географическую стыковку карт,
не экспортирует изображения и не перемещает рамки.

**Alpha.1:** Minecraft Java **26.4**, Java 25, Fabric Loader 0.20.1+ и
Fabric API 0.169.3+26.4. Поместите MapWallProof и Fabric API в папку
`mods` клиента. Серверный мод не требуется. Эту альфу проверили в
интегрированном клиенте, а не на отдельном сетевом сервере.

**Provenance / Происхождение:** AI-assisted development. Project source
and icon are MIT-licensed. The separate avatar derives from the project
icon; the gallery screenshot is an unaltered capture of the actual test
client. В разработке использовался ИИ. Код и иконка проекта
распространяются по MIT; игровой кадр не сгенерирован и не ретуширован.
