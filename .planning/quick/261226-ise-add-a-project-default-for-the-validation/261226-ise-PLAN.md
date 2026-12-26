---
phase: quick-261226-ise
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - ~/.cache/gsd-7297/wt/src/init.cts
  - ~/.cache/gsd-7297/wt/src/init-command-router.cts
  - ~/.cache/gsd-7297/wt/src/cli-surface.cts
  - ~/.cache/gsd-7297/wt/src/quick-batch-dispatch.cts
  - ~/.cache/gsd-7297/wt/src/config.cts
  - ~/.cache/gsd-7297/wt/src/config-schema-defaults.cts
  - ~/.cache/gsd-7297/wt/gsd-core/bin/shared/config-schema.manifest.json
  - ~/.cache/gsd-7297/wt/gsd-core/workflows/quick.md
  - ~/.cache/gsd-7297/wt/gsd-core/workflows/quick-batch.md
  - ~/.cache/gsd-7297/wt/gsd-core/workflows/help/modes/full.md
  - ~/.cache/gsd-7297/wt/gsd-core/workflows/help/modes/full.compact.md
  - ~/.cache/gsd-7297/wt/gsd-core/references/planning-config.md
  - ~/.cache/gsd-7297/wt/commands/gsd/quick.md
  - ~/.cache/gsd-7297/wt/commands/gsd/quick-batch.md
  - ~/.cache/gsd-7297/wt/skills/gsd-quick/SKILL.md
  - ~/.cache/gsd-7297/wt/skills/gsd-quick-batch/SKILL.md
  - ~/.cache/gsd-7297/wt/pi/package-skills/gsd-quick/SKILL.md
  - ~/.cache/gsd-7297/wt/pi/package-skills/gsd-quick-batch/SKILL.md
  - ~/.cache/gsd-7297/wt/tests/section-manifest-init-facts.test.cjs
  - ~/.cache/gsd-7297/wt/tests/config.test.cjs
  - ~/.cache/gsd-7297/wt/tests/quick-batch-dispatch.test.cjs
  - ~/.cache/gsd-7297/wt/tests/cli-surface-orchestration-gate-locks.test.cjs
  - ~/.cache/gsd-7297/wt/tests/gsd-quick-batch-quick-regression.test.cjs
  - ~/.cache/gsd-7297/wt/docs/CONFIGURATION.md
  - ~/.cache/gsd-7297/wt/docs/COMMANDS.md
  - ~/.cache/gsd-7297/wt/docs/CLI-TOOLS.md
  - ~/.cache/gsd-7297/wt/docs/USER-GUIDE.md
  - ~/.cache/gsd-7297/wt/docs/features/quick-mode.md
  - ~/.cache/gsd-7297/wt/docs/features/quick-batch.md
  - ~/.cache/gsd-7297/wt/docs/how-to/handle-quick-and-fast-tasks.md
  - ~/.cache/gsd-7297/wt/docs/how-to/batch-quick-tasks.md
  - ~/.cache/gsd-7297/wt/docs/reference/workflow-fragments.md
  - ~/.cache/gsd-7297/wt/docs/FEATURES.md
  - ~/.cache/gsd-7297/wt/docs/reference/coverage-matrix.md
  - ~/.cache/gsd-7297/wt/docs/CLI-SURFACE-MANIFEST.json
  - ~/.cache/gsd-7297/wt/CONTEXT.md
  - ~/.cache/gsd-7297/wt/.changeset/7297-quick-validate-default.md
  - .claude/skills/contribute-to-gsd-core/SKILL.md
  - docs/upstream/0036-gsd-quick-validate-default.md
  - .planning/notes/2026-12-20-full-work-plan-to-phase-4.md
autonomous: true
requirements: [UPS-01, UPS-03]

estimate:
  tokens: 85000
  raw_tokens: 170000
  tasks: 3
  confidence: high

must_haves:
  truths:
    - "In a project with `workflow.quick_validate: true`, `gsd-tools query init.quick` and `init.quick-batch` without flags report `modes` with `validate` and include the plan-checker and verification sections, exactly as with `--validate`; without the key both answer as on `next`"
    - "`--research`, `--discuss` and `--full` add to the key; `--skip-validate` removes only the validation that the key adds, so `--skip-validate --validate` and `--skip-validate --full` still validate; `--resume` on both commands ignores the key"
    - "`quickRunModes` in `src/init.cts` is the only place that decides the modes of a run, and both workflow files take their modes from the `modes` that init returns"
    - "The RED commit fails 32 tests in four files and the code commit fails none; the tests reach the behaviour through the CLI and through the bash lines of both shipped workflow files"
    - "`config-get workflow.quick_validate` answers `false` in a project without the key, and `config-set` refuses every value except `true` and `false`"
    - "The documentation, the help, the changeset, CONTEXT.md and every generated file describe the change, and `npm run lint:ci`, the changeset lint and the documentation lint pass on the last commit (the last two with a temporary number)"
    - "The full suite passed in the container on the last commit, with `GSD_EMITTED_BASE` at its merge base with `next`"
    - "`contribute-to-gsd-core` names the newest `next` in its last-refresh note and holds what the reviews up to 2026-12-26 add"
    - "UP-0036 holds the contract, the overlap with the pull requests 6653 and 7070, the marked place for the reviews and the draft of the pull request body in the enhancement template"
    - "Unit UG7 of the work plan says that the change is prepared and what comes next"
    - "Nothing was pushed, commented or edited on GitHub"
  artifacts:
    - path: "~/.cache/gsd-7297/wt/src/init.cts"
      provides: "quickRunModes, the one owner of the rule, and the modes field of init.quick and init.quick-batch"
      contains: "function quickRunModes("
    - path: "~/.cache/gsd-7297/wt/tests/section-manifest-init-facts.test.cjs"
      provides: "The behaviour of the key, the flags, a resume and a workstream through the CLI and through both workflow files"
      contains: "workflow.quick_validate starts new quick tasks and quick batches validated"
    - path: "~/.cache/gsd-7297/wt/.changeset/7297-quick-validate-default.md"
      provides: "The changeset of the enhancement"
      contains: "pr: 0"
    - path: ".claude/skills/contribute-to-gsd-core/SKILL.md"
      provides: "The refreshed skill of the target"
      contains: "gen:cli-surface-manifest"
    - path: "docs/upstream/0036-gsd-quick-validate-default.md"
      provides: "Contract, overlap, checks, the place for the reviews and the draft of the pull request"
      contains: "## Contract"
  key_links:
    - from: "~/.cache/gsd-7297/wt/gsd-core/workflows/quick.md"
      to: "~/.cache/gsd-7297/wt/src/init.cts"
      via: "the init line passes $SKIP_VALIDATE_PARAM and the step after it reads modes"
      pattern: "SKIP_VALIDATE_PARAM"
    - from: "~/.cache/gsd-7297/wt/gsd-core/workflows/quick-batch.md"
      to: "~/.cache/gsd-7297/wt/src/init.cts"
      via: "the init line passes $SKIP_VALIDATE_PARAM and the resume id, and the step after it reads modes"
      pattern: "RESUME_BATCH_ID:\\+--resume"
    - from: "~/.cache/gsd-7297/wt/src/init-command-router.cts"
      to: "~/.cache/gsd-7297/wt/src/init.cts"
      via: "the router hands skip-validate and resume to both init commands"
      pattern: "'skip-validate': flags\\['skip-validate'\\]"
---

<!-- planner-discipline-allow: /Users/ -->
<!-- planner-discipline-allow: ~/ -->
<!-- planner-discipline-allow: UP- -->
<!-- planner-discipline-allow: ADR- -->
<!-- planner-discipline-allow: github.com/ -->
<!-- planner-discipline-allow: gsd-core# -->
<!-- planner-discipline-allow: .planning -->
<!-- planner-discipline-allow: docs/upstream -->

<objective>
Let a GSD project switch the validation of quick tasks on by default, as the maintainer approved on
open-gsd/gsd-core#7297, and bring the change to the point where only the reviews, the author's approval and the push are
missing.

Purpose: a forgotten `--validate` starts a quick task without the plan checker and the verifier. One key in
`.planning/config.json` decides it once for the project.

Output: three commits on the branch `enhance/7297-quick-validate-default` of a clone outside this repository, the
refreshed skill `contribute-to-gsd-core`, and UP-0036 with the contract and the draft of the pull request.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.claude/skills/contribute-to-gsd-core/SKILL.md
@.claude/skills/upstream-contribution/SKILL.md
@docs/upstream/0036-gsd-quick-validate-default.md
</context>

<ground_rules>
**Names used below.** L is the checkout of this repository in which the plan runs, and every `<automated>` command
starts there. U is `/Users/afanasyev/.cache/gsd-7297/wt`, the worktree of the clone of open-gsd/gsd-core, clean at
`98f9f4cf6729161e1c8384ac0928f486d65011ae` with its `node_modules`. W is `/Users/afanasyev/.cache/gsd-7297/work`, a
directory for logs and extracted blocks; create it. PLAN is this file.

**Execution mode.** The main session runs this plan in L and edits U itself, by the author's earlier decision
(`.planning/quick/261207-l24-prepare-the-upstream-fix-pull-request-fo/261207-l24-SUMMARY.md`), as in the quick tasks
261223-nja and 261224-ooj. An isolated `gsd-executor` cannot do it, because the worktree path guard blocks its writes to
U. When a write to U is refused, stop and report. Never work around it.

**Stop and report, never cut scope.** The design is decided and was carried out once in a throwaway clone during the
planning: the same patches gave the numbers that the tasks name. When a patch does not apply, a number differs, a gate
fails for a reason that this plan does not name, or the work does not fit into your context, stop at the last commit and
report what you saw. Do not redesign, do not leave a step out, do not weaken a test, and do not call a partial result
done.

**Nothing leaves this machine.** No `git push`, no `gh pr create`, `gh issue comment`, `gh pr comment`, `gh pr edit` or
any other write to GitHub. `git fetch` and GET requests are fine. The orchestrating session runs the fresh-agent, Codex,
reader and CodeRabbit reviews, asks the author and publishes.

**Whose rules apply.** In U the rules of open-gsd/gsd-core win (ADR-0030, part Pull requests), so U gets no rule, record
ID or decision ID of this repository in code, comments, commits or documentation. In L the rules of this repository
apply. Run each git command on its own there, without loops, chains or redirects. Never use `git stash`.

**Regenerate** means these three commands in U, always in this order: `npm run build:lib`,
`npm run gen:cli-surface-manifest`, `npm run regen:derived`. The manifest is written from the compiled registry, and the
last command writes the coverage matrix from the manifest, so another order leaves one of the two stale.

**The exact texts** stand once, in `<blocks>`, each between two marker comments and inside a fence of five backticks.
Extract one with this function, and never retype it:

