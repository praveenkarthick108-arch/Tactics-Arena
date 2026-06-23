# Tactics Arena — Build & Publish Guide

A polished single-player **auto-battler** (auto chess, like Dota Underlords / TFT)
built with **Kotlin + Jetpack Compose**. This guide takes you from source code to
a signed `.aab` uploaded on the Google Play Store.

---

## 1. What you need (one-time setup)

1. **Android Studio** (free) — https://developer.android.com/studio
   Installing it also installs the Android SDK and a bundled JDK. You do **not**
   need to install the SDK or Gradle separately.
2. A **Google Play Developer account** — https://play.google.com/console/signup
   - One-time **$25 USD** fee, paid to Google.
   - Requires an ID for identity verification.
   - This is the only part I cannot do for you — it is tied to your identity.

---

## 2. Open & run the game (5 minutes)

1. Open **Android Studio** → **File ▸ Open** → select this folder:
   `…/Desktop/New folder/PROject`
2. Android Studio shows **"Gradle Sync"** running at the bottom. The first sync
   automatically downloads Gradle 8.7, the Android SDK 35, and all libraries.
   *(If it ever asks to "Use Gradle wrapper" or to upgrade anything, accept.)*
3. When sync finishes, plug in an Android phone (with USB debugging on) **or**
   create an emulator (Device Manager ▸ Create Device).
4. Press the green **▶ Run** button. The game installs and launches.

> **Note on Java:** Android Studio uses its own bundled JDK, so the Java 24 on
> your PC won't interfere with the build.

---

## 3. How to play (so you can test it)

- **Buy** champions from the shop at the bottom (tap a card; costs gold 🟡).
- **Tap** a champion on your bench, then **tap a board cell** to place it.
  Tap a unit then tap another spot to move/swap. Tap a unit → **Sell** to refund.
- Buy **3 copies** of the same champion → they auto-merge into a stronger ★★ unit
  (and 3 of those → ★★★).
- **Buy XP** to raise your level (more units allowed on the board).
- Match **traits** (the chips at the top) to activate powerful synergies.
- At rounds **2, 5 and 9** you pick an **Augment** — a permanent run-altering power.
- Every **5th round is a Boss** — a towering enemy with bonus rewards.
- **Item components** drop after wins (always after bosses). Tap two components in the
  tray to **combine** them into a full item, or tap a component then a champion to equip
  it directly (up to 3 per unit). Tap an equipped item to remove it.
- **Carousel** rounds (3, 8, 13, 18): pick one champion for free.
- Press **FIGHT** to auto-battle the round's AI army. Survive to **round 20** to win.

### Retention features (what keeps players coming back)
- **Event of the Day** — a global modifier that rotates daily (no servers; derived
  from the date), so every day plays differently.
- **Daily Quests** — 3 fresh objectives each day that award **gems 💎**.
- **Daily Login Reward** — an escalating streak bonus, claimable once per day.
- **Gem Shop** — spend gems on consumable boosts that apply to your next run
  (start gold, start level, free rerolls, stat bonuses).
- **Meta-progression** — gems, account level, best-round and lifetime stats persist
  between sessions (stored locally via SharedPreferences).
- **Sound & haptics** — procedurally synthesized SFX (no audio files needed) and
  tactile feedback, each toggleable from the menu.
- **Difficulty modes** — Easy / Normal / Hard, chosen on the menu (changes health,
  economy, enemy strength and gem rewards).
- **Achievements** — 8 lifetime goals that pay gems, with a dedicated screen.
- **Lock-shop** — keep the current shop row into the next round.
- **Onboarding tutorial** — a first-launch overlay explaining the basics.
- **20 champions** across the roster (expanded from 14).
- **Save & resume** — close mid-run and pick up from the current round via the menu.
- **Profile** — lifetime stats, recent run history, and a champion mastery collection.
- **Season Pass** — monthly 10-tier track; earn season XP from runs, claim gem rewards.
- **Weekly Mutator** — a stronger modifier on top of the daily event, rotating each week.
- **Item components + combining** — 3 components combine into 6 craftable full items.
- **Carousel rounds** — free champion draft on rounds 3 / 8 / 13 / 18.
- **Unit tests** — JVM tests for economy, traits, items and champion data
  (`app/src/test/...`, run via `./gradlew test` or Android Studio).
- **3D champion viewer** *(feature/3d-models branch)* — tap a champion in
  **Profile → Champion Collection** to view a rotatable 3D model. Drop free CC0
  `.glb` files into `app/src/main/assets/models/` (one per class). Full guide and
  sources in that folder's `README.md`. Until you add models, a placeholder shows.

---

## 4. Create a signing key (one-time)

Google Play requires every app to be signed. In Android Studio:

1. **Build ▸ Generate Signed App Bundle / APK…**
2. Choose **Android App Bundle** → **Next**.
3. Under *Key store path*, click **Create new…** and fill in:
   - Key store path: e.g. `…/PROject/keystore/tactics-release.jks`
   - A **password** (write it down — you cannot recover it).
   - Key alias: `tactics`, key password, and your name/org.
