---
phase: quick-261221-vds
verified: 2026-12-21T00:00:00Z
status: passed
score: 7/7 must-haves verified
covered_files:
  - .claude/skills/handle-outside-pull-request/SKILL.md
  - .claude/skills/write-codebase-map/SKILL.md
  - .gitignore
  - .planning/config.json
  - .planning/quick/261221-vds-rename-two-project-skills-work-plan-unit/261221-vds-PLAN.md
  - .planning/quick/261221-vds-rename-two-project-skills-work-plan-unit/261221-vds-SUMMARY.md
  - governance/gsd-config-policy.json
  - governance/unmapped-skills.txt
covered_digest: "v4:sha256:28270b719010b997cc3ccece7b6861a5f3f1fae45a4f5766cd87d51d981afff9"
behavior_unverified: 0
overrides_applied: 0
re_verification: false
---

# Quick task 261221-vds: Rename two project skills - Verification Report

**Goal:** `complete-hand-made-pull-request` becomes `handle-outside-pull-request` and `codebase-map-citations` becomes
`write-codebase-map`, each moved with `git mv`, with tracking, mapping, ADRs, survey, citations and the generated
CLAUDE.md updated; old names only in history records; both todos closed with an Outcome.
**Status:** passed (all checks run against the tree, not the SUMMARY)

## Observable Truths

| # | Truth | Status | Evidence |
| - | ----- | ------ | -------- |
| 1 | Map skill at `.claude/skills/write-codebase-map/SKILL.md`, `name: write-codebase-map`, heading `# Write the codebase map`, git rename, old dir gone | VERIFIED | `git diff -M origin/main...HEAD` shows R095 old to new; `git diff 20f2af57~1 HEAD` shows only name line, heading and (orchestrator commit bdf4d51c) one dropped sentence; `ls` of old directory fails. `git log --follow` carries 4ae491d4 and earlier history. |
| 2 | Outside PR skill at `.claude/skills/handle-outside-pull-request/SKILL.md`, name line changed only, heading unchanged, git rename, old dir gone | VERIFIED | R099 rename; diff is the single `name:` line; `git log --follow` carries c3b6ab05, bf062c66, 2ba73c9d. |
| 3 | Sessions and agents meet both under new names (.gitignore, agent_skills + policy, unmapped-skills, CLAUDE.md) | VERIFIED | `.gitignore` triples changed for both; `.planning/config.json:130` and policy line 121 name `.claude/skills/write-codebase-map` (one-line diffs); `unmapped-skills.txt` entry moved after `spring-context-di-reasoning` with its D-04 reason lines intact; CLAUDE.md numstat `2 2`, two rows out, two rows in. `agent-skills gsd-codebase-mapper` prints `@.claude/skills/write-codebase-map/SKILL.md`, no WARNING. |
| 4 | Live citations name new skills; ADR-0043 one note per rename, ADR-0004 one note | VERIFIED | ADR-0043 lines 196 and 200, ADR-0004 line 598, each naming 261221-vds and the old name; survey rows 64 and 76 in `<new> (renamed from <old>)` form; the two pending todos repointed (line numbers 48/62/68/72-73 still valid because only the name line changed). |
| 5 | Record rule: no old-name hit outside R1-R4; no record file changed except the two completed todos | VERIFIED | See record check below. Changed files vs fork point: only the two todos moved to `completed/`; STATE.md diff is 0 lines. |
| 6 | Both todos in `.planning/todos/completed/` with an Outcome; STATE.md unchanged | VERIFIED | Both files have `## Outcome` naming 261221-vds, `status: completed`; pending copies absent. |
| 7 | lint steps, test-doctor, Gradle checks pass; no Kotlin/Gradle change | VERIFIED | See commands below. |

**Score:** 7/7

## Record check (re-run)

`rg --hidden -l -i` of the old-name pattern over the tree: 52 files (the SUMMARY said 51; the extra file is the
SUMMARY itself, which names the old names). After excluding the R1 history paths, the remaining hits are exactly:

- R3: `.planning/STATE.md:228`, `:229` (Pending Todos bullets, for the orchestrator to refresh).
- R2: `.planning/STATE.md:551` (Quick Tasks Completed row); `docs/adr/0043...:160, 166, 168, 196, 200`;
  `docs/adr/0004...:563` (continuation of the 2026-12-18 `- Updated on` bullet) and `:598`.
- R4: `docs/agent-skills-survey.md:64`, `:76`.

No other hit. `git grep` outside `.planning/`, `docs/adr/0043`, `docs/adr/0004` and the survey: empty. A wider spelling
sweep (`map-citations`, `hand-made PR`, `complete-hand`) found only generic prose (`update-dependencies` "hand-made pull
request", `handle-outside-pull-request` line 62) and the old STATE.md row 574 title text, none of them an old skill name.

## Commands re-run

| Command | Result |
| ------- | ------ |
| `mise x -- scripts/lint.sh claude-tracking skill-mapping claude-md claude-md-citations link-cycles` | 5 of 5 passed (claude-md: 7 sections equal generator output; link-cycles: no cycle) |
| `mise x -- bash scripts/test-doctor.sh` | 435 passed, 0 failed |
| `mise x -- ./gradlew checkGsdConfigPolicy checkAdrs --console=plain` | BUILD SUCCESSFUL (FROM-CACHE); re-run with `--rerun --no-build-cache`: BUILD SUCCESSFUL, 3 tasks executed |
| `mise x -- ./gradlew spotlessCheck --console=plain` | BUILD SUCCESSFUL |
| `node .claude/gsd-core/bin/gsd-tools.cjs query agent-skills gsd-codebase-mapper` | `@.claude/skills/write-codebase-map/SKILL.md`, no WARNING |
| `git log --follow` on both moved SKILL.md files | history carried across the move for both |

The working tree is clean apart from the untracked SUMMARY.md. The full `scripts/lint.sh` (17 steps) and Qodana were
not re-run by this verifier; the five requested steps were, and the SUMMARY's claim of 17 of 17 is consistent with them.

## Orchestrator commit bdf4d51c

Removes the sentence "ADR-0035 and the spike-findings skill point to rules of the conventions document." from
`write-codebase-map/SKILL.md` (ADR-0029 Q3, a mention of users instead of a link to an owner). The paragraph still reads
correctly, claude-md and link-cycles pass after it, and the generated description row is unaffected (the description
did not change).

## Anti-patterns

None found: no debt markers added, no `.claude` Kotlin/Gradle changes, governed paths changed only by the one-line path
edits (config.json, policy) and the entry move (unmapped-skills.txt). These three governed files require the author's
`governance-approved` label before merge.

## Human verification

None required beyond the label above, which the orchestrator already handles.

---

_Verified: 2026-12-21_
_Verifier: Claude (gsd-verifier)_
