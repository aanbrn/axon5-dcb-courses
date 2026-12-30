---
phase: quick-261230-pud
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - .planning/PROJECT.md
  - .planning/todos/pending/2026-12-20-reduce-the-key-decision-rows-of-planning-project-md-to-decis.md
  - .planning/todos/completed/2026-12-20-reduce-the-key-decision-rows-of-planning-project-md-to-decis.md
  - .planning/notes/2026-12-20-full-work-plan-to-phase-4.md
files_deleted:
  - .planning/todos/pending/2026-12-20-reduce-the-key-decision-rows-of-planning-project-md-to-decis.md
autonomous: true
requirements: [DOC-03]

estimate:
  tokens: 10000
  raw_tokens: 20000
  tasks: 1
  confidence: high

must_haves:
  truths:
    - "In every Key Decision row whose reason an ADR gives, the reader finds the decision and the id of that ADR, and no second telling of the reason"
    - "Every reason that was cut can be read in the ADR that the row names: each quote of the proof table stands in its ADR word for word"
    - "A reason that no ADR gives is still in the table, also in a row that names an ADR"
    - "The GSD workflows still find the columns Decision, Rationale and Outcome with 41 rows, and every outcome is unchanged, except that the governance row no longer repeats when ADR-0003 is to be revisited"
    - "generate-claude-md leaves .claude/CLAUDE.md unchanged, and the documents that cite a row by its name still find it"
  artifacts:
    - path: ".planning/PROJECT.md"
      provides: "The Key Decisions table with twelve reduced rows"
      contains: "| One narrow decision model per command slice | ADR-0026 |"
    - path: ".planning/todos/completed/2026-12-20-reduce-the-key-decision-rows-of-planning-project-md-to-decis.md"
      provides: "The closed todo with its outcome"
      contains: "## Outcome"
    - path: ".planning/notes/2026-12-20-full-work-plan-to-phase-4.md"
      provides: "The done line of unit F9"
      contains: "done on 2026-12-30: quick task\n261230-pud"
  key_links:
    - from: ".planning/PROJECT.md"
      to: "docs/adr/"
      via: "the plain-text ids ADR-NNNN in the Rationale cells. The file holds no Markdown link to a record"
    - from: ".claude/CLAUDE.md"
      to: ".planning/PROJECT.md"
      via: "Decision Precedence, which sends agents to the rows with CICD-02, GH-05, GH-07, INFRA-09 and INFRA-11"
---

<objective>
The Key Decisions table of `.planning/PROJECT.md` lists 41 decisions with a reason and an outcome. For some of them an
ADR gives the same reason, so it is written twice, and the two texts can drift apart. After this task the table gives
such a decision and names the ADR, and only the ADR gives the reason. Where no ADR gives the reason, the table keeps it.

Purpose: question 2 of ADR-0029, one owner for each rule.
Output: twelve shorter rows, the closed todo and the done line of unit F9.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/PROJECT.md
@.planning/todos/pending/2026-12-20-reduce-the-key-decision-rows-of-planning-project-md-to-decis.md

## The changed rows, and where each cut reason stands

Every row of the table was read next to the records on its topic. 20 of the 41 rows name an ADR, and twelve of those
change. The id moves from the Decision cell into the Rationale cell, which then answers "why" with the place of the
answer.

