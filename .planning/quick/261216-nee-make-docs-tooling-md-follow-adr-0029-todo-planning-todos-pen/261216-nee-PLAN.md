---
phase: quick-261216-nee
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - docs/tooling.md
  - scripts/lint.sh
  - .github/workflows/ci.yml
  - .planning/todos/completed/2026-12-14-make-docs-tooling-md-follow-adr-0029.md
  - .planning/todos/completed/2026-12-14-make-adr-0011-follow-adr-0029.md
  - .planning/quick/261216-nee-make-docs-tooling-md-follow-adr-0029-todo-planning-todos-pen/261216-nee-SUMMARY.md
files_deleted:
  - .planning/todos/pending/2026-12-14-make-docs-tooling-md-follow-adr-0029.md
  - .planning/todos/pending/2026-12-14-make-adr-0011-follow-adr-0029.md
autonomous: true
requirements: [TOOL-01, TOOL-03]

estimate:
  tokens: 60000
  raw_tokens: 120000
  tasks: 3
  confidence: high

must_haves:
  truths:
    - "Every decision, reason, rejected option, approval or rule that `docs/tooling.md` restated is replaced by a citation of its current owner (D-A1, D-A2): ADR-0030 to ADR-0043 where the decision now lives there, ADR-0004, ADR-0014, ADR-0018, ADR-0019, ADR-0028 and ADR-0029 for what they still own, the Build Rules of `.claude/CLAUDE.md` for the shell-test rule, the Update section of the DCB skill's README for its update steps, the reconcile-knowledge skill (named in plain text) for its procedure, and ADR-0044 as a plain ID for the meaning criterion and findings-only clarity"
    - "The page keeps every command, step, inventory, tool table row and check description, including the doctor check inventory and its `--ci` list, the lint fallbacks and invocations, the compiler-error causes, the review criteria, the survey verdicts, the Codex setup and the Kotlin backend update steps; every heading stays, so the section names that other files cite still resolve"
    - "Every in-repository anchor link of the page resolves; the three anchors into ADR-0018 that ADR-0035 took over point at headings of ADR-0035"
    - "The doctor section cites ADR-0034 for the diagnose-only rules and the one-implementation rule; the behaviour that one run reports every check is a rule that belongs in ADR-0034 and is recorded as finding F-1, and the last call of `./gradlew doctor` with `--continue` is usage that stays (D-A5)"
    - "The header and help text of `scripts/lint.sh` and the comment above the zizmor step of the Lint job in `.github/workflows/ci.yml` state only facts about their own block and cite ADR-0036 for the decision and its reason; `scripts/test-lint.sh` passes and the Lint job still names the job token once (D-A7)"
    - "No new link of the page (Markdown link, path code span, skill-name code span or `.claude/skills/<name>` path) points at an artifact that links back to the page, so `link-cycles` reports no cycle (D-A3); the page has no Markdown link to ADR-0044 (D-A4)"
    - "Both todos are in `.planning/todos/completed/` with an Outcome note and gone from `.planning/todos/pending/`; the SUMMARY holds the decisions, the citation inventory, the findings (F-1 and any owner gap), the ADR-0029 review of the three edited files and the notes for the orchestrator"
    - "Only the files of `files_modified` and `files_deleted` change: no ADR, skill, other script, other workflow or `.claude/CLAUDE.md`; Prettier, Vale, typos, link-cycles, latin-script, `checkToolingInventory`, `spotlessCheck`, `scripts/test-lint.sh` and the full `scripts/lint.sh` pass on the committed tree"
  artifacts:
    - path: "docs/tooling.md"
      provides: "The tool inventory with usage and check descriptions; every decision cited at its owner"
      contains: "adr/0035-detekt-rule-set-and-stale-suppression-gate.md#"
    - path: "scripts/lint.sh"
      provides: "A header and help text with facts about the script only, citing ADR-0036"
      contains: "ADR-0036"
    - path: ".github/workflows/ci.yml"
      provides: "A Lint job comment with facts about its steps only, citing ADR-0036"
      contains: "ADR-0036"
    - path: ".planning/todos/completed/2026-12-14-make-docs-tooling-md-follow-adr-0029.md"
      provides: "The closed todo with its Outcome note"
      contains: "## Outcome"
    - path: ".planning/todos/completed/2026-12-14-make-adr-0011-follow-adr-0029.md"
      provides: "The closed todo with its Outcome note and the decision on the two doctor behaviours"
      contains: "## Outcome"
    - path: ".planning/quick/261216-nee-make-docs-tooling-md-follow-adr-0029-todo-planning-todos-pen/261216-nee-SUMMARY.md"
      provides: "Decisions, citation inventory, findings, ADR-0029 review, notes for the orchestrator and verification"
      contains: "## Citation inventory"
  key_links:
    - from: "docs/tooling.md"
      to: "docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md"
      via: "the detekt paragraphs of section Tools and the suppression bullets of section Qodana link its headings Overlap with Qodana, Rules that repeat compiler warnings, Active rules and Stale suppressions"
    - from: "docs/tooling.md"
      to: "docs/adr/0034-doctor-diagnoses-the-environment.md"
      via: "section Environment check (doctor) cites it for the diagnose-only rules and D-48"
    - from: "docs/tooling.md"
      to: ".claude/CLAUDE.md"
      via: "the Shell tests bullet of section Lint cites the shell-test rule in its Build Rules"
    - from: "docs/tooling.md"
      to: "docs/adr/0030-upstream-publication-after-reviews-and-approval.md"
      via: "sections Reviews and Upstream pull request review cite its section Reviews for the upstream-only review rules and the local CodeRabbit rules"
    - from: "docs/tooling.md"
      to: "docs/adr/0032-knowledge-reconciliation-before-a-phase-ships.md"
      via: "section Knowledge reconciliation cites it for what runs and when and how a checkout installs it"
    - from: ".github/workflows/ci.yml"
      to: "docs/adr/0036-one-lint-script-for-local-and-ci-runs.md"
      via: "the comment above the zizmor step cites the plain ID for the two-step shape and the token placement"
---

<objective>
Make `docs/tooling.md` follow ADR-0029 and close two todos: `2026-12-14-make-docs-tooling-md-follow-adr-0029.md`
(with its appended section of quick task 261216-gi1) and the remaining Rule 2 item of
`2026-12-14-make-adr-0011-follow-adr-0029.md`.

Purpose: the page is the repository's tool inventory, but it also restates decisions whose owners are ADRs, a project
rule or a skill. A restated decision drifts from its owner (three anchors already point at sections that moved from
ADR-0018 to ADR-0035), and a reader cannot tell which text binds. After this plan the page says what each tool and
check is, where it is pinned, and how to install, run, update and fix it, and it cites the owner of every decision.

Output: `docs/tooling.md` with citations instead of restatements and with every anchor resolving; comment-only edits of
the governed `scripts/lint.sh` and `.github/workflows/ci.yml` that the gi1 section of the todo names; both todos closed
with Outcome notes; a SUMMARY with the citation inventory, the findings and the ADR-0029 review.

Decisions D-A1 to D-A11 below implement the catalog row: replace restatements with owner citations (D-A1, D-A2), keep
usage and commands (D-A1), fix the anchors into ADR-0035 (D-A2), decide the two doctor behaviours without editing an
ADR (D-A5), cite ADR-0044 by plain ID (D-A4), close both todos and apply the review question of ADR-0029 (Task 3).
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
Required reading before Task 1: `.planning/STATE.md`, `./.claude/CLAUDE.md` (Build Rules, Agent Git Workflow, Working
Rules), `.claude/skills/writing-for-readers/SKILL.md` (every sentence of the page is read by people) and
`.claude/skills/verify-touched-modules/SKILL.md`. Read both todos in full, every appended section included:
`.planning/todos/pending/2026-12-14-make-docs-tooling-md-follow-adr-0029.md` and
`.planning/todos/pending/2026-12-14-make-adr-0011-follow-adr-0029.md`. Read ADR-0029
(`docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md`) lines 56-200: the four rules, the section
Choosing the direction of a link, and the Confirmation with the three review questions.

## Task sizing

`docs/tooling.md` has 1305 lines at the base `650839f6`, too long to rewrite reliably in one pass. The three tasks split
it by headings, and each task reads only its own range plus the owner sections named in its `read_first`:

