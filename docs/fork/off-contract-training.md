# Off-contract training

Combat teams assigned to **Training** keep training between contracts, while the unit is idle on a planet with a
hiring hall to rent facilities from. Built for the request in upstream issue 9009 ("Off-contract training"), as a
personal-fork feature. Off by default.

Turn it on with **Campaign Options → Education → Training Between Contracts → Off-Contract Training**.

## When it happens

All of these must hold, checked every Monday (the same day contract training runs):

- the option is on;
- the unit has no active contract (with a contract, the normal training rules apply instead);
- the unit is on a planet, not in transit or at a jump point;
- the planet has a hiring hall;
- this is a session week for that hall (see below).

It works with or without StratCon. Contract training still needs StratCon, as before.

## What the hall allows

| Hiring hall | Sessions | Trainees can reach | Default fee per trainee per session |
|---|---|---|---|
| None | Never | – | – |
| Questionable | Every 4th week | Green | 10,000 C-bills |
| Minor | Every 4th week | Green | 15,000 C-bills |
| Standard | Every 3rd week | Regular | 25,000 C-bills |
| Great | Every 2nd week | Regular | 40,000 C-bills |

The fees are editable in the same options panel. They are game-balance guesses, not book prices: no rulebook prices a
week of training below Regular.

A session itself is exactly the same as on a contract: the commander's training roll, the same experience progress,
fatigue, and familiarity.

## What it costs

- **Facility fee:** charged per trainee who still has something to learn, before their session. If the force can't
  pay, that trainee misses the session and the daily report says so. The charge appears in finances under Education.
- **Reaching Regular:** if **Skill Improvements Cost C-Bills** is on, the step that reaches Regular also costs the usual
  skill price. If the force can't pay it, the trainee stays one step short, keeps their progress, and the report says
  so. Training on a contract stays free, as it always has been.

## Choices made

- **Sessions keep a calendar rhythm,** counted in weeks from a fixed date. MekHQ doesn't record when the unit arrived
  on a planet, so the first session after arriving can come anywhere from the first Monday to one full interval later.
- **The fee is paid even if the session's training roll fails:** the facilities were still rented.
- **Fatigue is unchanged:** the whole team takes its usual training fatigue each session, including a trainee who
  missed it because the force couldn't pay. That matches how contract training applies fatigue to everyone.
- **The skill cap is a ceiling, not a target.** A Minor hall stops trainees at Green; someone already Green or better
  gets nothing from it.
- **A paid training contract** (the unit-level half of the request: a fixed-term contract with fees by force size) is
  not built. It would be a new contract type and is a separate, larger job.

## Tests

`OffContractTrainingTest` (16 tests): when training happens (option off, on a contract, in transit, no hall, session
weeks), the Green cap at Minor halls, the fee charged or skipped, and the Regular price charged off-contract but not on
a contract. The existing training tests (`TrainingCombatTeamsTest`, `…FatigueTest`, `…FamiliarityTest`) still pass.

## Code

- `MekHQ/src/mekhq/campaign/personnel/education/OffContractTraining.java`: the terms, the checks and the weekly entry
  point.
- `TrainingCombatTeams.java`: the session code takes the off-contract terms (skill cap, fee, Regular price).
- `CampaignNewDayManager.java`: calls the weekly entry point on Mondays.
- `CampaignOption.java`, `BiographyOptionsModel.java`, `EducationPage.java`, `CampaignOptionsDialog.properties`: the
  option and fees.
- `Education.properties`: the daily report lines and the finance entry.