4. **Back up this `.jks` file and passwords somewhere safe.** If you lose them you
   can no longer update the app on Play (unless you use Play App Signing — see below).

---

## 5. Build the release bundle (.aab)

1. **Build ▸ Generate Signed App Bundle / APK… ▸ Android App Bundle**.
2. Select your keystore + alias + passwords from step 4.
3. Build variant: **release** → **Finish**.
4. When done, click the **"locate"** popup. Your file is at:
   `app/release/app-release.aab`  ← **this is what you upload to Play.**

---

## 6. Upload to Google Play

1. Go to **https://play.google.com/console** → **Create app**.
   - App name: **Tactics Arena**, type: **Game**, free.
2. Complete the required sections in the left menu (Play guides you):
   - **App content**: privacy policy URL (see `store/PRIVACY_POLICY.md`),
     data safety form (this game collects **no** data — declare that),
     content rating questionnaire, target audience, ads (none).
   - **Store listing**: title, short & full description (see `store/STORE_LISTING.md`),
     app icon (512×512), feature graphic (1024×500), and at least 2 phone screenshots
     (just screenshot the running game).
3. **Production ▸ Create new release**.
   - **Play App Signing**: keep it **enabled** (recommended — Google holds a backup
     of your signing key so you can't get locked out).
   - **Upload** `app-release.aab`.
   - Add release notes → **Review release** → **Start rollout to Production**.
4. Google reviews the app (usually hours to a few days). Once approved, it's live. 🎉

---

## 7. Project structure (for future edits)

```
app/src/main/java/com/prodapt/tacticsarena/
├─ MainActivity.kt            App entry + screen navigation
├─ data/
│   └─ SaveStore.kt           Persistent gems, streak, stats, quests, boosts, settings
├─ audio/
│   └─ SoundManager.kt        Procedural AudioTrack SFX (no audio files)
├─ model/                     Data: champions, traits, owned units, items
│   ├─ Champions.kt           ← add/tune champions & their traits here
│   ├─ Roster.kt              Board/bench sizes, star scaling, item slots
│   ├─ Items.kt               ← equippable items catalog & stat aggregation
│   └─ TraitState.kt          Synergy counting (+ emblem/event bonuses)
├─ game/                      Rules & simulation
│   ├─ GameConfig.kt          ← economy, XP curve, shop odds (balance dials)
│   ├─ ShopPool.kt            Shared champion pool
│   ├─ AiArmies.kt            ← opponent + boss difficulty curve
│   ├─ RunModifiers.kt        ← Augments catalog + run-modifier aggregate
│   ├─ DailyContent.kt        ← Event of the Day + daily quest pool
│   ├─ GemShop.kt             ← consumable gem-shop boosts
│   ├─ Difficulty.kt          ← Easy/Normal/Hard tuning
│   ├─ Achievements.kt        ← lifetime achievement catalog
│   ├─ SeasonPass.kt          ← monthly season tiers + RunRecord model
│   ├─ CombatSimulator.kt     Auto-battle: movement, attacks, abilities, items, bosses
│   └─ GameViewModel.kt       Game state, rewards, quest tracking, all actions
└─ ui/                        Jetpack Compose screens
    ├─ MainMenuScreen.kt      Hub: gems, event, daily reward, quests, stats, difficulty, settings
    ├─ GemShopScreen.kt       Spend gems on boosts
    ├─ AchievementsScreen.kt  Lifetime goals + rewards
    ├─ ProfileScreen.kt       Stats + run history + champion collection
    ├─ SeasonPassScreen.kt    Monthly tier track
    ├─ AugmentSelectScreen.kt Pick-1-of-3 power screen
    ├─ CarouselScreen.kt      Free champion draft round
    ├─ PlanningScreen.kt      Shop / board / bench / HUD / items / modifiers
    ├─ CombatScreen.kt        Animated battle + boss banner
    ├─ Outcomes.kt            Result / Game Over / Victory + gem rewards
    └─ Components.kt + theme/  Reusable visuals & colors
```

### Easy things to tweak
- **More champions:** add entries to `Champions.all` in `model/Champions.kt`.
- **More items:** add to `Items.all` in `model/Items.kt`.
- **More augments:** add to the tier lists in `game/RunModifiers.kt`.
- **More gem-shop boosts:** add to `GemShop.all` in `game/GemShop.kt`.
- **More daily events / quests:** add to the lists in `game/DailyContent.kt`.
- **Difficulty / bosses:** edit `AiArmies.kt` (army size, star curve, boss scaling).
- **Sound design:** tweak the note sequences in `audio/SoundManager.kt`.
- **Economy feel:** edit `GameConfig.kt` (gold, interest, XP, shop odds).
- **App version:** bump `versionCode` / `versionName` in `app/build.gradle.kts`
  before every Play update.

---

## Scope note (v1)
This release is **single-player** vs scaling AI armies. Online multiplayer /
matchmaking is intentionally **not** included — it requires paid backend servers
and real-time netcode, which is a separate, much larger project. Everything here
runs fully offline on the device.