<!-- proof: start -->
| Row | What is cut | The ADR passage that holds it |
|---|---|---|
| One narrow decision model per command slice | A shared model reads everything its commands need and collides as often as an aggregate | ADR-0026, Coming from aggregates: "a shared one would have to read everything all of its commands need, and it would then collide as often as the aggregate did" |
| Decision records and idempotency keys | DCB decisions have no single stream to replay; a resend must not need a second source of truth | ADR-0020, Coming from aggregates: "no single stream and version number describe what the decision saw". ADR-0021, In this project: "A deduplication store beside the event store would be a second source of truth that can disagree with the journal" |
| Upstream-first | keep local hacks visible and removable | ADR-0013, Context: "a workaround is temporary, so it must be findable, justified and removable when upstream fixes the defect" |
| Claude Code skills | Better AI-assisted development; skills are code and must be reviewed | ADR-0014, Context: "the agents benefit from vetted skills" and "both are an input to code changes and a supply chain surface"; Decision Drivers: "Third-party skills and servers are untrusted input until a human has reviewed that exact content". ADR-0043, Decision Drivers, for the own skills: "A procedure that lives in the memory of one machine is not reviewed and not shared" |
| Gradle JVM Test Suites and Java Test Fixtures | Clean separation of test levels; shared fixtures without duplication | ADR-0010, Decision Drivers: "The boundary between levels must be a real infrastructure boundary, not a convention"; Three suites from one convention: "the level is a build concept with its own sources, dependencies, fork settings and task". ADR-0058, Context: "A test of one module often needs a helper that another module already has" and "a module keeps them there, its own suites take them from there, and another module takes them into its tests" |
| Governance gate | One-maintainer repository; a `pull_request_target` split adds risk without a second maintainer. In the Outcome: revisit on a second maintainer or external contributors | ADR-0003, Considered Options, on `pull_request_target`: "For one maintainer, that risk outweighs the gain"; Decision Outcome: "accept the residual for this one-maintainer repository"; When to revisit: "a second person gets merge rights" and "pull requests from external contributors, including forks, become a regular way to contribute" |
| CodeQL analyses workflows only | Two extraction spikes saw no Kotlin source under isolated projects | ADR-0002, Decision Outcome: "the spike did not extract a single Kotlin file"; Spike: "Time box: two extraction attempts"; Context: "The build uses Gradle 9.9.2 with Isolated Projects" |
| Gradle wrapper 9.9.3 | Qodana's `LatestMinorVersion` inspection failed the required `qodana` gate on every pull request until the wrapper moved | ADR-0046, Decision Outcome, the exceptions: "because the `LatestMinorVersion` inspection failed the gate of every pull request until the wrapper moved" |
| Skipping the build-logic TestKit suite | The suite is the longest CI job, and most pull requests cannot change its result | ADR-0033, Context, problem 1: "the longest job of the workflow, and most pull requests, such as documentation, upstream records and domain code, cannot change its result" |
| Renovate rebases | Every merge to `main` rebased every open Renovate pull request and reran all its CI jobs | ADR-0050, Context: "by default Renovate rebases every open pull request of its own whenever `main` moves, and each rebase runs every CI job again" |
| The `main` ruleset | Scorecard's Branch-Protection check warned that the rules did not bind administrators, and with one maintainer a required approval would block every merge | ADR-0037, Context, on that check: "the rules did not apply to administrators"; Decision Outcome: "with no bypass any required approval would block every pull request of the one maintainer" |
| Renovate alone keeps the Gradle wrapper current | The inspection failed every pull request from the day a newer Gradle appeared, while Renovate proposes the wrapper only after its seven-day cooldown | ADR-0018, Gradle version freshness: "every pull request failed from the day of a Gradle release until the wrapper moved, while Renovate proposes the update only after its seven-day cooldown" |
<!-- proof: end -->

## The rows that name an ADR and stay

In these eight rows the ADR takes the choice as given or decides only a part of it. Only the table gives the reason.

| Row | What only the table says |
|---|---|
| Scenario-led `Coming from aggregates` sections (ADR-0044) | Correct but abstract ADR bridges did not reach the readers. ADR-0044 decides who confirms clarity |
| TypeID for entity IDs (ADR-0007) | Why TypeID. ADR-0007 starts from that choice and decides the codec |
| CLI tools pinned via mise (ADR-0034 in the Outcome) | Why mise. ADR-0034 decides the check of the doctor |
| Cloud Native Buildpacks (ADR-0008) | The built-in SBOM and the rebase of the base image. ADR-0008 starts with "The project decided" |
| BOM alignment (ADR-0045) | Why BOMs, and the rule on release trains. ADR-0045 covers alerts on transitive dependencies |
| `renovate[bot]` exemption for the mise lock files (ADR-0041) | The reason for the sidecar files, which ADR-0041 does not mention |
| Suffix of JVM test classes (ADR-0010) | The reason. ADR-0010 states the rule without one |
| Qodana JVM Community as a required gate (ADR-0018) | The compiler, detekt and ktfmt cannot see what only IntelliJ IDEA reports. ADR-0018 takes the required gate as given |

The other 21 rows name no ADR, and a search of `docs/adr` found none that gives their reason. They stay.

## What the todo says and what is true today

- It names five rows. Four of them change. The fifth, `:146` on Qodana, does not retell ADR-0018: quick task 261217-kf2
  had already reduced it.
- The rule holds for eight more rows that the todo does not name. One of them is `:149` on the Renovate rebase, which
  had to wait for its owner. That is ADR-0050 since quick task 261230-8si, so nothing blocks this task.

