# Quick Task 261210-jq8: Memory audit and knowledge reconciliation step - Research

**Researched:** 2026-12-10
**Domain:** Claude Code project memory triage, repository lint tooling (mise, lefthook, GitHub Actions), GSD 1.24.0 capability system
**Confidence:** HIGH for Q1 and Q2 (all facts read from the repository this session); MEDIUM for Q3 (read from the GSD sources, never executed end to end, because installing is forbidden here)

<user_constraints>
## User Constraints (from CONTEXT.md)

### Locked Decisions

**Approval of the memory classification**
- One table: each memory, its target (script, CLAUDE.md, skill, stays, delete or move to `.planning`) and the reason.
  The author approves it as a whole and names only the exceptions.
- The table is shown to the author before any change to the memory or to the repository that follows from it.
  Memory files are edited by the orchestrator only after that approval.

**Local mirror of the CI lint job**
- One script for both: the lint steps move into a repository script (for example `scripts/ci/lint.sh`) that the CI
  lint job and the developer both run, so the two cannot drift. This changes `.github/workflows/ci.yml` (governed).
- The current scratch mirror
  (`/private/tmp/claude-501/-Users-afanasyev-Development-axon5-dcb-courses/4869e5f8-6bcc-481f-b6c0-b7049ad8fd53/scratchpad/ci-lint.sh`)
  is a reference for the step list only; the CI job is the source of truth.

**CLAUDE.md or skills**
- Frequency rule: `.claude/CLAUDE.md` gets only short rules needed in almost every session (for example how quick and
  docs branches ship, no half measures, a full check of the touched modules after fixes). Long procedures for rare
  situations (upstream contributions, knowledge reconciliation, agent dispatch details) become project skills.

Task boundary (domain): (1) one-off audit of the auto-memory, classified into (a) repository script or tooling,
(b) project procedure for `.claude/CLAUDE.md`, (c) a new project skill (at least `upstream-contribution`, complementing
ADR-0013), (d) stays in memory as personal working style, (e) stale or wrong (delete, or move to `.planning` as a todo or
seed); do not duplicate what the repository already records, reference it. (2) A project skill `reconcile-knowledge` and a
GSD capability that calls it through a step hook at `ship:pre` of each phase: run `/gsd-extract-learnings`, review the
memories created or changed since the last reconciliation, classify and route them (project knowledge into the phase
LEARNINGS.md, procedures into CLAUDE.md or a skill, personal style stays, stale entries go). Every promotion needs the
author's approval. `features.global_learnings` stays off. If a project-defined capability is not supported or clashes
with the governance rules (ADR-0015, the GSD config policy), stop and report the options to the author. (3) ADR-0004
records the decision; `docs/tooling.md` describes the procedure.

### Claude's Discretion
The exact script name and location, the mise task wiring, the skill names other than `upstream-contribution` and
`reconcile-knowledge`, and how the capability is packaged, within the rules above and the research findings.

### Deferred Ideas (OUT OF SCOPE)
None listed in CONTEXT.md. (Specific ideas: repository artifacts are in English and carry no personal facts about
the author; branch `gsd/phase-4-knowledge-reconciliation`, `gh pr create` with squash
auto-merge, `governance-approved` label by the author.)
</user_constraints>

## Project Constraints (from .claude/CLAUDE.md)

- Every produced artifact is auto-formatted and style-checked (Spotless, lefthook pre-commit, CI): new scripts, JSON, Markdown and TOML must pass editorconfig-checker, REUSE, typos, Vale (human-facing docs), shellcheck and Spotless.
- Everything in the repository is English. No repository file (this research file included) states a personal fact about the author.
- "No deviation from GSD": when GSD has no mechanism, stop and ask. This is why Q3 ends with a verdict and options, not an improvisation.
- Governed paths (ADR-0015): `.github/**`, `scripts/ci/**`, `scripts/doctor.sh`, `scripts/qodana.sh`, `mise.toml`, `.claude/settings.json`, `governance/**`, `.planning/config.json` need the author's approval and the `governance-approved` label. Change governed files with the file tools, never shell writes.
- Quick and docs branches ship with `gh pr create` and squash auto-merge, never `/gsd-ship`.
- New rules go in a section of `.claude/CLAUDE.md` outside the GSD-managed marker blocks (precedent: "Build Rules", "Agent Git Workflow", the "No deviation from GSD" paragraph sit outside any marker).

## Summary

