# Architecture

Facts below were checked against HammerMicroblocks 21.0.2 / HammerMultipart 21.0.2 and confirmed in game.

## 1. Host mods: what the addon relies on

- **HammerMultipart** keeps one part per *placement key* in a block position. Placements are objects in a synchronised registry and are saved **by registry name**, so positions must be a finite, pre-registered set; a continuous position is impossible. Part overlap is decided by the occupied shapes the parts report.
- **HammerMicroblocks** pillar types (`PillarMicroblockType`) take their position from a placement grid (`getPlacementGrid()`), and their shape and mesh strips from `getShape` / `getModelStrips`. The stock pillar grid always returns the centre placement, which is why stock pillars are centred. Pillar width in sixteenths: Anti-Cover 14, Triple Panel 12, Slab 8, Triple Cover 6, Panel 4, Cover 2.
- `MicroblockType.getOccupationShapeFor(...)` decides whether two microblocks collide; the addon overrides it for crossing pillars.
- The client ghost and outline are driven by the grid (`pickPlacement`, `getLinesForRendering`) and the type's strips, so no client-only mixin is needed.

## 2. Our design

A **lattice of pre-registered placements** plus mixins that make stock pillars understand them.

### Lattice

`FreePillarPlacement(axis, u, v)`: a pillar running along `axis` whose cross-section minimum corner is at cell `(u, v)`, in sixteenths. `(u, v)` are the two coordinates perpendicular to the axis, in this order: X -> (y, z), Y -> (x, z), Z -> (x, y) (`FreePillarPlacement.perpendicular`).

- 3 axes x 16 x 16 = **768** placements, registered as `freeplacement:pillar_<x|y|z>_<u>_<v>` in `FreePlacement.registerPlacements` (a `RegisterEvent` on the mod bus).
- All instances are created eagerly in a static initialiser; `get(axis, u, v)` is a plain array lookup, safe across threads.
- The placement's own shape is only a 1/16 example cell. The real shape depends on the pillar type's width and is computed from `(placement, widthPx)` in `FreePillarShapes` (arrays caching `AABB`, `VoxelShape` and the strip list; values are immutable, benign races).
- Valid cells for width `w`: `0 .. 16 - w` on each of `u`, `v`.

### Cursor -> cell (`FreePillarCells`)

`cell(hit, w)`: `c = round(hit * 16 - w / 2)` (cross-section centred on the cursor), clamped to `0 .. 16 - w`. Edge snapping: if `c <= snap` use 0; if `c >= max - snap` use `max`, where `snap = min(EDGE_SNAP, max / 4)` and `EDGE_SNAP = 1`. The `max / 4` term disables snapping for very wide pillars so their centred cell stays reachable (width 14: cells 0..2, centre is 1). `pick(face, hitX, hitY, hitZ, w)` uses the clicked face's axis as the pillar axis.

### Grid (`FreePillarGrid`)