- Task 1: from the top to the line before `## Prose and spelling` (HEAD lines 1-488), plus the two governed comments.
- Task 2: from `## Prose and spelling` to the line before `## Tracked Claude Code files` (HEAD lines 489-1005).
- Task 3: from `## Tracked Claude Code files` to the end (HEAD lines 1006-1305), then the todos, the SUMMARY and the
  full verification.

Read each range once, in parts of at most about 250 lines, and edit it section by section. Commit after each task, so a
later task starts from a committed tree. When the context left cannot finish a task, stop after the last committed
section and report how far the task got; never shorten a section, skip a gate or leave a restatement in place to fit.

## Facts gathered at planning time (base `650839f6`)

- Prettier 3.10.2 (`prettier` in `gradle/libs.versions.toml`) passes on the page at HEAD, and so do the lint steps
  `vale typos link-cycles latin-script` ("117 dependencies from 194 links between 72 artifacts, no cycle"). Prettier
  keeps prose line breaks (`proseWrap: preserve`), so wrap new prose by hand at 120 columns like the text around it.
  Vale lints `docs/**/*.md` with the Google and Courses styles: British spelling, no first person, no future tense, no
  Latin abbreviations.
- Dangling anchors at HEAD, all three in the detekt paragraphs of section Tools (HEAD lines 158-171), each pointing into
  `adr/0018-qodana-profile-and-axon-framework-plugin.md` at a section that moved to ADR-0035: `#duplicates-the-same-defect-in-both-tools-42-rules`
  (now `#duplicates-the-same-defect-in-both-tools-51-rules` in ADR-0035, with the decision in `#overlap-with-qodana`),
  `#detekt-200-alpha7` (now `#active-rules`) and `#compiler-warnings-in-build-logic` (now
  `#rules-that-repeat-compiler-warnings`). The link `#pinned-claude-code-settings-schema` into ADR-0018 is valid.
