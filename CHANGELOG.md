# Changelog

## Unreleased

- First client-only MVP for Minecraft 26.4 (Fabric): two-corner vertical map-wall
  audit (max 16x16) from loaded/tracked client item frames, with unknown vs
  observed-empty distinction, duplicate map-id warnings and rotation/facing
  mismatch reporting. Draft PR pending independent review; no release yet.
- Hosted Fabric client gametest: real integrated 26.4 client audits a bounded
  EAST-facing item-frame wall through the native audit key (empty vs unknown).
- Fix cross-world selection leak: the pending first corner is now bound to the
  exact client level instance where it was marked and is cleared on
  disconnect (`null` level) or level-instance switch, before any further click
  is read; only a tracked, non-removed frame belonging to the current level is
  accepted. Deterministic ownership lifecycle tests (A→null→B, A→B) cover the
  transition seam, and the hosted client gametest additionally leaves a corner
  pending in one integrated session, disconnects/reopens into a new client
  level instance, and asserts the first press there marks a new corner instead
  of auditing the old one. Scoped public alpha on the draft PR once hosted CI
  is green on this commit; NORTH/SOUTH/WEST in-world, filled-map and
  remote-server checks remain manual before stable. No tag/release.

##bilingual

- Первый клиент-онли MVP для Minecraft 26.4 (Fabric): аудит вертикальной стены
  карт по двум углам (макс. 16x16) по загруженным клиентским рамкам, с
  различением «неизвестно» и «наблюдённо пусто», предупреждениями о дубликатах
  ID карт и отчётом о поворотах/ориентации. Draft PR ожидает независимой
  проверки; релиза пока нет.
