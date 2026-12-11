# MapWallProof

Client-only Fabric mod for Minecraft 26.4 that audits a vertical vanilla map
wall from the item frames your client already has loaded/tracked.

> Status: MVP in progress on a draft PR branch. Not released yet.
> An unknown cell is **not** proof that a frame is absent, and this mod never
> claims geographic map alignment is proved.

## Что это / What it is

Вы выбираете две угловые рамки на стене карт (клавиша аудита, см. PR/docs),
мод смотрит только уже загруженные клиентские данные этих рамок в пределах
прямоугольника (макс. 16×16) и печатает компактную карту: пустые рамки,
решётки/повороты не по норме, дублирующиеся ID карт (предупреждение, а не
автоматически ошибка) и неподтверждённые ячейки `?`.

Client-only: no server install, no packets, no persistence/export, no moving
frames, no fetching or writing map tiles.

License: MIT (see `LICENSE`). Not an official Minecraft/Fabric product.
