# Third-Party Notices

## Current 4.2 source and runtime JAR

The Foundry art pass supplies new sprite, tile, projectile, armor and creature
atlases; its redraw scripts do not sample or transform Mojang images. The new
Molten Realm structures use vanilla and Hot Steel block IDs, not copied structure
schematics. All `hotsteel:*` Ogg effects in 4.2 come from the in-repository
oscillator/noise synthesis script, not recordings or samples. These new
source materials are covered by the project's MIT License.

Minecraft dependencies, common armor / projectile UV conventions, vanilla models
referenced as parents, shaders and block IDs belong to their respective owners.
Minecraft, Fabric Loader, Fabric API, Gradle and Fabric Loom are used under
their respective licenses. The 4.2 runtime JAR does not bundle Minecraft,
Minecraft mappings or any of those libraries. It does not ship any legacy JAR.

## Historical materials

Previous releases in `dists/`, previous commits, and legacy helper scripts such
as `tools/process_from_url.py` may reference or contain recolored derivatives of
vanilla Minecraft textures. These historical materials are not covered by this
project's MIT license. Minecraft assets are © Mojang Studios. The reproduction
steps for 4.2 do not use the historical recoloring scripts.
