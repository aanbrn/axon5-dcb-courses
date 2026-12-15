---
phase: quick-261215-i6k
plan: 01
subsystem: docs
tags: [learnings, routing, tooling, adr, templates]
requires: []
provides:
  - "The 26 learnings of phases 1-3 routed to docs/tooling.md, the ADR, upstream-record and event-model-slice templates and ADR-0001, ADR-0011 and ADR-0020, or handed to the orchestrator"
affects: [docs/tooling.md, docs/templates, docs/adr]
actuals:
  tokens: 2740
  tasks: 3
  commits: 3
plan_head_before: 0ecbab22c565afc77f4900b0b19869d244add677
plan_head_after: cfb40b57cfd739c3f68cd7c3af6f2ba892b52d81
tech-stack:
  added: []
  patterns: ["a dated Amendment paragraph plus a More Information note and a new front matter date for an ADR change"]
key-files:
  created: []
  modified:
    - docs/tooling.md
    - docs/templates/adr.md
    - docs/templates/event-model-slice.md
    - docs/templates/upstream-record.md
    - docs/adr/0001-workflow-permissions-and-required-checks.md
    - docs/adr/0011-local-runtime-and-doctor.md
    - docs/adr/0020-decision-records-as-diagnostic-events.md
key-decisions:
  - "The rule about jobs that run pull-request code is scoped to read-only reporting jobs, because the Gradle jobs of ci.yml receive the optional cache encryption key"
  - "The doctor rule for a check over another tool's state file lives in ADR-0011, the owner of the doctor rules, not in docs/tooling.md"
requirements-completed: []
duration: 55min
completed: 2026-12-15
status: complete
---

# Phase quick-261215-i6k Plan 01: Route the learnings of phases 1-3 Summary

**26 learnings of phases 1-3 now sit with their owners: 20 written or sharpened across seven documents, 5 merged into a rule that an owner already states, and 1 handed to the orchestrator because its owner is a governed path.**

## Performance

- **Duration:** about 55 min
- **Completed:** 2026-12-15
- **Tasks:** 3
- **Files modified:** 7 (and this SUMMARY)

## Accomplishments

- docs/tooling.md carries the routed operational rules: package vetting before a tool moves into the main table, lefthook auto-install, local Renovate runs, Action updates, settings as code, the `mise lock` order, doctor in a worktree, shell-test `PATH` and assertions, Vale findings and the Markdown line width.
- ADR-0001 and ADR-0011 each carry one new dated `Amendment of 2026-12-15` paragraph, ADR-0020 one sharpened bullet, each with a More Information note and the execution day as its front matter `date`.
- The ADR template, the Event Modeling slice template and the upstream-record template carry the routed guidance.
- No LEARNINGS.md, no governed path and nothing in the section Reviews of docs/tooling.md changed.

## Routing

Item numbers follow the table of the plan. Every heading is copied byte for byte from the LEARNINGS.md file named in the first column, and the awk command of the plan lists the same 26 headings. After batch 261215-i6h has merged, the orchestrator removes the rows whose Outcome is not "handed to the orchestrator" from the named LEARNINGS.md files, and takes the one hand-off (item 14, see Notes for the orchestrator) to the author.

