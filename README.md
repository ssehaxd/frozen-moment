<h1 align="center">Frozen Moment</h1>

<p align="center">
  <a href="https://github.com/ssehaxd/testmode/releases/latest"><img src="https://img.shields.io/badge/Download-Latest_Release-2563EB?style=flat-square&amp;logo=github" alt="Download the latest release"></a>
  <a href="#requirements"><img src="https://img.shields.io/badge/Minecraft-1.21.11-2E7D32?style=flat-square" alt="Minecraft Java Edition 1.21.11"></a>
  <a href="#install-into-your-game"><img src="https://img.shields.io/badge/Loader-Fabric-8A622A?style=flat-square" alt="Fabric Loader installation"></a>
  <a href="#known-limitations"><img src="https://img.shields.io/badge/Mode-Singleplayer-6D4CB3?style=flat-square" alt="Singleplayer only"></a>
</p>

<p align="center"><strong>Mod version</strong></p>

<p align="center">
  <img src="https://media.tenor.com/MJuA9vE5r4MAAAAi/neko-cat-girl.gif" alt="1" width="86" height="200" align="middle">
  <strong>&middot;</strong>
  <img src="https://media.tenor.com/Ww-qk_DdYA0AAAAi/neko-zero.gif" alt="0" width="88" height="200" align="middle">
  <strong>&middot;</strong>
  <img src="https://media.tenor.com/Ww-qk_DdYA0AAAAi/neko-zero.gif" alt="0" width="88" height="200" align="middle">
</p>

A Fabric mod for Minecraft 1.21.11 that stops time the instant you take lethal damage. Fly around the frozen world, see exactly what got you, then let the death play out.

You can't cheat it. When you run `/frozenmoment end`, your character dies right where the fatal hit landed, and the normal Minecraft death screen takes over.

> **Singleplayer only.** The mod stays off on dedicated servers and in worlds that are open to LAN.

## Features