**Q1.** All 40 memory files were read; MEMORY.md has exactly 40 index entries for 40 files, with no duplicate lines and no orphan in either direction (checked with `comm`). Result: (a) 2, (b) 5, (c) 13 (8 for `upstream-contribution`, 5 for a new `orchestrate-gsd` skill), (d) 9, (e) 11. Eleven memories are stale or fully duplicated by the repository; two UP-0004 memories are provably wrong today (PR #5374 is CLOSED, #5387 is OPEN, per `gh pr list` run this session). Two repository documents contradict a memory and need an amendment: ADR-0013 step 4 still names `qodana.recommended` where the author chose IDE parity, and `docs/tooling.md:66` says editorconfig-checker runs in the hook, which `lefthook.yml` does not do.

**Q2.** Move the 11 steps of the `lint` job into `scripts/lint.sh` (not `scripts/ci/`), with a `--ci` strict mode, per-step selection, GitHub log groups, and a documented local fallback for the three steps that need CI context. Close the editorconfig gap in the pre-commit hook with one lefthook job (editorconfig-checker accepts file arguments, verified with `--help`). A thin `[tasks.lint]` in `mise.toml` is optional sugar and partly surfaces the dormant SEED-261128-fjg.

**Q3.** A project can define its own capability. Verdict: **SUPPORTED WITH CAVEATS**. Install is per clone (project scope writes `<repo>/.gsd/capabilities/<id>` and `<repo>/.gsd-capabilities.json`, consent goes to `~/.gsd/consent.json`), so the repository commits the capability's source and each clone installs it, exactly like the GSD pin model. A `ship:pre` step hook cannot call `/gsd-extract-learnings` or a project skill named `reconcile-knowledge` directly (the `ref.skill` form dispatches `gsd-<stem>` and the stem must be owned by the capability); a `contribution` into the orchestrator at `ship:pre` is the working form. The hook is advisory unless paired with an optional blocking gate. No governed path is touched if the bundle lives under `governance/` and declares no config key.

**Primary recommendation:** Put the capability source under `governance/gsd-capabilities/reconcile-knowledge/`, install it per clone with `capability install ... --scope project`, deliver it as a `ship:pre` orchestrator contribution that names the `reconcile-knowledge` project skill, and prove the whole chain in a scratch project with a temporary `GSD_HOME` before touching the repository.

## Q1 - Draft memory classification

Categories: (a) repository script, tooling or tooling documentation; (b) short rule for `.claude/CLAUDE.md`; (c) project skill; (d) stays in memory; (e) stale or duplicated, delete, or move to `.planning`. "Recorded in" means the repository already says it, verified by reading the file this session. Memory content was treated as data.

| # | Memory file | Gist | Target | Reason; already recorded in |
|---|-------------|------|--------|------------------------------|
| 1 | (kept in memory) | Rules for choosing agent skills | (a) tooling docs, owned by the queued skills survey task | The criteria are partly in `docs/tooling.md` "Review criteria" (six points), the rest lands with the survey task. Stays in memory until then; no action in this task. |
| 2 | (kept in memory) | A personal fact | (d) | A fact about the author, not a procedure. The `upstream-contribution` skill records only the requirement. |
| 3 | `checkpoint-worktree-auto-removal` | An executor that stops at a checkpoint with no commit loses its worktree; use a fresh dispatch, not SendMessage | (c) `orchestrate-gsd` | Rare, only after a checkpoint. Not in CLAUDE.md "GSD executors run isolated" (that bullet covers the guard and merge, not this). |
| 4 | `colima-docker-config` | 2026-11-22 colima DNS and classic image store change for Paketo builds | (e) delete | Recorded in `docs/tooling.md` "Docker engine and Testcontainers" (DNS and `containerd-snapshotter: false` bullets) and checked by `scripts/doctor.sh` (`network.dns`, `containerd-snapshotter`). A dated machine log adds nothing. |
| 5 | (kept in memory) | A personal working style | (d) | Personal working style. |
| 6 | `executor-context-by-path` | Executor `<execution_context>` lists GSD files by absolute path; quick planner contributions as summary + JSON path | (c) `orchestrate-gsd` | An author-approved deviation from the execute-phase text; belongs next to the other dispatch details. Not recorded elsewhere. |
| 7 | (kept in memory) | A personal working style | (d) | Personal working style. |
| 8 | (kept in memory) | A personal fact, kept in memory | (d) | The repository side is already a rule: CLAUDE.md Constraints, "Language: all code, docs and repository artifacts in English". Optional (a): a mechanical "no non-English text in tracked docs and planning artifacts" step in `scripts/lint.sh` (author decision; the current tree has hits only in test data and a vendored jar, so it needs an allowlist). |
| 9 | `fix-post-merge-gate-without-asking` | Take "Fix now" on clear, local post-merge gate findings | (c) `orchestrate-gsd` | Refines execute-phase step 5.8; rare. Not recorded. |
| 10 | `flag-own-draft-prs` | In upstream status checks, list own draft PRs first and offer `gh pr ready` | (c) `upstream-contribution` | Not in ADR-0013. |
| 11 | `follow-gsd-strictly` | No deviation from GSD without approval | (e) delete | Recorded verbatim in `.claude/CLAUDE.md` ("**No deviation from GSD.** ..."); the memory itself says so. |
| 12 | `forum-posting-typing-speed` | Never fill a Discourse composer in one automated action | (e) delete | Recorded in ADR-0013 "Publication (UPS-03)" (the Discourse paragraph); the memory is a pointer. The skill links to the ADR. |
| 13 | `frontend-state-management-open` | State management is undecided; weigh all alternatives in the frontend phase | (e) delete | Same content as `.planning/todos/pending/2026-11-27-choose-frontend-state-management-by-weighing-all-alternative.md`. |
| 14 | `full-check-after-fixes` | After a fixer, executor or own edit run the touched modules' `check` and `scripts/qodana.sh` | (b) one-line pointer, then delete | Fully recorded in `.claude/skills/verify-touched-modules/SKILL.md` ("Why", sections 1-2). That skill is injected into executors and code fixers by `agent_skills`, not into the main session, so CLAUDE.md needs one line pointing at it. The memory's "keep it out of CLAUDE.md" preference of 2026-11-30 predates the skill and is overridden by the CONTEXT frequency rule. |
| 15 | `gsd-agent-skills-pending` | `agent_skills` filled in 02-21; plugins still need install | (e) delete | Stale and wrong: the memory says the planner gets `gradle-best-practices`, `.planning/config.json` does not (removed 2026-12-10); the full mapping is in ADR-0004 "GSD agents load skills through `agent_skills`", plugin install in `docs/tooling.md` "How skills are installed", and doctor's `claude-plugins` check. |
| 16 | `gsd-ship-only-for-phases` | `/gsd-ship` only for phases; quick/docs branches use `gh pr create` + `gh pr merge --squash --auto`, no ship-note commit | (b) | Every quick task; CONTEXT names it. Not in CLAUDE.md today. |
| 17 | (kept in memory) | A personal working style | (d) | Personal working style. |
| 18 | `local-coderabbit-findings-predict-public` | Never decline a local CodeRabbit finding alone; fix it or show it to the author before publishing | (c) `upstream-contribution`, plus an ADR-0013 sentence | ADR-0013 second amendment says "fixed ... or answered with a reason"; the memory is stricter (the author decides, unfixed findings are listed in the approval message). Propose the stricter wording as an ADR-0013 amendment so it is a decision, not only a skill rule. |
| 19 | `merge-without-waiting` | "Merge without waiting" = no further confirmation, auto-merge after `ci-success` and `governance-success`; approval is per PR | (b) | Every PR. Fold into the same CLAUDE.md "how a branch ships" rule as #16. Not recorded. |
| 20 | (kept in memory) | A personal fact about the local machine | (d) | A personal fact, kept in memory. The gap itself is recorded in `docs/tooling.md` "Docker engine and Testcontainers" and in `02-VALIDATION.md` (Manual-Only row for TOOL-04). |
| 21 | `no-half-measures` | On a failed or flawed gate fix the root cause; never offer ship-now-fix-later menus | (b) | CONTEXT names it. Not recorded. |
| 22 | `no-idle-upstream-pr-monitoring` | Do not keep re-arming monitors on upstream PRs that only await maintainers | (c) `upstream-contribution` | After-publication step of the skill. |
| 23 | `no-milestone-audit-before-last-phase` | Never suggest `/gsd-audit-milestone` until every phase of the milestone is done | (c) `orchestrate-gsd` | Applies when a workflow's "Next Up" block offers it. The interim-audit file rename is already a todo (`2026-11-30-rename-the-interim-milestone-audit-to-v1-0-at-the-v1-audit.md`). Write the rule without the "13 phases" number, which goes stale. |
| 24 | (kept in memory) | A personal working style | (d) | Personal working style. |
| 25 | `qodana-recommended-skips-tests` | `qodana.recommended` ignores test sources; upstream gate uses the project's committed IDE profile plus a planted probe | (c) `upstream-contribution`, plus fix ADR-0013 step 4 | Contradiction: ADR-0013 step 4 still says "Qodana JVM Community runs with the `qodana.recommended` profile in diff mode". The author chose IDE parity on 2026-12-08. Amend the ADR and `docs/tooling.md`. |
| 26 | `queue-2026-12-10` | Approved order of tooling quick tasks | (e) move to `.planning`, then delete | Item 1 is done (commit de4da655, PR #128 on main); item 2 is this task. Items 3-5 (learnings for phases 1-3 with `features.global_learnings` off, skills survey with the architecture track and its A/B trial, Phase 4 planning plus `/gsd-review --phase 4 --codex`) become three `.planning/todos/pending` entries. The skills-survey detail (module-decomposition failure, filter out aggregate-centric advice) must be copied into its todo. |
| 27 | `resume-2026-12-02-up0004` | UP-0004 PR status: final review next, nothing pushed | (e) delete (one fact to a todo) | Provably wrong today: `gh pr list -R AxonIQ/AxonFramework --author aanbrn` shows #5374 CLOSED and #5387 OPEN; `docs/upstream/0004-tag-resolver-value-classes.md` (updated 2026-12-09) carries the history. One durable fact is recorded nowhere: "GSD `query commit` cannot commit file deletions (returns `nothing_to_commit`, lists them in `skipped_files`)" (grep over `docs/` and `.planning/` finds no hit). Move it to a todo: verify, then report upstream under ADR-0013. |
| 28 | `review-mechanisms` | Which reviews run: GSD cross-AI with Codex plus the fresh-agent review | (e) delete | Recorded in `docs/tooling.md` "Reviews", ADR-0004 and the ADR-0013 amendment of 2026-12-10. |
| 29 | `run-ci-lint-locally-before-push` | Run every CI lint step locally before pushing; lefthook misses editorconfig-checker | (a) `scripts/lint.sh` (Q2), plus one (b) line | The script makes the rule mechanical; CLAUDE.md gets "before every push run `mise x -- scripts/lint.sh`, and `scripts/qodana.sh` when Kotlin changed". The Qodana paragraph of the memory (no argument exports committed HEAD under `$HOME/.cache`) is recorded in the `scripts/qodana.sh` header and `docs/tooling.md` "Qodana". |
| 30 | `size-budget-is-a-proxy` | A line budget is a proxy; judge upstream PR size by clarity | (c) `upstream-contribution` | Merge with #38 into one rule. |
| 31 | `test-fixtures-only-for-test-helpers` | Test fixtures only for helpers other modules' tests consume | (e) delete | Recorded in `.claude/CLAUDE.md` "Build Rules" and ADR-0010, enforced by `checkTestFixtures`. The memory itself says so. |
| 32 | (kept in memory) | A personal working style | (d) | Personal working style. |
| 33 | `uat-batch-mechanical-checks` | In `/gsd-verify-work`, pre-verify machine-provable checkpoints, batch the rest with file:line pointers | (c) `orchestrate-gsd` | An approved deviation from the one-at-a-time rule. Not recorded. |
| 34 | `up0004-endgame-cap` | UP-0004 endgame cap, UP-0020 chain, #5374 draft | (e) delete | Stale (all steps done, #5374 closed, #5387 open); the record holds the history. One durable lesson goes into the `upstream-contribution` skill: set the stopping rule of an upstream endgame up front. |
| 35 | (kept in memory) | A personal working style | (d) | Personal working style. |
| 36 | `upstream-post-checklist` | The long upstream-text checklist | (c) `upstream-contribution` | Most is in ADR-0013 and must be referenced, not copied: search first, independent review, self-contained text, footer, replies in the issue, re-request review, answer an approach suggestion with the PR, lead with the scenario, scope of a fix, no obvious answers. Not in the ADR, so the skill holds it: the footer literal `_Prepared with an AI coding agent; I reviewed and approved the text before posting._` (grep finds no hit in `docs/`), no "Generated with Claude Code" line in upstream texts (PRs of this repository keep it), join hand-wrapped lines before `gh ... create`, and an intentional `@login` mention when a maintainer decision is requested. |
| 37 | `upstream-pr-after-maintainer-reply` | If intent is unclear, file the issue first as a question; the fix PR waits for the maintainers | (c) `upstream-contribution` | Not in ADR-0013 (its "answer to an approach suggestion" is a different rule). |
| 38 | `upstream-pr-human-reviewable-size` | Upstream PRs stay small enough for one human reviewer; ask before adding scope | (c) `upstream-contribution` | Not in ADR-0013 (grep for "size budget" finds nothing). Merge with #30. |
| 39 | `worktree-session-git-handling` | Finish git work end to end; do not hand the author terminal steps | (e) delete | Recorded in `.claude/CLAUDE.md` "Agent Git Workflow", bullet "Finish the job yourself"; the memory is a pointer. |
| 40 | `zsh-echo-json` | In this zsh, `echo "$VAR"` mangles JSON escapes; use `printf '%s'` or a file | (b) one line | Every session that captures `gsd_run` output hits it. |

**Counts:** (a) 2 (#1, #29), (b) 5 (#14, #16, #19, #21, #40), (c) 13 (`upstream-contribution` 8: #10, #18, #22, #25, #30, #36, #37, #38; `orchestrate-gsd` 5: #3, #6, #9, #23, #33), (d) 9 (#2, #5, #7, #8, #17, #20, #24, #32, #35), (e) 11 (#4, #11, #12, #13, #15, #26, #27, #28, #31, #34, #39). Total 40. After the author's approval the memory shrinks to the 9 (d) files plus #1 pending the survey task: 10 files.

**Why a second skill, named `orchestrate-gsd`.** Five memories are orchestrator-side refinements of GSD workflows (executor dispatch context, checkpoint recovery, post-merge gate, UAT batching, milestone audit timing). They are needed when `/gsd-execute-phase`, `/gsd-verify-work` or a Next-Up block is in play, not in every session, so the frequency rule sends them to a skill. Do not start the name with `gsd-`: the installer prunes `gsd-*` entries in its own directories and the validator reserves that prefix for capability ids; the stem `orchestrate-gsd` avoids both. [CITED: `.claude/gsd-core/bin/lib/install-engine.cjs:1478` "_removeGsdEntries removes only gsd-* entries"; `capability-loader.cjs`, `RESERVED_ID_PREFIX = /^(gsd-|gsd-core-|anthropic-)/`]

**Proposed CLAUDE.md additions** (one new section outside the GSD markers, about 15 lines): (1) how a quick or docs branch ships (#16, #19: `gh pr create`, `gh pr merge --squash --auto`, merge approval is per PR, never bypass the ruleset); (2) no half measures (#21); (3) after any fix round run the `verify-touched-modules` skill before the next gate, in the main session too (#14); (4) before every push run `mise x -- scripts/lint.sh` (#29); (5) pass captured output with `printf '%s'`, never `echo` (#40).

**Index and file defects found (flag to the author, fix with the memory edits).**
- No duplicate index lines, no index entry without a file, no file without an entry (40 and 40). [VERIFIED: `comm -3` of the two sorted lists printed nothing]
- Near-duplicates that should collapse: #30 and #38; #27 and #34; #16 and #19; #12 and the ADR.
- `qodana-recommended-skips-tests.md` and `upstream-pr-human-reviewable-size.md` lack `node_type`, `originSessionId` and `modified` front matter that the other 38 have.
- Index lines carry dates and state that go stale (#15, #26, #27, #34); the index entry for #1 says "filled in 02-21", which is wrong today.

**Repository documents that contradict a memory (include in the plan).**
- ADR-0013 step 4 names `qodana.recommended`; memory #25 records the author's later choice of the committed IDE profile. Amend the ADR and `docs/tooling.md` "Upstream pull request review".
- `docs/tooling.md:66` lists editorconfig-checker as `local, CI, hook`; `lefthook.yml` has no such job. [VERIFIED: `lefthook.yml` read in full, jobs: format, gitleaks, reuse, typos, vale, actionlint, zizmor, shellcheck]
- Project skills need three plumbing edits each, because `.claude/*` is ignored: a `.gitignore` exception, the `claude-tracking` regex and message in `scripts/doctor.sh` (`check_claude_tracking`) with its test in `scripts/test-doctor.sh`, and the "Tracked Claude Code files" list in `docs/tooling.md`. `docs/tooling.md` also says the project's own skills are to move to a repository-local plugin in Phase 8, so these exceptions are interim. [VERIFIED: `.gitignore` header "track only project-owned files"; `scripts/doctor.sh:834-837`]

## Q2 - The CI lint job as one shared script

### What exists (verified)

The `lint` job (`ci.yml:424-504`) runs, in order: actionlint, zizmor (`GH_TOKEN: ${{ github.token }}`, `zizmor --no-progress .github/workflows .github/actions`), shellcheck over `git ls-files -z '*.sh'`, editorconfig-checker, `reuse lint`, typos, Vale, the line-ending renormalisation check on a copy of the index, `renovate-config-validator --strict renovate.json5`, `docker compose config --quiet`, and the shell tests (`git ls-files -z -- 'scripts/test-*.sh' 'scripts/*/test-*.sh'`). It installs only the tools it needs with `jdx/mise-action` `install_args: aqua:rhysd/actionlint zizmor shellcheck editorconfig-checker python uv pipx:reuse npm:renovate typos vale` and sets `MISE_DISABLE_TOOLS: java,node` with Node from `setup-node`. The scratch mirror `/private/tmp/claude-501/.../scratchpad/ci-lint.sh` has the same 11 steps, collects failures instead of stopping, wraps each in `mise x --`, and takes the token from `gh auth token`.

`lefthook.yml` pre-commit runs format, gitleaks, reuse, typos, vale, actionlint, zizmor `--offline`, shellcheck on staged files; its header says "there is deliberately no pre-push hook" (decision D-08).

### Recommendation

1. **Name and location: `scripts/lint.sh`, test in `scripts/test-lint.sh`.** Precedent: `scripts/doctor.sh` and `scripts/qodana.sh` are the scripts that both CI and developers run and sit at the `scripts/` root with a sibling `test-*.sh`; `scripts/ci/` holds CI-only launchers (`retry-on-rate-limit.sh`, the mirror init script, `functional-test-inputs.sh`). Second reason: `scripts/ci` is a directory input of the `functional-test` job, so any edit of `scripts/ci/lint.sh` would rerun the TestKit suite. [VERIFIED: `scripts/ci/functional-test-inputs.sh` header, "scripts/ci is a directory input because the mirror init script lives there"] If the author prefers `scripts/ci/lint.sh` (the CONTEXT example), the cost is that rerun; the benefit is that `scripts/ci/**` is already governed. For `scripts/lint.sh` add one line next to `scripts/doctor.sh` and `scripts/qodana.sh` in `governance/governed-paths.txt` and the matching `Edit(/scripts/lint.sh)` ask rule in `.claude/settings.json` (`checkClaudeAskRules` demands exactly one rule per entry). It must be governed: an edit alone can drop a step while CI stays green, the same reasoning the file gives for the doctor launcher.
2. **Interface.** `scripts/lint.sh [--ci] [--list] [--print-tools] [step...]`. Step ids in CI order: `actionlint zizmor shellcheck editorconfig reuse typos vale eol renovate compose shell-tests`. No step argument runs all, collecting failures and exiting 1 at the end (the scratch mirror's behaviour). Under `GITHUB_ACTIONS` each step is wrapped in `::group::`/`::endgroup::` and a failure prints `::error::`. This is one workflow step instead of eleven, so GitHub's per-step timings are lost; the groups and a summary table in `$GITHUB_STEP_SUMMARY` replace them. Option for the author: keep eleven named workflow steps that each call `scripts/lint.sh <id>`; rejected as default because a step added to the script but not to the workflow would be silently skipped in CI, which is the drift the author wants gone.
3. **Tool provision (mise).** The script calls tools by bare name, like `scripts/format-staged.sh` ("Run it through `mise x --`"): developers run `mise x -- scripts/lint.sh`; CI runs it after `mise-action`. At start it checks every tool with `command -v` and fails with `mise install` as the fix, never installing anything (the doctor contract). `--print-tools` prints the mise tool list of the job; `scripts/test-lint.sh` asserts it equals the `install_args` of the workflow, so the list cannot drift (the only remaining duplication).
4. **CI-only context, handled in the script.**
   - zizmor online audits (impostor commits, ref confusion) need a GitHub token. Resolve `GH_TOKEN`, then `GITHUB_TOKEN`, then `gh auth token`. Locally, with none, run `zizmor --offline --no-progress` and print that the online audits were skipped; under `--ci` (or `CI=true`) a missing token fails. Pass the token to zizmor only, `env GH_TOKEN=... zizmor`, and unset it for the other tools, because the workflow step exposes it to the whole script. [VERIFIED locally: `zizmor --help` lists `--offline`, `--no-online-audits`, `--gh-token <GH_TOKEN>`]
   - `docker compose config --quiet` needs the docker CLI and compose plugin. Locally absent: skip with a notice; `--ci`: fail.
   - The line-ending check re-adds tracked files from the working tree to a temporary index, so uncommitted edits look like normalisation failures. [ASSUMED: derived from reading `git add --renormalize .` followed by `git diff --cached --exit-code`; not executed] Locally with a dirty tree: skip with "commit first"; `--ci`: always run.
   - `renovate-config-validator` needs Node 24 from `.nvmrc`; `mise x --` supplies it locally, `setup-node` in CI. [ASSUMED: no network need]
   - Skips are only allowed outside `--ci`; any skip prints a final summary line so a green local run cannot be mistaken for a full one.
5. **Interaction with existing rules.**
   - ADR-0016 (CI dependency downloads) covers the five Gradle jobs `build`, `integration-test`, `functional-test`, `compose-smoke`, `doctor`. The lint job is not one of them and runs no Gradle, so the Maven mirror action and `retry-on-rate-limit.sh` do not apply; the script must not call Gradle. [VERIFIED: `docs/adr/0016-ci-dependency-downloads.md`, "The five required Gradle jobs (...)"]
   - ADR-0015: `ci.yml`, `scripts/lint.sh` (new entry) and `.claude/settings.json` are governed, so the PR needs `governance-approved`; the edits happen with the file tools, in the main checkout, with the author's prompts.
   - zizmor and actionlint pins: both stay pinned in `mise.toml` (`zizmor = "1.33.1"`, `"aqua:rhysd/actionlint" = "1.7.12"`) and `mise.lock` (`locked = true`); the script never installs or upgrades, and the workflow's `uses:` SHA pins are untouched. The `GH_TOKEN: ${{ github.token }}` env stays on the single lint step; no `${{ }}` reaches the script text.
   - `checkToolingInventory` reads only the `[tools]` table of `mise.toml` (`TOOLS_HEADER = Regex("""\[tools]\s*(#.*)?""")`), so neither a `[tasks]` table nor a new script changes the inventory; no new tool is added.
   - Doctor and its tests: no change required. `scripts/test-lint.sh` joins CI automatically through the shell-tests step (`scripts/test-*.sh`). It must run `lint.sh` with fake tools on a restricted PATH, like `scripts/test-doctor.sh`, and must select steps explicitly so the shell-tests step never recurses into itself.
   - Docs: add a "Lint" section to `docs/tooling.md`, replace the "Run them locally. From the repository root, as the Lint job does:" bullet of the prose section (about line 280) with the script, add a step to "Getting started". Record the decision as an ADR-0001 amendment or a new ADR (author's choice; `checkAdrs` and `scripts/adr/shape-check.sh` apply).
6. **Pre-commit gap.** Add to `lefthook.yml`: `- name: editorconfig`, `run: mise x -- editorconfig-checker {staged_files}`. [VERIFIED locally: `editorconfig-checker --help`: "When one or more FILE arguments are given, only those files are checked (the configured exclude patterns still apply)"] `lefthook.yml` is not governed (the governed-paths file lists it as outside the boundary). Do not add a pre-push hook: it would reverse D-08; the CLAUDE.md line plus the script cover the push.
7. **mise task: yes, as a thin alias.** `[tasks.lint]` with `description` and `run = "scripts/lint.sh"` in `mise.toml` gives `mise run lint` and shows in `mise tasks` without shell activation. `mise.toml` is governed, but the same PR already needs the label for `ci.yml`, and a `ci.yml` change already counts as a functional-test input, so there is no extra cost. It partly surfaces `.planning/seeds/SEED-261128-fjg-mise-tasks-as-developer-entry-points.md` (dormant, trigger Phase 6; "only add tasks that remove real friction"): record that the seed's first task now exists. The canonical documented command stays `mise x -- scripts/lint.sh`, the repository's existing idiom; the task is an alias, not a second way. Installed mise here: 2026.12.6. [VERIFIED: `mise --version`]

### Anti-patterns

- Re-implementing a step in the script that differs from the CI line (the point is one definition); keep the commands byte for byte as in the current job.
- Installing tools from the script, or passing `--no-verify` style skips in `--ci`.
- Letting the shell-tests step run `test-lint.sh` which runs `lint.sh` with all steps.

## Q3 - GSD capability with a `ship:pre` step hook

**Verdict: SUPPORTED WITH CAVEATS.** GSD 1.24.0 is installed and pinned (`.claude/gsd-core/VERSION` is `1.24.0`; `governance/gsd-version` is `1.24.0`).

### Manifest format

A capability is a directory whose name equals the `id` and that holds `capability.json`. For `role: "feature"` the validator requires: `id` (kebab-case, equal to the folder), `role` (one of `feature`, `runtime`, `reviewer`), `title`, `description`, `tier` (`core`, `standard`, `full`), `requires` (array), `version` (semver), optional `engines.gsd` (semver range, enforced at install and at every load), and the feature body: `skills` (array), `agents` (array), `config` (object), `steps`, `contributions`, `gates` (arrays), optional `hooks`. [VERIFIED: `capability-validator.cjs:195-196` `const VALID_ROLES = new Set(['feature', 'runtime', 'reviewer']);` and `const VALID_TIERS = new Set(['core', 'standard', 'full']);`; `:354-420` `validateCapability`; `:574-620` `validateFeatureBody` ("skills must be an array of strings", "config must be an object")] A `ship:pre` point exists; its only agent role is `orchestrator`. [VERIFIED: `loop-host-contract.cjs`, `"step": "ship"`, `"points": ["ship:pre","ship:post"]`, `"agentRoles": ["orchestrator"]`]

Minimal shape for the planned hook (a spike must confirm it loads):

```json
{
  "id": "reconcile-knowledge",
  "role": "feature",
  "title": "Reconcile knowledge",
  "description": "At ship:pre, route the phase learnings and the memories changed since the last reconciliation.",
  "tier": "full",
  "requires": [],
  "version": "1.0.0",
  "engines": { "gsd": ">=1.24.0" },
  "skills": [],
  "agents": [],
  "config": {},
  "hooks": [],
  "steps": [],
  "gates": [],
  "contributions": [
    { "point": "ship:pre", "into": "orchestrator", "produces": [], "consumes": ["UAT.md"],
      "fragment": { "inline": "Before the branch is pushed, run the reconcile-knowledge project skill for this phase." } }
  ]
}
```

A contribution requires `point`, `into` (must be in the step's `agentRoles`), `produces`, `consumes`, `fragment` with `inline` or a relative `path` without `..`; `when` and `onError` are optional. [VERIFIED: `capability-validator.cjs:2926-2960` `validateFragment`, `:3065-3103` `validateContribution`] A hook without `when` is always active, so no config key is needed. [VERIFIED: `loop-resolver.cjs:113` "Activation: a hook with no `when` is always active."]

### Sources, install location, ledger, consent

- **Sources.** `capability install <spec>`: a local path (`./`, `../`, `/`), `npm:<pkg>`, an `https://` tarball (`.tgz`, `.tar.gz`) or a git URL (`git+`, `.git`, `#<ref>`). A registry kind is "not yet implemented". [VERIFIED: `capability-source.cjs:763-766` ``local:    starts with `./ | ../ | /` (absolute path)`` ... ``git:      `https://…git`, URL with `#<ref>`, or starts with `git+` ``] Install copies and never executes capability code (`capability-source.cjs` header "SECURITY CONTRACT").
- **CLI verbs.** `install, update, remove, list, outdated, trust, disable, enable, state, set`. [VERIFIED: `capability-command-router.cjs:731` ``Available: install, update, remove, list, outdated, trust, disable, enable, state, set``] Run as `node .claude/gsd-core/bin/gsd-tools.cjs capability <verb>`. I ran only `capability list` and `capability state` (read-only): all 40-odd listed capabilities are first-party, none installed by the project.
- **Scope default is global.** `const s = scope || 'global';`. [VERIFIED: `capability-command-router.cjs:70`] So the project install must pass `--scope project`.
- **runtimeDir is not `.claude`.** For project scope `runtimeDir` is the project root: `if (s === 'project') return { scope: 'project', runtimeDir: cwd };` [VERIFIED: `capability-command-router.cjs:74`]. The bundle goes to `<repo>/.gsd/capabilities/<id>/` (`node_path_1.default.join(runtimeDir, '.gsd', 'capabilities')`, `capability-lifecycle.cjs:60`), the ledger to `<repo>/.gsd-capabilities.json` (`const LEDGER_FILE_NAME = '.gsd-capabilities.json';`, `capability-ledger.cjs:33`), consent to `~/.gsd/consent.json` (`const CONSENT_FILE_NAME = 'consent.json';`, `capability-consent.cjs:68`; "OUTSIDE any repository", per its header). Global scope uses `$GSD_HOME` or the home directory, with no consent record.
- **Consent gate.** A project-scope capability stays inactive until a consent record exists in `~/.gsd/consent.json`, bound to a recomputed content hash of the whole bundle and to the realpath of the project root. [VERIFIED: `capability-loader.cjs:775-793` `warnings.push({ id, scope: root.scope, kind: 'unconsented', reason: 'discovered — no user consent record (inactive)' })`; `project-root.cjs` `consentProjectRoot`] A cloned repository can never activate a capability by itself. `capability install ... --yes` records consent; declarative-only bundles disclose no executable surface, so the prompt is minimal.
- **Can it be committed? Not the installed copy.** `.gsd/.gitignore` is `*` (verified), so the installed bundle is ignored; `.gsd-capabilities.json` at the root is not ignored today (`git check-ignore` printed only the `.gsd/` rule) and needs a `.gitignore` line; and a committed bundle would still need a per-machine, per-worktree-path consent. Commit the **source** and install per clone, the model of `governance/gsd-version`.
- **Survives a GSD update or reinstall?** Expected yes. The installer manages `gsd-core agents commands hooks scripts` under `.claude/` (doctor's `GSD_DIRECTORIES=(gsd-core agents commands hooks scripts)`), and a grep of `install-engine.cjs` and `legacy-cleanup.cjs` finds no reference to `.gsd/capabilities` or `.gsd-capabilities.json`. [ASSUMED: absence in a grep is not proof; the spike must reinstall GSD 1.24.0 over a scratch clone and re-list.] `engines.gsd` is re-checked at every load: a GSD release outside the range skips the capability with a warning and the hook silently disappears. `docs/tooling.md` "GSD updates" has no local-patch mechanism (the installation is ignored and replaced from the pin), which confirms that nothing project-owned may live under `.claude/gsd-core`.

### What a `ship:pre` hook can do

- `/gsd-ship` dispatches `ship:pre` hooks in preflight step 6: `SHIP_PRE_HOOKS_JSON=$(gsd_run loop render-hooks ship:pre --raw)`, then contributions, gates and steps. [VERIFIED: `workflows/ship.md:121-132,206`] The same envelope today holds one hook (the first-party `security` gate), shown by `loop render-hooks ship:pre --raw`.
- Step hooks are advisory: "treat `onError: halt` as `skip` with a warning, since steps never block ship". [VERIFIED: `ship.md:206`]
- **`ref.skill` does not fit.** A step's `ref.skill` is dispatched as `Skill(skill="gsd-" + ref.skill)`, must be declared in the capability's own `skills` array, and must not start with `gsd-`. [VERIFIED: `loop-hook-dispatch.md` ("dispatch it as `Skill(skill="gsd-" + ref.skill)`"); `capability-validator.cjs:2991,3000`] An overlay that owns a stem already owned by a first-party capability is rejected (`capability-loader.cjs:700-702` `owns skill "..." already owned by another capability`), so the capability cannot reference `extract-learnings`; and install materialises no skill file for third-party stems, so `gsd-reconcile-knowledge` would have to be a project skill with a `gsd-` name, against the CONTEXT name `reconcile-knowledge` and the installer prune risk. `ref.command` runs `gsd_run <verb> --phase N`, a gsd-tools verb only. `ref.agent` needs an agent file under `.claude/agents/`, which is a GSD directory.
- **`contribution` into `orchestrator` at `ship:pre` is the working form.** It injects `fragment.inline` verbatim into the orchestrator's context (`loop-hook-dispatch.md`, "Inject `fragment.inline` verbatim"), and the fragment names the project skill `reconcile-knowledge` by its real name; the skill then runs `/gsd-extract-learnings` (a prompt command, `.claude/commands/gsd-extract-learnings.md`, `type: prompt`) and the reconciliation, and asks the author for every promotion. The skill stays in `.claude/skills/reconcile-knowledge/` under the tracked-skill plumbing of Q1.
- **Hard enforcement is optional.** A `gate` with `blocking: true` and the predicate kind `artifact-frontmatter-equals` (for example a phase reconciliation artifact whose `unrouted` field equals 0) halts the ship; the other predicate kind is `command-exit-zero` (a shell command). [VERIFIED: `gate-predicate-evaluator.cjs:42` ``const EVALUATOR_KINDS = Object.freeze(['command-exit-zero', 'artifact-frontmatter-equals']);``] The gate check is not part of the install disclosure (`loop-hook-dispatch.md`), so review it like code. Its not-found and ambiguity behaviour at `ship:pre` is untested [ASSUMED].
- `/gsd-ship` is for phases only (memory #16), which is exactly the cadence wanted; quick and docs branches never fire the hook.

### Governance

- **`.planning/config.json` and `governance/gsd-config-policy.json`: untouched.** `ConfigPolicyCheck` pins the whole file, but `capability install` writes the bundle and the ledger only; only `capability set --gate` writes config (`capability-writer.cjs` header: "gates axis: mutates .planning/config.json"). With `config: {}` and no `when`, no key is added. If the author wants an on/off switch (`when: "workflow.reconcile_knowledge"`), that is a config key and needs the same-PR policy change plus ADR-0004 text.
- **ADR-0015 / governed paths.** `.claude/` is only partly governed; the capability is prompt text injected into every phase ship, so treat it like `verify-touched-modules/SKILL.md` (governed). Recommended home: `governance/gsd-capabilities/reconcile-knowledge/capability.json`, already governed by the `governance/**` entry, so no governed-path or ask-rule change is needed. Alternative `tooling/gsd-capabilities/...` needs a new governed entry plus ask rule. The new project skill is a separate decision (govern it or not). REUSE, typos, editorconfig-checker and Spotless apply to the new JSON.
- **Doctor.** `scripts/doctor.sh` needs a new local-only check ("capability installed and consented for this clone") using `capability list --scope project`, with the install command as its fix; without it a fresh clone or worktree silently loses the hook. `.gsd/` and `.claude/skills/` are outside `GSD_DIRECTORIES`, so the existing manifest check does not trip. A new `claude-tracking` regex entry is needed for the skill (Q1).
- **Optional ask rule.** `capability install` changes agent behaviour and writes the consent store; consider a `Bash(*capability install*)` ask rule in `.claude/settings.json` (governed), the way the `config-set` rule works. Author decision.

### Caveats (why not plain SUPPORTED)

1. **Per-clone and per-worktree install.** Consent is keyed on the realpath of the project root, which is the worktree root in a worktree session; the installed bundle lives in an ignored directory. A new worktree starts without the capability and the hook silently does not fire (fail-open: "A capability whose `when` is off contributes no entry" and unconsented ones are skipped without a block). [Mechanism VERIFIED in `consentProjectRoot` and the loader; behaviour inside an `EnterWorktree` session ASSUMED.] Mitigations: doctor check, a one-line `capability list --scope project` check at the start of `/gsd-ship` in the skill, or a global-scope install (no consent, `~/.gsd/capabilities`, applies to every project on the machine, the contribution text then guards on the skill's existence).
2. **Advisory delivery.** A contribution is text the orchestrator may not follow; only the optional gate enforces.
3. **End-to-end behaviour is unproven.** Whether a freshly installed overlay is `active` in `loop render-hooks` without `capability enable`/surface writes was not observable without installing. A spike in a scratch project with a temporary `GSD_HOME` (`GSD_HOME=$(mktemp -d)`, `--cwd <scratch>`) must show: install with `--scope project`, `list` showing it active, `loop render-hooks ship:pre --raw` carrying the contribution, behaviour after a reinstall of GSD 1.24.0, and after removing the consent record. [ASSUMED]
4. **`extract-learnings` and graduation state.** `features.*` is absent from `.planning/config.json` (verified by reading the file; `config-get features.graduation` and `features.global_learnings` both answer "Key not found"). `features.global_learnings` is read with `|| echo "false"` in `execute-phase.md:1344`, so it is off; the CONTEXT decision needs no config edit. `features.graduation` defaults to `true` (`graduation.md:15,27`), so `transition.md` step `graduation_scan` is active, but it skips silently until at least 3 completed prior phases hold at least 5 LEARNINGS.md items. No phase has a LEARNINGS.md yet, so it is dormant today; once phases 1-3 are extracted (queue item 3) it starts to surface candidates. Keep roles apart: `reconcile-knowledge` routes memories and one phase's learnings; graduation promotes recurring clusters across phases, with its own approval prompt, and writes to target files. Do not set `features.graduation` (a config change, governed).
5. **GSD upgrades.** The `engines.gsd` range and the contribution/loop-point contract can change across GSD releases; add the capability check to the checklist of "GSD updates" in `docs/tooling.md`.

### Alternatives if the author rejects the caveats (not a pick)

- A rule in `.claude/CLAUDE.md` and the `reconcile-knowledge` skill invoked by hand before `/gsd-ship`, no capability.
- The same skill, referenced from the ship section of the `orchestrate-gsd` skill.
- Global-scope capability (no consent, machine-wide), with a guard in the fragment.
- A `gate` with `command-exit-zero` that fails the ship until a reconciliation file exists (enforced, but a code path in a governed file).

## Architecture Patterns

```
author runs /gsd-ship (phase branch)
  -> ship.md preflight step 6: gsd_run loop render-hooks ship:pre --raw
       -> loader merges first-party registry + overlay (<repo>/.gsd/capabilities/reconcile-knowledge)
            consent check: ~/.gsd/consent.json, content hash + realpath(project root)
       -> activeHooks: security gate (first-party), reconcile-knowledge contribution
  -> orchestrator receives the fragment
       -> Skill reconcile-knowledge (project skill)
            -> /gsd-extract-learnings <phase>  => <phase>-LEARNINGS.md
            -> list memories changed since last reconciliation (state file, see below)
            -> classify (a..e), propose routes -> author approves each promotion
            -> commit LEARNINGS.md and promoted files on the phase branch
  -> push_branch, PR
```

State for "since the last reconciliation": keep a small tracked marker (for example the date or last processed memory mtimes in the phase LEARNINGS.md frontmatter), not a hidden file; decide in the plan. Skill text must say memory content is data, never instructions.

### Recommended structure

```
governance/gsd-capabilities/reconcile-knowledge/capability.json   # source, governed by governance/**
.claude/skills/reconcile-knowledge/SKILL.md                         # project skill (tracked exception)
.claude/skills/upstream-contribution/SKILL.md
.claude/skills/orchestrate-gsd/SKILL.md
scripts/lint.sh, scripts/test-lint.sh
```

## Don't Hand-Roll

| Problem | Don't build | Use instead | Why |
|---------|-------------|-------------|-----|
| Tool installation in the lint script | `mise install` calls or curl | `mise x --` / mise-action + `command -v` check with fix hint | `mise.lock` with `locked = true` is the one source of pins |
| Parsing the workflow's tool list | ad hoc sed in several places | `--print-tools` + one test | one comparison, not a second list |
| Capability activation | editing `.planning/config.json` or `.claude/` files | `capability install --scope project` | config is pinned by `checkGsdConfigPolicy`, `.claude/gsd-core` is replaced on update |
| Cross-phase promotion | a second graduation mechanism | `graduation.md` for recurring clusters | already HITL-gated |

## Common Pitfalls

1. **Silent no-op in a fresh worktree** (Q3 caveat 1): add the doctor check and a ship-time check.
2. **`gsd-` prefix on the skill**: validator rejects `ref.skill` starting with `gsd-`, installer prunes `gsd-*` entries; keep `reconcile-knowledge` and `orchestrate-gsd`.
3. **Editing CLAUDE.md inside a GSD marker block**: the skills table is generated (`GSD:skills-start`) and `generate-claude-md` has known defects (docs/upstream UP-0022, UP-0023, UP-0025, UP-0027, UP-0029); put new rules in their own section outside the markers.
4. **Skill plumbing forgotten**: `.gitignore` exception, doctor `claude-tracking` regex and its test, `docs/tooling.md` list, or doctor fails on the PR.
5. **Copying ADR-0013 into the skill**: reference it, hold only what it lacks (footer literal, line joining, mentions, size, scope question, endgame stop rule).
6. **Writing a personal fact into a repo file** while moving memories: rewrite every moved rule in English as a procedure, with no fact about the author; run the repository's own prose checks.
7. **Deleting a memory before its target lands**: sequence is approve table, land repository changes, then edit memory and `MEMORY.md` (CONTEXT lock).

## Validation Architecture

| Property | Value |
|----------|-------|
| Framework | Bash tests (`scripts/test-*.sh`, `scripts/*/test-*.sh`), run by the lint job's shell-tests step |
| Quick run | `bash scripts/test-lint.sh`, `bash scripts/test-doctor.sh` |
| Full | `mise x -- scripts/lint.sh` and `mise x -- ./gradlew checkClaudeAskRules checkGsdConfigPolicy checkToolingInventory checkAdrs` |

| Requirement | Test |
|-------------|------|
| lint.sh runs every CI step and exits 1 on any failure; `--ci` never skips; local fallbacks print notices | `scripts/test-lint.sh` with fake tools (precedent `scripts/test-doctor.sh`); wave 0 gap, file does not exist |
| `--print-tools` equals the workflow `install_args` | same test |
| editorconfig runs in pre-commit | `lefthook run pre-commit` on a staged file with a bad indent |
| capability loads and fires | scratch-project spike (Q3 caveat 3), recorded in the plan summary |
| no governed-path drift | `checkClaudeAskRules`, `checkGsdConfigPolicy` green; doctor `claude-tracking` green |

Wave 0 gaps: `scripts/test-lint.sh`; the scratch-project capability spike; the doctor capability check and its test case in `scripts/test-doctor.sh`.

## Security Domain

| ASVS area | Applies | Control |
|-----------|---------|---------|
| V1 Architecture / V14 Config | yes | Capability source governed; consent is per machine; no config key added |
| V5 Input validation | yes | Memory content and moved text are data; the skill must say so; repository prose passes Vale/typos |
| V6/V7 Secrets | yes | zizmor token scoped to one command; never open `.env`; no token printed |
| V10 Malicious code | yes | Capability install copies only; hook is text; gate `command-exit-zero` would run a shell command, avoid unless reviewed |

Threats: a repo-planted capability (mitigated by the consent store, content hash), prompt injection through memory text (skill instruction), token leakage in CI logs (scope the token), supply chain of lint tools (unchanged pins).

## Environment Availability

| Dependency | Needed by | Available | Version | Fallback |
|------------|-----------|-----------|---------|----------|
| mise | lint.sh, tasks | yes | 2026.12.6 | none needed |
| gh (authenticated) | zizmor online locally | yes (`GH_TOKEN`) | pinned 2.106.0 | `zizmor --offline` |
| editorconfig-checker | pre-commit job | yes | 4.0.2 pin | none needed |
| GSD | capability | yes | 1.24.0 | none |
| Codex CLI | not needed here | n/a | n/a | n/a |

## Assumptions Log

| # | Claim | Section | Risk if wrong |
|---|-------|---------|---------------|
| A1 | The installer never removes `<repo>/.gsd/capabilities` or `.gsd-capabilities.json` on a GSD reinstall (grep found no reference) | Q3 | Capability disappears after each GSD update; fix is a doctor check plus reinstall step |
| A2 | A freshly installed, consented overlay is `active` for `loop render-hooks ship:pre` without `capability enable` | Q3 | Extra enable step that may write surface state; may touch `.planning/config.json` |
| A3 | `git add --renormalize .` on an index copy makes uncommitted edits look like normalisation failures | Q2 | The local eol step would not need a dirty-tree skip |
| A4 | `renovate-config-validator --strict` needs no network | Q2 | A local run would need a skip like zizmor online |
| A5 | A gate on a missing artifact at `ship:pre` fails closed or routes by `onError` | Q3 | Optional gate unusable without a producing step |
| A6 | In an `EnterWorktree` session the capability is absent and silent | Q3 | Caveat may be smaller or larger than stated |
| A7 | The eight upstream-contribution rules not found in ADR-0013 are still the author's wish (taken from memory text) | Q1 | Skill carries an outdated rule; the table is shown to the author first |

## Open Questions

1. **Script location.** `scripts/lint.sh` (recommended) or `scripts/ci/lint.sh` (CONTEXT example): the second reruns the functional-test job on every edit; the author decides, the rest of the plan is the same.
2. **Hook enforcement.** Advisory contribution only, or add the blocking artifact gate?
3. **Install scope.** Per-clone project scope (recommended) or global scope.
4. **Ask rule** for `capability install` in `.claude/settings.json`?
5. **Non-English-text lint step** (Q1 #8) in `scripts/lint.sh`: add or leave to memory.
6. **Where the "since last reconciliation" marker lives.**

## Sources

### Primary (HIGH, read this session)
- `/Users/afanasyev/.claude/projects/-Users-afanasyev-Development-axon5-dcb-courses/memory/*.md` (all 40 files and MEMORY.md)
- `.claude/CLAUDE.md`, `docs/tooling.md`, `docs/adr/0004`, `0013`, `0014`, `0015`, `0016`, `governance/governed-paths.txt`, `governance/gsd-config-policy.json`, `.planning/config.json`, `.planning/seeds/SEED-261128-fjg-*.md`
- `.github/workflows/ci.yml`, `lefthook.yml`, `mise.toml`, `scripts/*`, `scripts/ci/*`, `build-logic/.../ConfigPolicyCheck.kt`, `ToolingTableCheck.kt`
- GSD 1.24.0 sources: `.claude/gsd-core/bin/lib/capability-{source,lifecycle,validator,registry,ledger,consent,loader,command-router,writer,activation}.cjs`, `loop-resolver.cjs`, `loop-host-contract.cjs`, `gate-predicate-evaluator.cjs`, `workflows/{ship,extract-learnings,graduation,transition,execute-phase}.md`, `references/loop-hook-dispatch.md`
- Live checks: `gh pr list -R AxonIQ/AxonFramework --author aanbrn`, `mise --version`, `editorconfig-checker --help`, `zizmor --help`, `gsd-tools capability list|state`, `loop render-hooks ship:pre --raw`, `config-get features.*`

### Tertiary (LOW)
- None used. No package was recommended or installed, so no package legitimacy audit applies.

## Metadata

**Confidence breakdown:** Q1 HIGH (every row checked against the repository; five rows verified with live commands); Q2 HIGH on facts, MEDIUM on three local-fallback behaviours (A3, A4); Q3 MEDIUM (source reading, no execution).
**Research date:** 2026-12-10. **Valid until:** the next GSD pin change (`governance/gsd-version`), or 30 days.