| #   | Source LEARNINGS.md | Exact item heading                                                                       | Owner and section                                                                                                                | Outcome                                                              |
| --- | ------------------- | ---------------------------------------------------------------------------------------- | -------------------------------------------------------------------------------------------------------------------------------- | -------------------------------------------------------------------- |
| 1   | 01-LEARNINGS.md     | Package-legitimacy gate before the first install, answered by the author                 | docs/tooling.md, Planned tools                                                                                                   | sharpened                                                            |
| 2   | 01-LEARNINGS.md     | lefthook auto-installs hooks on `run`                                                    | docs/tooling.md, Getting started, step 3                                                                                         | written                                                              |
| 3   | 01-LEARNINGS.md     | Local Renovate platform needs tracked files                                              | docs/tooling.md, Notes, bullet "Trying a Renovate change locally"                                                                | written                                                              |
| 4   | 01-LEARNINGS.md     | Local Renovate dry runs prove config, not hosted behaviour                               | docs/tooling.md, Notes, bullet "Trying a Renovate change locally"                                                                | merged into existing rule (the bullet of item 3)                     |
| 5   | 01-LEARNINGS.md     | The pedantic zizmor persona is a standing requirement                                    | docs/adr/0001-workflow-permissions-and-required-checks.md, Decision Outcome, amendment of 2026-12-15                             | written                                                              |
| 6   | 01-LEARNINGS.md     | Settings as code with a read-only-by-default script                                      | docs/tooling.md, Notes, bullet "Settings as code" after "Branch protection"                                                      | written                                                              |
| 7   | 01-LEARNINGS.md     | Action automerge may rarely fire                                                         | docs/tooling.md, Notes, bullet "GitHub Actions updates"                                                                          | written                                                              |
| 8   | 02-LEARNINGS.md     | The Axon Server digest is the Docker Hub index digest                                    | Image comment of `gradle/libs.versions.toml` (Ryuk tag, index digest) and the Axon Server package rule comment of `renovate.json5` | merged into existing rule (already owned, nothing written)           |
| 9   | 02-LEARNINGS.md     | Renovate looks Axon Server up on Docker Hub via `overridePackageName`                    | Axon Server package rule comment of `renovate.json5` (the Docker Hub lookup)                                                     | merged into existing rule (already owned, nothing written)           |
| 10  | 02-LEARNINGS.md     | With `locked = true`, `mise lock` must run before `mise install`                         | docs/tooling.md, Notes, the `mise.lock` bullet                                                                                   | sharpened                                                            |
| 11  | 02-LEARNINGS.md     | The GSD check fails in an isolated executor worktree                                     | docs/tooling.md, Environment check (doctor), bullet "The GSD checks belong to the main checkout"                                 | written                                                              |
| 12  | 02-LEARNINGS.md     | Shell tests need `bash` and `env` on the restricted PATH; check order can hide failures  | docs/tooling.md, Lint, bullet "Shell tests"                                                                                      | sharpened (the shellcheck part: see Notes, owner CONVENTIONS.md)     |
| 13  | 02-LEARNINGS.md     | ADRs must list only options actually weighed                                             | docs/templates/adr.md, Required sections paragraph                                                                               | sharpened                                                            |
| 14  | 02-LEARNINGS.md     | Repoint, never delete, a governance boundary case                                        | `scripts/governance/test-check-pr.sh`, comment above the boundary cases (governed path)                                          | handed to the orchestrator                                           |
| 15  | 02-LEARNINGS.md     | Record link targets at the released tag                                                  | docs/templates/upstream-record.md, Root cause                                                                                    | written                                                              |
| 16  | 02-LEARNINGS.md     | Untrusted text reaches the workflow command channel only behind a prefix or after escaping | docs/adr/0001-workflow-permissions-and-required-checks.md, amendment of 2026-12-15                                             | written                                                              |
| 17  | 02-LEARNINGS.md     | Advisory CI job shape                                                                    | docs/adr/0001-workflow-permissions-and-required-checks.md, amendment of 2026-12-15                                               | written (scoped to read-only reporting jobs, see Deviations)         |
| 18  | 02-LEARNINGS.md     | Governing a module convention plugin that registers a check                              | Boundary rule of `governance/governed-paths.txt` (lines 29-41)                                                                   | merged into existing rule (already owned, nothing written)           |
| 19  | 02-LEARNINGS.md     | Read-only doctor check over a tool's own state file, with validated output               | docs/adr/0011-local-runtime-and-doctor.md, section `doctor`, amendment of 2026-12-15 (re-routed from docs/tooling.md)            | written                                                              |
| 20  | 02-LEARNINGS.md     | State a spike-only confirmation honestly in an ADR                                       | docs/templates/adr.md, Confirmation paragraph                                                                                    | written                                                              |
| 21  | 02-LEARNINGS.md     | Plan 02-02 contained ordering and signal mistakes                                        | docs/tooling.md, Notes: the `mise.lock` bullet (ordering half) and the bullet "Trying a Renovate change locally" (validator half) | merged into existing rule (both halves)                              |
| 22  | 03-LEARNINGS.md     | Event Modeling pages: rendered SVG, tests named, decision IDs kept out                   | docs/templates/event-model-slice.md, Diagram, Consistency boundary, Rejection codes and References paragraphs                    | written (the `<picture>`, Source link and `Test:` parts already there) |
| 23  | 03-LEARNINGS.md     | Axon provides correlation data once, at the start of handling                            | docs/adr/0020-decision-records-as-diagnostic-events.md, bullet "A reference on every event"                                      | sharpened                                                            |
| 24  | 03-LEARNINGS.md     | Documented facts need checks against sources                                             | docs/templates/event-model-slice.md, Given/When/Then paragraph                                                                   | written                                                              |
| 25  | 03-LEARNINGS.md     | Vale, typos and Prettier shape prose                                                     | docs/tooling.md, Prose and spelling, bullets "A finding" and "Line width"                                                        | sharpened and written                                                |
| 26  | 03-LEARNINGS.md     | Measured margin next to the derivation in an ADR                                         | docs/templates/adr.md, Confirmation paragraph                                                                                    | written                                                              |


