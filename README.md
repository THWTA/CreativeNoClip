# CreativeNoClip (Minecraft 1.21.11)

This package contains two source projects:
- `FabricClient`: client keybind companion (Numpad Enter sends `/noclip`).
- `PaperPlugin`: Paper plugin that authorizes OP/permission holders and switches Creative players to server-side Spectator mode for collision-free movement, then restores Creative.

## Important behavior / limitation
Paper's stable public API does not provide a general-purpose per-player `noClip` switch. This implementation uses the server's Spectator game mode as the supported collision-free movement mechanism. Spectator mode prevents block interaction and changes the player's game mode while active. It is not invisible creative flight.

## Build requirements
Java 21 and Gradle 8.14+ (or compatible wrapper) are required. Build each project from its own directory with `gradle build`.

Fabric build output: `FabricClient/build/libs/creative-noclip-fabric-1.0.0.jar`
Paper build output: `PaperPlugin/build/libs/PaperPlugin-1.0.0.jar`

The Fabric project uses Fabric Loom, Yarn mappings and Fabric API versions declared in `gradle.properties`. If Loom reports that a declared snapshot is unavailable, update the version to a published compatible 1.21.11 release.

## Install
1. Put the Fabric JAR in the client's `mods` folder alongside Fabric API.
2. Put the Paper JAR in the server's `plugins` folder and restart.
3. Ensure the player has `creativenoclip.use` (OPs receive it by default).
4. In Creative, press Numpad Enter. Press it again to return to Creative.
5. Set speed with `/noclip speed 0.5` (allowed range 0.1–1.0).

## Keybind
The Fabric keybind is registered in Minecraft's Controls screen under Miscellaneous as `Creative NoClip: Toggle`. Default: Numpad Enter. You can rebind it there.

## Testing status
These are source projects, not prebuilt JARs. They have not been compiled or tested against a running 1.21.11 server in this environment. Build and test on a backup server before using on a live world.
