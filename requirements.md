# REQUIREMENTS SPECIFICATION: DUNGEON DICE (KMP)
**RevenueCat Ship-a-thon 2026 Edition**  
**Platform:** Kotlin Multiplatform (Android & iOS via Compose Multiplatform)  
**Architecture:** Clean Architecture + MVI (Model-View-Intent) with Unidirectional Data Flow  

---

## 0. IMPLEMENTATION STATUS TRACKER (70% COMPLETED)

### ✅ Completed Features (100% Verified)
* [x] **Pure Kotlin Domain Models (`domain/model/`)**: `Die`, `Hero`, `HeroClass`, `Enemy`, `EnemyIntent`, `EquipmentCard`, `StatusEffect`, `RunState`, `EntitlementId`.
* [x] **Rules Engine & Turn Resolver (`DiceCombatEngine`)**: Rolling, locking, rerolling, slot assignment validation, damage/shield calculation, Poison/Burn/Freeze/Stun ticks, enemy intent resolution.
* [x] **Enemy AI Engine (`EnemyAIEngine`)**: Generates Common Monsters, Elites, and Bosses with scaled HP, Armor, and Intent options.
* [x] **Automated Unit Tests (`commonTest`)**: 100% test coverage for turn state transitions, dice assignment, status effects, and combat damage.
* [x] **RevenueCat Integration & Dual-Mode Purchasing (`data/purchases/`)**:
  * Official `com.revenuecat.purchases:purchases-kmp-core:3.5.0` & `purchases-kmp-ui:3.5.0` integration.
  * `MockPurchasesRepositoryImpl` fallback for keyless local testing and simulated purchases.
  * `PaywallBottomSheet` with Monthly ($2.99), Yearly ($19.99), Lifetime ($9.99), and Reroll pack offerings + Restore Purchases.
* [x] **Gothic Neo-Brutalist UI & Design System (`presentation/`)**:
  * `DungeonTheme`: Charcoal `#121214`, Gold `#F59E0B`, Arcane Violet `#8B5CF6`, Blood Red `#EF4444`.
  * `DiceView`: 3D-styled dice with scale/spring roll animations and lock badges.
  * `EquipmentCardView`: Cards with slot indicators.
  * `AnimatedHealthBar`: Smooth HP fill with blue shield overlay.
  * `IntentBadge`: Telegraphed enemy action badge.
* [x] **Screen Flow & Navigation (`presentation/`)**:
  * `HeroSelectScreen`: Warrior (Free), Mage (VIP locked), Rogue (VIP locked) with paywall sheet triggers.
  * `CombatScreen`: Tactical combat tray, rerolls, end turn, battle log, victory/defeat modal overlay.
  * `AppNavigation`: Compose Navigation Multiplatform host connecting all screens.
* [x] **Local Persistence (`GameStateDataSource`)**: Key-value settings storage for gold and high scores.

### 🟡 Pending Features (To Reach 100%)
* [ ] **Dungeon Map Node Screen (`DungeonMapScreen`)**: Visual 5-encounter node progression map for Act 1 and Act 2 (Common ➔ Item ➔ Elite ➔ Merchant ➔ Boss).
* [ ] **Merchant Tavern Node & Relic Loot Picker**:
  * Choose 1 of 3 equipment/relic cards after battles.
  * Merchant tavern node to spend gold on heals and equipment.
* [ ] **Audio SFX & Platform Haptics Engine**: Native platform soundpool / AVAudioPlayer bridge for dice rolls, sword slashes, shield clangs, and vibration haptics.
* [ ] **Endless Abyss Mode UI & Daily Free Revive Flow**: Endless mode floor counter and daily revive soft gate modal.

---

## 1. EXECUTIVE SUMMARY & BUSINESS SPECIFICATION

