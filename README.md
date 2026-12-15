# Tada Client — clean rebuild

This branch is a clean, original Fabric client foundation for Minecraft 26.4.

## Current features

- Click GUI opened with **Right Shift**.
- Searchable module list with visible **ON / OFF** state.
- HUD category:
  - Coordinates HUD
  - FPS Counter
- Module architecture supports optional settings flags for future safe modules.

## Build requirements

- Minecraft Java 26.4
- Fabric Loader 0.20.1+
- Fabric API 26.4
- Java 25+

## Install

1. Install Fabric for Minecraft 26.4.
2. Add Fabric API 26.4 to the instance.
3. Put the built Tada Client JAR into the instance's `mods` folder.
4. Launch the Fabric profile and press **Right Shift** to open the menu.

## Project notes

This clean rebuild is now merged into `main`. The previous implementation remains available in the repository's Git history.

This rebuild deliberately excludes combat automation, player-through-wall ESP, aimbot, X-ray, exploit teleport, and other unfair gameplay automation. Future additions should focus on harmless visual, HUD, accessibility, and single-player building tools.

## License

MIT. See [LICENSE](LICENSE).