- Headings of the owners, with their anchors: ADR-0035 `#active-rules`, `#rules-that-repeat-compiler-warnings`,
  `#overlap-with-qodana`, `#stale-suppressions`; ADR-0033 `#which-runs-execute-the-suite`, `#the-lanes`,
  `#the-dependency-caches`, `#the-hang-diagnostics`; ADR-0030 `#reviews` (bold bullets inside it: Fresh agent, Codex
  second opinion, Local CodeRabbit review, The CodeRabbit CLI and its version, Local CodeRabbit findings, Findings judged
  by their meaning, Clarity confirmed by the author alone); ADR-0032 `#what-runs-and-when`,
  `#how-a-checkout-installs-it`; ADR-0034 `#decision-outcome` (bold bullets Entry point, One implementation per check
  (D-48), Diagnose only, Another tool's state file, `--ci` mode); ADR-0036, ADR-0037, ADR-0019 and ADR-0028
  `#decision-outcome`; ADR-0029 `#choosing-the-direction-of-a-link`; ADR-0043 `#exit`; ADR-0018 `#the-profile`,
  `#one-mechanism-per-annotation`, `#the-guard-and-the-ide`, `#gradle-version-freshness`,
  `#pinned-claude-code-settings-schema`; ADR-0014 sections Skills (D-40), Vendored skill, Vendored Kotlin backend
  skills, MCP servers (D-42) and Tracked files (D-39). A link to a bold bullet names the bullet in the text and links
  the heading above it.
- ADR-0035 owns the SAM-with-receiver coding rule (lines 186-187), the rule that a site both tools report needs both
  ids (line 208) and the overlap decision; it delegates to the page how to list the compiler errors (line 193) and the
  module-build-script gap (line 259).
- ADR-0034 (91 lines) states Diagnose only (statuses with the fix, non-zero exit on a fail, installs, updates, starts and
  deletes nothing, never prints a secret, no `--fix`) and D-48, and its More Information names D-27 to D-29 and D-48.
  It does not state that one run reports every check. D-28 in
  `.planning/phases/02-runtime-infrastructure-dcb-spikes/02-CONTEXT.md` does ("It runs every check and reports each as
  ok, warn or fail"), and so does the governed header of `scripts/doctor.sh` (TOOL-03, D-27). The script calls
  `./gradlew doctor --continue --console=plain` last (`check_gradle`, lines 1033-1055).
- ADR-0004 lines 410-470 own the Codex decision (why Codex, model and effort, AGENTS.md rules, the author's approval of
  2026-12-10, the consent check, the read-only sandbox and the residual risk); they name the page as the list of every
  review mechanism and as the home of the Codex setup and the second-opinion command. The page owns the review
  criteria and the survey verdicts of the skills (ADR-0014, More Information; settled by quick task 261216-k8y), the
  Codex setup (261216-anp), the living doctor inventory (261216-anr), the choice of the Claude review model
  (261214-nzr) and the lint fallbacks and invocations (ADR-0036 links `docs/tooling.md#lint` for them).
- The shell-test rule (start every repository script with `env -i` and an explicit allowlist, never an inherited
  environment, because a runner exports `GITHUB_*` variables) is owned by the Build Rules of `.claude/CLAUDE.md`
  (line 493); no ADR states it. The page's Shell tests bullet (HEAD lines 384-412) restates it with its reason and an
  anecdote, and also describes the check (decoys, `BASH_ENV` hook, `inherited environment:` lines, limits, one-test
  runs, the test-lint fixtures) and the details of a valid allowlist, which no other artifact states.
- `.planning/PROJECT.md`, section Constraints, owns the language constraint; the generated Project section of
  `.claude/CLAUDE.md` copies it (ADR-0028). The Latin script bullet of section Lint cites the generated copy.
- ADR-0041 line 53 makes the configuration and launchers of the required jobs governed paths, and its rule 3 (lines
  63-70, `NEVER_EXEMPT_PATHS`) keeps `governance/gsd-version` and the Axon Framework plugin pin out of the
  `renovate[bot]` exemption, with the reason for the GSD pin.
- ADR-0037 owns the three ruleset settings with their reasons, the apply command and the Scorecard tier reasoning.
- The Update section of `.claude/skills/dynamic-consistency-boundaries/README.md` owns the update steps and cadence of
  the vendored DCB skill (ADR-0014 cites it since 261216-k8y).
- Link-cycle hazards. These artifacts link to the page, so the page must not link to them: the skills
  `reconcile-knowledge`, `orchestrate-gsd` and `upstream-contribution`. The page already links `.claude/CLAUDE.md`,
  `config/vale/README.md`, `docs/templates/upstream-record.md` and the writing-for-readers skill, none of which links
  back; links to ADRs never form a cycle, because the step ignores the links out of a record. A code span that holds
  only a skill name, a `.claude/skills/<name>` path and a path code span ending in `.md` count as links; a name in
  plain text does not.
- `checkToolingInventory` (`courses.governance.gradle.kts` line 97) compares the tool table of the page with
  `mise.toml`. `DetektCompilerErrorGate` tells a failing build that the page names the known causes of detekt compiler
  errors. Other files cite page sections by name ("Reviews", "Knowledge reconciliation", "GSD updates", "Notes",
  "Review criteria", "Kotlin backend skills", "Vendored skills", "Upstream pull request review", "Lint"), so every
  heading stays.
- Governed paths (`governance/governed-paths.txt`): `scripts/lint.sh` and `.github/**` are governed;
  `docs/tooling.md` and `.planning/todos` are not. `scripts/lint.sh` prints its header as `--help`
  (`sed -n '2,/^set -euo/p'`); `scripts/test-lint.sh` asserts only `Usage: lint\.sh` there, counts
  `github\.token` in the Lint job (`awk '/^  lint:/,/^  doctor:/'`) and expects exactly 1, and its `workflow_step`
  helper stops at a line starting `      - ` or a blank line, so the comment block above the zizmor step must stay a
  contiguous run of `      #` lines.
- The full `mise x -- scripts/lint.sh` takes about 10 minutes; its `shell-tests` step alone took 409 s at HEAD.
- The pending todo `2026-12-16-move-the-action-sha-pinning-rule-out-of-adr-0001.md` owns the ADR-0001 pinning link of
  section Notes (HEAD line 1244).

## Decisions taken at planning

- D-A1 (what stays, what is cited). A sentence stays when it says what a tool or check is, reads, prints or fails on,
  how to install, run, update or fix it, or lists an inventory the page owns (see Facts). A sentence or clause is
  replaced by a citation of its owner when it states which option the project chose, the reason for a choice, a
  rejected option, an approval, or a rule that people or tools must follow, and an owner states it. A usage sentence
  that depends on a rule stays and cites the rule's owner ("a change needs the `governance-approved` label (ADR-0041)").
  A citation names the rule in a few words and its owner; it never repeats the rule's details, reasons, examples or
  exceptions. A rule that no owner states and no todo assigns stays where it is and becomes a finding in the SUMMARY.
- D-A2 (owner map). The section table below is binding for the owner of each restated decision. Cite an ADR with a
  Markdown link `[ADR-00NN](adr/00NN-<slug>.md#<heading>)` at its first citation in a section and with the plain ID
  after that, the form the page already uses.
- D-A3 (no new cycle). Never link the skills `reconcile-knowledge`, `orchestrate-gsd` or `upstream-contribution`: name
  them in plain text, without a code span and without their `.claude/skills/` path. The `link-cycles` step is the check.
- D-A4 (ADR-0044). Sibling item 261216-ned creates ADR-0044 by moving the bullets Findings judged by their meaning and
  Clarity confirmed by the author alone out of ADR-0030. Cite those two rules as the plain ID ADR-0044, never as a link,
  because the file does not exist in this worktree. Read their current text in ADR-0030 lines 183-200. Everything else
  of ADR-0030 section Reviews stays ADR-0030's, including the brief of a fact pass on an upstream issue draft and the
  rule that a finding on an upstream text is fixed or answered with a reason.
- D-A5 (the two doctor behaviours, the remaining Rule 2 item of the ADR-0011 todo). Behaviour 1, one run reports every
  check instead of stopping at the first failure: a rule. D-28 states it and ADR-0034 cites D-28 but omits it, so it is
  finding F-1 for ADR-0034 (its Diagnose only bullet should say it). No ADR is edited here. The page keeps it as one
  short description of what a run shows, citing ADR-0034. Behaviour 2, the script calls `./gradlew doctor` last with
  `--continue`, so every failing task prints its own fix: usage, the way the script applies D-28 and D-48 to the
  Gradle checks; it stays on the page.
- D-A6 (shell-test rule). Its owner is the Build Rules of `.claude/CLAUDE.md`. The page cites it there and keeps the
  description of the check and the details of a valid allowlist (D-A1). `.claude/CLAUDE.md` is not edited.
- D-A7 (governed comments, from the gi1 section of the todo). Edit `scripts/lint.sh` and `.github/workflows/ci.yml`
  with the Edit tool only, comments and help text only, no code line. Each keeps the facts about its own block and
  cites ADR-0036 for the two-step shape of the Lint job, the token placement and the reason for one shared script.
  Write no literal job-token expression into a comment. The pull request needs the `governance-approved` label.
- D-A8 (Rule 1). The page has one purpose: the tools the repository uses, where each is pinned, how to install, run and
  update it, and what its check does. The lead says so in one sentence. After the Rule 2 replacements the sections
  Reviews, Knowledge reconciliation, Claude Code skills and Upstream pull request review hold only tool usage, setup,
  checks and the lists that ADR-0004 and ADR-0014 assign to the page, so no section moves to a new page and no heading
  changes. Upstream test suites stays: it says how to run an upstream tool in its clone.
- D-A9 (out of scope). No ADR, skill, `.claude/CLAUDE.md`, `scripts/doctor.sh` or other file is edited. The ADR-0001
  pinning link of section Notes stays for its own todo. Observations outside the page (the Security policy and
  Contributing guide bullets describe texts held elsewhere; the repository has no anchor check) go to the SUMMARY.
- D-A10 (writing). Write for a developer who opens the page to use a tool: the citation sits where the reader needs the
  rule, in a short clause, and the usage around it reads on without it. Follow `writing-for-readers`. Keep British
  spelling and the page's citation forms.
- D-A11 (commits). Executor commits start with `docs(261216-nee):`. The todo moves use plain `git mv` and `git commit`
  (UP-0033). Leave the SUMMARY uncommitted.

## Owner map (HEAD line numbers of `docs/tooling.md`)

| Section and lines | Restated decision | Owner to cite | What stays |
| --- | --- | --- | --- |
| Lead, 3 | "pins every tool" as the page's purpose | — (D-A8) | One sentence of purpose |
| Tools table, 88 | CodeRabbit CLI row cites the old upstream record | ADR-0030 | The row |
| Tools, 96-106 | Which runs execute the TestKit suite, the lanes, the caches | ADR-0033 | Commands, homes, artifact names |
| Tools, 139-156 | — | — | Compiler-error gate and its known causes |
| Tools, 158-171 | Overlap with Qodana; the four compiler-duplicate rules stay | ADR-0035 `#overlap-with-qodana`, `#rules-that-repeat-compiler-warnings`, `#active-rules` | What a developer meets: a defect both gates report, fixed once at its cause |
| Tools, 173-192 | The SAM-with-receiver coding rule | ADR-0035 `#rules-that-repeat-compiler-warnings` (its lines 186-187) | `detektPrecompiledScripts`, the gate copy, listing compiler errors |
| Tools, 194-212 | Why the gate works by mutation | ADR-0035 `#stale-suppressions` | Task names, what each does, report form, timings, how to run |
| Qodana, 239-253 | Profile deviations and reasons; one mechanism per annotation | ADR-0018 `#the-profile`, `#one-mechanism-per-annotation` | What the gate runs and reports |
| Qodana, 257 | The plugin pin never takes the Renovate exemption | ADR-0041 (rule 3) | The update steps |
| Qodana, 259-282 | Settings schema and IDE parity choices | ADR-0018 `#pinned-claude-code-settings-schema`, `#the-guard-and-the-ide` | The update and import steps |
| Qodana, 289-314 | Exclude-list rule for new modules; overlap kept; suppression policy and the two-id rule | ADR-0018 (exclusions), ADR-0035 `#overlap-with-qodana`, `#stale-suppressions` | What `CompilerSuppressionArchitectureTest` checks, the local run |
| Lint, 324-326 | One shared script and its reason | ADR-0036 | Run before a push, commit first, the command, lints every tracked file |
| Lint, 348-353 | Two workflow steps, token placement | ADR-0036 | The two invocations, what the script does with the token |
| Lint, 354 | Language constraint cited at the generated copy | `.planning/PROJECT.md`, Constraints | The latin-script check description |
| Lint, 384-412 | The shell-test rule and its reason | Build Rules of `.claude/CLAUDE.md` (D-A6) | The check description and allowlist details |
| Lint, 413-459 | Design of the claude-md step and the rule for own text | ADR-0028 | Source map, failure list, how to fix, worktree notice |
| Lint, 461-470 | How to choose the direction of a link | ADR-0029 `#choosing-the-direction-of-a-link` | What the step reads and prints |
| Lint, 479-486 | Why `scripts/lint.sh` is governed | ADR-0041 | The label, what `scripts/test-lint.sh` guards |
| Prose and spelling, 489-524 | Scope of Vale and of typos, severity, governance, British prose | ADR-0019 Decision Outcome | Where they run, how to run, how to resolve a finding, line width, config locations |
| Docker, 526-551 | — | — | All |
| Doctor, 555-558, 572 | Diagnose only; one implementation per check | ADR-0034 (D-A5) | What a run prints and shows, the inventory, `--ci` list, usage bullets |
| MCP servers, 596-608 | Never pre-approved, never automerged | ADR-0014 MCP servers (D-42) | The commands and steps |
| GSD updates, 620-624 | The pin is governed and never exempt, and why | ADR-0041 | The label need, the steps |
| Reviews, 660-667 | Upstream texts: fresh agent plus Codex, the issue-draft brief | ADR-0030 `#reviews` | The index of review mechanisms, decision documents |
| Reviews, 671-672, 684-702 | Why Codex; why not mise; model and effort; AGENTS.md rules | ADR-0004 | Setup commands, lane limits, the model choice of the page |
| Reviews, 725-736 | Issue-draft brief; meaning criterion; fix or answer | ADR-0030; ADR-0044 (plain ID) | The commands and prompt shapes |
| Reviews, 758-766 | Meaning criterion; findings only, author decides clarity | ADR-0044 (plain ID) | The reader-pass commands |
| Reviews, 768-775 | Approval, consent check, sandbox, residual risk | ADR-0004 | What the reader pass sends, CI never runs Codex |
| Knowledge reconciliation, 779-821 | Memory routing; what runs and when; ask rules; the procedure summary and the frequency rule; what it leaves alone | ADR-0032 `#what-runs-and-when`, `#how-a-checkout-installs-it`; the reconcile-knowledge skill in plain text | Install, update and check commands |
| Claude Code skills, 825-862 | Vetting third-party skills; plugin pinning and approval rules | ADR-0014 Skills (D-40) | How plugins are installed and listed |
| Vendored skills, 866-930 | Tracking and licence reasons; reasons against a Renovate manager; DCB update steps; precedence and exit | ADR-0014 Vendored sections; DCB README Update section | Pin locations, markers, strip-and-hash, test proofs, Kotlin update steps |
| Review criteria, 932-945 | Precedence of project guidance | ADR-0014 | The six criteria |
| Tracked Claude Code files, 1006-1032 | Only these files are tracked; the interim exception and its exit | ADR-0014 Tracked files; ADR-0043 `#exit` | The inventory, Adding a project skill |
| Upstream pull request review, 1048-1127 | Local review before an upstream PR; CLI alone; triage of findings | ADR-0030 `#reviews` | Install, login, review commands, version check, rate limits, record pointer, updates |
| Notes, 1278-1290 | Ruleset settings, their reasons, the Scorecard tier reasoning | ADR-0037 | Ruleset path, apply command, drift report |
</context>

<tasks>

<task type="tracer">
  <name>Task 1: Cite the owners in the first half of the page (top to Lint), fix the ADR-0035 anchors and the two governed comments</name>
  <files>docs/tooling.md, scripts/lint.sh, .github/workflows/ci.yml</files>
  <read_first>
    - `docs/tooling.md` from line 1 to the line before `## Prose and spelling` (HEAD 1-488), in parts.
    - `docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md` lines 74-260 (Active rules to Stale suppressions).
    - `docs/adr/0033-ci-execution-of-the-build-logic-testkit-suite.md` lines 83-110 (Decision Outcome, Which runs execute
      the suite) and the first paragraph of The lanes and The dependency caches.
    - `docs/adr/0018-qodana-profile-and-axon-framework-plugin.md` lines 48-170 and 230-250.
    - `docs/adr/0036-one-lint-script-for-local-and-ci-runs.md` lines 36-75.
    - `docs/adr/0028-generated-claude-md-sections.md` lines 53-125.
    - `docs/adr/0041-scope-of-the-governed-list-and-of-the-renovate-exemption.md` lines 50-72.
    - `.claude/CLAUDE.md` lines 485-496 (Build Rules) and `.planning/PROJECT.md` lines 95-105 (Constraints).
    - `scripts/lint.sh` lines 1-40; `.github/workflows/ci.yml` lines 470-490; `scripts/test-lint.sh` lines 300-395.
  </read_first>
  <action>
    <!-- planner-discipline-allow: ADR-0010 -->
    This task proves the whole method on one range: owner citations, anchors that resolve, a governed comment and every
    gate (per D-A1, D-A2, D-A7). Edit section by section in this order and keep every heading.

    1. Lead (line 3): replace it with one sentence of the page's purpose per D-A8, naming the tools, where each is pinned,
       how to install, run and update it, and what its check does, and that the decisions behind them are in the
       records it cites.
    2. Tools table: in the CodeRabbit CLI row, cite ADR-0030 instead of the old upstream record ADR. Keep the table's
       columns and alignment as Prettier writes them; `checkToolingInventory` reads the table.
    3. TestKit paragraph (HEAD 96-106): replace both citations of ADR-0010 with ADR-0033 (link
       `adr/0033-ci-execution-of-the-build-logic-testkit-suite.md#which-runs-execute-the-suite` once, then the plain
       ID). Keep the commands, the lanes, the homes and the artifact names. ADR-0010 still owns the test levels
       elsewhere on the page; leave those citations.
    4. detekt paragraphs (HEAD 158-212), per the owner map. Rewrite the overlap paragraph so it says what a developer
       meets (detekt and Qodana can report the same defect, and one fix at its cause satisfies both) and links ADR-0035
       `#overlap-with-qodana` for the decision, with the rule-by-rule tables under
       `#duplicates-the-same-defect-in-both-tools-51-rules`, and `#rules-that-repeat-compiler-warnings` for why the four
       compiler-duplicate rules are active, and `#active-rules` for the rule set of the current detekt release. Drop the
       restated reasoning, the corpus history and the language-version probe; ADR-0035 holds them. In the
       `detektPrecompiledScripts` paragraph, keep the task, the gate copy and how to list compiler errors, and replace
       the restated SAM-with-receiver coding rule by a short citation of ADR-0035 with the UP-0016 link. In the stale
       suppression paragraph, keep what the gate checks, the task names, the report form, the timings and how to run
       it, and replace the reason for the mutation design by a citation of ADR-0035 `#stale-suppressions`.
    5. Qodana (HEAD 233-320), per the owner map: cite ADR-0018 for the profile deviations with their reasons and for
       one mechanism per annotation; cite ADR-0041 for the plugin pin that never takes the Renovate exemption; keep the
       update and IDE import steps with a citation of the ADR-0018 sections; replace the exclude-list rule for a new
       module by a citation of ADR-0018 and keep which directories are excluded; replace the restated suppression
       policy, the overlap rule and the two-id rule by citations of ADR-0035 `#overlap-with-qodana` and
       `#stale-suppressions`; keep what `CompilerSuppressionArchitectureTest` checks and the local run.
    6. Lint (HEAD 322-487), per the owner map: the lead cites ADR-0036 for one shared script and drops its reason, and
       keeps run-before-push, commit-first and the command. The `--ci` and token bullets keep both invocations and what
       the script does with the token, and cite ADR-0036 for the two steps. The Latin script bullet cites
       `.planning/PROJECT.md`, section Constraints, instead of the generated copy. The Shell tests bullet cites the
       Build Rules of `.claude/CLAUDE.md` for the rule (D-A6), drops the restated reason and the anecdote, and keeps the
       allowlist details and the description of the step. The claude-md bullet cites ADR-0028 for the design and the
       rule on own text and keeps the source map, the failure list, the fix and the worktree notice. The link-cycles
       bullet cites ADR-0029 section Choosing the direction of a link (`#choosing-the-direction-of-a-link`) for how to
       resolve a cycle and keeps what the step reads and prints. The Governance bullet cites ADR-0041 for why the script
       is governed, keeps that a change needs the `governance-approved` label, and keeps what `scripts/test-lint.sh`
       guards.
    7. Governed comments (D-A7), with the Edit tool. In `scripts/lint.sh`, line 4 keeps who runs the script and when
       and drops the clause on why the two runs share it; the `--skip` help keeps what the option does and says only
       that the Lint job's second step uses it for zizmor (ADR-0036), without the token reason; the last sentence of
       the token paragraph, about where CI puts the token, becomes a citation of ADR-0036. In
       `.github/workflows/ci.yml`, the comment above the step "Run the zizmor check" keeps that every check lints all
       tracked files, that the checks live in `scripts/lint.sh` and `--ci` never skips one, and that two steps run them
       with a test keeping their union equal to the step list; the sentence on the token becomes one clause saying only
       the zizmor step gets the job token, as ADR-0036 decides. Keep the comment a contiguous block of `      #` lines,
       wrapped at 120 columns, and write no job-token expression into it.
    8. Run the gates. Fix a Prettier finding with `mise x -- ./gradlew spotlessApply --console=plain` (never Prettier
       `--write` on `.planning/` or `.claude/`). Commit the three files:
       `docs(261216-nee): cite the owners of the tooling decisions in the first half of docs/tooling.md`.
  </action>
  <verify>
    <automated>F=docs/tooling.md; L=scripts/lint.sh; W=.github/workflows/ci.yml; B=650839f6; has() { tr '\n' ' ' < "$2" | tr -s ' ' | grep -q -F -- "$1"; }; sec() { awk -v s="$1" -v e="$2" '$0==s{f=1;next} f&&$0==e{exit} f' "$F" | tr '\n' ' ' | tr -s ' '; }; top() { awk '$0=="## Prose and spelling"{exit} {print}' "$F" | tr '\n' ' ' | tr -s ' '; }; anchors() { bad=0; for l in $(grep -oE '\]\([^)[:space:]]+#[^)[:space:]]+\)' "$F" | sed -E 's/^\]\(//; s/\)$//' | grep -v -E '^https?:' | sort -u); do t=${l%%#*}; a=${l#*#}; if [ -z "$t" ]; then g=$F; else g=docs/$t; fi; if [ -f "$g" ] && grep -E '^#{1,6} ' "$g" | sed -E 's/^#+ +//' | tr '[:upper:]' '[:lower:]' | sed -E 's/[^a-z0-9 _-]//g; s/ /-/g' | grep -qx -- "$a"; then :; else echo "dangling anchor: $l"; bad=1; fi; done; return $bad; }; anchors && H0=$(git show "$B:$F") && diff <(printf '%s\n' "$H0" | grep '^#') <(grep '^#' "$F") && ( for p in 'every defect class' 'still stay active' 're-ran the corpus' 'both ids are needed' 'adds its build directory' 'The pin never takes the' 'cannot drift apart' 'The reason is that a runner exports' 'keep the link of the artifact' 'an edit to it alone can drop' '`.claude/CLAUDE.md`, Constraints' 'ADR-0010'; do top | grep -q -F -- "$p" && { echo "page keeps: $p"; exit 1; }; done; exit 0 ) && ( for p in 'adr/0035-detekt-rule-set-and-stale-suppression-gate.md#' 'ADR-0033' 'There were N compiler errors found during analysis.' 'upstream/0017-detekt-precompiled-script-plugins.md' 'detektPrecompiledScripts --rerun' 'checkStaleSuppressions' 'scripts/qodana.sh' 'mise x -- scripts/lint.sh' 'scripts/lint.sh --ci zizmor' 'inherited environment:'; do top | grep -q -F -- "$p" || { echo "page lacks: $p"; exit 1; }; done ) && sec '## Qodana' '## Lint' | grep -q -F 'ADR-0035' && sec '## Lint' '## Prose and spelling' | grep -q -F 'Build Rules' && sec '## Lint' '## Prose and spelling' | grep -q -F 'Choosing the direction of a link' && sec '## Lint' '## Prose and spelling' | grep -q -F 'ADR-0041' && ( for p in 'cannot drift apart' 'so no other check has the token' 'the step that runs the other checks has none'; do has "$p" "$L" && { echo "lint.sh keeps: $p"; exit 1; }; done; exit 0 ) && grep -q -F 'ADR-0036' "$L" && J=$(awk '/^  lint:/,/^  doctor:/' "$W") && test "$(printf '%s\n' "$J" | grep -c 'github\.token')" = 1 && printf '%s\n' "$J" | grep -E '^ *#' | grep -q -F 'ADR-0036' && ! printf '%s\n' "$J" | grep -E '^ *#' | tr '\n' ' ' | tr -s ' ' | grep -q -F 'never see one' && mise x -- ./gradlew spotlessCheck checkToolingInventory --console=plain && T=$(mktemp -d) && { mise x -- scripts/test-lint.sh >"$T/test-lint.log" 2>&1 || { tail -40 "$T/test-lint.log"; false; }; } && mise x -- scripts/lint.sh vale typos link-cycles latin-script shellcheck actionlint zizmor</automated>
    <!-- planner-discipline-allow: ADR-0010 -->
    <!-- dangling anchors of the page: [HEAD=3 EXPECT==0 @650839f6] -->
    <!-- heading lines that differ from the base: [HEAD=0 EXPECT==0 @650839f6 GUARD MUTATION: renaming or deleting any heading of the page] -->
    <!-- restated phrases of the list (12, ADR-0010 included) present before Prose and spelling, lines joined: [HEAD=12 EXPECT==0 @650839f6] -->
    <!-- new citations present (the ADR-0035 link with an anchor, ADR-0033): [HEAD=0 EXPECT==2 @650839f6] -->
    <!-- kept usage phrases present (the other 8 of the list): [HEAD=8 EXPECT==8 @650839f6 GUARD MUTATION: deleting the qodana.sh command or the lint invocations] -->
    <!-- section citations present (ADR-0035 in Qodana; Build Rules, Choosing the direction of a link, ADR-0041 in Lint): [HEAD=0 EXPECT==4 @650839f6] -->
    <!-- restated phrases present in scripts/lint.sh: [HEAD=3 EXPECT==0 @650839f6] -->
    <!-- ADR-0036 lines in scripts/lint.sh: [HEAD=1 EXPECT>=1 @650839f6 GUARD MUTATION: deleting the header citation of ADR-0036] -->
    <!-- job-token expressions in the Lint job: [HEAD=1 EXPECT==1 @650839f6 GUARD MUTATION: a comment that writes the job-token expression] -->
    <!-- ADR-0036 in the comment lines of the Lint job: [HEAD=0 EXPECT>=1 @650839f6] -->
    <!-- the npm-and-shell-tests clause in those comments: [HEAD=1 EXPECT==0 @650839f6] -->
    <!-- spotlessCheck, checkToolingInventory, test-lint.sh and the seven lint steps pass at HEAD and must still pass -->
  </verify>
  <done>The range from the top to section Lint cites the owner of every decision it restated, keeps every command and
  check description, and every anchor of the page resolves; the comments of `scripts/lint.sh` and of the Lint job state
  facts about their block and cite ADR-0036; Prettier, `checkToolingInventory`, `scripts/test-lint.sh` and the lint
  steps pass; one commit holds the three files.</done>
</task>

<task type="auto">
  <name>Task 2: Cite the owners from Prose and spelling to Claude Code skills, including the doctor section</name>
  <files>docs/tooling.md</files>
  <read_first>
    - `docs/tooling.md` from `## Prose and spelling` to the line before `## Tracked Claude Code files` (HEAD 489-1005),
      in parts.
    - `docs/adr/0019-prose-linting-and-spell-checking.md` lines 47-96.
    - `docs/adr/0034-doctor-diagnoses-the-environment.md` lines 26-60, and D-27 to D-29 and D-48 in
      `.planning/phases/02-runtime-infrastructure-dcb-spikes/02-CONTEXT.md` lines 163-185 and 257-262.
    - `docs/adr/0014-claude-code-skills-and-mcp-servers.md` lines 45-155.
    - `docs/adr/0041-scope-of-the-governed-list-and-of-the-renovate-exemption.md` lines 60-72.
    - `docs/adr/0030-upstream-publication-after-reviews-and-approval.md` lines 143-207.
    - `docs/adr/0004-gsd-configuration.md` lines 410-470.
    - `docs/adr/0032-knowledge-reconciliation-before-a-phase-ships.md` lines 34-80.
    - The Update section of `.claude/skills/dynamic-consistency-boundaries/README.md`.
  </read_first>
  <action>
    <!-- planner-discipline-allow: ADR-0013 -->
    <!-- planner-discipline-allow: frequency rule -->
    Apply D-A1 and the owner map to each section of the range, in page order, keeping every heading.

    1. Prose and spelling: keep where the gates run, how to run them, how to resolve a finding, the line width and the
       vendored-style pointer; cite ADR-0019 (Decision Outcome) for the scope of Vale and of typos, the severity
       choices, the governed configuration and the British prose, keeping only where each is configured and that a
       vocabulary change needs no label.
    2. Environment check (doctor), per D-A5: the lead says what a run prints (each check as `ok`, `warn`, `fail` or
       `skip` with the command that fixes it, a non-zero exit on a fail) and that one run reports every check, and
       links ADR-0034 (`adr/0034-doctor-diagnoses-the-environment.md#decision-outcome`) for the diagnose-only rules
       instead of restating them. In the bullet on `./gradlew doctor`, cite ADR-0034 (D-48) instead of the clause on one
       implementation, and keep the task list and the last call with `--continue`. Keep the script's inventory, the
       `--ci` list, the `gsd-defaults` and worktree bullets.
    3. MCP servers: keep the commands, the first-use approval in Claude Code and the update steps; cite ADR-0014 (MCP
       servers, D-42) for the rules that the repository pre-approves none and that updates are never automerged.
    4. GSD updates: replace the bullet that restates the governance decision and its reason by a citation of ADR-0041
       (rule 3) plus the usage fact that the pull request needs the `governance-approved` label from a human; keep the
       steps.
    5. Reviews, per D-A4 and the owner map: keep the index of review mechanisms, decision documents, the Claude model,
       the setup commands, the lane limits, the second-opinion and reader-pass commands and what the reader pass
       sends; replace by citations the upstream-only review rules and the issue-draft brief (ADR-0030, `#reviews`, at
       its first citation in the section), the meaning criterion and the findings-only rule with author-confirmed
       clarity (the plain ID ADR-0044, never a link), and why Codex, the model and effort pin, the AGENTS.md rules, the
       approval, the consent check, the sandbox and the residual risk (ADR-0004). Repoint every remaining citation of
       ADR-0013 in the range to ADR-0030 or ADR-0044 by the rule it backs, without the dated amendment suffixes.
    6. Knowledge reconciliation: keep the install, update and check commands and the capability source path; cite
       ADR-0032 (`#what-runs-and-when`, `#how-a-checkout-installs-it`) instead of the restated decision, ask rules and
       limits, and instead of the ADR-0004 citation; replace the summary of the procedure and the frequency rule by one
       sentence that the procedure and the routing are the reconcile-knowledge skill's, named in plain text (D-A3);
       drop the memory-routing sentence and the bold paragraph on what the capability leaves alone, citing ADR-0032.
    7. Claude Code skills: cite ADR-0014 (Skills, D-40) for vetting third-party skills and for the plugin pinning and
       approval rules, keeping how plugins are installed and listed; in Vendored skills keep the pin locations,
       markers, strip-and-hash and the test proofs, cite ADR-0014 (its vendored sections) for the tracking, licence and
       Renovate-manager reasons and for precedence and exit, and replace the DCB update steps by a citation of the
       Update section of `.claude/skills/dynamic-consistency-boundaries/README.md`; keep the Kotlin backend update
       steps; in Review criteria keep the six criteria and replace the precedence paragraph by a citation of ADR-0014;
       keep Survey and Kotlin backend skills.
    8. Run the gates, fix findings at their cause, and commit:
       `docs(261216-nee): cite the owners of the tooling decisions from Prose and spelling to Claude Code skills`.
  </action>
  <verify>
    <automated>F=docs/tooling.md; B=650839f6; sec() { awk -v s="$1" -v e="$2" '$0==s{f=1;next} f&&$0==e{exit} f' "$F" | tr '\n' ' ' | tr -s ' '; }; mid() { awk '$0=="## Prose and spelling"{f=1} $0=="## Tracked Claude Code files"{exit} f' "$F" | tr '\n' ' ' | tr -s ' '; }; H0=$(git show "$B:$F") && diff <(printf '%s\n' "$H0" | grep '^#') <(grep '^#' "$F") && ( for p in 'The prose is British English' 'updates, starts and deletes nothing' 'so that every check has one implementation' 'the repository never pre-approves' 'stated plainly' 'A GSD release replaces hooks' 'both briefs ask the reviewers' 'the instruction to check the facts' 'makes the meaning fuller or clearer' 'Findings, not verdicts' 'GSD skips the Claude lane' 'The author approved this on 2026-12-10' 'Claude Code memory keeps' 'The procedure in brief' 'The frequency rule' 'What it does not do' 'Third-party skills are agent instructions' 'A branch, a tag or `latest` is never' 're-copy the files' 'When third-party guidance conflicts' 'ADR-0013' 'amendment of 2026'; do mid | grep -q -F -- "$p" && { echo "page keeps: $p"; exit 1; }; done; exit 0 ) && ! grep -q -F '0044-' "$F" && ( for p in 'mise x -- scripts/lint.sh typos vale' '`config/vale/README.md`' 'adr/0034-doctor-diagnoses-the-environment.md' '`--continue`' 'is what the `Doctor` CI job runs' 'upstream-removal reminder' 'loop render-hooks ship:pre --raw' 'claude mcp list' 'codex exec --sandbox read-only --ephemeral' 'codex login status' '`.claude/skills/writing-for-readers/SKILL.md`' 'adr/0032-knowledge-reconciliation-before-a-phase-ships.md' 'capability install' 'capability update' 'dynamic-consistency-boundaries/README.md'; do mid | grep -q -F -- "$p" || { echo "page lacks: $p"; exit 1; }; done ) && sec '## Environment check (doctor)' '## MCP servers' | grep -q -F 'ADR-0034' && sec '## MCP servers' '## GSD updates' | grep -q -F 'ADR-0014' && sec '## GSD updates' '## Reviews' | grep -q -F 'ADR-0041' && sec '## GSD updates' '## Reviews' | grep -q -F 'governance-approved' && sec '## Reviews' '## Knowledge reconciliation' | grep -q -F 'ADR-0030' && sec '## Reviews' '## Knowledge reconciliation' | grep -q -F 'ADR-0044' && sec '## Knowledge reconciliation' '## Claude Code skills' | grep -q -F 'ADR-0032' && sec '## Claude Code skills' '## Tracked Claude Code files' | grep -q -F 'ADR-0014' && mise x -- npx --yes "prettier@$(sed -n 's/^prettier = "\(.*\)"$/\1/p' gradle/libs.versions.toml)" --check "$F" && mise x -- scripts/lint.sh vale typos link-cycles latin-script</automated>
    <!-- planner-discipline-allow: ADR-0013 -->
    <!-- planner-discipline-allow: frequency rule -->
    <!-- heading lines that differ from the base: [HEAD=0 EXPECT==0 @650839f6 GUARD MUTATION: renaming or deleting any heading of the page] -->
    <!-- restated phrases of the list (22, ADR-0013 and the dated amendments included) present from Prose and spelling to Claude Code skills, lines joined: [HEAD=22 EXPECT==0 @650839f6] -->
    <!-- lines of the page that link an ADR-0044 file: [HEAD=0 EXPECT==0 @650839f6 GUARD MUTATION: a Markdown link to the ADR-0044 file, which this worktree lacks] -->
    <!-- new links present in the range (ADR-0034, ADR-0032, DCB README): [HEAD=0 EXPECT==3 @650839f6] -->
    <!-- kept usage phrases present in the range (the other 12 of the list): [HEAD=12 EXPECT==12 @650839f6 GUARD MUTATION: deleting the codex or capability commands] -->
    <!-- section citations present (ADR-0034 doctor, ADR-0014 MCP, ADR-0041 and the label in GSD updates, ADR-0030 and ADR-0044 Reviews, ADR-0032 Knowledge reconciliation, ADR-0014 skills): [HEAD=3 EXPECT==8 @650839f6] -->
    <!-- Prettier and the four lint steps pass at HEAD and must still pass -->
  </verify>
  <done>The range from Prose and spelling to Claude Code skills cites the owner of every decision it restated, keeps
  every command, inventory and the page-owned lists, cites ADR-0044 by plain ID only and links no skill that links back;
  the doctor section follows D-A5; Prettier and the lint steps pass; one commit holds the page.</done>
</task>

<task type="auto">
  <name>Task 3: Cite the owners from Tracked Claude Code files to Notes, close both todos and write the SUMMARY</name>
  <files>docs/tooling.md, .planning/todos/completed/2026-12-14-make-docs-tooling-md-follow-adr-0029.md, .planning/todos/completed/2026-12-14-make-adr-0011-follow-adr-0029.md, .planning/quick/261216-nee-make-docs-tooling-md-follow-adr-0029-todo-planning-todos-pen/261216-nee-SUMMARY.md</files>
  <read_first>
    - `docs/tooling.md` from `## Tracked Claude Code files` to the end (HEAD 1006-1305), in parts.
    - `docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md` lines 37-100.
    - `docs/adr/0014-claude-code-skills-and-mcp-servers.md` lines 50-60 (Tracked files).
    - `docs/adr/0030-upstream-publication-after-reviews-and-approval.md` lines 143-182.
    - `docs/adr/0037-main-ruleset-binds-administrators-and-requires-no-approval.md` lines 39-80.
    - A closed todo with an Outcome note as the model:
      `.planning/todos/completed/2026-12-14-make-adr-0014-follow-adr-0029.md`.
    - Model SUMMARYs of batch 3: `.planning/quick/261216-k8y-*/261216-k8y-SUMMARY.md` and
      `.planning/quick/261216-gi1-*/261216-gi1-SUMMARY.md`.
  </read_first>
  <action>
    <!-- planner-discipline-allow: ADR-0013 -->
    1. Tracked Claude Code files: keep the inventory and Adding a project skill; cite ADR-0014 (Tracked files) for the
       rule that only these files are tracked and ADR-0043 (`#exit`) for the interim exception of the project skills
       and its exit, dropping the restated exception count and phase.
    2. Upstream pull request review: cite ADR-0030 (`#reviews`) instead of every citation of ADR-0013, for the local
       review before an upstream pull request, for the CLI used alone and for the triage of findings, without the dated
       amendment suffixes; replace the restated triage rule by that citation; keep install, login, the review commands,
       the version check, the rate-limit facts, the record pointer and the updates.
    3. Upstream test suites: no change (D-A8).
    4. Notes: in Branch protection keep the ruleset path, that a change takes effect only when the author runs the
       apply command after the merge, the command and the drift report; replace the restated settings, their reasons
       and the Scorecard tier reasoning by a citation of ADR-0037. Leave the ADR-0001 pinning link (D-A9). Change no
       other Notes bullet unless it restates a decision of an owner on the map.
    5. Run the Task 3 page gates, fix findings at their cause, and commit the page:
       `docs(261216-nee): cite the owners of the tooling decisions from Tracked Claude Code files to Notes`.
    6. Close both todos with plain git (UP-0033): `git mv` each from `.planning/todos/pending/` to
       `.planning/todos/completed/`, then append one `## Outcome` section to each, dated with `date +%F`, in the form of
       the model todo. The tooling todo's Outcome names quick task 261216-nee, says which owners the page now cites
       for which sections, that the anchors into ADR-0035 resolve, that the two governed comments cite ADR-0036, what
       stays on the page and why (D-A1, D-A8), and that the SUMMARY lists every citation and finding. The ADR-0011
       todo's Outcome says that its Rule 1 item was done by 261216-anr (ADR-0034), that the doctor section now cites
       ADR-0034 and keeps the inventory and usage, and gives the decision on the two behaviours of D-A5, with F-1 as a
       finding for ADR-0034. Commit with `git commit`: `docs(261216-nee): close the docs/tooling.md and ADR-0011 todos`.
    7. Write the SUMMARY (uncommitted) from `.claude/gsd-core/templates/summary.md` with these sections:
       `## Decisions` (D-A1 to D-A11 as executed, and every judgement made under D-A1 that the owner map did not
       settle); `## Citation inventory` (for every section of the page: each replaced restatement with its HEAD lines,
       the owner now cited and its anchor or bullet; each repointed citation from the old upstream record and from
       ADR-0010; the three repaired anchors; the two governed comments); `## Findings` (F-1 for ADR-0034, and every
       rule that no owner states or whose owner text is incomplete, each with the pending todo that covers it or
       "no pending todo"); `## ADR-0029 review` (the three questions answered for `docs/tooling.md`, the `scripts/lint.sh`
       header and the Lint job comment; a "no" is a finding, never a verdict on clarity); `## Notes for the orchestrator`
       (both governed files need the `governance-approved` label and the merge hook asks for them; sibling nei must not
       make `.claude/CLAUDE.md` link `docs/tooling.md`, and if it moves the shell-test Build Rule the page's citation
       moves with it; siblings nej and neh must not make `config/vale/README.md` or `docs/templates/upstream-record.md`
       link `docs/tooling.md`; the plain ID ADR-0044 can become a link once 261216-ned has merged; the repository has
       no check of anchor links, which is how three anchors went stale; the Security policy and Contributing guide
       bullets of Notes describe texts held elsewhere, as observations for their own todos); `## Verification` (every
       command with its result).
    8. Run the full verification below on the committed tree.
  </action>
  <verify>
    <automated>F=docs/tooling.md; B=650839f6; S=.planning/quick/261216-nee-make-docs-tooling-md-follow-adr-0029-todo-planning-todos-pen/261216-nee-SUMMARY.md; T1=.planning/todos/completed/2026-12-14-make-docs-tooling-md-follow-adr-0029.md; T2=.planning/todos/completed/2026-12-14-make-adr-0011-follow-adr-0029.md; sec() { awk -v s="$1" -v e="$2" '$0==s{f=1;next} f&&$0==e{exit} f' "$F" | tr '\n' ' ' | tr -s ' '; }; from() { awk -v s="$1" '$0==s{f=1} f' "$F" | tr '\n' ' ' | tr -s ' '; }; anchors() { bad=0; for l in $(grep -oE '\]\([^)[:space:]]+#[^)[:space:]]+\)' "$F" | sed -E 's/^\]\(//; s/\)$//' | grep -v -E '^https?:' | sort -u); do t=${l%%#*}; a=${l#*#}; if [ -z "$t" ]; then g=$F; else g=docs/$t; fi; if [ -f "$g" ] && grep -E '^#{1,6} ' "$g" | sed -E 's/^#+ +//' | tr '[:upper:]' '[:lower:]' | sed -E 's/[^a-z0-9 _-]//g; s/ /-/g' | grep -qx -- "$a"; then :; else echo "dangling anchor: $l"; bad=1; fi; done; return $bad; }; anchors && H0=$(git show "$B:$F") && diff <(printf '%s\n' "$H0" | grep '^#') <(grep '^#' "$F") && ( for p in 'fourth narrow exception' 'introduced in Phase 8' 'second amendment of 2026-12-10' 'Triage every finding as a comment' 'tier 2 asks' 'GitHub does not accept an author'; do from '## Tracked Claude Code files' | grep -q -F -- "$p" && { echo "page keeps: $p"; exit 1; }; done; exit 0 ) && ( for p in 'ADR-0013' 'amendment of 2026' '0044-'; do grep -q -F -- "$p" "$F" && { echo "page keeps: $p"; exit 1; }; done; exit 0 ) && ( for p in '`.github/rulesets/main.json`' 'scripts/apply-github-settings.sh --apply --only ruleset' 'ruleset main: update' 'adr/0001-workflow-permissions-and-required-checks.md' 'coderabbit auth login' 'mise.upstream.toml'; do from '## Tracked Claude Code files' | grep -q -F -- "$p" || { echo "page lacks: $p"; exit 1; }; done ) && sec '## Tracked Claude Code files' '## Upstream pull request review' | grep -q -F 'ADR-0043' && sec '## Upstream pull request review' '## Upstream test suites' | grep -q -F 'ADR-0030' && from '## Notes' | grep -q -F 'ADR-0037' && test ! -e .planning/todos/pending/2026-12-14-make-docs-tooling-md-follow-adr-0029.md && test ! -e .planning/todos/pending/2026-12-14-make-adr-0011-follow-adr-0029.md && grep -q -x '## Outcome' "$T1" && grep -q -x '## Outcome' "$T2" && awk '/^## Outcome$/{m=1} m' "$T1" | grep -q '261216-nee' && awk '/^## Outcome$/{m=1} m' "$T2" | grep -q 'ADR-0034' && awk '/^## Outcome$/{m=1} m' "$T2" | grep -q 'F-1' && git ls-files --error-unmatch "$T1" "$T2" >/dev/null && GS=$(git status --porcelain -- .planning/todos docs scripts .github) && test -z "$GS" && ( for s in '## Decisions' '## Citation inventory' '## Findings' '## ADR-0029 review' '## Notes for the orchestrator' '## Verification'; do grep -q -x -F -- "$s" "$S" || { echo "SUMMARY lacks section: $s"; exit 1; }; done ) && grep -q -F 'F-1' "$S" && grep -q -F 'governance-approved' "$S" && H=$(git log --format=%H -E --grep='^docs\(261216-nee\)') && test "$(printf '%s\n' "$H" | sed '/^$/d' | wc -l | tr -d ' ')" -ge 4 && G=$(git log --format= --name-only -E --grep='^docs\(261216-nee\)') && ! printf '%s\n' "$G" | sed '/^$/d' | sort -u | grep -v -x -E 'docs/tooling\.md|scripts/lint\.sh|\.github/workflows/ci\.yml|\.planning/todos/(pending|completed)/2026-12-14-make-(docs-tooling-md|adr-0011)-follow-adr-0029\.md' && P=$(printf '%s\n' "$H" | sed '/^$/d' | tail -1) && git diff --quiet "$P^" HEAD -- docs/adr .claude scripts/doctor.sh scripts/test-lint.sh config governance && mise x -- npx --yes "prettier@$(sed -n 's/^prettier = "\(.*\)"$/\1/p' gradle/libs.versions.toml)" --check "$F" && mise x -- ./gradlew spotlessCheck checkToolingInventory --console=plain && LD=$(mktemp -d) && { mise x -- scripts/lint.sh >"$LD/lint.log" 2>&1; rc=$?; tail -5 "$LD/lint.log"; test "$rc" -eq 0; }</automated>
    <!-- planner-discipline-allow: ADR-0013 -->
    <!-- dangling anchors of the page: [HEAD=3 EXPECT==0 @650839f6] -->
    <!-- heading lines that differ from the base: [HEAD=0 EXPECT==0 @650839f6 GUARD MUTATION: renaming or deleting any heading of the page] -->
    <!-- restated phrases of the list (6) present from Tracked Claude Code files to the end, lines joined: [HEAD=6 EXPECT==0 @650839f6] -->
    <!-- lines of the page citing ADR-0013: [HEAD=8 EXPECT==0 @650839f6] -->
    <!-- lines of the page with a dated amendment citation: [HEAD=4 EXPECT==0 @650839f6] -->
    <!-- lines of the page that link an ADR-0044 file: [HEAD=0 EXPECT==0 @650839f6 GUARD MUTATION: a Markdown link to the ADR-0044 file, which this worktree lacks] -->
    <!-- kept usage phrases present from Tracked Claude Code files to the end (6): [HEAD=6 EXPECT==6 @650839f6 GUARD MUTATION: deleting the ruleset apply command or the CodeRabbit login command] -->
    <!-- section citations present (ADR-0043 Tracked, ADR-0030 Upstream pull request review, ADR-0037 Notes): [HEAD=2 EXPECT==3 @650839f6] -->
    <!-- pending todo files of this item: [HEAD=2 EXPECT==0 @650839f6] -->
    <!-- completed todos of this item with an Outcome section: [HEAD=0 EXPECT==2 @650839f6] -->
    <!-- SUMMARY sections present: [HEAD=0 EXPECT==6 @650839f6] -->
    <!-- item commits: [HEAD=0 EXPECT>=4 @650839f6] -->
    <!-- undeclared files in item commits: [HEAD=0 EXPECT==0 @650839f6 GUARD MUTATION: an item commit that touches a file outside files_modified and files_deleted] -->
    <!-- changed files under docs/adr, .claude, scripts/doctor.sh, scripts/test-lint.sh, config and governance since the parent of the first item commit: [HEAD=0 EXPECT==0 @650839f6 GUARD MUTATION: an edit of an ADR, a skill or a governance file] -->
    <!-- Prettier, spotlessCheck, checkToolingInventory and the full lint pass at HEAD and must still pass. The full lint takes about 10 minutes: give the Bash call a timeout of 1800000 ms -->

  </verify>
  <done>The page from Tracked Claude Code files to Notes cites ADR-0014, ADR-0043, ADR-0030 and ADR-0037 instead of
  restating them and keeps its commands; the page cites no superseded owner, links no ADR-0044 file and every anchor
  resolves; both todos are closed with Outcome notes; the SUMMARY holds the decisions, the citation inventory, F-1 and
  the other findings, the ADR-0029 review and the notes for the orchestrator; every gate passes on the committed tree.</done>
</task>

</tasks>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| documentation to binding rules | A citation that names the wrong owner, or a dropped rule that no owner states, changes what a reader takes as binding |
| governed configuration to the Lint job | `scripts/lint.sh` and `.github/workflows/ci.yml` are governed because an edit can weaken a required gate; this plan edits comments and help text only |
| job token to lint processes | The Lint job gives the job token to the zizmor step only; a comment edit must not move or duplicate the token expression |
| executor worktree to excluded paths | No ADR, skill, `.claude/CLAUDE.md`, `scripts/doctor.sh` or other file may change |
| documentation to the public repository | The page, the todos and the SUMMARY become public on merge |
| executor shell to the npm registry | The Prettier check downloads one package through `npx` |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-261216-nee-01 | Tampering | `scripts/lint.sh`, `.github/workflows/ci.yml` | high | mitigate | Edits are comment and help text only, with the Edit tool (D-A7); Task 1 runs `scripts/test-lint.sh`, `shellcheck`, `actionlint` and `zizmor`, checks that the Lint job names the job token exactly once, and the governed paths need the `governance-approved` label and the merge-hook confirmation |
| T-261216-nee-02 | Elevation of privilege | Lint job token | medium | mitigate | No comment carries a token expression; the Task 1 gate counts token expressions in the Lint job and expects 1, and `scripts/test-lint.sh` asserts the token reaches no step other than zizmor |
| T-261216-nee-03 | Repudiation | owner citations | medium | mitigate | The owner map (D-A2) is binding; the SUMMARY's citation inventory lists every replaced restatement with its owner; the anchor check proves every linked section exists; rules without a complete owner become findings (D-A1, D-A5) instead of being dropped |
| T-261216-nee-04 | Tampering | other artifacts citing page sections | low | mitigate | Every heading stays; each task's gate compares the heading lines with the base |
| T-261216-nee-05 | Denial of service | link graph | low | mitigate | D-A3 forbids links to the skills that link back; the `link-cycles` step runs in every task |
| T-261216-nee-06 | Information disclosure | page, todos and SUMMARY | low | accept | The texts hold commands, paths, decision IDs and dates only; command output with environment values stays out of the SUMMARY |
| T-261216-nee-SC | Tampering | npx Prettier | low | mitigate | `npx` runs the exact Prettier version of the catalog (3.10.2 at the base), the package Spotless already installs for every build; no new dependency |
</threat_model>

<verification>
- Task gates: each task's automated verify passes on its commit; Task 3's on the final commit.
- Content: the page holds the tools, their pins, their usage and the checks they run, and cites the owner of every
  decision it restated, per the owner map; it cites no superseded owner, cites ADR-0044 by plain ID only and keeps every
  heading; every anchor link resolves; the doctor section follows D-A5; the governed comments state facts about their
  block and cite ADR-0036.
- Gates on the committed tree: Prettier at the catalog version passes on the page;
  `mise x -- ./gradlew spotlessCheck checkToolingInventory --console=plain` ends `BUILD SUCCESSFUL`;
  `mise x -- scripts/test-lint.sh` passes; `mise x -- scripts/lint.sh` passes with every step.
- Scope: only the declared files change. No Kotlin or Gradle file changes, so Qodana and the architecture suites do not
  run (`verify-touched-modules`, sections 2 and 3: the page is outside every module and outside the paths the suites
  read).
</verification>

<success_criteria>
- A developer who opens `docs/tooling.md` finds how to install, run, update and fix each tool and what each check does,
  and for every rule behind them a citation that leads to the one place that states it.
- No decision of an ADR, of the Build Rules or of a skill is restated on the page, and no usage, command or page-owned
  list is lost.
- The detekt citations lead to the sections of ADR-0035 that hold them.
- The two doctor behaviours are decided: one is finding F-1 for ADR-0034, the other stays as usage.
- The governed lint comments no longer restate ADR-0036, and the Lint job behaves exactly as before.
- Both todos are closed with Outcome notes, and the SUMMARY gives the orchestrator every finding and coordination note.
</success_criteria>

<output>
Create `.planning/quick/261216-nee-make-docs-tooling-md-follow-adr-0029-todo-planning-todos-pen/261216-nee-SUMMARY.md`
when done
</output>