## Who reads the table

| Reader | What it needs | After the change |
|---|---|---|
| Decision Precedence in `.claude/CLAUDE.md` | The rows with the ids it lists | Unchanged rows |
| `.planning/codebase/CONVENTIONS.md` and its generated copy | The Maximum line width row | Unchanged row |
| `.planning/ROADMAP.md`, the row on TEST-11 | The test class suffix row | Unchanged row |
| ADR-0018 | The Key Decision of 2026-11-22 on Qodana | Unchanged row |
| The skill `dependency-conflict-resolver` | The rows on versions and BOMs | Unchanged rows |
| The GSD workflows for a phase transition, the end of a milestone and resuming work | Three columns, and outcomes they can audit | Same columns, 41 rows |
| `generate-claude-md` | Title, What This Is, Core Value and Constraints | It does not read the table |

## Decisions of this plan

| Decision | Reason | Strongest counter-argument |
|---|---|---|
| The id moves into the Rationale cell | The id stands once, no cell is empty, and the columns keep their meaning | Most rows that stay have it in the Decision cell. There it names the record of a part, and the reason follows in its own cell |
| Upstream-first keeps the id in the Decision cell and half of its reason | "Be useful to the products we depend on" stands in no ADR | None |
| Reasons that only the table gives do not move into ADRs | Nothing is written twice, so nothing can drift. Moving them would edit eight accepted records | An ADR is where a reader looks for a reason. When such a record is next changed, the reason can move |
| Outcome cells stay | They say what was delivered and when. The one clause that is cut is a condition, and ADR-0003 states it more exactly | None |
| No sentence above the table explains the form | ADR-0029 owns the rule, and a sentence would copy it | None |

## Owners and ADR-0029

The reasons belong to the ADRs in the proof table, the question about copies to ADR-0029, and the generated sections to
ADR-0028. This plan changes none of these records.

1. Purpose: `.planning/PROJECT.md` is the project context that GSD reads. The change does not touch that.
2. One owner: not everywhere. The change repairs the rows of the proof table. One copy stays outside this task: the
   Outcome of the row on the `Coming from aggregates` sections still tells that the reader test was removed on
   2026-12-12, which ADR-0044 decides and tells. The SUMMARY repeats this finding.
3. Links: the file has no Markdown link and no path to a record, only ids, and stays so.
4. Name: GSD prescribes it.
5. Place: nothing is added or moved. The cut reasons already stand in their records.

## Exact texts

The rows, as a patch without context lines, made at 67eacd15 and applied there in a scratch clone:

