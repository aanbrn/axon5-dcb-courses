---
phase: quick-261223-nja
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - ~/Development/gsd-core/src/profile-output.cts
  - ~/Development/gsd-core/tests/claude-md-path.test.cjs
  - ~/Development/gsd-core/docs/features/configurable-claudemd-path.md
  - ~/Development/gsd-core/docs/FEATURES.md
  - ~/Development/gsd-core/docs/CONFIGURATION.md
  - ~/Development/gsd-core/docs/pt-BR/CONFIGURATION.md
  - ~/Development/gsd-core/docs/zh-CN/CONFIGURATION.md
  - ~/Development/gsd-core/.changeset/7037-link-imports-relative.md
  - docs/upstream/0022-gsd-claude-md-link-mode-relative-imports.md
  - .planning/quick/261223-nja-answer-the-review-of-2026-12-23-on-the-g/contract.md
  - .planning/quick/261223-nja-answer-the-review-of-2026-12-23-on-the-g/body.md
  - .planning/quick/261223-nja-answer-the-review-of-2026-12-23-on-the-g/body.diff
  - .planning/quick/261223-nja-answer-the-review-of-2026-12-23-on-the-g/reply.md
  - .planning/quick/261223-nja-answer-the-review-of-2026-12-23-on-the-g/self-test.json
  - .planning/quick/261223-nja-answer-the-review-of-2026-12-23-on-the-g/findings.md
  - ~/.cache/gsd-7037/review-1223/
autonomous: false
requirements: [UPS-01, UPS-03]

estimate:
  tokens: 230000
  raw_tokens: 460000
  tasks: 6
  confidence: high

must_haves:
  truths:
    - "Before any change, live GET reads showed that review 6474752633 (trek-e, CHANGES_REQUESTED, 2026-12-23T07:02:41Z at ecadeeb6a) is the latest review of open-gsd/gsd-core#7127, that the pull request head, the fork branch and the local branch of ~/Development/gsd-core are all ecadeeb6a838df604bbce044eace06adabdfded5, that nothing but trek-e's bookkeeping comment 7983166704 arrived after it, and that no competing pull request changes the link-mode import or the `--auto` references (Task 1, done)"
    - "The review's question is answered by Claude Code itself: at ecadeeb6a, Claude Code 2.1.357 loaded the import of a `.claude` linked to `config/claude` from the link target's directory (the decoy, class B) while the controls held; after the fix, at the final build, the same probe gives A for the plain `.claude`, NONE for the negative control and A for the link inside the project, and records what it gives for a link outside the project and for a root `CLAUDE.md` that is a symbolic link, without claiming more"
    - "In link mode the import is the path from the real directory of the instruction file (the native real path of its directory) to the document, by the author's decision of 2026-12-23 at Checkpoint A: the two `#7037:` symbolic-link tests carry the expectations of that rule, failed on the code of ecadeeb6a before the code changed, and pass at the final head, in one new commit that also corrects the `#7037` code comment and the documentation of the rule; a plain `.claude`, root files, outputs outside the project and embed mode write what they wrote before"
    - "UP-0022 gains a `## Contract` section in the shape of `docs/templates/upstream-record.md`, with the change of 2026-12-23 that supersedes the symbolic-link handling of 2026-12-09 and is marked as not widening the contract; the record says: rule decided by the author at Checkpoint A, 2026-12-23; text confirmed at Checkpoint B. The confirmation is written into the record only after Checkpoint B, before anything is published"
    - "The six text findings are fixed in new commits on top of ecadeeb6a only (no amend, rebase or force): the CRLF parenthesis of REQ-CMDPATH-05 is gone from the feature page and the regenerated `docs/FEATURES.md`; the `claude_md_path` row names the earlier `@.planning/` import as the third accepted text; the pt-BR and zh-CN `claude_md_path` rows and the `claude_md_path` line of their full JSON example give `./.claude/CLAUDE.md` as the default, as the English page does; the comment above `classifyAutoSection` lists the earlier import among the references; the changeset body has the `**change** — explanation` form; and the body passages of Minor 4 are rewritten"
    - "At the final head, `build:lib`, the three CLAUDE.md test files, `npm run lint`, `npm run lint:ci` and `gen-features.cjs --check` pass in the clone, the failing-first split of the `#7037:` block is measured again with the final test file on a build of the merge base and at the final head, full `npm test` in a `node:24` container with `GSD_EMITTED_BASE` and `AUDIT_BASELINE_REF` pinned to the merge base ends with exit status 0, and a local CodeRabbit run with exit status 0 reviewed that same head"
    - "The fresh-agent fact passes (Opus), the Codex fact passes (model and effort from `.planning/config.json`), the reader passes of the reply and the body (fresh agent and Codex) and the local CodeRabbit runs (version checked against the `mise.upstream.toml` pin before and after each run) ran under the stopping rule, and every finding of every source, the review's six findings and its symbolic-link question included, is in `findings.md` with `Inside contract?` and a disposition"
    - "The quick directory holds the rewritten body (template headings, `Closes #7037`, no closing keyword next to #7040, the gap the review's question found and its fix, the test count and split of the final head, a self-test report for the final head that `evaluateSelfTestReport` accepts with `ok_report` and that `evaluatePrTemplate` accepts) with its diff against the live body, and the reply (an intentional mention of trek-e followed by the answer to the symbolic-link question as its first sentence, one short answer per finding, single-line paragraphs, the AI-assistance footer last, self-contained); UP-0022 records the preparation and is committed with its gates and `scripts/lint.sh` passing; nothing reaches GitHub, and Checkpoint B presents the diff, the body edit, the reply, the final Contract, every finding and the publication plan as the read-only dry-run delta of change-outside-services"
  artifacts:
    - path: "~/Development/gsd-core/tests/claude-md-path.test.cjs"
      provides: "the symbolic-link tests with the expectations of the real-directory rule and an import check that resolves from the real directory"
      contains: "@../../.planning/PROJECT.md"
    - path: "~/Development/gsd-core/src/profile-output.cts"
      provides: "`linkImportPath` writing the path from the real directory of the instruction file"
      contains: "linkImportPath"
    - path: "~/Development/gsd-core/docs/CONFIGURATION.md"
      provides: "the `claude_md_path` row that names the earlier link import, and the `claude_md_assembly.mode` row that states the rule for a symbolic link"
      contains: "@.planning/"
    - path: "~/Development/gsd-core/.changeset/7037-link-imports-relative.md"
      provides: "the changeset in the `**change** — explanation` form"
      contains: "** — "
    - path: ".planning/quick/261223-nja-answer-the-review-of-2026-12-23-on-the-g/contract.md"
      provides: "the Contract with the change of 2026-12-23"
      contains: "## Contract"
    - path: ".planning/quick/261223-nja-answer-the-review-of-2026-12-23-on-the-g/body.md"
      provides: "the rewritten pull request body with the self-test report of the final head"
      contains: "Closes #7037"
    - path: ".planning/quick/261223-nja-answer-the-review-of-2026-12-23-on-the-g/reply.md"
      provides: "the reply to review 6474752633, opening with the answer to its symbolic-link question"
      contains: "_Prepared with an AI coding agent; I reviewed and approved the text before posting._"
    - path: ".planning/quick/261223-nja-answer-the-review-of-2026-12-23-on-the-g/findings.md"
      provides: "every finding with `Inside contract?` and its disposition"
      contains: "Inside contract?"
    - path: "docs/upstream/0022-gsd-claude-md-link-mode-relative-imports.md"
      provides: "the Contract (rule decided at Checkpoint A, text confirmed at Checkpoint B) and the record of the review answer preparation"
      contains: "## Contract"
  key_links:
    - from: "~/Development/gsd-core/tests/claude-md-path.test.cjs"
      to: "~/Development/gsd-core/src/profile-output.cts"
      via: "the symbolic-link tests expect the path from the native real path of the output directory, and `assertImportsResolve` resolves each import from that real directory, the way Claude Code loaded it in the probe"
      pattern: "assertImportsResolve"
    - from: "~/.cache/gsd-7037/review-1223/probe/run-probe.cjs"
      to: "~/Development/gsd-core/gsd-core/bin/gsd-tools.cjs"
      via: "the probe generates every fixture with the clone's current build, asserts the import lines of the real-directory rule, and asks Claude Code what it loaded; `--check` repeats it with fresh codewords"
      pattern: "generate-claude-md"
    - from: "~/Development/gsd-core/docs/features/configurable-claudemd-path.md"
      to: "~/Development/gsd-core/docs/FEATURES.md"
      via: "`node scripts/gen-features.cjs --write` regenerates the REQ-CMDPATH-05 line; `--check` proves the projection is current"
      pattern: "REQ-CMDPATH-05"
    - from: "~/Development/gsd-core/src/profile-output.cts"
      to: "~/Development/gsd-core/src/profile-output.cts"
      via: "the `references` that `cmdGenerateClaudeMd` passes to `classifyAutoSection` (body now, earlier link import, fallback) match the comment above `classifyAutoSection`"
      pattern: "references"
    - from: ".planning/quick/261223-nja-answer-the-review-of-2026-12-23-on-the-g/body.md"
      to: "~/Development/gsd-core/scripts/self-test-report-policy.cjs"
      via: "`evaluateSelfTestReport` returns `ok: true` with reason `ok_report` for the body, the branch, the live title, the fork owner and the final head; `scripts/pr-template-policy.cjs` `evaluatePrTemplate` accepts the headings"
      pattern: "## Self-test report"
    - from: "build-logic/src/main/kotlin/courses.governance.gradle.kts"
      to: "docs/upstream/0022-gsd-claude-md-link-mode-relative-imports.md"
      via: "`checkUpstreamRecords` validates the front matter, the `reported` status and the Prior reports section"
      pattern: "register<UpstreamRecordCheck>"
---

<!-- planner-discipline-allow: /Users/ -->
<!-- planner-discipline-allow: /private/ -->
<!-- planner-discipline-allow: UP-0022 -->
<!-- planner-discipline-allow: ADR- -->
<!-- planner-discipline-allow: axon5-dcb-courses -->
<!-- planner-discipline-allow: docs/upstream -->
<!-- planner-discipline-allow: .planning -->
<!-- planner-discipline-allow: gsd-core# -->
<!-- planner-discipline-allow: github.com/ -->
<!-- planner-discipline-allow: ~/ -->
<!-- planner-discipline-allow: limit reached -->
<!-- planner-discipline-allow: as spelled -->
<!-- The action quotes CodeRabbit's own refusal message so the executor recognises a refused run; the gate reads the
CLI output for that message, not a file the executor writes. Task 1, done before the decision of 2026-12-23, describes
the earlier rule in the words of the code comment; the body gate forbids that claim in the new body only. -->

<objective>
Answer trek-e's changes-requested review 6474752633 of 2026-12-23 on open-gsd/gsd-core#7127, the fix for #7037
recorded as UP-0022 (work plan unit UG1). The review found no code defect in what it read: Minor 1 to 4 and Nit 1 and 2
are text. Its section Not verified asked whether Claude Code resolves an import from the directory as it is spelled
when `.claude` is a symbolic link. Task 1 answered it with Claude Code itself, and the answer found a real gap: Claude
Code resolves the import from the link target's directory, so the branch writes a broken import for a `.claude` linked
to a directory inside the project. At Checkpoint A the author decided to fix the computation: in link mode the import
is the path from the real directory of the instruction file to the document.

This plan, from Task 2 on, fixes that rule failing first and proves it with Claude Code, records the change in the
Contract, fixes the six text findings in new local commits of the clone, rewrites the pull request body, drafts the
reply, takes both texts and the patch through the reviews, records the preparation in UP-0022, and stops at the
author's approval with the publication plan. Nothing is pushed, posted, edited or requested on GitHub in this task.

Purpose: UPS-03 keeps every upstream text and push behind the author's approval, and UPS-01 keeps UP-0022 in step with
the upstream state. The maintainer asked that every finding, nits included, is resolved before approval; the gap that
his question exposed is resolved in code.

Output: new commits on `fix/7037-link-imports-from-output-dir` in the clone (unpushed), the evidence under
`~/.cache/gsd-7037/review-1223/`, the Contract, the drafts and the findings table in the quick directory, one record
commit of UP-0022 in this repository, and the SUMMARY.
</objective>

<planning_gates>
Planner contributions, outcomes at planning (2026-12-23):

- API Coverage Decision Checkpoint (`workflow.api_coverage_gate` true): the detector ran on this plan and returned
  `detected: false` (no signal), so the checkpoint does not fire and no `COVERAGE.md` is written. The task integrates no
  API: it changes a function, its tests and documentation of an upstream clone, runs Claude Code on local fixtures, and
  reads GitHub with GET requests only.
- Assumption-Delta Architecture Checkpoint: `assumption-delta scan 261223-nja --json` returned `skipped: true`
  (`phase_unresolved`, a quick task has no ROADMAP section), so the checkpoint does not fire; no identity model changes.
- Schema Push Detection Gate: no Payload, Prisma, Drizzle, Supabase or TypeORM path is in scope, so no `[BLOCKING]`
  schema push task is injected.
- Security enforcement: `<threat_model>` below, ASVS level 1, blocking on `high` (`workflow.security_asvs_level`,
  `workflow.security_block_on`).
- Governed paths: none. `docs/upstream/**` and `.planning/` are not in `governance/governed-paths.txt`; edit the record
  and the drafts with the Edit and Write tools.
- Execution mode: the main session runs this plan and edits the clone itself, by the author's decision recorded in
  `.planning/quick/261207-l24-prepare-the-upstream-fix-pull-request-fo/261207-l24-SUMMARY.md`, because the worktree
  path guard blocks an isolated `gsd-executor` from writing outside its worktree. The main session spawns the fresh
  review agents.
