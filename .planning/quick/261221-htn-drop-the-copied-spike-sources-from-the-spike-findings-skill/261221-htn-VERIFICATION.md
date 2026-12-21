---
phase: quick-261221-htn
verified: 2026-12-21T00:00:00Z
status: passed
score: 7/7 must-haves verified
covered_files:
  - .claude/skills/spike-findings-axon5-dcb-courses/SKILL.md
  - .planning/quick/261221-htn-drop-the-copied-spike-sources-from-the-spike-findings-skill/261221-htn-PLAN.md
  - .planning/quick/261221-htn-drop-the-copied-spike-sources-from-the-spike-findings-skill/261221-htn-SUMMARY.md
  - _typos.toml
  - docs/agent-skills-survey.md
  - renovate.json5
  - tooling/code-rules/src/main/kotlin/io/github/aanbrn/courses/coderules/ArchitectureScopes.kt
covered_digest: "v4:sha256:9edf393a97f336625ccb25ccfd8939bb16ace6672122087ee345b2566cf29866"
behavior_unverified: 0
overrides_applied: 0
---

# Quick 261221-htn: Drop the copied spike sources Verification Report

**Goal:** `.claude/skills/spike-findings-axon5-dcb-courses/` holds no copied spike sources; the SKILL.md lines that
point at them point at the owner (`.planning/spikes/`); `.gitignore` and the claude-tracking lint step agree with the
tree; REUSE covers every tracked file; if the GSD spike-wrap-up workflow would regenerate the copies, stop and report;
the todo is closed with an Outcome.
**Verified:** 2026-12-21 (HEAD fab36f02, base f3886c02)
**Status:** passed
**Re-verification:** No, initial verification

## Observable Truths