Subclass of `PlanarPillarPlacementGrid`, one instance per pillar type (holds `widthPx`).
- `pickPlacement`: `FreePlacementSync.isFree(player)` true -> lattice cell; otherwise `super` (stock behaviour). See "Config" below for who decides.
- `getLinesForRendering`: same condition true -> 8 points = the cross-section square on the clicked face plane (plane coordinate from the clicked block's shape bounds); otherwise `super`.

### Config (since 0.1.1)

**The client decides the placement method; the server follows.**

`FreePlacementConfig` (NeoForge `ModConfigSpec`, `ModConfig.Type.CLIENT`, file `config/freeplacement-client.toml`, registered in the `FreePlacement` constructor via `ModContainer.registerConfig` **only when `FMLEnvironment.dist.isClient()`**; a dedicated server never loads it):
- `shiftBehavior` (`FreePlacementMode.ShiftBehavior`): `FREE_WHEN_SNEAKING` (default) or `VANILLA_WHEN_SNEAKING`.
- `disableVanillaPlacement` (boolean, default `false`).

The decision is the pure function `FreePlacementMode.useFree(sneaking, behavior, disableVanillaPillars)`: `disableVanillaPillars` -> always free; else `FREE_WHEN_SNEAKING` -> free iff sneaking; `VANILLA_WHEN_SNEAKING` -> free iff not sneaking. `FreePlacementConfig.useFree(sneaking)` (client only) reads the values and falls back to the defaults if the config is not loaded yet (`ConfigValue.get()` throws `IllegalStateException` before loading).

Client -> server flow (`FreePlacementSync`, `PlacementModePayload`, `ClientPlacementSync`):
1. `ClientPlacementSync.onRightClickBlock` (client dist only) listens to `PlayerInteractEvent.RightClickBlock`. That event fires on the client **before** the use-item packet is sent, so the next packet is always ordered first on the connection. If the held stack is an `ItemMicroblock`, it computes `FreePlacementConfig.useFree(shift)` and sends `PlacementModePayload(free)` (`playToServer`, registrar protocol `"1"`, id `freeplacement:placement_mode`).
2. The server handler (`FreePlacementSync.handle`, main thread) stores the boolean per player UUID in a `ConcurrentHashMap`; the entry is removed on logout.
3. `FreePlacementSync.isFree(player)`: on the client side (`level().isClientSide()`) it uses the local config (preview); on the server side it uses the stored value, falling back to the stock rule (free iff crouching) only if no packet has arrived.

The client can only choose between two placements that are both valid; the usual `canPlaceAt` and occupancy checks still run on the server, so this gives a client no extra power.

Rules: the config only chooses *which branch* a click takes. It must never change the registry (the 768 placements, their names, `GRID`). Do not add a server-side setting for the method; the design goal is that each player picks their own.

### Mixins (`ddd.freeplacement.mixin`, config `freeplacement.mixins.json`)

`"required": true`, `"injectors": {"defaultRequire": 1}`: a missing target or changed signature aborts startup.

| Mixin | Target | Injection | Purpose |
|---|---|---|---|
| `PillarMicroblockTypeMixin` | `PillarMicroblockType.getPlacementGrid()` | HEAD, cancellable | return the per-type `FreePillarGrid` (lazy `@Unique` field) |
| | `getShape(PartPlacement, MicroblockData)` | HEAD, cancellable | for a `FreePillarPlacement` return the cached shape |
| | `getModelStrips(PartPlacement, MicroblockData)` | HEAD, cancellable | for a `FreePillarPlacement` return the cached strip list |
| `MicroblockTypeMixin` | `MicroblockType.getOccupationShapeFor(...)` | HEAD, cancellable | when both types are pillars and both placements are `FreePillarPlacement` with **different axes**, return `Shapes.empty()` so crossing pillars do not block each other |

Both mixins implement `FreePillarsMarker` (an empty interface). `PillarMicroblockTypeMixin` shadows `thickness` and derives `widthPx = round(thickness * 32)`.

No client-only mixin is needed: the ghost uses `getModelStrips` and the outline uses `getLinesForRendering`, both reached through the grid/type.

### Fail-fast check

`FreePlacement.verifyMixins` (`FMLCommonSetupEvent`, `enqueueWork`) throws `IllegalStateException` if `MicroblockTypesHM.COVER_PILLAR` or `COVER` do not implement `FreePillarsMarker` or if `COVER_PILLAR.getPlacementGrid()` is not a `FreePillarGrid`. Together with the exact-version pins in `neoforge.mods.toml` (`hammermicroblocks`, `hammermultipart`: `[21.0.2]`) a mismatching host cannot start silently.

## 3. Data flow of one placement

1. Player right-clicks with a pillar item; the client sends its free/stock choice (config + crouch state) just before the use packet.
2. `ItemMicroblock.getPlacement` -> `type.getPlacementGrid()` (our `FreePillarGrid` via mixin) -> `pickPlacement` -> `FreePillarCells.pick` -> a `FreePillarPlacement`.
3. `createDataForPlacement` (stock) sets the data axis from the clicked face - the same axis the placement used.
4. `PartContainer.simulatePlacePart`: `canPlaceAt`, compatibility, then occupancy. Shape comes from `getShape` (mixin). Existing pillars of another axis report an empty occupied shape (second mixin), so crossings pass; same-axis overlaps are rejected by real shapes.
5. The part is stored under the placement key; the container is saved/synced with the placement's registry name.
6. Rendering: `getModelStrips` (mixin) feeds the stock mesh generator.

## 4. Invariants and traps

- One placement key per cell and axis: two pillars cannot share `(axis, u, v)` even with different widths.
- The registry names are persistent data. Never change `MOD_ID`, the `pillar_<axis>_<u>_<v>` pattern or `GRID` without a migration plan.
- Mixin package classes must not be referenced directly from other classes (`IllegalClassLoadError`); that is why `FreePillarsMarker` lives in the main package.
- The outline only covers the clicked face; the pillar itself is shown by the ghost mesh.
