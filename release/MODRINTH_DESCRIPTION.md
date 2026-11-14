# FreePlacement Microblocks — English

**An addon for HammerMicroblocks (NeoForge 1.21.1). Place pillar microblocks anywhere inside a block on a 1/16 grid.**

> **ALPHA.** Tested in fresh worlds, but expect rough edges. Back up your worlds.

## What it does
Crouch while placing any Pillar microblock (Cover, Panel, Triple Cover, Slab, Triple Panel, Anti-Cover Pillar) and it goes into the 1/16 grid cell under your cursor instead of the block centre.

## How to use
- **Crouch (sneak) + place.** Without crouching everything works exactly like in HammerMicroblocks.
- **The axis follows the clicked face:** top/bottom face = vertical pillar, side face = horizontal pillar.
- **Aim with the cursor:** the cross-section centres on it and snaps flush to the block edge when you aim close.
- **Build frames:** pillars of different axes may cross, so stick frames, hollow cubes and lattices fit in a single block. Two pillars of the same axis cannot overlap.

## Configuration
Your own client setting, `config/freeplacement-client.toml` (created on first start). **The client chooses the placement method, not the server**, so every player on a server can use their own style:
- `shiftBehavior` = `FREE_WHEN_SNEAKING` (default: crouch = free 1/16 placement) or `VANILLA_WHEN_SNEAKING` (inverted: free by default, crouch = original centred placement).
- `disableVanillaPlacement` = `true` turns the original centred placement off completely: pillars always use the free grid and the crouch key makes no difference. Default `false`.

Already placed pillars are never affected.

## Requirements
- Minecraft 1.21.1, NeoForge 21.1.228+
- HammerMicroblocks **exactly 21.0.2**, HammerMultipart **exactly 21.0.2**, HammerLib
- Install on **both client and server**. If the patched versions do not match, the game stops at startup with a clear error.

## Alpha limitations
- Pillars (`*_pillar`) only; other microblock types are unchanged.
- Pillars always run through the whole block.
- No dedicated grid overlay (the target cell is outlined on the clicked face).

## Ideas welcome
The author is open to suggestions for extending the mod: other microblock types, axis switching, a grid highlight and more. Send ideas via GitHub Issues/Discussions or Modrinth comments.

---

# FreePlacement Microblocks — Русский

**Аддон к HammerMicroblocks (NeoForge 1.21.1). Ставьте столбы-микроблоки в любую ячейку сетки 1/16 внутри блока.**

> **АЛЬФА.** Проверено в чистых мирах, но возможны шероховатости. Делайте бэкапы миров.

## Что делает
Присядьте при установке любого Pillar-микроблока (Cover, Panel, Triple Cover, Slab, Triple Panel, Anti-Cover) — он встанет в ячейку 1/16 под курсором, а не в центр блока.

## Как пользоваться
- **Присед (Shift) + установка.** Без приседа всё работает как в HammerMicroblocks.
- **Ось по грани:** верх/низ — вертикальный столб, бок — горизонтальный.
- **Целитесь курсором:** сечение центрируется на нём и прилипает к краю блока, если целиться близко.
- **Каркасы:** столбы разных осей пересекаются, поэтому в одном блоке можно собирать каркасы из палок, пустые кубы и решётки. Два столба одной оси пересекаться не могут.

## Настройки
Ваша собственная клиентская настройка, `config/freeplacement-client.toml` (создаётся при первом запуске). **Метод установки выбирает клиент, а не сервер**, поэтому каждый игрок на сервере может ставить в своём стиле:
- `shiftBehavior` = `FREE_WHEN_SNEAKING` (по умолчанию: присед = свободная установка 1/16) или `VANILLA_WHEN_SNEAKING` (наоборот: по умолчанию свободная установка, присед = оригинальная установка по центру).
- `disableVanillaPlacement` = `true` полностью отключает оригинальную установку по центру: столбы всегда ставятся на свободную сетку, присед ничего не меняет. По умолчанию `false`.

Уже поставленные столбы это не затрагивает.

## Требования
- Minecraft 1.21.1, NeoForge 21.1.228+
- HammerMicroblocks **ровно 21.0.2**, HammerMultipart **ровно 21.0.2**, HammerLib
- Ставить на **клиент и сервер**. При несовпадении версий игра остановится при запуске с понятной ошибкой.

## Ограничения альфы
- Только столбы (`*_pillar`); остальные микроблоки без изменений.
- Столбы всегда проходят через весь блок.
- Нет отдельной подсветки сетки (целевая ячейка обводится на грани).

## Открыт к идеям
Автор открыт к предложениям по расширению мода: другие типы микроблоков, переключение оси, подсветка сетки и не только. Идеи — через GitHub Issues/Discussions или комментарии на Modrinth.
