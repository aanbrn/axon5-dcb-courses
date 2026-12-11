---
phase: quick-261210-jq8
plan: 01
subsystem: tooling
tags: [gsd-capability, knowledge-reconciliation, doctor, claude-skills, lint, project-skills]
status: complete
commits: 6
plan_head_before: bcbb56f5aa933db51a0f4a02eaf541a02749777b
plan_head_after: aa5db37c25540a2aca3489bb4c35433b4a980a96
---

# Quick Task 261210-jq8: Audit the project memory into procedures - Summary

All three tasks are done. Task commits: Task 1 `6b425e52`, Task 2 `fedbc7a5`, Task 3 `2486f77e` plus the follow-up
`aa5db37c` (CLA wording). The measured `commits: 6` counts these four and the two merge commits of Tasks 1 and 2
(`dfa2692e`, `a49306f1`); the merge of Task 3 is added by the orchestrator after this summary.

## Task 1

Commit `6b425e5`: the `reconcile-knowledge` capability, skill and log, the doctor step `gsd-capabilities`, the tracking of
three project skills, two ask rules, the ADR-0004 decision and the docs/tooling.md procedure.

### Spike (LD-8)

Run in a scratch project under the session scratchpad with a temporary `GSD_HOME`. GSD 1.24.0
(`runtime-identity`: `{"packageName":"@opengsd/gsd-core","version":"1.24.0"}`, resolved from the main checkout's install,
because an agent worktree has no `.claude/gsd-core`). `git init` is refused inside the worktree sandbox, so the scratch
projects had no git repository; GSD resolved the project root from `.planning/` and the install did not need git.

Real consent store before: `~/.gsd/consent.json` absent. After: still absent.

1. First install of the draft manifest failed: `capability install blocked: Capability validation failed: capability
   "reconcile-knowledge" runtimeCompat must be an object with supported and unsupported arrays`. A failed install leaves
   an empty `.gsd/capabilities/.staging` directory. The only change to the draft: add
   `"runtimeCompat": {"supported": ["*"], "unsupported": []}` as the first-party manifest has it (spotlessApply later
   inlined the two arrays).
2. `capability install ./governance/gsd-capabilities/reconcile-knowledge --scope project --yes` printed `status:
   installed`, scope `project`, disclosure "ships no executable surfaces (declarative only)".
3. `capability list --scope project --json | jq` (row of the id): `{"id":"reconcile-knowledge","role":"feature",
   "version":"1.0.0","tier":"full","source":"./governance/gsd-capabilities/reconcile-knowledge","scope":"project",
   "status":"active","reason":null,"surfaced":true,"title":"Reconcile knowledge"}`. Keys of a project row: `id, reason,
   role, scope, source, status, surfaced, tier, title, version`.
4. `loop render-hooks ship:pre --raw | jq '.activeHooks'` (capId, kind, into): `reconcile-knowledge, contribution,
   orchestrator` and `security, gate, null`. Exactly one contribution from the capability, and its `fragment.inline` equals
   the source text (diff clean). PASS.
5. Files written by the install: project `.gsd-capabilities.json` (ledger, entry with `files:
   [".gsd/capabilities/reconcile-knowledge"]`) and `.gsd/capabilities/reconcile-knowledge/capability.json`; in the
   temporary `GSD_HOME`, `.gsd/consent.json` (record keyed by project root and id, with a sha512 `contentHash` of the
   bundle). The install does not create `.gsd/.gitignore` in a fresh project, so the repository `.gitignore` gets
   `/.gsd/` (a deviation, see below).

Negative cases:

- (a) A second scratch project without an install: list has no row, render-hooks has 0 entries from the capability.
- (b) After deleting the consent record: status `inactive`, reason "discovered, no user consent record (inactive)",
  `surfaced: false`, render-hooks 0 entries. `install ... --yes` again: `active`, 1 entry.
- (c) One changed character in the installed copy: status `inactive` with the same reason, 0 entries. Consent is bound to
  the content hash.
- (d) `capability update reconcile-knowledge --yes` fails with "not installed in global scope", because the default scope
  is global. `capability update reconcile-knowledge --scope project --yes` printed `status: upgraded` (1.0.0 to 1.0.0),
  restored the installed copy from the source and re-recorded consent (`active`, 1 entry). With a changed source and no
  update the row stays `active` and the installed copy stays old, until `update` makes them equal.