## ADR-0029 review

The three questions of the Confirmation of ADR-0029: (1) the purpose in one sentence with one reason to change, (2) every rule written only here, (3) every link pointing to an owner.

- `docs/tooling.md` (ADR-0029): (1) yes, the inventory of the pinned tools and how to use them, though the page keeps the findings of the todo below; (2) yes for the new text, each rule appears once and the settings-as-code bullet points to the header of the script instead of copying its modes, but the Shell tests bullet still restates the Build Rule of `.claude/CLAUDE.md` as before, which the todo `2026-12-14-make-docs-tooling-md-follow-adr-0029.md` already tracks; (3) yes, the new links point to ADR-0001 and to the scripts that own the thing.
- `docs/templates/adr.md` (ADR-0029): (1) yes, the shape and guidance of an ADR; (2) yes, the three additions are written only here; (3) yes, it cites no other ADR as an example, as the plan asked, and the existing link to ADR-0029 points to the owner of the review question. No pending todo names this template.
- `docs/templates/event-model-slice.md` (ADR-0029): (1) yes, the shape and guidance of one slice page; (2) yes, the additions state the rules of the page once and cite ADR-0021 as the owner of the idempotency criterion; (3) yes. The guidance comment still names decision IDs (D-35, D-36) in its older paragraphs and tells the author to keep them out of the page text, which the new References paragraph states. No pending todo names this template.
- `docs/templates/upstream-record.md` (ADR-0029): (1) yes, the shape of an upstream record; (2) yes for the new sentence about link targets; the older publication paragraphs still restate ADR-0013, tracked by `2026-12-14-make-the-upstream-record-template-follow-adr-0029.md`; (3) yes, the new sentence links nothing.
- `docs/adr/0001-workflow-permissions-and-required-checks.md` (ADR-0029): (1) the ADR now has one more rule set about workflow safety, which fits its title on permissions and required checks, but the lint parity amendment of 2026-12-10 is still a second reason to change, tracked by `2026-12-14-make-adr-0001-follow-adr-0029.md`; (2) yes, the amendment states each rule once and repeats none of the Decision Outcome bullets; (3) yes, no new link.
- `docs/adr/0011-local-runtime-and-doctor.md` (ADR-0029): (1) the amendment belongs to the doctor half of the record, which the pending todo `2026-12-14-make-adr-0011-follow-adr-0029.md` already says should be a record of its own; the new text adds no third reason to change; (2) yes, the rule is written in the owner of the doctor rules and is not copied into docs/tooling.md, which restates the new rule nowhere; (3) yes, no new link.
- `docs/adr/0020-decision-records-as-diagnostic-events.md` (ADR-0029): (1) yes, how decision records are stored as events; (2) yes, the sharpened bullet states the order the KDoc of `DecisionReferenceProvider` documents without copying its code, and the todo `2026-12-14-make-adr-0020-follow-adr-0029.md` tracks a different bullet (Type restriction); (3) yes, no new link.

