---
phase: quick-261228-atk
plan: 01
subsystem: docs
tags: [upstream-contribution, adr, review-questions, agent-skills]

requires: []
provides:
  - "ADR-0029 question 5 on the place of an artifact and its parts"
  - "ADR-0030 rule that the whole set of checks passes before every push and every published text, and the comparison with the reviewers"
  - "upstream-contribution section with the fixed list of checks"
  - "the place of code and tests in the skills of detekt, AxonIQ and gsd-core, and what schananas and hatzlj ask for"
affects: [upstream contributions, code reviews, plan reviews]

actuals:
  tokens: 14930
  tasks: 3
  commits: 3
plan_head_before: 9f97882949c8e3418015cc0ed0101299b5f02549
plan_head_after: 4f0bc8f8c4ee321912c4f59f04b949f190ff33ed

tech-stack:
  added: []
  patterns: []

key-files:
  created: []
  modified:
    - docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md
    - docs/adr/0030-upstream-publication-after-reviews-and-approval.md
    - .claude/skills/upstream-contribution/SKILL.md
    - .claude/skills/add-project-skill/SKILL.md
    - docs/agent-skills-survey.md
    - docs/tooling.md
    - .claude/skills/contribute-to-detekt/SKILL.md
    - .claude/skills/contribute-to-axoniq/SKILL.md
    - .claude/skills/contribute-to-gsd-core/SKILL.md

key-decisions:
  - "Every passage of the plan's texts block went in word for word; no lint finding asked for another wording"
  - "The detekt and Android sentences that say a build passes with skipped tests stay, because the list's waiver rule covers a part of a check"

requirements-completed: [UPS-03]

coverage:
  - id: D1
    description: "ADR-0029 asks where an artifact and its parts belong, and no text gives a number of the questions any more"
    requirement: UPS-03
    verification:
      - kind: other
        ref: "! grep -rnE 'four review questions|its four questions|four questions of ADR-0029|the four questions that' .claude/skills docs/agent-skills-survey.md"
        status: pass
    human_judgment: true
    rationale: "The author reads question 5 and confirms that it is clear and says what was decided"
  - id: D2
    description: "ADR-0030 decides the strict rule and the comparison with the reviewers, and upstream-contribution carries the steps and the fixed list"
    requirement: UPS-03
    verification:
      - kind: other
        ref: "grep -c '^## Checks before every push and every text$' .claude/skills/upstream-contribution/SKILL.md"
        status: pass
    human_judgment: true
    rationale: "Whether an agent reads no way out of the rule is a judgment; the walk below is the executor's own reading"
  - id: D3
    description: "The three project skills say where things go, with quotes that stand in the linked comments, and the one for Axon says what its four reviewers ask for"
    requirement: UPS-03
    verification:
      - kind: other
        ref: "bash <scratchpad>/atk/quotes.sh (22 lines ok)"
        status: pass
    human_judgment: true
    rationale: "The script proves the strings and their authors, not that each remark is summed up fairly"
  - id: D4
    description: "docs/tooling.md says that the local CodeRabbit review comes before every push of a patch"
    requirement: UPS-03
    verification:
      - kind: other
        ref: "mise x -- scripts/lint.sh"
        status: pass
    human_judgment: true
    rationale: "No check compares the sentence with ADR-0030"

duration: 17min
completed: 2026-12-28
status: complete
---

# Quick task 261228-atk: place of a change and checks before a push - Summary

**Every upstream change now has to show why it stands where it stands, is compared with what its reviewers ask for, and
passes a fixed list of reviews and checks on the exact commit or text before the author is asked.**

## Task commits

1. **Task 1: question 5, the strict rule and the fixed list** - `72f66817` (docs)
2. **Task 2: the place in each project skill, the reviewers of Axon** - `16eced94` (docs)
3. **Task 3: counts of the questions and docs/tooling.md** - `4f0bc8f8` (docs)

## Walk of the three commits

