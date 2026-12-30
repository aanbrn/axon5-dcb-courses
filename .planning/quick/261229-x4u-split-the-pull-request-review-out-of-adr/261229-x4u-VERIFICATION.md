---
phase: quick-261229-x4u
verified: 2026-12-30T00:35:57Z
status: passed
score: 6/6 must-haves verified
covered_files:
  - ".claude/CLAUDE.md"
  - ".github/workflows/ci.yml"
  - ".github/workflows/dependency-submission.yml"
  - ".planning/codebase/ARCHITECTURE.md"
  - ".planning/codebase/INTEGRATIONS.md"
  - ".planning/notes/2026-12-20-full-work-plan-to-phase-4.md"
  - ".planning/quick/261229-x4u-split-the-pull-request-review-out-of-adr/261229-x4u-PLAN.md"
  - ".planning/quick/261229-x4u-split-the-pull-request-review-out-of-adr/261229-x4u-SUMMARY.md"
  - ".planning/todos/completed/2026-12-20-split-the-pull-request-review-out-of-adr-0045-or-rename-its.md"
  - "docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md"
  - "docs/adr/0057-required-dependency-review-of-pull-requests.md"
  - "scripts/ci/wait-for-dependency-snapshots.sh"
covered_digest: "v4:sha256:ff1187dd14e0df82922c3b2f86750349eeb565bd3b521cb5abe0720fc32dd8ca"
behavior_unverified: 0
overrides_applied: 0
re_verification:
  previous_status: human_needed
  previous_score: 6/6
  gaps_closed: []
  gaps_remaining: []
  regressions: []
advisory: []
---

# Quick task 261229-x4u Verification Report

**Goal:** ADR-0045 holds the decision on vulnerability alerts from a submitted Gradle graph, ADR-0057 holds the
required dependency review of pull requests, no decision or reason of the old record is lost or changed, and every
citation names the record that now decides the cited thing.

**Verified:** 2026-12-30, on HEAD `4c2d096b` (first on `6abdde2e`) against base `dcecc4a4`
**Status:** passed
**Re-verification:** Yes, after `788eed98` (wording for W2 and R1 to R4), `a0c0f177` (merge of `main`, `mise.toml` and
`mise.lock` only) and `4c2d096b` (the SUMMARY and the closed todo record the four later sentences)

All six must-haves hold, no blocker was found and the author has confirmed the clarity of both records. One hand-off to
the orchestrator is open (W1).

## Goal Achievement

### Observable Truths

| # | Truth | Status | Evidence |
|---|---|---|---|
| 1 | The review of pull requests is found by title and file name in ADR-0057, which decides the job, the wait and the graph of a pull request | VERIFIED | Title and file name name "dependency review" and "pull requests"; bullets "The graph of a pull request" and "The review of a pull request" with "Why it is required" and "The wait" |
| 2 | The alerts are found in ADR-0045, whose title names no review | VERIFIED | The title equals the H1 of commit `0e97603f`; ten rules on source, omissions, fix and email |
| 3 | Every sentence of the old record stands word for word in exactly one record, except the listed ones | VERIFIED | Own comparison script, not the plan's. The split at `6abdde2e` has the 24 exceptions of the SUMMARY table. On `a0c0f177` there are 28: 104 stayed, 66 moved, 8 shared headings, order kept. The plan's wording names 24; the four more are later wording changes on review findings, listed below and, since `4c2d096b`, in the SUMMARY. None changes a decision or loses a reason |
| 4 | Every live citation names the record that owns the cited rule | VERIFIED | `git grep` over tracked files, each hit read in context, see Citations |
| 5 | The two workflows and the wait script behave as before | VERIFIED | With comment lines removed, all three files are identical to `dcecc4a4`; `test-wait-for-dependency-snapshots.sh` run on `6abdde2e`: 167 passed, 0 failed. No script or workflow changed since |
| 6 | The todo lies in completed with its outcome, and unit F5 is marked done | VERIFIED | Renamed with `status: completed` and an Outcome section; the F5 line carries the done mark |

**Score:** 6/6 (0 present but behavior-unverified)

### Old record, passage by passage

