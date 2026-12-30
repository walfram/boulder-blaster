# Boulder Blaster

A simple 3D space "shoot 'em up" in the style of Asteroids, built with
[jMonkeyEngine](https://jmonkeyengine.org/).

This is work in progress :) There is no score, no sound, and nothing can damage your ship yet.

## Run

You need Java 25 or newer. Gradle comes with the project through the wrapper.

```
./gradlew run
```

On Windows, use `.\gradlew run`. A settings dialog opens first, where you choose the resolution.

To skip the dialog and show debug markers, axes and a grid:

```
./gradlew run --args='--debug'
```

## Controls

| Input | Action |
|---|---|
| Hold left-click + move mouse | Steer |
| `W` / `S` | Speed up / slow down |
| `A` / `D` | Roll counter-clockwise / clockwise |
| Right-click | Fire blasters |
| `Space` | Launch missile |
| `T` | Target the boulder under the cursor, or under the crosshair |

## Gameplay

- Destroyed boulders split into two smaller ones, until they reach the smallest size.
- Bigger boulders take more damage. Boulders also damage each other when they collide.
- Missiles do much more damage than blasters, and home in on the current target.
- With a target selected, an orange reticle shows where to aim the blasters to hit the moving boulder. It is hidden when
  the boulder is out of blaster range.
- The HUD shows your thrust and position, details of the target, and a 3D radar.

## Development

```
./gradlew build
```

This compiles the game and runs the unit tests, which need no window. Use `./gradlew test` to run only the tests.

| Path | Contents |
|---|---|
| `src/main/java/sandbox3/bblaster` | The game. The entry point is `BoulderBlasterApp` |
| `src/main/java/common` | Shared helpers |
| `src/main/java/test` | Runnable demos and experiments, not unit tests |
| `src/test/java` | Unit tests |
| `src/main/resources` | Models, textures and shaders |

Library versions are in `gradle/libs.versions.toml`.

## License

The project's own code is under the [BSD 3-Clause License](LICENSE). These bundled files come from others:

| Files | Source | License |
|---|---|---|
| `common/noise/FastNoiseLite.java` | [FastNoiseLite](https://github.com/Auburn/FastNoise) by Jordan Peck and contributors | MIT, in the file header |
| `textures/radar` | jme-minimap by James Khan | BSD 3-Clause, in [license.txt](src/main/resources/textures/radar/license.txt) |
| `models/spacekit2` | [Space Kit](https://kenney.nl/assets/space-kit) by [Kenney](https://kenney.nl) | CC0 |

The origin of the other textures (`sky`, `crosshair`, `proto`, `shockwave.png` and `uvtest.jpg`) is not recorded, so
don't assume that the BSD license covers them.

Libraries downloaded by Gradle keep their own licenses.
