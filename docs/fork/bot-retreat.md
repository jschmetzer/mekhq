# Enemy bots retreat when they are losing

Status: built and in the playable copy, 2026-12-11. Off by default. Tuning waits on real play.

## Why

Princess, MegaMek's bot, fights to the last unit unless a unit is crippled (Forced Withdrawal), a GM orders it off, or
the whole bot is told to flee. Real forces break off when they can see they are beaten. This is the first step toward
bots that play to goals: a losing force decides, as a force, to leave, and then leaves sensibly.

## What it does

When **Campaign Options → StratCon → Enemy Forces Retreat When Losing** is on, MekHQ gives every enemy bot force the
MegaMek behavior setting `retreatWhenLosing`. Allied bots are left alone. The setting goes on a copy, so the campaign's
saved bot settings never change. In a MegaMek scenario file the same setting is `retreatwhenlosing: true`.

### The decision

At the end of each turn the bot compares Battle Value (BV): what its side has left against what it started with, and
against the enemy units it can currently see (no peeking under double-blind). Damage lowers a unit's BV, so it works as
a measure of strength.

| Situation | Result |
|---|---|
| Lost at least 35% of its strength, **and** at 60% or less of the visible enemy's strength, **and** not gaining ground over the last 3 turns, for 2 turns in a row | Retreat |
| Lost at least 75% of its strength **and** at half the visible enemy's strength or less | Retreat at once |
| Anything else | Keep fighting |

Each point of the bot's Bravery above 5 adds 3 percentage points to the losses it accepts; each point of
Self-Preservation above 5 takes 3 away (below 5 works the other way). Once a force decides, it does not rally.

The decision is skipped for a force that is already fleeing, has been told to fall back, or is holding position.

### Leaving

- **One edge for the whole force.** The scenario's retreat edge if it sets one; otherwise the nearest edge the force
  is, on average, closer to than the enemy. It never runs through the enemy toward their side.
- **Healthy units keep firing on the way out**, artillery included. Crippled units follow the existing Forced
  Withdrawal rules.
- **A unit with no path to the edge fights on.** It is not abandoned or made to eject.
- **Units under the player's direct orders keep them.** This only matters for CASPAR, which follows unit orders.
- **One chat message** when the force breaks, naming the edge.

CASPAR inherits all of this because it is built on Princess.

### Scoring in MekHQ

No MekHQ scoring change was needed. A unit that fled is not salvage, a wreck or a kill, and it counts toward a "force
withdrawal" objective but not a "destroy" objective. Tests confirm this.

## Choices made

- **Even fights should stay close and be decided late.** In an even fight neither side can tell it is losing until
  late, and that is realistic. A rule that let one very bad turn trigger a retreat was considered and dropped because
  it would mostly make even fights end early.
- **Enemies only.** Allied bots fight on for now.
- **Off by default**, with numbers chosen to be adjusted after play.

## Test results

Bot-against-bot battles on lance-size boards, using MegaMek's scenario runner and the two scenarios in mm-data
(`PrincessEval_RetreatEven.mms`, `PrincessEval_RetreatLopsided.mms`).

**Decision only (40 battles, logging but not acting):**

| | Lopsided | Even |
|---|---|---|
| Losing side decided to retreat | 20 of 20 | 19 of 20 |
| Median strength lost when it decided | 56% | 74% |
| Rounds the battle went on afterward (median) | 16 | 22 |

No force decided to retreat while it was ahead.

**Retreat acting (20 battles), compared with the same scenarios before:**

| Losing side, per battle | Lopsided before | Lopsided after | Even before | Even after |
|---|---|---|---|---|
| Units that got away | 1.5 | 2.2 | 1.0 | 1.3 |
| Units destroyed | 2.4 | 1.7 | 2.6 | 2.4 |
| Battle length, median rounds | 36 | 29 | 37 | 32.5 |

Every one of the 21 retreat decisions picked the force's own edge. Retreating units took about 5 rounds on average to
get off the map.

**Automated tests:** 34 in MegaMek (`ForceRetreatTrackerTest`, `ForceRetreatBehaviorTest`, `BehaviorSettingsTest`) and
5 in MekHQ (`GameThreadTest`, `ResolveScenarioTrackerTest`).

## Not checked yet

- A full campaign battle played through MekHQ with the option on.
- Whether units turn back after the decision; the battle logs can't show it.
- Units whose BV is fixed in their data files look undamaged until destroyed.

## Code

- MegaMek, `megamek/src/megamek/client/bot/princess/`: `ForceRetreatTracker.java` (decision and edge choice), hooks in
  `Princess.java`, `UnitBehavior.java` and `ArtilleryTargetingControl.java`; the setting in `BehaviorSettings.java`
  and `PrincessSettingsBuilder.java`.
- MekHQ: `CampaignOption.ENEMY_RETREAT_WHEN_LOSING`; `GameThread.battleBehaviorSettings`, used by `GameThread` and
  `AtBGameThread`; the checkbox on `StratConPage`.

## Later steps

Tuning from real play; fighting withdrawals with covering fire; reasons to fight on (defending a base, faction or
contract personality); playing to scenario objectives.