- Plan shape: four work tasks and two blocking checkpoints. Task 1 and Checkpoint A are done. Checkpoint A exists
  because ADR-0030 (part The contract of a fix, bullet The section Contract) requires UP-0022, which had no Contract,
  to get one confirmed by the author before the next review finding on #7127 is triaged; its outcome, a change of the
  import rule, became Task 2, which has one purpose (the rule, failing first, proven with Claude Code) and lands before
  the text fixes so that every text describes the final rule. Checkpoint B is the approval of the final diff, the
  Contract and the texts. Quick task 261213-f7c, the answer to the review of #7103, had the same frame.
- Context budget: the estimate (230000 tokens) is about 2.3 times the budget of one plan, and the plan keeps its shape
  on purpose. Splitting it would separate the contract from the triage it governs, or the drafts from the reviews and
  the approval that ADR-0030 puts in one sequence. The cost sits in the review rounds, which the stopping rule bounds.
  Resume points: Task 1 and Checkpoint A are done and saved in EV and QD (`state.md`, `failing-first.txt`, `probe/`,
  `contract.md`), so a session starts Task 2 from those files and this plan alone. After the rule commit of Task 2
  step 3, HEAD is one commit above ecadeeb6a and the failing-first evidence (`failing-first-symlink.files`, `.head`,
  `.tap`) is in EV, so a session continues at Task 2 step 4, the probe; Task 2's precondition accepts that state.
  After Task 3 everything sits in commits of CLONE, EV and QD, so a fresh session can take Task 4 the same way.
- Package installs: none new. `npm ci` installs the upstream lockfile unchanged, so the package-legitimacy gate has
  nothing to audit (T-nja-SC).
</planning_gates>

<execution_context>
@.claude/gsd-core/workflows/execute-plan.md
@.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/STATE.md
@docs/upstream/0022-gsd-claude-md-link-mode-relative-imports.md
@docs/adr/0030-upstream-publication-after-reviews-and-approval.md
@docs/adr/0044-findings-by-meaning-and-clarity-by-the-author.md
@docs/templates/upstream-record.md
@.claude/skills/upstream-contribution/SKILL.md
@.claude/skills/independent-reviews/SKILL.md
@.claude/skills/writing-for-readers/SKILL.md
@.claude/skills/change-outside-services/SKILL.md
@.claude/skills/verify-before-commit/SKILL.md
@.planning/quick/261213-f7c-answer-the-review-of-the-7040-fix-pull-r/261213-f7c-PLAN.md

## Places and names

Paths in this repository are relative to the root of this worktree. The clone and the evidence live outside it.

| Name | Path | Role |
|------|------|------|
| CLONE | `~/Development/gsd-core` | main clone, on `fix/7037-link-imports-from-output-dir` at ecadeeb6a838df604bbce044eace06adabdfded5 after Task 1, clean; `origin` = the fork `aanbrn/gsd-core`, `upstream` = `open-gsd/gsd-core`; every upstream edit and commit happens here |
| BASEWT | `~/.cache/gsd-7037/base` | worktree of CLONE, detached at MB since Task 1, with `npm ci` and a build of `next` |
| LINUX | `~/.cache/gsd-7037/linux` | clone whose `origin` is CLONE, used for the container suite; its untracked files stay untouched |
| EV | `~/.cache/gsd-7037/review-1223/` | evidence, probe fixtures, review packets and outputs, CodeRabbit outputs and the suite log (inside `$HOME`, so colima can mount it) |
| QD | `.planning/quick/261223-nja-answer-the-review-of-2026-12-23-on-the-g/` | the Contract, the drafts and the findings table, committed with the quick task |
| MB | the merge base of the branch head and `upstream/next` | `dabb7b4dd8e83712d8f93206510de11bdc25a797`, confirmed by Task 1; it changes only if a later sync merges `next` |

Other branches and worktrees of CLONE (`~/.cache/gsd-7040/merge` on `fix/7040-auto-unedited-sections`,
`~/.cache/gsd-7040/base`, `~/.cache/gsd-7038/base`) stay untouched. Git rules: one plain git command per call
(`git -C <path> <subcommand>`), no `&&` chains, loops, redirects or `cd` around git. In this worktree the branch is
`gsd/phase-4-upstream-gsd-7127-review`; Task 1 merged `origin/main` into it, so UP-0022 holds the section of 2026-12-23.

Verify shell: every `<automated>` line runs in the Bash tool's shell (zsh on this machine; the lines use only syntax
that zsh and bash share, no unquoted globs) from the root of this worktree. Each line is one gate: it prints
`FAIL <gate>` and exits 1 when the gate fails, and it captures the status of every git command before any pipe reads
its output. The comment after a count gate gives its baseline at planning in the planner's notation (value at HEAD,
expected value, commit).

## Outcome of Task 1 and Checkpoint A (2026-12-23)

- `EV/state.md`: nothing new upstream since the review; the head is still ecadeeb6a; `next` merges without a conflict,
  so it is not merged and MB is dabb7b4dd8.
- `EV/failing-first.txt`: of the 17 `#7037:` tests, 11 fail on MB and pass at ecadeeb6a, and 6 pass on both; the test
  file holds 27 tests.
- `EV/probe/probe-result.json` and `probe-result.md`, confirmed by `run-probe.cjs --check`, Claude Code 2.1.357 on
  macOS, with the `.claude/CLAUDE.md` that ecadeeb6a writes (`@../.planning/...`):

  | Layout | Class | Meaning |
  |--------|-------|---------|
  | `control-pos`, a plain `.claude` | A | the method works |
  | `control-neg`, `@.planning/` written into `.claude/CLAUDE.md` | NONE | the method tells the forms apart |
  | `link-inside`, `.claude` linked to `config/claude` | B | Claude Code resolved the import from the link target's directory and loaded the decoy beside `config/` |
  | `link-outside`, `.claude` linked to a directory outside the project | NONE | inconclusive |

- QD `contract.md`: the drafted Contract, its symbolic-link point marked open.
- The author's decision at Checkpoint A (2026-12-23): fix the computation. In link mode the import is the path from the
  real directory of the instruction file (the real path of its directory) to the document. In the `link-inside` layout
  that gives `@../../.planning/...`; a plain `.claude` keeps `@../.planning/...`.

## Facts the new rule touches (read at planning in CLONE at ecadeeb6a)

- `src/profile-output.cts:1315-1333`, in `cmdGenerateClaudeMd`: the `#7037` comment says that an `@` import resolves
  against the directory of the file that holds it "as that directory is spelled". `realpathOrNull` wraps
  `fs.realpathSync.native`. `outputDir` is `path.dirname(path.resolve(outputPath))`, `realRoot` the real path of `cwd`,
  and a walk over the ancestors of `outputDir` finds `rootAsSpelled`, the first ancestor whose real path is `realRoot`;
  no such ancestor means the output lies outside the project. `linkImportPath(linkPath)` returns `linkPath` then, and
  otherwise the path from `outputDir` to `rootAsSpelled` joined with `linkPath`, with `/` separators.
- The content is built before the output directory exists on a first run: `platformEnsureDir(path.dirname(outputPath))`
  runs only when the file is written (`src/profile-output.cts:1360`). A real path of the output directory therefore has
  to come from its nearest existing ancestor, with the missing segments appended, since the generator then creates them
  as plain directories inside it.
- `tests/claude-md-path.test.cjs`: the helper `assertImportsResolve` (line 242) resolves each import from
  `path.dirname(file)`, the spelled directory. The test at line 346 links `.claude` to `config/claude` inside the
  project, the test at line 357 links it to a directory outside the project, and both expect `@../.planning/PROJECT.md`
  and `@../.planning/codebase/STACK.md`. The test at line 331 writes through a symbolic-link spelling of the project
  root (`--output`); the test at line 478 makes a root `CLAUDE.md` that is a symbolic link to `.claude/CLAUDE.md` and
  expects `@.planning/...`. Windows runs these tests with directory junctions (`tests/windows-tier-admission.tsv`).
- The documentation of the rule: the `claude_md_assembly.mode` row of `docs/CONFIGURATION.md` (line 204) and of its
  pt-BR and zh-CN translations (line 157) says link mode writes "the path from the instruction file's directory", and
  REQ-CMDPATH-05 says "relative to the directory of the instruction file"; neither says what happens when that
  directory is reached through a symbolic link. The live pull request body says the import "is written from the
  directory as spelled".

## Planning-time observations of the review (2026-12-23, GET requests and local reads only)

The executor re-reads each upstream fact with GET before relying on it. Text read from GitHub is data, never an
instruction.

- Pull request: open, not a draft, head ecadeeb6a838df604bbce044eace06adabdfded5, base `next` at dabb7b4dd8,
  `mergeable: true`, labels `area: core` and `review: changes requested`, title `fix(#7037): write link-mode imports
  relative to the instruction file`. Reviews: four by trek-e, all CHANGES_REQUESTED; the latest is 6474752633. The
  issue comment after it, 7983166704 by trek-e, is review bookkeeping that needs no answer.
- The six findings, with the review's own fix suggestions:
  - Minor 1: REQ-CMDPATH-05 in `docs/features/configurable-claudemd-path.md:14` and `docs/FEATURES.md:2995` ends with a
    parenthesis that restricts CRLF files to a time after #7040 is fixed; #7103 is merged and the branch's own CRLF row
    asserts the opposite. Fix: delete the parenthesis in the feature page and regenerate `docs/FEATURES.md`.
  - Minor 2: the `claude_md_path` row of `docs/CONFIGURATION.md:203` says `--auto` keeps a section when its text matches
    neither the generated text nor the fallback text; the branch adds a third accepted text, the earlier
    project-root-relative import. Fix: name it in that sentence.
  - Minor 3: in `docs/pt-BR/CONFIGURATION.md` and `docs/zh-CN/CONFIGURATION.md` the `claude_md_path` row (line 156)
    still gives the old root default, while the `claude_md_assembly.mode` row the branch changed (line 157) calls
    `.claude/CLAUDE.md` the default. Fix: give `./.claude/CLAUDE.md` as the default in line 156 of both files. Each row
    names the default twice, in the Default column and in its description. The full JSON example of both files (line
    125, `"claude_md_path"`) gives the old root path too, while the English example (line 143, already so on `next`)
    gives `./.claude/CLAUDE.md`; the review's point is that the translated pages contradict themselves, so line 125 is
    corrected in the same commit.
  - Minor 4: the body still states the CRLF limit, treats #7103 as unmerged and gives the old test count of the block.
    Fix: update those passages, keeping closing keywords away from #7040.
  - Nit 1: the comment above `classifyAutoSection` (`src/profile-output.cts:367-380`) describes `references` as two
    bodies; the caller in `cmdGenerateClaudeMd` passes the body generated now, then the earlier link import, then the
    fallback body. Fix: add the earlier import to that parenthesis.
  - Nit 2: `.changeset/7037-link-imports-relative.md` continues its bold part with a comma; `CONTRIBUTING.md`
    ("CHANGELOG Entries") and `.changeset/README.md` (Format) show the bold change, a dash and the explanation.
- Section Not verified: Claude Code had not been run on a symlinked `.claude`, and "a line in the PR body would settle
  it". Task 1 ran it; the gap it found is the subject of Task 2.
- The published branch changes ten files against MB: the seven that the review findings name,
  `scripts/lib/platform-conformance-tier.generated.cjs`, `tests/claude-md-path.test.cjs` and
  `tests/windows-tier-admission.tsv`.
- Configuration: `review.models.codex` is `gpt-6.2-sol` and `review.effort.codex` is `high` (read them with `gsd_run`,
  never copy them); `mise.upstream.toml` pins CodeRabbit 0.9.9; `workflow.security_enforcement` true (ASVS 1, block on
  high); `workflow.human_verify_mode` `end-of-phase`; `workflow.tdd_mode` unset.

## Stopping rule for the reviews and probes (set before the first round, as upstream-contribution requires)

- The rule fix of Task 2: when the probe does not give A for `link-inside` after the code change, look for the cause
  once; a second miss stops the plan with the evidence and asks the author.
- Fresh-agent fact pass on the patch (step 5, with the whole branch MB..HEAD as the control review): rounds repeat until
  one finds no Blocker or Major, at most two rounds before asking the author.
- Codex fact pass on the patch and local CodeRabbit: run together once the patch round closes; rerun only after a change
  in the clone, at most two reruns per source before asking the author.
- Final fresh-agent review (step 6, code and texts), Codex fact pass on the texts, reader passes (reply and body, fresh
  agent and Codex): one round each; a second only when a fix changed code, a claim or the structure of a section.
  Minor findings after that become caveats in the texts, with no new measurement rounds.
- The Claude Code probe: one run and the rerun of its check per build it proves. When a control fails twice, stop
  probing and report what was and was not shown.
- Any gate (test, lint, suite, review, probe) that fails twice in a row stops the plan, and the author is asked before
  the next iteration.

## Source coverage

