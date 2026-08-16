# 🎲 Dungeon Dice: Tactical Roguelike (KMP)
> **RevenueCat Ship-a-thon 2026 Edition**  
> *A fast-paced, turn-based roguelike RPG built with Kotlin Multiplatform & Compose Multiplatform for Android and iOS.*

---

## 🏆 Project Overview

**Dungeon Dice** is a high-octane tactical roguelike RPG designed for 3-to-6 minute mobile sessions. Players roll a pool of physical dice, lock values, assign dice into modular equipment cards, trigger elemental chain synergies, and defeat dungeon bosses across procedurally generated runs.

Built using **Kotlin Multiplatform (KMP)** and **Compose Multiplatform (CMP)**, 100% of the game engine, domain logic, and UI code is shared across Android and iOS.

---

## 💎 Monetization & RevenueCat Integration

Engineered for the RevenueCat Ship-a-thon, **Dungeon Dice** integrates the official `com.revenuecat.purchases:purchases-kmp-core:3.5.0` and `purchases-kmp-ui:3.5.0` SDKs with a dual-mode repository structure:

| Tier / Offering | Product ID | Pricing | User Value Proposition |
| :--- | :--- | :--- | :--- |
| **Free Tier** | N/A | Free | • **Warrior** Hero Class<br>• Act 1 & Act 2 Dungeons<br>• 1 Daily Free Revive |
| **Adventurer Pass** | `sub_adventurer_pass_monthly`<br>`sub_adventurer_pass_yearly` | $2.99 / mo<br>$19.99 / yr | • Unlocks **Mage** & **Rogue** Hero Classes<br>• Access to **Endless Abyss Mode** (Infinite floors)<br>• Double Gold drops per run |
| **Full Game Unlock** | `iap_full_game_lifetime` | $9.99 (Lifetime) | • Permanent lifetime unlock for all current & future heroes<br>• Offline endless mode |
| **Lucky Clover Pack** | `consumable_reroll_pack_10` | $0.99 (10-Pack) | • 10 mid-battle dice reroll tokens |

> 🛠️ **Dual-Mode Purchasing Architecture:** Includes a seamless `MockPurchasesRepositoryImpl` fallback mode so that paywalls, hero class unlocks, and subscriptions can be tested and demonstrated locally without needing active store sandbox credentials or live API keys!

---

## ⚔️ Game Mechanics & Heroes

### Core Combat Loop
1. **Roll Phase:** Roll $N$ dice at turn start (default 3, up to 6 with relics).
2. **Lock & Reroll:** Lock selected dice and use 1 free turn reroll (or consume Lucky Clover tokens for extra rerolls).
3. **Slot Assignment:** Assign dice to equipment cards (Sword, Shield, Heavy Hammer, Fireball, Poison Daggers, Frost Barrier, Smoke Bomb).
4. **Execution & Enemy Intent:** Tap **End Turn** to resolve attacks, tick status effects (Poison, Burn, Freeze, Stun), and respond to telegraphed enemy intents.

### Hero Classes
* **Warrior (Free):** 30 HP. High physical defense and brute force damage scaling.
* **Mage (VIP):** 22 HP. Elemental combos (*Fireball* ignores armor; *Frost Barrier* freezes enemies).
* **Rogue (VIP):** 24 HP. High reroll mobility (*Twin Daggers* apply Poison; *Smoke Bomb* grants 100% dodge on exact 6s).

---

## 🎨 Design System: Dark Gothic Neo-Brutalist

* **Color Palette:** Deep Charcoal `#121214`, Gold `#F59E0B`, Arcane Violet `#8B5CF6`, Blood Red `#EF4444`, Mana Cyan `#06B6D4`.
* **Micro-Interactions:** Interactive 3D `DiceView` with spring bounce physics animations (`spring(dampingRatio = 0.55f)`), `AnimatedHealthBar` with blue shield overlays, and telegraphed `IntentBadge` badges.

---

## 🏗️ Architecture & Project Structure

Follows strict **Clean Architecture + MVI (Model-View-Intent)** principles with unidirectional data flow:

```text
shared/src/commonMain/kotlin/com/dungeondice/
├── core/
│   ├── theme/             # Gothic Neo-Brutalist Design Tokens (Colors, Typography, Shapes)
│   └── util/              # Extensions & Haptics / Audio Bridges
├── domain/                # PURE KOTLIN BUSINESS LOGIC (Zero Android / UI imports)
│   ├── model/             # Hero, Enemy, Die, Equipment, StatusEffect, Entitlement, RunState
│   ├── engine/            # DiceCombatEngine, EnemyAIEngine
│   └── repository/        # PurchasesRepository, GameRepository interfaces
├── data/                  # DATA IMPLEMENTATIONS
│   ├── local/             # GameStateDataSource (MultiplatformSettings key-value persistence)
│   └── purchases/         # RevenueCatPurchasesRepositoryImpl & MockPurchasesRepositoryImpl
└── presentation/          # COMPOSE MULTIPLATFORM UI (MVI)
    ├── components/        # DiceView, EquipmentCardView, AnimatedHealthBar, IntentBadge
    ├── combat/            # CombatScreen & CombatViewModel state resolution
    ├── hero_select/       # HeroSelectScreen & Class Gating Paywalls
    ├── paywall/           # PaywallBottomSheet (Subscriptions & Lifetime Cards)
    └── navigation/        # AppNavigation router
```

---

## 🚀 Building & Running the Project

### Prerequisites
* **Android Studio Ladybug+** or **IntelliJ IDEA Ultimate**
* **JDK 17+**
* **Xcode 15+** (for iOS build)

### Build & Run Commands

```bash
# Run unit test suite (100% passing domain engine tests)
./gradlew test

# Assemble Android Debug APK
./gradlew :androidApp:assembleDebug

# Install Android Debug build on connected device/emulator
./gradlew :androidApp:installDebug
```

### iOS App Setup
Open `iosApp/iosApp.xcodeproj` in Xcode and run on any iOS Simulator or device.

---

## 📄 License & Credits
Developed for the **RevenueCat Ship-a-thon 2026 Edition** using Kotlin Multiplatform & Jetpack Compose Multiplatform.
