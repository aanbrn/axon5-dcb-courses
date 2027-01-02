---
phase: quick-270102-hko
plan: 01
subsystem: docs
tags: [adr, comments, ci, linting, upstream, licences]

requires:
  - phase: quick-270102-hd5
    provides: the first part of the comparison with the ADRs and the todo that tracks the rest
provides:
  - every place of the plan cites the owner of its decision (ADR-0001, 0002, 0012, 0013, 0016, 0017, 0019, 0029 to 0031, 0036, 0037, 0040, 0044 to 0050, 0057)
  - the reason for writing "for example" in ADR-0019 and the up-to-date branch rule in ADR-0037
affects: [Phase 5 npm licences, Phase 6 dependency locking]

actuals:
  tokens: 12844
  tasks: 1
  commits: 1
plan_head_before: 707da0badc334d136c966e4694ad7bc59008d623
plan_head_after: 6bd8532d26fccfd1011019afbc2b9a6f94293493

tech-stack:
  added: []
  patterns: []

key-files:
  created: []
  modified:
    - .claude/skills/independent-reviews/SKILL.md
    - .claude/skills/orchestrate-gsd/SKILL.md
    - .github/workflows/ci.yml
    - .github/workflows/dependency-submission.yml
    - .planning/todos/pending/2026-12-07-re-enable-gradle-lock-file-maintenance-with-a-seven-day-cool.md
    - .planning/todos/pending/2026-12-30-remove-every-retelling-of-a-decision-that-an-adr-owns.md
    - .vale.ini
    - _typos.toml
    - build-logic/src/main/kotlin/courses.diagrams.gradle.kts
    - build-logic/src/main/kotlin/courses.governance.gradle.kts
    - build-logic/src/main/kotlin/courses.licences.gradle.kts
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/UpstreamRecordCheck.kt
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/licences/DependencyLicenceCheck.kt
    - config/vale/styles/Courses/Axoniq.yml
    - docs/adr/0002-codeql-kotlin-analysis.md
    - docs/adr/0016-ci-dependency-downloads.md
    - docs/adr/0019-prose-linting-and-spell-checking.md
    - docs/adr/0030-upstream-publication-after-reviews-and-approval.md
    - docs/adr/0037-main-ruleset-binds-administrators-and-requires-no-approval.md
    - docs/adr/0048-documentation-for-people-and-skills-for-agents.md
    - docs/templates/doc-page.md
    - docs/tooling.md
    - gradle/libs.versions.toml
    - scripts/ci/wait-for-dependency-snapshots.sh
    - scripts/lint.sh
    - scripts/lint/latin-script.sh
    - scripts/lint/link-cycles.sh
    - scripts/upstream/changed-dependencies.sh

key-decisions:
  - "None beyond the plan: the three patches were applied as they stand"

patterns-established: []

requirements-completed: [DOC-03, CICD-08, UPS-04]

coverage:
  - id: D1
    description: "The places of the plan cite their owners and no cut line is back"
    requirement: DOC-03
    verification:
      - kind: other
        ref: "mise x -- python3 -I check.py origin/main facts.txt docs.diff todo.diff governed.diff (blocks of the PLAN)"
        status: pass
    human_judgment: true
    rationale: "The check proves that the cut lines are gone. That no other tracked live text retells one of these decisions rests on the comparison made while planning, which no test repeats."
  - id: D2
    description: "Each reason or fact that left a place stands at its owner"
    requirement: DOC-03
    verification:
      - kind: other
        ref: "check.py: 14 facts of facts.txt at their owners"
        status: pass
    human_judgment: false
  - id: D3
    description: "The texts that contradicted an owner agree with it, and the out-of-date facts of ADR-0002, 0019, 0030 and 0048 are correct"
    requirement: DOC-03
    verification: []
    human_judgment: true
    rationale: "Whether two texts agree in meaning is a reading judgment."
  - id: D4
    description: "The sixteen code and configuration files differ in their comments only"
    requirement: CICD-08
    verification:
      - kind: other
        ref: "check.py: 16 files compared, 0 problems"
        status: pass
      - kind: other
        ref: "mise x -- ./gradlew build --console=plain --no-watch-fs"
        status: pass
      - kind: other
        ref: "env -u GH_TOKEN mise x -- scripts/lint.sh shell-tests-and-isolation"
        status: pass
    human_judgment: false
  - id: D5
    description: "The todo holds only what is left, with four places for the author"
    requirement: DOC-03
    verification: []
    human_judgment: true
    rationale: "Whether the four places are stated rightly and completely is for the author to read."