- (e) See items 3 and 5 above.

The committed (spotless-formatted) bundle was re-run in fresh scratch projects with a fresh `GSD_HOME` (verify gate 1):
installed, row `{scope: project, status: active}`, 1 matching contribution; a second project without install: 0. The real
`~/.gsd/consent.json` stayed absent, the worktree holds no `.gsd` and no `.gsd-capabilities.json`, and the scratch roots
are deleted.

Proved commands, run from the repository root (the ask rules in `.claude/settings.json` match both):

- `node .claude/gsd-core/bin/gsd-tools.cjs capability install ./governance/gsd-capabilities/reconcile-knowledge --scope project --yes`
- `node .claude/gsd-core/bin/gsd-tools.cjs capability update reconcile-knowledge --scope project --yes`

An end-to-end doctor check against a scratch root with the real `gsd-core` linked in: healthy gives `ok  gsd-capabilities:
reconcile-knowledge is installed, consented and active for this checkout`; without consent `warn ... inactive ...` with the
install command; without an install `warn ... not installed ...`.

### Gates

- Gate 1 spike re-run: 1 and 0 (above). Gate 2 jq: exit 0. Gate 3 `bash scripts/test-doctor.sh`: `445 passed, 0 failed`
  (baseline 412). Gate 4: one `gsd-capabilities` line (`skip` in the worktree, because no `.claude/gsd-core` exists
  here), `ok  claude-tracking: ... (64 files)` after `git add` of the new files.
- Gate 5 shellcheck clean. Gate 6: `.gsd-capabilities.json` ignored (0), `SKILL.md` not ignored (1), `notes.md` ignored (0).
  Gate 7: 2 ask rules.
- Gate 8 `checkGsdConfigPolicy checkAdrs checkToolingInventory spotlessCheck checkClaudeAskRules checkNotice`: BUILD
  SUCCESSFUL. Gate 9 both architecture suites: BUILD SUCCESSFUL.
- Gate 10 Vale: 0 errors on `docs/tooling.md` and ADR-0004. Gate 11 typos, editorconfig-checker and `reuse lint`: clean.
- Gate 12 ASCII: 0 non-ASCII bytes in the three new files and in the 408 added lines of the edited files. Gate 13: one
  `## Knowledge reconciliation`, six `reconcile-knowledge` lines in ADR-0004, one `34. ` option. Gate 14: 30 unique names
  and 30 in total. Gate 15: consent store untouched, worktree clean of capability files.
- The lefthook pre-commit hook passed (format, gitleaks, reuse, typos, vale, shellcheck).

### Governed files changed (for the merge prompt and the `governance-approved` label)

`governance/gsd-capabilities/reconcile-knowledge/capability.json` (new), `.claude/settings.json`, `scripts/doctor.sh`,
`.gitignore`. Not governed: the skill, the log, `scripts/test-doctor.sh`, `docs/tooling.md`, ADR-0004.

### Deviations from Plan

**1. [Rule 2 - Missing critical functionality] `/.gsd/` added to `.gitignore`**
- **Found during:** spike
- **Issue:** the plan assumed that `.gsd/` ignores itself. A fresh `--scope project` install creates no `.gsd/.gitignore`,
  so in a new clone or worktree the installed bundle would show up as untracked.
- **Fix:** `.gitignore` names `/.gsd/` and `/.gsd-capabilities.json` in one block with a comment.
- **Files modified:** `.gitignore`
- **Commit:** 6b425e5

**2. [Rule 3 - Blocking] `cmp` and a fake `node` in `scripts/test-doctor.sh`; manifest entry for the placeholder**
- **Issue:** doctor's new check uses `cmp`, which the tests' restricted `PATH` lacked, and an unlisted file under
  `gsd-core` fails the `gsd` check.
- **Fix:** `cmp` joins the linked tools, `make_env` writes a fake `node`, and `write_manifest` records
  `gsd-core/bin/gsd-tools.cjs` when present.
- **Commit:** 6b425e5

