---
phase: quick-261219-bpa
plan: 01
subsystem: ci
tags: [qodana, docker-pull, timeout, adr-0018, adr-0029, shell-test]
requires: []
provides:
  - "scripts/qodana.sh pulls the pinned image with a time limit per attempt and one retry, then analyses with --pull never"
  - "scripts/test-qodana.sh proves the pull stage offline with a fake docker under env -i"
  - "ADR-0018 owns the decision in the amendment Bounded image pull; docs/tooling.md points to it"
affects: [scripts/qodana.sh, scripts/test-qodana.sh, docs/adr/0018-qodana-profile-and-axon-framework-plugin.md, docs/tooling.md]
actuals:
  tasks: 3
  commits: 4
plan_head_before: 8bc7686102193b346db234bb120c94779387f02e
plan_head_after: d48d119d93a45687ea8ef9e8ebc97ef491a4709e
tech-stack:
  added: []
  patterns: ["a bounded, once-retried pull before the analysis; analysis with --pull never"]
key-files:
  created: []
  modified:
    - scripts/qodana.sh
    - scripts/test-qodana.sh
    - docs/adr/0018-qodana-profile-and-axon-framework-plugin.md
    - docs/tooling.md
key-decisions:
  - "The pull lives in scripts/qodana.sh, not in a workflow step; qodana.yaml and ci.yml are unchanged"
  - "Default limit 300 s per attempt, QODANA_PULL_TIMEOUT_SECONDS overrides; second attempt at once, never a third"
duration: 1h
completed: 2026-12-19
status: complete
---

# Phase quick-261219-bpa Plan 01: Make the Qodana CI job robust against a stalled image download Summary

**`scripts/qodana.sh` now pulls the pinned Qodana image under `timeout --foreground` (300 s per attempt by default, `QODANA_PULL_TIMEOUT_SECONDS` overrides), retries once at once, fails with exit 1 and a named message after two attempts, and runs the analysis with `--pull never`; eight offline cases prove it, ADR-0018 records it, and the real engine confirmed it.**

## Placement

The pull lives in the launcher, not in a step of `.github/workflows/ci.yml` (D-01). The launcher already owns how the
image is run and already validates the `linter:` value, which comes from pull request content, so the pull reuses that
one validated value instead of a second reader in a workflow step. Local runs, the GSD post-merge gate included, get the
same bound. The reason why the `qodana` job takes no step retry (a retry would repeat the analysis) stays true, because
only the pull is retried. So `.github/workflows/ci.yml` and `qodana.yaml` are unchanged.

## What was done

1. Task 1 (tracer): eight named cases of the image stage in `scripts/test-qodana.sh` first (commit 80e45446, 30 failing
   assertions against the old launcher), then the pull stage in `scripts/qodana.sh` (commit 55fe0768). The tests then
   passed: 73 passed, 0 failed (the 30 schema-stage assertions unchanged, plus 43 of the image stage). Before the
   launcher change the same file reported 43 passed and 30 failed.
2. Task 2: the amendment `### Bounded image pull` of ADR-0018 and one sentence with a link in the Local run bullet of
   `docs/tooling.md` (commit 1b7b2173).
3. Task 3: real-engine runs, results added to the Confirmation paragraph of the amendment (commit d48d119d), full lint.

## Rule owners and ADR-0029 review

Rule owners, confirmed on the result:

- The bounded pull, its default and its reasons: the new amendment of ADR-0018. The launcher header states what the
  script does and names the variable with its default, and cites ADR-0018 for the reasons. The tooling page names the
  variable and links the amendment, with no value and no reason.
- The image pin: `qodana.yaml`, unchanged. The accepted form of `linter:`: `LINTER_PATTERN`, unchanged.
- The step retry and mirror of the Gradle jobs: ADR-0016, cited by ID in the amendment, untouched.
- How a shell test starts a script: the Build Rules of `.claude/CLAUDE.md`, followed (`env -i` with an allowlist).

The three questions of ADR-0029 (Confirmation), as yes or no:

- ADR-0018 with its new section. Purpose: the decisions behind the Qodana gate. (1) One purpose, one reason to change
  per section: yes; the new section changes only when the pull changes. (2) Every rule written only here: yes; the
  default and reasons appear nowhere else, the launcher header and the tooling page point here. (3) Links point to
  owners: yes; the amendment adds no link and names ADR-0016 as plain text.
- `scripts/qodana.sh`. Purpose: run the Qodana gate as CI does. (1) The new `ensure_image` function has one job: yes.
  (2) The pin is read once, by the existing `sed` line, and the pull, the presence check and `docker run` use that value:
  yes. (3) No dependency points back: yes; the header cites ADR-0018, which does not depend on the script's text.
- `scripts/test-qodana.sh`. Purpose: prove the launcher's refusals and its image stage without Docker or the network.
  (1) yes. (2) The fixture reference is made up, so the real digest lives only in `qodana.yaml`: yes. (3) yes.