duration: 27min
completed: 2027-01-02
status: complete
---

# Quick task 270102-hko: Cite the owner of each decision on CI, linting and documents Summary

**Comments and texts in 27 files that retold a decision of the 21 ADRs on CI, dependencies, upstream work, linting and
documents now cite its owner, no setting or command changed, and the todo keeps four places for the author.**

## Performance

- **Duration:** 27 min
- **Started:** 2027-01-02T07:07:23Z
- **Completed:** 2027-01-02T07:34:18Z
- **Tasks:** 1
- **Files modified:** 27 (123 lines added, 152 removed)

## Task Commits

1. **Task 1: Each place cites its owner, and each fact stands there** - `6bd8532d` (docs)

The SUMMARY is left uncommitted for the orchestrator.

## Places that changed

| Place | Owner | What happened | What it says now |
| --- | --- | --- | --- |
| `orchestrate-gsd`, step 4 | ADR-0041 | Corrected: ADR-0001 says nothing about governed paths | "Both files are governed paths (ADR-0041)" |
| `courses.licences.gradle.kts`, header | ADR-0012 | Cut: why the plugin is applied per module, and the reuse in phase 6 | What the plugin does, that ADR-0012 decides the policy and why both tasks run per module, and the two instructions |
| `DependencyLicenceCheck.kt`, KDoc | ADR-0012 | Cut: how the npm half joins | A further instance of the task can check the npm half of ADR-0012 |
| `UpstreamRecordCheck.kt`, KDoc, Markers | ADR-0013 | Cut: both directions of the rule, D-45 and the malformed markers | Markers and records agree as the Markers rules of ADR-0013 say |
| `courses.governance.gradle.kts`, above `checkUpstreamRecords` | ADR-0013 | Cut: the marker rule | Records and markers agree as ADR-0013 decides; where the syntax may stand as an example |
| `courses.diagrams.gradle.kts`, header of the diagrams | ADR-0017 | Cut: the pipeline, the pin and what the check compares | The render task and the check of ADR-0017; how `docker` is resolved |
| `ci.yml`, job `lint` | ADR-0036, header of `scripts/lint.sh` | Cut: the description of the steps | "ADR-0036 decides the two steps and why only the zizmor step gets the job token." |
| `dependency-submission.yml`, header | ADR-0057 | Cut: the sentence on forks | ADR-0057 decides this part and says what happens to a pull request from a fork |
| `dependency-submission.yml`, excluded projects | ADR-0045 | Cut: the reason | ADR-0045 names the excluded projects and says why this is a list of what to leave out |
| `dependency-submission.yml`, job `submit` | ADR-0045 | Cut: the description | An instruction: add no checkout and no Gradle run, because the job holds the write token |
| `wait-for-dependency-snapshots.sh`, header | ADR-0057 | Cut: "Why." and "The default bound" | ADR-0057 says why the review needs the wait and gives the reason for its bound; both defaults stand under Environment |
| `.vale.ini` | ADR-0019 | Cut: severity effects, reason for the scope, the lists that set nothing. Moved: "for example" | The sentence on `MinAlertLevel`, the scope and the default-level rules of ADR-0019, and the reason of each rule that is set |
| `_typos.toml` | ADR-0019 | Cut: what the locale accepts | ADR-0019 decides what the gate covers and that the locale stays at its default |
| `Courses/Axoniq.yml` | ADR-0019 | Cut: the spelling, its source and the vocabulary | The vendor name rule of ADR-0019, how the token matches, and that Vale never checks code spans |
| `scripts/lint.sh`, above `step_typos` | ADR-0019 | Cut: coverage, vendored style and reason for `--no-skip` | "ADR-0019 decides both commands, what they cover and why Vale runs with --no-skip." |
| `latin-script.sh`, header | ADR-0019 | Cut: the scope | ADR-0019 decides the scope; a binary file is skipped, and how the script recognises one |
| `docs/tooling.md`, row `latin-script` | ADR-0019 | Corrected: the owner was the script header, which cites the ADR | Links ADR-0019, Decision Outcome |
| `link-cycles.sh`, header | ADR-0029, ADR-0028 | Cut: what an artifact, a link and a record are, and what is not read | ADR-0029 owns the contract; how the script works |
| `changed-dependencies.sh`, header | ADR-0031, ADR-0013, ADR-0040 | Cut: what the advisory lists and where, the table of keys, products without a key. Corrected: a comment change counts for the wrapper, `.java-version` and `.nvmrc` | How a change is found, the escaping, why the output of Gradle is harmless, the skipped base and the exit codes |
| `libs.versions.toml`, comment of `guava` | ADR-0045 | Cut: the reason for the flavour | Keep the `-android` flavour, for the reason that ADR-0045 gives |
| `independent-reviews`, reason of 2026-12-11 | ADR-0044 | Cut: that sentence | The instruction alone |
| ADR-0016, the cooldown of ADR-0046 | ADR-0046 | Cut: the number | "The cooldown of ADR-0046 counts from that later time" |
| Todo of 2026-12-07, twice | ADR-0046 | Cut: the number; title and file name stay | "the cooldown of ADR-0046" |
| ADR-0019, Decision Outcome | `mise.toml`, `config/vale/README.md`, ADR-0046 | Corrected: these are the versions of the adoption. Cut: the number of days | "At adoption these were Vale 3.28.1, the style v0.7.2 and typos 1.52.2" |
| ADR-0037, Decision Outcome | itself | Added: the up-to-date branch | `strict_required_status_checks_policy` is true; no reason is given |
| ADR-0002, Context and Decision Outcome | itself, UP-0010 | Corrected: versions and module are those of the spike, extractors up to 2.4.2x. Added: UP-0010 follows the retry up | The criteria are unchanged, and the note says that the two records differ |
| ADR-0030, two sentences | itself | Corrected: UP-0001, UP-0020 and UP-0022 have a section Contract; the repository name | "have it now"; AxonIQ/AxonFramework |
| ADR-0048, first note of 2026-12-19 | itself | Corrected: the consequence it cited is gone | Batch 261219-p70 closed the todo |
| `docs/templates/doc-page.md`, found by the verifier | ADR-0017 | Corrected: it asked for fenced Mermaid blocks, which ADR-0017 rejects | "Write and embed a diagram as ADR-0017 decides" |