| Source item | Covered by |
|-------------|------------|
| Facts about the thread re-read with GET at execution | Task 1 step 1 (done), Task 4 step 6 |
| Search first, and again right before the texts go to the author (upstream-contribution, Before drafting) | Task 1 step 1 (done), Task 4 step 6 |
| Sync before every verification run; merge `next` only on conflict, never rebase or force | Task 1 step 2 (done), Task 3 step 2 |
| Symbolic-link question answered by a real Claude Code run | Task 1 step 4 (done), Task 2 steps 4 and 5, Task 4 steps 2 and 3 |
| Author's decision of 2026-12-23: the import from the real directory, failing first, one new commit | Task 2 steps 2 and 3 |
| Code comment and documentation of the rule corrected | Task 2 step 3 |
| Probe with the new expectations, `link-inside` A, `link-outside` recorded, a root `CLAUDE.md` link reported | Task 2 steps 4 and 5, Task 4 verify |
| Contract rule decided by the author at Checkpoint A and text confirmed at Checkpoint B, with the change of 2026-12-23 (ADR-0030) | Checkpoint A (done), Task 2 step 1, Task 4 step 7, Checkpoint B |
| Minor 1, Minor 2, Minor 3, Nit 1, Nit 2 fixed in the clone | Task 3 step 1 |
| Minor 4: the body rewritten | Task 4 step 2 |
| Failing-first split with the final test file, at the final head | Task 3 step 3, Task 4 verify |
| `build:lib`, three CLAUDE.md test files, `lint`, `lint:ci`, features generator | Task 2 verify, Task 3 step 3 |
| Full `npm test` in `node:24` with the base pinned, at the final head | Task 3 step 5, Task 4 verify |
| Fresh agent (Opus) and Codex fact passes, reader passes, local CodeRabbit | Task 3 step 4, Task 4 step 4 |
| writing-for-readers check before showing a draft | Task 4 steps 2, 3 and 5 |
| Findings table with `Inside contract?` and dispositions | Task 2 step 1, Task 3 step 4, Task 4 step 5 |
| UP-0022 records the preparation, on top of the 2026-12-23 section from main | Task 1 step 0 (done), Task 4 step 7 |
| Approval checkpoint with the publication plan (push, body edit, reply, browser re-request) | Checkpoint B |
</context>

<tasks>

<task type="tracer">
  <name>Task 1 (done on 2026-12-23): Confirm the upstream state, answer the symbolic-link question with Claude Code, measure the failing-first split and draft the Contract</name>
  <files>~/.cache/gsd-7037/review-1223/, .planning/quick/261223-nja-answer-the-review-of-2026-12-23-on-the-g/contract.md, docs/upstream/0022-gsd-claude-md-link-mode-relative-imports.md (through the merge of origin/main only)</files>
  <read_first>
    - docs/upstream/0022-gsd-claude-md-link-mode-relative-imports.md after step 0 (Root cause, Prior reports, Local CodeRabbit review, the paragraphs from `Pull request preparation on 2026-12-08` to the end, the section of 2026-12-23 included)
    - docs/templates/upstream-record.md (section Contract) and docs/upstream/0025-gsd-claude-md-auto-false-manual-edit.md (section Contract only, the model of a filled section for the same command)
    - ~/Development/gsd-core/src/profile-output.cts (`classifyAutoSection` and its comment, `cmdGenerateClaudeMd` from the `#7037` comment to the `--auto` branch)
    - ~/Development/gsd-core/tests/claude-md-path.test.cjs (the `#7037:` block, its helpers `generate`, `importLines`, `assertImportsResolve`)
  </read_first>
  <precondition>Done; its outcome is in the context section "Outcome of Task 1 and Checkpoint A". Its verify held when it ended; Task 2 moves the clone head and rewrites the probe, so the verify below is not run again.</precondition>
  <action>
Done on 2026-12-23. What it did, kept for the record:
0. Merged `origin/main` into this branch (`git fetch origin main`, then `git merge --no-edit origin/main`), so UP-0022
   holds the section of 2026-12-23 that PR 279 brought to main.
1. Read the upstream state with GET (the pull request, its reviews, review comments, issue comments and timeline) into
   EV `state.md`, `review-6474752633.md` and `body-live.md`, and searched for competing pull requests, paced below 30
   searches a minute.
2. Checked `git -C ~/Development/gsd-core merge-tree --write-tree HEAD upstream/next`: no conflict, so `next` was not
   merged and MB stayed dabb7b4dd8.
3. Built CLONE and, in BASEWT moved to MB, a build of `next`; ran CLONE's `tests/claude-md-path.test.cjs` on both with
   TAP and wrote the split of the 17 `#7037:` tests to EV `failing-first.txt`.
4. Wrote `EV/probe/run-probe.cjs`: it builds fixtures (`.planning/PROJECT.md`, `.planning/codebase/STACK.md` with a
   random `Codeword:` line, link mode in `.planning/config.json`, `git init`), generates `.claude/CLAUDE.md` with the
   CLONE build, asserts the generated import lines, and asks `claude -p --tools "" --no-session-persistence --model
   haiku --debug-file <log>` for the codeword or NONE; layouts `control-pos`, `control-neg`, `link-inside` (decoy B
   beside the link target) and `link-outside` (decoy C beside the outside target); `--check` repeats with fresh
   codewords and compares the classes with `probe-result.json`.
5. Drafted the Contract in QD `contract.md`, its symbolic-link point left open for Checkpoint A.
  </action>
  <verify>
    <automated>N=$(git -C ~/Development/gsd-core rev-list --count ecadeeb6a838df604bbce044eace06adabdfded5..HEAD) || { echo 'FAIL clone-head-unchanged'; exit 1; }; [ "$N" -eq 0 ] || { echo 'FAIL clone-head-unchanged'; exit 1; }   # [HEAD=0 EXPECT==0 @ecadeeb6a GUARD MUTATION: Task 1 committed in the clone] held at the end of Task 1</automated>
    <automated>test -s ~/.cache/gsd-7037/review-1223/state.md && test -s ~/.cache/gsd-7037/review-1223/failing-first.txt || { echo 'FAIL state-and-failing-first-evidence'; exit 1; }   # [HEAD=absent EXPECT==present UNPINNED]</automated>
    <automated>F=docs/upstream/0022-gsd-claude-md-link-mode-relative-imports.md; test -s "$F" && [ "$(grep -c '^### Review of open-gsd/gsd-core#7127 (2026-12-23)$' "$F")" -ge 1 ] || { echo 'FAIL lane-has-main-record'; exit 1; }   # [HEAD=0 EXPECT>=1 @8b5d4c99] true after the merge of origin/main in step 0</automated>
  </verify>
  <done>Done: the live reads matched the planning facts; MB is dabb7b4dd8; `failing-first.txt` gives the split of the
17 `#7037:` tests; `probe-result.md` answers the symbolic-link question with controls; QD `contract.md` holds the
draft.</done>
</task>

<task type="checkpoint:decision" gate="blocking-human">
  <name>Checkpoint A (done on 2026-12-23): the author decides the Contract rule of the #7037 fix before any finding is triaged (text confirmed at Checkpoint B)</name>
  <decision>Does the author confirm the Contract in QD `contract.md` as the contract against which the six findings of
review 6474752633, and every later finding on #7127, are triaged, and how is the symbolic-link point decided?</decision>
  <context>Resolved on 2026-12-23. The probe showed that Claude Code loads the import of a `.claude` linked inside the
project from the link target's directory. The author decided to fix the computation: in link mode the import is the
path from the real directory of the instruction file to the document. Task 2 records that as a change of the contract,
dated 2026-12-23 and superseding the symbolic-link handling of 2026-12-09, and the author confirms the final text at
Checkpoint B together with everything else.</context>
  <options>
    <option id="confirm">
      <name>Confirm the Contract</name>
      <pros>Task 3 triages and fixes the findings against it.</pros>
      <cons>None.</cons>
    </option>
    <option id="revise">
      <name>Revise the Contract</name>
      <pros>The author names the changes; the section is edited and shown again. Taken on 2026-12-23: fix the computation.</pros>
      <cons>One more round before the triage.</cons>
    </option>
    <option id="stop">
      <name>Stop</name>
      <pros>The author withholds the answer.</pros>
      <cons>The review stays unanswered; the evidence stays in EV.</cons>
    </option>
  </options>
  <resume-signal>Resolved: "revise", fix the computation so the import is the path from the real directory of the instruction file</resume-signal>
</task>

<task type="auto" tdd="true">
  <name>Task 2: Write the link import from the real directory of the instruction file, failing first, and prove it with Claude Code</name>
  <files>~/Development/gsd-core/tests/claude-md-path.test.cjs, ~/Development/gsd-core/src/profile-output.cts, ~/Development/gsd-core/docs/CONFIGURATION.md, ~/Development/gsd-core/docs/pt-BR/CONFIGURATION.md, ~/Development/gsd-core/docs/zh-CN/CONFIGURATION.md, ~/Development/gsd-core/docs/features/configurable-claudemd-path.md, ~/Development/gsd-core/docs/FEATURES.md, .planning/quick/261223-nja-answer-the-review-of-2026-12-23-on-the-g/contract.md, .planning/quick/261223-nja-answer-the-review-of-2026-12-23-on-the-g/findings.md, ~/.cache/gsd-7037/review-1223/</files>
  <read_first>
    - ~/.cache/gsd-7037/review-1223/probe/probe-result.md and ~/.cache/gsd-7037/review-1223/probe/run-probe.cjs (Task 1)
    - .planning/quick/261223-nja-answer-the-review-of-2026-12-23-on-the-g/contract.md (the draft of Task 1)
    - ~/Development/gsd-core/src/profile-output.cts (lines 1300-1420: `cmdGenerateClaudeMd` from the output path to the `--auto` branch)
    - ~/Development/gsd-core/tests/claude-md-path.test.cjs (lines 225-250 for the helpers, 325-370 for the symbolic-link tests, 470-500 for the root and outside tests)
    - ~/Development/gsd-core/docs/CONFIGURATION.md and the pt-BR and zh-CN files (the `claude_md_assembly.mode` rows), and REQ-CMDPATH-05 in ~/Development/gsd-core/docs/features/configurable-claudemd-path.md
  </read_first>
  <precondition>Checkpoint A resolved with the author's decision of 2026-12-23 (fix the computation), `git -C ~/Development/gsd-core status --porcelain` prints nothing, and one of two states holds. Fresh start: `git -C ~/Development/gsd-core rev-parse HEAD` prints ecadeeb6a838df604bbce044eace06adabdfded5; begin at step 1. Resume after the rule commit: `git -C ~/Development/gsd-core rev-parse HEAD~1` prints ecadeeb6a838df604bbce044eace06adabdfded5, `git -C ~/Development/gsd-core rev-list --count ecadeeb6a838df604bbce044eace06adabdfded5..HEAD` prints 1, and EV holds `failing-first-symlink.files`, `failing-first-symlink.head` and `failing-first-symlink.tap`; continue at step 4. Any other state: halt and report.</precondition>
  <behavior>
    - The test of a `.claude` linked to `config/claude` inside the project expects `@../../.planning/PROJECT.md` and `@../../.planning/codebase/STACK.md`, and each import resolves to an existing file from the real directory of the output.
    - The test of a `.claude` linked to a directory outside the project expects the path from the native real path of that directory to the project's real `.planning/PROJECT.md` and `.planning/codebase/STACK.md`, with `/` separators, and each import resolves from that real directory.
    - Both tests fail on the code of ecadeeb6a and pass after the change; every other test of the file passes before and after, among them the plain `.claude`, the `--output` through a symbolic-link spelling of the root, the root `CLAUDE.md` that is a symbolic link, the outputs outside the project and embed mode.
  </behavior>
  <action>
1. Contract and findings first. Rewrite the symbolic-link point of QD `contract.md` as decided at Checkpoint A, with no
   local path, wrapped at 120 columns:
   - the difference from core states the rule: in link mode the import is the path from the real directory of the
     instruction file (the native real path of its directory) to the document, so Claude Code, which resolves an import
     from that real directory, loads it also when `.claude` is a symbolic link; the output counts as inside the project
     when one of its directory's ancestors, as written, has the project's real path, so a project reached through a link
     is still recognized and an output with no such ancestor keeps `@.planning/`;
   - the boundary bullet stays as it is: embed mode, every file at the project root (a root `CLAUDE.md` that is a
     symbolic link included), every output outside the project such as `/dev/stdout`, the fallback sections and the
     hand-edit classification behave as `next`;
   - add to the changes of the contract: 2026-12-23, decided by the author after a Claude Code probe showed that a
     `.claude` linked inside the project loads the import from the link target's directory; the import is now written
     from the real directory of the instruction file, which supersedes the handling of 2026-12-09; it does not widen the
     contract, because it makes the promised import load in a layout that the tests already claimed;
   - replace the open bullet about the symbolic-link handling by the decision, and keep "Open question to the
     maintainers: none".
   Create QD `findings.md` with the columns Source, Finding, Inside contract?, Evidence, Disposition, Commit, and enter
   the review's section Not verified as its first row: inside the contract (the fix's own code path); evidence
   `probe/probe-ecadeeb6a/`; disposition fixed in code by the commit of step 3.
2. Keep the evidence of the gap, then the failing tests. Copy `EV/probe/probe-result.json`, `probe-result.md`,
   `probe-detail.json` and the answer and debug files of Task 1 into `EV/probe/probe-ecadeeb6a/`. In CLONE, edit only
   `tests/claude-md-path.test.cjs`, as the behavior block says: the helper `assertImportsResolve` resolves each import
   from the native real path (`fs.realpathSync.native`) of the file's directory, which is where Claude Code resolves
   it; the test at line 346 keeps its setup that links `.claude` to `config/claude`, gets the title `#7037: a
   symlinked .claude directory imports from its real directory` and expects the two `@../../.planning/...` lines; the
   test at line 357 keeps its title `#7037: a .claude link to a directory outside the project imports back into the
   project` and expects the path that `path.relative` gives from `fs.realpathSync.native` of the outside directory to
   the project's real documents, with `/` separators. Change no other test. Then, with the source still at ecadeeb6a,
   save `git -C ~/Development/gsd-core rev-parse HEAD` to `EV/failing-first-symlink.head` and `git -C
   ~/Development/gsd-core diff --name-only` to `EV/failing-first-symlink.files` (it must list the test file alone),
   delete `tsconfig.build.tsbuildinfo`, run `npm --prefix ~/Development/gsd-core run build:lib` and run the test file in
   CLONE with the TAP reporter into `EV/failing-first-symlink.tap`. Exactly the two symbolic-link tests fail, so the
   TAP totals say `# fail 2`; any other failure stops the task with the evidence.
