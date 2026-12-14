# Tada Client

Tada Client is an original, client-side Fabric mod for Minecraft Java 26.4.

## Current status

This is the first development build. It establishes the project, a custom Click GUI with categories and text search, a module registry, and a small set of working starter modules. It is **not yet a 200-module release**; the 200+ module target will be reached by adding and testing features in groups rather than shipping fake switches.

### Included in the first build

- Right Shift: open/close the Tada Click GUI.
- Category navigation and text search in the GUI.
- Coordinates HUD.
- FPS HUD.
- Local clock HUD.
- Sprint Assist.
- Hold Attack (singleplayer only).
- Auto Mine (singleplayer only; holds attack only while targeting a block).

Automation modules are deliberately restricted to an integrated singleplayer world in this starter build. Visual HUD modules are client-side.

## Version and loader

- Minecraft Java: 26.4
- Loader: Fabric Loader 0.20.1+
- Java: 25+
- Fabric API: 0.169.4+26.4
- Build tools: Fabric Loom 1.19.7 and Gradle 9.8.0

## Install

1. Install Fabric for Minecraft 26.4 in your launcher.
2. Launch the Fabric 26.4 profile once, then close Minecraft.
3. Put `clienttada-*.jar` and the matching Fabric API jar into the instance's `mods` folder.
4. Start the Fabric 26.4 profile.
5. Press Right Shift to open the GUI.

This is a Fabric mod, not a separate launcher. The official Minecraft Launcher works when the Fabric profile is installed; third-party launchers that support Fabric can use the same mod jar.

## Build

Use JDK 25 and Gradle 9.8.0:

```bash
gradle build
```

The jar is produced in `build/libs/`. GitHub Actions also builds the project and uploads the jar as an artifact.

## Copyright

All Tada Client source code is being written for this repository. It does not copy proprietary source code from Meteor, Wurst, or other clients. The project may implement independently written features with similar general purposes.