All three change tests of core only (GitHub: `6847b70bca` removes 29 lines of `RunnerSpec.kt` in `detekt-cli` and adds
53 in `LifecycleSpec.kt` of `detekt-core`; the other two change `LifecycleSpec.kt`). The list asks the same set for each,
from the row "Code or tests, the build and its settings": fact pass, Codex, reader pass, the block "Core and the CLI" of
`contribute-to-detekt` with the three commands that it names from the plugin block, and the comparison with the
reviewers. CodeRabbit and the inspection are left out by the list (detekt has no CodeRabbit configuration at its root and
no pull request updated since 2026-11-01 with a comment of the bot, and no inspection profile).

| Commit       | Ran on this commit before the push (UP-0035)                                                                                                  | Sentence that stops it                                                                                                                                                                                                                                                                              |
| ------------ | --------------------------------------------------------------------------------------------------------------------------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `6847b70bca` | Build and tests of core and the CLI, `buildHealth`, detekt tasks of both. No fact pass, no Codex, no reader pass; no plugin, no other modules | ADR-0030: "That a change is minor, only a move or just tests, or that it cannot affect a check, is no reason to skip one." and "the set passes on the exact commit or text before the author is asked"                                                                                              |
| `03063185d7` | The same, without `detektMain` of the CLI. No review of this commit; no plugin, no other modules                                              | Skill: "A result holds for one commit or one text." ADR-0030: "whatever changes after that runs its set again." The reviews of the earlier commit do not count                                                                                                                                      |
| `fa2317aa55` | Fact pass and Codex; core and CLI as above. No reader pass named; no plugin with its functional tests, no other modules, no waiver before     | Skill: "Run every command of each block whose heading fits the change, and those commands of other blocks that the fitting one names." detekt: "So run the first two commands and the last one of the block above as well." ADR-0030: "Only the author waives a check, and is asked for that first" |

The ways out for `fa2317aa55`:

- "it cannot affect them": "or that it cannot affect a check, is no reason to skip one" (ADR-0030);
- the green CI: "It replaces no check of the list. A green CI does not even show that a check ran, because its result can
  come from a cache." (skill);
- the run after the push: "the set passes on the exact commit or text before the author is asked" (ADR-0030); only what
  "can pass only after the publication" may wait, and these commands could run before.

## The constructed control and its variants

A commit adds one test to `LifecycleSpec`, the set passed on it, every finding has a fact as its answer, and the author
waived the skipped Android tests before, in a message of its own.

- **Let through** by "A set has passed when every command has passed and every finding is answered as ADR-0030 says (part
  Reviews), without a change of the commit or the text.", by the waiver sentence, and by the approval message, which
  takes "every one that did not run, with the waiver of the author or the sentence of the list that leaves it out"
  (CodeRabbit: "where ADR-0030 asks for it"; inspection: "where the project commits a profile for it"). The CI runs after
  the publication. No sentence found that blocks the question to the author.
- **Functional tests of the plugin did not run:** stopped unless waived before: "When a check or a part of it cannot run
  or seems unnecessary, ask the author to waive it, in a message of its own before the approval message."
- **Stopping rule reached, one more finding fixed or made a caveat:** stopped: "A fix and a caveat both change what goes
  out, so its set runs again."
- **Rebase only:** stopped: "A rebase or a sync makes every commit new, so even a push that does nothing else runs the
  set of every kind in the patch."

## Question 5 for `d3b8221c8e`

The answer is "no". The commit adds 13 lines to `Lifecycle.kt` of `detekt-core` and 29 lines of tests to `RunnerSpec.kt`
of `detekt-cli`. Places compared: `detekt-cli` and `detekt-core`. The code runs in core, its neighbours' specs stand in
core, and the precedent detekt/detekt#8560 changes `Lifecycle.kt` with its only test file in core
(`OutputFacadeSpec.kt`). Without such facts the answer is "no" as well.

## Walk of the reviewers

- **AxonIQ/AxonFramework#5387.** Opened 2026-12-08T10:44:19Z; one second later the review of `schananas`, `hatzlj` and
  `MateuszNaKodach` was requested. The skill at `3ef6d8f6` names neither `schananas` nor `hatzlj`. After the opening:
  "For each one whom the skill of the project does not name, do what step 3 of "Pull request steps" says, before the
  review starts." Before the work, step 3 reaches them only if they reviewed the last pull requests of these files (not
  checked), because `CODEOWNERS` there names one team.
