# Fork changelog

Changes on the `personal` branches that are not in upstream's 0.51.01.16 release, newest first. Commit ids are short
SHAs in the named repo. "Upstream PR" means the fix was taken from a MegaMek pull request before it shipped; the commit
message records which one and whether it was open or merged at the time.

## 2026-12-11

### Paid training cycles

A three-month training cycle the unit pays for between contracts, offered on the 1st of each month. Training teams
train every week for the term; better hiring halls and academies raise how far trainees can go, and academies cut the
fee. Off by default (**Education → Training Cycles**). Design and tables: [training-cycle.md](training-cycle.md).

- Unit tests cover offers, fees, the term, interruptions and the saved value. The offer dialog and a full game
  month have not been run by hand.

### Advanced special-operations schools

Four new Training Battalion v3 schools that teach past Green, 270 days each: Ranger School (Veteran), Mek Aces School,
Advanced Flight School, and Advanced Technical and Medical School (all Regular). Data only: the taught level is the
academy's base skill level, so no code changed. There is no prerequisite check, so any 16-year-old can enrol; the cost is
time and a harder graduation roll. Details: [training-battalion-v3.md](training-battalion-v3.md).

- Checked by loading the file through MekHQ's academy loader: all 19 academies load and every course skill is recognized.
  The taught level is from reading the code, not a game run.
- Install note: copy the XML into the game's own `data/universe/academies/` folder. The `userdata/` folder only works
  if the User Files Directory setting points at it.

### Trainer professions use the skills they teach

Mek Range Instructor is now judged on Gunnery/Mek and Training (was Leadership). Astech Trainer is now judged on
Astech and Training (was Tech/Mek). Both role descriptions are about teaching.

- mekhq: `86b9a25e94`

### Training Battalion v3 academy set

A custom set of unit-run academies (15 schools, pre-16 through Officer School) for training the unit's own people.
Post-16 schools take anyone 16 or older and teach to Green; tech courses teach the full specialist tech skill set, so
graduates can do every repair a hired tech can. It's a data file, not code: copy
[academies/Training Battalion v3.xml](<academies/Training Battalion v3.xml>) into the install's
`data/universe/academies/` folder (or `userdata/` if the User Files Directory setting points there). Design and course list: [training-battalion-v3.md](training-battalion-v3.md).

- Checked by loading it through MekHQ's academy loader: all 15 academies load and every course skill is recognized.

### Training teams keep training between contracts

Combat teams assigned to Training keep training while the unit is idle on a planet with a hiring hall: less often than
on a contract, capped at Green or Regular by the hall, for a facility fee per trainee. Off by default; turn it on with
**Campaign Options → Education → Off-Contract Training**. Design and rules: [off-contract-training.md](off-contract-training.md).

- mekhq: `a3069baa77`
- Tests: `OffContractTrainingTest`.

### New recruits take up the campaign's rank system

Anyone hired into the campaign is moved onto the campaign's rank system and keeps their rank level where that system
has a rank there. Applicants from the personnel market were arriving with their home faction's ranks (often SLDF).
Prisoners keep their own faction's ranks.

- mekhq: `f50ac0f63d`
- Tests: `RecruitRankSystemTest` (a hired recruit switches; a prisoner does not).

### Enemy bots retreat when they are losing

An enemy force that can see it is losing withdraws by one map edge instead of fighting to the last unit. Off by
default; turn it on with **Campaign Options → StratCon → Enemy Forces Retreat When Losing**. Design, rules and test
results: [bot-retreat.md](bot-retreat.md).

- megamek: `b2ddd2d696` (decision, log only), `4c602b2258` (the retreat itself), `f7252ae4e3` (bot-vs-bot test tool
  counted survivors after the board was cleared)
- mekhq: `b81960f32a` (campaign option), `e0191d0f93` (tests that MekHQ scores fled enemies correctly)
- mm-data: `65109b0ba6` (two lance-size test scenarios)

### Fixes taken from upstream pull requests

| Repo | Commit | Fix | Upstream PR |
|---|---|---|---|
| megamek | `a4850f8bac` | Meks with a destroyed gyro could flee the map | megamek 9942 |
| megamek | `be1ed0898c` | A Mek with a destroyed gyro could walk on without losing turns | megamek 9939 |
| megamek | `dee14c71f4` | Jumping with walk-on deployment could collapse the starting hex | megamek 9991 |
| megamek | `459805e38e` | MASC and Supercharger failures rolled their effects before the Edge reroll | megamek 9952 |
| megamek | `467dc89113` | Closing the Activate SPA window threw a NullPointerException | megamek 9949 |
| megamek | `7cabe27134` | TacOps Backward Movement can be set under Core Rules | megamek 9739 |
| mekhq | `5f1adb6d2a` | Bots come back when a mid-battle save is loaded | mekhq 11560 |
| mekhq | `c45d4cb736` | Prisoner events crashed Advance Day when nobody could respond | mekhq 11581 |
| mekhq | `3610e27125` | Wrong color tag in the cheat-death message | mekhq 11408 |

### Radio delay to the jump point

The planet view shows the one-way light-speed radio delay between the planet and its jump point. Display only.

- mekhq: `5d73f0b299`

### Personal build label, no upstream crash reporting

Builds show "Personal Build" with the version and keep revision 16, so saves from the 0.51.01.16 release open. The
Sentry crash reporting and the MegaMek team's reporting address are removed from all three programs.

- mekhq: `30e6bf6357`, `f367bc6669` (import order)
- megamek: `59315cf3ff`
- megameklab: `5eb7d4b95`