- **Time really stops.** It's built on the same system as vanilla's `/tick freeze`, so mobs, projectiles, falling blocks, fluids, redstone, crops, weather, and the day cycle all hold still. Particles and texture animations freeze too.
- **Free camera.** Look around and view your own character from outside. The camera collides with blocks and stays within loaded chunks. Your game mode doesn't change.
- **You stay put.** Your real character doesn't move, burn, drown, lose hunger, regenerate, or take more damage.
- **No second chances.** Attacking, using items, breaking and placing blocks, opening containers, inventory actions, dropping items, picking things up, and switching hotbar slots are all blocked. So is every command except `/frozenmoment` (but see [Known limitations](#known-limitations)).
- **Totems still work.** Time only stops once vanilla has decided you're dead, after armor, shields, enchantments, and Totems of Undying have had their say.
- **The death stays the same.** It goes through vanilla's death code with the original damage source, so the death message, item drops, stats, kill credit, and game rules work as usual.
- **Quitting doesn't save you.** The pending death is stored with your player data. Rejoin the world and time freezes again.
- **Small HUD.** Two lines at the top of the screen, in English (`en_us`) or Russian (`ru_ru`).

## Requirements

| What | Version |
|---|---|
| Minecraft (Java Edition) | 1.21.11 |
| Fabric Loader | 0.20.1 or newer |
| Java | 21 or newer |

Fabric API is included in the release JAR.

## Install into your game

1. Install [Fabric Loader](https://fabricmc.net/use/installer/) for Minecraft Java Edition 1.21.11.
2. Download the `frozenmoment-<version>.jar` file from the Assets section of the [latest GitHub release](https://github.com/ssehaxd/testmode/releases/latest).
3. Put the JAR in the Fabric profile's `mods` folder (`%appdata%\.minecraft\mods` on Windows with the default game directory).
4. Start the Fabric 1.21.11 profile and open a singleplayer world.

### Run from source

You need JDK 21. You don't need to install Gradle, because the wrapper is included. The first run downloads Minecraft and the dependencies, so it takes longer.

On Windows (PowerShell):

```powershell
.\gradlew.bat runClient
```

On macOS or Linux:

```bash
chmod +x gradlew
./gradlew runClient
```

This opens a development client with the mod and Fabric API already loaded.

## How to play

1. Open a **singleplayer** world. Don't open it to LAN.
2. Die. Any death that reaches vanilla's death handling will do.
3. When **"Time is frozen"** appears, look around.
4. When you're ready, run:

   ```mcfunction
   /frozenmoment end
   ```

The command works without cheats.

### Camera controls

The camera uses your own key bindings. These are the defaults:

| Input | Action |
|---|---|
| Mouse | Look around |
| `W` `A` `S` `D` | Fly horizontally |
| `Space` / `Left Shift` | Go up / down |
| `Left Ctrl` (sprint) | Fly 2.5× faster |

Chat, the pause menu, settings, and quitting all work as usual.

### Quick test

If you want to trigger a death on demand, create a new Survival world with **Allow Commands: ON**, then run:

```mcfunction
/damage @s 1000
```

Turn commands on while creating the world. If you enable them later through **Open to LAN**, the mod stays off until you leave the world and load it again.

## Development

### Commands

| Command | What it does |
|---|---|
| `.\gradlew.bat build` | Compiles, runs the unit tests, and writes the JARs to `build/libs/` |
| `.\gradlew.bat test` | Runs only the unit tests |
| `.\gradlew.bat runClient` | Starts a development client |
| `.\gradlew.bat runClientGameTest` | Runs the in-game scenario in a real client (needs a display) |
| `.\gradlew.bat clean` | Deletes build output |

On macOS or Linux, use `./gradlew` instead of `.\gradlew.bat`.

GitHub Actions runs `build` on every push and pull request using Java 21 and uploads the installable JAR as a workflow artifact.

### Publish a release

Commit and push the project, then tag the commit with `v` followed by `mod_version` from `gradle.properties`. For version 1.0.0, run these commands on the release commit.

```sh
git tag v1.0.0
git push origin v1.0.0
```

After the build and unit tests pass, the workflow creates the GitHub release and attaches `frozenmoment-1.0.0.jar`. A local build produces the same installable JAR in `build/libs/`.

### Tech stack

- Java 21
- Fabric Loader and Fabric API, plus Mixins where the API doesn't cover something
- Fabric Loom 1.17.21 (`net.fabricmc.fabric-loom-remap`)
- Gradle 9.5.1
- Official Mojang mappings
- JUnit 5.14.5

Versions live in `gradle.properties`, and the Gradle version is set in `gradle/wrapper/gradle-wrapper.properties`.

If you upgrade Loom, check its Java requirement first. Loom 1.18.4, for example, needs Java 25 to run.

### Testing

**Unit tests** (`src/test`) cover the parts that don't need a running game:

- state transitions
- freezing and unfreezing the world, including a manual `/tick freeze`
- the command filter
- free camera math

**The client game test** (`src/gametest`) creates a world and plays through the mechanic. It checks that:

- a totem prevents the freeze
- a mob's lethal hit stops time
- the camera moves and turns while the player stays still
- item dropping, hotbar switching, `/tp`, and extra damage are blocked
- mobs and the game clock stay frozen for 150 ticks
- `/frozenmoment end` kills the player at the original spot and credits the zombie
- running the command again changes nothing
- a manual `/tick freeze` survives the frozen moment
- a pending death resumes after leaving and rejoining the world

Screenshots land in `build/run/clientGameTest/screenshots/`. The test mod isn't included in the release JAR.

### Manual checks

The automated scenario doesn't cover everything. These are worth checking by hand:

- [ ] Deaths from a real fall, drowning, lava, fire, and explosions
- [ ] Deaths in the Nether and the End
- [ ] Hardcore worlds and the `keepInventory` game rule
- [ ] Dying while riding a boat, minecart, or mount
- [ ] Camera collision, and the loaded chunk boundary
- [ ] Left and right click on blocks and mobs, plus opening the inventory
- [ ] Rain, particles, and animated blocks during the freeze

## How it works

A frozen moment moves through four states:

```text
NORMAL → ENTERING_FREEZE → FROZEN → FINALIZING_DEATH → NORMAL
```

There's no path from `FROZEN` straight back to `NORMAL`, so the way forward is through the death. If setting up the freeze fails, the death happens normally.

The mod intercepts `ServerPlayer.die`, saves where and how you died, freezes the world, and tells the client to detach the camera. It also pauses your player's own tick. Without that, Minecraft would forget the cause of death and who gets the kill while you look around. When you end the moment, it makes sure you're back at the saved spot, calls `die` again with the damage source, and restores time. If you had already used `/tick freeze`, the world stays frozen.

### Project structure

```text
src/
├── main/                 Common and server-side code
│   ├── java/com/example/frozenmoment/
│   │   ├── command/      /frozenmoment end and the command filter
│   │   ├── mixin/        Common mixins
│   │   ├── network/      Server-to-client state packet
│   │   ├── server/       Sessions, saved death data, world freeze, interaction guard
│   │   └── state/        State machine
│   └── resources/        fabric.mod.json, mixin config, icon, translations
├── client/               Free camera, HUD, input blocking, client mixins
├── test/                 JUnit tests
└── gametest/             In-game client test
```

Client code is kept in its own source set, apart from common and server code.

### Mixins

| Mixin | Why it's needed |
|---|---|
| `ServerPlayerMixin` | Defers the death after the totem check and pauses the player's tick. Fabric's `ALLOW_DEATH` fires before totems are checked. |
| `TickRateManagerMixin` | Freezes the player and their vehicle, which vanilla's tick freeze leaves running |
| `CommandsMixin` | Blocks other commands |
| `ServerGamePacketListenerImplMixin` | Blocks inventory, dropping, hotbar, and movement packets on the server |
| `CameraMixin` | Positions the free camera |
| `MouseHandlerMixin` | Sends mouse look to the camera and locks hotbar scrolling |
| `GameRendererMixin` | Hides the hand, view bobbing, and block targeting |
| `ScreenEffectRendererMixin` | Hides first-person overlays such as fire and water |
| `LevelRendererMixin` | Stops rain splashes from piling up in the particle queue while time is frozen |

## Known limitations

- **Game mode shortcuts aren't blocked.** If you have permission to change game mode, `F3+F4` and `F3+N` still work during a frozen moment, because they don't go through the command system. You'll still die when you end it, but switching to Spectator can change the outcome: vanilla doesn't drop a spectator's items.
- **LAN and multiplayer.** No new freeze starts in a LAN world. If another player joins during one, the pending death completes right away.
- **No message when disabled.** In an unsupported world you just die normally, with nothing on screen to explain why.
- **After rejoining**, the damage source is rebuilt from saved data. If the attacker isn't loaded, the death message won't name it. Fall death messages can also differ, because Minecraft doesn't save its combat log.
- **Crashes** can roll your world back to its last save, as in vanilla. If that save happened during a frozen moment, the moment resumes.
- **Outside commands** from the server console, command blocks, and datapack functions aren't blocked. If one moves you, the mod tries to put you back at the death spot.
- **Health bar.** It shows half a heart during the freeze. That's a placeholder that keeps vanilla from finishing the death early.
- **Interface animations**, such as advancement toasts, keep playing and can briefly cover the HUD text.
- **Camera speed** isn't configurable. The mod has no config file.
- **Placeholder package.** The code still uses `com.example.frozenmoment`, and no author is listed yet.

## License

Released under [CC0 1.0 Universal](LICENSE).

The release JAR includes [Fabric API](https://github.com/FabricMC/fabric) under the Apache License 2.0.
