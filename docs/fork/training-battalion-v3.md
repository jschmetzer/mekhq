# Training Battalion v3 — Design

**Date:** 2026-12-11
**Author:** Jason Schmetzer (with Claude assist)
**Status:** Draft for review; XML authoring after approval
**Replaces:** `Training Battalion v2.xml` (2026-06-08), design in `2026-06-08-training-battalion-v2-design.md`
**Target build:** MekHQ personal fork, 0.51.01.16 base

---

## Goal

Bring the unit's in-house academy set up to date with what MekHQ changed for techs, admins and medics between June
and December 2026, fill the two career gaps v2 left (doctors and spacecraft crews), and fix how the file sets
graduate skill levels. Keep v2's principle: each course teaches the skills a MekHQ role is judged on, plus the
companion skills that actually do something under this campaign's options.

## Campaign options this design assumes

Read from the current save (Morrison's Heavy Cavalry):

| Option | Value | Why it matters here |
|---|---|---|
| Techs use Administration | on | Administration changes a tech's working minutes, so every tech course keeps it |
| Doctors use Administration | on | Doctor course includes Administration |
| Admins have Negotiation | on | Administrator course is Administration + Negotiation |
| Global tech skills only | **off** | The specialist tech skills (Myomer, Electronic, etc.) are rolled on repairs |
| Advanced Medical + Alternative Advanced Medical | on | MedTech and Tech/Cybernetics reduce healing penalties |
| Useful Permanent Medics | on | Medics get extra uses |

If any of these change, revisit the matching courses.

## What changed in MekHQ since v2

| Area | Change | When |
|---|---|---|
| Admins | The four admin roles (Command, Logistics, Transport, HR) merged into one **Administrator** role; the old four are deprecated for removal | Aug 2026 |
| Senior posts | Chief administrator, head technician, chief medical officer and department heads; picked on **Leadership + Administration**, and taking a post grants Leadership. Reassignable from the personnel Flags menu | Jul–Nov 2026 |
| Tech skills | Ten specialist tech skills (Military, Civilian, Electronic, Nuclear, Aeronautics, Mechanical, Myomer, Jets, Weapons, Cybernetics), rolled on repairs when global tech skills are off | Sep 2026 |
| Tech specialization | A display label per tech (e.g. "Myomer, Engineer"). Names a discipline only when one specialist skill is **at least 2 levels above every other specialist skill** the tech has, or the tech has a Tech Specialist SPA. Label only, no mechanical effect | Nov 2026 |
| Tech minutes | A tech's Administration skill now visibly changes their working day | Oct 2026 |
| Medical | Doctor is judged on **Surgery/Any**, Medic on **MedTech/Any**. Under Alternative Advanced Medical, each MedTech level cuts the injury penalty on healing checks by 1, and each Tech/Cybernetics level cuts the prosthetic penalty by 1 | Oct–Nov 2026 |
| Skill names | "Tech/Mechanic" → "Tech/Vehicle", "Tech/Aero" → "Tech/Aerospace", "Anti-Mek" → "Anti-Mek (Climbing)". Academy files still accept the old names through aliases marked pre-0.51 compatibility | Sep 2026 |
| Spacecraft | Vessel Crew (Tech/Vessel) is a combat role, not a tech role | already true in v2's time, v2 filed it under Tech School |

Which parts roll which specialist skill (from `mekhq/campaign/parts`):

| Specialist skill | Parts |
|---|---|
| Myomer | Mek actuators, ProtoMek actuators, MASC |
| Electronic | Sensors (Mek, vehicle, aero, ProtoMek), fire control, cockpit, CIC |
| Nuclear | Engines (fusion), spacecraft engines, LF batteries |
| Aeronautics | Avionics, landing gear |
| Mechanical | Armor, heat sinks, life support, cooling, docking collars, bay doors, turret locks, stabilizers, OmniPods, grav decks, engines |
| Jets | Jump jets, thrusters |
| Weapons | Equipment parts (weapons and most mounted equipment) |
| Cybernetics, Military, Civilian | No parts; Cybernetics is used by healers (prosthetics) |

## Decisions in this draft

### 1. Minimum age 16 everywhere post-16

Every post-16 academy uses `ageMin` 16. v2's 17/18/19 tiers are dropped. Progression is by choice of course, not by
age.

### 2. Graduate skill level: Green (decided 2026-12-11)

**The v2 file does not do what the v2 design says.** The design called for High School → College levels and College
gating for NCO/Staff/Officer. The shipped XML has no `educationLevelMin` and `educationLevelMax` = Early Childhood on
every academy (copying MekHQ's own `Unit Education.xml` convention). How MekHQ reads that:

- `getEducationLevel` returns `min(current + educationLevelMin, educationLevelMax)` (roughly), so with max = Early
  Childhood every graduate is taught at **level 0**.
- Graduation sets each taught skill to the experience level `educationLevel + baseAcademicSkillLevel`. v2's post-16
  academies have `baseAcademicSkillLevel` 0, so courses teach skills to **Ultra-Green**.
- `educationLevelMin` is also the entry gate (`isQualified`: highest education ≥ min). With no min set, nothing is
  gated.

The two levers are linked: raising `educationLevelMin` to gate entry also raises the level taught. Options:

| Option | XML | Graduates | Gating |
|---|---|---|---|
| A. v2 as shipped | min unset, max Early Childhood, base 0 | Ultra-Green | none |
| **B. Recommended** | min unset, max Early Childhood, **base 1** | **Green** | none (age 16 only) |
| C. Real education levels | min High School, max College, base 0 | Regular, education record raised to College | High School (everyone 16+ has it) |

**Decided: B, for now.** Academies turn out Green people; training combat teams (on contract, or off-contract at a
Standard/Great hall) take them to Regular. That makes a clean pipeline with the off-contract training just added to
the fork, where Questionable/Minor halls cap at Green. Option C hands out Regular for free and makes training teams
pointless for graduates.

To check in game before finalizing: enrol one person in one B-configured course and confirm the skills land at Green.
This reading comes from the code, not a test run.

### 3. Use the skill names the academy parser accepts

Academy curricula go through `Academy.skillParser`, which accepts only a fixed list of spellings and shows an
"Unrecognized skill" error for anything else. It is not the same as MekHQ's internal skill names:

| Use in the curriculum | Not | Why |
|---|---|---|
| `Tech/Vehicle` | `Tech/Mechanic` | old name, kept only as a pre-0.51 alias |
| `Tech/Aerospace` | `Tech/Aero` | old name, kept only as a pre-0.51 alias |
| `Surgery/Any` | `Doctor` | both parse; use the skill's name |
| `MedTech` | `MedTech/Any` | the parser has no `medtech/any` entry |
| `Tactics` | `Tactics/Any` | the parser has no `tactics/any` entry |
| `Anti-Mek` | `Anti-Mek (Climbing)` | the parser has `anti-mek` and `climbing` only |

### 4. Retire Civilian Specialty School

Its three courses all move to better homes: Administrator → Staff School, Astech → Tech School, MedTech → Medical
School. Nothing is left, so the academy goes. (Alternative: keep it as the home for civilian side professions; see
"Not in v3".)

## Academy set

**Pre-16 (unchanged from v2, 3 academies):** Unit Creche, Home Schooling, Apprenticeship.

**Post-16 (12 academies):** all `isHomeSchool` true, `ageMin` 16, no faction restrictions, `baseAcademicSkillLevel`
1 (decision 2).

| Academy | Type | Days | facultySkill | Military | Change from v2 |
|---|---|---|---|---|---|
| Basic Training | Basic Training | 90 | 8 | yes | age 16 |
| Infantry A-School | Basic Training | 90 | 9 | yes | skill names |
| Vehicle A-School | Basic Training | 90 | 9 | yes | — |
| Aviation A-School | Basic Training | 120 | 9 | yes | — |
| Mek A-School | Basic Training | 180 | 10 | yes | — |
| Aerospace A-School | Basic Training | 180 | 10 | yes | — |
| **Spacecraft A-School** | Basic Training | 180 | 10 | yes | **new** |
| Tech School | College | 180 | 10 | yes | reworked |
| **Medical School** | College | 180 | 10 | yes | **new** |
| NCO School | NCO Academy | 90 | 10 | yes | — |
| Staff School | NCO Academy | 120 | 10 | yes | reworked |
| Officer School | Officer Academy | 180 | 11 | yes | skill names |

Total: 15 academies (v2: 14), plus the 4 advanced schools below (19).

### Advanced special-operations schools (added 2026-12-11)

Longer courses (270 days) that teach past Green. Graduate level is the `baseAcademicSkillLevel` (with
`educationLevelMax` Early Childhood, `Academy.getEducationLevel` is always 0), so base 2 = Regular and base 3 = Veteran.
MekHQ has no skill-prerequisite check, so these are open to anyone 16+; "advanced" is by choice, time and graduation
risk (higher `facultySkill`).

| Academy | Type | Level taught | facultySkill | Courses |
|---|---|---|---|---|
| Ranger School | Basic Training | Veteran (3) | 12 | Special Forces; Pathfinder |
| Mek Aces School | Basic Training | Regular (2) | 11 | MekWarrior Ace |
| Advanced Flight School | Basic Training | Regular (2) | 11 | Aerospace Ace; Aviator Ace; VTOL Ace |
| Advanced Technical and Medical School | College | Regular (2) | 11 | Master Mek Technician; Master Vehicle Mechanic; Master Aero Technician; Surgeon |

Tech bundles match Tech School; Surgeon is Surgery/Any, MedTech, Tech/Cybernetics, Administration. The taught level comes
from reading the code; it has not been confirmed in a game run yet.

## Courses

### Basic Training (90d)

| Course | Curriculum |
|---|---|
| Recruit | Small Arms |

### Combat A-Schools

| Academy | Course | Curriculum |
|---|---|---|
| Infantry | Light Infantry | Small Arms |
| | Anti-Mek Infantry | Small Arms, Anti-Mek |
| | Battle Armor Trooper | Gunnery/BattleArmor, Anti-Mek |
| Vehicle | Vehicle Crewman | Piloting/Ground Vehicle, Gunnery/Vehicle |
| Aviation | VTOL Crew | Piloting/VTOL, Gunnery/Vehicle |
| | Conventional Pilot | Piloting/Aircraft, Gunnery/Aircraft |
| Mek | MekWarrior | Piloting/Mek, Gunnery/Mek |
| Aerospace | Aerospace Pilot | Piloting/Aerospace, Gunnery/Aerospace |

### Spacecraft A-School (180d) — new

Matches the four vessel roles.

| Course | Curriculum | Role |
|---|---|---|
| Vessel Pilot | Piloting/Spacecraft | VESSEL_PILOT |
| Vessel Gunner | Gunnery/Spacecraft | VESSEL_GUNNER |
| Vessel Crew | Tech/Vessel, Tech/Aeronautics, Tech/Jets, Tech/Electronic, Tech/Mechanical, Tech/Nuclear, Tech/Weapons, Administration | VESSEL_CREW (MekHQ's aero specialist bundle; Administration because techs use it) |
| Navigator | Hyperspace Navigation | VESSEL_NAVIGATOR |

Hyperspace Navigation was not taught anywhere in v2.

### Tech School (180d) — reworked

**What a repair needs (checked in code, 2026-12-11).** With global tech skills off, each part accepts only its
specialist skill (Mek actuators: Tech/Myomer only; weapons: Tech/Weapons only; and so on, see the parts table above).
A tech without that skill is **refused for the task** (`RepairTechEligibility` returns `WRONG_SKILL`), so they don't
appear in the repair or warehouse tech lists for it and can't be assigned. Parts that map to no specialist skill
accept any tech skill. Maintenance and refits use the role skill (Tech/Mek, Tech/Vehicle, ...). So a tech with only
Tech/Mek can maintain a Mek but can't fix its actuators, weapons, sensors, engine or armor.

MekHQ gives generated techs a fixed bundle of specialist skills at their role-skill level (`TechnicianSkills`):
their role's set plus a general set of Electronic, Mechanical, Nuclear and Weapons. The role courses below teach
exactly that bundle, so a graduate can do the same work as a hired tech.

| Course | Curriculum |
|---|---|
| Astech | Astech |
| Mek Technician | Tech/Mek, Tech/Myomer, Tech/Jets, Tech/Electronic, Tech/Mechanical, Tech/Nuclear, Tech/Weapons, Administration |
| Vehicle Mechanic | Tech/Vehicle, Tech/Electronic, Tech/Mechanical, Tech/Nuclear, Tech/Weapons, Administration |
| Aero Technician | Tech/Aerospace, Tech/Aeronautics, Tech/Jets, Tech/Electronic, Tech/Mechanical, Tech/Nuclear, Tech/Weapons, Administration |
| BA Technician | Tech/BattleArmor, Tech/Myomer, Tech/Electronic, Tech/Mechanical, Tech/Nuclear, Tech/Weapons, Administration |

Spacecraft A-School's Vessel Crew course gets the aero bundle too, since MekHQ gives Vessel Crew the aero set.

Every graduate's specialist skills land at the same level, so none gets a specialization label from the academy;
the label needs one specialist skill 2 levels above the rest. Specialization comes later, from training or from the
planned advanced schools. The six single-skill specialist courses from the earlier draft are dropped: on someone
without the bundle they'd produce a tech who can do only one kind of repair.

Existing workaround for techs who already lack specialist skills: the personnel right-click command to add missing
tech skills fills in the role's bundle at the role-skill level.

Astech moves here from Civilian Specialty as the entry course. Vessel Technician moves to Spacecraft A-School.

**Apprenticeship (added 2026-12-11):** the five pre-16 tech apprenticeships (MekTech, Mechanic, AeroTek, Battle Armor Technician, Black Naval Tech) also teach their role's full specialist bundle, plus Astech, so apprentices can do every repair too.


### Medical School (180d) — new

| Course | Curriculum | Role |
|---|---|---|
| Doctor | Surgery/Any, Administration | DOCTOR (Administration because doctors use it) |
| Medic | MedTech | MEDIC |
| Trauma and Prosthetics | MedTech, Tech/Cybernetics | for existing doctors; both cut healing penalties under Alternative Advanced Medical |

v2 had no way to train a Doctor.

### NCO School (90d)

| Course | Curriculum |
|---|---|
| Non-Commissioned Officer | Leadership, Tactics, Training |

### Staff School (120d) — reworked

| Course | Curriculum | Note |
|---|---|---|
| Administrator | Administration, Negotiation | the single ADMINISTRATOR role; replaces S1 and S4 |
| Operations Staff (S3) | Tactics, Training | unchanged |
| Intelligence Staff (S2) | Strategy, Sensor Operations | unchanged |
| Department Head | Leadership, Administration | for techs, doctors and admins aiming at senior posts, which are picked on these two skills |

S1 (Personnel) and S4 (Logistics) no longer match any MekHQ role. Logistics' Appraisal is dropped; nothing in the
role or senior-post rules uses it.

### Officer School (180d)

| Course | Curriculum |
|---|---|
| Commissioned Officer | Leadership, Strategy, Tactics, Training, Negotiation, Protocols/Any |

## Shared XML for all 12 post-16 academies

```xml
<isHomeSchool>true</isHomeSchool>
<locationSystem>Terra</locationSystem>
<constructionYear>2300</constructionYear>
<tuition>0</tuition>
<ageMin>16</ageMin>
<educationLevelMax>Early Childhood</educationLevelMax>
<baseAcademicSkillLevel>1</baseAcademicSkillLevel>
<qualificationStartYear>2300</qualificationStartYear>  <!-- per course; Mek 2439, BA 3050, as in v2 -->
```

Every academy gets a one-paragraph `<description>`, as v2 did.

## Install

File `Training Battalion v3.xml`, installed to the install's `userdata/data/universe/academies/` (MekHQ loads
academies from the user folder too, and files there survive jar and data updates). Remove or rename v2 wherever it is
installed so the two sets don't both appear. The academy set name comes from the file, so people enrolled in v2
courses should graduate before switching.

## Not in v3

- Advanced special-operations schools: now in the set, see "Advanced special-operations schools" above.
- ProtoMek courses (excluded since v2).
- Civilian side professions. MekHQ's ~237 civilian professions still use only the pre-September skills; none uses
  any specialist tech skill. Remapping them (e.g. Civilian Aero Mechanic → Aeronautics/Jets, Mek Range Instructor →
  Training instead of Leadership, Astech Trainer → Astech) would be a separate MekHQ code change on the fork, not an
  academy change.
- Faction restrictions, discounts, tuition.
- Tiered officer or staff schools.

## Checks before writing the XML

1. Enrol one person in a B-configured course (base 1, max Early Childhood) and confirm skills land at Green.
2. Answered: a tech missing a part's specialist skill is refused for that repair, so role courses bundle them.
3. Confirm "Hyperspace Navigation" and "Anti-Mek" parse in a curriculum (`Academy.skillParser`).

## v2 → v3 summary

| | v2 | v3 |
|---|---|---|
| Pre-16 academies | 3 | 3 |
| Post-16 academies | 11 | 12 |
| Total | 14 | 15 |
| Minimum age post-16 | 16–19 | 16 |
| Graduate level | Ultra-Green (as shipped) | Green (recommended) |
| Doctor path | none | Medical School |
| Spacecraft path | Vessel Technician only | Spacecraft A-School, four roles |
| Specialist tech skills | none | each tech course teaches its role's full bundle |
| Admin courses | S1, S4, Civilian Administrator | one Administrator course, plus Department Head |