**3. Trailer.** The commit ends with `Co-Authored-By: Claude Sonnet 5.5 <noreply@anthropic.com>`, the model that ran this
task, instead of the Opus name in the dispatch note.

**4. Plan commit ledger.** `git` calls on the common git directory are refused by the worktree sandbox, so
`plan_head_before` is the starting HEAD recorded by the base check (`bcbb56f5...`), not a ledger file. HEAD was equal to
the plan commit, so `PLAN_BASE` is an ancestor of the task commit.

### Discretion decisions confirmed or open

DD-5: the ask rule covers `capability update` beside the decided `capability install`; `engines.gsd` is capped at
`>=1.24.0 <1.25.0`. Both are for the author to confirm in the pull request. A GSD reason string contains a non-ASCII dash;
doctor prints it as GSD wrote it, and no repository file holds it.

### Known stubs

None.

## Self-Check: PASSED (Task 1)

All created files exist and commit `6b425e5` is on the branch.

## Task 2

Commit `fedbc7a`: `scripts/lint.sh` and `scripts/test-lint.sh`, the Lint job as one `scripts/lint.sh --ci` step, the
`editorconfig` job of the pre-commit hook, the governed-path entry and ask rule of the script, and the documents that
describe it (docs/tooling.md "Lint" section and Getting started step, ADR-0001 amendment, ADR-0019 Confirmation,
CONTRIBUTING, `verify-touched-modules` section 2, SEED-261128-fjg).

### What was built

- `scripts/lint.sh [--ci] [--list] [--print-tools] [--help] [step...]`: eleven step functions holding the job's commands
  (`actionlint zizmor shellcheck editorconfig reuse typos vale eol renovate compose shell-tests`), a preflight that names
  a missing tool with `mise install` and the `mise x -- scripts/lint.sh` form, a token resolved once (`GH_TOKEN`, then
  `GITHUB_TOKEN`, then `gh auth token`), both variables unset and the value handed to zizmor only, the three local
  fallbacks (zizmor offline, compose skipped, eol skipped on a dirty tree) that `--ci` turns into failures, one summary
  line with the counts, every skip and partial step with its reason, and log groups, `::error` annotations and a step
  summary table under GitHub Actions. Steps always run in CI order, whatever the argument order.
- `scripts/test-lint.sh`: 104 assertions against a fixture git repository with fake tools on a restricted `PATH`. It pins
  the step order and the exact arguments of every tool, the failure-collecting behaviour, the usage errors, the missing-tool
  preflight (and that the script never calls mise), the token cases (`GH_TOKEN`, `GITHUB_TOKEN`, `gh auth token`, none
  locally, none under `--ci`; other tools never see `GH_TOKEN`; the token is never printed), compose and eol fallbacks, the
  CRLF case and an unchanged real index, the shell-tests selection (tracked only), the log groups and the summary table,
  `--print-tools` equal to the `install_args` of the real workflow, and exactly one `scripts/lint.sh --ci` run step.
- `ci.yml`: the Lint job keeps checkout, setup-node, the mise version step and mise-action (`install_args` unchanged) and
  has one step `Run the lint checks` with `GH_TOKEN: ${{ github.token }}` and `run: scripts/lint.sh --ci`.

### Gates

- Gate 1 `bash scripts/test-lint.sh`: RED first (`scripts/lint.sh` absent, then 2 failing wiring assertions before the
  workflow edit), final `104 passed, 0 failed`. Gate 2: shellcheck clean on both scripts, `scripts/lint.sh` mode 100755.
- Gate 3: actionlint and `zizmor --offline` on `ci.yml`: no findings. Gate 4: the Lint job has 2 named steps (was 12) and
  one `scripts/lint.sh --ci` line (was 0). Gate 5: `--print-tools` prints `aqua:rhysd/actionlint zizmor shellcheck
  editorconfig-checker python uv pipx:reuse npm:renovate typos vale`.
- Gate 6: one `scripts/lint.sh` line in `governance/governed-paths.txt` and one `Edit(/scripts/lint.sh)` ask rule.
- Gate 7 hook probe: one `editorconfig-checker {staged_files}` line in `lefthook.yml`; a staged `ec-probe.cfg` holding `x  `
  without a final newline made `lefthook run pre-commit --no-auto-install` exit 1 with `editorconfig > ec-probe.cfg: wrong
  line endings or no final newline` and `1 errors found`; the probe was unstaged and deleted. The real commit then ran all
  nine hook jobs, `editorconfig` included, green.