```bash
block() { awk -v n="$1" '$0 == "<!-- block:" n " -->" {f = 1; next} $0 == "<!-- /block:" n " -->" {f = 0} f && !/^`````/' "$PLAN"; }
```
</ground_rules>

<design>
The contract is the block `up0036-contract`, and the first part of the block `up0036-pr` explains the design. This is
only what helps to recognise a surprise:

- `quickRunModes(ctx, options)` in `src/init.cts` reads the key with the existing `readConfigJsonBoolean`. So only a real
  `true` counts, and a workstream inherits the key of the project and can turn it off.
- Step 1 of `quick.md` still lists the flags, because `tests/quick-plan-pre-capabilities.test.cjs` pins that list. Only
  the banner waits for `modes`.
- Without the two growth trailers of the code commit the test `differential attribution over the real tree` fails; that
  was tried.
- `tests/cli-surface-orchestration-gate-locks.test.cjs` installs GSD and needs `hooks/dist`, which git ignores and which
  U does not have yet. Without `npm run build:hooks` one of its tests fails on the base commit as well.
- REQ-QUICK-03 of the target ("skip ... by default") stays true. The translations and `docs/INSTALL-MANIFEST.json` need
  no change.
</design>

<planning_gates>
Outcomes of the planner detectors on 2026-12-26:

- API Coverage: `api-coverage.cjs --json` on this plan returned `detected: false`. No API is integrated: the change adds a key and a flag to a CLI, and GitHub is only read. No `COVERAGE.md` is needed.
- Assumption-Delta: `assumption-delta scan 261226-ise --json` returned `skipped: true` (`phase_unresolved`, a quick task has no phase in the roadmap). No identity model changes.
- Schema Push: no Payload, Prisma, Drizzle, Supabase or TypeORM file is in scope, so no schema push task is needed.
- Security: `<threat_model>` below, ASVS level 1, blocking on high.
- Package installs: none new. `npm ci` in the container installs the committed lock file, so the package-legitimacy gate
  has nothing to audit.
- Governed paths: none of the files in L is listed in `governance/governed-paths.txt`.
</planning_gates>

<tasks>

<task type="tracer">
  <name>Task 1: Switch validation on by the key, from the config file through init to both workflows, tests first</name>
  <files>~/.cache/gsd-7297/wt/tests/section-manifest-init-facts.test.cjs, ~/.cache/gsd-7297/wt/tests/config.test.cjs, ~/.cache/gsd-7297/wt/tests/quick-batch-dispatch.test.cjs, ~/.cache/gsd-7297/wt/tests/cli-surface-orchestration-gate-locks.test.cjs, ~/.cache/gsd-7297/wt/tests/gsd-quick-batch-quick-regression.test.cjs, ~/.cache/gsd-7297/wt/src/init.cts, ~/.cache/gsd-7297/wt/src/init-command-router.cts, ~/.cache/gsd-7297/wt/src/cli-surface.cts, ~/.cache/gsd-7297/wt/src/quick-batch-dispatch.cts, ~/.cache/gsd-7297/wt/src/config.cts, ~/.cache/gsd-7297/wt/src/config-schema-defaults.cts, ~/.cache/gsd-7297/wt/gsd-core/bin/shared/config-schema.manifest.json, ~/.cache/gsd-7297/wt/gsd-core/workflows/quick.md, ~/.cache/gsd-7297/wt/gsd-core/workflows/quick-batch.md, ~/.cache/gsd-7297/wt/commands/gsd/quick.md, ~/.cache/gsd-7297/wt/commands/gsd/quick-batch.md</files>
  <precondition>U is clean, on its branch `enhance/7297-quick-validate-default` and at 98f9f4cf6, and `docker info` answers.</precondition>
  <behavior>
    - The key alone gives `modes` `["validate"]` and the validation sections, for `init quick` and `init quick-batch`.
    - The key with `--research`, or with `--discuss --research`, gives these modes and `validate`.
    - The key with `--skip-validate` gives no mode; with `--skip-validate --research` it gives `["research"]`.
    - The key with `--skip-validate --validate` gives `["validate"]`, and with `--skip-validate --full` all three modes.
    - `--resume` with the key gives no mode, and `--resume --validate` gives `["validate"]`, for both commands.
    - A workstream without a config inherits the key, and one that sets it to false turns it off.
    - `--skip-validate` is no part of the description of the task.
    - The init lines of both workflow files, run in bash with the real CLI, give these results too.
    - Controls, which pass without the change: no key, no key with `--validate` or `--full`, the key false, the key as the string `"true"`.
    - `config-get` answers `false` without the key; `config-set` takes `true` and refuses `yes`, `1` and `TRUE`.
  </behavior>
  <action>
    1. Create W. In U run `git fetch origin +next:refs/remotes/origin/next` and write the hash of `origin/next` to the file `next` in W. It was ac1768000 at the end of the planning, two commits after 98f9f4cf6. Still do this task on 98f9f4cf6, because the patches are made for that commit; Task 2 moves the branch.
    2. Extract the block `tests.patch` into W and apply it in U with `git apply --unidiff-zero`. Run `npm run build:lib` and `npm run build:hooks`, then each of the five changed test files alone with `node --test` and standard input from `/dev/null`, because three tests read it. Expected, passed and failed: section-manifest-init-facts 48 and 19, config 900 and 2, quick-batch-dispatch 54 and 1, cli-surface-orchestration-gate-locks 424 and 10, gsd-quick-batch-quick-regression 13 and 0. Save the output to the file `red.txt` in W. No test whose name ends in `(control)` may fail.
    3. Commit the five files with the block `commit-tests`. A separate failing commit first is the practice of the target (`docs/contributor-standards.md`, "TDD discipline").
    4. Extract the block `code.patch` into W and apply it the same way. Read the diff once against `<design>`. Then regenerate, as the ground rules say. `git status` then lists 17 changed files: the ones of the patch, the four generated files under `skills/` and `pi/package-skills/` for the two commands, `docs/CLI-SURFACE-MANIFEST.json` and `docs/reference/coverage-matrix.md`. Another file is a reason to stop.
    5. Run the five files and `tests/quick-plan-pre-capabilities.test.cjs`. No test fails, and the passed counts are 67, 902, 55, 434, 14 and 1. Save the output to the file `green.txt` in W.
    6. Commit with the block `commit-code`. Its two growth trailers and the co-author line form one last paragraph without an empty line between them, or git does not read them as trailers. Then run the emitted attribution test as the verify command does; it takes about a minute and a half.
  </action>
  <verify>
    <automated>cd /Users/afanasyev/.cache/gsd-7297/wt && npm run build:lib && GSD_EMITTED_BASE="$(git merge-base HEAD origin/next)" node --test tests/section-manifest-init-facts.test.cjs tests/config.test.cjs tests/quick-batch-dispatch.test.cjs tests/cli-surface-orchestration-gate-locks.test.cjs tests/gsd-quick-batch-quick-regression.test.cjs tests/quick-plan-pre-capabilities.test.cjs tests/emitted-attribution.test.cjs < /dev/null</automated>
  </verify>
  <done>Two commits stand on the branch, the first with 32 failing tests, the second with none. With the key on, both init commands and the init lines of both workflow files give a validated run, and every row of the behaviour list holds.</done>
</task>

<task type="auto">
  <name>Task 2: Document the key, pass every check of the target and start the full suite on the last commit</name>
  <files>~/.cache/gsd-7297/wt/docs/CONFIGURATION.md, ~/.cache/gsd-7297/wt/docs/COMMANDS.md, ~/.cache/gsd-7297/wt/docs/CLI-TOOLS.md, ~/.cache/gsd-7297/wt/docs/USER-GUIDE.md, ~/.cache/gsd-7297/wt/docs/features/quick-mode.md, ~/.cache/gsd-7297/wt/docs/features/quick-batch.md, ~/.cache/gsd-7297/wt/docs/how-to/handle-quick-and-fast-tasks.md, ~/.cache/gsd-7297/wt/docs/how-to/batch-quick-tasks.md, ~/.cache/gsd-7297/wt/docs/reference/workflow-fragments.md, ~/.cache/gsd-7297/wt/gsd-core/references/planning-config.md, ~/.cache/gsd-7297/wt/gsd-core/workflows/help/modes/full.md, ~/.cache/gsd-7297/wt/gsd-core/workflows/help/modes/full.compact.md, ~/.cache/gsd-7297/wt/CONTEXT.md, ~/.cache/gsd-7297/wt/.changeset/7297-quick-validate-default.md</files>
  <action>
    1. Extract the block `docs.patch` into W and apply it in U with `git apply --unidiff-zero`. In the entry of `CONTEXT.md` on the Quick-Batch Dispatch Core, the sentence that starts with `parseQuickBatchArgs` lists the flags it accepts: put `--skip-validate`, in backticks like its neighbours, between `--validate` and `--research`. Nothing else in `CONTEXT.md` changes.
    2. Regenerate. `git status` then lists 16 files: the 13 of the patch, `CONTEXT.md`, `docs/FEATURES.md` and `docs/reference/coverage-matrix.md`. Commit them with the block `commit-docs`.
    3. Fetch `origin/next` again, write its hash to the file `next` in W, and rebase the branch onto it when it is not 98f9f4cf6. In a conflict in a generated file take the side of `next` and go on. A conflict in any other file is a reason to stop and report. After the rebase run `npm ci` before anything else, because `next` changed `package.json` and the lock file, then regenerate and fold what changed into the documentation commit, which nobody has seen yet. Then repeat step 5 of Task 1; no test may fail, and the counts can grow with `next`. On ac1768000 the planning saw no conflict, nothing to fold in, and the same counts.
    4. Run `npm run lint:ci`, which takes about two minutes, and `node scripts/benchmark-compact-content.cjs --check`. Both exit with 0.
    5. The changeset lint and the documentation lint of the skill refuse `pr: 0`, and the number exists only once the pull request is open. So write 7297 into the changeset for a moment, run both with `GITHUB_BASE_REF=next`, see both pass, and restore the file with `git checkout`. The committed changeset keeps `pr: 0`.
    6. Start the full suite on the last commit with the command of the skill `contribute-to-gsd-core`, section "The full test suite, for the commit that goes to review". Put that command into the script `suite.sh` in W: it changes into U, sets `WORK` to W and `BASE` to `git merge-base HEAD origin/next`, prints the word `head` and the hash of the last commit as its first line, and then runs the command of the skill unchanged. Run it in the background mode of the shell tool with its output in the file `suite.result` in W. It takes about half an hour. From now on U must not change. Go on with Task 3 meanwhile.
  </action>
  <verify>
    <automated>cd /Users/afanasyev/.cache/gsd-7297/wt && test -z "$(git status --porcelain)" && test "$(git rev-list --count origin/next..HEAD)" -eq 3 && npm run lint:ci && node scripts/benchmark-compact-content.cjs --check</automated>
  </verify>
  <done>Three commits stand on the newest `next`, `lint:ci` passes on the last one, both changeset lints pass with a number, and the container suite runs on that commit.</done>
</task>

<task type="auto">
  <name>Task 3: Refresh the skill, and bring UP-0036 and the work plan up to date</name>
  <files>.claude/skills/contribute-to-gsd-core/SKILL.md, docs/upstream/0036-gsd-quick-validate-default.md, .planning/notes/2026-12-20-full-work-plan-to-phase-4.md</files>
  <action>
    1. **The skill.** The planning read the rule files of the target and the reviews from f1a446b1f to 98f9f4cf6 and to 2026-12-26; the blocks hold what follows from them. In the line `Last refresh` put the hash of the file `next` in W and the day 2026-12-26 for the reviews. Insert the block `skill-gate4` after the sentence of gate 4 that ends with "has to name the new commit.", the block `skill-lint` after "commit what changed." of the section on the lint, and the block `skill-growth` at the end of the section on the full test suite. The first two continue the line that they follow. When `next` moved, first read `git log -p 98f9f4cf6..origin/next` for the rule files that the skill names, and correct what it makes wrong. The `description` stays, so `.claude/CLAUDE.md` needs no regeneration.
    2. **UP-0036.** Set `updated` to 2026-12-26. Insert the block `up0036-contract` between the paragraph that ends with "found no duplicate." and the heading of the issue draft. Append the block `up0036-pr` at the end of the file. In the section on the maintainer decision replace the paragraph that starts with "Next step:" and ends with "Removal criteria apply." with the block `up0036-next`. The status stays `reported`.
       Then measure the two trial merges that the block `up0036-pr` describes again: in U, `git fetch origin refs/pull/6653/head refs/pull/7070/head`, then `git merge-tree --write-tree --name-only HEAD` with the head of each, which `git ls-remote origin` prints. Write the heads and the files that you see, when they differ from the block. This changes no file in U, so the running suite is not disturbed.
       Fill every placeholder in angle brackets and capitals:
       `BASE` is the merge base in full, and `TEST_COMMIT`, `CODE_COMMIT` and `DOCS_COMMIT` are the three commits with ten characters. `NEW_TESTS` names the failing cases of `red.txt` and the result of `green.txt`, such as "32 cases in four files fail on the test commit, none on the code commit". After step 4 of this task, `SUITE` is "exit 0, N tests, N pass, 0 fail, N skipped" and `SUITE_SHORT` is "N tests, 0 failed, N skipped".
    3. **The work plan.** Replace the heading line of unit UG7 with the block `note-ug7`. Nothing else in the note changes: the scope of the unit and its row in "Waits on outside people" stay true.
    4. **The suite.** Wait for the background command of Task 2 with the report of the shell tool. `suite.result` has to say exit 0 and fail 0. When a test fails, run its file alone in the same container setup at the last commit and at the merge base, and repeat the whole suite once. When the second run fails as well, stop and report both. Write the sums and the exit status into UP-0036.
    5. Run `mise x -- ./gradlew spotlessApply`; it pads the tables of the record, also inside the Markdown fences. Then run the verify commands and make two commits: the skill with the block `commit-skill`, the record and the work plan with the block `commit-records`. The hook may format again; commit what it leaves.
  </action>
  <verify>
    <automated>grep -c '^## Contract$' docs/upstream/0036-gsd-quick-validate-default.md && ! grep -nE '<[A-Z0-9_]+>' docs/upstream/0036-gsd-quick-validate-default.md && grep -x 'exit 0' /Users/afanasyev/.cache/gsd-7297/work/suite.result && grep -x 'fail 0' /Users/afanasyev/.cache/gsd-7297/work/suite.result && grep -x "head $(git -C /Users/afanasyev/.cache/gsd-7297/wt rev-parse HEAD)" /Users/afanasyev/.cache/gsd-7297/work/suite.result</automated>
    <!-- grep -c '^## Contract$' docs/upstream/0036-*.md  [HEAD=0 EXPECT==1]; suite.result does not exist before Task 2 -->
    <automated>mise x -- scripts/lint.sh --skip shell-tests-and-isolation</automated>
    <automated>mise x -- ./gradlew spotlessCheck checkUpstreamRecords --console=plain</automated>
  </verify>
  <done>The skill, UP-0036 and unit UG7 say what is true on 2026-12-26, the full suite passed on the last commit of U and its sums stand in UP-0036, the lints and the record check pass, and two commits stand on the branch of L.</done>
</task>

</tasks>

<rule_owners>
Who owns each rule that this plan touches:

- The modes of a quick run or a quick batch: `quickRunModes` in `src/init.cts` of the target.
- Default and allowed values of the key: `config-schema-defaults.cts` and `config.cts` of the target.
- Publication, contract and rules in an upstream project: ADR-0030. The steps: the skill `upstream-contribution`. The
  target: the skill `contribute-to-gsd-core`.
- Form of a record: ADR-0013. Texts for readers: the skill `writing-for-readers`. Triage of findings on texts: ADR-0044.

The review questions of ADR-0029, section Confirmation, for each artifact:

| Artifact | One purpose | Written only here | Links to owners, no ring | Name |
| --- | --- | --- | --- | --- |
| `quickRunModes` | Decides the modes of a run | Yes; the fold of `--full` moves into it, and the workflows read its result | Uses the existing config reader | Says what it returns |
| `quickModeFlags` | Turns modes into section facts | Yes | Uses nothing | Says what it returns |
| `--skip-validate`, `workflow.quick_validate` | One opt-out, one switch | Yes; the pages state the effect and link to the key | From the pages to the key | The pair that the issue proposed |
| The carve-out of row 48 | Names the lines of this change | Yes | None | Carries the issue number, like its neighbours |
| `contribute-to-gsd-core` | What work in gsd-core needs | The additions cite the section or the review that owns them | To the target only | Unchanged |
| UP-0036 | One upstream case | Yes; the work plan cites it | To the target only | Unchanged |
| Unit UG7 of the work plan | The state of one unit | The contract and the draft stay in UP-0036 | To UP-0036 | Unchanged |
</rule_owners>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| project file `.planning/config.json` to the CLI | a value that a person or an agent wrote decides whether checks run |
| the argument text of a slash command to the shell | free text from the user reaches the bash lines of the workflows |
| this machine to GitHub | commits, records and texts could leave before the author approves them |
| local cache to committed records | private paths could enter a public file |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-ise-01 | Tampering | `gsd-core/workflows/quick.md`, `quick-batch.md` | high | mitigate | `SKIP_VALIDATE_PARAM` is set to a fixed literal by a match and never to text of the user; the resume id stays in double quotes; the tests run both init fences in bash |
| T-ise-02 | Elevation of privilege | `quickRunModes` | medium | mitigate | The opt-out removes only what the key adds, so an explicit `--validate` or `--full` cannot be switched off; test rows for both |
| T-ise-03 | Tampering | `workflow.quick_validate` with a value that is not a boolean | medium | mitigate | `config-set` refuses it, and init reads only a real `true`; a control row pins the string `"true"` |
| T-ise-04 | Repudiation | the row 48 guard | medium | mitigate | Exact lines per file and a positive control of its own; nothing else is exempt |
| T-ise-05 | Information disclosure | push, pull request or comment before the approval | high | mitigate | No write to GitHub in any task; the ground rules forbid it, and the publication plan in UP-0036 waits for the author |
| T-ise-06 | Information disclosure | UP-0036 | low | mitigate | The blocks hold no local path of the cache |
| T-ise-07 | Tampering | the patches at another base | medium | mitigate | They are applied at 98f9f4cf6 only and moved by a rebase; expected file lists and test counts stop a silent misapplication |
| T-ise-SC | Tampering | npm installs | high | mitigate | No new package; `npm ci` in the container installs the committed lock file, and no `package.json` or lock file changes |
</threat_model>

<verification>
- The verify commands of the three tasks pass, those of Task 3 on the last commit of L.
- In U, `git log --format=%s origin/next..HEAD` prints the documentation, the code and the test commit, and
  `git diff --name-only origin/next...HEAD` lists the 37 files of the change and nothing else.
- `git ls-remote origin 'refs/heads/enhance/7297*'` in U prints nothing: the branch exists only locally.
- `git diff --name-only 19dff58a` in L lists the files of `files_modified` of L and the directory of this quick task.
- The SUMMARY holds: the hash of `next`, the three commits of U, the counts of the RED and the GREEN run, the sums of
  the suite, the places in UP-0036 that wait for the reviews, and every sentence that differs from the blocks of this
  plan with the reason.
</verification>

<success_criteria>
- A person who sets `workflow.quick_validate` to `true` gets a validated quick task without a flag, can skip it for one
  run, and finds both in the documentation and in the help.
- The orchestrating session can start the reviews from UP-0036 alone, and after the approval it only has to push, open
  the pull request and write its number into the changeset.
- An agent that starts the next change for gsd-core meets the refreshed skill.
</success_criteria>

<blocks>
The exact patches, texts and scripts of the tasks, to be extracted with `block NAME`. Each names the step that uses it.

**tests.patch** (Task 1, step 2)

<!-- block:tests.patch -->
`````diff
diff --git a/tests/cli-surface-orchestration-gate-locks.test.cjs b/tests/cli-surface-orchestration-gate-locks.test.cjs
--- a/tests/cli-surface-orchestration-gate-locks.test.cjs
+++ b/tests/cli-surface-orchestration-gate-locks.test.cjs
@@ -120 +120,2 @@ suite('#6089 rows 6, 16, 41: quick-batch keeps its own refusals', [
-const parsed = (jobs, validate, research) => ({ jobs, validate, research, resume: null });
+const parsed = (jobs, validate, research, skipValidate = false) =>
+  ({ jobs, validate, skip_validate: skipValidate, research, resume: null });
@@ -125,0 +127 @@ suite('#6089 rows 9, 10, 13, 14: quick-batch parse-args', [
+  parseArgs('--skip-validate', ['--text', '--jobs 2 --skip-validate'], parsed(2, false, false, true)),
diff --git a/tests/config.test.cjs b/tests/config.test.cjs
--- a/tests/config.test.cjs
+++ b/tests/config.test.cjs
@@ -3011,0 +3012,21 @@ describe('#5231: git.commit_timeout_ms config key', () => {
+describe('#7297: workflow.quick_validate config key', () => {
+  test('a project without the key: config-get returns false', (t) => {
+    const tmpDir = createTempProject('gsd-7297-default-');
+    t.after(() => cleanup(tmpDir));
+    const result = runGsdTools(['config-get', 'workflow.quick_validate'], tmpDir, homeSandboxEnv(tmpDir));
+    assert.ok(result.success, result.error);
+    assert.strictEqual(result.output.trim(), 'false');
+  });
+
+  test('config-set accepts a boolean and refuses any other value', (t) => {
+    const tmpDir = createTempProject('gsd-7297-set-');
+    t.after(() => cleanup(tmpDir));
+    const set = (value) => runGsdTools(['config-set', 'workflow.quick_validate', value], tmpDir, homeSandboxEnv(tmpDir));
+    const get = () => runGsdTools(['config-get', 'workflow.quick_validate'], tmpDir, homeSandboxEnv(tmpDir)).output.trim();
+    assert.ok(set('true').success);
+    assert.strictEqual(get(), 'true');
+    for (const value of ['yes', '1', 'TRUE']) assert.ok(!set(value).success, `config-set must refuse ${value}`);
+    assert.strictEqual(get(), 'true', 'a refused value leaves the stored one');
+  });
+});
+
diff --git a/tests/gsd-quick-batch-quick-regression.test.cjs b/tests/gsd-quick-batch-quick-regression.test.cjs
--- a/tests/gsd-quick-batch-quick-regression.test.cjs
+++ b/tests/gsd-quick-batch-quick-regression.test.cjs
@@ -225,0 +226,32 @@ function isReadFirstReportSweepLine(file, sign, body) {
+// #7297: `workflow.quick_validate` validates every new quick task and quick batch by default, and
+// `--skip-validate` turns that off for one run. Both commands take the pair from one rule
+// (`quickRunModes`, src/init.cts), so a branch that adds it edits ordinary quick beside quick-batch.
+// That is a change to the contract the two commands share, not #3676 quick-batch phase work. Carved
+// out exactly: the added and removed lines below, and three lines that only gain a token (counted
+// when the diff pairs the line with its token-free twin, the #4772 pairing rule). Any OTHER line,
+// and the same line in another file, still trips row 48.
+const QUICK_VALIDATE_ADDED_7297 = {
+  'commands/gsd/quick.md': new Set([
+    '**`--skip-validate` flag:** Leaves out, for one task, the validation that `workflow.quick_validate: true` in `.planning/config.json` adds to every new quick task. An explicit `--validate` or `--full` wins, and a resume uses its own flags only.',
+  ]),
+  'gsd-core/workflows/quick.md': new Set([
+    '- `--skip-validate` flag → not part of the description; a new task then runs without the validation that `workflow.quick_validate` adds (#7297)',
+    'Banners by active modes (Step 2 displays the matching one, once `modes` is known):',
+    '`modes` holds the modes of this run: its flags, plus `validate` when `workflow.quick_validate` adds it (#7297). Set `$DISCUSS_MODE`, `$RESEARCH_MODE` and `$VALIDATE_MODE` from it, normalize `$FULL_MODE` as in Step 1, then display the matching banner of Step 1.',
+  ]),
+};
+const QUICK_VALIDATE_REMOVED_7297 = {
+  'gsd-core/workflows/quick.md': new Set(['Display banner based on active flags:']),
+};
+const QUICK_VALIDATE_TOKENS_7297 = {
+  'commands/gsd/quick.md': [' [--skip-validate]'],
+  'gsd-core/workflows/quick.md': [' $SKIP_VALIDATE_PARAM', ', `modes`'],
+};
+function isQuickValidateDefaultLine(file, sign, body, addedBodies, removedBodies) {
+  const exact = (sign === '+' ? QUICK_VALIDATE_ADDED_7297 : QUICK_VALIDATE_REMOVED_7297)[file];
+  if (exact?.has(body)) return true;
+  return (QUICK_VALIDATE_TOKENS_7297[file] ?? []).some((token) => (sign === '+'
+    ? body.includes(token) && removedBodies.has(body.replace(token, ''))
+    : [...addedBodies].some((added) => added.includes(token) && added.replace(token, '') === body)));
+}
+
@@ -261,0 +294 @@ function editsBeyondSharedDirective(base, file, cwd) {
+    if (isQuickValidateDefaultLine(file, line[0], body, addedBodies, removedBodies)) return false;
@@ -518,0 +552,19 @@ describe('quick-batch: /gsd:quick command + workflow stay byte-identical (row 48
+  test('positive control: the #7297 carve-out exempts only its own lines, per file', () => {
+    const workflow = 'gsd-core/workflows/quick.md';
+    const banner = 'Banners by active modes (Step 2 displays the matching one, once `modes` is known):';
+    const init = 'INIT=$(gsd_run query init.quick $FULL_PARAM)';
+    const initSkip = 'INIT=$(gsd_run query init.quick $FULL_PARAM $SKIP_VALIDATE_PARAM)';
+    const none = new Set();
+    assert.equal(isQuickValidateDefaultLine(workflow, '+', banner, none, none), true);
+    assert.equal(isQuickValidateDefaultLine(workflow, '-', 'Display banner based on active flags:', none, none), true);
+    // The token counts on both sides of the diff, and only beside its token-free twin.
+    assert.equal(isQuickValidateDefaultLine(workflow, '+', initSkip, none, new Set([init])), true);
+    assert.equal(isQuickValidateDefaultLine(workflow, '-', init, new Set([initSkip]), none), true);
+    assert.equal(isQuickValidateDefaultLine(workflow, '+', initSkip, none, new Set(['INIT=other'])), false);
+    assert.equal(isQuickValidateDefaultLine(workflow, '-', init, new Set(['INIT=other']), none), false);
+    // Removing an added line, the same line in the other file and ordinary quick prose stay violations.
+    assert.equal(isQuickValidateDefaultLine(workflow, '-', banner, none, none), false);
+    assert.equal(isQuickValidateDefaultLine('commands/gsd/quick.md', '+', banner, none, none), false);
+    assert.equal(isQuickValidateDefaultLine(workflow, '+', 'Skip the plan checker.', none, none), false);
+  });
+
diff --git a/tests/quick-batch-dispatch.test.cjs b/tests/quick-batch-dispatch.test.cjs
--- a/tests/quick-batch-dispatch.test.cjs
+++ b/tests/quick-batch-dispatch.test.cjs
@@ -42 +42 @@ describe('quick-batch-dispatch: parseQuickBatchArgs', () => {
-    assert.deepEqual(result.value, { jobs: 'auto', validate: false, research: false, resume: null });
+    assert.deepEqual(result.value, { jobs: 'auto', validate: false, skip_validate: false, research: false, resume: null });
diff --git a/tests/section-manifest-init-facts.test.cjs b/tests/section-manifest-init-facts.test.cjs
--- a/tests/section-manifest-init-facts.test.cjs
+++ b/tests/section-manifest-init-facts.test.cjs
@@ -36,0 +37,2 @@ const { splitLines } = require('../gsd-core/bin/lib/text-lines.cjs');
+const { span } = require('./helpers/doc-bash-span.cjs');
+const { skipUnless } = require('./helpers/bash-probe.cjs');
@@ -539,0 +542,127 @@ describe('complete-milestone supplies the workstream fact; the PROJECT.md review
+
+// ─── #7297: workflow.quick_validate and --skip-validate ─────────────────────
+
+describe('#7297: workflow.quick_validate starts new quick tasks and quick batches validated', () => {
+  const ON = { workflow: { quick_validate: true } };
+  const MODE_SECTIONS = {
+    quick: { discuss: ['discussion-phase'], research: ['research-phase'], validate: ['plan-checker-loop', 'quick-verification'] },
+    'quick-batch': { research: ['research-phase'], validate: ['verification-wave'] },
+  };
+  let tmpDir;
+
+  beforeEach(() => {
+    tmpDir = createTempProject('section-manifest-7297-');
+  });
+
+  afterEach(() => {
+    cleanup(tmpDir);
+  });
+
+  /** `init <verb> <args>` with `config` gates exactly the sections of the `expected` modes; returns init's output. */
+  function assertSections(verb, args, config, expected) {
+    writeConfig(tmpDir, config);
+    const output = runInitJson(['init', verb, ...args], tmpDir);
+    for (const [mode, ids] of Object.entries(MODE_SECTIONS[verb])) {
+      for (const id of ids) assert.equal(output.section_manifest.included.includes(id), expected.includes(mode), `${verb}: ${id}`);
+    }
+    return output;
+  }
+
+  /** The same, and init reports the `expected` modes in `modes`. */
+  function assertModes(verb, args, config, expected) {
+    assert.deepEqual(assertSections(verb, args, config, expected).modes, expected, verb);
+  }
+
+  const rows = [
+    ['key alone', ['quick', 'quick-batch'], [], ON, ['validate']],
+    ['key and --research', ['quick', 'quick-batch'], ['--research'], ON, ['research', 'validate']],
+    ['key and --discuss --research', ['quick'], ['--discuss', '--research'], ON, ['discuss', 'research', 'validate']],
+    ['key and --skip-validate', ['quick', 'quick-batch'], ['--skip-validate'], ON, []],
+    ['key and --skip-validate --research', ['quick', 'quick-batch'], ['--skip-validate', '--research'], ON, ['research']],
+    ['key and --skip-validate --validate', ['quick', 'quick-batch'], ['--skip-validate', '--validate'], ON, ['validate']],
+    ['key and --skip-validate --full', ['quick'], ['--skip-validate', '--full'], ON, ['discuss', 'research', 'validate']],
+    ['no key and --skip-validate', ['quick', 'quick-batch'], ['--skip-validate'], {}, []],
+  ];
+  // Rows that pass without the change too: a project that does not set the key to `true` keeps today's sections.
+  const controls = [
+    ['no key', ['quick', 'quick-batch'], [], {}, []],
+    ['no key and --validate', ['quick', 'quick-batch'], ['--validate'], {}, ['validate']],
+    ['no key and --full', ['quick'], ['--full'], {}, ['discuss', 'research', 'validate']],
+    ['key false', ['quick', 'quick-batch'], [], { workflow: { quick_validate: false } }, []],
+    ['key "true", a string', ['quick', 'quick-batch'], [], { workflow: { quick_validate: 'true' } }, []],
+  ];
+  for (const [table, check, label] of [[rows, assertModes, ''], [controls, assertSections, ' (control)']]) {
+    for (const [name, verbs, args, config, expected] of table) {
+      for (const verb of verbs) {
+        const text = verb === 'quick' ? ['fix', 'the', 'login'] : [];
+        test(`init ${verb}, ${name}: ${JSON.stringify(expected)}${label}`, () => {
+          check(verb, [...text, ...args], config, expected);
+        });
+      }
+    }
+  }
+
+  test('--skip-validate is no part of the description', () => {
+    const output = runInitJson(['init', 'quick', 'fix', '--skip-validate', 'the', 'login'], tmpDir);
+    assert.equal(output.description, 'fix the login');
+  });
+
+  test('a resume takes its own flags only, for both commands', () => {
+    fs.mkdirSync(path.join(tmpDir, '.planning', 'quick', '260101-abc-fix-login'), { recursive: true });
+    for (const [verb, name] of [['quick', 'fix-login'], ['quick-batch', '260101-abc']]) {
+      assertModes(verb, ['--resume', name], ON, []);
+      assertModes(verb, ['--resume', name, '--validate'], ON, ['validate']);
+    }
+  });
+
+  test('a workstream inherits the key of the project and can turn it off', () => {
+    const seed = (ws, config) => {
+      const dir = path.join(tmpDir, '.planning', 'workstreams', ws);
+      fs.mkdirSync(dir, { recursive: true });
+      if (config) fs.writeFileSync(path.join(dir, 'config.json'), JSON.stringify(config));
+    };
+    seed('inherits', null);
+    seed('off', { workflow: { quick_validate: false } });
+    for (const verb of ['quick', 'quick-batch']) {
+      assertModes(verb, ['--ws=inherits'], ON, ['validate']);
+      assertModes(verb, ['--ws=off'], ON, []);
+    }
+  });
+
+  describe('the workflows hand --skip-validate and a resume to init', { skip: skipUnless('bash', 'node') }, () => {
+    /** Run the init lines of `workflow` with the real CLI and the key on; return init's `modes`. */
+    function runInitFence(workflow, from, vars) {
+      writeConfig(tmpDir, ON);
+      const script = [
+        'gsd_run() { node "$GSD_TEST_TOOLS" "$@"; }',
+        ...span(workflow, from, 'INIT=$(gsd_run query init.'),
+        'case "$INIT" in @file:*) INIT=$(cat "${INIT#@file:}");; esac',
+        'printf "%s" "$INIT"',
+      ].join('\n');
+      const r = runHook('-c', [script], {
+        interpreter: 'bash',
+        cwd: tmpDir,
+        env: { ...process.env, GSD_WORKSTREAM: '', ...vars, GSD_TEST_TOOLS: GSD_TOOLS },
+      });
+      assert.equal(r.outcome, OUTCOME.EXITED, r.summary);
+      assert.equal(r.exitCode, 0, r.stderr);
+      return JSON.parse(r.stdout).modes;
+    }
+
+    test('quick.md', () => {
+      const modes = (args) => runInitFence('gsd-core/workflows/quick.md', 'DISCUSS_PARAM=""', { GSD_ARGS: args, DESCRIPTION: 'fix the login' });
+      fs.mkdirSync(path.join(tmpDir, '.planning', 'quick', '260101-abc-fix-login'), { recursive: true });
+      assert.deepEqual(modes('fix the login'), ['validate']);
+      assert.deepEqual(modes('--skip-validate fix the login'), []);
+      assert.deepEqual(modes('resume fix-login'), []);
+    });
+
+    test('quick-batch.md', () => {
+      const modes = (vars) => runInitFence('gsd-core/workflows/quick-batch.md', 'VALIDATE_PARAM=""',
+        { GSD_ARGS: '', VALIDATE_MODE: 'false', SKIP_VALIDATE: 'false', RESEARCH_MODE: 'false', RESUME_BATCH_ID: '', ...vars });
+      assert.deepEqual(modes({}), ['validate']);
+      assert.deepEqual(modes({ SKIP_VALIDATE: 'true' }), []);
+      assert.deepEqual(modes({ RESUME_BATCH_ID: '260101-abc' }), []);
+    });
+  });
+});
`````
<!-- /block:tests.patch -->

**commit-tests** (Task 1, step 3)

<!-- block:commit-tests -->
`````text
test(#7297): a project setting starts quick tasks and quick batches validated

Co-Authored-By: Claude Opus 5.6 <noreply@anthropic.com>
`````
<!-- /block:commit-tests -->

**code.patch** (Task 1, step 4)

<!-- block:code.patch -->
`````diff
diff --git a/commands/gsd/quick-batch.md b/commands/gsd/quick-batch.md
--- a/commands/gsd/quick-batch.md
+++ b/commands/gsd/quick-batch.md
@@ -4 +4 @@ description: Batch several `/gsd:quick`-shaped tasks together — planned, dispa
-argument-hint: "[--file <path>] [--jobs auto|N] [--validate] [--research] [--resume <batch-id>] [task list]"
+argument-hint: "[--file <path>] [--jobs auto|N] [--validate] [--skip-validate] [--research] [--resume <batch-id>] [task list]"
@@ -38,0 +39,5 @@ iterations) and post-merge verification.
+**`--skip-validate` flag:** leaves out, for this batch, the validation that
+`workflow.quick_validate: true` in `.planning/config.json` adds to every new
+batch. An explicit `--validate` wins, and a resumed batch uses its own flags
+only.
+
diff --git a/commands/gsd/quick.md b/commands/gsd/quick.md
--- a/commands/gsd/quick.md
+++ b/commands/gsd/quick.md
@@ -4 +4 @@ description: Execute a quick task with GSD guarantees (atomic commits, state tra
-argument-hint: "[list | status <slug> | resume <slug> | --full] [--validate] [--discuss] [--research] [task description]"
+argument-hint: "[list | status <slug> | resume <slug> | --full] [--validate] [--skip-validate] [--discuss] [--research] [task description]"
@@ -36,0 +37,2 @@ Quick mode is the same system with a shorter path:
+**`--skip-validate` flag:** Leaves out, for one task, the validation that `workflow.quick_validate: true` in `.planning/config.json` adds to every new quick task. An explicit `--validate` or `--full` wins, and a resume uses its own flags only.
+
diff --git a/gsd-core/bin/shared/config-schema.manifest.json b/gsd-core/bin/shared/config-schema.manifest.json
--- a/gsd-core/bin/shared/config-schema.manifest.json
+++ b/gsd-core/bin/shared/config-schema.manifest.json
@@ -43,0 +44 @@
+    "workflow.quick_validate",
diff --git a/gsd-core/workflows/quick-batch.md b/gsd-core/workflows/quick-batch.md
--- a/gsd-core/workflows/quick-batch.md
+++ b/gsd-core/workflows/quick-batch.md
@@ -56 +56 @@ if [[ "$QB_PARSE_JSON" == @file:* ]]; then QB_PARSE_JSON=$(cat "${QB_PARSE_JSON#
-Parse `$QB_PARSE_JSON` for `jobs` (`"auto"` or an integer), `validate` (bool), `research` (bool), `resume` (batch id or null). Store as `$JOBS`, `$VALIDATE_MODE`, `$RESEARCH_MODE`, `$RESUME_BATCH_ID`.
+Parse `$QB_PARSE_JSON` for `jobs` (`"auto"` or an integer), `validate` (bool), `skip_validate` (bool), `research` (bool), `resume` (batch id or null). Store as `$JOBS`, `$VALIDATE_MODE`, `$SKIP_VALIDATE`, `$RESEARCH_MODE`, `$RESUME_BATCH_ID` (empty for null).
@@ -58 +58 @@ Parse `$QB_PARSE_JSON` for `jobs` (`"auto"` or an integer), `validate` (bool), `
-Extract the raw task-list text / `--file <path>` from the `<arguments>` block (everything that is not `--jobs <v>`, `--validate`, `--research`, `--resume <id>`, or `--file <path>`'s own flag pair).
+Extract the raw task-list text / `--file <path>` from the `<arguments>` block (everything that is not `--jobs <v>`, `--validate`, `--skip-validate`, `--research`, `--resume <id>`, or `--file <path>`'s own flag pair).
@@ -66,0 +67 @@ RESEARCH_PARAM=""; if [ "$RESEARCH_MODE" = true ]; then RESEARCH_PARAM="--resear
+SKIP_VALIDATE_PARAM=""; if [ "$SKIP_VALIDATE" = true ]; then SKIP_VALIDATE_PARAM="--skip-validate"; fi
@@ -68 +69 @@ GSD_WS=$(echo " $GSD_ARGS" | sed -nE 's/.* --ws +["'\'']?([A-Za-z0-9][A-Za-z0-9.
-INIT=$(gsd_run query init.quick-batch ${GSD_WS:+--ws=${GSD_WS##* }} $VALIDATE_PARAM $RESEARCH_PARAM)
+INIT=$(gsd_run query init.quick-batch ${GSD_WS:+--ws=${GSD_WS##* }} ${RESUME_BATCH_ID:+--resume} ${RESUME_BATCH_ID:+"$RESUME_BATCH_ID"} $VALIDATE_PARAM $RESEARCH_PARAM $SKIP_VALIDATE_PARAM)
@@ -77 +78,3 @@ AGENT_SKILLS_RESEARCHER=$(gsd_run query agent-skills gsd-phase-researcher ${GSD_
-Parse `$INIT` for: `planner_model`, `executor_model`, `checker_model`, `verifier_model`, `researcher_model`, `commit_docs`, `quick_dir`, `quick_batches_dir`, `roadmap_exists`, `planning_exists`.
+Parse `$INIT` for: `planner_model`, `executor_model`, `checker_model`, `verifier_model`, `researcher_model`, `commit_docs`, `quick_dir`, `quick_batches_dir`, `roadmap_exists`, `planning_exists`, `modes`.
+
+`modes` holds the modes of this run: its flags, plus `validate` when `workflow.quick_validate` adds it (#7297). Set `$VALIDATE_MODE` and `$RESEARCH_MODE` from it (`true` when it holds the mode, else `false`); every later step reads these two, not the flags.
diff --git a/gsd-core/workflows/quick.md b/gsd-core/workflows/quick.md
--- a/gsd-core/workflows/quick.md
+++ b/gsd-core/workflows/quick.md
@@ -36,0 +37 @@ Parse `$ARGUMENTS` for:
+- `--skip-validate` flag → not part of the description; a new task then runs without the validation that `workflow.quick_validate` adds (#7297)
@@ -64 +65 @@ If still empty, re-prompt: "Please provide a task description."
-Display banner based on active flags:
+Banners by active modes (Step 2 displays the matching one, once `modes` is known):
@@ -127,0 +129 @@ FULL_PARAM=""; if [[ "$GSD_ARGS" =~ (^|[[:space:]])--full([[:space:]]|$) ]]; the
+SKIP_VALIDATE_PARAM=""; if [[ "$GSD_ARGS" =~ (^|[[:space:]])--skip-validate([[:space:]]|$) ]]; then SKIP_VALIDATE_PARAM="--skip-validate"; fi
@@ -130 +132 @@ RESUME_SLUG=""; if [[ "$GSD_ARGS" =~ ^resume[[:space:]]+([^[:space:]]*) ]]; then
-INIT=$(gsd_run query init.quick ${GSD_WS:+--ws=${GSD_WS##* }} ${RESUME_SLUG:+--resume} "${RESUME_SLUG:-$DESCRIPTION}" $DISCUSS_PARAM $RESEARCH_PARAM $VALIDATE_PARAM $FULL_PARAM)
+INIT=$(gsd_run query init.quick ${GSD_WS:+--ws=${GSD_WS##* }} ${RESUME_SLUG:+--resume} "${RESUME_SLUG:-$DESCRIPTION}" $DISCUSS_PARAM $RESEARCH_PARAM $VALIDATE_PARAM $FULL_PARAM $SKIP_VALIDATE_PARAM)
@@ -141 +143,3 @@ AGENT_SKILLS_RESEARCHER=$(gsd_run query agent-skills gsd-phase-researcher ${GSD_
-Parse JSON for: `planner_model`, `executor_model`, `checker_model`, `verifier_model`, `reviewer_model`, `researcher_model`, `commit_docs`, `branch_name`, `quick_id`, `slug`, `date`, `timestamp`, `quick_dir`, `task_dir`, `roadmap_exists`, `planning_exists`, `response_language`.
+Parse JSON for: `planner_model`, `executor_model`, `checker_model`, `verifier_model`, `reviewer_model`, `researcher_model`, `commit_docs`, `branch_name`, `quick_id`, `slug`, `date`, `timestamp`, `quick_dir`, `task_dir`, `roadmap_exists`, `planning_exists`, `response_language`, `modes`.
+
+`modes` holds the modes of this run: its flags, plus `validate` when `workflow.quick_validate` adds it (#7297). Set `$DISCUSS_MODE`, `$RESEARCH_MODE` and `$VALIDATE_MODE` from it, normalize `$FULL_MODE` as in Step 1, then display the matching banner of Step 1.
diff --git a/src/cli-surface.cts b/src/cli-surface.cts
--- a/src/cli-surface.cts
+++ b/src/cli-surface.cts
@@ -579 +579,8 @@ const DECLARED_VERBS: Record<string, VerbSpec> = {
-    booleanFlags: ['discuss', 'research', 'validate', 'full'],
+    booleanFlags: ['discuss', 'research', 'validate', 'full', 'skip-validate'],
+  },
+  'init.quick-batch': {
+    positionals: 2,
+    valueFlags: ['resume'],
+    singleFlags: ['resume'],
+    nonEmptyFlags: ['resume'],
+    booleanFlags: ['research', 'validate', 'skip-validate'],
@@ -581 +587,0 @@ const DECLARED_VERBS: Record<string, VerbSpec> = {
-  'init.quick-batch': { positionals: 2, booleanFlags: ['research', 'validate'] },
diff --git a/src/config-schema-defaults.cts b/src/config-schema-defaults.cts
--- a/src/config-schema-defaults.cts
+++ b/src/config-schema-defaults.cts
@@ -33,0 +34,2 @@ const SCHEMA_DEFAULTS: Record<string, unknown> = {
+  // #7297: quick tasks and quick batches start without validation unless a project turns it on.
+  'workflow.quick_validate': false,
diff --git a/src/config.cts b/src/config.cts
--- a/src/config.cts
+++ b/src/config.cts
@@ -1810,0 +1811,8 @@ function validateConfigValue(ctx: ProjectContext, kp: string, parsedValue: unkno
+  // Validation of quick tasks by default (#7297) — boolean only. Init honours only a real
+  // `true`, so any other stored value would be silently ignored.
+  if (kp === 'workflow.quick_validate') {
+    if (typeof parsedValue !== 'boolean') {
+      error(`Invalid workflow.quick_validate '${val}'. Must be a boolean (true or false).`);
+    }
+  }
+
diff --git a/src/init-command-router.cts b/src/init-command-router.cts
--- a/src/init-command-router.cts
+++ b/src/init-command-router.cts
@@ -171,0 +172 @@ function routeInitCommand({ init, args, raw, error, ctx }: RouteInitCommandOptio
+          'skip-validate': flags['skip-validate'],
@@ -178 +179,2 @@ function routeInitCommand({ init, args, raw, error, ctx }: RouteInitCommandOptio
-      // strip: `--research`/`--validate` are the only recognized flags
+      // strip: beside `--research`/`--validate` it takes `--skip-validate` and
+      // `--resume <id>`, which only says that the batch is not new (#7297)
@@ -183,0 +186 @@ function routeInitCommand({ init, args, raw, error, ctx }: RouteInitCommandOptio
+          resume: flags['resume'],
@@ -185,0 +189 @@ function routeInitCommand({ init, args, raw, error, ctx }: RouteInitCommandOptio
+          'skip-validate': flags['skip-validate'],
diff --git a/src/init.cts b/src/init.cts
--- a/src/init.cts
+++ b/src/init.cts
@@ -1722,0 +1723,25 @@ function cmdInitNewMilestone(ctx: ProjectContext, raw: boolean, options: Record<
+const QUICK_MODES = ['discuss', 'research', 'validate'] as const;
+
+/**
+ * The modes a quick run or quick batch uses, in `QUICK_MODES` order: its own flags, plus `validate`
+ * when the project sets `workflow.quick_validate` (#7297). The key decides only how a NEW run starts,
+ * so a resume keeps to its own flags, and `--skip-validate` removes only what the key adds.
+ *
+ * #2994: `--full` IMPLIES `--discuss`/`--research`/`--validate`. Both that and the key are resolved
+ * HERE, in fact computation, never in the `when=` grammar (mirrors `state:chunked-mode`): each marker
+ * still sees one `flag:--<mode>` atom and no OR.
+ */
+function quickRunModes(ctx: ProjectContext, options: Record<string, unknown>): string[] {
+  const validateByDefault = typeof options['resume'] !== 'string'
+    && options['skip-validate'] !== true
+    && readConfigJsonBoolean(ctx, ['workflow', 'quick_validate']);
+  return QUICK_MODES.filter((mode) => options['full'] === true
+    || options[mode] === true
+    || (mode === 'validate' && validateByDefault));
+}
+
+/** The section-manifest facts of `quickRunModes`: one truthy key per mode that runs. */
+function quickModeFlags(modes: string[]): Record<string, unknown> {
+  return Object.fromEntries(modes.map((mode) => [mode, true]));
+}
+
@@ -1794,13 +1819,2 @@ function cmdInitQuick(
-  // #2994: `--full` IMPLIES `--discuss`/`--research`/`--validate` — resolved to
-  // ONE set of facts HERE, in fact computation, never in the `when=` grammar
-  // itself (mirrors `state:chunked-mode`'s disjunction fold at
-  // `buildSectionManifestField`'s `chunkedMode` computation above). The three
-  // implied tokens are folded into the flags BEFORE `buildSectionManifestField`
-  // builds its `InvocationFacts.flags` Set, so `discussion-phase`/`research-phase`/
-  // `plan-checker-loop`/`quick-verification` (all gated on their own single
-  // `flag:--discuss`/`flag:--research`/`flag:--validate` atom) include correctly
-  // for a bare `/gsd:quick --full` invocation that never passed the individual
-  // tokens — the grammar still sees exactly one atom per marker, no OR.
-  const sectionManifestOptions: Record<string, unknown> = options['full']
-    ? { ...options, discuss: true, research: true, validate: true }
-    : options;
+  const modes = quickRunModes(ctx, options);
+  result['modes'] = modes;
@@ -1809 +1823 @@ function cmdInitQuick(
-  result['section_manifest'] = buildSectionManifestField(ctx, null, sectionManifestOptions, 'quick');
+  result['section_manifest'] = buildSectionManifestField(ctx, null, quickModeFlags(modes), 'quick');
@@ -1823,2 +1837,3 @@ function cmdInitQuick(
- * directory path, and the `section_manifest` field gating the optional
- * `--research`/`--validate` step fragments — the same `flag:--research`/
+ * directory path, the `modes` of the run (`quickRunModes`), and the
+ * `section_manifest` field gating the optional
+ * `--research`/`--validate` step fragments on them — the same `flag:--research`/
@@ -1858,0 +1874,3 @@ function cmdInitQuickBatch(
+  const modes = quickRunModes(ctx, options);
+  result['modes'] = modes;
+
@@ -1860 +1878 @@ function cmdInitQuickBatch(
-  result['section_manifest'] = buildSectionManifestField(ctx, null, options, 'quick-batch');
+  result['section_manifest'] = buildSectionManifestField(ctx, null, quickModeFlags(modes), 'quick-batch');
diff --git a/src/quick-batch-dispatch.cts b/src/quick-batch-dispatch.cts
--- a/src/quick-batch-dispatch.cts
+++ b/src/quick-batch-dispatch.cts
@@ -43,0 +44,2 @@ interface QuickBatchArgs {
+  /** `--skip-validate`: this run opts out of the project's `workflow.quick_validate` (#7297). */
+  skip_validate: boolean;
@@ -91,0 +94,2 @@ function parseQuickBatchArgs(args: string[]): Result<QuickBatchArgs> {
+  const skipValidate = args.includes('--skip-validate');
+  // eslint-disable-next-line local/named-args-spec-from-registry -- #6090: the argument text of the quick-batch command, not a gsd-tools verb's flags
@@ -105 +109 @@ function parseQuickBatchArgs(args: string[]): Result<QuickBatchArgs> {
-  return { ok: true, value: { jobs, validate, research, resume } };
+  return { ok: true, value: { jobs, validate, skip_validate: skipValidate, research, resume } };
`````
<!-- /block:code.patch -->

**commit-code** (Task 1, step 6)

<!-- block:commit-code -->
`````text
enhance(#7297): validate quick tasks by default with workflow.quick_validate

With the key on, every new quick task and every new quick batch runs with
--validate. --skip-validate turns that off for one run, and a resumed run
keeps its own flags. quickRunModes decides the modes, init returns them, and
both workflows read them from there.

Emitted-Drift-Ack-Growth: quick.md — passes --skip-validate to init and reads the modes of the run from its answer
Emitted-Drift-Ack-Growth: quick-batch.md — passes --skip-validate and --resume to init and reads the modes of the run from its answer
Co-Authored-By: Claude Opus 5.6 <noreply@anthropic.com>
`````
<!-- /block:commit-code -->

**docs.patch** (Task 2, step 1)

<!-- block:docs.patch -->
`````diff
diff --git a/.changeset/7297-quick-validate-default.md b/.changeset/7297-quick-validate-default.md
new file mode 100644
--- /dev/null
+++ b/.changeset/7297-quick-validate-default.md
@@ -0,0 +1,5 @@
+---
+type: Added
+pr: 0
+---
+**Quick tasks can be validated by default** — `workflow.quick_validate: true` in `.planning/config.json` runs every new `/gsd-quick` task and every new `/gsd-quick-batch` run as if `--validate` had been given. `--skip-validate` leaves that out for one run. The key is off by default and does not act on a resume. (#7297)
diff --git a/docs/CLI-TOOLS.md b/docs/CLI-TOOLS.md
--- a/docs/CLI-TOOLS.md
+++ b/docs/CLI-TOOLS.md
@@ -1952,2 +1952,2 @@ node gsd-tools.cjs init plan-phase <phase> --ws <name>
-| `init quick <description> [--discuss] [--research] [--validate] [--full]` | The context for a quick task. `--full` implies the other three. |
-| `init quick-batch [--research] [--validate]` | Model profiles, the quick and quick-batches directories and roadmap existence. It allocates no batch; `quick-batch create` does. |
+| `init quick <description> [--discuss] [--research] [--validate] [--full] [--skip-validate]` | The context for a quick task. `modes` holds the modes of the run: the flags (`--full` implies the other three), plus `validate` for a new task when `workflow.quick_validate` is `true`, unless `--skip-validate` is passed. |
+| `init quick-batch [--research] [--validate] [--skip-validate] [--resume <id>]` | Model profiles, the quick and quick-batches directories, roadmap existence and `modes`, as for `init quick`. `--resume` marks a resumed batch, which takes its flags alone. It allocates no batch; `quick-batch create` does. |
diff --git a/docs/COMMANDS.md b/docs/COMMANDS.md
--- a/docs/COMMANDS.md
+++ b/docs/COMMANDS.md
@@ -1080,0 +1081 @@ Execute ad-hoc task with GSD guarantees.
+| `--skip-validate` | Leave out, for this task, the validation that `workflow.quick_validate` adds |
@@ -1085,0 +1087,2 @@ Granular flags are composable: `--discuss --research --validate` is equivalent t
+With [`workflow.quick_validate: true`](CONFIGURATION.md#workflow-toggles) every new quick task runs as if `--validate` had been given. `--skip-validate` removes only that default: an explicit `--validate` or `--full` wins. `resume` uses its own flags only.
+
@@ -1114 +1117,2 @@ Batch several `/gsd-quick`-shaped tasks together — one coordinator plans, disp
-| `--validate` | Per-item plan-checker loop (max 2 iterations) + post-merge verification |
+| `--validate` | Per-item plan-checker loop (max 2 iterations) + post-merge verification. `workflow.quick_validate: true` turns it on for every new batch |
+| `--skip-validate` | Leave out, for this batch, the validation that `workflow.quick_validate` adds; an explicit `--validate` wins |
diff --git a/docs/CONFIGURATION.md b/docs/CONFIGURATION.md
--- a/docs/CONFIGURATION.md
+++ b/docs/CONFIGURATION.md
@@ -61,0 +62 @@ The block below is a reference sample with default values. It is not the file `/
+    "quick_validate": false,
@@ -494,0 +496 @@ All workflow toggles follow the **absent = enabled** pattern. If a key is missin
+| `workflow.quick_validate` | boolean | `false` | Validate quick tasks by default. When `true`, every new `/gsd-quick` task and every new `/gsd-quick-batch` run behaves as if `--validate` had been given: plan-checking before and verification after the execution. Other mode flags add to it, and `--skip-validate` leaves it out for one run. A resumed task or batch uses its own flags only |
diff --git a/docs/USER-GUIDE.md b/docs/USER-GUIDE.md
--- a/docs/USER-GUIDE.md
+++ b/docs/USER-GUIDE.md
@@ -102,0 +103 @@ For onboarding an existing codebase before starting a new milestone, run `/gsd-o
+| `--skip-validate` | `/gsd-quick` | Skip that validation for one task when `workflow.quick_validate` turns it on by default |
diff --git a/docs/features/quick-batch.md b/docs/features/quick-batch.md
--- a/docs/features/quick-batch.md
+++ b/docs/features/quick-batch.md
@@ -7 +7 @@ group: Planning Features
-**Command:** `/gsd-quick-batch [--file <path>] [--jobs auto|N] [--validate] [--research] [--resume <batch-id>]`
+**Command:** `/gsd-quick-batch [--file <path>] [--jobs auto|N] [--validate] [--skip-validate] [--research] [--resume <batch-id>]`
diff --git a/docs/features/quick-mode.md b/docs/features/quick-mode.md
--- a/docs/features/quick-mode.md
+++ b/docs/features/quick-mode.md
@@ -7 +7 @@ group: Planning Features
-**Command:** `/gsd-quick [--full] [--discuss] [--research]`
+**Command:** `/gsd-quick [--full] [--validate] [--skip-validate] [--discuss] [--research]`
@@ -20,0 +21 @@ group: Planning Features
+- REQ-QUICK-10: With `workflow.quick_validate: true`, System MUST run every new quick task and quick batch as if `--validate` had been given, unless `--skip-validate` is passed without an explicit `--validate` or `--full`
diff --git a/docs/how-to/batch-quick-tasks.md b/docs/how-to/batch-quick-tasks.md
--- a/docs/how-to/batch-quick-tasks.md
+++ b/docs/how-to/batch-quick-tasks.md
@@ -48 +48,2 @@ dispatched together.
-| `--validate` | Enables the per-item plan-checker loop (max 2 iterations, same cap as `/gsd-quick --validate`) and post-merge verification. |
+| `--validate` | Enables the per-item plan-checker loop (max 2 iterations, same cap as `/gsd-quick --validate`) and post-merge verification. `workflow.quick_validate: true` turns it on for every new batch. |
+| `--skip-validate` | Leaves out, for this batch, the validation that `workflow.quick_validate` adds. An explicit `--validate` wins. |
diff --git a/docs/how-to/handle-quick-and-fast-tasks.md b/docs/how-to/handle-quick-and-fast-tasks.md
--- a/docs/how-to/handle-quick-and-fast-tasks.md
+++ b/docs/how-to/handle-quick-and-fast-tasks.md
@@ -48,0 +49 @@ Add flags to bring in more of the quality pipeline when the task warrants it.
+| `--skip-validate` | Nothing: it leaves out the validation that `workflow.quick_validate` adds, for this task |
@@ -64,0 +66,12 @@ Flags compose freely:
+### Validate every quick task by default
+
+```bash
+gsd config-set workflow.quick_validate true
+```
+
+Every new `/gsd-quick` task and every new `/gsd-quick-batch` run then behaves as if you had typed `--validate`; other flags add to it. For a change that needs no checks, opt out for one run:
+
+```bash
+/gsd-quick --skip-validate "fix a typo in the footer"
+```
+
@@ -85,0 +99 @@ not resumed: start it again.
+`workflow.quick_validate` does not act on a resume, so pass the flag there.
@@ -118,2 +132,2 @@ After making the change, `/gsd-fast` commits atomically and, if a `Quick Tasks C
-| Plan-checking | No | Optional (`--validate`) |
-| Post-execution verification | No | Optional (`--validate`) |
+| Plan-checking | No | Optional (`--validate` or `workflow.quick_validate`) |
+| Post-execution verification | No | Optional (`--validate` or `workflow.quick_validate`) |
diff --git a/docs/reference/workflow-fragments.md b/docs/reference/workflow-fragments.md
--- a/docs/reference/workflow-fragments.md
+++ b/docs/reference/workflow-fragments.md
@@ -430,5 +430,7 @@ atom, mirroring `plan-phase.md`'s `research-only-*` pair), and
-`--full` flag IMPLIES `--discuss`/`--research`/`--validate` — folded into the
-facts inside `cmdInitQuick` (mirroring `state:chunked-mode`'s disjunction
-fold) before `buildSectionManifestField` builds its flags Set, so a bare
-`--full` invocation still includes the three flag-gated sections without the
-grammar ever seeing an OR.
+`--full` flag IMPLIES `--discuss`/`--research`/`--validate`, and
+`workflow.quick_validate: true` adds `--validate` to a new task (#7297) — both
+folded into the facts by `quickRunModes` in `src/init.cts` (mirroring
+`state:chunked-mode`'s disjunction fold) before `buildSectionManifestField`
+builds its flags Set, so a bare `--full` invocation still includes the three
+flag-gated sections without the grammar ever seeing an OR. `quick-batch.md`
+takes its modes from the same function.
diff --git a/gsd-core/references/planning-config.md b/gsd-core/references/planning-config.md
--- a/gsd-core/references/planning-config.md
+++ b/gsd-core/references/planning-config.md
@@ -320,0 +321 @@ Set via `workflow.*` namespace in config.json (e.g., `"workflow": { "research":
+| `workflow.quick_validate` | boolean | `false` | `true`, `false` | Run every new `/gsd:quick` task and `/gsd:quick-batch` run as if `--validate` had been given (#7297). `--skip-validate` leaves it out for one run; a resume uses its own flags only |
diff --git a/gsd-core/workflows/help/modes/full.compact.md b/gsd-core/workflows/help/modes/full.compact.md
--- a/gsd-core/workflows/help/modes/full.compact.md
+++ b/gsd-core/workflows/help/modes/full.compact.md
@@ -83 +83 @@ Usage: `/gsd:progress --do "fix the login button"`
-**`/gsd:quick [--full] [--validate] [--discuss] [--research]`** — Small ad-hoc tasks in `.planning/quick/` (updates STATE.md, not ROADMAP.md); spawns planner+executor only by default. `--full` = discuss+research+plan-check+verify; `--validate` = plan-check + post-execution verify; `--discuss`/`--research` add one step each; flags compose.
+**`/gsd:quick [--full] [--validate] [--skip-validate] [--discuss] [--research]`** — Small ad-hoc tasks in `.planning/quick/` (updates STATE.md, not ROADMAP.md); spawns planner+executor only by default. `--full` = discuss+research+plan-check+verify; `--validate` = plan-check + post-execution verify (`workflow.quick_validate: true` makes it the default, `--skip-validate` skips that for one run); `--discuss`/`--research` add one step each; flags compose.
@@ -90 +90 @@ Result: Creates `.planning/quick/NNN-slug/PLAN.md`, `.planning/quick/NNN-slug/NN
-**`/gsd:quick-batch [--file <path>] [--jobs auto|N] [--validate] [--research] [--resume <batch-id>] [task list]`** — Batches several quick-shaped tasks (inline or `--file`); one coordinator plans/dispatches/merges. `--jobs` caps concurrency, `--resume` dispatches only eligible items; `--discuss`/`--full` are rejected.
+**`/gsd:quick-batch [--file <path>] [--jobs auto|N] [--validate] [--skip-validate] [--research] [--resume <batch-id>] [task list]`** — Batches several quick-shaped tasks (inline or `--file`); one coordinator plans/dispatches/merges. `--jobs` caps concurrency, `--resume` dispatches only eligible items; `--discuss`/`--full` are rejected.
diff --git a/gsd-core/workflows/help/modes/full.md b/gsd-core/workflows/help/modes/full.md
--- a/gsd-core/workflows/help/modes/full.md
+++ b/gsd-core/workflows/help/modes/full.md
@@ -178 +178 @@ Usage: `/gsd:progress --do "I want to start a new milestone"`
-**`/gsd:quick [--full] [--validate] [--discuss] [--research]`**
+**`/gsd:quick [--full] [--validate] [--skip-validate] [--discuss] [--research]`**
@@ -188 +188,2 @@ Flags enable additional quality steps:
-- `--validate` — Plan-checking (max 2 iterations) and post-execution verification only
+- `--validate` — Plan-checking (max 2 iterations) and post-execution verification only; `workflow.quick_validate: true` turns it on for every new task and batch
+- `--skip-validate` — Leave out that default for one run
@@ -201 +202 @@ Result: Creates `.planning/quick/NNN-slug/PLAN.md`, `.planning/quick/NNN-slug/NN
-**`/gsd:quick-batch [--file <path>] [--jobs auto|N] [--validate] [--research] [--resume <batch-id>] [task list]`**
+**`/gsd:quick-batch [--file <path>] [--jobs auto|N] [--validate] [--skip-validate] [--research] [--resume <batch-id>] [task list]`**
@@ -204 +205 @@ Batch several `/gsd:quick`-shaped tasks together (inline list or `--file <path>`
-Flags: `--jobs auto|N` (cap concurrency at `min(tasks, N, capacity)`) · `--validate` (plan-checker + post-merge verification) · `--research` (per-item researcher) · `--resume <batch-id>` (dispatch only eligible items). `--discuss`/`--full` are rejected.
+Flags: `--jobs auto|N` (cap concurrency at `min(tasks, N, capacity)`) · `--validate` (plan-checker + post-merge verification) · `--skip-validate` (without the `workflow.quick_validate` default) · `--research` (per-item researcher) · `--resume <batch-id>` (dispatch only eligible items). `--discuss`/`--full` are rejected.
`````
<!-- /block:docs.patch -->

**commit-docs** (Task 2, step 2)

<!-- block:commit-docs -->
`````text
docs(#7297): document workflow.quick_validate and --skip-validate

Co-Authored-By: Claude Opus 5.6 <noreply@anthropic.com>
`````
<!-- /block:commit-docs -->

**skill-gate4** (Task 3, step 1)

<!-- block:skill-gate4 -->
`````markdown
Until then a review covers the conflict
   alone, and an approval that the pull request had is taken back: "A conflicting PR is never approved, so the verdict is
   request-changes and the earlier approval is withdrawn."
   ([open-gsd/gsd-core#7210](https://github.com/open-gsd/gsd-core/pull/7210#pullrequestreview-6506813128)). Many
   conflicts are in generated files only. Take either side of those and generate them again (section Checks, "Lint, for
   every change").
`````
<!-- /block:skill-gate4 -->

**skill-lint** (Task 3, step 1)

<!-- block:skill-lint -->
`````markdown
That command leaves out two generated files
([open-gsd/gsd-core#7284](https://github.com/open-gsd/gsd-core/pull/7284#pullrequestreview-6512227718)):

- `docs/CLI-SURFACE-MANIFEST.json`, which a changed verb or flag makes stale. Run `npm run build:lib` and
  `npm run gen:cli-surface-manifest` before `npm run regen:derived`, also after a rebase: the manifest is written from
  the compiled registry, and `regen:derived` writes `docs/reference/coverage-matrix.md` from the manifest.
- `tests/fixtures/compact-content-benchmark-baseline.json`, which `npm run lint:ci` does not check either:
  `node scripts/benchmark-compact-content.cjs --check`, and `--write` when it reports a drift.
`````
<!-- /block:skill-lint -->

**skill-growth** (Task 3, step 1)

<!-- block:skill-growth -->
`````markdown

The same gate fails when a workflow or agent file grows and no commit of the branch says why. `CONTRIBUTING.md`, section
"Editing shipped content", has the commit trailer for it. The test alone takes about a minute and a half, so run it
before the container:

```bash
npm run build:lib && GSD_EMITTED_BASE="$BASE" node --test tests/emitted-attribution.test.cjs
```
`````
<!-- /block:skill-growth -->

**commit-skill** (Task 3, step 5)

<!-- block:commit-skill -->
`````text
docs(skills): refresh the skill for gsd-core against the newest next

Co-Authored-By: Claude Opus 5.6 <noreply@anthropic.com>
`````
<!-- /block:commit-skill -->

**up0036-contract** (Task 3, step 2)

<!-- block:up0036-contract -->
`````markdown
The search ran again on 2026-12-26 before the code was written, with GET requests: `quick validate default`,
`"skip-validate"` and `7297` on `open-gsd/gsd-core`, issues and pull requests in every state. It found no other request
for the default and no pull request for #7297.

## Contract

The contract of the change for open-gsd/gsd-core#7297, prepared by the session on 2026-12-26. The author confirms it
together with the pull request; until then it is not confirmed. Core is the behaviour of `next` at
`<BASE>`.

- Promise: with `workflow.quick_validate: true` in `.planning/config.json`, every new `/gsd-quick` task and every new
  `/gsd-quick-batch` run has the modes and the workflow sections of a run with `--validate`. Other mode flags add to it.
- Differences from core:
  - `--skip-validate` removes the validation that the key adds, and nothing else. An explicit `--validate` or `--full`
    wins over it, and without the key it has no effect.
  - `init.quick` and `init.quick-batch` report the modes of the run as `modes`, and both workflows take their modes from
    there.
  - `init.quick-batch` accepts `--resume <id>`, which only says that the batch is not new.
- Boundary: everything else behaves as core. A project without the key sees no change, and a resumed task or batch uses
  its own flags only. The row `workflow.quick_validate` of `docs/CONFIGURATION.md` says so, with commit `<DOCS_COMMIT>`.
- Rejection: `config-set workflow.quick_validate` refuses every value except `true` and `false`, because init reads only
  the boolean `true`. A string that someone writes into the file by hand leaves the validation off.
- No change of the contract against the decision of 2026-12-22, and no open question to the maintainer.

## Local CodeRabbit review

Not run yet. The orchestrating session runs it after the review rounds, as `upstream-contribution` says.

`````
<!-- /block:up0036-contract -->

**up0036-next** (Task 3, step 2)

<!-- block:up0036-next -->
`````markdown
The pull request that implements the decision is prepared. The section "Pull request for open-gsd/gsd-core#7297 (prepared
on 2026-12-26)" holds it, with the overlap with the open pull requests and what is left before publication. The record
stays `reported` until a GSD release ships the setting; then its Removal criteria apply.
`````
<!-- /block:up0036-next -->

**up0036-pr** (Task 3, step 2)

<!-- block:up0036-pr -->
`````markdown
### Pull request for open-gsd/gsd-core#7297 (prepared on 2026-12-26)

The change stands on the branch `enhance/7297-quick-validate-default` of a local clone, on `next` at `<BASE>`. Nothing
is pushed.

| Commit           | Content                                                                                             |
| ---------------- | --------------------------------------------------------------------------------------------------- |
| `<TEST_COMMIT>`  | The tests, which fail without the change                                                            |
| `<CODE_COMMIT>`  | The key, the flag, the rule and both workflows, with the two trailers that explain why these grow   |
| `<DOCS_COMMIT>`  | The documentation, the help, `CONTEXT.md`, the changeset and the generated files                    |

The design in short:

- **One function owns the rule.** `quickRunModes` in `src/init.cts` turns the flags, the key, `--skip-validate` and
  `--resume` into the modes of a run. Both init commands build their sections from its result, so the rule is not
  written a second time in a workflow.
- **The workflows read the result.** Their first step still knows only the flags. After init they take their modes from
  `modes`, so the banner and the later steps agree with the sections.
- **The guard of ordinary `/gsd-quick` names the change.** Row 48 of `tests/gsd-quick-batch-quick-regression.test.cjs`
  rejects a branch that edits the files of `/gsd-quick` and `/gsd-quick-batch` together. This change has to do that, so
  the test lists the exact lines, as it does for earlier changes to both. Every other edit still fails it.

The overlap with the open pull requests, read on 2026-12-26:

- [#6653](https://github.com/open-gsd/gsd-core/pull/6653) at `e54d973575` stores the modes of a batch when the batch is
  created. A trial merge with `git merge-tree` conflicts in eight files: the code in `src/init.cts`,
  `src/init-command-router.cts`, `src/cli-surface.cts` and `gsd-core/workflows/quick-batch.md`, the texts
  `docs/CLI-TOOLS.md` and `gsd-core/workflows/help/modes/full.md`, and the generated `docs/CLI-SURFACE-MANIFEST.json`
  and `docs/reference/coverage-matrix.md`. The two fit together: a new batch stores what `quickRunModes` returns. When
  #6653 merges first, the rebase passes the result of `quickRunModes` to its stored modes, puts `$SKIP_VALIDATE_PARAM`
  into its init line, and changes the sentences that say that a resumed batch uses its own flags only.
- [#7070](https://github.com/open-gsd/gsd-core/pull/7070) at `ab1ec5f59c` changes other functions of `src/init.cts`. A
  trial merge conflicts only in the generated `docs/reference/coverage-matrix.md`, which `npm run regen:derived`
  writes again.

The checks on `<DOCS_COMMIT>`:

- The new tests: <NEW_TESTS>.
- `npm run lint:ci`: passed.
- The changeset lint and the documentation lint pass with a temporary number in the changeset. The committed file has
  `pr: 0`, which both refuse until the pull request has a number.
- The full suite in the `node:24` container with `GSD_EMITTED_BASE` at `<BASE>`: <SUITE>.

The reviews before publication, filled in by the orchestrating session:

- Review rounds of a fresh agent, code and text: not run yet.
- Codex second opinion: not run yet.
- Reader passes of the pull request body: not run yet.
- Local CodeRabbit review: section "Local CodeRabbit review".

The draft of the body, in the enhancement template of the target:

Title: enhance(#7297): validate quick tasks by default with workflow.quick_validate

````markdown
## Enhancement PR

---

## Linked Issue

Closes #7297

---

## What this enhancement improves

`/gsd-quick` and `/gsd-quick-batch`: a project can make `--validate` the default for its quick tasks.

## Before / After

**Before:** a quick task gets the plan checker and the verifier only when its own command line carries `--validate` or `--full`. When the flag is forgotten, the task runs without both.

**After:** a project sets one key in `.planning/config.json`, which is off by default:

```json
{ "workflow": { "quick_validate": true } }
```

| Command | Runs with |
|---|---|
| `/gsd-quick "fix the login"` | validation |
| `/gsd-quick --research "fix the login"` | research and validation |
| `/gsd-quick --skip-validate "fix a typo"` | neither |
| `/gsd-quick resume fix-the-login` | its own flags only, as today |

`/gsd-quick-batch` works the same way. `--skip-validate` removes only what the key adds, so an explicit `--validate` or `--full` wins. A project without the key sees no change.

## How it was implemented

`quickRunModes` in `src/init.cts` decides the modes of a run from its flags, the key, `--skip-validate` and `--resume`. `init.quick` and `init.quick-batch` build their sections from the result and return it as `modes`, and both workflows take their modes from there. `config-set` accepts only `true` and `false` for the key.

`tests/gsd-quick-batch-quick-regression.test.cjs` fails a branch that edits `/gsd-quick` together with `/gsd-quick-batch`. This change has to edit both, so the test now lists its exact lines; any other edit of `/gsd-quick` still fails it.

#6653 changes some of the same lines, because it stores the modes of a batch when the batch is created. The two fit together: a new batch would store the modes that `quickRunModes` returns. If #6653 merges first, I will rebase this one onto it.

## Testing

### How I verified the enhancement works

`tests/section-manifest-init-facts.test.cjs` runs both init commands through the CLI for the combinations of the key, the flags, a resume and a workstream, and runs the init lines of both workflow files in bash. `tests/config.test.cjs` covers the default of the key and the values that `config-set` refuses. The cases marked `(control)` pass on `next` as well, the other new ones fail there.

The full suite passes in a `node:24` container: <SUITE_SHORT>.

### Platforms tested

- [x] macOS (the test files above)
- [ ] Windows (including backslash path handling)
- [x] Linux
- [ ] N/A (not platform-specific)

### Runtimes tested

- [ ] Claude Code
- [ ] Antigravity
- [ ] OpenCode
- [ ] Other: ___
- [x] N/A (not runtime-specific)

---

## Scope confirmation

- [x] The implementation matches the scope approved in the linked issue — no additions or removals
- [ ] If scope changed during implementation, I updated the issue and got re-approval before continuing (it did not change)

---

## Documentation

- [x] Updated the relevant file(s) under `docs/` to reflect this change
- [x] All `docs/` content added in this PR is written in English

## Checklist

- [x] Issue linked above with `Closes #NNN`
- [x] Linked issue has the `approved-enhancement` label
- [x] Changes are scoped to the approved enhancement — nothing extra included
- [x] All existing tests pass (`npm test`)
- [x] New or updated tests cover the enhanced behavior
- [x] `.changeset/` fragment added
- [x] No unnecessary dependencies added

## Breaking changes

None

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
````

What is left, in this order:

1. The reviews above, with their fixes.
2. Right before the texts go to the author, the orchestrating session repeats the search for prior reports and for
   competing open and draft pull requests, as `upstream-contribution` asks, and records it in "Prior reports". It repeats
   the two trial merges and fetches `next` again. When `next` has moved, it rebases and repeats the checks on the new
   last commit.
3. The author decides on the diff, the contract, the title and the body.
4. After the approval: push the branch to the fork, open the pull request against `next` with the title and the body
   above, write its number into the changeset in a commit of its own, push that commit, and read the pull request back.
`````
<!-- /block:up0036-pr -->

**note-ug7** (Task 3, step 3)

<!-- block:note-ug7 -->
`````markdown
**UG7. Quick: Send the pull request for open-gsd/gsd-core#7297, a boolean default for --validate** — prepared on
2026-12-26: quick task 261226-ise made the change on a branch of the local clone, and UP-0036 holds its contract and the
draft of the pull request. The reviews, the author's approval and the push come next
`````
<!-- /block:note-ug7 -->

**commit-records** (Task 3, step 5)

<!-- block:commit-records -->
`````text
docs(upstream): record the prepared pull request for the quick validate default

Co-Authored-By: Claude Opus 5.6 <noreply@anthropic.com>
`````
<!-- /block:commit-records -->
</blocks>

<output>
Create `.planning/quick/261226-ise-add-a-project-default-for-the-validation/261226-ise-SUMMARY.md` when done, with the
evidence that `<verification>` lists. Do not commit it.
</output>