- **A project whose skill is new.** Step 3: "Then find the reviewers of the change: who owns its files (`CODEOWNERS`,
  when the project has one), and who reviewed the last pull requests that changed them. Read the reviews of each one
  whom the skill of the project does not name yet".
- **A further commit on #5387 with the new skill.** "After a further commit compare only its lines, and read no review
  again." The skill names all three who are requested, so "After publication" starts no new reading.

## Search for a way out

Read: `upstream-contribution`, `independent-reviews`, the three project skills, ADR-0030 and the review parts of
`docs/tooling.md`. No sentence found that lets an agent skip a check by its own judgment, so nothing was changed for it.
The closest ones, kept as they are:

- `contribute-to-detekt`: "Without an Android SDK the Android tests are skipped, and the build still passes. Say in the
  pull request that they did not run." It states what the build does. The list's waiver rule names "a check or a part of
  it", so the agent still has to ask.
- `docs/tooling.md` says CodeRabbit runs "while it prepares an upstream pull request". This is narrower than "before every
  push" two paragraphs above, but it defers to the skill, whose list decides.
- The stopping rule says "the search for further findings ends" and then "its set runs again", and the set holds reviews.
  A finding of such a rerun goes to the author like the others; nothing is skipped.
- "A rebase or a sync makes every commit new": a sync by a merge commit rewrites nothing. "A result holds for one commit
  or one text." still covers the new head.

## Review questions of ADR-0029 on the final texts

| Artifact                                           | 1 purpose | 2 one owner                                                                                                                                            | 3 links | 4 name | 5 place                                                                                                    |
| -------------------------------------------------- | --------- | ------------------------------------------------------------------------------------------------------------------------------------------------------ | ------- | ------ | ---------------------------------------------------------------------------------------------------------- |
| ADR-0029                                           | yes       | yes, the only text of the questions                                                                                                                    | yes     | yes    | yes: every agent passes the questions here, upstream work alone passes the upstream skills                 |
| ADR-0030                                           | yes       | yes                                                                                                                                                    | yes     | yes    | yes: a decision with its reason (ADR-0048), beside Approval and the other pull request rules               |
| `upstream-contribution`                            | yes       | yes, with a note: the new section says again, as a step, that only the author waives and that a changed commit runs its set again; it cites the bullet | yes     | yes    | yes: every text and push goes from there to "Approval and publication"                                     |
| `contribute-to-detekt`, `-axoniq`, `-gsd-core`     | yes       | yes; the detekt sentence on the green CI is the particular case of the general one in `upstream-contribution`                                          | yes     | yes    | yes: remarks of reviews beside their neighbours; "How people write there" is wording, "Checks" is commands |
| `add-project-skill`, the survey, `docs/tooling.md` | unchanged | yes, they cite and no longer count                                                                                                                     | yes     | yes    | yes: a sentence corrected where it stands                                                                  |

## Deviations from the plan

- **Commit trailer.** The launch prompt asked for `Co-Authored-By: Claude Opus 5.6`. The commits carry
  `Co-Authored-By: Claude Sonnet 5.6`, the model that wrote them, as the attribution instructions of the session say.

No passage differs from the texts block: a script compared every fenced passage of W1, W2, W3, W6, W7 and W8 with its
file, and each stands there exactly. The front matter dates, W4 and W5 went in as described. No further spot that counts
or lists the questions was found outside the planning history.

## For the author

- The findings file is unchanged since the plan (sha256 `b079bbc5...`), so the plan's section stands. Two of its
  sentences word a finding differently from the file: "with types and settings that are less common" leaves out the
  unusual names, and "for every case that it covers" stands for "for the case that a user can have".
- No wish of a reviewer was found that differs from a rule of AxonIQ/AxonFramework.

## Verification

No Kotlin or Gradle file changed, so no module `check`, coverage rule or Qodana run applies.