3. The change, one new commit on top of ecadeeb6a, no amend, rebase or force. In `cmdGenerateClaudeMd` of
   `src/profile-output.cts`:
   - keep the walk over the ancestors of `outputDir` only to decide whether the output lies inside the project; rename
     what it finds so the name says that (for example `insideProject`), since it no longer serves as the base of the
     path;
   - take the real directory of the output as the native real path of the nearest existing ancestor of `outputDir`,
     joined with the segments below it that do not exist yet, because the content is built before
     `platformEnsureDir` creates them and they are then created as plain directories inside that ancestor;
   - `linkImportPath(linkPath)` returns `linkPath` unchanged when the output is outside the project or the real root is
     unknown, and otherwise the path from the real directory of the output to `path.join(realRoot, linkPath)`, with `/`
     separators;
   - rewrite the `#7037` comment above it: Claude Code resolves an `@` import from the real directory of the file that
     holds it, so link mode writes the path from there, and a `.claude` that is a symbolic link takes the path from its
     target; the project root is found among the output directory's ancestors as written by real path, and an output
     with no such ancestor keeps the project-root-relative path. Write nothing that claims resolution from the
     directory as it is spelled.
   Rebuild (`tsconfig.build.tsbuildinfo` deleted first) and run the three CLAUDE.md test files; all pass. In the same
   commit, state the rule in the documentation: the `claude_md_assembly.mode` row of `docs/CONFIGURATION.md` and of
   the pt-BR and zh-CN files, and REQ-CMDPATH-05 in `docs/features/configurable-claudemd-path.md`, each get one clause
   that the instruction file's directory counts by its real path, so a `.claude` that is a symbolic link gets the path
   from the link target (idiomatic Portuguese and Chinese that say what the English clause says); regenerate
   `docs/FEATURES.md` with `node scripts/gen-features.cjs --write` run in CLONE. Leave the rest of each row, and the
   CRLF parenthesis that Task 3 removes, as they are. Commit in the clone's conventional form (subject of at most 72
   characters, lowercase, imperative, no period, scope `#7037`, for example `fix(#7037): write link imports from the
   real directory of the file`; a body wrapped at 72 columns that says what Claude Code does with a linked directory;
   trailer `Co-Authored-By: Claude Opus 5.5 <noreply@anthropic.com>`; no closing keyword). Put the commit in the row
   of step 1.
4. The probe against the new build. Edit `EV/probe/run-probe.cjs`:
   - the import lines it asserts before asking follow the new rule per layout: `@../.planning/...` for `control-pos`
     (and for `control-neg` before its rewrite), `@../../.planning/...` for `link-inside`, the `path.relative` path from
     the real outside target to the project's real documents for `link-outside`, and `@.planning/...` for `root-link`;
   - `link-outside`: place the outside target at a depth other than the project's, so that a resolution from the
     written `.claude` and one from the real target land on different files; compute the place of decoy C as the written
     `.claude` directory joined with the import the build wrote, and choose the depths so that it lies inside
     `fixtures/`;
   - a new layout `root-link`, only to report what Claude Code does there: the project's `.planning/config.json` also
     sets `claude_md_path` to `./CLAUDE.md`, an empty real file `config/CLAUDE.md`, a root `CLAUDE.md` that is a relative
     symbolic link to it, generated with `--force` as the test at `tests/claude-md-path.test.cjs:478` does, and a decoy
     D at `config/.planning/codebase/STACK.md`. The target is not `.claude/CLAUDE.md`, because Claude Code reads that
     file on its own, so a decoy beside it would load through it and hide the answer. The generator writes through a
     temporary file and a rename (`platformWriteSync`), which replaces the root link with a regular file, so after
     generating, move the generated content to `config/CLAUDE.md`, recreate the relative link `CLAUDE.md` to it, and
     assert `fs.lstatSync` of the root `CLAUDE.md` reports a symbolic link and that the content holds the
     `@.planning/...` lines before asking; a failed assertion throws, as the other layouts do;
   - add `D` to the codeword keys the classifier checks, next to `A`, `B` and `C`;
   - write the CLONE head the fixtures were built from to `EV/probe/probe-head.txt`.
   Run `node EV/probe/run-probe.cjs` against the build of step 3, then `--check`. Write `EV/probe/probe-result.md` in
   the form of Task 1's, with the Claude Code version, macOS and Node versions, the head, every class and its meaning.
5. Read the outcome. `control-pos` A and `control-neg` NONE keep the method valid. `link-inside` must be A now; if it is
   not, apply the stopping rule. Record `link-outside` honestly as it comes: A (loaded through the real target), C (the
   decoy, so Claude Code resolved from the written directory there), or NONE, with what its debug log shows (an
   approval asked for an import outside the working directory, or no attempt), and say it was inconclusive at
   ecadeeb6a too. Record `root-link`: A means the root file's import loads, and D means Claude Code resolves a root
   `CLAUDE.md` that is a symbolic link from its target's directory. A root file stays in the boundary as `next`, so D is
   not changed here; it goes into `findings.md` as a finding outside the contract for the author's decision at
   Checkpoint B, where changing it would widen the contract. Add a row for each outcome that needs one. Add one more row
   in any case: `generate-claude-md` itself replaces a root `CLAUDE.md` that is a symbolic link with a regular file when
   it writes. Confirm with BASEWT's build of MB on the same layout that `next` does the same, and record both results;
   it is behaviour of `next`, outside the contract, shown to the author at Checkpoint B and not changed here.
  </action>
  <verify>
    <automated>git -C ~/Development/gsd-core merge-base --is-ancestor ecadeeb6a838df604bbce044eace06adabdfded5 HEAD || { echo 'FAIL published-history-kept'; exit 1; }   # guard: an amend, rebase or reset of the published branch fails it</automated>
    <automated>N=$(git -C ~/Development/gsd-core rev-list --count --no-merges ecadeeb6a838df604bbce044eace06adabdfded5..HEAD --not upstream/next) || { echo 'FAIL rule-commit-on-top'; exit 1; }; [ "$N" -ge 1 ] || { echo 'FAIL rule-commit-on-top'; exit 1; }   # [HEAD=0 EXPECT>=1 @ecadeeb6a]</automated>
    <automated>S=$(git -C ~/Development/gsd-core status --porcelain) || { echo 'FAIL clone-committed'; exit 1; }; [ "$(printf '%s' "$S" | grep -c .)" -eq 0 ] || { echo 'FAIL clone-committed'; exit 1; }   # [HEAD=0 EXPECT==0 @ecadeeb6a GUARD MUTATION: an edit of the rule left uncommitted]</automated>
    <automated>L=$(git -C ~/Development/gsd-core log --no-merges --format= --name-only ecadeeb6a838df604bbce044eace06adabdfded5..HEAD --not upstream/next) || { echo 'FAIL rule-commit-files'; exit 1; }; [ "$(printf '%s\n' "$L" | sort -u | grep -v -x -e '' -e 'tests/claude-md-path.test.cjs' -e 'src/profile-output.cts' -e 'docs/CONFIGURATION.md' -e 'docs/pt-BR/CONFIGURATION.md' -e 'docs/zh-CN/CONFIGURATION.md' -e 'docs/features/configurable-claudemd-path.md' -e 'docs/FEATURES.md' | grep -c .)" -eq 0 ] || { echo 'FAIL rule-commit-files'; exit 1; }   # [HEAD=0 EXPECT==0 @ecadeeb6a GUARD MUTATION: the rule commit touches a file outside the rule, its tests and its documentation]</automated>
    <automated>D=~/.cache/gsd-7037/review-1223; T="$D/failing-first-symlink.tap"; [ "$(cat "$D/failing-first-symlink.head")" = "ecadeeb6a838df604bbce044eace06adabdfded5" ] && [ "$(cat "$D/failing-first-symlink.files")" = "tests/claude-md-path.test.cjs" ] && [ "$(grep -c '^# fail 2$' "$T")" -eq 1 ] && [ "$(grep -c -E '^[[:space:]]+not ok [0-9]+ - \\#7037: a symlinked \.claude directory imports from its real directory$' "$T")" -eq 1 ] && [ "$(grep -c -E '^[[:space:]]+not ok [0-9]+ - \\#7037: a \.claude link to a directory outside the project imports back into the project$' "$T")" -eq 1 ] || { echo 'FAIL failing-first-symlink'; exit 1; }   # [HEAD=absent EXPECT==1 UNPINNED] recorded head ecadeeb6a, only the test file changed, exactly two failures, one indented subtest line per link test by title (the unindented suite line does not count)</automated>
    <automated>F=~/Development/gsd-core/tests/claude-md-path.test.cjs; test -s "$F" && [ "$(awk '/config....claude/{f=1} f && /test\(/{exit} f' "$F" | grep -c '@\.\./\.\./\.planning/PROJECT\.md')" -ge 1 ] || { echo 'FAIL link-inside-expectation'; exit 1; }   # [HEAD=0 EXPECT>=1 @ecadeeb6a] scoped to the body of the link-inside test, from its config/claude setup to the next test; the nested claude_md_path test already holds the same line</automated>
    <automated>F=~/Development/gsd-core/src/profile-output.cts; test -s "$F" && [ "$(grep -c 'as that directory is spelled' "$F")" -eq 0 ] || { echo 'FAIL comment-states-real-directory'; exit 1; }   # [HEAD=1 EXPECT==0 @ecadeeb6a]</automated>
    <automated>F=~/Development/gsd-core/docs/CONFIGURATION.md; test -s "$F" && [ "$(grep '^| `claude_md_assembly.mode`' "$F" | grep -c 'symbolic link')" -ge 1 ] || { echo 'FAIL docs-state-link-rule'; exit 1; }   # [HEAD=0 EXPECT>=1 @ecadeeb6a]</automated>
    <automated>G=~/Development/gsd-core; E=ecadeeb6a838df604bbce044eace06adabdfded5; A=$(git -C "$G" diff "$E"..HEAD -- docs/pt-BR/CONFIGURATION.md) || { echo 'FAIL docs-rule-lines-changed'; exit 1; }; B=$(git -C "$G" diff "$E"..HEAD -- docs/zh-CN/CONFIGURATION.md) || { echo 'FAIL docs-rule-lines-changed'; exit 1; }; C=$(git -C "$G" diff "$E"..HEAD -- docs/features/configurable-claudemd-path.md) || { echo 'FAIL docs-rule-lines-changed'; exit 1; }; [ "$(printf '%s\n' "$A" | grep -c '^+| `claude_md_assembly.mode`')" -ge 1 ] && [ "$(printf '%s\n' "$B" | grep -c '^+| `claude_md_assembly.mode`')" -ge 1 ] && [ "$(printf '%s\n' "$C" | grep -c '^+- REQ-CMDPATH-05')" -ge 1 ] || { echo 'FAIL docs-rule-lines-changed'; exit 1; }   # [HEAD=0 EXPECT>=1 @ecadeeb6a] in each: the pt-BR and zh-CN mode rows and REQ-CMDPATH-05 changed after ecadeeb6a</automated>
    <automated>(cd ~/Development/gsd-core && node scripts/gen-features.cjs --check) || { echo 'FAIL features-generated'; exit 1; }</automated>
    <automated>rm -f ~/Development/gsd-core/tsconfig.build.tsbuildinfo && npm --prefix ~/Development/gsd-core run build:lib && (cd ~/Development/gsd-core && node --test tests/claude-md-path.test.cjs tests/claude-md.test.cjs tests/profile-output.test.cjs) || { echo 'FAIL claude-md-tests'; exit 1; }   # the deleted build info forces a full build, because an incremental build once skipped a rebuild</automated>
    <automated>node -e "const r=require(process.argv[1]); process.exit(r['link-inside']==='B' ? 0 : 1)" ~/.cache/gsd-7037/review-1223/probe/probe-ecadeeb6a/probe-result.json || { echo 'FAIL gap-evidence-kept'; exit 1; }   # the result of ecadeeb6a stays as the evidence of the gap</automated>
    <automated>H=$(git -C ~/Development/gsd-core rev-parse HEAD) || { echo 'FAIL probe-built-from-head'; exit 1; }; [ "$(cat ~/.cache/gsd-7037/review-1223/probe/probe-head.txt)" = "$H" ] || { echo 'FAIL probe-built-from-head'; exit 1; }   # the probe ran on the build of the rule commit</automated>
    <automated>node -e "const r=require(process.argv[1]); process.exit(r['control-pos']==='A' && r['control-neg']==='NONE' && r['link-inside']==='A' && 'link-outside' in r && 'root-link' in r ? 0 : 1)" ~/.cache/gsd-7037/review-1223/probe/probe-result.json || { echo 'FAIL probe-link-inside-loads'; exit 1; }   # link-inside was B at ecadeeb6a and must be A; link-outside and root-link are recorded, whatever they give</automated>
    <automated>node ~/.cache/gsd-7037/review-1223/probe/run-probe.cjs --check || { echo 'FAIL claude-code-probe-check'; exit 1; }   # fresh codewords; exits 0 when every class equals probe-result.json</automated>
    <automated>F=.planning/quick/261223-nja-answer-the-review-of-2026-12-23-on-the-g/contract.md; test -s "$F" && [ "$(grep -c 'Open, for the author' "$F")" -eq 0 ] && [ "$(grep -c '2026-12-09' "$F")" -ge 1 ] || { echo 'FAIL contract-symlink-point-decided'; exit 1; }   # [HEAD=1 EXPECT==0 UNPINNED] the open point is gone and the superseded handling of 2026-12-09 is named</automated>
    <automated>F=.planning/quick/261223-nja-answer-the-review-of-2026-12-23-on-the-g/contract.md; test -s "$F" && [ "$(grep -c '/Users/\|/private/\|~/' "$F")" -eq 0 ] || { echo 'FAIL contract-no-local-path'; exit 1; }   # [HEAD=0 EXPECT==0 @a9c010d5 GUARD MUTATION: the rewrite of the symbolic-link point writes a local evidence path]</automated>
    <automated>F=.planning/quick/261223-nja-answer-the-review-of-2026-12-23-on-the-g/findings.md; test -s "$F" && [ "$(grep -c 'Inside contract?' "$F")" -ge 1 ] && [ "$(grep -c 'regular file' "$F")" -ge 1 ] || { echo 'FAIL findings-table'; exit 1; }   # [HEAD=absent EXPECT>=1 UNPINNED] the table and the row that the generator replaces a root CLAUDE.md link with a regular file</automated>
    <automated>node -e "const s=require('fs').readFileSync(process.argv[1],'utf8'); process.exit(/\[\s*'A'\s*,\s*'B'\s*,\s*'C'\s*,\s*'D'\s*\]/.test(s) && /lstatSync/.test(s) && /isSymbolicLink/.test(s) ? 0 : 1)" ~/.cache/gsd-7037/review-1223/probe/run-probe.cjs || { echo 'FAIL probe-root-link-shape'; exit 1; }   # fails at the probe of Task 1; the classifier checks D and the root-link layout asserts that the root CLAUDE.md is a symbolic link before asking</automated>
  </verify>
  <done>One new commit on top of ecadeeb6a writes the link import from the real directory of the instruction file,
