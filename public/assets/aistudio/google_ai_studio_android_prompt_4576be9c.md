# Role & Objective

Build a production-ready **native Android mobile application** in **Kotlin** using **Jetpack Compose** and **Material 3** called **"Hypertrophy 12W"**.

The entire application UI, labels, notifications, database seed content, and coaching cues **must be 100% in English**.

This app replaces a 12-week hypertrophy tracking spreadsheet while adding an **interactive, guided live workout player** (with YouTube warm-up videos, automated rest countdown timers, set-by-set rep logging during rest periods, and final-set RIR + notes logging) and a **user profile with body weight and body circumference tracking**.

---

## 1. Technical Architecture & Stack

- **Platform:** Native Android (Kotlin, `minSdk = 26`, `targetSdk = 35`).
- **UI Framework:** Jetpack Compose with **Material 3** (dark-first athletic theme with high-contrast typography for mid-workout readability, dynamic color toggle optional).
- **Architecture:** Clean **MVVM** (`ViewModel` + `StateFlow` / `collectAsStateWithLifecycle` + Repository pattern + Jetpack Navigation Compose with a 4-tab Bottom Navigation Bar).
- **Local Persistence:** **Room (SQLite)** local database (`@Database`, `@Entity`, `@Dao` returning `Flow<...>`).
- **First-Launch Database Seeding:** Use a dedicated `SeedData.kt` module triggered once on initial database creation (or via a repository initialization check inside a coroutine) so the app opens **immediately pre-populated** with:
  1. The user profile for **`freddy.j.pinto.a@gmail.com`**.
  2. Initial body weight (`62.0 kg`) and measurement schema.
  3. The full **12-Week Upper/Lower Split Program** (4 sessions/week = 48 total sessions, including Weeks 4 & 8 Deload prescriptions).
  4. **All 11 completed historical workout sessions** (Weeks 1–3) migrated from the spreadsheet so that **`Week 3 — Lower B`** is queued up as the next active workout.
- **Timer Resilience:** Implement all workout/rest countdown timers using wall-clock target timestamps (`endTimeEpochMillis - System.currentTimeMillis()`) rather than naive delay loops, so locking the phone or switching to YouTube never freezes or drifts the rest timer. Trigger haptic vibration (`Vibrator` / `HapticFeedback`) and a subtle tone when a rest timer reaches `00:00`.

> [!IMPORTANT]
> Keep code modular across well-structured packages (`data/local`, `data/seed`, `domain/model`, `ui/dashboard`, `ui/workout`, `ui/log`, `ui/profile`, `ui/guide`) so no single Kotlin file becomes overly large or truncated.

---

## 2. Core Feature 1 — Guided Live Workout Session Flow

When the user taps **"Start Workout"** on a scheduled session (e.g., Monday `Upper A`, Tuesday `Lower A`, Thursday `Upper B`, or Friday `Lower B`), launch a full-screen, distraction-free **Active Workout Player** following this exact state machine:

```mermaid
stateDiagram-v2
    [*] --> WarmUp: Start Session (Upper or Lower)
    WarmUp --> PostWarmUpRest: Complete Warm-Up
    PostWarmUpRest --> ActiveSet: Rest Ends or Skip Rest
    ActiveSet --> InterSetRest: Finish Set (Sets 1 to N-1)
    InterSetRest --> ActiveSet: Log Set Reps & Start Next Set
    ActiveSet --> FinalSetRest: Finish Final Set (Set N of N)
    FinalSetRest --> ActiveSet: Log Final Set Reps + RIR + Notes (Next Exercise)
    FinalSetRest --> WorkoutSummary: Log Final Set Reps + RIR + Notes (Last Exercise Done)
    WorkoutSummary --> [*]
```

### Step-by-Step Workout Player Behavior

1. **Step 1 — Warm-Up Video & Timer (Auto-matched by Session Type):**
   - **For `Upper A` and `Upper B`:** Load **"3 MIN Upper Body Warm Up"**
     - YouTube URL: `https://youtu.be/UkBW7QgqzaU?si=h8WqzNf9v1sEIKQ-` (Video ID: `UkBW7QgqzaU`)
   - **For `Lower A` and `Lower B`:** Load **"3 MIN Lower Body Warm-Up"**
     - YouTube URL: `https://youtu.be/Kx9G58FGeNI?si=U5LplfFxH-ntOCEP` (Video ID: `Kx9G58FGeNI`)
   - Embed an in-app player (`WebView` configured with `JavaScriptEnabled = true`, `domStorageEnabled = true`, `mediaPlaybackRequiresUserGesture = false` loading `https://www.youtube-nocookie.com/embed/{VIDEO_ID}?playsinline=1&rel=0`, or `android-youtube-player`) **AND** always provide an **"Open in YouTube App"** button (`Intent(Intent.ACTION_VIEW, Uri.parse(url))`) as a guaranteed fallback, alongside an optional on-screen `03:00` warm-up timer and a **"Complete Warm-Up"** button.

