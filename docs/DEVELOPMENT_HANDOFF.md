# Development handoff

## M0 — NeoForge 1.21.1 skeleton

Target: Minecraft 1.21.1, NeoForge 21.1.268, Java 21, Parchment 2024.11.17, ModDevGradle 2.0.148.

Changes:
- Old 1.12.2 sources moved to `legacy-src/` (not compiled).
- New build: `build.gradle`, `settings.gradle`, `gradle.properties`, Gradle 9.8.2 wrapper.
- `src/main/java/trinity/Trinity.java` — minimal `@Mod` entry point.
- `src/main/templates/META-INF/neoforge.mods.toml` — expanded by `generateModMetadata`.
- `docs/PORT-1.21.1.md`, updated README, CI on JDK 21.

Commands:

| Command | Result |
|---|---|
| `./gradlew build --no-daemon` | **BUILD SUCCESSFUL in 5m 48s** (2026-12-29; first run downloaded Minecraft 1.21.1 / NeoForge 21.1.268 artifacts). Output: `build/libs/trinity-1.21.1-1.5.g.jar` (1.4K), expanded `neoforge.mods.toml` verified. |

Known gaps: no Neoteric dependency yet (M1); no registries/features yet.