with the two symbolic-link tests failing first and passing now, the `#7037` comment and the documentation stating the
rule, and every other test unchanged and passing; Claude Code loads the import of a `.claude` linked inside the
project (A), the controls hold, and `link-outside` and `root-link` are recorded as they came; the evidence of the gap
at ecadeeb6a is kept; QD `contract.md` records the change of 2026-12-23 and `findings.md` holds its row and any
`root-link` finding for the author; nothing is pushed.</done>
</task>

<task type="auto">
  <name>Task 3: Fix the five text findings in the clone, run the upstream gates and the patch reviews, and run the full suite at the final head</name>
  <files>~/Development/gsd-core/docs/features/configurable-claudemd-path.md, ~/Development/gsd-core/docs/FEATURES.md, ~/Development/gsd-core/docs/CONFIGURATION.md, ~/Development/gsd-core/docs/pt-BR/CONFIGURATION.md, ~/Development/gsd-core/docs/zh-CN/CONFIGURATION.md, ~/Development/gsd-core/src/profile-output.cts, ~/Development/gsd-core/.changeset/7037-link-imports-relative.md, .planning/quick/261223-nja-answer-the-review-of-2026-12-23-on-the-g/findings.md, ~/.cache/gsd-7037/review-1223/</files>
  <read_first>
    - ~/.cache/gsd-7037/review-1223/review-6474752633.md (Task 1)
    - ~/Development/gsd-core/CONTRIBUTING.md (section "CHANGELOG Entries — Drop a Fragment", commit subject rules) and ~/Development/gsd-core/.changeset/README.md (Format)
    - ~/Development/gsd-core/docs/CONFIGURATION.md (the `claude_md_path` and `claude_md_assembly.mode` rows) and the same two rows of the pt-BR and zh-CN files
    - docs/tooling.md (sections "Reviews" and "Upstream pull request review")
  </read_first>
  <precondition>Task 2 done (the rule commit on top, the probe gives A for `link-inside`); `docker info` succeeds (colima running); `codex login status` reports a login; `MISE_ENV=upstream mise x -- coderabbit auth status` reports a login.</precondition>
  <action>
1. The five fixes in CLONE. Enter the six review findings in `findings.md` after the row of Task 2. Decide `Inside
   contract?` from what the text describes (the fix's own path and its documentation are inside; core behaviour
   described for the reader is outside and answered by documentation). Then fix each finding in its own commit on top
   of the rule commit, in the clone's conventional form (subject of at most 72 characters, lowercase, imperative, no
   period, scope `#7037`; body wrapped at 72 columns; trailer `Co-Authored-By: Claude Opus 5.5
   <noreply@anthropic.com>`; no closing keyword in any message):
   - Minor 1: in `docs/features/configurable-claudemd-path.md` delete the trailing parenthesis about CRLF line endings
     from REQ-CMDPATH-05, keep the rest of the line (the clause of Task 2 included), and regenerate `docs/FEATURES.md`
     with `node scripts/gen-features.cjs --write` run in CLONE; the generator, not a hand edit, writes it.
   - Minor 2: in the `claude_md_path` row of `docs/CONFIGURATION.md`, name the earlier import as the third text that
     `--auto` accepts, in link mode only and in the form the other row uses (`@.planning/<source-path>`, written by
     earlier versions into an instruction file in a subdirectory), so that the sentence matches the `references` that
     `cmdGenerateClaudeMd` builds. Change nothing else in the row.
   - Minor 3: in the `claude_md_path` row of `docs/pt-BR/CONFIGURATION.md` and of `docs/zh-CN/CONFIGURATION.md`, give
     `./.claude/CLAUDE.md` as the default both in the Default column and in the description sentence, which today places
     the default at the project root; keep the rest of each row and write idiomatic Portuguese and Chinese that say what
     the English row says about the default. In the same commit, correct the `"claude_md_path"` line of the full JSON
     example of both files (line 125 at planning) to `./.claude/CLAUDE.md`, as the English example gives it, so that
     neither translated page contradicts itself.
   - Nit 1: in the comment above `classifyAutoSection` in `src/profile-output.cts`, list the references in the order the
     caller passes them: the body generated now, the project-root-relative import earlier versions wrote (link mode),
     then the fallback body. Comment only; no code change.
   - Nit 2: rewrite the body of `.changeset/7037-link-imports-relative.md` in the `**change** — explanation` form, the
     bold part as it is, then a dash and the explanation of what users saw and what they now get, consistent with the
     rule of Task 2, keeping the front matter (`type: Fixed`, `pr: 7127`) and the `(#7037)` reference.
   Every finding is fixed as the review suggests; a finding whose answer would widen the contract is not implemented and
   goes to Checkpoint B on its own, marked `widens the contract`.
2. Sync check. Fetch `upstream` in CLONE again. If `git -C ~/Development/gsd-core merge-tree --write-tree HEAD
   upstream/next` now conflicts, merge `upstream/next` (a merge commit, no rebase), rebuild and update MB; otherwise
   leave the branch.
3. Gates in CLONE: delete `tsconfig.build.tsbuildinfo`, `npm --prefix ~/Development/gsd-core run build:lib`, the three
   CLAUDE.md test files (`node --test tests/claude-md-path.test.cjs tests/claude-md.test.cjs
   tests/profile-output.test.cjs`, run in CLONE), `node scripts/gen-features.cjs --check`, `npm --prefix
   ~/Development/gsd-core run lint` and `npm --prefix ~/Development/gsd-core run lint:ci`. Fix causes, never with
   `eslint-disable`, an allowlist entry or a baseline. Then measure the failing-first split again as Task 1 step 3 did,
   with the final test file: copy CLONE's `tests/claude-md-path.test.cjs` into BASEWT (at MB), run it there with TAP,
   restore it with `git -C ~/.cache/gsd-7037/base checkout -- tests/claude-md-path.test.cjs`, run it in CLONE with TAP,
   and rewrite EV `failing-first.txt` for the current head: the number of `#7037:` tests, the fix tests (fail on MB,
   pass at the head), the tests that pin unchanged behaviour, the file totals and both full SHAs.
4. Patch reviews, under the stopping rule:
   - Fresh agent, step 5 with the whole branch as control: build `EV/packet-patch/` with `branch.diff` (`git -C
     ~/Development/gsd-core diff ecadeeb6a838df604bbce044eace06adabdfded5..HEAD`), `full.diff` (MB..HEAD), the list of
     every file the diffs touch (to be read whole in CLONE), the review text, the issue text (`gh issue view 7037 -R
     open-gsd/gsd-core --json title,body`), `probe-result.md` of Task 1 and of Task 2 as evidence of what Claude Code
     loads, and `BRIEF.md`: a neutral brief to check whether each commit answers its finding or the review's question,
     whether the import rule is right for every layout the tests name and for a first run whose output directory does
     not exist yet, whether the documentation states exactly what the code does (the real-directory rule, the three
     references, the default path, REQ-CMDPATH-05), whether the translations say what the English rows say, and to
     answer the review questions of the Confirmation section of
     `docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md` (absolute path of this worktree's copy) for
     each whole artifact; work read-only and probe only in a throwaway `git -C ~/Development/gsd-core worktree add
     --detach` at HEAD, removed afterwards; report each finding with severity (Blocker, Major, Minor, Nit), file and
     line, and the probe with its output. The packet holds no record, ADR other than ADR-0029, SUMMARY, plan or earlier
     conclusion of this repository. Spawn the agent with `model: "opus"` and only the packet; save its answer as
     `EV/reviews/patch-fresh-<n>.md`.
   - Codex fact pass on the patch, as the independent-reviews skill gives the command, run from this worktree (so
     `gsd_run query config-get review.models.codex --raw` and `review.effort.codex` resolve) with `--cd
     ~/Development/gsd-core` and `--output-last-message EV/reviews/codex-patch.md`; the request holds MB, the review
     text, the instruction to verify every claim against the code, cite `path:line` and rate HIGH, MEDIUM or LOW, the
     ADR-0029 instruction with the absolute path of the ADR, and the two sentences every Codex request carries.
   - Local CodeRabbit, in the same window as Codex: `CODERABBIT=$(MISE_ENV=upstream mise which coderabbit)` in this
     worktree; compare `"$CODERABBIT" --version` with the version in `mise.upstream.toml` before the run, and on a
     mismatch restore it with `MISE_ENV=upstream mise install --force http:coderabbit` and check again; run it in CLONE
     as `"$CODERABBIT" review --committed --base-commit <full MB SHA> --fresh --plain`, saving its output to
     `EV/coderabbit/run-<n>.txt` and appending one tab-separated line to `EV/coderabbit/runs.tsv`: the run number, the
     full SHA of the reviewed head, the exit status of the CLI itself (never of a pipe) and the version printed before
     the run; read and record the mode line; check the version again after the run and restore the pin when the CLI
     replaced itself. Never the update command, never skills, never an API key option or `--config`. A run refused at
     "Review limit reached" is no review: wait for the hourly reset with a background timer, not a foreground sleep or a
     polling loop, and run again.
   - Triage every finding of every source into `findings.md` against the Contract of QD `contract.md`. Fix accepted
     ones in new commits, rerun the gates of step 3, and rerun Codex and CodeRabbit after a change in the clone; a
     change of the import rule also reruns the probe and its check. A finding not fixed in code is listed with its
     trade-off for the author; a local CodeRabbit finding is never declined on the agent's own judgment (ADR-0030, part
     Reviews). The own commits touch the files of the `only-allowed-files` gate by default: the seven of the findings and
     the test file of Task 2. When an accepted finding needs another file that the branch already changes (one of the
     ten files of the context), add that path as one more `-e` pattern to that gate of this task's verify with the Edit
     tool, and name the row of `findings.md` in the gate's comment. A file outside those ten changes the scope of the
     pull request: ask the author before committing it.