- Gate 8 `checkClaudeAskRules checkGsdConfigPolicy checkAdrs checkToolingInventory spotlessCheck checkNotice` and both
  architecture suites: BUILD SUCCESSFUL (the three document checks were re-run with `--rerun-tasks` to prove they
  executed).
- Gate 9 `mise x -- scripts/lint.sh` on the committed tree: exit 0, `lint summary: 11 steps, 11 passed, 0 failed, 0 skipped,
  0 partial`, so zizmor ran online with the gh token and no step was skipped. The `shell-tests` step took 273 s, almost all
  of it `scripts/test-doctor.sh`.
- Gate 10 Vale on the four documents: 0 errors, 0 warnings, 0 suggestions; typos on the skill and both scripts: clean.
- Gate 11: 0 non-ASCII bytes in both scripts; 0 non-ASCII bytes in the 141 added lines of the seven documents and
  workflow files since `PLAN_BASE`. Gate 12: one `## Lint` heading. Gates 13 and 14: exactly one `-|` line in the
  `docs/tooling.md` diff (the zizmor row, re-padded to the same width, `local, CI, hook`).

### Governed files changed (for the merge prompt and the `governance-approved` label)

`.github/workflows/ci.yml`, `.github/CONTRIBUTING.md`, `.claude/settings.json`, `governance/governed-paths.txt`, and
`scripts/lint.sh` (a new file that this change makes a governed path). Not governed: `lefthook.yml`, `scripts/test-lint.sh`,
`docs/tooling.md`, ADR-0001, ADR-0019, `.claude/skills/verify-touched-modules/SKILL.md`, the seed.

### Deviations from Plan

**1. Trailer.** The commit ends with `Co-Authored-By: Claude Sonnet 5.5 <noreply@anthropic.com>`, as Task 1 did, the model
that ran this task.

**2. Fixture scripts as heredocs.** The first draft of `test-lint.sh` wrote the fake tool and the fixture test scripts in
single-quoted strings; shellcheck reported SC2016 as info. No suppression was added: the fake tool and the fixture scripts
are written with quoted heredocs, and the one workflow grep no longer contains a `$`.

**3. Plan commit ledger.** As in Task 1, `plan_head_before` for this task is the HEAD recorded at its start (`dfa2692e`,
the merge of Task 1); the Task 3 executor sets the plan-level frontmatter.

### Observations

- `renovate-config-validator` prints a `Cannot find module './build/Release/re2.node'` stack trace on this machine and then
  passes (exit 0). It comes from the npm package's optional native module and appears in the pre-existing job command too;
  it is out of scope and recorded here only so a reader of a local run does not mistake it for a failure.
- The Lint job summary table needs `GITHUB_STEP_SUMMARY`, which GitHub Actions sets; the script writes it only when
  `GITHUB_ACTIONS=true`.

### Discretion decisions confirmed or open

DD-1 (script at `scripts/lint.sh`, governed with an ask rule), DD-2 (no mise task, one line in the seed), DD-3 (one
workflow step, log groups and a step summary in place of per-step timings), DD-8 (ADR-0001 amendment) and DD-9 (zizmor
row gains `hook`) were applied as planned. For the author in the pull request: steps always run in CI order whatever the
argument order, and the script keeps the CI job's `shell-tests` step, so a full local run takes about five minutes.

### Known stubs

None.

## Self-Check: PASSED (Task 2)

`scripts/lint.sh` and `scripts/test-lint.sh` exist and commit `fedbc7a` is on the branch.

## Task 3

Commit `2486f77`: the project skills `upstream-contribution` and `orchestrate-gsd`, the ADR-0013 corrections, the record
of the three tracked project skills (ADR-0014, AIDEV-02, AIDEV-03, docs/tooling.md "Tracked Claude Code files"), the
`## Working Rules` section and the regenerated Project Skills table of `.claude/CLAUDE.md`, and five pending todos.

### What was built