## Places that keep their text

| Place | Owner | Why it stays |
| --- | --- | --- |
| ADR-0015, ADR-0036 on the token, ADR-0003 on the own approval, ADR-0005 on dependency alerts, ADR-0018 and ADR-0033 on downloads and the wrapper, ADR-0043 on finding a skill | ADR-0001, ADR-0016, ADR-0037, ADR-0045, ADR-0046, ADR-0048 | Each uses the decision as a reason of its own and cites it, or is a dated note |
| ADR-0033 and ADR-0050, `update-dependencies`, `handle-incoming-pull-request` and `CONTRIBUTING.md` step 9, the up-to-date branch | ADR-0037 | They use the fact, and they name the ruleset or tell the reader what to do |
| ADR-0012, "Governed gate" | ADR-0041 | Its first sentence repeats the scope, but it says how ADR-0012 secures its own check |
| `LicencePolicy.kt`, KDoc | ADR-0012 | The contract of the class, which says more than the ADR |
| `NoticeCheck.kt`, `courses.governance.gradle.kts` on exceptions, `courses.licences.gradle.kts` on what ships, `NOTICE` | ADR-0012 | A short reason at its setting, and the disclosure that the ADR asks for |
| `CONCERNS.md` on Kotlin analysis and on cooldowns, `INTEGRATIONS.md` and `CONVENTIONS.md` of the codebase map, `SEED-261128-30k` | ADR-0002, ADR-0016, ADR-0040, ADR-0046 | They record a state or a risk in one clause and cite the owner |
| `CONTRIBUTING.md`, `SECURITY.md`, and `docs/tooling.md` on the lint, the reviews and the review of upstream pull requests | ADR-0001, ADR-0019, ADR-0030, ADR-0036, ADR-0044, ADR-0045, ADR-0048, ADR-0049 | Pages for people say what they meet and do (ADR-0048), and they link the ADR |
| `github-settings.sh`, `check-pr-title.sh`, `github-api-poll.sh`, `cooldown.sh`, `claude-md-citations.sh`, `scripts/lib/`, and the header of `lint.sh` with `resolve_token` | ADR-0029, ADR-0036, ADR-0037, ADR-0040, ADR-0046, ADR-0049 | The contract of each script and its output |
| `dependency-submission.yml`, every other comment, and `ci.yml` on `MISE_TOOLS` and `upstream-records` | ADR-0016, ADR-0031, ADR-0036, ADR-0045, ADR-0057 | Each explains the setting on the next line |
| `wait-for-dependency-snapshots.sh`, the rest of the header, and the tests of the changed scripts | ADR-0057 | ADR-0057 leaves the decision per poll to the script, and a test holds the values that it proves |
| `UpstreamRecordRules.kt`, `ExportUpstreamRecords.kt`, the other upstream tasks of `courses.governance.gradle.kts`, `CheckDiagrams.kt`, `RenderDiagrams.kt`, `DiagramStamp.kt`, `ComposeVersions.kt` on `mermaid_cli` | ADR-0013, ADR-0017, ADR-0031 | The contract of each class, and why a task is set up as it is |
| `PackageCycleArchitectureTest.kt`, `RuntimeClasspathArchitectureTest.kt`, `CiMavenMirrorFunctionalTest.kt`, `GradleFixtureRateLimitFunctionalTest.kt` | ADR-0016, ADR-0029, ADR-0045 | What each test proves and how it works |
| `docs/templates/adr.md`, `upstream-record.md`, `event-model-slice.md`, and the checks of `docs/event-model/overview.md` | ADR-0013, ADR-0017, ADR-0031, ADR-0044, ADR-0050 | Instructions to the writer, at the place that the ADRs name |
| `platform/build.gradle.kts` on GHSA-xxph-c9ww-hj94, `renovate.json5` on detekt, `governed-paths.txt`, `mise.upstream.toml`, `config/vale/README.md` | ADR-0019, ADR-0030, ADR-0031, ADR-0045, ADR-0050 | The reason of an entry, or the origin of the copy |
| The skills `merge-pull-request`, `update-dependencies`, `upstream-contribution`, the three `contribute-to-*`, `verify-before-commit`, `writing-for-readers`, `handle-incoming-pull-request`, and `AGENTS.md` | ADR-0019, ADR-0029, ADR-0030, ADR-0044, ADR-0048, ADR-0049, ADR-0050 | Steps that cite the ADR, with the values that the step needs |
| `PROJECT.md` and `ROADMAP.md` on upstream work, `REQUIREMENTS.md` UPS-01 to UPS-04 and GH-06, the decision log of `STATE.md` | ADR-0013, ADR-0019, ADR-0030, ADR-0037, ADR-0044, ADR-0046 | Delivery records, requirements and dated entries |