```diff rows
diff --git a/.planning/PROJECT.md b/.planning/PROJECT.md
--- a/.planning/PROJECT.md
+++ b/.planning/PROJECT.md
@@ -115,2 +115,2 @@
-| One narrow decision model per command slice (ADR-0026) | A shared model reads everything its commands need and collides as often as an aggregate | ✓ Good — Phase 3 |
-| Decision records as diagnostic events, idempotency keys inside the decision (ADR-0020, ADR-0021) | DCB decisions have no single stream to replay; a resend must not need a second source of truth | ✓ Good — Phase 3 |
+| One narrow decision model per command slice | ADR-0026 | ✓ Good — Phase 3 |
+| Decision records as diagnostic events, idempotency keys inside the decision | ADR-0020, ADR-0021 | ✓ Good — Phase 3 |
@@ -127 +127 @@
-| Upstream-first: report defects and gaps upstream (ADR-0013) | Be useful to the products we depend on; keep local hacks visible and removable | ✓ Phase 2 (UPS-01 to UPS-04): records in `docs/upstream/` with two-way markers checked by `checkUpstreamRecords`; upstream reports and fixes follow ADR-0030 |
+| Upstream-first: report defects and gaps upstream (ADR-0013) | Be useful to the products we depend on | ✓ Phase 2 (UPS-01 to UPS-04): records in `docs/upstream/` with two-way markers checked by `checkUpstreamRecords`; upstream reports and fixes follow ADR-0030 |
@@ -129 +129 @@
-| Vetted Claude Code skills plus own project skills (ADR-0014) | Better AI-assisted development; skills are code and must be reviewed | ✓ Phase 2 (AIDEV-01, AIDEV-03): third-party skills vetted under ADR-0014 and enabled as plugins, project skills tracked in the repository (ADR-0043); their plugin follows in Phase 8 (AIDEV-02) |
+| Vetted Claude Code skills plus own project skills | ADR-0014, ADR-0043 | ✓ Phase 2 (AIDEV-01, AIDEV-03): third-party skills vetted under ADR-0014 and enabled as plugins, project skills tracked in the repository (ADR-0043); their plugin follows in Phase 8 (AIDEV-02) |
@@ -133 +133 @@
-| Gradle JVM Test Suites + Java Test Fixtures | Clean separation of test levels; shared fixtures without duplication | ✓ Phase 2 (TEST-11, TEST-12, ADR-0010): the `test`, `componentTest` and `integrationTest` suites of `courses.test-suites`, shared helpers in `testFixtures` guarded by `checkTestFixtures` (ADR-0058) |
+| Gradle JVM Test Suites + Java Test Fixtures | ADR-0010, ADR-0058 | ✓ Phase 2 (TEST-11, TEST-12, ADR-0010): the `test`, `componentTest` and `integrationTest` suites of `courses.test-suites`, shared helpers in `testFixtures` guarded by `checkTestFixtures` (ADR-0058) |
@@ -137,2 +137,2 @@
-| Governance gate trusts the pull request's own merge ref (ADR-0003) | One-maintainer repository; a `pull_request_target` split adds risk without a second maintainer | ✓ Accepted residual WR-06; revisit on a second maintainer or external contributors |
-| CodeQL analyses workflows only; Kotlin analysis deferred (ADR-0002) | Two extraction spikes saw no Kotlin source under isolated projects | — Deferred with re-enable criteria in ADR-0002 |
+| Governance gate trusts the pull request's own merge ref | ADR-0003 | ✓ Accepted residual WR-06 |
+| CodeQL analyses workflows only; Kotlin analysis deferred | ADR-0002 | — Deferred with re-enable criteria in ADR-0002 |
@@ -147,5 +147,5 @@
-| Gradle wrapper 9.9.3 adopted on 2026-12-01 as an exception to the seven-day Renovate cooldown (ADR-0046) | Qodana's `LatestMinorVersion` inspection failed the required `qodana` gate on every pull request until the wrapper moved | ✓ 2026-12-01 (author decision) |
-| The CI `functional-test` job skips the build-logic TestKit suite on a pull request that changes none of its inputs (ADR-0033) | The suite is the longest CI job, and most pull requests cannot change its result | ✓ 2026-12-01 (author decision) |
-| Renovate rebases the pull requests it does not automerge only when they conflict (ADR-0050) | Every merge to `main` rebased every open Renovate pull request and reran all its CI jobs | ✓ 2026-12-01 (author decision) |
-| The `main` ruleset binds administrators and requires no approval (ADR-0037) | Scorecard's Branch-Protection check warned that the rules did not bind administrators, and with one maintainer a required approval would block every merge | ✓ 2026-12-02 (author decision) |
-| Renovate alone keeps the Gradle wrapper current, and the committed Qodana profile switches `LatestMinorVersion` off (ADR-0018) | The inspection failed every pull request from the day a newer Gradle appeared, while Renovate proposes the wrapper only after its seven-day cooldown | ✓ 2026-12-02 (author decision) |
+| Gradle wrapper 9.9.3 adopted on 2026-12-01 as an exception to the seven-day Renovate cooldown | ADR-0046 | ✓ 2026-12-01 (author decision) |
+| The CI `functional-test` job skips the build-logic TestKit suite on a pull request that changes none of its inputs | ADR-0033 | ✓ 2026-12-01 (author decision) |
+| Renovate rebases the pull requests it does not automerge only when they conflict | ADR-0050 | ✓ 2026-12-01 (author decision) |
+| The `main` ruleset binds administrators and requires no approval | ADR-0037 | ✓ 2026-12-02 (author decision) |
+| Renovate alone keeps the Gradle wrapper current, and the committed Qodana profile switches `LatestMinorVersion` off | ADR-0018 | ✓ 2026-12-02 (author decision) |
```

The outcome, appended to the todo after an empty line:

```markdown outcome
## Outcome

Closed in quick task 261230-pud on 2026-12-30.

- All 41 rows were read, not only the five named above. In eleven rows the Rationale cell now holds only the id of the
  ADR that gives the reason: ADR-0002, ADR-0003, ADR-0010 with ADR-0058, ADR-0014 with ADR-0043, ADR-0018, ADR-0020 with
  ADR-0021, ADR-0026, ADR-0033, ADR-0037, ADR-0046 and ADR-0050. The row on upstream-first lost the half of its reason
  that ADR-0013 gives.
- The Qodana row (`:146`) stays, and so do seven more rows that name an ADR. Their reason stands in no ADR, so the table
  is its only owner.
- No decision changed, and no generated section of `.claude/CLAUDE.md`.
```

