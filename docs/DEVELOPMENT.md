# Development

## Layout

```
build.gradle, gradle.properties, settings.gradle, gradlew*   NeoForge ModDev project
src/main/java/ddd/freeplacement/
    FreePlacement.java        @Mod entry: registers 768 placements, startup mixin check
    FreePillarPlacement.java  lattice cell (axis, u, v), eager instances
    FreePillarCells.java      cursor -> cell math (pure)
    FreePillarShapes.java     cached AABB / VoxelShape / strips per (placement, width)
    FreePillarGrid.java       per-type grid: free-vs-stock decision -> lattice, outline lines
    FreePlacementConfig.java  CLIENT ModConfigSpec (config/freeplacement-client.toml), the two options
    FreePlacementMode.java    pure decision function (no Minecraft deps) + ShiftBehavior enum
    FreePlacementSync.java    who decides: client config on the client, last client packet on the server
    PlacementModePayload.java client -> server packet (free / stock for the next click)
    ClientPlacementSync.java  client-only: sends the packet on RightClickBlock, before the use packet
    FreePillarsMarker.java    marker interface added by the mixins
    mixin/                    PillarMicroblockTypeMixin, MicroblockTypeMixin
src/main/resources/freeplacement.mixins.json
src/main/templates/META-INF/neoforge.mods.toml   ${...} filled from gradle.properties
docs/                         architecture, roadmap, this file
release/                      changelog and Modrinth description
```

Package names, class names and the mixin config are tied together: the config's `"package"` is `ddd.freeplacement.mixin`, and `neoforge.mods.toml` references `freeplacement.mixins.json`.

## Versions (compile)

| | Version |
|---|---|
| Minecraft | 1.21.1 |
| NeoForge | 21.1.228 (`neo_version`) |
| Java | 21 |
| HammerMicroblocks / HammerMultipart | 21.0.2 |
| HammerLib | 21.0.17 |

Metadata (`mod_id`, `mod_name`, `mod_version`, `mod_description`, ...) lives only in `gradle.properties`; the toml is a template.

## Build

Requires Java 21. The first build needs network access.

```bash
./gradlew build        # jar: build/libs/freeplacement-<mod_version>.jar
```

The HammerLib / HammerMultipart / HammerMicroblocks references are resolved from Modrinth Maven (`maven.modrinth:<slug>:<version id>`, ids in `gradle.properties`); no local jars are needed. They are compile-only: the real mods are provided by the game. HammerMicroblocks is All Rights Reserved, so never commit or bundle its jar.

Compiling does not prove that the mixins apply. Check by launching the game with HammerMicroblocks/HammerMultipart 21.0.2. A healthy log contains `Registered 768 pillar placements` and `Mixins verified`.

## Inspecting host mods

The host mods are closed source; their bytecode can be read with the JDK's `javap`. Unzip the jar into a new empty directory and run:

```bash
javap -p -c -constants -cp <unzipped-dir> org.zeith.multipart.microblocks.api.grids.PlanarPillarPlacementGrid
```

See [ARCHITECTURE.md](ARCHITECTURE.md) for what is already known.

## Gotchas

- Mixin classes live in `ddd.freeplacement.mixin`. Referencing them from other classes causes `IllegalClassLoadError` at startup. Put anything shared outside that package.
- Mixins are `required` with `defaultRequire: 1`: after a host update a changed signature stops the game at startup. This is intended; fix the mixin or the version pin, do not weaken the check.
- Host classes use mojmap names, so there is no refmap and `remap = false`.
- The registry names (`freeplacement:pillar_<axis>_<u>_<v>`) are saved in worlds; never change them casually.
- `Player.isShiftKeyDown()` switches the mode; it is valid on both sides because `pickPlacement` runs on the client (preview) and the server (placement).

## Versioning and release

- `mod_version` in `gradle.properties`, the jar name, the git tag (`v<version>`) and the Modrinth version must agree.
- Do not commit `libs/`; `.gitignore` must list `libs/`, `build/`, `.gradle/`, `run/`, `.idea/`.
- Secrets only in GitHub Secrets, never in files.

Procedure:

1. Set `mod_version` in `gradle.properties` and add `release/CHANGELOG-<version>.md`.
2. Push the tag `v<version>`. `.github/workflows/release.yml` builds the jar, creates the GitHub Release and uploads it to Modrinth (repository secret `MODRINTH_TOKEN`, repository variable `MODRINTH_PROJECT_ID`).
3. The Modrinth project description (EN+RU) is kept in `release/MODRINTH_DESCRIPTION.md`; the icon is `assets/icon.png` (also `src/main/resources/logo.png`).
