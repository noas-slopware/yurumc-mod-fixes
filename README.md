# YuruMC mod fixes

Small NeoForge 1.21.1 fix mods for the New YuruMC Modded pack. The Meadow, MTR, Paladin's Furniture, Hypertube and
wildcard link fixes are code-less (`lowcodefml`) mods that only ship mixins; the Airwaves one is a regular (`javafml`) mod. AI-assisted; tested in
that pack, not much beyond it.

## `yurumc_meadowfix` — Meadow ID fix (1.0.0)

For [Let's Do] Meadow 1.4.9. Meadow renames some legacy IDs (`meadow:chair` → `meadow:pine_chair`,
`meadow:cheese_rack` → `meadow:pine_cheese_rack`, `meadow:cooking_cauldron` → `meadow:cookpot`, …)
through a mixin on the `ResourceLocation` constructor. If that mixin is applied on the server but not on a
client (seen on a NeoForge client where no mixin targeting `ResourceLocation` got applied), the two sides
register different keys and the client is kicked with *"The server send registries with unknown keys"*.

The fix cancels `DataFixers.register`, so Meadow's rename table stays empty and every side registers the
original IDs. Side effect: Meadow's migration of pre-1.4.5 worlds is disabled. Install on server and clients.

## `yurumc_liftfix` — MTR fixes (1.1.0, jar `yurumc-mtrfix`)

For Minecraft Transit Railway **4.1.0-beta.2** on NeoForge 1.21.1 only (the dependency is pinned to that exact
version, since the mixins target a synthetic lambda and local variable names). Install on server and clients.

