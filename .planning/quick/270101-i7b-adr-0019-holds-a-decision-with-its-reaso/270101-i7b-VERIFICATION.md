---
phase: quick-270101-i7b
verified: 2027-01-01T06:49:40Z
status: passed
score: 6/6 must-haves verified
covered_files:
  [
    ".claude/skills/update-dependencies/SKILL.md",
    ".planning/quick/270101-i7b-adr-0019-holds-a-decision-with-its-reaso/270101-i7b-PLAN.md",
    ".planning/quick/270101-i7b-adr-0019-holds-a-decision-with-its-reaso/270101-i7b-SUMMARY.md",
    ".planning/todos/completed/2026-12-30-decide-on-vale-s-ignoredpaths-key-and-digest-pinned-packages.md",
    "docs/adr/0019-prose-linting-and-spell-checking.md",
  ]
covered_digest: "v4:sha256:ed7468a1fd1ed6d304feed2e5dae739486b148d5e0204639e19735d448e835d3"
behavior_unverified: 0
overrides_applied: 0
---

# Quick Task 270101-i7b Verification Report

**Goal:** ADR-0019 holds a decision with its reason on the key `IgnoredPaths` and on a digest-pinned package,
`.vale.ini`, `config/vale/README.md` and the skill update-dependencies follow, no text announces the review any more,
a lint run downloads nothing, and the todo is closed.

**Verified:** 2027-01-01, HEAD `f2c75444`. The full check ran on `58d5d0e9` (same tree as `4ccdb70c`), and `f2c75444`
changes only sentences of ADR-0019, which were checked on their own.
**Status:** passed, no open warning

## Goal Achievement

### Observable Truths