ADR-0047 has no place outside itself. What 270101-ofy and 270102-cdi settled is not repeated here.

## Open places

These stay unchanged, and the todo of 2026-12-30 lists them:

- `select-agent-skills` (three times) and ADR-0014 cite ADR-0044 for the rule that the author confirms the verdict on a
  skill. ADR-0044 covers only texts that people read. Either its scope grows, which changes a decision, or ADR-0014
  states the rule itself.
- The header of `changed-dependencies.sh` says that the output of Gradle reaches the job log unchanged. The rule on log
  text in ADR-0040 names no such exception. Either the ADR names it, or the script is wrong.
- No record says why the ruleset requires an up-to-date branch.
- ADR-0002 asks for a new try of CodeQL on Kotlin when either of two criteria holds, and the first, a real Kotlin module
  in phase 2, has come true. UP-0010 calls its removal criteria the same ones "made observable", but it leaves that one
  out and asks for a supporting bundle and a run. Which record is right decides whether the retry is due.

The todo also keeps the places that the first part left: the comment above `checkStaleSuppressions` (ADR-0035) and the
two places that contradict ADR-0008.

## Corrections

- `orchestrate-gsd` cited ADR-0001 for the governed paths; ADR-0041 owns them.
- `docs/tooling.md` gave the script header as the owner of the `latin-script` rule; ADR-0019 owns it.
- The header of `changed-dependencies.sh` said that a comment change is no change; for the wrapper, `.java-version` and
  `.nvmrc` any change of the file counts.
- ADR-0002, 0019, 0030 and 0048 gave an old state as the present one.

## Review questions of ADR-0029

Asked about the changed passages and their surroundings. The Confirmation section asks them about each whole artifact;
I did not reread every changed file whole, so for the rest of those files the answer rests on the planning comparison.

1. One purpose: yes, no artifact gained or changed a purpose.
2. Written only here: yes for the changed passages. One judgment call: the comment above `link_cycles_is_record` in
   `scripts/lint/link-cycles.sh` still enumerates the record class of ADR-0029. I read it as the contract comment of the
   function, which the plan keeps elsewhere (row of `resolve_token`), and added nothing to the todo.