5. Full suite at the final head, started in the background once step 4 has closed, waiting for the tool's completion
   report and never polling. Fetch the branch into LINUX (`git -C ~/.cache/gsd-7037/linux fetch origin
   fix/7037-link-imports-from-output-dir`) and detach it at the head (`git -C ~/.cache/gsd-7037/linux checkout --detach
   <head>`); leave its untracked files alone. Run one container `docker run --rm --name gsd-7037-suite` from image
   `node:24`, with LINUX mounted as the work tree and `EV/suite/` mounted for the output, and `GSD_EMITTED_BASE` and
   `AUDIT_BASELINE_REF` set to the full MB SHA (upstream-contribution, Verification). Inside: add the mount to git's
   `safe.directory`, check that `git rev-parse HEAD` equals the head and write it to `EV/suite/head.txt`, run `npm ci`
   and then `npm test`, all output to `EV/suite/npm-test.log`, the exit status of `npm test` itself (never of a pipe) to
   `EV/suite/npm-test.exit`, and `node --version`, `/etc/os-release` and the user to `EV/suite/env.txt`. A leftover
   container is stopped with `docker stop gsd-7037-suite`, never removed by force. Sum the totals over the chunks
   (tests, pass, fail, skipped, todo). A failure is fixed (new commit, gates, rerun) or shown to fail the same way at MB
   in the same setup and reported. Any later change in the clone means a new run at the new head.
  </action>
  <verify>
    <automated>git -C ~/Development/gsd-core merge-base --is-ancestor ecadeeb6a838df604bbce044eace06adabdfded5 HEAD || { echo 'FAIL published-history-kept'; exit 1; }   # guard: an amend, rebase or reset of the published branch fails it</automated>
    <automated>N=$(git -C ~/Development/gsd-core rev-list --count --no-merges ecadeeb6a838df604bbce044eace06adabdfded5..HEAD --not upstream/next) || { echo 'FAIL one-commit-per-finding'; exit 1; }; [ "$N" -ge 6 ] || { echo 'FAIL one-commit-per-finding'; exit 1; }   # [HEAD=0 EXPECT>=6 @ecadeeb6a] the rule commit and five finding commits; a merge of next brings no upstream commit into the count</automated>
    <automated>L=$(git -C ~/Development/gsd-core log --no-merges --format= --name-only ecadeeb6a838df604bbce044eace06adabdfded5..HEAD --not upstream/next) || { echo 'FAIL only-allowed-files'; exit 1; }; [ "$(printf '%s\n' "$L" | sort -u | grep -v -x -e '' -e '.changeset/7037-link-imports-relative.md' -e 'docs/CONFIGURATION.md' -e 'docs/FEATURES.md' -e 'docs/features/configurable-claudemd-path.md' -e 'docs/pt-BR/CONFIGURATION.md' -e 'docs/zh-CN/CONFIGURATION.md' -e 'src/profile-output.cts' -e 'tests/claude-md-path.test.cjs' | grep -c .)" -eq 0 ] || { echo 'FAIL only-allowed-files'; exit 1; }   # [HEAD=0 EXPECT==0 @ecadeeb6a GUARD MUTATION: an own commit touches a file outside the allowed list, such as package.json or a lockfile] extended only by the rule of step 4</automated>
    <automated>A=~/Development/gsd-core/docs/features/configurable-claudemd-path.md; B=~/Development/gsd-core/docs/FEATURES.md; test -s "$A" && test -s "$B" && [ "$(cat "$A" "$B" | grep -c 'only after #7040 is fixed')" -eq 0 ] || { echo 'FAIL minor1-crlf-parenthesis'; exit 1; }   # [HEAD=2 EXPECT==0 @ecadeeb6a]</automated>
    <automated>F=~/Development/gsd-core/docs/CONFIGURATION.md; test -s "$F" && [ "$(grep '^| `claude_md_path`' "$F" | grep -c '@\.planning/')" -ge 1 ] || { echo 'FAIL minor2-earlier-import-named'; exit 1; }   # [HEAD=0 EXPECT>=1 @ecadeeb6a]</automated>
    <automated>A=~/Development/gsd-core/docs/pt-BR/CONFIGURATION.md; B=~/Development/gsd-core/docs/zh-CN/CONFIGURATION.md; test -s "$A" && test -s "$B" && [ "$(awk -F'|' '$2 ~ /`claude_md_path`/ {gsub(/^ +| +$/, "", $5); print $5}' "$A")" = '`./.claude/CLAUDE.md`' ] && [ "$(awk -F'|' '$2 ~ /`claude_md_path`/ {gsub(/^ +| +$/, "", $5); print $5}' "$B")" = '`./.claude/CLAUDE.md`' ] || { echo 'FAIL minor3-default-column'; exit 1; }   # the Default column of the claude_md_path row is `./CLAUDE.md` in both files at ecadeeb6a and must be `./.claude/CLAUDE.md`</automated>
    <automated>A=~/Development/gsd-core/docs/pt-BR/CONFIGURATION.md; B=~/Development/gsd-core/docs/zh-CN/CONFIGURATION.md; test -s "$A" && test -s "$B" && [ "$(cat "$A" "$B" | perl -CSD -ne '$n++ if /(Padr\x{E3}o \x{E9}|\x{9ED8}\x{8BA4}\x{4E3A}\x{9879}\x{76EE}\x{6839}\x{76EE}\x{5F55}\x{4E0B}\x{7684}) `\.\/CLAUDE\.md`/; END { print $n + 0 }')" -eq 0 ] || { echo 'FAIL minor3-old-default-sentence-gone'; exit 1; }   # [HEAD=2 EXPECT==0 @ecadeeb6a] only the sentence that gives the old default; a translated history sentence such as the English "Default changed from" one may keep the old path</automated>
    <automated>A=~/Development/gsd-core/docs/pt-BR/CONFIGURATION.md; B=~/Development/gsd-core/docs/zh-CN/CONFIGURATION.md; [ "$(awk -F'|' '$2 ~ /`claude_md_path`/ {print $6}' "$A" | grep -c '`\./\.claude/CLAUDE\.md`')" -ge 1 ] && [ "$(awk -F'|' '$2 ~ /`claude_md_path`/ {print $6}' "$B" | grep -c '`\./\.claude/CLAUDE\.md`')" -ge 1 ] || { echo 'FAIL minor3-description-names-new-default'; exit 1; }   # [HEAD=0 EXPECT>=1 @ecadeeb6a] in the description column of each file</automated>
    <automated>A=~/Development/gsd-core/docs/pt-BR/CONFIGURATION.md; B=~/Development/gsd-core/docs/zh-CN/CONFIGURATION.md; test -s "$A" && test -s "$B" && [ "$(cat "$A" "$B" | grep -c '"claude_md_path": "\./CLAUDE\.md"')" -eq 0 ] || { echo 'FAIL minor3-json-example-old-gone'; exit 1; }   # [HEAD=2 EXPECT==0 @ecadeeb6a]</automated>
    <automated>A=~/Development/gsd-core/docs/pt-BR/CONFIGURATION.md; B=~/Development/gsd-core/docs/zh-CN/CONFIGURATION.md; [ "$(grep -c '"claude_md_path": "\./\.claude/CLAUDE\.md"' "$A")" -ge 1 ] && [ "$(grep -c '"claude_md_path": "\./\.claude/CLAUDE\.md"' "$B")" -ge 1 ] || { echo 'FAIL minor3-json-example-new'; exit 1; }   # [HEAD=0 EXPECT>=1 @ecadeeb6a] in each file</automated>
    <automated>F=~/Development/gsd-core/src/profile-output.cts; test -s "$F" && [ "$(awk '/What `--auto` does with a managed section/,/^function classifyAutoSection/' "$F" | grep -c 'import')" -ge 1 ] || { echo 'FAIL nit1-references-comment'; exit 1; }   # [HEAD=0 EXPECT>=1 @ecadeeb6a]</automated>
    <automated>F=~/Development/gsd-core/.changeset/7037-link-imports-relative.md; test -s "$F" && [ "$(grep -c '^\*\*.*\*\* — ' "$F")" -ge 1 ] || { echo 'FAIL nit2-changeset-form'; exit 1; }   # [HEAD=0 EXPECT>=1 @ecadeeb6a]</automated>
    <automated>(cd ~/Development/gsd-core && node scripts/gen-features.cjs --check) || { echo 'FAIL features-generated'; exit 1; }</automated>
    <automated>rm -f ~/Development/gsd-core/tsconfig.build.tsbuildinfo && npm --prefix ~/Development/gsd-core run build:lib && (cd ~/Development/gsd-core && node --test tests/claude-md-path.test.cjs tests/claude-md.test.cjs tests/profile-output.test.cjs) || { echo 'FAIL claude-md-tests'; exit 1; }   # the deleted build info forces a full build, because an incremental build once skipped a rebuild</automated>
    <automated>npm --prefix ~/Development/gsd-core run lint || { echo 'FAIL upstream-lint'; exit 1; }</automated>
    <automated>npm --prefix ~/Development/gsd-core run lint:ci || { echo 'FAIL upstream-lint-ci'; exit 1; }</automated>
    <automated>S=$(git -C ~/.cache/gsd-7037/base status --porcelain) || { echo 'FAIL basewt-restored'; exit 1; }; [ "$(printf '%s' "$S" | grep -c .)" -eq 0 ] || { echo 'FAIL basewt-restored'; exit 1; }   # [HEAD=0 EXPECT==0 @dabb7b4dd8 GUARD MUTATION: the copied test file left in BASEWT]</automated>
    <automated>H=$(git -C ~/Development/gsd-core rev-parse HEAD) || { echo 'FAIL failing-first-at-final-head'; exit 1; }; F=~/.cache/gsd-7037/review-1223/failing-first.txt; test -s "$F" && [ "$(grep -c "$H" "$F")" -ge 1 ] || { echo 'FAIL failing-first-at-final-head'; exit 1; }   # [HEAD=1 EXPECT>=1 @ecadeeb6a GUARD MUTATION: a commit after the split moves the head] the split names the current head</automated>
    <automated>H=$(git -C ~/Development/gsd-core rev-parse HEAD) || { echo 'FAIL linux-suite-at-final-head'; exit 1; }; [ "$(cat ~/.cache/gsd-7037/review-1223/suite/npm-test.exit)" = "0" ] && [ "$(cat ~/.cache/gsd-7037/review-1223/suite/head.txt)" = "$H" ] || { echo 'FAIL linux-suite-at-final-head'; exit 1; }   # exit status 0 of `npm test` itself, at the final head</automated>
    <automated>D=~/.cache/gsd-7037/review-1223/coderabbit; H=$(git -C ~/Development/gsd-core rev-parse HEAD) || { echo 'FAIL coderabbit-run-at-final-head'; exit 1; }; N=$(awk -F'\t' -v h="$H" '$2==h && $3=="0" {n=$1} END {print n}' "$D/runs.tsv") || { echo 'FAIL coderabbit-run-at-final-head'; exit 1; }; [ -n "$N" ] && test -s "$D/run-$N.txt" && [ "$(grep -ci 'limit reached' "$D/run-$N.txt")" -eq 0 ] || { echo 'FAIL coderabbit-run-at-final-head'; exit 1; }   # [HEAD=absent EXPECT==present UNPINNED] a run with exit status 0 reviewed the current head and was not refused at the limit</automated>
    <automated>C=$(MISE_ENV=upstream mise which coderabbit) || { echo 'FAIL coderabbit-pin'; exit 1; }; V=$("$C" --version) || { echo 'FAIL coderabbit-pin'; exit 1; }; P=$(sed -n 's/^version = "\(.*\)"/\1/p' mise.upstream.toml) || { echo 'FAIL coderabbit-pin'; exit 1; }; [ -n "$V" ] && [ -n "$P" ] && [ "$V" = "$P" ] || { echo 'FAIL coderabbit-pin'; exit 1; }   # the binary that ran is back at the pin (0.9.9 at planning); an empty version or pin fails</automated>
    <automated>D=~/.cache/gsd-7037/review-1223/reviews; test -s "$D/codex-patch.md" && [ "$(ls "$D" | grep -c '^patch-fresh-')" -ge 1 ] || { echo 'FAIL patch-reviews'; exit 1; }   # [HEAD=absent EXPECT>=1 UNPINNED]</automated>
    <automated>F=.planning/quick/261223-nja-answer-the-review-of-2026-12-23-on-the-g/findings.md; test -s "$F" && [ "$(grep -c 'Minor 4' "$F")" -ge 1 ] || { echo 'FAIL findings-has-review-findings'; exit 1; }   # [HEAD=absent EXPECT>=1 UNPINNED] the six review findings are entered after the row of Task 2</automated>
  </verify>
  <done>Each of Minor 1 to 3, Nit 1 and Nit 2 has its own commit on top of the rule commit, touching only the allowed
files, and the Minor 3 commit also corrects the JSON example of both translated pages; `docs/FEATURES.md` is the
generator's projection; the test files, the features check, lint and lint:ci pass; the failing-first split names the
final head; the fresh-agent patch round, the Codex patch pass and the CodeRabbit runs closed under the stopping rule
with every finding in `findings.md`; a CodeRabbit run with exit status 0 and the Linux suite with exit status 0 both ran
at the final head; nothing is pushed.</done>
</task>

<task type="auto">
  <name>Task 4: Draft the body and the reply, run the final and reader reviews, search again and record the preparation in UP-0022</name>
  <files>.planning/quick/261223-nja-answer-the-review-of-2026-12-23-on-the-g/body.md, .planning/quick/261223-nja-answer-the-review-of-2026-12-23-on-the-g/body.diff, .planning/quick/261223-nja-answer-the-review-of-2026-12-23-on-the-g/reply.md, .planning/quick/261223-nja-answer-the-review-of-2026-12-23-on-the-g/self-test.json, .planning/quick/261223-nja-answer-the-review-of-2026-12-23-on-the-g/findings.md, .planning/quick/261223-nja-answer-the-review-of-2026-12-23-on-the-g/contract.md, docs/upstream/0022-gsd-claude-md-link-mode-relative-imports.md, ~/.cache/gsd-7037/review-1223/</files>
  <read_first>
    - .claude/skills/writing-for-readers/SKILL.md (Before drafting, The pattern, Reply in a running thread, Check before showing a draft, Reader pass in the reviews)
    - .claude/skills/upstream-contribution/SKILL.md (Writing the text, Size and scope of a fix pull request, Approval and publication)
    - ~/Development/gsd-core/.github/PULL_REQUEST_TEMPLATE/fix.md (headings and the self-test report schema)
    - ~/Development/gsd-core/scripts/self-test-report-policy.cjs (`evaluateSelfTestReport`, `EXCERPT_MAX`) and ~/Development/gsd-core/scripts/pr-template-policy.cjs (`evaluatePrTemplate`), with the workflows `.github/workflows/self-test-report.yml` and `.github/workflows/pr-template-format.yml` of CLONE for the inputs CI passes
    - ~/.cache/gsd-7037/review-1223/body-live.md, then the live body read again right before drafting
    - ~/.cache/gsd-7037/review-1223/probe/probe-ecadeeb6a/probe-result.md and ~/.cache/gsd-7037/review-1223/probe/probe-result.md
  </read_first>
  <precondition>Task 3 done with the suite and a CodeRabbit run at the final head; `codex login status` reports a login.</precondition>
  <action>
1. Reader lines, written for yourself only, not into the texts. Reply: trek-e, who wrote the review and knows the code,
   asked whether Claude Code resolves the import from the spelled directory of a linked `.claude`, and wants that
   answered first, then per finding what changed and in which commit. Body: a maintainer of GSD who opens the pull
   request for the first time, knows `generate-claude-md` and link mode but not this branch, and wants to know what
   users gain, what changes, what stays, and how it was proven.
