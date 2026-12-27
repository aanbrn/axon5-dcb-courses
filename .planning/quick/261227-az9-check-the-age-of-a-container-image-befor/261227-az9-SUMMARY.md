---
phase: quick-261227-az9
plan: 01
subsystem: infra
tags: [renovate, docker-hub, cooldown, container-images, adr-0046]

requires: []
provides:
  - "A step in the update-dependencies skill that reads the push time of an image tag from Docker Hub before a merge by hand"
  - "The decision in ADR-0046 that a container image merges only after that check"
  - "True texts in ADR-0046, UP-0030, docs/tooling.md and renovate.json5 about the digest that passed the cooldown early"
affects: [dependency-updates, container-images]

actuals:
  tokens: 3727
  tasks: 2
  commits: 2
plan_head_before: 5ca5f32d60eb9efb23a62547e940d6b4dbe10d2c
plan_head_after: c9a2a5c0b5dfb560908032860a7e1850449b9aea

tech-stack:
  added: []
  patterns: []

key-files:
  created: []
  modified:
    - .claude/skills/update-dependencies/SKILL.md
    - docs/adr/0046-seven-day-renovate-cooldown-and-its-exceptions.md
    - docs/upstream/0030-renovate-digest-stability-check-pending.md
    - docs/tooling.md
    - renovate.json5

key-decisions:
  - "Claude Code merges the pull request of a container image only after the check of the push time in the update-dependencies skill (ADR-0046)"

requirements-completed: [CICD-04]

coverage:
  - id: D1
    description: "The command in the skill says WAIT for the image of pull request 336, cooldown passed for the Qodana and Axon Server images, and errors without a verdict for the ghcr.io image"
    requirement: CICD-04
    verification:
      - kind: integration
        ref: "task 1 verify block of 261227-az9-PLAN.md, run against hub.docker.com"
        status: pass
    human_judgment: false
  - id: D2
    description: "The skill covers every image-* entry, the Qodana image by reference, a missing push time and a rebase that Renovate did not apply"
    requirement: CICD-04
    verification:
      - kind: other
        ref: "grep of the recognition sentence in the task 1 verify block"
        status: pass
    human_judgment: true
    rationale: "Whether an agent follows the prose as meant is not asserted by any check"
  - id: D3
    description: "ADR-0046 holds the decision, the review duty and the dated update note"
    requirement: CICD-04
    verification:
      - kind: other
        ref: "mise x -- ./gradlew checkAdrs spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain"
        status: pass
    human_judgment: true
    rationale: "The checks prove the form of the record, not the truth of the possible cause it states"
  - id: D4
    description: "UP-0030, the comment of the Docker digest rule and the tooling notes no longer claim that the hold cannot fail"
    requirement: CICD-04
    verification:
      - kind: other
        ref: "task 2 verify block of 261227-az9-PLAN.md"
        status: pass
    human_judgment: true
    rationale: "The greps find the new sentences, not every claim"
  - id: D5
    description: "Only comment lines of renovate.json5 change"
    verification:
      - kind: other
        ref: "git diff --quiet -I'^[[:space:]]*//' 63a490bc -- renovate.json5"
        status: pass
    human_judgment: false

duration: 5min
completed: 2026-12-27
status: complete
---

# Quick task 261227-az9: check the age of a container image before its merge

**The update-dependencies skill now has one command that reads the push time of an image tag from Docker Hub, and only
`cooldown passed` lets a merge by hand go on; ADR-0046 decides it, and three other texts say that the hold once failed.**

## Performance

- Duration: about 5 min
- Started: 2026-12-27T01:26:00Z (approximate)
- Completed: 2026-12-27T01:31:00Z
- Tasks: 2 of 2
- Files modified: 5

## Task commits

1. Task 1, the age check and its decision: `7441ce46` (docs)
2. Task 2, the texts that called the hold certain: `c9a2a5c0` (docs)

The pre-commit hook ran on both commits and passed.

## Output of the command

The command was taken out of the written skill. Run on 2026-12-27T01:28:52Z with `bash` and `zsh`, on commit
`7441ce46`. Both shells printed the same.

| Image                                             | Output                                                                | Status |
| ------------------------------------------------- | --------------------------------------------------------------------- | ------ |
| `library/postgres:18.7` (pull request 336)        | `pushed 2026-12-26T16:08:08.040639Z, WAIT until 2027-01-02T16:08:08Z` | 0      |
| `jetbrains/qodana-jvm-community:2026.3`           | `pushed 2026-11-30T22:51:59.042002Z, cooldown passed`                 | 0      |
| `axoniq/axonserver:2026.1.9-nonroot`              | `pushed 2026-12-07T14:35:55.608539Z, cooldown passed`                 | 0      |
| `testcontainers/ryuk:0.14.0`                      | `pushed 2025-09-26T09:04:22.960685Z, cooldown passed`                 | 0      |
| `mermaid-js/mermaid-cli/mermaid-cli:12.0.1`       | `curl: (56) The requested URL returned error: 404`, no verdict        | 4      |