3. Links to owners only: one place waits for a decision, and one was fixed.
   - ADR-0037, new paragraph: the plan let it name ADR-0033 and ADR-0050 as its users. ADR-0029, section Choosing the
     direction of a link, drops such a mention, so the orchestrator removed the sentence after the merge of the
     executor's branch.
   - ADR-0002, last line: "UP-0010 follows the retry up." The same ADR uses a fact of UP-0010 (the extractor range), and
     UP-0010 names the re-enable criteria of ADR-0002, so the two records mention each other. Whether the last line is a
     use or a mention depends on the open place about which record owns the criteria.
4. Names: yes, no name changed.
5. Place of each added or moved part:
   - "the prose writes "for example"": stood in `.vale.ini`, where no line sets the rule (it keeps its default), and now
     stands in the Severity list of ADR-0019, whose readers change the policy and which already gives the reasons of the
     other rules. `.vale.ini` points there.
   - The up-to-date branch: ADR-0037 is the record of the ruleset settings, next to the other settings of the ruleset.
     Compared: ADR-0033 and ADR-0050, which only use it, and `.github/rulesets/main.json`, which holds the value and can
     hold no comment.
   - The link to UP-0010: the end of the section Re-enable criteria of ADR-0002, read by whoever decides on the retry.
     Other ADRs link upstream records the same way (for example ADR-0006 and ADR-0024).

No new class, state field or helper.

## Verification

Commands ran from the root of the worktree. Those before the commit ran on the staged content, which is the content of
`6bd8532d`. `D` is the scratch directory of the task.

| Command | Result | Commit |
| --- | --- | --- |
| First verify line of the PLAN (writes the five blocks into `D`) | exit 0 | `707da0ba` |
| `mise x -- python3 -I D/check.py origin/main D/facts.txt D/docs.diff D/todo.diff D/governed.diff` | At the base: exit 1, 153 problems. Afterwards: 16 files compared, 149 cut lines, 14 facts, 0 problems | `707da0ba`, staged, and again `6bd8532d` |
| `git apply -R --check D/governed.diff` | exit 0 | staged |
| The five script tests of the third verify line, each through `env -u GH_TOKEN mise x -- bash` | 117, 167, 54, 68 and 181 passed, 0 failed | staged |
| `env -u GH_TOKEN mise x -- scripts/lint.sh actionlint zizmor shellcheck editorconfig reuse typos vale latin-script link-cycles link-anchors skill-mapping claude-md claude-md-citations claude-tracking` | 14 steps, 14 passed | staged |
| `mise x -- ./gradlew :build-logic:check --console=plain --no-watch-fs` | BUILD SUCCESSFUL in 5m 47s | staged |
| `mise x -- ./gradlew build --console=plain --no-watch-fs` | BUILD SUCCESSFUL in 2m 48s | staged |
| `scripts/qodana.sh` | exit 0, 0 problems, "analysing the committed HEAD 6bd8532d" | `6bd8532d` |
| `env -u GH_TOKEN mise x -- scripts/lint.sh --skip shell-tests-and-isolation` | 19 steps, 19 passed | `6bd8532d` |
| `env -u GH_TOKEN mise x -- scripts/lint.sh shell-tests-and-isolation` | 1 step, 1 passed (719s) | `6bd8532d` |
| `git diff --name-status --merge-base origin/main` | The 27 files with `M`, and the PLAN of this directory with `A` | `6bd8532d` |

Vale reports warnings only, in files or lines that this task did not change (for example line 84 of ADR-0030).

## Decisions Made

None - followed the plan as specified.

## Deviations from Plan

None in the changed files: `docs.diff` and `todo.diff` applied, and the edits of the 14 governed files equal
`governed.diff`.

Differences in how the work ran:

- The Gradle calls carried `--no-watch-fs`, and long commands wrote into logs in `D`.
- `.planning/STATE.md` was read in part (frontmatter, position, decisions, todos and blockers), not the table of quick
  tasks.

## Issues Encountered

None.

## User Setup Required

None. The pull request needs the label `governance-approved` from the author, because 14 changed files are governed.

## Next Phase Readiness

- For the orchestrator, as the PLAN says: the row of this task and the wording of "[Optional hardening]" in
  `.planning/STATE.md`.
- The two findings of review question 3 wait for a decision.

## Self-Check: PASSED

- FOUND: commit `6bd8532d`
- FOUND: the 27 modified files in that commit, no deletion, and a clean tree apart from this SUMMARY