- `.claude/skills/upstream-contribution/SKILL.md`: front matter with a plain single-line description (UP-0024) and seven
  sections: Start here, Before drafting, Writing the text, Size and scope of a fix pull request, Verification, Approval
  and publication, After publication. Each rule has its reason and record, and the skill points to ADR-0013,
  docs/tooling.md and the templates instead of repeating them. The CLA rule (follow-up commit `aa5db37`) records the
  requirement only: AxonIQ projects require a signed CLA before a pull request can be merged, so every AxonIQ pull request
  plan includes the CLA check (the CLA bot comments on the pull request); for any other project the plan finds out whether
  a CLA or a DCO sign-off is required. It says nothing about who has signed.
- `.claude/skills/orchestrate-gsd/SKILL.md`: Ground rule, Executor dispatch context (by-path `<execution_context>`, quick
  planner contributions), Checkpoint returns (`git worktree list`), Post-merge gate, UAT in `/gsd-verify-work`, Next-step
  suggestions, Shipping a phase (the `reconcile-knowledge` capability, the doctor step `gsd-capabilities`), and Shipping a
  quick-task or docs branch (five numbered steps and what "merge without waiting" allows).
- ADR-0013: step 4 names the committed IDE profile (`--profile-path`) and the planted probe; the second amendment of
  2026-12-06 points to the narrowing; a new "Second amendment of 2026-12-10 (author decisions of 2026-12-08 and
  2026-12-09, recorded by quick task 261210-jq8)" with two bullets (inspection profile, local CodeRabbit findings); two
  More Information bullets. The front matter date was already 2026-12-10.
- `docs/templates/upstream-record.md`: the last bullet of "Local CodeRabbit review". `docs/tooling.md`: the skill pointer
  and the new triage rule in "Upstream pull request review"; a fifth narrow exception, the closing paragraph naming the
  four skills that move into the Phase 8 plugin, and an "Adding a project skill" paragraph in "Tracked Claude Code files".
- ADR-0014: the Considered Options bullet, the Tracked files paragraph (five `SKILL.md` directories), the subsection
  `### Project skills from the memory audit (author decision of 2026-12-10, amending AIDEV-02 and AIDEV-03)`, the pros and
  cons option, the More Information decision list and revisit line. `.planning/REQUIREMENTS.md`: one sentence each on the
  AIDEV-02 and AIDEV-03 lines; checkbox lines and the traceability table unchanged (AIDEV-02 stays Phase 8, Pending).
- Five todos (area planning: Phase 1 to 3 learnings, Phase 4 plan and Codex review; area tooling: skills survey with an
  architecture track, `query commit` deletions check, non-English lint step), all `severity: minor` (DD-12).
