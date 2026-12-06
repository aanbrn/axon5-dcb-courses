---
phase: quick-261206-k2x
plan: 01
subsystem: upstream-records
tags: [upstream, gsd-core, docs, records]
requires:
  - phase: quick-261206-j1h
    provides: the reviewed UP-0022 to UP-0025 drafts
provides:
  - UP-0022 to UP-0025 as reported records linked to open-gsd/gsd-core#7037 to #7040
  - the pending generate-claude-md todo linking the four issues
affects: [docs/upstream, .planning/todos/pending]
key-files:
  created: []
  modified:
    - docs/upstream/0022-gsd-claude-md-link-mode-relative-imports.md
    - docs/upstream/0023-gsd-claude-md-embed-mode-drops-content.md
    - docs/upstream/0024-gsd-skill-description-folded-scalar.md
    - docs/upstream/0025-gsd-claude-md-auto-false-manual-edit.md
    - .planning/todos/pending/2026-12-05-report-gsd-generate-claude-md-defects-upstream.md
key-decisions:
  - "Records state the labels exactly as read back (needs-triage only, added by github-actions[bot]); the form's bug label is left to the maintainers"
  - "The only change inside any draft block is the cross-reference placeholder becoming #7037 in UP-0023 and UP-0025"
requirements-completed: [UPS-01, UPS-03]
duration: 6min
completed: 2026-12-06
status: complete
commits: 3
plan_head_before: edd49cd5584244f04915e4038f49ae112b68d307
plan_head_after: 8b8f1b37a581cc23d31a1ae29754563e125b4d0e
actuals:
  tokens: 14000
  tasks: 3
  commits: 3
---

# Phase quick-261206-k2x Plan 01: Record the publication of UP-0022 to UP-0025 Summary

The four GSD issue drafts are recorded as `reported` (open-gsd/gsd-core#7037, #7038, #7039, #7040), each with a
publication note grounded in a read-only read-back, drafts equal to the posted text field for field, and the pending
todo linking all four issues.

## What was done

- **Task 1 (tracer), a792068:** UP-0022 moved to `reported` with the #7037 URL and `reported: "2026-12-06"`. The drafted-state
  status paragraph became the PD-1 publication note (points 1 to 3 and 5 to 7); the Removal criteria sentence became
  past and present (PD-3).
- **Task 2, da8611c:** the same for UP-0023 (#7038), UP-0024 (#7039) and UP-0025 (#7040), with the `shell`-fence-only
  wording of point 2, and PD-1 point 4 for UP-0023 and UP-0025. The placeholder `#<UP-0022 issue>` became `#7037` in the
  `Workaround (if any)` field of the UP-0023 draft and in the `#6159` item of the UP-0025 draft.
- **Task 3, 8b8f1b3:** the four todo bullets name `(reported as [open-gsd/gsd-core#<n>](...))`; the closing line says
  the todo stays pending until link mode is fixed upstream and adopted in `.claude/CLAUDE.md`.

## Read-back log (read-only `gh`, 2026-12-06)

Commands: `gh issue view <n> -R open-gsd/gsd-core --json number,title,state,createdAt,labels,comments,assignees,milestone`,
`gh issue view <n> ... --json title,body` (inside the gate scripts), `gh issue view <n> ... --json labels` (gate), and
`gh api repos/open-gsd/gsd-core/issues/<n>/events` (GET, no field flags).

| Issue | State | Created (UTC) | Labels | Label actor | Comments | Assignees | Milestone |
|-------|-------|---------------|--------|-------------|----------|-----------|-----------|
| #7037 | open | 07:25:43 | `needs-triage` | `github-actions[bot]` (Bot), 07:25:52 | 0 | none | none |
| #7038 | open | 07:25:58 | `needs-triage` | `github-actions[bot]` (Bot), 07:26:06 | 0 | none | none |
| #7039 | open | 07:25:59 | `needs-triage` | `github-actions[bot]` (Bot), 07:26:07 | 0 | none | none |
| #7040 | open | 07:26:01 | `needs-triage` | `github-actions[bot]` (Bot), 07:26:11 | 0 | none | none |

Difference from the planning-time observations: none. A last read of #7040 at 07:45 UTC still showed zero comments and
only `needs-triage`. No maintainer comment exists on any of the four issues, so PD-7 has no hand-off.

## Gates (every command on the final HEAD 8b8f1b3 unless noted)

- `mise x -- ./gradlew checkUpstreamRecords checkAdrs spotlessCheck --console=plain`: BUILD SUCCESSFUL, also on
  a792068 (after Task 1) and da8611c (after Task 2).
- Reported-state gate (front matter, no stale drafted text, note content, no login or local path, every read-back label
  in a code span) for UP-0022 to UP-0025: n=0.
- Draft identity gate (title, 19-field form layout, every block field equal to the posted field, render fence removed)
  for UP-0022 to UP-0025: n=0.
- `#7037` placement gate (one in the UP-0023 Workaround field, one in the UP-0025 `#6159` bullet, a note in both records,
  none in the UP-0022 and UP-0024 blocks): n=0.
- Todo gate (four issue links, no `(open)` status, new pending condition, front matter, width at most 120): n=0.
- CI Lint steps over the tracked tree: actionlint ok, zizmor `--offline` no findings, shellcheck ok,
  editorconfig-checker ok, `reuse lint` compliant, typos ok, Vale 0 errors in 71 Markdown files, and the
  renormalisation check on a copy of the index (`git add --renormalize .` then `git diff --cached --exit-code --stat`)
  clean on the final HEAD.
- Per-task git-status equality gates: the tree held exactly the planned paths before each commit; the tree is clean
  after the last commit.
- No Kotlin, Gradle or build-logic file changed, so no module `check`, architecture suite or Qodana run applies.

The gate scripts ran from files in the session scratchpad because the sandbox refuses `.`-sourcing and compound git
commands; the checks themselves are the plan's own commands, split into plain steps (as in the 261206-g15 summary).

## Nothing upstream

Nothing was published, commented, labelled, reacted to or edited upstream. Only `gh issue view` and `gh api` GET
requests without field, input or method flags ran.

## Deviations from Plan

None - plan executed exactly as written. The orchestrator's note on PD-1 (the author read and approved the issue texts
before publication) matches the clause already in the note.

## Decisions

AD-1 to AD-6 and PD-1 to PD-7 were followed. Two wording details inside PD-1: the sentence on the `bug` label starts
with the cause ("Because a non-collaborator cannot add labels with `gh issue create`, the form's `bug` label could not
be set") so the gate string "the form's `bug` label" matches in lower case; the labels sentence adds "and no other".

## Known Stubs

None.

## Threat Flags

None.

## Self-Check: PASSED

- Records and todo exist and are committed: a792068, da8611c and 8b8f1b3 are ancestors of HEAD; `git rev-list --count
  edd49cd..HEAD` is 3 and the working tree is clean.
