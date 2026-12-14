# Tada Client

Tada Client is an original client-side Fabric mod for Minecraft Java 26.4.

## Current development build: 0.1.1

This is an early development build, **not the promised 100–200 module release yet**. It contains six implemented modules and a custom Click GUI. The modules below are real registered features, not empty placeholders.

### Implemented modules

- **Auto Clicker** — holds attack while enabled; integrated singleplayer only.
- **Auto Eat** — uses edible food in the main hand when hunger is 16 or lower; integrated singleplayer only.
- **Auto Mine** — holds attack while the crosshair targets a block; integrated singleplayer only.
- **Fast Place** — holds use while holding a block item and aiming at a block; integrated singleplayer only.
- **Sprint Assist** — keeps sprint enabled while moving forward.
- **Coordinates HUD** — displays XYZ coordinates.

The current GUI opens with **Right Shift**. It has categories and text search. Select a module to toggle it. Escape or Right Shift closes the GUI.

### Planned feature families (not implemented yet)

X-Ray ore highlighting, Auto Totem, Crystal helper, Mace helper, Auto Tool, inventory utilities, movement options, and expanded HUD/visual features. These are roadmap items, not working modules in 0.1.1.

## Requirements

- Minecraft Java **26.4**
- Fabric Loader **0.20.1+**
- Java **25+**
- Fabric API **0.169.4+26.4**

## Install in the official launcher

1. Install Fabric Loader for Minecraft 26.4 using the Fabric installer.
2. Launch the Fabric 26.4 profile once and close Minecraft.
3. Put `clienttada-0.1.1.jar` and Fabric API for 26.4 into `%appdata%\.minecraft\mods`.
4. Remove older `clienttada-*.jar` files first, so only one Tada Client version is loaded.
5. Start the Fabric 26.4 profile and press **Right Shift**.

This is a Fabric mod, not a separate launcher. It also works in third-party launchers that support Fabric instances.

## Build

Use JDK 25 and Gradle 9.8.0:

```bash
gradle build
```

The build produces the mod jar in `build/libs/`. GitHub Actions builds the project and uploads the jar as an artifact.

## Copyright

Tada Client's code is written for this repository. It does not copy proprietary source code from Meteor, Wurst, or other clients. New features may be independently implemented based on common mod concepts.
