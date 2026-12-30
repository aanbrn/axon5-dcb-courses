---
phase: quick-261230-pud
verified: 2026-12-30T12:25:36Z
status: passed
score: 8/8 must-haves verified
covered_files:
  - ".planning/PROJECT.md"
  - ".planning/notes/2026-12-20-full-work-plan-to-phase-4.md"
  - ".planning/quick/261230-pud-reduce-the-key-decision-rows-of-project-/261230-pud-PLAN.md"
  - ".planning/quick/261230-pud-reduce-the-key-decision-rows-of-project-/261230-pud-SUMMARY.md"
  - ".planning/todos/completed/2026-12-20-reduce-the-key-decision-rows-of-planning-project-md-to-decis.md"
  - "docs/adr/0002-codeql-kotlin-analysis.md"
  - "docs/adr/0003-governance-gate-trust-boundary.md"
  - "docs/adr/0010-test-levels-as-jvm-test-suites.md"
  - "docs/adr/0013-upstream-records-and-workaround-markers.md"
  - "docs/adr/0014-claude-code-skills-and-mcp-servers.md"
  - "docs/adr/0018-qodana-profile-and-axon-framework-plugin.md"
  - "docs/adr/0020-decision-records-as-diagnostic-events.md"
  - "docs/adr/0021-idempotency-keys-inside-the-decision.md"
  - "docs/adr/0026-one-narrow-decision-model-per-slice.md"
  - "docs/adr/0033-execution-of-the-build-logic-testkit-suite.md"
  - "docs/adr/0037-main-ruleset-binds-administrators-and-requires-no-approval.md"
  - "docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md"
  - "docs/adr/0046-seven-day-renovate-cooldown-and-its-exceptions.md"
  - "docs/adr/0050-routine-renovate-updates-cost-little-review-and-ci-time.md"
  - "docs/adr/0058-test-fixtures-hold-only-test-helpers.md"
covered_digest: "v4:sha256:7143252e287f27923adfaa5edda6733a18a270bc4c820c0c59cfc5350f89e2de"
behavior_unverified: 0
overrides_applied: 0
---

# Quick Task 261230-pud: Verification Report

**Task goal:** the Key Decision rows of `.planning/PROJECT.md` whose decision an ADR owns hold the decision line and the
ADR id and no longer retell the rationale of that ADR, nothing is lost that no ADR holds, the todo is closed and unit F9
of the work plan has its done line.

**Verified:** 2026-12-30T12:25:36Z, HEAD `c01e7f12`, base `4d94a7d1`

**Status:** passed, with two warnings that lie outside the goal

**Re-verification:** No, initial verification

## Goal Achievement

### Observable Truths

| #   | Truth | Status   | Evidence |
| --- | ----- | -------- | -------- |
| 1   | A row whose reason an ADR gives holds the decision and the ADR id, with no second telling of the reason | VERIFIED | 11 Rationale cells hold ids only. The upstream-first row keeps the half that no ADR gives. The 8 other rows that name an ADR keep a reason that their ADR does not give (table below). |
| 2   | Every reason and fact that was cut stands in the named ADR | VERIFIED | Each of the twelve rows read against its ADRs (table below). |
| 3   | A reason that no ADR gives is still in the table | VERIFIED | No cut removed such a reason. "Be useful to the products we depend on" is still in the upstream-first row. |
| 4   | Three columns, 41 rows, outcomes unchanged except the governance clause | VERIFIED | Cell by cell against `4d94a7d1`: 41 rows of 3 cells. In 11 of the changed rows the Decision cell differs by the moved id only, or not at all. The twelfth (upstream-first) keeps its Decision cell. One Outcome cell differs, the governance row. |
| 5   | The other 29 rows and the rest of the file are byte for byte unchanged | VERIFIED | Byte comparison of both versions: 172 lines each, the only differing lines are 115, 116, 127, 129, 133, 137, 138 and 147 to 151. |
| 6   | `generate-claude-md` leaves `.claude/CLAUDE.md` unchanged and documents that cite a row still find it | VERIFIED | Lint step `claude-md`: 7 sections equal. The line width, test class suffix, Qodana and BOM rows that other files cite are unchanged. |
| 7   | No file cites a text that the change removed | VERIFIED | Search of tracked files for 17 removed phrases, whitespace normalised so wrapped text counts. The one hit, `.planning/STATE.md` on "revisit on a second maintainer", cites ADR-0003 by name, which holds it. |
| 8   | The todo is closed with its outcome and unit F9 has its done line | VERIFIED | The todo is in `todos/completed/` with `completed`, `status` and `## Outcome`, and is gone from `pending/`. The counts in the outcome (11 rows, the Qodana row and 7 more) match the table. F9 reads "done on 2026-12-30: quick task 261230-pud" in the form of the other units. |

**Score:** 8/8 truths verified

### The twelve changed rows against their ADRs