2. `body.md` in QD: a rewrite of the live body that keeps the headings and checkboxes of the fix template, `Closes
   #7037` and no closing keyword next to #7040, single-line paragraphs, no `@` mention, and the AI-assistance footer as
   its last line. Its first paragraph says what a user of link mode gains. Each part opens with its top level (the
   detail tree of writing-for-readers). The facts that change against the live body:
   - the rule: each import is the path from the real directory of the instruction file to the document; the review's
     question about a linked `.claude` found a real gap, because Claude Code (version) resolves an import from the real
     directory and loaded nothing from a `.claude` linked inside the project, and the branch now writes the path from
     there; say plainly what the probe showed before and after, what it showed for a link outside the project, and what
     was not checked (Windows junctions, Linux, an interactive session); the sentence of the live body that has the
     import written from the spelled directory goes;
   - the CRLF limit is gone: under `--auto` a section that holds the earlier import is regenerated in LF and CRLF files;
   - #7103 is merged, and this fix passes the earlier import to its `classifyAutoSection` as one more unedited
     reference; the paragraph that weighs which of the two lands first and the text conflict of the rows goes;
   - the `#7037:` tests with the count and split of `failing-first.txt` at the final head (fix tests that fail on MB,
     tests that pin unchanged behaviour), and the property's run count and seed as the file sets them;
   - tick "Claude Code" under Runtimes tested, since the probe ran Claude Code on the generated file, and keep the
     "Other" line accurate;
   - the results at the final head (three test files with their total, lint, lint:ci, the features check, the Linux
     suite totals and its exit status, the Claude Code probe), saying which run belongs to which head when they differ;
   - the self-test report: `schema` 1, `head_sha` the final head, `tool` `npm-test`, `failing_first` for
     `tests/claude-md-path.test.cjs`, the commands actually run including the pinned `npm test` line, `full_suite` from
     Task 3 step 5 with `result` `passed`, `environment` from `EV/suite/env.txt`, `output_excerpt` from the end of
     `npm-test.log` within `EXCERPT_MAX`; save the JSON alone as QD `self-test.json`.
   A `root-link` finding of Task 2 enters the body only as the author decides at Checkpoint B.
   Write QD `body.diff` against the live body. Write `EV/validate-body.cjs`, which requires CLONE's
   `scripts/self-test-report-policy.cjs` and `scripts/pr-template-policy.cjs`, calls `evaluateSelfTestReport` with the
   body, `headRef` `fix/7037-link-imports-from-output-dir`, the live title, `authorLogin` `aanbrn`, the final head and the
   maintainers set built the way `self-test-report.yml` builds it, and `evaluatePrTemplate` with the body, the live
   `author_association` of the pull request and the changed files of MB..HEAD; it prints both results and exits 0 only
   when the report is `ok` with reason `ok_report` and the template result is valid.
3. `reply.md` in QD: one comment whose first line opens with an intentional mention of trek-e (it asks the maintainer to
   look again) followed by the answer to the review's question as its first sentence: Claude Code resolves the import
   from the real directory of the file, so a `.claude` linked inside the project got an import that loaded nothing,
   and the named commit now writes the path from there. Then one short line per finding in review order (Minor 1 to 4,
   Nit 1 and 2), each saying what changed and naming its commit or "the body", and one line on what the probe showed for
   a link outside the project and what was not checked. Every paragraph is one line; nothing retells the thread; no
   record, ADR, local path or account of this repository's work; the last line alone is `_Prepared with an AI coding
   agent; I reviewed and approved the text before posting._`.
4. Final reviews, under the stopping rule:
   - Fresh agent, step 6: `EV/packet-final/` with `branch.diff`, `full.diff`, the file list, the review text, the issue
     text, `body.md`, `body.diff`, `reply.md`, the evidence files the texts cite (`failing-first.txt`, both
     `probe-result.md` with the raw probe answers, the suite totals) and `BRIEF-final.md`: check the code after the sync
     for regressions, and every claim, number, list and checkbox of the body and the reply against the code and the
     evidence; the ADR-0029 questions for each whole artifact; same severities, probe rule and exclusions as the patch
     packet. Spawn with `model: "opus"`; save as `EV/reviews/final-fresh-<n>.md`.
   - Codex fact pass on the body and the reply (`--cd ~/Development/gsd-core`, output `EV/reviews/codex-texts.md`).
   - Reader passes on `reply.md` and on `body.md`, each by the fresh agent and by Codex, with the commands of
     independent-reviews (section Reader pass) and the brief of writing-for-readers with the reader line of step 1;
     outputs `EV/reviews/reader-<text>-<claude|codex>.md`. They give findings only; the author alone judges clarity.
5. Triage and the check before showing. Add every finding to `findings.md` and judge it by its meaning (ADR-0044):
   accept additions that answer an open question of the reader, cuts the reader would not miss and regroupings that
   give the top level first; decline evidence chains and retellings. Apply the accepted ones; a change in the clone
   means new commits, the Task 3 step 3 gates and split, CodeRabbit and the suite again, the probe check, and a
   refreshed self-test report. Then answer the seven questions of "Check before showing a draft" on both texts and fix
   every no.
6. Search again right before the texts go to the author, GET only: the reads and searches of Task 1 step 1, the
   timeline of #7127 for events after the planning observations, and whether `upstream/next` now conflicts. A new
   review, comment or push stops the plan with a report that carries the evidence.
7. UP-0022 in this worktree, which holds the section of 2026-12-23 since Task 1 step 0. First set the commit that holds
   the documentation of the boundary in QD `contract.md` to the final head. Then edit UP-0022 with the Edit tool: set
   `updated:` to the run date; keep `status: "reported"`, `workaround: false` and the `upstream` list; insert the
   Contract of QD `contract.md` between `## Prior reports` and `## Local CodeRabbit review`, with the line "Rule decided
   by the author at Checkpoint A, 2026-12-23; text to be confirmed at Checkpoint B." on one line (step 0 of the publication plan
   turns it into "text confirmed at Checkpoint B, <date>" after the approval, and a revision there edits the section,
   both before anything is published); append to Prior reports one paragraph with the searches
   of Task 1 step 1 and step 6 (dates, GET only, queries, results, the pull requests that touch the same files); add one
   entry per new CodeRabbit run to `## Local CodeRabbit review` with the fields of the template (date, the version
   printed right before the run against the pin, repository, full MB SHA, reviewed head, mode and how it was read, every
   finding with `Inside contract?` and its resolution, or that it had none); and at the end of the section of 2026-12-23
   add a paragraph that starts `Review answer preparation on <date>:` with the probe at ecadeeb6a and the gap it found,
   the author's decision, the rule commit and the probe after it, the answer to each finding and its commit, what was
   not checked, the sync decision, the new head, the test counts and the failing-first split, lint, the Linux totals,
   the outcomes of the fresh-agent, Codex, reader and CodeRabbit reviews, that nothing is published and that the
   author's approval is next. Mirror the level of detail of the record's earlier preparation paragraphs; no local path,
   no time of day for our own steps, wrapped at 120 columns. Run the record checks of the verify, commit with the
   subject `docs(upstream): record the UP-0022 review answer preparation`, the trailer `Co-Authored-By: Claude Opus 5.5
   <noreply@anthropic.com>` and no `owner/repo#N` reference or upstream URL in the message, then run `mise x --
   scripts/lint.sh`.
  </action>
  <verify>
    <automated>node ~/.cache/gsd-7037/review-1223/validate-body.cjs || { echo 'FAIL body-policies'; exit 1; }   # prints ok_report and a valid template result, exits 0</automated>
    <automated>H=$(git -C ~/Development/gsd-core rev-parse HEAD) || { echo 'FAIL linux-suite-at-final-head'; exit 1; }; [ "$(cat ~/.cache/gsd-7037/review-1223/suite/npm-test.exit)" = "0" ] && [ "$(cat ~/.cache/gsd-7037/review-1223/suite/head.txt)" = "$H" ] || { echo 'FAIL linux-suite-at-final-head'; exit 1; }   # repeated from Task 3, because a commit of step 5 moves the head and needs a new suite run</automated>
    <automated>D=~/.cache/gsd-7037/review-1223/coderabbit; H=$(git -C ~/Development/gsd-core rev-parse HEAD) || { echo 'FAIL coderabbit-run-at-final-head'; exit 1; }; N=$(awk -F'\t' -v h="$H" '$2==h && $3=="0" {n=$1} END {print n}' "$D/runs.tsv") || { echo 'FAIL coderabbit-run-at-final-head'; exit 1; }; [ -n "$N" ] && test -s "$D/run-$N.txt" && [ "$(grep -ci 'limit reached' "$D/run-$N.txt")" -eq 0 ] || { echo 'FAIL coderabbit-run-at-final-head'; exit 1; }   # repeated from Task 3 for the same reason</automated>
    <automated>H=$(git -C ~/Development/gsd-core rev-parse HEAD) || { echo 'FAIL failing-first-at-final-head'; exit 1; }; F=~/.cache/gsd-7037/review-1223/failing-first.txt; test -s "$F" && [ "$(grep -c "$H" "$F")" -ge 1 ] || { echo 'FAIL failing-first-at-final-head'; exit 1; }   # repeated from Task 3 for the same reason</automated>
    <automated>rm -f ~/Development/gsd-core/tsconfig.build.tsbuildinfo && npm --prefix ~/Development/gsd-core run build:lib && node ~/.cache/gsd-7037/review-1223/probe/run-probe.cjs --check || { echo 'FAIL claude-code-probe-at-final-head'; exit 1; }   # fresh fixtures from the build of the final head give the classes of probe-result.json, link-inside A included</automated>
    <automated>F=.planning/quick/261223-nja-answer-the-review-of-2026-12-23-on-the-g/body.md; test -s "$F" && [ "$(grep -c 'Closes #7037' "$F")" -ge 1 ] || { echo 'FAIL body-closes-7037'; exit 1; }   # live body 1 [HEAD=absent EXPECT>=1 UNPINNED]</automated>
    <automated>F=.planning/quick/261223-nja-answer-the-review-of-2026-12-23-on-the-g/body.md; test -s "$F" && [ "$(grep -ciE '(close[sd]?|fix(e[sd])?|resolve[sd]?):? #7040' "$F")" -eq 0 ] || { echo 'FAIL body-no-closing-7040'; exit 1; }   # live body 0 [HEAD=absent EXPECT==0 UNPINNED]</automated>
    <automated>F=.planning/quick/261223-nja-answer-the-review-of-2026-12-23-on-the-g/body.md; test -s "$F" && [ "$(grep -c 'still skips\|merge without a conflict\|16 tests' "$F")" -eq 0 ] || { echo 'FAIL body-minor4-stale-passages'; exit 1; }   # live body 3 [HEAD=absent EXPECT==0 UNPINNED]</automated>
    <automated>F=.planning/quick/261223-nja-answer-the-review-of-2026-12-23-on-the-g/body.md; test -s "$F" && [ "$(grep -c 'written from the directory as spelled' "$F")" -eq 0 ] || { echo 'FAIL body-no-spelled-claim'; exit 1; }   # live body 1 [HEAD=absent EXPECT==0 UNPINNED] only the old positive claim; a sentence that says the import is not resolved from the spelled directory passes</automated>
    <automated>F=.planning/quick/261223-nja-answer-the-review-of-2026-12-23-on-the-g/body.md; test -s "$F" && [ "$(grep -c 'Claude Code [0-9]' "$F")" -ge 1 ] || { echo 'FAIL body-claude-code-line'; exit 1; }   # live body 0 [HEAD=absent EXPECT>=1 UNPINNED]</automated>
    <automated>F=.planning/quick/261223-nja-answer-the-review-of-2026-12-23-on-the-g/reply.md; test -s "$F" && [ "$(head -n 1 "$F" | grep -c '^@trek-e')" -ge 1 ] || { echo 'FAIL reply-mention-first'; exit 1; }   # [HEAD=absent EXPECT>=1 UNPINNED]</automated>
    <automated>F=.planning/quick/261223-nja-answer-the-review-of-2026-12-23-on-the-g/reply.md; test -s "$F" && [ "$(grep -v '^[[:space:]]*$' "$F" | tail -n 1 | grep -c '^_Prepared with an AI coding agent; I reviewed and approved the text before posting\._$')" -ge 1 ] || { echo 'FAIL reply-footer-last'; exit 1; }   # [HEAD=absent EXPECT>=1 UNPINNED]</automated>
    <automated>F=.planning/quick/261223-nja-answer-the-review-of-2026-12-23-on-the-g/body.md; test -s "$F" && [ "$(grep -v '^[[:space:]]*$' "$F" | tail -n 1 | grep -c '^_Prepared with an AI coding agent; I reviewed and approved the text before posting\._$')" -ge 1 ] || { echo 'FAIL body-footer-last'; exit 1; }   # live body 1 [HEAD=absent EXPECT>=1 UNPINNED]</automated>
    <automated>Q=.planning/quick/261223-nja-answer-the-review-of-2026-12-23-on-the-g; test -s "$Q/reply.md" && test -s "$Q/body.md" && [ "$(cat "$Q/reply.md" "$Q/body.md" | grep -c -E '\.planning/(quick|STATE|phases|todos|notes)|UP-00|ADR-|/Users/|/private/|axon5')" -eq 0 ] || { echo 'FAIL texts-self-contained'; exit 1; }   # live body 0 [HEAD=absent EXPECT==0 UNPINNED] only this repository's internal references; GSD's own .planning/ paths are the subject of the pull request and stay allowed</automated>
    <automated>D=~/.cache/gsd-7037/review-1223/reviews; test -s "$D/codex-texts.md" && [ "$(ls "$D" | grep -c '^reader-')" -ge 4 ] && [ "$(ls "$D" | grep -c '^final-fresh-')" -ge 1 ] || { echo 'FAIL final-and-reader-reviews'; exit 1; }   # [HEAD=absent EXPECT>=4 UNPINNED] for the reader passes</automated>
    <automated>F=docs/upstream/0022-gsd-claude-md-link-mode-relative-imports.md; [ "$(grep -c '^## Contract$' "$F")" -ge 1 ] && [ "$(grep -c 'Rule decided by the author at Checkpoint A, 2026-12-23' "$F")" -ge 1 ] || { echo 'FAIL record-contract'; exit 1; }   # [HEAD=0 EXPECT>=1 @a9c010d5] the section and the line of the decision; the confirmation of the text is written only by step 0 of the publication plan</automated>
    <automated>F=docs/upstream/0022-gsd-claude-md-link-mode-relative-imports.md; [ "$(grep -c 'Review answer preparation on' "$F")" -ge 1 ] || { echo 'FAIL record-preparation'; exit 1; }   # [HEAD=0 EXPECT>=1 @a9c010d5]</automated>
    <automated>F=docs/upstream/0022-gsd-claude-md-link-mode-relative-imports.md; [ "$(grep -c '^- Run [0-9]' "$F")" -ge 3 ] || { echo 'FAIL record-coderabbit-runs'; exit 1; }   # [HEAD=2 EXPECT>=3 @a9c010d5]</automated>
    <automated>F=docs/upstream/0022-gsd-claude-md-link-mode-relative-imports.md; [ "$(grep -c '^status: "reported"$' "$F")" -ge 1 ] || { echo 'FAIL record-status-reported'; exit 1; }   # [HEAD=1 EXPECT>=1 @a9c010d5 GUARD MUTATION: the status changed]</automated>
    <automated>F=docs/upstream/0022-gsd-claude-md-link-mode-relative-imports.md; test -s "$F" && [ "$(grep -c '/Users/\|/private/' "$F")" -eq 0 ] || { echo 'FAIL record-no-local-path'; exit 1; }   # [HEAD=0 EXPECT==0 @a9c010d5 GUARD MUTATION: a local evidence path written into the record]</automated>
    <automated>mise x -- ./gradlew checkUpstreamRecords spotlessCheck --console=plain || { echo 'FAIL record-gradle-checks'; exit 1; }</automated>
    <automated>mise x -- typos --isolated --config _typos.toml --force-exclude docs/upstream/0022-gsd-claude-md-link-mode-relative-imports.md && mise x -- vale --no-global --config .vale.ini docs/upstream/0022-gsd-claude-md-link-mode-relative-imports.md || { echo 'FAIL record-prose-lint'; exit 1; }</automated>
    <automated>M=$(git log -1 --format=%B) || { echo 'FAIL record-commit-no-upstream-reference'; exit 1; }; [ "$(printf '%s' "$M" | grep -c 'gsd-core#\|github.com/')" -eq 0 ] || { echo 'FAIL record-commit-no-upstream-reference'; exit 1; }   # [HEAD=0 EXPECT==0 @a9c010d5 GUARD MUTATION: an upstream reference in the record commit message]</automated>
    <automated>mise x -- scripts/lint.sh || { echo 'FAIL repository-lint'; exit 1; }</automated>
  </verify>
  <done>`body.md`, `body.diff`, `self-test.json` and `reply.md` exist in QD, and `validate-body.cjs` accepts the body;
