# 🚀 Aero Bounce: Neon Ascent (KMP)
> **RevenueCat Ship-a-thon 2026 Edition**  
> *A high-octane 2D color-polarity endless jumper built with Kotlin Multiplatform & Compose Multiplatform Canvas for Android and iOS.*

---

## 🏆 Project Overview

**Aero Bounce: Neon Ascent** is a fast-paced color-polarity endless jumper engineered for 3-to-5 minute mobile sessions. Players control an ascending runner, dragging horizontally to steer and tapping anywhere on screen to shift energy phase between **Neon Cyan** and **Magma Amber**.

* **Super-Bounce Mechanics:** Bouncing on a platform matching the player's active color phase triggers a **2x Super-Bounce** ($v_{\text{super}} = -920\,\text{dp/s}$) and increments the Combo Multiplier.
* **Phase Mismatch Penalty:** Landing on the wrong color cracks the platform and halves jump height.
* **Atmospheric Biome Shifts:** Ascending past altitude milestones (500m ➔ 1,200m ➔ 2,500m) shifts the visual theme from Cyber Void to Solar Flare, Glitch Storm, and Stratosphere Realm with moving platforms and crumbling glass.

Built using **Kotlin Multiplatform (KMP)** and **Compose Multiplatform (CMP) DrawScope Canvas**, 100% of the 2D physics engine, world generator, domain logic, and UI rendering code is shared across Android and iOS.

---

## 💎 RevenueCat Monetization Strategy

Engineered for the RevenueCat Ship-a-thon 2026, **Aero Bounce** integrates the official `com.revenuecat.purchases:purchases-kmp-core:3.5.0` and `purchases-kmp-ui:3.5.0` SDKs with a dual-mode repository structure:

| Tier / Offering | Product ID | Pricing | Value Proposition |
| :--- | :--- | :--- | :--- |
| **Free Core Tier** | N/A | Free | • Standard Runner Avatar<br>• Normal Mode (Ascend up to 2,500m ceiling)<br>• 1 Free Daily Revive |
| **Aero VIP Club** | `sub_aero_pass_monthly`<br>`sub_aero_pass_yearly` | $2.99 / mo<br>$19.99 / yr | • **Endless Sky Realm** (Infinite height climbing)<br>• **Double Energy Shards** (In-game currency multiplier)<br>• **All Biomes & Soundtracks Unlocked**<br>• Exclusive Cyber-Phoenix & Plasma Drake Skins |
| **Full Arcade Pass** | `iap_lifetime_arcade_pass` | $9.99 (Lifetime) | • Unlocks all current & future character skins<br>• Permanent 1x auto-shield per run |
| **Emergency Wing Boost** | `consumable_revive_pack_5` | $0.99 (5-Pack) | • 5 instant supersonic rocket boosts upon falling |

> 🛠️ **Dual-Mode Purchasing Architecture:** Includes a seamless `MockPurchasesRepositoryImpl` fallback mode so that paywalls, skin lockers, and subscriptions can be demonstrated and tested locally without needing active store sandbox credentials or live API keys!

---

## ⚔️ Game Mechanics & Controls

* **Horizontal Steering:** Touch Drag across the screen to steer the avatar horizontally (with screen wrapping from left-to-right and right-to-left).
* **Phase Shift:** Single-Tap anywhere on screen to toggle color polarity between **Cyan** and **Amber**.
* **Platform Matrix:**
  * **Static Neutral (Green):** Standard bounce ($v_{\text{jump}} = -650\,\text{dp/s}$).
  * **Cyan Phase:** High super-bounce for Cyan; cracks for Amber.
  * **Amber Phase:** High super-bounce for Amber; cracks for Cyan.
  * **Moving Cloud:** Translates horizontally ($x(t) = x_0 + v \cdot t$).
  * **Shattering Glass:** Breaks on 1st contact ($v_y = 0$, player falls through).

---

## 🎨 Design System: Cyberpunk Neon

* **Palette:** Deep Void `#0B0B10`, Neon Cyan `#00F0FF`, Magma Amber `#FFB300`, Plasma Purple `#A855F7`, Laser Pink `#EC4899`.
* **Micro-Interactions:** Custom Compose `Canvas` rendering with trailing jetpack glow particles, glowing platform borders, animated HUD altitude counters, and camera scroll transitions.

---

## 🏗️ Architecture & Project Structure

Follows strict **Clean Architecture + MVI (Model-View-Intent)** with a fixed-step 2D physics engine ($1/60\text{s}$ tick loop):

```text
shared/src/commonMain/kotlin/com/aerobounce/
├── core/
│   ├── designsystem/          # Neon cyber palette & glow brushes
│   └── util/                  # MathUtils & fixed-step GameLoop
├── domain/                    # PURE KOTLIN 2D PHYSICS ENGINE (0 UI imports)
│   ├── model/                 # Player, Platform, Polarity, GameState, Entitlement
│   ├── engine/                # PhysicsEngine (Gravity, Jumps, Camera Scroll), WorldGenerator
│   └── repository/            # PurchasesRepository interface
├── data/                      # DATA IMPLEMENTATIONS
│   ├── local/                 # GameStateDataSource (Key-value settings persistence)
│   └── purchases/             # RevenueCatPurchasesRepositoryImpl & MockPurchasesRepositoryImpl
└── presentation/              # COMPOSE MULTIPLATFORM CANVAS & MVI UI
    ├── canvas/                # GameCanvas (Custom DrawScope rendering)
    ├── game/                  # GameScreen (60fps tick loop, HUD, touch controls)
    ├── paywall/               # PaywallBottomSheet (Subscriptions & Lifetime Cards)
    ├── skin_locker/           # AvatarSkinLockerScreen (Skin selection & VIP gating)
    └── navigation/            # AppNavigation router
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
