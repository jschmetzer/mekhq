# Training cycles

A three-month training cycle the unit **buys** between contracts. Built as the unit-level half of upstream issue 9009,
as a personal-fork feature. Off by default.

Turn it on with **Campaign Options → Education → Training Between Contracts → Training Cycles**.

> The issue (and the first brief) described the reverse: the unit being *hired* to train another force. The fork
> owner chose this direction instead: the unit is the student, a school or hiring hall is the provider, and the
> unit pays. There are no recruits and no employer.

## How it works

- **Offer:** on the 1st of each month, if the unit is on a planet with no contract and no cycle running, a dialog
  offers one cycle for that world. Decline and the next offer is next month.
- **Run:** every Monday for three months, combat teams assigned to **Training** hold a session exactly like
  off-contract training (same roll, XP, fatigue, familiarity). Each trainee pays the weekly fee per session.
- **End:** after three months, or early (no refund) if the unit takes a contract or leaves the planet.
- While a cycle runs, ordinary off-contract training is skipped so a team never trains twice in a week.

## What a world offers

| Hiring hall | Trainees can reach | Monthly rate (default) |
|---|---|---|
| None | Green | 15,000 (1.5 × the Questionable fee) |
| Questionable | Green | 10,000 |
| Minor | Green | 15,000 |
| Standard | Regular | 25,000 |
| Great | Regular | 40,000 |

An **academy based in the system** raises the cap one step (Green→Regular, Regular→Veteran) and cuts the fee 20%.
The monthly rate is the matching off-contract fee (editable in the same options panel), charged as four equal weekly
parts per trainee per session. So a cycle costs less per session than ad-hoc training but runs every week.

## Choices made

- **The fee is weekly, not monthly,** so a broke unit can't skip the payment once and then train free for the rest
  of the month. A trainee the force can't pay for misses that session, and the report says so.
- **Not a contract type.** Contract types, both markets and StratCon all assume a combat contract that pays the
  unit. A cost-bearing, combat-free type would touch around fifteen switches and the mm-data definitions. The cycle
  is a small record on the player's force instead, saved as one text value (`trainingCycle`).
- **A damaged saved value is ignored,** not an error: the cycle is simply gone and the game loads.
- **Academy presence** counts only academies with a fixed location list that includes the system. "Local"
  academies (available anywhere) don't count.
- **Instructors:** like off-contract training, the session uses the Training team's own commander as trainer.
  The school provides facilities, not a separate instructor.
- Fees and the cap table are balance guesses to tune after play.

## Tests

`TrainingCycleTest`: cap and fee by hall and academy, the weekly split, the three-month window, when offers are
made, what interrupts a cycle, and saved-value round trip including damaged text. The dialog and the Monday
session were checked by a real run only where noted in the changelog.

## Code

- `campaign/personnel/education/TrainingCycle.java`: the record, offer, rules and daily entry point.
- `CampaignNewDayManager.java`: calls it daily; skips off-contract training while a cycle runs.
- `AbstractForce.java`, `Campaign.java`, `CampaignXmlParser.java`: holds, writes and reads the active cycle.
- `CampaignOption.java`, `BiographyOptionsModel.java`, `EducationPage.java`, `CampaignOptionsDialog.properties`:
  the option.
- `Education.properties`: the offer dialog and report lines.