Unit F9 of the work plan. The two lines

```markdown old
**F9. Quick: Reduce the Key Decision rows of .planning/PROJECT.md to decision and ADR** — `.planning/PROJECT.md`, regen.
Depends on F7. Size M. ~0.6M.
```

become

```markdown new
**F9. Quick: Reduce the Key Decision rows of .planning/PROJECT.md to decision and ADR** — done on 2026-12-30: quick task
261230-pud

- Files: `.planning/PROJECT.md`. The generated sections of `.claude/CLAUDE.md` did not change.
- Depends on F7. Size M. ~0.6M.
```

The check of the proof table, which the second verify command runs. It finds each quote in its ADR, whatever other
branches have merged since, and counts the rows and columns of the table:

```python quotes
import pathlib
import re

plan = next(pathlib.Path(".planning/quick").glob("261230-pud-*/261230-pud-PLAN.md")).read_text()
proof = plan.split("<!-- proof: start -->")[1].split("<!-- proof: end -->")[0]
checked = 0
for passage in re.split(r"(?=ADR-\d{4}, )", proof)[1:]:
    record = next(pathlib.Path("docs/adr").glob(f"{passage[4:8]}-*.md"))
    text = " ".join(record.read_text().split())
    for quote in re.findall(r'"([^"]+)"', passage):
        assert quote in text, f"{record.name} does not say: {quote}"
        checked += 1

project = pathlib.Path(".planning/PROJECT.md").read_text()
table = project.split("| Decision | Rationale | Outcome |\n")[1].split("\n\n")[0].splitlines()[1:]
assert len(table) == 41, f"{len(table)} rows"
assert all(len(row.split(" | ")) == 3 for row in table), "a row without three cells"
print(f"{checked} quotes found")
```
</context>

<tasks>

<task type="tracer">
  <name>Task 1: Reduce the twelve rows, close the todo and mark unit F9 done</name>
  <files>.planning/PROJECT.md, .planning/todos/pending/2026-12-20-reduce-the-key-decision-rows-of-planning-project-md-to-decis.md, .planning/todos/completed/2026-12-20-reduce-the-key-decision-rows-of-planning-project-md-to-decis.md, .planning/notes/2026-12-20-full-work-plan-to-phase-4.md</files>
  <read_first>
The Key Decisions table of `.planning/PROJECT.md`, and the proof table and the exact texts of this plan.
  </read_first>
  <action>
Work from the root of the checkout. First run the second verify command. It has to pass before anything is cut, because
it proves that the ADRs still say what the rows are about to lose. When a quote is missing, stop and report the row.

Take the block `diff rows` out of this plan with the `sed` pair of the first verify command and pipe it into `git apply
--unidiff-zero`. When it is refused because the table has changed, make the same replacements with the Edit tool. Change
no other line of the file. When the table no longer has 41 rows, the second verify command stops: read the new row by
the rule of this plan and report it.

Close the todo with `node /Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/bin/gsd-tools.cjs query todo
complete` and the file name of the todo. The verb moves the file, which deletes it under `pending` as this plan
declares, and writes `completed` and `status`. Append the block `markdown outcome` after an empty line. Replace the two
lines of unit F9 with the block `markdown new`. When the verb wrote another date than 2026-12-30, use that date in both
texts. Leave `.planning/STATE.md` to the orchestrator.

Commit the paths of `files_modified`, the deleted one included, as `docs(planning): let the Key Decision rows name the
ADR that gives the reason (quick task 261230-pud)`. Then run the fourth verify command with a timeout of 1800000 ms. It
took about ten minutes in planning, and its step `eol` needs a clean tree. Its step `claude-md` runs
`generate-claude-md` on a copy and compares. `.claude/CLAUDE.md` has to stay as it is, so when that step reports a
difference, find out why, and never edit a generated section by hand. Fix a finding at its cause and commit again.
No Gradle build and no Qodana run: Spotless and the architecture rules do not read these files. Push nothing.

