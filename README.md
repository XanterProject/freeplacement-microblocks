# FreePlacement Microblocks

An addon for **HammerMicroblocks** (NeoForge 1.21.1). It lets you place pillar microblocks anywhere inside a block on a 1/16 grid, instead of only in the centre.

> Status: **alpha** (`0.1.1`). Only `*_pillar` microblocks are supported so far.
>
> Ideas and feature requests are welcome: open an issue or a discussion (other microblock types, axis switching, grid highlight, ...).

## What it does

- **Crouch + place** any Pillar microblock (Cover, Panel, Slab, Triple Cover, Triple Panel, Anti-Cover Pillar) and it goes onto the 1/16 grid cell under your cursor.
- The pillar axis follows the clicked face: click a top/bottom face for a vertical pillar, a side face for a horizontal one.
- The cross-section is centred on the cursor and snaps flush to the block edge when you aim close to it.
- Pillars of **different axes can cross** each other, so you can build stick frames, hollow cubes and lattices inside a single block. Two pillars of the same axis cannot occupy overlapping cells.
- **Without crouching nothing changes** (default settings): original placement, original pillars and existing worlds behave exactly as before.

## Configuration

Your own **client** setting, file `config/freeplacement-client.toml` (created on first start). **The client chooses the placement method, not the server**: before each pillar click your client tells the server whether this click is free or original, so every player can pick their own style on the same server. The server has no setting for it.

| Option | Values | Default | Meaning |
|---|---|---|---|
| `shiftBehavior` | `FREE_WHEN_SNEAKING`, `VANILLA_WHEN_SNEAKING` | `FREE_WHEN_SNEAKING` | `FREE_WHEN_SNEAKING`: crouch = free 1/16 placement, no crouch = original centred placement. `VANILLA_WHEN_SNEAKING`: inverted, free placement by default and crouch = original. |
| `disableVanillaPlacement` | `true` / `false` | `false` | `true` switches the original centred placement off completely: pillars always use the free grid and the crouch key makes no difference (`shiftBehavior` is ignored). |

Pillars that are already placed are never affected. The preview and the real placement always agree because both follow your client's choice.

## Requirements

| Mod | Version |
|---|---|
| Minecraft | 1.21.1 |
| NeoForge | 21.1.228+ |
| HammerMicroblocks | exactly 21.0.2 |
| HammerMultipart | exactly 21.0.2 |
| HammerLib | required by the above |

The addon must be installed on **both the client and the server** (it registers 768 placements in a synchronised registry). It patches HammerMicroblocks internals with mixins, so the dependency versions are pinned. If the patches do not match, the game refuses to start with a clear error instead of misbehaving.

## Pillar widths

The cross-section is fixed by the pillar type (in sixteenths of a block):

| Type | Width |
|---|---|
| Cover Pillar | 2 |
| Panel Pillar | 4 |
| Triple Cover Pillar | 6 |
| Slab Pillar | 8 |
| Triple Panel Pillar | 12 |
| Anti-Cover Pillar | 14 |

Wider pillars have fewer possible positions (`16 - width + 1` per axis).

## Limitations

- Pillars only; other microblock types are untouched.
- Pillars always run through the whole block.
- No dedicated grid overlay; the target cell is outlined on the clicked face while crouching.
- Do not remove the addon from a world that already has pillars placed with it: their placements are stored by registry name, so they will most likely be lost.

## Building

Java 21, `./gradlew build`, no local jars needed. See [`docs/DEVELOPMENT.md`](docs/DEVELOPMENT.md). Internals are described in [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md).

## License

MIT (see [`LICENSE`](LICENSE)). The addon contains no HammerMicroblocks code; it only references its classes.

---

## Русский

Аддон к **HammerMicroblocks** (NeoForge 1.21.1): ставит столбы-микроблоки в любую ячейку сетки 1/16 внутри блока, а не только по центру.

**Статус: альфа.** Пока поддерживаются только `*_pillar`.

- **Присед + установка** любого Pillar-микроблока ставит его в ячейку 1/16 под курсором.
- Ось берётся из грани, по которой кликнули: верх/низ - вертикальный столб, бок - горизонтальный.
- Сечение центрируется на курсоре и прилипает к краю блока.
- Столбы **разных осей пересекаются**: можно собирать каркасы, пустые кубы и решётки в одном блоке.
- **Без приседа всё работает как в оригинале** (при настройках по умолчанию).

**Конфиг** `config/freeplacement-client.toml` (клиентский, создаётся при первом запуске). **Метод установки выбирает клиент, а не сервер**: перед каждым кликом по столбу клиент сообщает серверу, свободная это установка или оригинальная, поэтому на одном сервере у каждого игрока свой стиль. У сервера отдельной настройки нет.
- `shiftBehavior`: `FREE_WHEN_SNEAKING` (по умолчанию, присед = свободная установка 1/16, без приседа = оригинал) или `VANILLA_WHEN_SNEAKING` (наоборот: по умолчанию свободная установка, присед = оригинал).
- `disableVanillaPlacement`: `true` полностью отключает оригинальную установку по центру, столбы всегда ставятся на свободную сетку, присед ничего не меняет (`shiftBehavior` игнорируется). По умолчанию `false`.

Уже поставленные столбы конфиг не затрагивает. Превью и реальная установка всегда совпадают, потому что оба следуют выбору вашего клиента.

Нужен на **клиенте и сервере**: Minecraft 1.21.1, NeoForge 21.1.228+, HammerMicroblocks **ровно 21.0.2**, HammerMultipart **ровно 21.0.2**, HammerLib. При несовпадении версий игра не запустится.

Автор открыт к идеям по расширению: пишите в Issues/Discussions.
