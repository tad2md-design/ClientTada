# Tada Client

Tada Client is a Minecraft Java 26.4 client project.

## Available builds

### Tada Client (based on Meteor) — high-module-count build

- 192 module implementation classes from the Meteor Client `mc-update` branch.
- Minecraft 26.4, Fabric Loader 0.20.1+, Java 25+.
- Custom display name: `Tada Client (based on Meteor)`.
- Internal mod ID stays `meteor-client` to preserve upstream compatibility.
- This is a GPL-3.0 community repackaging, not a fully original implementation. See [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).

Upstream project: https://github.com/MeteorDevelopment/meteor-client  
Upstream branch: `mc-update`  
Upstream commit: `607b699c72cea3a1edaaf742cdaf8d33ded43436`

### Original standalone Tada prototype — v0.1.1

The original source files in this repository implement a separate six-module Fabric prototype:

- Auto Clicker (singleplayer only)
- Auto Eat (singleplayer only)
- Auto Mine (singleplayer only)
- Fast Place (singleplayer only)
- Sprint Assist
- Coordinates HUD

It has its own Click GUI opened with Right Shift. This prototype is not the 192-module build.

## Requirements

- Minecraft Java 26.4
- Fabric Loader 0.20.1+
- Java 25+
- The Meteor-based build bundles its listed libraries in the mod JAR. The standalone prototype also requires Fabric API 26.4.

## Install

1. Install Fabric for Minecraft 26.4 in your launcher.
2. Launch the Fabric 26.4 profile once and close Minecraft.
3. Put the selected Tada JAR into the instance's `mods` folder.
4. Remove older copies of the same mod before launching.

This is a Fabric mod, not a separate launcher. It works in any launcher that supports Fabric instances.

## License

The standalone prototype source is MIT-licensed. The Meteor-based build and all derivative distribution of Meteor code remain under GPL-3.0. See [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md) and the license included in that JAR.
