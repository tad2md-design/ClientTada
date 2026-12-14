# Third-party notices

## Meteor Client (GPL-3.0)

The high-module-count Minecraft 26.4 build distributed as **Tada Client (based on Meteor)** is repackaged from the successful upstream Meteor Client build on:

- Project: https://github.com/MeteorDevelopment/meteor-client
- Branch: `mc-update`
- Upstream commit: `607b699c72cea3a1edaaf742cdaf8d33ded43436`
- Upstream license: GNU General Public License v3.0
- Upstream build: GitHub Actions run https://github.com/MeteorDevelopment/meteor-client/actions/runs/49331944301

The JAR repackaging changes only the display name, version and description fields in `fabric.mod.json`. The internal mod ID remains `meteor-client` to preserve compatibility with the compiled code. Original source headers and author metadata are retained.

The upstream build contains 192 module implementation classes across Combat, Misc, Movement, Player, Render and World. The accompanying source archive includes the upstream source JAR and GPL-3.0 notices. The complete corresponding source project and build configuration are available from the upstream repository at the commit above.

This repository's original standalone prototype (`clienttada-0.1.1.jar`) is separate and currently contains six modules. Do not confuse that prototype with the Meteor-based 192-module build.