None of the files is governed (`governance/governed-paths.txt`).
  </action>
  <verify>
    <automated>P=.planning/quick/261230-pud-reduce-the-key-decision-rows-of-project-/261230-pud-PLAN.md; sed -n '/^```diff rows$/,/^```$/p' "$P" | sed '1d;$d' | git apply --unidiff-zero --reverse --check  # exit status [HEAD=1 EXPECT==0 @67eacd15]</automated>
    <automated>set -o pipefail; P=.planning/quick/261230-pud-reduce-the-key-decision-rows-of-project-/261230-pud-PLAN.md; sed -n '/^```python quotes$/,/^```$/p' "$P" | sed '1d;$d' | python3 -I - | grep -cx '25 quotes found'  # must hold before and after the cut [HEAD=1 EXPECT==1 @67eacd15 GUARD MUTATION: change a word of a quoted passage in its ADR, or drop a cell or a whole row of the table, and the script stops with an assertion, so the count is 0]</automated>
    <automated>base=$(git merge-base origin/main HEAD) && stat=$(git diff --numstat "$base" -- .planning/PROJECT.md) && [[ $stat == 12$'\t'12$'\t'* ]]  # twelve lines replaced and no other line touched, exit status [HEAD=1 EXPECT==0 @67eacd15]</automated>
    <automated>mise x -- scripts/lint.sh</automated>
  </verify>
  <done>
The twelve rows name their ADR instead of retelling it, every cut reason is quoted from its ADR in the proof table, the
other 29 rows are unchanged, the todo lies in `completed` with its outcome, unit F9 has its done line, and the whole
lint passes on the commit, its step `claude-md` included.
  </done>
</task>

</tasks>

<threat_model>
ASVS level 1, block on high. No high threat is open.

## Trust Boundaries

| Boundary | Description |
|---|---|
| Repository to agents | GSD workflows and agents read the table as decisions to follow |
| This plan to the checkout | A patch and a script from a block of this plan run in the checkout |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|---|---|---|---|---|---|
| T-pud-01 | Repudiation | A reason that stood only in the table is lost | medium | mitigate | The proof table quotes the ADR for each cut, and the second verify command finds each quote in its record before and after the cut |
| T-pud-02 | Tampering | A decision or an outcome changes unnoticed along with its reason | medium | mitigate | The first verify command finds the twelve new rows exactly as the patch has them, outcomes included. The third fails when any other line of the file differs from `main` |
| T-pud-03 | Tampering | A generated section of `.claude/CLAUDE.md` changes | low | mitigate | The `claude-md` step of the lint, which compares the file with what `generate-claude-md` writes |
| T-pud-SC | Tampering | npm/pip/cargo installs | high | mitigate | Nothing is installed and no version changes |
</threat_model>

<detectors>
- api-coverage: the detector answered `detected: false`. The change touches texts only, so there is no coverage matrix.
- assumption-delta: skipped with `phase_unresolved`, because a quick task has no phase section in the roadmap.
- schema-gate: no ORM schema or migration file is touched, so no push task is needed.
- ai-integration: the change builds no AI system, so there is no AI-SPEC.md.
</detectors>

<source_audit>
| Source | Item | Covered by |
|---|---|---|
| GOAL | A row whose decision an ADR owns holds the decision and the id | Task 1, the patch |
| GOAL | A row without an ADR keeps its rationale | Task 1 changes none of them |
| GOAL | Nothing that stands only in the table gets lost | The proof table and the eight rows that stay, the second verify command |
| GOAL | Three columns for the GSD workflows | "Who reads the table", the second and third verify commands |
| GOAL | The generated sections follow, and `generate-claude-md` leaves no diff | The fourth verify command, step `claude-md` |
| GOAL | `scripts/lint.sh` passes | The fourth verify command |
| REQ | DOC-03 | Task 1 |
| RESEARCH, CONTEXT | Neither exists for a quick task | - |
</source_audit>

<verification>
- All four verify commands pass on the commit.
- `git show --stat --no-renames` of the commit lists the paths of `files_modified` only, with the pending todo deleted.
- `.planning/STATE.md` is unchanged.
</verification>

<success_criteria>
- A reader of the table finds each decision, and for its reason either the reason itself or the ADR that gives it.
- When one of these ADRs changes its reasoning, no row of the table has to change with it.
</success_criteria>

<output>
Create `.planning/quick/261230-pud-reduce-the-key-decision-rows-of-project-/261230-pud-SUMMARY.md` when done, in a
commit of its own. It holds the results of the four verify commands, the result line of the lint included, and the
answers to the review questions of ADR-0029 for the committed `.planning/PROJECT.md`.
</output>
