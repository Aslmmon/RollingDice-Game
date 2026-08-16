# 🚀 Aero Bounce: Neon Ascent (KMP)
> **RevenueCat Ship-a-thon 2026 Edition**  
> *A high-octane 2D color-polarity endless jumper built with Kotlin Multiplatform & Compose Multiplatform Canvas for Android and iOS.*

---

## 🏆 Project Overview & Concept

**Aero Bounce: Neon Ascent** is a fast-paced 2D color-polarity endless jumper engineered for 3-to-5 minute mobile gaming sessions. Players steer a ascending cyber runner by **tilting their physical device** (Accelerometer/Gyroscope) and **tapping anywhere on screen** to shift energy phase between **Neon Cyan** and **Magma Amber**.

* **Super-Bounce Mechanics:** Landing on a platform matching the player's active color phase triggers a **2x Super-Bounce** ($v_{\text{super}} = -950\,\text{dp/s}$), increments the Combo Multiplier, emits expanding neon shockwave rings, and triggers camera screen shake!
* **Phase Mismatch Penalty:** Landing on the wrong color cracks the platform and halves jump height ($v_{\text{penalty}} = -350\,\text{dp/s}$).
* **Solid Elastic Wall Collisions:** Moving to the screen edge hits an invisible cyber wall ($x = 0$ or $x = \text{screenWidth} - \text{playerWidth}$), clamping the hero within screen bounds and bouncing velocity back ($v_x = -v_x \times 0.4$).
* **Atmospheric Biome Shifts:** Ascending past altitude milestones (500m ➔ 1,200m ➔ 2,500m) transitions the visual theme from Cyber Void to Solar Flare, Glitch Storm, and Stratosphere Realm with moving cloud platforms and shattering glass.
* **100% Full-Screen Density Scaling:** Custom `DrawScope` density scaling auto-adapts all 2D physics coordinates to fill 100% of the physical display on any phone, tablet, foldable, or iOS simulator.

Built using **Kotlin Multiplatform (KMP)** and **Compose Multiplatform (CMP) DrawScope Canvas**, 100% of the physics engine, world spawner, hardware tilt sensor bridge, domain logic, and UI rendering code is shared across Android and iOS.

---

## ⚔️ Game Mechanics & Controls

* **Hardware Device Tilt (Accelerometer / Gyroscope):** Tilt your phone left/right to steer the hero smoothly across the screen (with touch-drag fallback).
* **Single-Tap Phase Shift:** Tap anywhere on screen to toggle color polarity between **Neon Cyan** and **Magma Amber**.
* **Solid Wall Bounce:** Screen boundaries bounce the hero back instead of wrapping or allowing off-screen movement.
* **Platform Matrix:**
  * **Static Neutral (Green):** Standard bounce ($v_{\text{jump}} = -680\,\text{dp/s}$).
  * **Cyan Phase:** High super-bounce for Cyan; cracks for Amber.
  * **Amber Phase:** High super-bounce for Amber; cracks for Cyan.
  * **Moving Cloud:** Translates horizontally ($x(t) = x_0 + v \cdot t$).
  * **Shattering Glass:** Breaks on 1st contact ($v_y = 0$, player falls through).

---

## 💎 RevenueCat Monetization Strategy

Engineered for the RevenueCat Ship-a-thon 2026, **Aero Bounce** integrates official `com.revenuecat.purchases:purchases-kmp-core:3.5.0` and `purchases-kmp-ui:3.5.0` SDKs with a dual-mode repository structure:

| Tier / Offering | Product ID | Pricing | Value Proposition |
| :--- | :--- | :--- | :--- |
| **Free Core Tier** | N/A | Free | • Standard Runner Avatar<br>• Normal Mode (Ascend up to 2,500m ceiling)<br>• 1 Free Daily Revive |
| **Aero VIP Club** | `sub_aero_pass_monthly`<br>`sub_aero_pass_yearly` | $2.99 / mo<br>$19.99 / yr | • **Endless Sky Realm** (Infinite height climbing)<br>• **Double Energy Shards** (In-game currency multiplier)<br>• **All Biomes & Soundtracks Unlocked**<br>• Exclusive Cyber-Phoenix & Plasma Drake Skins |
| **Full Arcade Pass** | `iap_lifetime_arcade_pass` | $9.99 (Lifetime) | • Unlocks all current & future character skins<br>• Permanent 1x auto-shield per run |
| **Emergency Wing Boost** | `consumable_revive_pack_5` | $0.99 (5-Pack) | • 5 instant supersonic rocket boosts upon falling |

> 🛠️ **Dual-Mode Purchasing Architecture:** Includes a `MockPurchasesRepositoryImpl` fallback mode so that paywalls, skin lockers, and subscriptions can be demonstrated and tested locally without needing active store sandbox credentials or live API keys!

---

## 🎨 Design System: Cyberpunk Neon

* **Palette:** Deep Void `#0B0B10`, Neon Cyan `#00F0FF`, Magma Amber `#FFB300`, Plasma Purple `#A855F7`, Laser Pink `#EC4899`.
* **Micro-Interactions:** Custom Compose `Canvas` rendering with trailing jetpack glow particles, expanding super-bounce shockwaves, floating text popups ("2x SUPER JUMP!"), animated HUD altitude counters, and screen shake.

---

## 🏗️ Architecture & Project Structure

Follows strict **Clean Architecture + MVI (Model-View-Intent)** with a fixed-step 2D physics engine ($1/60\text{s}$ tick loop):

```text
shared/src/
├── commonMain/kotlin/com/aerobounce/
│   ├── core/
│   │   ├── designsystem/          # Neon cyber palette & glow brushes
│   │   └── util/                  # TiltSensor expect interface & rememberTiltSensor
│   ├── domain/                    # PURE KOTLIN 2D PHYSICS ENGINE (0 UI imports)
│   │   ├── model/                 # Player, Platform, Polarity, GameState, Entitlement
│   │   ├── engine/                # PhysicsEngine (Gravity, Super-Bounce, Wall Collisions), WorldGenerator
│   │   └── repository/            # PurchasesRepository interface
│   ├── data/                      # DATA IMPLEMENTATIONS
│   │   ├── local/                 # GameStateDataSource
│   │   └── purchases/             # RevenueCatPurchasesRepositoryImpl & MockPurchasesRepositoryImpl
│   └── presentation/              # COMPOSE MULTIPLATFORM CANVAS & MVI UI
│       ├── canvas/                # GameCanvas (Density-scaled DrawScope custom rendering)
│       ├── game/                  # GameScreen (Zero-lag 60fps tick loop, HUD, tilt controls)
│       ├── paywall/               # PaywallBottomSheet (Subscriptions & Lifetime Cards)
│       ├── skin_locker/           # AvatarSkinLockerScreen (Skin selection & VIP gating)
│       └── navigation/            # AppNavigation router
├── androidMain/kotlin/com/aerobounce/
│   └── core/util/                 # Actual TiltSensor (Android SensorManager accelerometer)
└── iosMain/kotlin/com/aerobounce/
    └── core/util/                 # Actual TiltSensor (iOS CMMotionManager accelerometer)
```

---

## 🚀 Building & Running

```bash
# Run unit test suite (100% passing physics engine tests)
./gradlew test

# Assemble Android Debug APK
./gradlew :androidApp:assembleDebug

# Install Android Debug build on connected device/emulator
./gradlew :androidApp:installDebug
```

---

## 📄 License & Credits
Developed for the **RevenueCat Ship-a-thon 2026 Edition** using Kotlin Multiplatform & Compose Multiplatform Canvas.
