# Status and roadmap

## Status (alpha, mod_version 0.1.0-alpha.1)

Works, confirmed by the author in clean worlds with the full modpack:
- crouch-placing of all six pillar types on the 1/16 grid, axis from the clicked face;
- stick frames and hollow cubes from pillars of different axes (no temporary blocks needed), no z-fighting at the crossings;
- non-crouching placement unchanged.

Confirmed technically (game startup, bytecode):
- startup with 768 registered placements and verified mixins on HammerMicroblocks/HammerMultipart 21.0.2;
- no client-only class references in the jar (so a dedicated server should load it).

Not verified:
- an actual dedicated server run;
- performance on heavily built chunks (reasoning only: all parts of a block share one container; chunk rebuilds and sync packets grow with the number of parts);
- save/load after removing the addon from a world with its pillars;
- interaction with other mods that touch HammerMicroblocks pillars.

## Known limitations

- Only `*_pillar` types; other microblock types keep stock placement.
- Pillars always run through the whole block.
- Same axis + same cell cannot hold two pillars (one placement key per cell and axis).
- Outline = only the target cross-section square on the clicked face; no full grid overlay (not planned for now).
- Exact host versions are required (21.0.2), client and server.

## Idea backlog (not committed to; suggestions are welcome)

Each idea lists the main cost.

| Idea | Main cost |
|---|---|
| Choose the axis independent of the clicked face (key/scroll) | mode state must reach the server: item data component + small packet; `pickPlacement` reads it |
| Full grid overlay on the clicked face | only `FreePillarGrid.getLinesForRendering` (more segments); no new mixin |
| Pillars shorter than the block (offset/length) | extra data field in `MicroblockData`, more placement keys or per-part geometry; shapes and strips by data |
| Trim crossing corners instead of overlapping boxes | subtract the overlap from `getModelStrips`; only needed if z-fighting ever appears with other resource packs/shaders |
| Free placement for other microblock types (Cover/Panel/Slab/...) | those use `Cubic`/`Planar` grids with fixed placements; needs new placements per type and shape mixins for each type; large |
| Config for snap distance / enabled types | NeoForge `ModConfigSpec`; register on both sides; keep registry content independent of config |
| Make grid size configurable | **not safe**: registry names depend on `GRID`; would need a migration plan |
| Measure performance | build a stress area in a test world, compare chunk rebuild time and packet size with stock blocks |