- **Lift cabins render again** (client). 4.1.0-beta.2 removed `ModelLift1` and commented out the cabin
  render call in `RenderLifts`, so lifts move and can be ridden but are invisible
  ([MTR#1449](https://github.com/Minecraft-Transit-Railway/Minecraft-Transit-Railway/issues/1449)).
  `LiftCabinModel` is a port of 4.0.6's `ModelLift1` onto vanilla model parts (same geometry, UVs, tiling,
  door animation and light passes); `RenderLiftsMixin` hooks the per-lift render lambda where the cabin's
  transformations are computed and schedules the cabin with them.
- **Block entity changes reach clients again** (common). 4.0.x block entities called `markDirty2()`, which
  also sent a block update; 4.1 calls plain `setChanged()`, which only marks the chunk dirty. Symptom: links
  made with the lift buttons link connector (and PIDS/sign/signal/sensor settings) don't show up until the
  chunk reloads. `BlockEntityExtensionMixin` makes `setChanged()` on MTR block entities send the update again.
  Every MTR call site is event-driven (config screens, linking), not per tick.

## `yurumc_airwavesfix` — Create: Airwaves fixes (1.0.0)

For Create: Airwaves **0.1.0 build 9.9** (shipped as `airwaves-1.21.1-0.1.1-atm10.jar`; the dependency is pinned
to it, since the mixins target that exact build). Etched 5.1 is optional. Install on server and clients.

- **No microphone, ever.** The client never opens the mic (Airwaves opened it on every login, voice-activated and
  unmuted), and the server drops voice packets, Simple Voice Chat audio, and all world-sound and jukebox capture.
  The Microphone block stays registered so worlds and Airwaves' own setup code keep working, but it is uncraftable,
  hidden from creative tabs, JEI and Ponder, can't be placed, and placed ones are inert. The always-on voice pill
  is gone from the HUD; V opens a small Radio Settings screen (radio volume, mute) instead of the voice menu. Old
  tapes with recorded voices play only their sounds; their audio files in `<world>/airwaves_tapes/` are no longer
  read and can be deleted.
- **The Tape Player records music discs.** It gets a disc slot (vanilla discs, and Etched discs when Etched is
  installed). Record dubs the disc in real time while it plays out of the player; swapping discs mid-recording makes
  a mixtape, leading silence is trimmed, and a vanilla disc stops the recording when it ends. Etched only streams
  on clients, so the server can't know a track's length: those recordings run until Record is pressed again (or
  the 5 minute tape is full), and only an album's first track is dubbed. Etched tracks travel through Airwaves as a
  `yurumc_airwavesfix:etched/<hex url>/<hex title>` sound id and are played by `EtchedRadio` on the client, seeking
  into the track like Airwaves does for vanilla discs. Tape tooltips list the recorded tracks.
- **Server fixes.** The spectrum request (signal and terrain math for every station, sent by the Tuning Table)
  needs the Tuning Table open and is limited to once every 10 ticks per player; station names over 64 characters no
  longer kick everyone who opens a Tuning Table near that station; radio and radio console seeking has a 4 tick
  per-player cooldown; the Dimensional Relay only keeps its chunk loaded while it is running, using its own chunk
  ticket instead of the shared vanilla forced-chunk flag (two relays in one chunk no longer unforce each other,
  and orphaned tickets are dropped on load); handheld radios of logged-out players are forgotten; receiver cable
  paths are de-duplicated in linear instead of quadratic time; swapping tapes during playback stops the old tape.
- **Tapes are craftable.** Airwaves' tape recipe makes 2 tapes, but tapes stack to 1, so the recipe failed to load.
  It now makes 1.
- Lang, Ponder and Field Manual text no longer mention microphones or voice chat.

## `yurumc_paladinfix` — Paladin's Furniture item fix (1.0.0)

For Paladin's Furniture **1.5.0** (NeoForge) in a pack with Sinytra Connector / Forgified Fabric API. Client only;
harmless on a server.

Paladin's furniture models hand out their item quads only through NeoForge's `getRenderPasses(ItemStack, boolean)`;
plain `getQuads` is empty. When a Fabric model wrapper (e.g. Continuity) makes Forgified Fabric API's Indigo
renderer draw the item, Indigo calls `emitItemQuads`, whose default encodes plain `getQuads`, so every furniture
item is invisible in inventories, JEI and the hand
([Paladin's Furniture#210](https://github.com/UnlikePaladin/paladins-furniture/issues/210)).
`PFMNeoForgeBakedModelMixin` gives Paladin's base model an `emitItemQuads` that emits each of its render passes.

## `yurumc_hypertubefix` — Create: Hypertube junction fix (1.1.0)

For Create: Hypertube **0.6.1** (the dependency is pinned to it). Install on server and clients.

A junction routes a traveller relative to the direction of the last tube segment, which is UP or DOWN for an
entrance placed while looking up or down, or a tube that reaches the junction vertically. Routing then asks for
the left/right of that direction with `Direction#getClockWise`, which throws for vertical directions: the
`IllegalStateException` in the entrance's block entity tick crashes the server (the client runs the same code to
draw the exit arrows). `JunctionDirectionUtilsMixin` routes a vertical arrival relative to the junction's own
(always horizontal) facing, and `MoveDirectionMixin` makes left/right of a vertical direction go straight on instead
of throwing, for any other caller.

0.6.1's splitter HUD (`ClientTravelPathRender.renderOverlay`) labels the exit by comparing it with the arrival
direction and its `getCounterClockWise()`, which throws on the render thread every frame after a vertical arrival.
`ClientTravelPathRenderMixin` (client only) labels it relative to the junction's facing too, matching the routing.

## `yurumc_wildcardlinkfix` — Create Connected wildcard link unload fix (1.0.1)

For Create Connected **1.3.4** (the dependency is pinned to it; 1.0.0 was pinned to 1.3.3, and `removeFromNetwork`
is unchanged between them). Only does anything on the server; harmless on clients.

When the last link on a frequency leaves the network, Create Connected's wildcard handler tells the leaving link its
power is now 0. Links leave from `invalidate()`, which Create's `SmartBlockEntity` runs after `setRemoved()`, so on a
chunk unload that signal reaches a block entity that is already removed. An AeroEngine afterburner with a frequency
set answers it by looking up its airflow nozzle with `getBlockState`, which asks C2ME for the very chunk the server
thread is unloading. The server thread then waits for that chunk forever: no crash, no watchdog, players can't join
and spark logs "Timed out waiting for world statistics" every minute. `LinkWildcardNetworkHandlerMixin` only sends
that signal to a link that is still alive, so a live receiver whose frequency changed is still zeroed.

## `yurumc_worldeditfix` — WorldEdit property cache fix (1.0.0)

For WorldEdit 7.3 (`[7.3.8,7.4)`). Only does anything where WorldEdit runs, which in the pack is the server.

WorldEdit converts Minecraft block state properties through a cache keyed by `Property.equals`, which compares name,
value class and values, but not the property's own class. `DirectionProperty` extends `EnumProperty<Direction>`, so
Loconautics' fluid hatch, whose `facing` is a plain `EnumProperty<Direction>`, matched a `DirectionProperty` `facing`
and got whichever conversion was cached first. Values are converted by the Minecraft property's class, which then
disagreed with the cached WorldEdit property, and WorldEdit's `PlatformReadyEvent` failed with a
`ClassCastException`. `NeoForgeTransmogrifierMixin` converts enum and direction properties per instance instead.

## `yurumc_worldeditswingfix` — WorldEdit swing thread fix (1.0.0)

For WorldEdit **7.3.8** (NeoForge; the dependency is pinned to that build). Server only: WorldEdit isn't on clients.

WorldEdit handles arm swings (the navigation wand's jump, left-click tools in the air) from an injection at the head of
`handleAnimate`, which runs before vanilla's `ensureRunningOnSameThread`. The first call comes from the Netty IO
thread, and WorldEdit's debouncer drops the second one, when vanilla re-runs the packet on the server thread. So the
navigation wand teleported players from the network thread, adding and removing entity sections while the server
thread iterated them; Lithium's spawn count then crashed with *"Cannot invoke LongArrayList.getLong(int) because
this.wrapped is null"*. `NeoForgeWorldEditMixin` skips the off-thread call, so the server-thread re-run handles the
swing, exactly once.

## `yurumc_sectiondiag` — Entity section diagnostics (1.0.0)

Diagnostics only, changes nothing. Server only. Logs (once per distinct stack, at most 50 times) every change to a
level's entity section map made while the spawner counts mobs or from outside the server thread, with the stack of
whoever made it. This is what found the WorldEdit swing bug above.

## `yurumc_caramelchatfix` — caramelChat cursor fix (1.0.0)

For caramelChat **1.2.2** (the dependency is pinned to it). Client only.

While the IME is composing, caramelChat shows the composition inside the text box: `value` is the text with the
preedit spliced in, and caramelChat's change hook later puts `value` back to the plain text without touching the
cursor. Moving the cursor mid-composition (arrow keys, Home/End, a click) clamped it against the longer preview, so the
cursor ended up past the end of the text and the chat box's command suggestions crashed on `substring(0, cursor)`.
`EditBoxMixin` leaves the preview before the move: it restores the plain text and translates the target position and
the selection anchor into it, so a commit that arrives after the key still lands where it was composed.

## `yurumc_veilsodiumfix` — Veil fluid fix for Sodium 0.8.14 (1.0.0)

For Sodium **0.8.14-beta.3** and Veil **4.5.2** (both pinned). Client only. Ships MixinSquared 0.3.9 as jar-in-jar.

Sodium 0.8.14-beta.3 renamed every `ModelQuadView` method with a `sodium$` prefix (`getTexV` is now `sodium$getTexV`).
Veil's NeoForge `compat.sodium.DefaultFluidRendererMixin`, in every release up to 4.5.2, still injects at `getTexV`,
finds nothing, and since the injection is required, the client crashed when it first built chunks after joining a
world. `VeilFluidMixinCanceller` (a MixinSquared canceller, found through `META-INF/services`) cancels that one mixin,
and `DefaultFluidRendererMixin` does the same work against the new names: it gives every fluid vertex the quad's face
normal, which Veil's extended chunk vertex format carries. Veil's other Sodium mixins still resolve on beta.3.

## Building

```sh
./build.sh meadowfix   # -> build/yurumc-meadowfix-<version>.jar
./build.sh mtrfix      # -> build/yurumc-mtrfix-<version>.jar
./build.sh airwavesfix # -> build/yurumc-airwavesfix-<version>.jar
./build.sh paladinfix  # -> build/yurumc-paladinfix-<version>.jar
./build.sh hypertubefix # -> build/yurumc-hypertubefix-<version>.jar
./build.sh wildcardlinkfix # -> build/yurumc-wildcardlinkfix-<version>.jar
./build.sh worldeditfix # -> build/yurumc-worldeditfix-<version>.jar
./build.sh worldeditswingfix # -> build/yurumc-worldeditswingfix-<version>.jar (WORLDEDIT_JAR=<server's jar>)
./build.sh sectiondiag # -> build/yurumc-sectiondiag-<version>.jar
./build.sh caramelchatfix # -> build/yurumc-caramelchatfix-<version>.jar
./build.sh veilsodiumfix # -> build/yurumc-veilsodiumfix-<version>.jar
```

`build.sh` compiles against a local Prism Launcher install: Minecraft 1.21.1 (mojmap) and its libraries,
NeoForge 21.1.262 (for the bundled MixinExtras, and in full for `airwavesfix`, `paladinfix`, `hypertubefix`, `wildcardlinkfix`, `worldeditfix`, `worldeditswingfix`, `sectiondiag`, `caramelchatfix` and `veilsodiumfix`),
sponge-mixin, and the target mods' jars from the New YuruMC Modded instance (MTR; Airwaves, Create and Etched; Paladin's Furniture and Forgified Fabric API; Create: Hypertube and Create; Create Connected and Create; WorldEdit; caramelChat; Sodium, Veil and Supplementaries (for its bundled MixinSquared)). Override `PRISM`, `INSTANCE`
and `JAVA_BIN` (a JDK 21+) as needed.

## License

MIT. `LiftCabinModel.java` is derived from Minecraft Transit Railway 4.0.6 `ModelLift1` (MIT).

Exceptions in `airwavesfix`, derived from Create: Airwaves (CC BY-NC-SA 4.0) and under that license:
`assets/airwaves/manual/en_us.json` and `assets/airwaves/lang/en_us.json` (edited Airwaves text), and the parts of
`RadioHud` and `EtchedRadio` adapted from Airwaves' `ClientInit.hud` and `RadioSounds`.
