# About this fork

This is Jason Schmetzer's personal fork of the MegaMek suite: MekHQ, MegaMek, MegaMekLab and mm-data. It exists so
development can continue for personal use as upstream work slows. Nothing here is sent back to MegaMek.

## Where things are

| Repo | Fork | Upstream it follows |
|---|---|---|
| MekHQ | [jschmetzer/mekhq](https://github.com/jschmetzer/mekhq) | MegaMek/mekhq |
| MegaMek | [jschmetzer/megamek](https://github.com/jschmetzer/megamek) | MegaMek/megamek |
| MegaMekLab | [jschmetzer/megameklab](https://github.com/jschmetzer/megameklab) | MegaMek/megameklab |
| mm-data | [jschmetzer/mm-data](https://github.com/jschmetzer/mm-data) | MegaMek/mm-data |

- **`personal`** is the branch that matters in all four repos. It starts from the upstream `releases/0.51.01` branch
  at the 0.51.01.16 release, plus the changes in [CHANGELOG.md](CHANGELOG.md).
- Other branches (`master`/`main`, `stable`, older feature branches) mirror upstream or are kept for history.
- Larger features get a design note in this folder:
  - [bot-retreat.md](bot-retreat.md): enemy bots withdraw when they are losing.
  - [off-contract-training.md](off-contract-training.md): training teams keep training between contracts.
  - [training-cycle.md](training-cycle.md): a three-month paid training cycle offered each month between contracts.
  - [training-battalion-v3.md](training-battalion-v3.md): the Training Battalion v3 academy set (data file in
    [academies/](academies/)).

## How it relates to upstream

- Upstream changes are pulled in; nothing is pushed, merged or proposed back. The upstream remote in each local clone
  has pushing disabled.
- Fixes from open or recently merged upstream pull requests are sometimes taken early. Each such commit says which
  pull request it came from and whether it was open or merged at the time.
- Code follows MegaMek's style guide (spotless, checkstyle, javadoc) so the history stays readable against upstream.
- Personal builds show "Personal Build" with the version and have upstream crash reporting removed, so reports from
  this fork never reach the MegaMek team.

## Building

The four repos sit side by side and build together, as upstream's do:

```
projects/
├── mekhq/        # personal branch
├── megamek/      # personal branch
├── megameklab/   # personal branch
└── mm-data/      # personal branch
```

With Java 21, from `mekhq/`: `./gradlew :MekHQ:jar :megamek:jar :megameklab:jar` builds the jars. The playable copy is
an installed 0.51.01.16 release with these jars swapped in; its `suite-build.properties` records the commit each jar
was built from.

## How this work is done

Most changes here are written with Claude (an AI assistant) and reviewed by Jason. Commits made that way carry a
`Co-Authored-By: Claude` line. Under MegaMek's AI policy, AI-assisted work is not eligible for upstream contribution,
which is one more reason none of it goes back.
