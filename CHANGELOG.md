# Changelog

## v0.1.0-alpha.1

- First public Fabric alpha for Minecraft Java 26.4. The release tag is
  `v0.1.0-alpha.1`; the packaged mod version is `0.1.0+26.4`.
- Audit a vertical wall of up to 16×16 from loaded client item frames. Report
  observed empty frames separately from unknown cells, and show map IDs,
  rotation, facing mismatches and duplicate warnings.
- Pending corner selections are scoped to one client level. The integrated
  client test checks an EAST wall and a disconnect/reopen of the same save;
  other in-world facings, filled-map metadata and remote-server use are not
  verified for this release.

### По-русски

- Первая публичная альфа Fabric для Minecraft Java 26.4. Тег —
  `v0.1.0-alpha.1`, версия мода в JAR — `0.1.0+26.4`.
- Аудит вертикальной стены до 16×16 по загруженным клиентом рамкам:
  наблюдаемая пустая рамка и неизвестная ячейка различаются. Отчёт показывает
  ID, повороты карт и предупреждения о дубликатах и неверной ориентации.
- Отметка угла привязана к конкретной игровой сессии. Интегрированный клиент
  проверил стену EAST и повторное открытие того же сохранения после отключения.
  Остальные направления, данные заполненных рамок и удалённый сервер для
  этой версии не проверены.
