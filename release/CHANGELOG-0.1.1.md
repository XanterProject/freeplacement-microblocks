## FreePlacement Microblocks 0.1.1 (alpha)

- New **client** config `config/freeplacement-client.toml`:
  - `shiftBehavior`: `FREE_WHEN_SNEAKING` (default, unchanged behaviour) or `VANILLA_WHEN_SNEAKING` (inverted: free placement by default, crouch = original centred placement).
  - `disableVanillaPlacement`: `true` turns the original centred placement off completely (pillars always use the free grid, crouch makes no difference).
- **The client chooses the placement method, not the server.** Before each pillar click the client sends its choice to the server, so every player on a server can use their own style and the preview always matches the result. The server has no setting for it.
- Defaults keep the 0.1.0-alpha.1 behaviour, so existing setups and worlds are unaffected.
- The mod now adds one tiny client -> server packet, so the addon must be updated on both client and server.

## Список изменений 0.1.1 (альфа)

- Новый **клиентский** конфиг `config/freeplacement-client.toml`:
  - `shiftBehavior`: `FREE_WHEN_SNEAKING` (по умолчанию, поведение не меняется) или `VANILLA_WHEN_SNEAKING` (наоборот: по умолчанию свободная установка, присед = оригинальная установка по центру).
  - `disableVanillaPlacement`: `true` полностью отключает оригинальную установку по центру (столбы всегда ставятся на свободную сетку, присед ничего не меняет).
- **Метод установки выбирает клиент, а не сервер.** Перед каждым кликом по столбу клиент отправляет серверу свой выбор, поэтому каждый игрок на сервере ставит в своём стиле, а превью всегда совпадает с результатом. У сервера отдельной настройки нет.
- Значения по умолчанию сохраняют поведение 0.1.0-alpha.1, существующие сборки и миры не затрагиваются.
- Мод теперь добавляет один маленький пакет клиент -> сервер, поэтому аддон нужно обновить и на клиенте, и на сервере.