### 1.1 App Overview
* **Name:** Dungeon Dice: Tactical Roguelike
* **Elevator Pitch:** A fast-paced, turn-based roguelike RPG where tactical decisions meet dynamic dice assignment. Players roll a pool of dice, assign them into modular equipment cards, trigger chain synergies, and defeat dungeon bosses across procedurally generated runs.
* **Target Audience:** Casual-to-midcore strategy gamers, fans of *Slice & Dice*, *Balatro*, and *Dicey Dungeons*.
* **Session Length:** 3 to 6 minutes per run (ideal for short mobile sessions).

### 1.2 RevenueCat Ship-a-thon Compliance & Monetization Strategy
The app is engineered to strictly satisfy all hackathon criteria while maximizing organic conversion and average revenue per user (ARPU):

| Monetization Model | Product ID | Pricing | User Value Proposition |
| :--- | :--- | :--- | :--- |
| **Free Core Tier** | N/A | Free | • Access to **Warrior** class<br>• Act 1 & Act 2 Dungeons (Normal mode)<br>• 1 free daily run revive |
| **Adventurer Pass (Subscription)** | `sub_adventurer_pass_monthly`<br>`sub_adventurer_pass_yearly` | $2.99 / mo<br>$19.99 / yr | • Unlocks **Mage** & **Rogue** hero classes<br>• Access to **Endless Abyss Mode** (Infinite floors)<br>• Double Gold drops per run<br>• Exclusive Dark-Knight dice skin & theme |
| **Full Game Unlock (Non-Consumable IAP)** | `iap_full_game_lifetime` | $9.99 (Lifetime) | • Unlocks all current & future classes forever<br>• Removes all interstitial/revive delays<br>• Offline endless mode |
| **Lucky Clover Pack (Consumable IAP)** | `consumable_reroll_pack_10` | $0.99 (10 Pack) | • 10 mid-battle dice reroll tokens |

### 1.3 In-App Paywall Triggers & User Flow
1. **Soft Gate (Post-Run Victory/Defeat):** After defeating Floor 3 Boss or dying, show a high-converting Paywall highlighting Mage Class & Endless Mode.
2. **Hero Selection Gate:** Tapping the locked "Mage" or "Rogue" card opens the RevenueCat Paywall with class preview stats.
3. **Endless Abyss Gate:** Reaching the end of Act 2 triggers the "Descend Deeper" modal requiring the Adventurer Pass.
4. **Shop Screen:** Dedicated in-game tavern shop showcasing subscriptions, lifetime unlocks, and consumable reroll packs with instant restore purchase options.

---

## 2. GAME MECHANICS & RULES ENGINE

### 2.1 Core Combat Loop
1. **Roll Phase:** At turn start, the hero rolls $N$ dice (default 3, up to 6 with relics).
2. **Reroll Allowance:** Player has 1 free reroll per turn (can lock dice before rerolling). Extra rerolls consume Lucky Clover tokens.
3. **Assignment Phase:** Player assigns rolled dice to active Equipment Cards:
   * **Sword:** Accepts `[Any Die]` ➔ Deals damage = Die value.
   * **Shield:** Accepts `[Max 4]` ➔ Grants shield = Die value $\times 1.5$.
   * **Fireball:** Accepts `[Odd Only (1, 3, 5)]` ➔ Deals 6 Burn damage (ignores armor).
   * **Poison Dagger:** Accepts `[Max 3]` ➔ Deals 3 damage + applies 2 Poison stacks.
   * **Healing Salve:** Accepts `[Pair of any equal dice]` ➔ Restores 8 HP.
4. **Execution & Enemy Intent Phase:**
   * Player taps **"End Turn"**.
   * Player actions resolve.
   * Status effects tick (Poison deals damage at turn end; Burn reduces by 1 stack).
   * Enemy executes their pre-telegraphed intent (e.g., "Attack for 8", "Buff +4 Armor", "Curse 1 Die").
   * Next turn begins if both Hero and Enemy survive.

### 2.2 Hero Classes