## Notes for the orchestrator

- **Item 14 (governed owner).** Propose to the author, for the comment above the governed boundary cases of `scripts/governance/test-check-pr.sh`: "When a path in a case is retired or moved, repoint the case to the path that keeps its intent instead of deleting it, and rerun this test." Nothing was written there.
- **Item 12, shellcheck part.** The fixes (SC2034, SC2016, SC2088) are instances of the shellcheck-clean rule that `.planning/codebase/CONVENTIONS.md` owns; per the author decision of 2026-12-14 no `shellcheck disable` is routed anywhere.
- **Item 18.** The Boundary rule of `governance/governed-paths.txt` already states the boundary. The learning's advice to leave the applying line outside the boundary is superseded by the author decision of 2026-11-24 that governs `courses.kotlin-library`. ADR-0015 stays unchanged.
- **Items 8 and 9.** Nothing written; owners are the Axon Server package rule comment of `renovate.json5` (the Docker Hub lookup) and the image comment of `gradle/libs.versions.toml` (the Ryuk tag and the multi-architecture index digest).
- **The pedantic persona is a review duty, not a gate.** The `lint` job runs zizmor's default persona. ADR-0001 now says the pedantic run (`mise x -- zizmor --offline --no-progress --persona=pedantic .github/workflows .github/actions`) is part of every workflow change review. Today it prints "No findings to report" (5 ignored, 6 suppressed). The auditor persona adds 6 `secrets-outside-env` findings, accepted: `GRADLE_ENCRYPTION_KEY` passed through `with:` (`cache-encryption-key`) in 5 jobs of `.github/workflows/ci.yml` (lines 80, 149, 260, 397, 534), and `SETTINGS_READ_TOKEN` in the step environment (`GH_TOKEN`) of `.github/workflows/settings-drift.yml` (line 45). Only variable names are recorded, never values.
- **Prettier version.** The catalog pins Prettier 3.10.2, and the check of the plan ran at that version. The batch note named 3.10.1, which is stale.
- **Item 11 and Getting started step 9.** Step 9 of docs/tooling.md still says to install the project capability "once per clone and once per worktree", while the new doctor bullet says GSD is absent in a linked agent worktree. The new bullet is limited to the `gsd` and `gsd-capabilities` checks as the plan said; the step 9 wording was not touched. The author may want to reconcile them.
- **Grounding of item 11.** In this executor worktree `.claude/gsd-*` is absent, so `DOCTOR_SKIP_GRADLE=1 mise x -- scripts/doctor.sh` printed `fail  gsd: .claude/gsd-file-manifest.json is missing, so GSD is not installed` with the fix `npx -y @opengsd/gsd-core@<pin> --claude --local`, and `skip  gsd-capabilities: GSD is not installed in this checkout, see the gsd check`. The bullet is grounded in that run, not only in `scripts/doctor.sh` lines 400 and 531.
- **Not committed here.** This SUMMARY is left uncommitted in the worktree on purpose (the batch constraints say the orchestrator commits it); the three commits hold only the seven documents.
- **After the batch merges.** Remove from the three LEARNINGS.md files exactly the items of the Routing table except the rows "handed to the orchestrator" (14), and decide item 14 with the author.

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 1 - Bug] Rule on jobs that run pull-request code scoped to read-only reporting jobs**
- **Found during:** Task 3 (ADR-0001 amendment)
- **Issue:** The plan's wording "A job that runs pull-request code gets no secret" is false for the Gradle jobs of `ci.yml`, which run pull-request code and receive the optional `GRADLE_ENCRYPTION_KEY`. The learning itself is about read-only reporting jobs.
- **Fix:** The amendment states the rule for a read-only reporting job that runs pull-request code, such as the advisory job of the upstream records. The rule about event values reaching a `run:` script only through `env` stays for every workflow, which `grep` over the workflows confirms.
- **Files modified:** docs/adr/0001-workflow-permissions-and-required-checks.md
- **Commit:** cfb40b57