| #   | Truth                                                                        | Status   | Evidence                                                                                                      |
| --- | ---------------------------------------------------------------------------- | -------- | ------------------------------------------------------------------------------------------------------------- |
| 1   | The Decision Outcome decides both features with a reason, the note has them  | VERIFIED | ADR-0019, the `IgnoredPaths` paragraph, "Distribution of the style" and the note of 2027-01-01                |
| 2   | Each reason agrees with the pinned Vale                                      | VERIFIED | All statements tried again with Vale 3.33.1, see the next table                                               |
| 3   | `.vale.ini` and `config/vale/` unchanged, a lint run downloads nothing       | VERIFIED | `git diff --exit-code --merge-base origin/main -- .vale.ini config/vale` exit 0, neither key set              |
| 4   | The skill sends the reader to ADR-0019 for the manager, and ADR-0019 answers | VERIFIED | Skill line 315, ADR-0019 "For the same reason no Renovate manager tracks the style"                           |
| 5   | No live text announces the review, the todo is closed                        | VERIFIED | `git grep` finds only the `STATE.md` line (orchestrator's) and the record in the closed todo, outcome present |
| 6   | Lint, `checkAdrs`, `spotlessCheck` and the architecture suites pass          | VERIFIED | See Behavioral Spot-Checks; Gradle not repeated here, by instruction                                          |

**Score:** 6/6

### Statements of the new ADR text

Tried in scratch clones with their own `HOME`, removed afterwards.

| Statement                                                           | Result | Observed                                                                                      |
| ------------------------------------------------------------------- | ------ | --------------------------------------------------------------------------------------------- |
| `IgnoredPaths` keeps a file out even when the command names it      | holds  | relative and absolute name: 0 files, exit 0                                                   |
| It works for all files and for the staged ones                      | holds  | only `docs/probe.md` reported, not `docs/verbatim/probe.md`, which failed without the key     |
| No file needs it today                                              | holds  | 0 errors, 5 warnings in 119 files                                                             |
| Since Vale 3.29.0                                                   | holds  | release notes of `v3.29.0` list both features                                                 |
| GitHub finds a code of conduct in the root                          | holds  | GitHub docs, "Adding a code of conduct": `.github`, then root, then `docs`                    |
| Of the root files the header selects only `README.md`               | holds  | `AGENTS.md` and a probe file: 0 files                                                         |
| The header leaves out only `AGENTS.md` and `config/vale/README.md`  | holds  | apart from `.claude/` and `.planning/`, three files outside `docs/` and `.github/`, 0 for two |
| A new document outside `docs/` and `.github/` is not linted         | holds  | probes in the root and in a nested directory, `README.md` included: not reported              |
| Covenant 3.0 fails under `.github/` with two spelling errors        | holds  | downloaded from contributor-covenant.org: `neurodiversity`, `Sexualization` (and 24 warnings) |
| Covenant 3.0 is not linted in the root                              | holds  | 0 files, exit 0                                                                               |
| `vale sync` refuses another digest                                  | holds  | exit 2 with both digests, copy unchanged                                                      |
| With the right digest it writes the same bytes                      | holds  | `git status` shows no change under `config/vale/styles/Google`                                |
| The record of `vale sync` stays in the tree and git ignores it      | holds  | `config/vale/styles/.vale-config/sync/`, ignored by its own `.gitignore`                      |
| A pin v0.9.0 beside the copy v0.8.0 passes in a new checkout        | holds  | real digest of v0.9.0, exit 0; its sync changes 14 files, so the releases do differ           |
| It does not guard the copy                                          | holds  | a hand-edited rule passes, `sync --if-needed` leaves the edit                                 |
| Instead of the copy, each new checkout must download before linting | holds  | without the style the lint fails until `vale sync` has run                                    |
| It would replace the checksum and the extraction commands           | holds  | sync verifies the digest and replaces the directory, a stray file is removed                  |
| With a Renovate manager the checks would pass with the old rules    | holds  | by search, not run: no script or build check compares the pin of the README with the copy     |

### Required Artifacts and Key Link

`verify.artifacts`: 3/3 passed. `verify.key-links`: 1/1 (skill to ADR-0019). No `TBD`, `FIXME`, `XXX` or `TODO` in the
three changed files. Data-flow trace and probes: not applicable, no code.

### Behavioral Spot-Checks

| Check                                                                      | Content    | Result                                  |
| -------------------------------------------------------------------------- | ---------- | --------------------------------------- |
| `scripts/lint.sh typos vale link-anchors link-cycles editorconfig`, here   | `58d5d0e9` | 5 passed, 0 failed, 0 skipped           |
| The same five steps, `checkAdrs` and `spotlessCheck`, by the orchestrator  | `f2c75444` | passed, as reported, not repeated here  |
| Vale over every tracked Markdown file, here                                | `f2c75444` | 0 errors, 5 older warnings in 119 files |
| Trials of Vale above                                                       | `58d5d0e9` | all as the ADR says                     |

### Requirements Coverage

| Requirement | Status    | Evidence                                                          |
| ----------- | --------- | ----------------------------------------------------------------- |
| DOC-03      | SATISFIED | both decisions are recorded with their reasons in ADR-0019        |
| CICD-08     | SATISFIED | the lint configuration is unchanged and the five steps run passed |

## ADR-0019 as a whole

No older passage contradicts the new ones. The driver "no downloads at lint time", the consequence on the network and
the reason against "instead of the copy" agree. The dated note points to the Decision Outcome for the reasons and adds
only trial results, which the template puts under More Information.

## Corrections in `f2c75444`

The first pass, on `58d5d0e9`, passed with two warnings. Only the changed sentences were checked again.

- Dated note: the refusal of another digest and the bytes written with the right one are now two statements. Closed.
- Scope: the `IgnoredPaths` paragraph and the consequence now name every place outside `docs/` and `.github/`. Closed.
  The wording proposed by the first pass ("from adoption ... appeared there") was not exact, because
  `config/vale/README.md` was added by the same commit as `.vale.ini` (`d1cfa670`). The committed sentence states the
  state on 2027-01-01 and holds.
- Considered Options now says that a pinned package could replace the copy or stand beside it.

## Information

- `decision-makers` stays as it is, decided by the orchestrator.
- Whether `config/vale/README.md` should be linted goes to the author as a separate question. A trial copy under `docs/`
  had one spelling error (`Kato`).
- `.planning/STATE.md` line 168 still lists the todo under its removed `pending/` path. It is the orchestrator's.

## ADR-0029 review questions

| Artifact  | 1 one purpose | 2 rules only here | 3 links to owners | 4 name | 5 place |
| --------- | ------------- | ----------------- | ----------------- | ------ | ------- |
| ADR-0019  | yes           | yes               | yes               | yes    | yes     |
| The skill | yes           | yes               | yes               | yes    | yes     |
| The todo  | yes           | yes               | yes               | yes    | yes     |

- ADR-0019, 2: it owns both decisions and the reason against a manager. `config/vale/README.md` states the two facts (no
  `Packages` key, no manager) without a reason; those lines are older than this task.
- ADR-0019, 5: compared the Decision Outcome, More Information and the skill. A reader sent by the skill or the README
  reads the Decision Outcome, where the neighbouring reasons stand (scope of Vale, severity, vocabulary), and the skill
  sends readers to ADR-0014 and ADR-0051 for the same question on other copies. Trial results stand in the dated note
  under More Information, as the template says.
- The skill: one line changed, in its old place. It now cites the owner of the reason. `link-cycles` passes.
- The todo: a closed record in `completed/`; its outcome cites ADR-0019 and repeats no reason.

## Not checked

- `checkAdrs`, `spotlessCheck`, the architecture suites and the other lint steps: not repeated, by instruction. The
  architecture suites were not named as run on `f2c75444`.
- No Renovate pull request was run for a digest pin.
- The root lookup of GitHub rests on its documentation, not on a live repository.
- Whether the reasons convince is for the author to judge when approving the pull request.

### Human Verification Required

None.

---

_Verifier: Claude (gsd-verifier)_
