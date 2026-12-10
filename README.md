# EZ Swim

Fabric mod for Minecraft **1.21.11** — keeps the swimming pose alive in the surface band.

## What it fixes

Vanilla `Player#updateSwimming()` uses two different checks:

```java
// enter the pose: eye must be UNDER water
setSwimming(isSprinting() && isUnderWater() && !isPassenger() && water);

// stay in the pose: body only needs to TOUCH water
setSwimming(isSprinting() && isInWater() && !isPassenger());
```

The gap between those two checks is the "angle trick": eye clears the surface,
air regenerates at +4/tick in `Entity#updateAir()`, pose survives because
`isInWater()` is still true. But the moment the body fully clears the water,
`isInWater()` flips false and you pop upright — losing the 0.6 hitbox and the
sprint-swim speed.

This mod intercepts `updateSwimming` at HEAD and replaces the strict
`isInWater()` test with a tolerance band: you keep the pose while standing in
water *or* up to `blocksAboveWater` blocks above a water block, plus a few ticks
of grace after a sprint reset.

## Behaviour matrix

| situation | vanilla | with EZ Swim |
|---|---|---|
| eye under water | swimming | swimming |
| eye above water, body in water | swimming | swimming |
| body out, feet above a water block | stands up | swimming (band) |
| N blocks above water | stands up | swimming up to `blocksAboveWater` |
| fully dry land | stands up | stands up after `exitGraceTicks` |
| sprint reset (wall bump / hit) | stands up instantly | recovers for `stickyTicks` |
| spectator / passenger / sleep | vanilla | vanilla (mod steps aside) |

Air is untouched — as soon as the eye is above the surface, `updateAir()` drains
nothing and regenerates. You cannot fly: gravity in `LivingEntity#travel` works
normally outside water, the band only holds you at the waterline.

## Config

`config/ezswim.json`, created on first launch.

```json
{
  "stickyTicks": 6,
  "exitGraceTicks": 3,
  "blocksAboveWater": 1,
  "releaseOnSneak": true
}
```

- `stickyTicks` — how long the pose survives a sprint reset. Tune this first if
  the pose jitters on waves.
- `exitGraceTicks` — how long we tolerate a full exit before forcing upright.
  Keep low or you get floating on dry land.
- `blocksAboveWater` — width of the tolerance band in blocks. `0` = only the
  water block itself, `1` = one block of air above it.
- `releaseOnSneak` — sneak to drop the pose manually.

## Build locally

No gradle wrapper jar is committed (it is a binary). Two options:

```bash
# 1. generate the wrapper once, then use it
gradle wrapper && ./gradlew build

# 2. or just use a system gradle
gradle build
```

Jar lands in `build/libs/ezswing-1.0.0.jar` — use the plain one, not `-dev` or
`-sources`.

## Build on GitHub

`.github/workflows/build.yml` builds on every push. Nothing to set up: the
workflow installs JDK 21 and Gradle 8.10 itself, so the missing wrapper jar
does not matter.

- **push** → jar appears under the run's **Artifacts** (`ezswing-jar`), kept 90 days
- **tag `v1.0.0`** → same jar is attached to a GitHub Release automatically
- **Actions → build → Run workflow** → manual build any time

```bash
git tag v1.0.0
git push origin v1.0.0
```

## Names that may need a touch-up

1. `updateSwimming` — if a snapshot renamed it, run `gradle genSources` and
   search for `setSwimming` inside `Player`.
2. `isUnderWater()` — in some snapshots this is `isEyeInFluid(FluidTags.WATER)`.
   Same behaviour, just a different call to swap.

## Craft recipe? No.

Server-side and client-side both work: the mixin touches `Player`, which exists
on both. For a client-only feel, keep `environment` as `*` and let servers skip
installing it — the pose flag is server-authoritative though, so if you play on
a server that matters, install it there.

## Layout

```
ezswing/
├── .github/workflows/build.yml
├── .gitignore
├── README.md
├── build.gradle
├── gradle.properties
├── settings.gradle
├── gradle/wrapper/gradle-wrapper.properties
└── src/main/
    ├── java/dev/kanha/ezswim/
    │   ├── EzSwim.java                       (entrypoint)
    │   ├── EzSwimConfig.java                 (json config)
    │   ├── SwimState.java                    (per-player ticks)
    │   └── mixin/PlayerUpdateSwimmingMixin.java
    └── resources/
        ├── fabric.mod.json
        └── ezswim.mixins.json
```