| # | Truth | Status | Evidence |
| - | ----- | ------ | -------- |
| 1 | The skill holds only SKILL.md and references/; no copy file present or tracked | VERIFIED | `git ls-files` of the skill directory lists 5 files (SKILL.md + 4 references). `find .../sources -type f` prints 0 files. Residue: empty untracked directories `sources/002-.../src/main/resources` remain on disk in this checkout (see Info). |
| 2 | SKILL.md Source Files section and reference pointers name `.planning/spikes/` paths that exist | VERIFIED | `grep -rn 'sources/'` over SKILL.md and references prints nothing. All 9 distinct `.planning/spikes/...` paths named in the skill exist (including `TypeId.kt`, `web-custom/nginx.conf`, `src/main/kotlin/spike/capture/`). The Source Files section states the sources stay in `.planning/spikes/` and a wrap-up copies none. |
| 3 | Processed Spikes list unchanged and equals the five spike directories | VERIFIED | List 001-005 equals `ls -d .planning/spikes/[0-9]*/`. The gather step of spike-wrap-up.md filters by this list (the executor's grep outputs, lines 32, 37, 89, and the claim that only spike-wrap-up.md writes `sources/` were re-derived: no other tracked file regenerates the copy). Stop condition does not fire. |
| 4 | No live file outside planning records names the removed copy | VERIFIED | `git grep 'skills/spike-findings...sources'` outside `.planning` prints nothing. Diff vs base: renovate.json5 docker-compose `ignorePaths` is now `[".planning/spikes/**"]`; `_typos.toml` drops the `mis-set` pattern; `ArchitectureScopes.kt` KDoc no longer says `.claude/skills`/vendored; `CompilerSuppressionArchitectureTest.kt` KDoc sentence removed; survey row reads "C3 dropped its copied sources." |
| 5 | `.gitignore` unchanged, lint agrees with the tree, REUSE passes | VERIFIED | `.gitignore` not in the diff. `reuse lint` run by the verifier: compliant (1732/1732 files). Executor's full `scripts/lint.sh` (15 steps) reported pass; not rerun. |
| 6 | `:code-rules:check`, architecture suites, spotless, Qodana pass; Renovate extract finds no package file under `.planning/spikes/` or `.claude/` | VERIFIED (with one plan truth judged over-broad, see below) | `mise x -- ./gradlew :code-rules:check --console=plain`: BUILD SUCCESSFUL (run by the verifier). Qodana: 0 problems per the caller. Extract: docker-compose manager reads only `compose.yaml`; 0 package files under `.claude/`; the 12 gradle-manager files under `.planning/spikes/` are judged below. |
| 7 | Todo closed in `.planning/todos/completed/` with an Outcome; STATE.md not edited | VERIFIED | Completed file exists with one `## Outcome` section recording the stop-condition evidence; the pending file is absent. STATE.md is not in the item's diff. |

**Score:** 7/7 truths verified

## Judgement: the 12 gradle package files under `.planning/spikes/`

Decision: an over-broad plan truth, not a gap of this item's goal.

- The item's goal is the copied `sources/` of the skill and every text that names it. The Renovate clause of the plan
  truth was written to prove that the docker-compose glob cleanup did not open or close any manager scope. The
  docker-compose manager now extracts exactly one file (`compose.yaml`), and no `.claude/` file is extracted, so the
  cleanup did what it claimed.
- The 12 files come from the **gradle** manager. Its config (`gradle: { ignorePaths: ["scripts/ci/**"] }`) is
  unchanged by this item (the diff of `renovate.json5` is the one docker-compose line). At base f3886c02 the same
  manager already read the spike Gradle build: `git ls-tree` of the base lists
  `.planning/spikes/{build,settings}.gradle.kts`, `gradle.properties` and four spike `build.gradle.kts` files, all still
  tracked now. At base it additionally read the 7 gradle files inside the deleted copy, so the extract count under
  `.planning/spikes/` and `.claude/` was higher before the change, not lower. The planner's baseline "HEAD=0" for this
  gate was wrong: it only considered the docker-compose manager. I reasoned this from the unchanged config and the
  base tree and did not create a base worktree, because the tree listing already proves the files were tracked and the
  manager config did not move.
- The spike Gradle build is maintained on purpose: commit 995ace49 (Kotlin 2.5.0) updated
  `.planning/spikes/build.gradle.kts` together with the main build, and `renovate.json5` lines 19-25 document the
  gradle manager scope as skipping only `scripts/ci/**`. Adding `.planning/spikes/**` to the gradle `ignorePaths` would
  stop those updates, which is a Renovate policy change for the author, outside this item.
- The executor was right to report it and not change governed config.

## Required Artifacts

| Artifact | Status | Details |
| -------- | ------ | ------- |
| `.claude/skills/spike-findings-axon5-dcb-courses/SKILL.md` | VERIFIED | Source Files section points at `.planning/spikes/`; Processed Spikes unchanged |
| Four `references/*.md` | VERIFIED | Origin and pointer lines name existing spike paths |
| `renovate.json5` | VERIFIED | `"docker-compose": { ignorePaths: [".planning/spikes/**"] }`; comment still true |
| `.planning/todos/completed/2026-12-20-...md` | VERIFIED | `## Outcome` present |

## Key Links

| From | To | Status | Details |
| ---- | -- | ------ | ------- |
| spike-wrap-up gather step | SKILL.md `## Processed Spikes` | WIRED | list names all five spike directories, so no copy is regenerated |
| container-images.md | `.planning/spikes/005-.../web-custom/nginx.conf` | WIRED | file exists |
| scripts/lint.sh claude-tracking | `.gitignore` | WIRED | `.gitignore` unchanged; skill directory holds only tracked files |

## Behavioral Spot-Checks

| Check | Command | Result | Status |
| ----- | ------- | ------ | ------ |
| code-rules module | `mise x -- ./gradlew :code-rules:check --console=plain` | BUILD SUCCESSFUL in 12s | PASS |
| REUSE | `mise x -- reuse lint` | compliant, 1732/1732 | PASS |
| Qodana | not rerun (caller: 0 problems) | n/a | accepted |

## Anti-Patterns

None found in the changed files (KDoc and config edits only; no new markers, suppressions or baselines).

## Info (not a gap)

- Empty untracked directories remain in this working tree at
  `.claude/skills/spike-findings-axon5-dcb-courses/sources/002-kotlin-tags-jackson-typeid/src/main/resources`. They hold
  0 files, git does not track empty directories, so a fresh clone and CI do not have them. The plan's `test ! -e
  "$S/sources"` would fail in this checkout for that reason only. The orchestrator may remove them with `rmdir` after
  merge; I did not, since I may edit only this file.
- STATE.md Pending Todos entry is stale by design (owned by the batch coordinator).

## Gaps Summary

No gaps. All goal clauses hold: the copy is gone, the skill points at the owner, the leftovers are cleaned, the
stop condition was checked and does not fire, and the todo is closed.

---

_Verified: 2026-12-21_
_Verifier: Claude (gsd-verifier)_
