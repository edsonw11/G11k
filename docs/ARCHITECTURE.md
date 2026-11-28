# Volta ao Mundo: architecture (v0.1)

Portrait, one thumb, pseudo 3D Enduro road (the car drive of G12k, split into small classes). Design rules live in
docs/GAME_DESIGN.md. Code under `android/app/src/main/java/com/g11k/corrida/`.

## Packages

Pure packages (no Android imports; `scripts/test.sh` fails if one appears):

| Package | Main classes | Responsibility |
|---|---|---|
| `track` | `TrackSpec` (+ Builder), `Countries`, `countries/Brasil`, `Weather`, `WeatherStep`, `Scenery`, `Prop`, `Palette`, `Landmark`, `LandmarkKind`, `LocalizedText` | Country data only |
| `car` | `CarSpec`, `Driver`, `Crew` | How a car drives, where the crew sits (dad + son) |
| `input` | `LaneInput` | Tap or hold a half, or drag sideways: lane moves |
| `player` | `Profile` | CRIANÇA, JOVEM, ADULTO, SÓ CORRER |
| `race` | `Race` (state machine COUNTDOWN, RACING, FINISHED), `RaceSetup`, `TrackBuilder` (+ `RoadShaper`, `SectionPlanner`, `ItemPlacer`), `Track`, `Segment`, `Item`, `PlayerCar`, `SpeedSteps`, `WeatherCursor`, `Headlights`, `Traffic`, `ItemContacts`, `Countdown`, `Banners`, `Particles`, `RaceStats`, `FinishStats`, `Sfx` | The race rules |
| `race.gate` | `Gate`, `GatePlan`, `GateRunner`, `GateOutcome` | Question gates (hook) |
| `race.power` | `Power`, `Powers` | Item boxes: TURBO, ESCUDO, ÍMÃ (hook) |
| `game` | `Game`, `Screen`, `Layout`, `BestTime` | App flow TITLE, RACE, RESULT; touch routing; button rects |
| `look` | `Projection`, `EnvLook`, `Colors` | Pseudo 3D projection (horizon at 33%) and the blended weather look |

Android packages: `render` (`SceneRenderer` dispatches to `RaceRenderer`, which calls `SkyRenderer`, `RoadRenderer`,
`TunnelRenderer`, `ItemRenderer`, `GateRenderer`, `HeadlightRenderer`, `PlayerCarRenderer` + `CrewRenderer`,
`WeatherFallRenderer`, `SpeedLinesRenderer`, `ParticleRenderer`, `HudRenderer`, `EnvIconRenderer`, `BulbRenderer`,
`BannerRenderer`, `CountdownRenderer`; plus `TitleRenderer`, `ResultRenderer`, `Ui`, `Kit`, `Sprites`, `PropArt`,
`Shading`, `PixelFont`, `HdCanvas`) and `android` (`MainActivity`, `GameView` fixed 60 Hz loop, `Sounds`, `Voice`).

Screen: 180 virtual pixels wide, 320 to 400 tall (`Layout.viewHeight`), drawn at 1x (16 BITS) or 2x/4x (32 BITS, the
`_hd` twins via `HdCanvas`, kept in release by `res/raw/keep.xml`).

## Extension points

1. **Country**: `TrackSpec` + `Countries.ALL` (fixed tour order, `Countries.next`).
2. **Question gates**: implement `GatePlan` (the future `edu` package) and call `Game.setGatePlan`. A `Gate` has a
   fraction `at`, a prompt, one answer per lane, the right lane and what the voice says. `Race` drops gates in tunnels,
   resolves them by lane (right: turbo + coins; wrong: small slow down) and queues the voice. `GateRenderer` is minimal.
3. **Items**: `ItemKind.BOX` gives a `Power` (`Powers`: one at a time, used at once). The builder does not place boxes
   yet: add them in `ItemPlacer.patterns` when the design asks.
4. **Car feel**: `CarSpec` (top speed, boost, accel, brake, steerRate, grip on snow/rain) and its rear sprite + window box.
5. **Profile**: `Profile` (chip on the title, saved by name); `GatePlan.plan` receives it.
6. **Teaching moments**: `Race.takeVoice()` gives {lang, text} pairs (landmark names, gate answers) that `Game` passes to
   the TTS. Add new moments in `Race` (for example on `LandmarkSpotter` or a gate outcome) by queueing a voice line and a
   banner; never pause the race.

## How to add a country

1. Create `track/countries/<Country>.java` with a `public static final TrackSpec SPEC = TrackSpec.builder("id")...build()`:
   `name(pt, en, es)`, `scenery(Scenery.X)`, `palette(new Palette(...))`, `weather(Weather, end, tunnels)` for each leg
   (ends grow to 1; 1 or 2 tunnels in total), `landmark(kind, at, side, pt, en, es)`, `traffic(density)`,
   `length(segments)` (3600 is about 100 s for a good driver), `shape(curviness, hilliness)`, `seed(n)`.
2. Append it to `Countries.ALL` (the order is the tour).
3. New props or landmarks: add the enum value (`Prop`, `LandmarkKind` with its world width), draw the sprite in
   `tools/gen_assets.py` (`build_sprites`), load it in `render/Sprites` and map it in `render/PropArt`.
   A new `Scenery` is just a set of props and a skyline.
4. `CountriesTest` and `TrackBuildTest` check every spec; add a bot run in `BotTest` if the length changes.

## Test and build

- `bash scripts/test.sh`: compiles the pure packages + `tests/*.java` with `javac -Werror` and runs every `*Test`
  (plain runner `tests/Check.java`, no JUnit). Each test declares the package it tests.
- `ANDROID_HOME=~/Android/Sdk bash scripts/build-apk.sh`: assets, 32 bit twins, tests, `assembleFullRelease` and
  `assembleDevRelease`, then `dist/volta-ao-mundo-v<version>.apk` and `-dev.apk`. The version is in `android/app/build.gradle`.
- The dev flavor (`com.g11k.corrida.dev`, `dev_menu` true): a tap in the top right corner during a race jumps to 95%.