| Class | Base HP | Starting Equipment | Unique Mechanic |
| :--- | :--- | :--- | :--- |
| **Warrior** (Free) | 30 | Iron Broadsword, Wooden Shield | High brute physical defense and reliable high-roll scaling. |
| **Mage** (VIP) | 22 | Arcane Spark, Frost Barrier, Fireball | Elemental combos (Burn, Freeze reduces enemy damage). |
| **Rogue** (VIP) | 24 | Twin Daggers, Smoke Bomb, Lucky Coin | High dice reroll count, critical strike on exact 6s. |

### 2.3 Dungeon Progression
* **Run Structure:** 5 Encounters per Act.
  * Encounter 1: Common Monster (Goblin Scout, Slime)
  * Encounter 2: Common Monster + Item Choice (Pick 1 of 3 equipment/relics)
  * Encounter 3: Elite Monster (Orc Berserker, Dark Cultist) + Relic Drop
  * Encounter 4: Wandering Merchant (Spend gold to heal or buy legendary relics)
  * Encounter 5: Act Boss (Dungeon Golem, Dragonling)

---

## 3. TECHNICAL ARCHITECTURE & CLEAN CODE GUIDELINES

### 3.1 Project Structure (KMP + Compose Multiplatform)

```text
shared/
├── src/
│   ├── commonMain/kotlin/com/dungeondice/
│   │   ├── core/                  # Design system, theme, typography, audio bridge, dispatchers
│   │   │   ├── theme/             # Cyber-fantasy dark palette, typography, shapes
│   │   │   └── util/              # Extensions, Result wrappers, HapticFeedbackController
│   │   ├── data/                  # Repository implementations, local data sources, RevenueCat wrapper
│   │   │   ├── local/             # Room/SQLDelight/KeyValue storage for settings and high scores
│   │   │   ├── purchases/         # PurchasesManagerImpl wrapping Purchases.sharedInstance
│   │   │   └── repository/        # GameStateRepositoryImpl, EntitlementRepositoryImpl
│   │   ├── domain/                # Pure Kotlin business logic (ZERO UI / Android dependencies)
│   │   │   ├── model/             # Hero, Monster, Die, Equipment, StatusEffect, Entitlement
│   │   │   ├── engine/            # DiceCombatEngine, BoardEvaluator, LootGenerator, EnemyAIEngine
│   │   │   └── repository/        # GameRepository, PurchasesRepository (interfaces)
│   │   └── presentation/          # MVI UI Layer (Compose Multiplatform)
│   │       ├── combat/            # CombatScreen, CombatViewModel, CombatContract (State, Intent, Effect)
│   │       ├── components/        # 3D-styled DiceView, EquipmentCard, AnimatedHealthBar, EnemyIntentBadge
│   │       ├── hero_select/       # HeroSelectScreen, ClassPreviewModal
│   │       ├── paywall/           # PaywallBottomSheet, ProOfferCard, LifetimeUnlockCard
│   │       └── navigation/        # Screen destinations & Voyager/Decompose stack
│   ├── androidMain/               # Android specific setup (Activity, Play Billing hooks)
│   └── iosMain/                   # iOS specific setup (UIViewController, StoreKit hooks)
```

### 3.2 Key Architecture Rules
1. **Domain Independence:** `domain/` contains zero framework imports. All combat calculations (damage, shield, dice filtering, turn ticks) must be 100% unit-testable pure Kotlin functions.
2. **Unidirectional Data Flow (MVI):**
   * **State:** Single immutable data class representing full screen state (`CombatState`).
   * **Intent:** Sealed interface of user actions (`RollDice`, `SelectDie`, `AssignDieToSlot`, `EndTurn`, `PurchaseVip`).
   * **Effect:** One-time UI events (`PlayHaptic`, `ShowFloatingDamage`, `TriggerVictoryAnimation`, `NavigateToPaywall`).