**2. [Rule 1 - Bug] Auditor-only finding of the settings drift workflow named accurately**
- **Found during:** Task 3
- **Issue:** The plan says both auditor-only secrets are passed through `with:`. `SETTINGS_READ_TOKEN` is in the environment of a step.
- **Fix:** The amendment names "the optional cache encryption key that a job passes to `setup-gradle` through `with:`" and "the token of the settings drift check" without a claim about `with:` for the second.
- **Files modified:** docs/adr/0001-workflow-permissions-and-required-checks.md
- **Commit:** cfb40b57

**3. [Rule 3 - Blocking] SUMMARY not committed**
- **Issue:** The plan commits the SUMMARY in the task commits and a last SUMMARY commit; the dispatch constraints forbid committing docs artifacts.
- **Fix:** Followed the constraints: three content commits, SUMMARY left for the orchestrator.

**Total deviations:** 3 (2 Rule 1, 1 Rule 3). **Impact:** wording accuracy only; no scope change.

## Issues Encountered

- Vale rejected a possessive of Prettier in the new Line width bullet; reworded to "the Prettier option".
- A reflow slip left two over-long lines in docs/tooling.md and ADR-0020 while editing; fixed before the commits.

## Task Commits

1. **Task 1: one learning per owner kind** - `8328ea50` (docs)
2. **Task 2: tooling-page learnings and the doctor rule in ADR-0011** - `9aebc268` (docs)
3. **Task 3: ADR-0001 amendment, two templates** - `cfb40b57` (docs)

## Verification

Commands ran from the repository root of the worktree through `mise x --` where it applies.

- `mise x -- ./gradlew spotlessCheck checkAdrs checkToolingInventory :architecture-rules:architectureTest :code-rules:architectureTest --console=plain`: BUILD SUCCESSFUL, run on the content of `8328ea50`, `9aebc268` and `cfb40b57` after each commit's edits.
- `bash scripts/adr/shape-check.sh docs/adr/0020-decision-records-as-diagnostic-events.md`: `shape: PASS`, on `8328ea50`.
- `mise x -- scripts/lint.sh editorconfig typos vale latin-script link-cycles`: 5 of 5 steps passed, on `cfb40b57` (and after each task's edits).
- `mise x -- zizmor --offline --no-progress --persona=pedantic .github/workflows .github/actions`: "No findings to report" (5 ignored, 6 suppressed), on `cfb40b57`; the auditor persona printed the 6 `secrets-outside-env` findings listed above.
- `mise x -- npx --yes "prettier@3.10.2" --check` over the seven documents: "All matched files use Prettier code style!", on `cfb40b57`.
- The grep gates of the three tasks (each `EXPECT>=1` or `==1` value): all met on `cfb40b57`.
- Full `mise x -- scripts/lint.sh`: `lint summary: 14 steps, 14 passed, 0 failed, 0 skipped, 0 partial`, `lint: all selected steps passed`, on `cfb40b57` (the commit is the HEAD of the branch; this SUMMARY is untracked and lint reads tracked files only). Shell tests step: 70 passed in the last test run it printed, 0 failed.
- No Kotlin or Gradle file changed, so `scripts/qodana.sh` did not run.

## Self-Check: PASSED

The seven documents exist, the three commits `8328ea50`, `9aebc268` and `cfb40b57` are ancestors of HEAD, the coverage gate prints no missing heading, and the scope gate prints no path outside the eight files of the plan.
