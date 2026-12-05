# DANTE Source Inventory — Initial Repository Inspection

Inspection target: `dante1k/DANTE`, default branch `main`.
Working branch: `feat/dante-nextgen-platform`.
This is a read-only inventory of observed paths, not a full code audit or build verification.

## Repository facts

- Repository visibility: public.
- Default branch: `main`.
- Repository size reported by GitHub: 394121 KB.
- The working branch was created from `main`; no change was made to `main`.

## Observed root structure

- `.github/`
- `app/`
- `companions/`
- `core/`
- `docs/`
- `eval/`
- `plugins/`
- `tools/`
- `LICENSE`, `NOTICE`, `README.md`, `README.en.md`
- Gradle build files and configuration.

## Observed Android application structure

Under `app/`:
- `build.gradle.kts`
- `libs/`
- `signing/`
- `src/main/AndroidManifest.xml`
- `src/main/aidl/`
- `src/main/assets/`
- `src/main/cpp/`
- `src/main/java/`
- `src/main/jniLibs/`
- `src/main/res/`

This indicates Android app code, AIDL interfaces, native C/C++ and packaged native libraries are present. Their exact purpose and compatibility still require file-level inspection.

## Observed core structure

- `core/build.gradle.kts`
- `core/src/main/kotlin/`
- `core/src/main/resources/`

## Observed integration and tooling structure

- `companions/` contains folders named `mika`, `mika-feishu` and `relay`.
- `plugins/` contains plugin packages including names with `mika`, plus build/test scripts.
- `tools/mcp/` contains MCP catalog generation, logo generation, catalog validation and tests.
- `tools/models/`, `tools/sandbox/`, `tools/voice-models/` are present.

## Identity and legal boundary

The current public repository is visibly derived from upstream source: inherited folder names and history identify its origin. DANTE's installed product experience must use its own name, package identity, visual system, navigation, user-facing copy and original architecture. However, license, NOTICE, third-party attribution and copyright history must not be removed or falsified. A source rename is not permission to erase legal provenance.

Because the repository is public, every commit to this branch is publicly visible. Do not put secrets, private data or unreviewed credentials here.

## Initial engineering implications

1. Do not replace the inherited app wholesale before understanding its Android entry points, native dependencies and build graph.
2. Map capabilities from app/core/companions/plugins/tools into DANTE domain boundaries.
3. Inspect app Gradle configuration, manifest, package namespace, application class, Compose/navigation entry points, native libraries and permissions.
4. Inspect core package tree and dependency graph before moving modules.
5. Review plugin manifests and MCP catalog generation; validate permission model before adopting any plugin.
6. Audit bundled binaries, source licenses and notices before shipping.
7. Establish a clean baseline build and tests before changing implementation.

## Not yet verified

- A successful Gradle build from this branch.
- Exact minSdk/targetSdk and all Android permissions.
- Exact Kotlin package/module inventory.
- Whether the upstream browser/computer-use components can be built and run on the target device.
- Whether Hermes exposes a stable local API or requires a relay.
- Whether Codex has a supported Android/Termux integration contract.
- Any real-device microphone, lock-screen, call or accessibility behavior.

## Next inspection sequence

1. Fetch full Gradle version catalog, settings, app/core build files.
2. Enumerate Kotlin source packages under app and core.
3. Inspect manifest permissions, services, receivers, accessibility declarations and exported components.
4. Inspect voice, wake-word, memory, skill, MCP, browser, sandbox and companion implementations.
5. Record dependency and license matrix.
6. Run baseline CI/build and tests.
7. Produce a capability mapping and prioritized migration plan before source moves.