2. **Step 2 — Post-Warm-Up Rest:**
   - Starts a transition rest countdown timer (default `60s`, adjustable via `-15s`, `+15s`, and `Skip Rest`).
   - Previews **Exercise 1** (name, prescribed sets × rep range, coaching cue, and previous session's load & set reps) and lets the user confirm or adjust today's **Load / Backpack Weight (kg)** (pre-filled from their last completed session for that exercise).

3. **Step 3 — Active Exercise Set (`Set S of TotalSets`):**
   - Shows Exercise Name, `Set S of TotalSets`, Prescribed Target (`e.g., 8–15 reps`, `8–12 reps per leg`, or `30–60 sec`), current **Backpack Load (`kg`)**, Target RIR (`1–3 RIR`, or `3–4 RIR` during Deload Weeks 4 & 8), and technical form cue.
   - **Special Support for Timed Exercises (`Plank`):** Include an integrated **Start/Stop Set Timer** (`30–60s`) right inside the active set card so the user can time their plank hold directly in the app and auto-fill the elapsed seconds.
   - Primary CTA: **"Finish Set {S} & Rest"**.

4. **Step 4A — Inter-Set Rest & Rep Logging (After Sets `1` through `TotalSets - 1`):**
   - Automatically starts the **Rest Countdown Timer** using the exercise's default/previous rest duration:
     - **Compound exercises:** `120–180 sec` (default `120s`, or `180s` for Pull-ups, Chin-ups, Assisted pistol squats, and Backpack Romanian deadlifts).
     - **Isolation / Core exercises:** `60–120 sec` (default `60s`).
     - Include `-15s`, `+15s`, and `Skip Rest` controls.
   - **While the rest timer counts down**, display an inline **"Log Set {S}"** input panel right on the rest screen:
     - Large `-` / `+` stepper buttons and direct numeric input for **Completed Repetitions** (or **Seconds** for `Plank`), pre-filled with the target or last session's reps for quick one-tap confirmation.
     - Editable **Load / Backpack (`kg`)**.
   - Primary CTA: **"Start Set {S + 1}"** (saves Set `{S}` immediately).

5. **Step 4B — Final-Set Rest & Full Exercise Wrap-Up (After Set `TotalSets`):**
   - When the user finishes the **last set** of an exercise, immediately start the **Rest Countdown Timer** before the next exercise AND display the **Final Set & Exercise Wrap-Up Card** on the rest screen so the user logs:
     1. **Final Set Repetitions** (or **Seconds** for `Plank`) via `-` / `+` stepper.
     2. **RIR (Reps in Reserve)** for the exercise via quick-select chips (`0`, `1`, `2`, `3`, `4`).
     3. **Comments / Technical Notes** text field (showing the week's programmed cue as placeholder/default and letting the user type or append their own session feedback).
     4. Live computed **Double Progression Status Badge** (see Section 4).
   - Persist the completed exercise row immediately to Room DB.
   - Primary CTA: **"Start Next Exercise: {NextExerciseName}"** (or **"Finish & Save Workout"** after the last exercise of the session).

6. **Step 5 — Workout Complete Summary:**
   - Displays session duration, total sets completed, total volume (reps), average actual RIR, exercises that unlocked **`Increase Load!`** for next week, and an optional **Weekly Observation** note.
   - Marks that session (`Upper A`, `Lower A`, `Upper B`, or `Lower B`) as completed for that week in the 12-Week Adherence table.

---

## 3. Core Feature 2 — User Profile, Body Measurements & Nutrition Calculator

### Preloaded User Profile
- **Full Name:** `Freddy Pinto`
- **Email:** `freddy.j.pinto.a@gmail.com`
- **Program:** `12-Week Calisthenics & Weighted Backpack Hypertrophy`
- **Units:** Metric (`kg` for weight/load, `cm` for body measurements, `sec` for rest/planks).

### Body Weight & Circumference Tracker (Inside Profile Screen)
Allow logging, editing, and deleting dated body measurement entries with the following 5 metrics + optional notes:
1. **Body Weight (`kg`)** — *Preload initial entry on `2026-12-07` with `weightKg = 62.0`* (circumference fields initially null/unrecorded so the user can log their baseline measurements right away).
2. **Waist (`cm`)**
3. **Chest (`cm`)**
4. **Upper Arm (`cm`)**
5. **Thigh (`cm`)**

Display:
- **Current Metrics Summary Grid** showing the latest value for Weight, Waist, Chest, Upper Arm, and Thigh, plus the delta (`+ / -`) compared to the earliest logged measurement.
- **Interactive Trend Chart** (Compose `Canvas` line chart) selectable across `Body Weight`, `Waist`, `Chest`, `Upper Arm`, and `Thigh`.
- **Measurement History List** with add/edit bottom sheet.

### Dynamic Hypertrophy Nutrition Calculator
Automatically compute daily nutrition targets from the user's **latest logged Body Weight (`W` in kg)** (at `62.0 kg`, values match the spreadsheet):
- **Minimum Protein (`1.6 g/kg`):** `W * 1.6` (`99.2 g/day` at 62 kg)
- **Optimal Protein (`1.8 g/kg`):** `W * 1.8` (`111.6 g/day` at 62 kg)
- **Max Effective Protein (`2.2 g/kg`):** `W * 2.2` (`136.4 g/day` at 62 kg)
- **Suggested Caloric Surplus:** `+150 to +300 kcal/day` above maintenance
- **Daily Hydration Target:** `ROUND(W * 0.038, 1)` Liters/day (`2.4 L/day` at 62 kg; `35–40 ml/kg`)
- **Sleep & Meal Guidelines:** `7–9 hours/night` • Distribute protein across `3–5 meals/day` (`25–40 g` protein/meal).

---

## 4. Program Logic, Periodization & Double Progression Rules

### Weekly Schedule (4 Training Days / Week)
- **Monday — `Upper A` (Upper-Body Strength):** Chest, Back, Shoulders, Arms (`45–70 min`)
- **Tuesday — `Lower A` (Quads & Glutes):** Quads, Glutes, Hamstrings, Calves, Core (`45–70 min`)
- **Wednesday — `Rest / Active Recovery`:** Light walk, stretching, joint mobility (`30 min`)
- **Thursday — `Upper B` (Upper-Body Hypertrophy):** Chest, Back, Lateral/Rear Delts, Arms (`45–70 min`)
- **Friday — `Lower B` (Posterior Chain & Core):** Hamstrings, Glutes, Legs, Core (`45–70 min`)
- **Saturday & Sunday — `Recovery & Planning`:** Muscle/joint regeneration, review weekly logs, prepare backpack loads.

### 12-Week Periodization & Deload Blocks
| Weeks | Phase / Block | Main Objective | Target RIR & Volume Rule |
| :--- | :--- | :--- | :--- |
| **Weeks 1–3** | `Block 1: Base` | Establish technique and baseline marks | RIR `2–3` (1–3 general). Controlled 2s eccentric, calibrate backpack weights. |
| **Week 4** | `Deload 1` | Reduce accumulated CNS fatigue | RIR `3–4`. **Reduce working sets by ~40–50%**, `0 kg` / light loads, avoid failure. |
| **Weeks 5–7** | `Block 2: Progression` | Increase reps and overload | RIR `1–2`. Reach upper rep ceiling across all sets before adding load. |
| **Week 8** | `Deload 2` | Consolidate adaptations & dissipate fatigue | RIR `3–4`. **Reduce working sets by ~40–50%**, strict form, no PRs. |
| **Weeks 9–11** | `Block 3: Intensification` | Maximum mechanical difficulty and load | RIR `1–2`. Higher demand on weighted push-ups, pull-ups, squats, and RDLs. |
| **Week 12** | `Final Evaluation` | Measure 12-week cycle progress | RIR `1`. Technical rep evaluation and cycle comparison vs. Week 1. |

### Double Progression Status Formula (Exact Spreadsheet Logic)
For every exercise row with prescribed `setsCount` and `repRange` (`minReps..maxReps`):
1. If total logged reps/seconds across sets == `0` → **`Pending`** (`⏳ Pending`)
2. Else if the week's phase contains `"Deload"` (Weeks 4 & 8) → **`Active Deload`** (`🔄 Active Deload`)
3. Else if **all prescribed sets** (`Set 1 .. Set N`) are `>= maxReps` (the upper limit of the prescribed rep/time range) → **`Increase Load!`** (`🚀 Increase Load!` — user should increase backpack resistance slightly next session and return toward `minReps`)
4. Else → **`Progress Reps`** (`📈 Progress Reps` — keep current weight and aim to add repetitions next session).

---

## 5. Exercise Prescriptions (Standard Weeks vs. Deload Weeks 4 & 8)

### `Upper A` — Monday (Upper-Body Strength)
| Order | Exercise | Type | Standard Sets × Range (Wks 1–3, 5–7, 9–12) | Deload Sets × Range (Wks 4 & 8) | Default Rest |
| :---: | :--- | :--- | :---: | :---: | :---: |
| 1 | `Weighted or decline push-ups` | Compound | `4 × 8-15` | `2 × 8-12` | `120s` |
| 2 | `Pull-ups` | Compound | `4 × 6-12` | `2 × 6-10` | `180s` |
| 3 | `Pike push-ups` | Compound | `3 × 8-12` | `2 × 8-10` | `120s` |
| 4 | `Inverted rows` | Compound | `3 × 8-15` | `2 × 8-12` | `120s` |
| 5 | `Backpack biceps curls` | Isolation | `2 × 10-15` | `1 × 10-12` | `60s` |
| 6 | `Resistance-band triceps extensions` | Isolation | `2 × 10-20` | `1 × 10-15` | `60s` |

### `Lower A` — Tuesday (Quadriceps & Glutes)
| Order | Exercise | Type | Standard Sets × Range (Wks 1–3, 5–7, 9–12) | Deload Sets × Range (Wks 4 & 8) | Default Rest |
| :---: | :--- | :--- | :---: | :---: | :---: |
| 1 | `Bulgarian split squats` *(per leg)* | Compound | `4 × 8-12` | `2 × 8-10` | `120s` |
| 2 | `Backpack squats` | Compound | `3 × 10-15` | `2 × 10-12` | `120s` |
| 3 | `Sliding hamstring curls` | Accessory | `3 × 8-15` | `2 × 8-10` | `60s` |
| 4 | `Single-leg glute bridges` *(per leg)* | Accessory | `3 × 10-15` | `2 × 10-12` | `60s` |
| 5 | `Single-leg calf raises` *(per leg)* | Isolation | `4 × 12-20` | `2 × 12-15` | `60s` |
| 6 | `Reverse crunches` | Core | `3 × 12-20` | `2 × 10-15` | `60s` |

### `Upper B` — Thursday (Upper-Body Hypertrophy)
| Order | Exercise | Type | Standard Sets × Range (Wks 1–3, 5–7, 9–12) | Deload Sets × Range (Wks 4 & 8) | Default Rest |
| :---: | :--- | :--- | :---: | :---: | :---: |
| 1 | `Feet-elevated weighted push-ups` | Compound | `3 × 8-12` | `2 × 8-10` | `120s` |
| 2 | `Chin-ups` | Compound | `3 × 6-12` | `2 × 6-8` | `180s` |
| 3 | `Inverted rows` | Compound | `3 × 10-15` | `2 × 8-10` | `120s` |
| 4 | `Diamond push-ups` | Compound | `3 × 8-15` | `2 × 8-10` | `120s` |
| 5 | `Resistance-band lateral raises` | Isolation | `3 × 12-20` | `2 × 10-12` | `60s` |
| 6 | `Inverted face pulls` | Isolation | `3 × 12-20` | `2 × 10-12` | `120s` |
| 7 | `Backpack biceps curls` | Isolation | `2 × 10-15` | `1 × 10-12` | `60s` |

### `Lower B` — Friday (Hamstrings, Posterior Chain & Core)
| Order | Exercise | Type | Standard Sets × Range (Wks 1–3, 5–7, 9–12) | Deload Sets × Range (Wks 4 & 8) | Default Rest |
| :---: | :--- | :--- | :---: | :---: | :---: |
| 1 | `Assisted pistol squats` *(per leg)* | Compound | `3 × 6-10` | `2 × 6-8` | `180s` |
| 2 | `Backpack Romanian deadlifts` | Compound | `4 × 10-15` | `2 × 10-12` | `180s` |
| 3 | `Reverse lunges` *(per leg)* | Compound | `3 × 10-12` | `2 × 8-10` | `120s` |
| 4 | `Sliding hamstring curls` | Accessory | `3 × 8-15` | `2 × 8-10` | `60s` |
| 5 | `Single-leg calf raises` *(per leg)* | Isolation | `4 × 12-20` | `2 × 12-15` | `60s` |
| 6 | `Plank` *(timed in seconds)* | Core (Timed) | `3 × 30-60 sec` | `2 × 30-40 sec` | `60s` |

---

## 6. Exact Historical Records to Preload into Room Database

Pre-seed all 12 weeks of program slots, marking the following **11 sessions completed** (`22.9%` overall adherence, `2` perfect `4/4` weeks, `37` sessions remaining) and leaving **Week 3 — `Lower B`** through **Week 12** pending.

### A. Weekly Adherence Log Seed (`12 Weeks`)
- **Week 1** (`Block 1: Base`, Start `2026-12-07`): Upper A = `true`, Lower A = `true`, Upper B = `true`, Lower B = `true` | Note: `"Initial calibration of backpack weights and strict technique"`
- **Week 2** (`Block 1: Base`, Start `2026-12-16`): Upper A = `true`, Lower A = `true`, Upper B = `true`, Lower B = `true` | Note: `"Consolidation of baseline repetitions with good execution"`
- **Week 3** (`Block 1: Base`, Start `2026-12-24`): Upper A = `true`, Lower A = `true`, Upper B = `true`, Lower B = `false` | Note: `"Aiming for upper rep limit before deload"`
- **Week 4** (`Deload 1`): All `false` | Note: `"Sets reduced by 50%, light loads, RIR 3-4"`
- **Week 5** (`Block 2: Progression`): All `false` | Note: `"Restart with renewed energy; rep increase"`
- **Week 6** (`Block 2: Progression`): All `false` | Note: `"Maintain RIR 1-2 on key exercises without going to failure"`
- **Week 7** (`Block 2: Progression`): All `false` | Note: `"Consolidate backpack load increase if reps were completed"`
- **Week 8** (`Deload 2`): All `false` | Note: `"Second strategic deload; dissipate joint fatigue"`
- **Week 9** (`Block 3: Intensification`): All `false` | Note: `"Increase mechanical difficulty and weight on pull-ups and push-ups"`
- **Week 10** (`Block 3: Intensification`): All `false` | Note: `"Maximum focus on intensity and movement quality for legs"`
- **Week 11** (`Block 3: Intensification`): All `false` | Note: `"Volume and load peak of the hypertrophy cycle"`
- **Week 12** (`Final Evaluation`): All `false` | Note: `"Technical rep test and overall program review"`

### B. Completed `Upper A` Logs (Weeks 1–3 • 590 Total Reps)
| Week | Date | Exercise | Load (kg) | Set 1 | Set 2 | Set 3 | Set 4 | Rest (s) | RIR | Notes |
| :---: | :---: | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :--- |
| 1 | `2026-12-07` | Weighted or decline push-ups | 0 | 15 | 15 | 15 | 15 | 60 | 2 | Securely fitted backpack with books, lower chest close to floor, avoid bouncing |
| 1 | `2026-12-07` | Pull-ups | 0 | 6 | 6 | 4 | 3 | 180 | 1 | Full controlled range of motion. If 12 become easy, add backpack resistance |
| 1 | `2026-12-07` | Pike push-ups | 0 | 12 | 10 | 8 | - | 60 | 1 | Progress toward elevated-feet pike push-ups as shoulder strength improves |
| 1 | `2026-12-07` | Inverted rows | 0 | 12 | 10 | 8 | - | 60 | 1 | Keep body straight, pull chest toward low bar or suspension trainer |
| 1 | `2026-12-07` | Backpack biceps curls | 8 | 15 | 15 | - | - | 60 | 2 | Elbows fixed at sides, controlled eccentric lowering |
| 1 | `2026-12-07` | Resistance-band triceps extensions | 4 | 20 | 17 | - | - | 60 | 1 | Full extension, lock out elbows at end without swinging |
| 2 | `2026-12-16` | Weighted or decline push-ups | 4 | 15 | 12 | 10 | 10 | 120 | 2 | Maintain 2-0-1 tempo without hips sagging |
| 2 | `2026-12-16` | Pull-ups | 0 | 6 | 6 | 5 | 4 | 180 | 1 | Chin above bar with brief pause |
| 2 | `2026-12-16` | Pike push-ups | 0 | 12 | 12 | 10 | - | 120 | 2 | Keep hips high and head between arms |
| 2 | `2026-12-16` | Inverted rows | 0 | 12 | 10 | 9 | - | 120 | 1 | Squeeze shoulder blades 1s at top of pull |
| 2 | `2026-12-16` | Backpack biceps curls | 8 | 15 | 15 | - | - | 60 | 1 | Pack books tightly to prevent swinging |
| 2 | `2026-12-16` | Resistance-band triceps extensions | 8 | 15 | 12 | - | - | 60 | 3 | Elbows tucked at sides without flaring |
| 3 | `2026-12-24` | Weighted or decline push-ups | 4 | 15 | 12 | 9 | 8 | 120 | 2 | Aim for upper rep limit before deload |
| 3 | `2026-12-24` | Pull-ups | 0 | 6 | 6 | 6 | 6 | 180 | 1 | Maintain RIR 2; do not go to technical failure |
| 3 | `2026-12-24` | Pike push-ups | 0 | 12 | 12 | 12 | - | 120 | 2 | Try elevating feet on a low step or cushion |
| 3 | `2026-12-24` | Inverted rows | 0 | 15 | 12 | 8 | - | 120 | 2 | Continuous tension in lats and mid-traps |
| 3 | `2026-12-24` | Backpack biceps curls | 10 | 10 | 10 | - | - | 60 | 2 | Maximum muscle pump in the upper rep range |
| 3 | `2026-12-24` | Resistance-band triceps extensions | 8 | 20 | 15 | - | - | 60 | 2 | 1-second isometric pause at full extension |

### C. Completed `Lower A` Logs (Weeks 1–3 • 825 Total Reps)
| Week | Date | Exercise | Load (kg) | Set 1 | Set 2 | Set 3 | Set 4 | Rest (s) | RIR | Notes |
| :---: | :---: | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :--- |
| 1 | `2026-12-09` | Bulgarian split squats | 0 | 12 | 10 | 8 | 8 | 60 | 1 | Use backpack for additional resistance, control descent and maintain balance (per leg) |
| 1 | `2026-12-09` | Backpack squats | 8 | 15 | 15 | 15 | - | 60 | 4 | Hold loaded backpack against chest, comfortable controlled depth |
| 1 | `2026-12-09` | Sliding hamstring curls | 0 | 15 | 12 | 10 | - | 60 | 2 | Heels on towels or sliders on smooth floor, extend and curl legs slowly |
| 1 | `2026-12-09` | Single-leg glute bridges | 0 | 15 | 15 | 15 | - | 60 | 2 | 1s pause at top squeezing glute, level hips (per leg) |
| 1 | `2026-12-09` | Single-leg calf raises | 0 | 20 | 20 | 20 | 20 | 60 | 4 | 1-2s pause at maximum stretch and top contraction (per leg) |
| 1 | `2026-12-09` | Reverse crunches | 0 | 12 | 12 | 12 | - | 60 | 1 | Lift pelvis off floor without leg momentum, abdominal control |
| 2 | `2026-12-17` | Bulgarian split squats | 0 | 12 | 12 | 12 | 12 | 120 | 2 | Torso slightly leaned forward for greater glute activation |
| 2 | `2026-12-17` | Backpack squats | 10 | 12 | 12 | 10 | - | 120 | 2 | Knees aligned with toes, parallel depth |
| 2 | `2026-12-17` | Sliding hamstring curls | 0 | 15 | 15 | 15 | - | 60 | 1 | Keep hips elevated throughout the curl |
| 2 | `2026-12-17` | Single-leg glute bridges | 4 | 12 | 12 | 10 | - | 60 | 1 | Drive hard through heel without hyperextending lower back |
| 2 | `2026-12-17` | Single-leg calf raises | 4 | 20 | 17 | 16 | 14 | 60 | 1 | Lightly touch wall for balance only |
| 2 | `2026-12-17` | Reverse crunches | 0 | 15 | 15 | 12 | - | 60 | 2 | Exhale while lifting pelvis, curling lumbar spine |
| 3 | `2026-12-26` | Bulgarian split squats | 8 | 12 | 12 | 12 | 12 | 120 | 2 | Aim for upper limit (12 reps) on both legs |
| 3 | `2026-12-26` | Backpack squats | 10 | 15 | 15 | 15 | - | 120 | 2 | Approach 15 repetitions with RIR 2 |
| 3 | `2026-12-26` | Sliding hamstring curls | 0 | 15 | 15 | 15 | - | 60 | 3 | 3-second eccentric phase to stimulate hamstrings |
| 3 | `2026-12-26` | Single-leg glute bridges | 10 | 12 | 10 | 10 | - | 60 | 2 | Add light book on pelvis if very easy |
| 3 | `2026-12-26` | Single-leg calf raises | 4 | 20 | 17 | 16 | 15 | 60 | 0 | Try reaching 20 reps on the first set |
| 3 | `2026-12-26` | Reverse crunches | 0 | 12 | 12 | 12 | - | 60 | 1 | 1-second pause with pelvis elevated |

### D. Completed `Upper B` Logs (Weeks 1–3 • 693 Total Reps)
| Week | Date | Exercise | Load (kg) | Set 1 | Set 2 | Set 3 | Rest (s) | RIR | Notes |
| :---: | :---: | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :--- |
| 1 | `2026-12-10` | Feet-elevated weighted push-ups | 0 | 12 | 10 | 8 | 60 | 1 | Elevate feet on stable platform, add backpack resistance when appropriate |
| 1 | `2026-12-10` | Chin-ups | 0 | 6 | 5 | 4 | 180 | 1 | Underhand grip, avoid swinging, extra stimulus for biceps and lats |
| 1 | `2026-12-10` | Inverted rows | 0 | 12 | 10 | 8 | 180 | 1 | Vary to slightly wider overhand grip to emphasize upper back |
| 1 | `2026-12-10` | Diamond push-ups | 0 | 12 | 10 | 8 | 60 | 1 | Hands together under sternum, elbows tucked to torso (triceps/chest) |
| 1 | `2026-12-10` | Resistance-band lateral raises | 8 | 20 | 18 | 15 | 60 | 1 | Elbows slightly bent, raise arms to shoulder height |
| 1 | `2026-12-10` | Inverted face pulls | 0 | 12 | 10 | 8 | 60 | 1 | Pull toward face with elbows elevated (rear delts and traps) |
| 1 | `2026-12-10` | Backpack biceps curls | 8 | 15 | 15 | - | 60 | 2 | Focus on continuous tension and pump at end of session |
| 2 | `2026-12-20` | Feet-elevated weighted push-ups | 0 | 12 | 12 | 12 | 120 | 3 | Align hips with back, avoid arching lower back |
| 2 | `2026-12-20` | Chin-ups | 0 | 6 | 6 | 6 | 180 | 0 | Pull until chest nearly touches bar, no swinging |
| 2 | `2026-12-20` | Inverted rows | 0 | 10 | 10 | 10 | 180 | 0 | 1-second pause at top to squeeze shoulder blades |
| 2 | `2026-12-20` | Diamond push-ups | 0 | 15 | 15 | 12 | 60 | 3 | Control 2-second descent, powerful push |
| 2 | `2026-12-20` | Resistance-band lateral raises | 8 | 20 | 15 | 12 | 60 | 3 | No body momentum, pure deltoid isolation |
| 2 | `2026-12-20` | Inverted face pulls | 0 | 12 | 10 | 10 | 120 | 0 | External rotation at the end of the pull |
| 2 | `2026-12-20` | Backpack biceps curls | 10 | 15 | 12 | - | 60 | 3 | Keep backpack snug against body |
| 3 | `2026-12-28` | Feet-elevated weighted push-ups | 4 | 12 | 12 | 12 | 60 | 1 | Aim to complete 12 reps on all 3 sets before deload |
| 3 | `2026-12-28` | Chin-ups | 0 | 6 | 6 | 6 | 180 | 1 | Strict form with RIR 2; do not swing legs |
| 3 | `2026-12-28` | Inverted rows | 0 | 15 | 12 | 10 | 120 | 2 | Increase reps toward the 15-rep limit |
| 3 | `2026-12-28` | Diamond push-ups | 0 | 15 | 15 | 12 | 120 | 2 | Approach 15 reps per set with RIR 1-2 |
| 3 | `2026-12-28` | Resistance-band lateral raises | 8 | 15 | 15 | 12 | 60 | 2 | Try reaching 20 reps on 1st set while keeping form |
| 3 | `2026-12-28` | Inverted face pulls | 0 | 15 | 15 | 12 | 120 | 2 | Maintain 2-second sustained tension at peak |
| 3 | `2026-12-28` | Backpack biceps curls | 10 | 15 | 11 | - | 60 | 0 | Full pump before Week 4 rest |

### E. Completed `Lower B` Logs (Weeks 1–2 • 786 Total Volume; Week 3 Pending Next!)
| Week | Date | Exercise | Load (kg) | Set 1 | Set 2 | Set 3 | Set 4 | Rest (s) | RIR | Notes |
| :---: | :---: | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :--- |
| 1 | `2026-12-13` | Assisted pistol squats | 0 | 6 | 6 | 6 | - | 60 | 1 | Hold door frame or post for balance (per leg) |
| 1 | `2026-12-13` | Backpack Romanian deadlifts | 50 | 15 | 15 | 15 | 15 | 180 | 1 | Push hips back, neutral spine, feel hamstring stretch |
| 1 | `2026-12-13` | Reverse lunges | 0 | 10 | 12 | 12 | - | 60 | 2 | Controlled step back, back knee lightly grazes floor (per leg) |
| 1 | `2026-12-13` | Sliding hamstring curls | 0 | 8 | 15 | 10 | - | 60 | 1 | Controlled slide with towels or socks on smooth floor |
| 1 | `2026-12-13` | Single-leg calf raises | 0 | 20 | 20 | 20 | 20 | 60 | 4 | Full range with 1-2s pause at top (per leg) |
| 1 | `2026-12-13` | Plank *(seconds)* | 0 | 60 | 60 | 60 | - | 60 | 1 | Keep abs and glutes braced, flat back without arching (sec) |
| 2 | `2026-12-22` | Assisted pistol squats | 0 | 10 | 10 | 6 | - | 180 | 2 | Reduce grip support for greater leg effort |
| 2 | `2026-12-22` | Backpack Romanian deadlifts | 53 | 12 | 12 | 10 | 10 | 180 | 3 | Knees slightly unlocked but fixed, pure hip hinge |
| 2 | `2026-12-22` | Reverse lunges | 8 | 12 | 12 | 12 | - | 120 | 1 | Keep torso steady, avoid lateral swaying |
| 2 | `2026-12-22` | Sliding hamstring curls | 0 | 15 | 15 | 15 | - | 60 | 3 | Keep pelvis elevated throughout entire range |
| 2 | `2026-12-22` | Single-leg calf raises | 4 | 20 | 16 | 15 | 14 | 60 | 0 | Lower heel completely for maximum stretch |
| 2 | `2026-12-22` | Plank *(seconds)* | 0 | 60 | 60 | 45 | - | 60 | 0 | Aim for 45-50 seconds keeping scapular alignment |

For **Week 3 — `Lower B`** (the next pending session), preload these coaching cues on the uncompleted rows:
- `Assisted pistol squats`: *"Aim to complete 10 reps before deload"*
- `Backpack Romanian deadlifts`: *"Approach 15-rep ceiling with impeccable form"*
- `Reverse lunges`: *"Hold light backpack at chest if 12 reps are easy"*
- `Sliding hamstring curls`: *"Aim for 12-15 reps per set"*
- `Single-leg calf raises`: *"Reach 20 calf reps with RIR 1-2"*
- `Plank`: *"Hold full 60 seconds on first set"*

For **Weeks 4–12**, automatically generate the uncompleted exercise slots for all 4 sessions using the phase rules and deload set/rep tables above, carrying forward the user's latest completed load (`kg`) as the default suggested load (except during Deload Weeks 4 & 8, which default to `0 kg` / light load).

---

## 7. App Navigation & Screen Specifications

Provide a clean **4-tab Material 3 Bottom Navigation Bar**:

1. **`Today` (Dashboard & Quick Start):**
   - Header greeting Freddy (`freddy.j.pinto.a@gmail.com`) + current cycle badge (`Week 3 of 12 • Block 1: Base`).
   - Top KPI row: `11 / 48 Sessions` • `22.9% Adherence` • `2 Perfect Weeks` • `37 Remaining`.
   - Highlighted **"Next Scheduled Workout"** hero card (`Week 3 • Friday — Lower B: Posterior Chain & Core`) with a prominent **"Start Guided Workout"** button (and an option to pick any other session/week to start or resume).
   - Weekly Mon–Sun Split Strip showing completed checkmarks (`Upper A ✅`, `Lower A ✅`, `Rest`, `Upper B ✅`, `Lower B ⏳`).

2. **`Training Log` (Full Spreadsheet Replacement):**
   - Top segmented tabs: `Weekly Log` | `Upper A` | `Lower A` | `Upper B` | `Lower B`.
   - **`Weekly Log` view:** Interactive 12-week checklist table with adherence %, phase badge, status (`Complete`, `In Progress`, `Pending`), editable weekly observations, and per-routine progress bars (`Upper A: 3/12`, `Lower A: 3/12`, `Upper B: 3/12`, `Lower B: 2/12`).
   - **`Upper A` / `Lower A` / `Upper B` / `Lower B` views:** Week filter chips (`All`, `W1`..`W12`), summary KPI cards (`Total Sets Logged`, `Total Volume`, `Ready to Increase Load`, `Avg RIR`), and detailed exercise log cards showing Date, Load (`kg`), Set 1–4 reps, Total, Rest (`s`), RIR, Double Progression badge (`🚀 Increase Load!`, `📈 Progress Reps`, `🔄 Active Deload`, `⏳ Pending`), and Notes. Tapping any row opens an **Edit Exercise Log** bottom sheet for manual edits at any time.

3. **`Guide & Analytics` (Progression Charts, Nutrition & Equipment):**
   - Exercise progression chart (filter by exercise to visualize total volume and backpack load `kg` across weeks).
   - Interactive **Hypertrophy Nutrition Calculator** synced to latest Profile body weight.
   - **Program Guide & Equipment Checklist:** RIR & Double Progression reference from the program + interactive 6-item Home Equipment Checklist (`Pull-up bar`, `Resistance bands`, `Sturdy backpack with books/weights`, `Floor sliders`, `Low bar or suspension trainer`, `Stopwatch / mobile app` — all 6 pre-checked `true`).

4. **`Profile` (User Account, Body Weight & Circumference Measurements, Backup):**
   - Profile card for **Freddy Pinto** (`freddy.j.pinto.a@gmail.com`).
   - **Body Weight & Measurements Section:** Log and visualize **Weight (`kg`)**, **Waist (`cm`)**, **Chest (`cm`)**, **Upper Arm (`cm`)**, and **Thigh (`cm`)** with date picker, delta badges, trend charts, and full history list.
   - **Export / Backup Data:** Button to export all workout logs and body measurements as JSON/CSV via Android's native `Intent.ACTION_SEND` share sheet.
