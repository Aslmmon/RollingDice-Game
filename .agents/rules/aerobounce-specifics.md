---
trigger: always_on
---

# AeroBounce / RollingDice — Project-Specific Rules

These rules augment the global KMP rules for this specific project.

## Package Naming

- All shared game logic uses `com.aerobounce` as root package.
- Platform entry points (`MainActivity`, `MainViewController`, `App.kt`) use `com.aerobounce` too.
- The legacy `com.aslmmovic.rollingdice` package is only tolerated in `Platform.kt` and test stubs — do not add new files there.

## Physics Constants Ownership

- ALL physics constants (`GRAVITY`, `JUMP_IMPULSE`, `SUPER_BOUNCE_IMPULSE`, etc.) belong in `PhysicsEngine` as `const val`.
- **No magic number duplication** — if a constant appears in more than one file, extract it.
- `AtmosphericBiome.forAltitude(altitude)` is the ONLY way to determine biome — never inline altitude comparisons.

## Game State & MVI

- `GameState` is a pure domain model — it stays in `domain/model/`.
- `GameContract.State` wraps `GameState` for the presentation layer — they are different types.
- Game loop runs **inside `GameViewModel`**, NOT inside `GameScreen`. `GameScreen` is stateless.
- `PhysicsEngine.step(state, dt)` — `dt` is ALWAYS the measured actual elapsed time. Never `0.016f`.

## Entitlement Gating

- Free tier ceiling: **2,500m** (`AtmosphericBiome.STRATOSPHERE_REALM.minAltitude`).
- Check `UserEntitlements.canAccessEndlessSky` for all altitude-gate decisions.
- Check `UserEntitlements.canAccessPremiumSkins` for skin lock decisions.
- `reviveBoostTokens` must be decremented via `GameStateRepository.consumeReviveBoostToken()` — never directly.

## Sensor Parity

- `TiltSensor` on both platforms must output `[-1.0f, +1.0f]` with **left tilt = negative**.
- If you add a new platform-specific bridge, immediately add a parity test.

## Pending Features (Stub These as expect/actual)

The following features are pending and MUST be added as `expect/actual` stubs before implementing:
- `AudioPlayer` — `core/audio/AudioPlayer.kt`
- `HapticManager` — `core/util/HapticManager.kt`

Stub template:
```kotlin
// commonMain
expect class AudioPlayer {
    fun play(sound: SoundType)
    fun stop()
}
```

## RevenueCat Keys

- Android API key: from `BuildConfig.REVENUECAT_API_KEY_ANDROID` (set in `local.properties`, excluded from git)
- iOS API key: from the iOS app's `Info.plist` or a compile-time constant
- **NEVER** hardcode API keys in source files

## Test Conventions

- Physics engine test helpers use `Player.DEFAULT_*` constants, not raw floats.
- All `WorldGenerator` tests pass `Random(seed = 42)`.
- `PhysicsEngineTest` must cover: gravity, super-bounce, penalty bounce, wall collision, screen wrap, glass shattering, camera scroll.