| Passage of the old ADR-0045 | Result |
|---|---|
| Front matter | Both records keep the decisions of 2026-12-18; ADR-0057 names where they were first recorded |
| Context | Chain, empty graph and Guava alert stay. The graph from `main` only moved to ADR-0057, in the past tense. The alert found by hand stays |
| Question | Split in two; ADR-0045 links to ADR-0057 for the review part |
| Drivers | Six stay, three moved (before the merge, forks, a graph not seen) |
| Options | Alert options stay, the five review options moved, one level up |
| Chosen options and rules | Split; "Eleven rules" is now "Ten rules", and ten bullets stand there |
| Submission bullet | `main`, filter and job key stay; the snapshot of a pull request moved |
| Review bullet, with its four sub-bullets | Moved whole |
| Consequences | Three good and five bad moved; the rest stays. In both: nothing. Gone: "On a pull request the wait then fails the review", whose fact ADR-0057 states as a good consequence |
| Confirmation | Split; the one shell test is named in both, each for its own part. The proof on a pull request is in ADR-0057 and referenced from ADR-0045 (W3) |
| More Information | Alert measurements, POM, GitHub's own submission and the Guava alert stay; the review measurements, both actions, forks and the two later updates moved; "stays at v6.4.1" is replaced by a current statement, true for the pins at `e8fca55a` (v6.5.0) |

No decision changed. The new sentences of ADR-0057 state nothing that the old record did not decide.

### Exceptions added by `788eed98`

The table above describes the split at `6abdde2e`. These four old sentences stood word for word there and no longer do:

| # | Old sentence | Now | Record |
|---|---|---|---|
| 25 | "... the timeouts of the two submission jobs ..." (the bound of the wait) | "... the timeouts of the job that generates the graph and the job that submits it ..." | 0057 |
| 26 | "On `main` a missing graph still shows only in the check below." | "still" removed | 0045 |
| 27 | "... runs the Gradle generation once more." | "... runs the Gradle build that generates the graph once more." | 0057 |
| 28 | "... its Dependency submission run ends with both jobs ..." | "... its Dependency submission run generates and submits the graph ..." | 0057 |

Three more edits touch text that was already new or already an exception: "A Dependabot alert (ADR-0045)", "the same
job key, which names the job that generated the graph," and "The dependency review of pull requests (ADR-0057)".

Each was checked against the workflows and the other record:

- "the job that generated the graph" agrees with ADR-0045's definition, the workflow name with the id of the `generate`
  job.
- The bound names 20 + 10 minutes in the order generate, submit, as `dependency-submission.yml:31,67` sets them.
- "generates and submits the graph" asks for the same proof as "ends with both jobs", and excludes the green run that
  resolves no graph.
- "Dependabot alert" and "dependency review of pull requests" name what the sentence meant before.

Each term that R1 to R4 named is now explained where the record uses it.

### Citations

| Place | Record | Holds the cited rule |
|---|---|---|
| `ci.yml:669` (the review) | 0057 | Yes |
| `ci.yml:705` (every alert is fixed) | 0045 | Yes |
| `dependency-submission.yml:5` and `:58` (what is submitted, jobs, own workflow, excluded projects) | 0045 | Yes |
| `dependency-submission.yml:11` (pull requests and forks) | 0057 | Yes |
| `wait-for-dependency-snapshots.sh:12` | 0057 | Yes |
| `ARCHITECTURE.md:246,248`, `CLAUDE.md:374,376`, `INTEGRATIONS.md:132,136-137` | 0045 for `main`, 0057 for the review and pull requests | Yes |
| `.github/SECURITY.md:65`, `docs/tooling.md:572` | 0045 | Yes |
| `renovate.json5:39`, ADR-0046:62, ADR-0050:53 | 0045 | Yes |
| `platform/build.gradle.kts:27`, `PROJECT.md:141`, `STACK.md:81` | 0045 | Yes |
| ADR-0005:60 | 0045 | Yes |
| UP-0037:30, the todo on `axoniq-testcontainer`, work plan line 536 | 0045 | Yes |

The other hits are history (STATE rows, the audit note, quick batches, completed todos, the F5 heading).

**D4 of the SUMMARY:** no person has to judge it any more. Each place names a rule that stands in exactly one record,
and reading it next to that section settles the match.

### Required Artifacts and Key Links