| Row | Cut | Where it stands (file number:line in `docs/adr/`) | Lost |
| --- | --- | ------------------------------------------------- | ---- |
| Narrow decision model | A shared model reads all and collides like an aggregate | 0026:27-28 | No |
| Decision records, idempotency keys | No single stream to replay; no second source of truth | 0020:24, 0021:42 | No |
| Upstream-first | Keep local hacks visible and removable | 0013:14 ("findable, justified and removable") | No |
| Claude Code skills | Better AI-assisted development; skills are code, reviewed | 0014:11 and 0014:25, 0043:22 | No |
| Test Suites and Test Fixtures | Separation of levels; shared fixtures without duplication | 0010:23, 0058:11 | No. ADR-0058 states the need (another module already has the helper), not the word "duplication". |
| Governance gate | One maintainer; `pull_request_target` risk; revisit triggers | 0003:48, 0003:61, 0003:110-111 | No |
| CodeQL | Two spikes saw no Kotlin source under isolated projects | 0002:29, 0002:47 and the attempt table | No. The ADR is more exact: attempt 1 aborted, attempt 2 saw no source. |
| Gradle wrapper 9.9.3 | The inspection failed the required `qodana` gate until the wrapper moved | 0046:70 | No. ADR-0046 says "the gate"; "required `qodana`" stands in ADR-0018 and in the Qodana row. |
| `functional-test` skip | Longest job; most pull requests cannot change its result | 0033:32-34 | No |
| Renovate rebases | Every merge rebased every pull request and reran CI | 0050:26 | No |
| `main` ruleset | Scorecard warning; an approval would block every merge | 0037:22-24, 0037:61 | No |
| Wrapper kept by Renovate | Failed from the day of a release; seven-day cooldown | 0018:280-282 | No |

### The rows that name an ADR and keep a reason

Read or searched against the named ADR: ADR-0044, 0007, 0034, 0008, 0045, 0041, 0010 and 0018. None gives the reason
that its row keeps. The closest call is the Buildpacks row: ADR-0008 has the driver "one build toolchain (Gradle) for
every image" and notes on JVM defaults, but it takes Buildpacks over Jib and Dockerfiles as already decided.

### Required Artifacts and Key Links

| Artifact or link | Status | Details |
| ---------------- | ------ | ------- |
| `.planning/PROJECT.md` | VERIFIED | Holds `\| One narrow decision model per command slice \| ADR-0026 \|`. |
| Completed todo | VERIFIED | Holds `## Outcome`. |
| Work plan note | VERIFIED | Holds the F9 done line. |
| `PROJECT.md` to `docs/adr/` | WIRED | Plain ids, each names an existing record. No Markdown link in the file. |
| `.claude/CLAUDE.md` to `PROJECT.md` | WIRED | The rows of Decision Precedence are unchanged. |

Data-flow trace, behavioural spot-checks and probes: not applicable, the change holds texts only. Decision coverage: not
applicable, a quick task has no CONTEXT.md.

### Plan Verify Commands and Lint

| Command | Result |
| ------- | ------ |
| Verify 1, `diff rows` through `git apply --unidiff-zero --reverse --check` | exit 0 |
| Verify 2, `python quotes`, `grep -cx '25 quotes found'` | 1, exit 0 |
| Verify 3, `--numstat` of `PROJECT.md` against the merge base | 12 and 12, exit 0 |
| Guard of verify 2, one quoted word changed in a scratch copy of ADR-0037 | stops with the assertion, as it should |
| `mise x -- scripts/lint.sh typos vale editorconfig claude-md claude-md-citations link-cycles link-anchors reuse` | exit 0, 8 passed, 0 failed. Vale printed 5 warnings, none in a file of this change. |

### Requirements Coverage

| Requirement | Status | Evidence |
| ----------- | ------ | -------- |
| DOC-03 (ADRs record every significant decision) | SATISFIED | No record changed, and every row still points at the reason it lost. |

### Review Questions of ADR-0029 (section Confirmation), whole artifacts

| Artifact | Purpose | One owner | Links | Name | Place |
| -------- | ------- | --------- | ----- | ---- | ----- |
| `.planning/PROJECT.md` | yes | **no** (warnings below) | yes, no link at all | yes, GSD prescribes it | yes, nothing added or moved |
| Completed todo | yes | yes, it states no rule | yes | yes | yes, moved by the GSD verb |
| Work plan note | yes | yes for this change (F9 adds no rule). As a planning record its unit texts retell their todos, which predates the change. | yes | yes | yes |

## Findings (warnings, none blocks the goal)

1. **A copy that the plan does not name.** `.planning/PROJECT.md:18` states "a 7-day minimum release age", the rule
   that ADR-0046 owns. The plan says that one copy stays outside the task, and there is at least this second one. The
   pending todo "Make ADR-0046 the one owner of the seven-day cooldown" does not list `PROJECT.md`. It predates the
   change and lies outside the Key Decisions table. ADR-0029 files such a copy in the one todo at its owner.
2. **The known leftover has no todo.** `.planning/PROJECT.md:117`, the `Coming from aggregates` row: its Outcome retells
   the removal of the reader test, and the Decision cell names the shape check and the author's reading, all of which
   ADR-0044 decides. The plan and the SUMMARY name it, but no file in `todos/pending/` covers it. The Working Rule "No
   half measures" speaks against leaving a known "no" open without a decision of the author.

### Notes

- A strict reading of question 2 would also reach Outcome cells that tell what was delivered in the words of an ADR
  decision: lines 127 (ADR-0013), 129 (ADR-0043) and 133 (ADR-0010, ADR-0058). I count them as delivery records, not as
  copies.
- `.planning/STATE.md:168` still lists the todo as pending, with its old path. The plan leaves `STATE.md` to the
  orchestrator. Other lines of that list are already dangling in the same way.
- The todo outcome does not mention that one Outcome cell lost its revisit clause. The SUMMARY does.

## Not Checked

- No Gradle build, no Qodana run, no shell-test step and not the other lint steps, as the task asked. The SUMMARY's run
  of the whole lint on `02efa28a` was not repeated.
- No `.env` file was opened.
- The ADRs were read at the passages a row depends on, several of them not from start to end. For the 21 rows that name
  no ADR, the absence of an ADR that gives their reason rests on keyword searches of `docs/adr`.
- The sections of `PROJECT.md` outside the table were read once for copies, not compared with every possible owner.
- The pull request, CI and the merge, which have not happened.

---

_Verified: 2026-12-30T12:25:36Z_
_Verifier: Claude (gsd-verifier)_