The precondition of task 1 held: the run was before 2027-01-02T16:08:08Z and Docker Hub answered.

## Verification

- Task 1 verify block, on `7441ce46` and again on `c9a2a5c0`: exit 0. It ran
  `mise x -- ./gradlew checkAdrs spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain`:
  `BUILD SUCCESSFUL`.
- Task 2 verify block, on `c9a2a5c0`: exit 0.
  - `mise x -- scripts/lint.sh typos vale link-cycles link-anchors renovate`:
    `lint summary: 5 steps, 5 passed, 0 failed, 0 skipped, 0 partial`.
    - Renovate step: `Config validated successfully against 1 file(s)`, `9 pull request notes checked`. The validator
      warns that RE2 is not usable on this machine; the exit status is the verdict.
    - Vale: 0 errors, 4 warnings over 107 files. Vale on the changed files alone: 0 warnings.
    - `link-cycles: ... no cycle`, `link-anchors: 96 anchor link(s), all resolve`.
  - `mise x -- ./gradlew checkAdrs checkUpstreamRecords spotlessCheck --console=plain`: `BUILD SUCCESSFUL`.
    `checkUpstreamRecords` reminds of UP-0018, UP-0021 and UP-0026 (fixed upstream), which this task does not touch.
- `mise x -- ./gradlew checkToolingInventory --console=plain` (because `docs/tooling.md` changed): `BUILD SUCCESSFUL`,
  run on the content of `c9a2a5c0` before its commit.
- The five files equal `<final_texts>` applied to 63a490bc, hunk for hunk.
- No Kotlin or Gradle file changed, so Qodana did not run.
- The lint of the whole repository was not run; it belongs to the orchestrator.

No dry run of Renovate was needed (planning decision 8): without its comment lines `renovate.json5` is the same file, as
task 2 checks, so a run would prove nothing new.

## Review questions of ADR-0029

Each question was asked about the whole file.

| File              | One purpose | Rules written only here                  | Links point to owners | Name states purpose |
| ----------------- | ----------- | ---------------------------------------- | --------------------- | ------------------- |
| update skill      | yes         | yes, with one restated fact (note 1)     | yes                   | yes                 |
| ADR-0046          | yes         | yes                                      | yes                   | yes                 |
| UP-0030           | yes         | yes, with one repeated fact (note 2)     | yes                   | yes                 |
| `renovate.json5`  | yes         | yes, with one repeated fact (note 2)     | yes                   | yes                 |
| `docs/tooling.md` | yes         | no, older short restatements (note 3)    | yes                   | yes                 |

1. The skill repeats the Docker Hub name of Axon Server, which the comment of its rule in `renovate.json5` owns,
   because the command needs it.
2. The case of pull request 336 is told in ADR-0046, UP-0030 and the `renovate.json5` comment; the last two cite
   ADR-0046.
3. The Notes of `docs/tooling.md` sum up rules of ADR-0046 and ADR-0050 for people and name the owner. This task changed
   only words in them.

## Deviations from the plan

- The commit trailer is `Co-Authored-By: Claude Sonnet 5.6 <noreply@anthropic.com>`, not the `Claude Opus 5.6` line of
  the plan: the executor ran on Sonnet 5.6, and the attribution instruction of its session names that model.
- At the end of the two tasks no sentence differed from `<final_texts>`. The section below names the later changes.
- STATE.md, ROADMAP.md and the SUMMARY were left uncommitted, as the orchestrator owns them.

## Finding, fixed after the merge back

`docs/tooling.md`, in the bullet "Updating the image" of the section Qodana, said "a digest-only update needs nothing",
which after this task could lead a person to merge such an update without the age check. The orchestrator changed it to
"a digest-only update needs no change of the IDE" in `10498b68`.

The verification asked for a few truer sentences, which the orchestrator changed in two more commits. The cause of the
early digest is called possible and no longer most likely. ADR-0046 names the waiver of the JDK and no longer says that
every kind of update waits. The skill recognises the Qodana image by a digest-only change too. In `renovate.json5` only
comment lines differ from `main`.

A smaller observation: step 1 of "Container images" says "go on with step 2", and the Qodana section carries out that
step 1 too, where "step 2" can be read as either section's. Both readings are harmless.

## For the pull request

It changes `renovate.json5`, a governed path, so it needs the label `governance-approved`.

## Self-Check: PASSED

- The five modified files exist and are committed; the working tree holds only this SUMMARY as new.
- Commits `7441ce46` and `c9a2a5c0` are ancestors of HEAD.
