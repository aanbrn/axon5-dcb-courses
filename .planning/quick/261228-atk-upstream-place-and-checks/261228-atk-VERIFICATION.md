---
phase: quick-261228-atk
verified: 2026-12-28T13:12:10Z
status: passed
score: 11/11 must-haves verified
covered_files:
  [
    ".claude/skills/add-project-skill/SKILL.md",
    ".claude/skills/contribute-to-axoniq/SKILL.md",
    ".claude/skills/contribute-to-detekt/SKILL.md",
    ".claude/skills/contribute-to-gsd-core/SKILL.md",
    ".claude/skills/upstream-contribution/SKILL.md",
    ".planning/quick/261228-atk-upstream-place-and-checks/261228-atk-PLAN.md",
    ".planning/quick/261228-atk-upstream-place-and-checks/261228-atk-SUMMARY.md",
    ".planning/todos/completed/2026-12-24-write-down-the-qodana-procedure-for-upstream-clones.md",
    ".planning/todos/pending/2026-12-28-report-that-a-decorator-bean-can-get-lost-silently-to-axonfr.md",
    "docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md",
    "docs/adr/0030-upstream-publication-after-reviews-and-approval.md",
    "docs/agent-skills-survey.md",
    "docs/tooling.md",
  ]
covered_digest: "v4:sha256:0faf67866e2adb56ed4e68c8adf9029951010ff466fd7001a8957c8b6adc9502"
behavior_unverified: 0
overrides_applied: 0
re_verification:
  previous_status: human_needed
  previous_score: 10/11
  gaps_closed:
    - "The check half of truth 11: the Gradle checks and the shell tests on f8d57bc6"
    - "W1 to W7 of the report on cd995e4c, closed by 7ce4f0fa"
    - "Two notes of the report on 7ce4f0fa, closed by f8d57bc6 and the SUMMARY"
    - "The author's approval of the texts, as relayed by the orchestrator"
  gaps_remaining: []
  regressions: []
---

# Quick task 261228-atk: Verification Report

**Goal:** every change stands in the place where it belongs, it is compared with what its reviewers ask for, and nothing
is offered for an upstream push before every check of a fixed list has passed on exactly what would be pushed.
**Status:** passed. The goal is delivered, no warning stands, and the author has approved the texts.
**Commit:** `f8d57bc6`.
**Re-verification:** yes, of the report on `7ce4f0fa`, limited to what `git diff 7ce4f0fa f8d57bc6` touches, the two
changed lines of the SUMMARY and the logs of the last checks.

## The author's approval

As relayed by the orchestrator: on 2026-12-28 the author read the page with all new and changed texts and approved them
in the session, "I approve the texts". This verification did not receive the message from the author.

## The warnings of the report on `cd995e4c`

| Warning | Text now                                                                                          | Result   |
| ------- | ------------------------------------------------------------------------------------------------- | -------- |
| W1      | ADR-0030: the set is paid "before the author is asked to approve it"                              | resolved |
| W2      | `upstream-contribution` cites the bullet What stays with the CI and gives no second reason        | resolved |
| W3      | detekt compares the two whole `website/docs` trees with `diff -ru`; `git clean -ndX` in the clone lists only generated pages | resolved |
| W4      | detekt headings name `detekt-generator`, `CliArgs.kt` and any change of a rule                    | resolved |
| W5      | gsd-core prints untaken branches and "no test loads the module" (both probed)                     | resolved |
| W6      | gsd-core copies no limit, points at its three places and says what to include for `scripts/`      | resolved |
| W7      | Axon points at `axon_code_style.xml` and keeps only the observation                               | resolved |

## Notes of the report on `7ce4f0fa`

Both are resolved:

- `contribute-to-detekt:110-112` now says that the second command of the block is for a change of a rule.
- The SUMMARY names the coverage rule of `def6df02` and says that the second commit fixes the warnings, with the small
  notes left in this report.

The change brings nothing new.

## Truths

| #  | Truth (short)                                                                 | Status    | Evidence                                                                                        |
| -- | ----------------------------------------------------------------------------- | --------- | ----------------------------------------------------------------------------------------------- |
| 1  | Question 5 of ADR-0029 on the place, answered with facts                      | VERIFIED  | ADR-0029, Confirmation, item 5; file unchanged                                                  |
| 2  | Texts that counted the questions agree                                        | VERIFIED  | No new commit changes a count                                                                   |
| 3  | Place settled before the first line; approval message gives place and reason  | VERIFIED  | `upstream-contribution`, Before drafting, step 3, Approval and publication                      |
| 4  | Project skills say only what is particular; every added quote stands          | VERIFIED  | New blocks are project commands; no new quote of a review comment                               |
| 5  | Comparison with the reviewers, before the work and on a new request           | VERIFIED  | Step 3, After publication, the Reviewers bullet                                                 |
| 6  | The Axon skill says what `schananas` and `hatzlj` ask for, with links and day | VERIFIED  | Section unchanged                                                                               |
| 7  | ADR-0030 decides the strict rule once                                         | VERIFIED  | Bullet Every check first                                                                        |
| 8  | Fixed list for every kind; approval message lists results and omissions       | VERIFIED  | Table with the coverage column; approval message                                                |
| 9  | No sentence lets a changed commit or text go out without a new run            | VERIFIED  | Skill lines 222 and 385; the manual review precedes the whole set                               |
| 10 | The three commits and a rebase-only push are stopped, the control is not      | VERIFIED  | No later diff touches a sentence of the walk                                                    |
| 11 | Lint and checks pass on the last commit, and the author reads the texts       | VERIFIED  | Lint, Gradle checks and shell tests pass on `f8d57bc6`; approval as relayed                     |

