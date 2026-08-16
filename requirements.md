# REQUIREMENTS SPECIFICATION: AERO BOUNCE (KMP)
**RevenueCat Ship-a-thon 2026 Edition**
**Platform:** Kotlin Multiplatform (Android & iOS via Compose Multiplatform Canvas)
**Architecture:** Clean Architecture + MVI (Model-View-Intent) + Fixed-Delta Game Loop
**Target Competition Tracks:** Main Ship-a-thon Grand Prize, Kotlin Multiplatform Boost Award, RevenueCat Design Award

---

## 1. EXECUTIVE SUMMARY & BUSINESS SPECIFICATION

### 1.1 App Overview
* **Name:** Aero Bounce: Neon Ascent (or *SkyShift: Pulse Jump*)
* **The Unique Twist (Why it's not a generic clone):**
    * **Color-Polarity Platforms:** Platforms have colors (Neon Cyan / Magma Amber). Tapping the screen shifts the character's energy phase. Bouncing on the *matching* color gives a 2x Super-Bounce and charges the Combo Meter; hitting the *wrong* color cracks the platform and halves jump height.
    * **Dynamic Rhythm & Hazard Shifts:** Every 500m ascended shifts the atmospheric theme (e.g., Cyber Void -> Solar Flare -> Glitch Storm) introducing moving wind currents, disintegrating platforms, and magnetic coin traps.
* **Control Scheme:** Smooth Touch Drag / Screen Tilt (Gyroscope) for horizontal movement + Single-Tap anywhere on screen to switch color polarity.

### 1.2 RevenueCat Ship-a-thon Monetization Strategy
The app is engineered to strictly satisfy RevenueCat integration rules while driving high user conversion:

| Monetization Model | Product ID | Pricing | Value Proposition |
| :--- | :--- | :--- | :--- |
| **Free Core Tier** | N/A | Free | • Standard Runner Avatar<br>• Normal Mode (Ascend up to 2,500m)<br>• 1 Free Ad/Daily Revive per run |
| **Aero VIP Club (Subscription)** | `sub_aero_pass_monthly`<br>`sub_aero_pass_yearly` | $2.99 / mo<br>$19.99 / yr | • **Endless Sky Realm** (Infinite height climbing)<br>• **Double Energy Shards** (In-game currency multiplier)<br>• **All Biomes & Soundtracks Unlocked**<br>• Exclusive Cyber-Phoenix trailing skin & Golden Jetpack |
| **Full Arcade Unlock (Non-Consumable IAP)** | `iap_lifetime_arcade_pass` | $9.99 (Lifetime) | • Unlocks all current & future character avatars<br>• Permanent 1x free auto-shield per run<br>• Disables all banner/interstitial delays |
| **Emergency Wing Boost (Consumable IAP)** | `consumable_revive_pack_5` | $0.99 (5 Pack) | • Instant supersonic rocket boost upon falling (5 charges) |

### 1.3 High-Converting Paywall Touchpoints
1. **Altitude Milestone Gate:** Reaching the 2,500m ceiling in standard mode triggers the "Enter the Stratosphere" VIP paywall.
2. **Avatar Locker Gate:** Tapping locked premium skins (e.g., Cyber Ninja, Plasma Drake) opens the dynamic RevenueCat Paywall with live animated preview.
3. **Game Over Sheet:** High-score death screen displays a 1-tap "Use Emergency Wing" consumable or "Unlock Infinite Passes with VIP".

---

## 2. GAME MECHANICS & PHYSICS ENGINE RULES

### 2.1 Physics & Coordinate Math (Deterministic 2D Engine)
The engine runs inside `commonMain` with zero native platform dependencies using a fixed time-step $\Delta t = 1/60s$:

* **Gravity:** $g = +980\,\text{dp/s}^2$ (acting downward).
* **Standard Jump Impulse:** $v_{\text{jump}} = -650\,\text{dp/s}$ applied only when $v_y > 0$ (falling downward) and character feet intersect a platform's top edge.
* **Color Phase Match Jump (Super Bounce):** $v_{\text{super}} = -920\,\text{dp/s}$ + triggers particle explosion and +2 Combo Multiplier.
* **Screen Wrapping:** Moving past the left edge ($x < 0$) instantly warps the character to the right edge ($x = \text{screenWidth}$), and vice versa.
* **Camera Scroll:** When the character's $y$ position reaches upper 45% of viewport ($y < \text{viewportHeight} \times 0.45$), the camera shifts upward by $\Delta y = (\text{targetY} - y)$, moving all platforms downward and incrementing the altitude score. Platforms scrolling below $y > \text{viewportHeight}$ are despawned and recycled above.

### 2.2 Platform Types & Spawn Matrix

| Platform Type | Spawn % | Behavior |
| :--- | :--- | :--- |
| **Static Neutral (Green)** | 40% | Standard bounce for all polarities. |
| **Cyan Phase** | 20% | High bounce if player is Cyan; crumbling penalty if Amber. |
| **Amber Phase** | 20% | High bounce if player is Amber; crumbling penalty if Cyan. |
| **Moving Cloud** | 10% | Translates horizontally: $x(t) = x_0 + A \cdot \sin(\omega t)$. |
| **Shattering Glass** | 10% | Breaks instantly on 1st contact ($v_y = 0$, player falls through). |

---

## 3. TECHNICAL ARCHITECTURE (CLEAN ARCHITECTURE + MVI)

### 3.1 Project Structure (Compose Multiplatform)

```text
shared/src/commonMain/kotlin/com/aerobounce/
├── core/
│   ├── designsystem/          # Neon cyber palette, glow brushes, typography
│   ├── audio/                 # Sound effect bridge (Jump, Phase Shift, Collect, Die)
│   └── util/                  # Fixed-step GameLoop, MathUtils, HapticManager
├── data/
│   ├── local/                 # Settings, high scores, active skin selection
│   ├── purchases/             # RevenueCat PurchasesManager wrapping purchases-kmp
│   └── repository/            # ScoreRepositoryImpl, EntitlementRepositoryImpl
├── domain/
│   ├── engine/                # Pure Kotlin: PhysicsEngine, WorldGenerator, CollisionDetector
│   ├── model/                 # Player, Platform, PowerUp, Polarity, GameState, Entitlement
│   └── repository/            # ScoreRepository, PurchasesRepository (Interfaces)
└── presentation/
    ├── game/                  # GameScreen, GameViewModel, GameContract (State, Intent, Effect)
    ├── canvas/                # GameCanvas (DrawScope custom rendering: player, glowing platforms, trails)
    ├── paywall/               # PaywallBottomSheet, ProOfferCard, LifetimeCard
    └── locker/                # CharacterSkinSelectScreen