3. **StateFlow & Coroutines:** ViewModels expose `StateFlow<UIState>` and `SharedFlow<UIEffect>` using `viewModelScope`.

### 3.3 RevenueCat KMP Integration Standard
* Use official SDK: `com.revenuecat.purchases:purchases-kmp-core:3.5.0` and `com.revenuecat.purchases:purchases-kmp-ui:3.5.0`.
* In `commonMain`:
  * Initialize on startup: `Purchases.configure(apiKey, appUserId)`.
  * Real-time Entitlement observation via `Purchases.sharedInstance.customerInfoFlow`.
  * Clean error handling for `PurchasesErrorCode.PurchaseCancelledError` without breaking UX flow.

---

## 4. UI/UX DESIGN & POLISH SPECIFICATIONS

### 4.1 Visual Design Tokens
* **Aesthetic:** Dark Gothic Neo-Brutalist (Deep charcoal `#121214`, Gold `#F59E0B`, Arcane Violet `#8B5CF6`, Blood Red `#EF4444`, Mana Cyan `#06B6D4`).
* **Typography:** Bold, clean sans-serif with monospace accents for combat numbers.
* **Component Elevation:** Card containers with 2dp border strokes and soft glow shaders for selected states.

### 4.2 Micro-Interactions & "Game Juice"
* **Dice Roll Animation:** Rapid random digit rolling (120ms cycle) with a bouncy scale spring (`spring(dampingRatio = 0.55f)`) upon resting.
* **Haptic Feedback:**
  * Light tick on dice roll.
  * Medium impact on slot placement.
  * Heavy vibration on critical damage dealt or hero hit.
* **Floating Combat Numbers:** Text popups (`-12 DMG`, `+8 SHIELD`) that translate upward by 40dp and fade out over 600ms.
* **Screen Shake:** Horizontal offset shaking (`offset(x = sin(progress * PI) * amplitude)`) on heavy hits.

---

## 5. TWO-WEEK DEVELOPMENT SPRINT SCHEDULE

| Timeline | Milestone | Key Deliverables |
| :--- | :--- | :--- |
| **Days 1–3** | **Core Game Engine & Models** | • Pure Kotlin data models (`Hero`, `Enemy`, `Equipment`, `Die`)<br>• Combat state machine and turn resolution unit tests<br>• Basic Dice roll and assignment validation |
| **Days 4–7** | **Compose Multiplatform UI & Game Loop** | • Combat screen layout (Enemy top, Equipment middle, Dice tray bottom)<br>• Dice roll physics bounce & slot snap gestures<br>• Health bars, armor shields, floating damage text, haptic hooks |
| **Days 8–10** | **Progression, Loot & Audio** | • Act map (5 rooms), merchant node, relic picking screen<br>• Sound effects (Dice clatter, sword slash, shield clang, magic cast)<br>• Local game save & high-score persistence |
| **Days 11–12** | **RevenueCat SDK & Paywall Setup** | • `purchases-kmp` initialization & Store entitlement sync<br>• Hero selection paywall & End-of-act VIP modal<br>• Sandboxed test transactions for Google Play & iOS |
| **Days 13–14** | **Testing, Video Pitch & Devpost Polish** | • TestFlight / Play Store Internal track deployment<br>• Record 3-minute high-energy demo video<br>• Complete Devpost writeup, screenshot assets, and submission |

---

## 6. ACCEPTANCE CRITERIA FOR AI ASSISTANTS (GEMINI / AGY)
When generating code for this repository, the assistant must:
1. Write 100% production-ready Kotlin Multiplatform code with no omitted placeholders or `// TODO` stubs.
2. Ensure all UI components are implemented with Jetpack / Compose Multiplatform primitives.
3. Keep business logic strictly inside `domain/` and `data/` modules without referencing Android-only libraries (`android.content.Context`, `android.view.*`).
4. Ensure RevenueCat entitlement checking is non-blocking and handles offline cached entitlements gracefully.