- Section Qodana of the tooling page. Purpose: how to use and maintain the Qodana gate. (1) yes. (2) The bullet states
  no default and no reason: yes. (3) The new link points to the owner: yes.

No finding. No verdict is given on whether a text is clear; the author alone confirms that.

## Real-engine evidence

Docker 29.10.2 on colima. `QODANA_WORK_DIR=$HOME/.cache/axon5-dcb-courses/qodana-261219-bpa` (own directory; no
container of the image was running, checked with `docker ps` before the removal).

- Removal: `docker image rm sha256:bbeef255...` of the pinned reference, without force: succeeded; `docker image inspect`
  then reported the image absent.
- Bounded failure: `QODANA_PULL_TIMEOUT_SECONDS=1 bash scripts/qodana.sh` exit 1. Output: the pull announcement with
  "time limit per attempt: 1 s", "pull attempt 1 of 2 hit the time limit of 1 s", "trying once more", "pull attempt 2
  of 2 hit the time limit of 1 s", the final message naming the reference and `QODANA_PULL_TIMEOUT_SECONDS`. No
  analysis started. The image was still absent afterwards, no `docker pull` process was left.
- The gate with the default: `bash scripts/qodana.sh` (no argument, no pull variable), exit 0. The log shows the
  announcement with "time limit per attempt: 300 s", "Status: Downloaded newer image", "pulled ... in 173 seconds",
  the analysis, "Analysis results: 0 problem detected", HEAD 1b7b2173. 173 s is within the 300 s default on the
  author's connection (about 46 Mbit/s of compressed layers), so no finding on the default.

## Deviations from Plan

None - the plan was executed as written.

Measured values that differ from the planning context (the ADR states the measured ones): the pull of run 50415107867
took 18 s (00:04:18.8 to 00:04:37.1, planning context said 19 s) and the rerun of run 50421535917 took 17 s (01:14:02.7
to 01:14:20.0, planning context said 18 s). So 300 s is stated as "more than 15 times" a healthy pull, not "about 15".
The compressed layer sizes matched exactly (1,006,203,610 for amd64, 1,002,128,112 for arm64; image 2,795,465,617).
Attempt 1 of run 50421535917: step `Run Qodana` 00:55:55 to 01:12:37, cancelled, as planned.

## Notes for the orchestrator

- Row for `.planning/STATE.md`: quick task 261219-bpa, "Make the Qodana CI job robust against a stalled image
  download", complete 2026-12-19, commits 80e45446, 55fe0768, 1b7b2173, d48d119d.
- `scripts/qodana.sh` is governed, so the pull request needs the `governance-approved` label. `qodana.yaml` and
  `.github/workflows/ci.yml` are unchanged.
- The `qodana` job of the batch pull request is the first CI proof of the pull path on a runner. Its log should show the
  announcement, "pulled ... in N seconds" and the analysis.
- A GitHub runner starts without images, so CI still pulls the image on every run; this item does not change that.
- Qodana ran on HEAD 1b7b2173, the last commit that changed a script. The one later commit (d48d119d) changes only
  ADR-0018.
- Sibling 261219-bp9 changed no file of this item in my worktree (it was based before its changes); check a merge of
  `docs/tooling.md` and `docs/adr/` when both branches land. While I ran, another process was running Qodana (the
  sibling's), in a work directory of its own.
- Finding outside the item: the Qodana log carries two `rev-parse --show-toplevel ... not a git repository` error lines
  from the engine, as before; they do not affect the result.

## Verification

- `bash scripts/test-qodana.sh` on 55fe0768: 73 passed, 0 failed; the eight named cases present, none failing.
- `mise x -- shellcheck scripts/qodana.sh scripts/test-qodana.sh`: exit 0, no directive in either script.
- Real digest of `qodana.yaml` in neither script: 0 matches. `bash scripts/qodana.sh a b`: exit 2.
- `git diff --quiet 8bc76861 -- qodana.yaml .github/workflows/ci.yml`: exit 0.
- `mise x -- ./gradlew spotlessCheck --console=plain`: BUILD SUCCESSFUL (55fe0768, 1b7b2173, d48d119d).
- `mise x -- ./gradlew checkAdrs --console=plain`: BUILD SUCCESSFUL, report empty (d48d119d).
- `mise x -- ./gradlew spotlessCheck checkToolingInventory --console=plain`: BUILD SUCCESSFUL (1b7b2173).
- `mise x -- scripts/lint.sh editorconfig typos vale latin-script link-cycles`: 5 passed (1b7b2173).
- Tooling page check: 3 added lines, 0 removed; variable named once, link once, no 300, 600 or 124 in the section.
- `scripts/qodana.sh` with no argument and the default limit: exit 0, 0 problems, HEAD 1b7b2173.
- `mise x -- scripts/lint.sh` on d48d119d: exit 0, 14 steps, 14 passed, 0 failed (shell-tests 70 passed, 0 failed).

## Self-Check: PASSED

Commits 80e45446, 55fe0768, 1b7b2173 and d48d119d exist; the four changed files exist.