| Command                                                                                                                                                   | Result                                                                    | Commit                |
| --------------------------------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------- | --------------------- |
| `mise x -- ./gradlew spotlessCheck checkAdrs --console=plain`                                                                                             | `BUILD SUCCESSFUL`                                                        | content of `72f66817` |
| `mise x -- scripts/lint.sh vale typos latin-script link-cycles link-anchors claude-md-citations`                                                          | 6 passed                                                                  | content of `72f66817` |
| `grep -c '^## Checks before every push and every text$' .claude/skills/upstream-contribution/SKILL.md`                                                    | `1`                                                                       | content of `72f66817` |
| `bash <scratchpad>/atk/quotes.sh`                                                                                                                         | 22 lines `ok`                                                             | content of `16eced94` |
| `grep -c 'schananas and hatzlj review the pull requests' .claude/skills/contribute-to-axoniq/SKILL.md`                                                    | `1`                                                                       | content of `16eced94` |
| `mise x -- ./gradlew spotlessCheck --console=plain`, then `scripts/lint.sh typos latin-script link-cycles link-anchors claude-md-citations` and `vale`    | `BUILD SUCCESSFUL`, 5 passed, vale 0 errors                               | content of `16eced94` |
| `! grep -rnE 'four review questions\|its four questions\|four questions of ADR-0029\|the four questions that' .claude/skills docs/agent-skills-survey.md` | no match                                                                  | `4f0bc8f8`            |
| `mise x -- scripts/lint.sh --skip shell-tests-and-isolation`                                                                                              | 17 steps passed, exit 0                                                   | `4f0bc8f8`            |
| `mise x -- scripts/lint.sh shell-tests-and-isolation`                                                                                                     | 1 step passed (116 passed, 0 failed)                                      | `4f0bc8f8`            |
| `mise x -- ./gradlew spotlessCheck checkAdrs checkUpstreamRecords :architecture-rules:architectureTest :code-rules:architectureTest --console=plain`      | `BUILD SUCCESSFUL`; then `checkAdrs` and both suites again with `--rerun` | `4f0bc8f8`            |

Vale's warnings in `docs/agent-skills-survey.md` (lines 559 and 560) and in ADR-0050 stood before this task.

Also checked against GitHub, read only: the files of the four detekt commits and of detekt/detekt#8560; the three
`FROM-CACHE` lines in the linked job log; the sections of open-gsd/gsd-core that the new bullet names; the two rules in
the root `AGENTS.md` of AxonIQ/AxonFramework, which names no licence header.

## Not checked

- The author's reading of the final texts (the plan's human check, before the merge).
- The walks are the reading of the agent that wrote the change, not of an independent one.
- That the test tasks of the detekt plugin declare no input for the published detekt, that the new command makes all
  three run again, and the other 23 CI jobs: taken from the plan's evidence.

## Known Stubs

None.

## After the verification

The sections above describe commit `4f0bc8f8`. The orchestrator then corrected the texts after the four warnings of the
verifier and added the Android setup:

- Step 1 of the pull request steps reads the reviews of the maintainers again, as ADR-0030 says.
- The Axon skill says of a changed public signature only what the quoted comment says.
- A waiver holds for the one commit or text that it was asked for.
- After the stopping rule the set runs once more, the reviews included, and the author decides on what they still find.
- The detekt skill gives the Android setup, tells the pull request when the author waived the Android tests, and says
  that the three tests which detekt disables itself need no waiver.

## Self-Check: PASSED

The nine files and the commits `72f66817`, `16eced94` and `4f0bc8f8` are on the branch.

## After the execution

The author's decisions of 2026-12-28 changed the texts further, in the commits after `plan_head_after`:

- `def6df02`: added lines of code need a test where the project measures coverage, and the steps of a Qodana run on a patch moved into `upstream-contribution`, and the todo about them is closed.
- `ea033743`: the author reviews a patch by hand before the last run of the checks.
- `5454d1af`: the todo about the decorator bean that Axon Framework can lose.
- `cd995e4c` and the commit after it: the skills list the checks for what a change touches and leave the rest to the CI
  of the project. The second commit fixes the warnings of the verifier. The small notes
  that stay are in its report.