- `.claude/CLAUDE.md`: `## Working Rules` after "Agent Git Workflow" (intro of two lines, five bullets of two lines
  each, 120 columns, no memory names), and the Project Skills table regenerated through GSD: a temporary copy, `gsd-tools
  generate-claude-md --output <copy>`, and only the three new rows copied into the skills block (the block is identical to
  the copy's). No other part of the file changed (three hunks: two in the skills block, one for the section).

### Gates

- Gate 1 front matter: both skills pass (name equals directory, one description line that starts with a letter). Gate 2:
  footer line 1, `worktree list` 1. Gate 3: 0 non-ASCII bytes in both skills and the five todos; 0 in the added lines of
  the six edited documents since `PLAN_BASE` (293 diff lines). Gate 4: `Second amendment of 2026-12-10` 2, `planted` 4,
  `upstream-contribution` 1 in ADR-0013 and 4 in docs/tooling.md.
- Gate 5: the skills block has 9 table lines, the three new rows start their description with a letter, and the diff of
  `.claude/CLAUDE.md` has only the three hunks above. Gate 6: 20 pending todos; each new file has the five front matter
  keys and `severity: minor`.
- Gate 7 (after `git add`): `ok  claude-tracking: only project-owned files are tracked under .claude (66 files)`.
- Gate 8: `checkAdrs checkToolingInventory spotlessCheck checkGsdConfigPolicy checkClaudeAskRules checkNotice` BUILD
  SUCCESSFUL (re-run with `--rerun-tasks`), and both architecture suites BUILD SUCCESSFUL.
- Gate 9: Vale 0 errors, 0 warnings (the first run found two `Google.Will` warnings in my new text, fixed by rewording);
  typos clean; editorconfig-checker clean.
- Gate 10 `mise x -- scripts/lint.sh` on the committed tree: exit 0, `lint summary: 11 steps, 11 passed, 0 failed, 0 skipped,
  0 partial`.
- Gate 11 Working Rules: one heading, five `- **` bullets, longest bullet 2 lines, 0 lines over 120 columns, 2 mentions of
  `orchestrate-gsd`, and the section (line 371) comes after `GSD:profile-end` (317) and the Agent Git Workflow section
  (338). Gate 12: one subsection in ADR-0014, 5 mentions of `orchestrate-gsd` there, 2 AIDEV lines with "interim exception"
  and 2 with `ADR-0014`, 2 traceability rows unchanged, 3 `reconcile-knowledge` lines in the tracked files section.
- `scripts/test-doctor.sh` was not re-run: no script changed in this task, and the lint run above executed it in the
  `shell-tests` step.
- The lefthook pre-commit hook passed (format, gitleaks, reuse, typos, vale, editorconfig).

### Governed files changed (for the merge prompt and the `governance-approved` label)

None. `.claude/CLAUDE.md`, the two new `.claude/skills/*/SKILL.md` files, ADR-0013 and ADR-0014, `docs/tooling.md`, the
template and `.planning/` files are not governed paths (DD-11).

### Deviations from Plan

**1. Trailer.** The commit ends with `Co-Authored-By: Claude Sonnet 5.5 <noreply@anthropic.com>`, as Tasks 1 and 2 did, the
model that ran this task.

**2. CLA wording (orchestrator corrections).** The skill records only the requirement (a signed CLA before merge, the
CLA check in every AxonIQ pull request plan, a CLA or DCO check for other projects), made in the follow-up commit
`aa5db37`.

**3. Link in the "Adding a project skill" paragraph.** The plan pointed to the known defects of the generator "see
docs/upstream"; the paragraph links UP-0022 and UP-0023 (CLAUDE.md link and embed mode defects) and UP-0024 (the folded
description) by file.

**4. Plan commit ledger.** As before, `plan_head_before` is the plan commit `bcbb56f5`, recorded from the dispatch (the
worktree sandbox refuses the common git directory); `commits: 5` is measured with `git rev-list --count` and includes the
merge commits of Tasks 1 and 2.

### Discretion decisions for the author in the pull request

DD-1 to DD-3, DD-5, DD-8, DD-9 as Tasks 1 and 2 report. This task: DD-4 (no `gsd-` prefix in the new skill names), DD-8
(ADR-0014 and the AIDEV amendment in one wording with the tooling list), DD-11 (the three skills are not mapped in
`agent_skills` and not governed), DD-12 (the five todos are `minor`). The five pending todos for the author: the Phase 1 to
3 learnings extraction, the skills survey with the architecture track, the Phase 4 plan and Codex review, the
`query commit` deletion check and the non-English lint step.

### Known stubs

None.

## Self-Check: PASSED (Task 3)

Both skill files and the five todo files exist and commit `2486f77` is on the branch.

## Code review fixes

The code review (`261210-jq8-REVIEW.md`, standard depth) found 1 blocker, 5 warnings and 6 info findings; all 12 are
fixed in `83e77af1`, `53d49693` and `19becd89`.

- CR-01: the tracked planning artifacts no longer carry personal facts about the author; the log no longer points at
  the classification table.
- WR-01 supersedes the Task 2 token wording above: the Lint job now has two steps, `scripts/lint.sh --ci zizmor` with
  the job token and `scripts/lint.sh --ci --skip zizmor` without one, and `test-lint.sh` proves that their union is the
  full step list. WR-02: both token variables are unset on every run.
- WR-03 to WR-05: the doctor `gsd-capabilities` check never aborts doctor on malformed output, names the right fix for
  `incompatible`, and cross-checks `loop render-hooks` for every declared point.
- IN-01 to IN-06: fixed as the review proposed.

Gates after the fixes: `test-lint.sh` 145 passed, `test-doctor.sh` 475 passed, `mise x -- scripts/lint.sh` 11 of 11.