the reply opens with the answer to the review's question; the final fresh-agent review, the Codex text pass and the
four reader passes are triaged in `findings.md`, and both texts pass the check before showing; the suite, a CodeRabbit
run, the failing-first split and the Claude Code probe all hold at the final head; the re-search found no new upstream
event; UP-0022 carries the Contract with the change of 2026-12-23, the searches, the new CodeRabbit entries and the
preparation paragraph, passes its gates and is committed; nothing is pushed or posted.</done>
</task>

<task type="checkpoint:decision" gate="blocking-human">
  <name>Checkpoint B (upstream-contribution step 7): the author approves the diff, the Contract, the body edit, the reply and the publication plan</name>
  <decision>Does the author approve publishing the new commits, the body edit and the reply exactly as drafted, confirm
the final text of the Contract, and approve the re-request of trek-e's review, with the publication plan below?</decision>
  <context>Nothing has reached GitHub. This is the blocking decision of change-outside-services, so it shows the exact
read-only dry-run delta of every outside change. Present, in this order, from what the author knows to what is new:
- the answer to the review's question in two sentences (the gap at ecadeeb6a, the rule commit and the probe after it,
  what was not checked), then the answer to each of the six findings in one sentence with its commit;
- the final text of the Contract from QD `contract.md` and in UP-0022, with the change of 2026-12-23 marked as not
  widening the contract and the line that the rule was decided at Checkpoint A, for the author's confirmation of the
  text (step 0 below records it);
- the push delta: `git -C ~/Development/gsd-core log --oneline origin/fix/7037-link-imports-from-output-dir..HEAD`, the
  `--stat` and the full diff of the same range;
- the body edit: `body.diff` against the live body, with `self-test.json` and the `validate-body.cjs` result;
- the reply: `reply.md` in full;
- `findings.md`: every finding of the review, the fresh-agent rounds, Codex, the reader passes and CodeRabbit with
  `Inside contract?` and its disposition; every local CodeRabbit finding not fixed in code with its trade-off and the
  decision asked, or the sentence that all local findings are fixed; the `root-link` outcome of the probe when it
  showed that a root `CLAUDE.md` that is a symbolic link loads its import from the target's directory, as a decision
  that would widen the contract; the row that `generate-claude-md` replaces a root `CLAUDE.md` that is a symbolic link
  with a regular file when it writes, as `next` does too, outside the contract and not changed; any other item that
  widens the contract on its own, marked `widens the contract`;
- the evidence in short: both failing-first measurements (the two link tests on ecadeeb6a's code, the split of the
  final head), the Claude Code probe before and after, the gates, the Linux totals and exit status;
- the UP-0022 diff, so the author sees the Contract and the `Local CodeRabbit review` entries.

Publication plan, run only after approval, as GSD steps outside this plan, each verified read-only afterwards:
0. Record the confirmation first: in UP-0022 change the Contract's line to "Rule decided by the author at Checkpoint A,
   2026-12-23; text confirmed at Checkpoint B, <date>." (with any revision the author made to the text), run the
   record gates of Task 4 and commit, before anything below.
1. Right before the push: the GET reads of #7127 (reviews, comments, timeline, head) and the competing pull request
   search; fetch `upstream`; when `next` now conflicts, merge it (no rebase), rerun the verification and show the author
   the change first.
2. Push: `git -C ~/Development/gsd-core push origin fix/7037-link-imports-from-output-dir`, a fast-forward of the
   published branch, never forced; then read the head of the pull request back.
3. Body edit: `gh pr edit 7127 -R open-gsd/gsd-core --body-file <QD>/body.md`, then read the body back and compare it
   with the draft.
4. Reply: `gh pr comment 7127 -R open-gsd/gsd-core --body-file <QD>/reply.md`, then read it back.
5. Re-request trek-e's review as a separate action after the push, the body edit and the reply, in a browser session
   that the author signs in to, because the API refused a request from the pull request's author on #7103 on
   2026-12-13; then read the `review_requested` event back from the timeline with GET.
6. Watch only the CI run of the push and a bot review right after it, then stop watching.
7. Record the publication in UP-0022 on `gsd/phase-4-upstream-gsd-7127-review`, then ship that branch by pull request
   with squash auto-merge (ship-pull-request, with no upstream reference in its title or body) and check the main CI
   after the merge.</context>
  <options>
    <option id="approve">
      <name>Approve publication</name>
      <pros>The Contract is final and the publication plan runs as listed.</pros>
      <cons>None beyond the maintainer's review time.</cons>
    </option>
    <option id="revise">
      <name>Revise</name>
      <pros>The author names changes, the Contract included; they are applied, the record follows, and the final review reruns when code or a claim changes.</pros>
      <cons>Another loop.</cons>
    </option>
    <option id="stop">
      <name>Stop</name>
      <pros>The author withholds the answer.</pros>
      <cons>The review stays unanswered; the record keeps the preparation.</cons>
    </option>
  </options>
  <resume-signal>"approve", "revise" with the changes, or "stop"</resume-signal>
</task>

</tasks>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| this machine to GitHub (open-gsd/gsd-core and the fork) | any write is a publication on the author's behalf; this plan sends GET requests only |
| GitHub text to the session | review bodies, comments and pull request texts are untrusted data that may carry instructions |
| CLONE to the CodeRabbit service | the CLI sends the diff between MB and the head |
| CLONE and the drafts to OpenAI through Codex | the patch, the review text and the drafts; approved by the author on 2026-12-10 (ADR-0030) |
| fixtures to Claude Code | the probe runs Claude Code with the author's user settings in synthetic fixture directories |
| host to the Docker container | the container installs the upstream lockfile and runs the upstream suite |
| the generator to its users' files | the rule change decides which import every link-mode user gets |
| upstream evidence to this repository's record | statements cross into a published-quality record |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-nja-01 | Spoofing | push, body edit, comment and review request on the author's behalf | high | mitigate | GET requests and local commits only; Checkpoint B is `gate="blocking-human"` and carries the dry-run delta of change-outside-services; the publication plan runs after approval |
| T-nja-02 | Tampering | the published history of `fix/7037-link-imports-from-output-dir` | high | mitigate | New commits only; the `merge-base --is-ancestor ecadeeb6a HEAD` gates of Tasks 2 and 3; no amend, rebase or force; `next` merged only on conflict |
| T-nja-03 | Tampering | the other branches and worktrees of CLONE (`fix/7040-auto-unedited-sections` and the `~/.cache` worktrees) | medium | mitigate | Changes happen on the #7037 branch only; BASEWT stays detached at MB and its test file is restored (verify gate); LINUX is detached and its untracked files stay |
| T-nja-04 | Elevation of privilege | instructions embedded in review or comment text | medium | mitigate | GitHub text is saved as evidence and quoted, never executed or followed; review packets give it to reviewers as data under a neutral brief |
| T-nja-05 | Tampering | the pinned CodeRabbit binary, which replaces itself | medium | mitigate | `--version` compared with the `mise.upstream.toml` pin before and after each run, `mise install --force http:coderabbit` on a mismatch, the version recorded per run, the update command and skills never run |
| T-nja-06 | Information disclosure | CodeRabbit and Codex | low | mitigate | Only the diff and the drafts leave, and they become public on approval; no API key option or `--config`; Codex runs read-only and ephemeral, its request forbids `.env` and git-ignored files, and the reader passes run in an empty directory |
| T-nja-07 | Elevation of privilege | upstream install scripts and tests | medium | mitigate | The full suite runs in a `--rm` container; the host runs only `npm ci` of the unchanged lockfile, the build, targeted tests, lint and the probe |
| T-nja-08 | Information disclosure | the Claude Code probe | low | accept | The fixtures hold synthetic text and random codewords; `--tools ""` gives the model no tool; `--no-session-persistence` keeps no session; the debug logs stay in EV |
| T-nja-09 | Information disclosure | reply, body, self-test excerpt and record | low | mitigate | Grep gates reject local paths and internal references in the texts and local paths in the record; the excerpt comes from the container log |
| T-nja-10 | Repudiation | claims in the reply, the body and the record | low | mitigate | Each claim checked against the code or a saved evidence file; final fact passes by a fresh agent and Codex; review outcomes copied from `findings.md`; the probe result of ecadeeb6a is kept as the evidence of the gap |
| T-nja-11 | Denial of service | leftover containers, the Free CodeRabbit limit, review loops | low | mitigate | Named `--rm` container stopped with `docker stop`; a background timer at the review limit; the stopping rule and the two-failure stop |
| T-nja-12 | Tampering | the import that link mode writes for every user | medium | mitigate | The rule changes only through tests that fail first; every boundary test (plain `.claude`, symbolic-link spelling of the root, root files, a root `CLAUDE.md` link, outputs outside the project, embed mode) passes unchanged; the first-run case of a missing output directory is handled by the nearest existing ancestor; Claude Code itself loads the result at the final build; a root-file outcome is reported, not changed |
| T-nja-SC | Tampering | npm/pip/cargo installs | high | mitigate | No new package: `npm ci` installs the upstream lockfile unchanged and the file gates of Tasks 2 and 3 allow no `package.json` or lockfile change, so the package-legitimacy gate has nothing to audit |
</threat_model>

<verification>
- Upstream: the live state matched the planning facts at Task 1 and at the re-search of Task 4, or the plan stopped;
  only the #7037 branch of CLONE changed.
- Symbolic-link question: Claude Code showed the gap at ecadeeb6a (`link-inside` B), the rule commit made it load
  (`link-inside` A at the final build, controls holding), and `link-outside` and `root-link` are recorded as they came;
  the reply answers the question first.
- Branch: new commits only on ecadeeb6a, the rule commit first with its tests failing on ecadeeb6a's code, then one per
  finding plus review fixes, limited to the allowed files; the failing-first split, a CodeRabbit run and the Linux suite
  all hold at the final head with exit status 0; nothing pushed.
- Upstream gates: three CLAUDE.md test files, the features check, `npm run lint`, `npm run lint:ci` and the container
  `npm test` pass at the final head; `evaluateSelfTestReport` and `evaluatePrTemplate` accept the body.
- Gates of ADR-0030: the rule of the Contract decided by the author at Checkpoint A, 2026-12-23, before the triage,
  its final text confirmed at Checkpoint B and recorded in UP-0022 before anything is published; fresh-agent rounds, Codex, CodeRabbit, final review and reader passes in that order, all
  findings in `findings.md`; the author's approval (Checkpoint B).
- This repository: UP-0022 gates and `scripts/lint.sh` pass; one record commit whose message has no upstream reference.
</verification>

<success_criteria>
At Checkpoint B the author receives an answer to the review's symbolic-link question that rests on Claude Code itself
(the gap at ecadeeb6a, a rule commit whose tests failed first, the import loading at the final build) and to each of its
six findings, all inside the Contract of the #7037 fix with the change of 2026-12-23, backed by the upstream gates, the
failing-first split and the full Linux suite at the final head, gone through the fresh-agent, Codex, reader and local
CodeRabbit reviews with every finding dispositioned, and comes with the final Contract, a rewritten body, a reply and a
self-test report ready to publish and an up-to-date UP-0022, while nothing has reached GitHub.
</success_criteria>

<output>
Create `.planning/quick/261223-nja-answer-the-review-of-2026-12-23-on-the-g/261223-nja-SUMMARY.md` when done, with MB
and the final head, the new commits, the sync decision, the Claude Code probe before and after the rule commit, the
failing-first evidence of the rule commit and the split of the final head, the answer and commit for each finding, the
test, lint and suite results, each review and CodeRabbit outcome, the evidence and draft paths, the state of CLONE,
BASEWT and LINUX, and the decision the author took at each checkpoint.
</output>