## The requested checks

| Question                                                                  | Result |
| ------------------------------------------------------------------------- | ------ |
| Manual review before the last run, ADR-0030 and the skill agree           | yes |
| Skills list the checks for what a change touches                          | yes |
| A long check runs on one JDK or version                                   | yes: detekt JDK 21, Axon JDK 21, gsd-core `node:24`. The Spring Boot matrix block runs every version, each in about 10 s |
| A check of a special area has a heading that names it                     | yes |
| The strict rule stays                                                     | yes: "Run every command of each block whose heading fits"; only the author waives |
| No text still demands the whole upstream CI locally                       | yes |
| No rule stated twice                                                      | yes |
| Nothing else lost                                                         | yes |

## Open notes, small

- `upstream-contribution:222` shows the author a fix before the set runs again, while ADR-0030:146-147 and
  `independent-reviews:101` say the author sees a draft after the reviews.
- `upstream-contribution:350-383`: `uncovered.py` is untested program code inside a skill.
- `contribute-to-axoniq:244-245`: "its builds run with `-Djacoco.skip=true`" does not hold for `examples.yml`, which
  passes `-Dcoverage`; nothing reads its result.
- `contribute-to-gsd-core`, bullet "Put code into the module": only the half on tests has a review comment.
- `contribute-to-detekt`, the remark citing detekt/detekt#8560: its only test does not test the edit of `Lifecycle.kt`.
- `contribute-to-detekt:149`: `serve --no-open` runs until stopped, so it cannot "pass".
- `docs/tooling.md:92`: "before every push" lacks "where the repository runs CodeRabbit".
- `contribute-to-gsd-core:96-103`: the two commands written in prose could be missed if "block" is read as fenced code.
- `upstream-contribution`, step 3: the label "Search first" covers more than search.
- `contribute-to-detekt:59`: `rm` deletes the build cache of `functionalTest` only, not of
  `functionalTestMinSupportedGradle`; the recorded runs passed.

## Checked against the clones and sources

Held on `cd995e4c`: the three CI commands and jobs that the new blocks name; the 80 % patch target (`.codecov.yml`, and
the status "target 80.00%" on `fa2317aa55`); the profile `coverage` of Axon; the pull request build command and the
matrix with the expected failure of 4.1.0; the member order; exit 66 of the gsd-core scans; IDEA-397101 fixed in
2026.3.2; the hung example test of the ADR reason (a thread dump at 7995 s). Not re-counted: "71 of 79 classes".

## Checks

| Check                                                                                       | Result                     |
| ------------------------------------------------------------------------------------------- | -------------------------- |
| On `f8d57bc6`: `scripts/lint.sh --skip shell-tests-and-isolation`                           | 17 of 17 passed            |
| On `cd995e4c`: `spotlessCheck`, `checkAdrs`, `checkUpstreamRecords`, both architecture suites, `--rerun`, no build cache | BUILD SUCCESSFUL |
| On `7ce4f0fa`: the new gsd-core `awk` line and `uncovered.py`, on throwaway inputs          | print what they should     |
| On `f8d57bc6`, run by the orchestrator, log read: `spotlessCheck`, `checkAdrs`, `checkUpstreamRecords`, both architecture suites | BUILD SUCCESSFUL; the two suites up to date, their inputs unchanged |
| On `f8d57bc6`, run by the orchestrator, log read: `scripts/lint.sh shell-tests-and-isolation` | 1 step passed, no `not ok` |

No build ran in the three clones. One `./gradlew --version` was started in the detekt clone by mistake on `cd995e4c`; it
changed no file and left no process.

## Review questions of ADR-0029, whole artifacts

| Artifact                 | 1 purpose | 2 one owner | 3 links | 4 name | 5 place, with facts |
| ------------------------ | --------- | ----------- | ------- | ------ | ------------------- |
| ADR-0030                 | yes       | yes         | yes     | yes    | yes: both new bullets stand in the approval gate, beside Every check first, which they bound |
| `upstream-contribution`  | yes       | yes         | yes     | yes    | yes: manual review between review rounds and final run; Inspection and coverage used by all three projects |
| `contribute-to-axoniq`   | yes       | yes         | yes     | yes    | yes: the Maven 3.10.2 workaround concerns only this project's clone |
| `contribute-to-detekt`   | yes       | yes         | yes     | yes    | yes: blocks under Checks, by area |
| `contribute-to-gsd-core` | yes       | yes         | yes     | yes    | yes: blocks under Checks, by area |
| `.planning/STATE.md`     | yes       | yes         | yes     | yes    | yes: the pending list, one entry out and one in |
| completed Qodana todo    | yes       | yes         | yes     | yes    | yes: moved to `completed/` with its resolution |
| decorator bean todo      | yes       | yes         | yes     | yes    | yes: `pending/`, beside the other upstream todos |

The other delivered files are unchanged.

---

_Verified: 2026-12-28T13:12:10Z_
_Verifier: Claude (gsd-verifier)_