No citation changed since `6abdde2e`. `verify.artifacts`: 4 of 4 passed. `verify.key-links`: 5 of 5 verified. `.claude/CLAUDE.md` equals what
`generate-claude-md` writes (`claude-md` step, rerun). `claude-md-citations` passed too, and
`link-cycles` and `link-anchors` pass on `a0c0f177`. The two map documents change only the cited record and keep their lines otherwise.

### Comments

- All three files change in comments only.
- `dependency-submission.yml:8-11`: "decides this part" reads correctly. "This part" is the paragraph on pull requests
  and forks, and ADR-0057 decides all of it. The path cannot fit on line 10.
- `wait-for-dependency-snapshots.sh:12-13`: wrapping is right; the joined line would be 121 characters.
- `ci.yml:669`: ragged, 101 characters in a paragraph wrapped near 120, and "a need of" would still fit (I1).

### Behavioral Spot-Checks

| Behavior | Command | Result | Status |
|---|---|---|---|
| The wait and its wiring (`6abdde2e`) | `mise x -- bash scripts/ci/test-wait-for-dependency-snapshots.sh` | 167 passed, 0 failed | PASS |
| Generated sections and links (`6abdde2e`) | `mise x -- scripts/lint.sh claude-md claude-md-citations link-cycles link-anchors` | 4 passed | PASS |
| Prose and links with the merged Vale 3.33.1 (`a0c0f177`, again on `4c2d096b`) | `mise x -- scripts/lint.sh vale typos link-anchors link-cycles` | 4 passed; 0 Vale errors, 5 warnings in files this task does not change | PASS |

The Gradle checks (`checkAdrs`, `checkUpstreamRecords`, `spotlessCheck`, both architecture suites) were not repeated;
the orchestrator reports that they passed on the content of `788eed98`. No probes apply.

### Review questions of ADR-0029

| Artifact | 1 purpose | 2 one owner | 3 links | 4 name | 5 place |
|---|---|---|---|---|---|
| ADR-0057 | yes | no (W3, kept) | yes | yes | yes: `docs/adr/`, next free number, as in the earlier splits |
| ADR-0045 | yes | no (W3, kept) | yes | yes | yes |
| `ci.yml` comment, wait script header | yes | no, inherited (I3) | yes | yes | yes |
| `dependency-submission.yml` | yes | yes | yes | yes | yes |
| Map documents, `CLAUDE.md`, work plan note, todo | yes | yes (`CLAUDE.md` is generated) | yes | yes | yes |

## Findings

### Open

| ID | Severity | Where | Finding |
|---|---|---|---|
| W1 | Warning | `.planning/STATE.md:187` | The line still links to the moved pending todo at `4c2d096b`. The orchestrator takes it out in its STATE.md update: confirm that this is in the commit of the pull request |

### Closed since the first verification

| ID | Closed by |
|---|---|
| W2 | `788eed98`: "still" removed |
| R1 | `788eed98`: the alert is named a Dependabot alert at its first mention |
| R2 | `788eed98`: the job key is explained where ADR-0057 first uses it |
| R3 | `788eed98`: the two jobs are described by what they do |
| R4 | `788eed98`: ADR-0045 names the dependency review of pull requests |
| I4 | `a0c0f177` merged `main`, and the prose lint passes with Vale 3.33.1 |
| N1 | `4c2d096b`: the todo names no count and points to the SUMMARY, which lists the four later sentences |

### Kept

| ID | Finding |
|---|---|
| W3 | The proof of a change of the submission stands in ADR-0045:159 and ADR-0057:113. The plan keeps it, because each record says how a change of its part is proven |
| R5 | Ten rules in one flat list in ADR-0045, inherited from the old record |
| I1 | `ci.yml:669` wraps short |
| I2 | ADR-0057:150 "all 204 pull requests so far" and :144 `gradle/actions` v6.4.1; ADR-0045:102,141 link v6.4.1 sources while the pins are v6.5.0 |
| I3 | The comment above the job `dependency-review` and the header of the wait script repeat reasons that ADR-0057 holds, as before this task |

No `TBD`, `FIXME` or `XXX` marker was added by the change.

## Human Verification Required

None.

Resolved: the clarity of ADR-0045 and ADR-0057, each read on its own. The author read both on 2026-12-30 and answered,
as the orchestrator reports: "No remarks, both documents are clear."

## Gaps Summary

None. The split is complete and faithful.

---

_Verified: 2026-12-30_
_Verifier: Claude (gsd-verifier)_
