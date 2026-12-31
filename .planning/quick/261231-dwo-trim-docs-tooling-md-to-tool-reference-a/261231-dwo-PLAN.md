---
phase: quick-261231-dwo
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - .claude/skills/change-outside-services/SKILL.md
  - .claude/skills/orchestrate-gsd/SKILL.md
  - .claude/skills/reconcile-knowledge/SKILL.md
  - .claude/skills/select-agent-skills/SKILL.md
  - .claude/skills/update-dependencies/SKILL.md
  - .claude/skills/verify-before-commit/SKILL.md
  - .github/CONTRIBUTING.md
  - .github/SECURITY.md
  - .planning/REQUIREMENTS.md
  - .planning/notes/2026-12-20-full-work-plan-to-phase-4.md
  - .planning/todos/completed/2026-12-20-trim-docs-tooling-md-to-tool-reference-and-person-how-tos.md
  - .planning/todos/pending/2026-12-07-re-enable-gradle-lock-file-maintenance-with-a-seven-day-cool.md
  - .planning/todos/pending/2026-12-09-adopt-the-feature-sliced-design-skill-and-frontend-skills.md
  - .planning/todos/pending/2026-12-20-trim-docs-tooling-md-to-tool-reference-and-person-how-tos.md
  - .planning/todos/pending/2026-12-30-remove-every-retelling-of-a-decision-that-an-adr-owns.md
  - build-logic/build.gradle.kts
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/detekt/DetektCompilerErrorGate.kt
  - docs/adr/0012-dependency-licence-policy.md
  - docs/adr/0014-claude-code-skills-and-mcp-servers.md
  - docs/adr/0018-qodana-profile-and-axon-framework-plugin.md
  - docs/adr/0028-generated-claude-md-sections.md
  - docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md
  - docs/adr/0036-one-lint-script-for-local-and-ci-runs.md
  - docs/adr/0048-documentation-for-people-and-skills-for-agents.md
  - docs/agent-skills-survey.md
  - docs/tooling.md
  - docs/upstream/0017-detekt-precompiled-script-plugins.md
  - docs/upstream/0024-gsd-skill-description-folded-scalar.md
  - docs/upstream/0030-renovate-digest-stability-check-pending.md
  - docs/upstream/0035-detekt-plugin-default-language-version.md
  - mise.upstream.toml
  - renovate.json5
  - scripts/lint/claude-md.sh
files_deleted:
  - .planning/todos/pending/2026-12-20-trim-docs-tooling-md-to-tool-reference-and-person-how-tos.md
autonomous: true
requirements: [TOOL-01, AIDEV-01, AIDEV-03, DOC-03]

estimate:
  tokens: 60000
  raw_tokens: 120000
  tasks: 3
  confidence: high

must_haves:
  truths:
    - "A person who opens docs/tooling.md finds the tools and how to install, run and update them, and no rule, agent procedure or reason that another artifact owns"
    - "Every text taken off the page can be read at its owner: each quote of the mapping table stands there word for word"
    - "A person who follows Getting started installs Claude Code and signs in to GitHub with commands that the page names"
    - "A changed verdict on a skill is written to docs/agent-skills-survey.md, and the tables in ADR-0014 stay as records"
    - "The two tool tables and the two survey tables lost no row: all 98 lines of the old tables stand unchanged on the page or in ADR-0014"
    - "Every link to a heading of the page, and to a section that moved, finds its heading"
    - "The page names neither .github/SECURITY.md nor .github/CONTRIBUTING.md, so only the guide points to the page"
    - "A detekt task that fails on compiler errors sends the reader to ADR-0035, which names the known causes, and the gate behaves as before"
  artifacts:
    - path: "docs/tooling.md"
      provides: "The tool reference and the how-tos for people"
      contains: "## Dependency updates"
    - path: "docs/adr/0014-claude-code-skills-and-mcp-servers.md"
      provides: "The review criteria and the records of both skill surveys"
      contains: "### Review criteria"
    - path: "docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md"
      provides: "The decision and the known causes of the compiler-error gate"
      contains: "### The compiler-error gate"
    - path: ".planning/todos/completed/2026-12-20-trim-docs-tooling-md-to-tool-reference-and-person-how-tos.md"
      provides: "The closed todo with its outcome"
      contains: "## Outcome"
  key_links:
    - from: "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/detekt/DetektCompilerErrorGate.kt"
      to: "docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md"
      via: "the message of the gate, which names ADR-0035 for the known causes. build-logic/build.gradle.kts holds the same region"
    - from: "docs/agent-skills-survey.md"
      to: "docs/adr/0014-claude-code-skills-and-mcp-servers.md"
      via: "the link to the anchor #review-criteria"
    - from: ".claude/skills/select-agent-skills/SKILL.md"
      to: "docs/adr/0014-claude-code-skills-and-mcp-servers.md"
      via: "the sections Review criteria and Survey, which the skill reads"
    - from: "docs/adr/0014-claude-code-skills-and-mcp-servers.md"
      to: "docs/agent-skills-survey.md"
      via: "the link above the survey tables, which sends a later verdict there"
    - from: "docs/tooling.md"
      to: "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/ToolingTableCheck.kt"
      via: "the rows of the tool table whose version source is mise, which checkToolingInventory compares with mise.toml"
---

<objective>
`docs/tooling.md` is the page that a person opens to install, run and update the tools. Today it has 1001 lines, and more
than half of them are something else: reasons that an ADR gives, steps that an agent follows, notes about other files,
and the records of two surveys. After this task the page has 380 lines and holds only the reference and the how-tos for
people. Every other text stands once, at its owner.

Purpose: questions 1 and 2 of ADR-0029, one purpose for the page and one owner for each rule. ADR-0048 says what a page
for people holds.
Output: the shorter page, the texts at their owners, the repointed citations, the closed todo and the done line of
unit F10.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@docs/tooling.md
@.claude/skills/verify-before-commit/SKILL.md
@.planning/todos/pending/2026-12-20-trim-docs-tooling-md-to-tool-reference-and-person-how-tos.md

## Where every text of today's page goes

"Already at the owner" means that the owner says it today. The third column quotes words that stand at the owner after
the change, and the script `python proof` finds each quote there.

<!-- mapping: start -->
| Text of today's page | What happens | Owner, with words that stand there |
| --- | --- | --- |
| Introduction | stays, and also names installing, running and updating | |
| Getting started, steps 1, 2 and 4 to 9, and the sentence on versions | stay; `gh auth login` joins as step 5, and the step on Claude Code names its install command | |
| Getting started, step 3 | `lefthook install` stays; running a hook by hand in a worktree is already at its owner | `.claude/skills/orchestrate-gsd/SKILL.md` "`lefthook run pre-commit --no-auto-install` and never to install it"; `.claude/skills/orchestrate-gsd/SKILL.md` "with `--colors off` for plain output" |
| Tools: introduction and table | stay, the table byte for byte, because `checkToolingInventory` reads it | |
| Tools: fast loop, `check`, `build`, one functional test | stay, shorter | |
| Tools: when CI skips the TestKit suite, the lanes, `COURSES_TESTKIT_DIR`, the cache, the two artifacts | already at the owner | ADR-0033 "A pull request runs the suite only when its merge commit changes an input of it"; ADR-0033 "Four explicit lanes from a longest-first assignment (chosen)"; ADR-0033 "On CI the home comes from `COURSES_TESTKIT_DIR`"; ADR-0033 "uploads its XML results as the artifact `functional-test-results`"; ADR-0033 "The `functional-test-diagnostics` artifact holds the dumps" |
| Tools: the three `architectureTest` suites | one line on the command and the modules stays; examples, declared inputs and compiled classes are already at the owners | `build-logic/src/main/kotlin/courses.architecture-tests.gradle.kts` "those files are declared as inputs of the test task"; ADR-0025 "`IdentifierArchitectureTest` reads the compiled `main` classes of the backend modules with ArchUnit"; ADR-0045 "reads the jars on the runtime classpath of the product" |
| Tools: detekt per compilation | the command stays; the wiring is already at the owner | `build-logic/src/main/kotlin/courses.detekt.gradle.kts` "The plain task, which the detekt plugin wires into `check` itself, gets no sources and reports NO-SOURCE" |
| Tools: the Kotlin version of the analysis | already at the owner | ADR-0035 "gives the type-resolved task of every compilation the language version of its compile task" |
| Tools: the compiler-error gate, decision and known causes | **moves to ADR-0035**, new section The compiler-error gate | ADR-0035 "a classpath entry of the analysis is missing"; ADR-0035 "A type-resolved detekt task therefore fails when its analysis reports a compiler error" |
| Tools: how the gate reads the header, the thread, `detekt.use.worker.api` | already at the owner | `build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/detekt/DetektCompilerErrorGate.kt` "with the Gradle property `detekt.use.worker.api` set to `true` the output would arrive on another thread" |
| Tools: why the stale-suppression analysis has no gate | already at the owner | `build-logic/src/main/kotlin/courses.detekt.gradle.kts` "this task stays without `DetektCompilerErrorGate`" |
| Tools: how to list the compiler errors of a task | already at the owners, the message of the gate and the record | `build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/detekt/DetektCompilerErrorGate.kt` "List them by setting `debug` to true on the task"; UP-0017 "set `debug.set(true)` on `detektPrecompiledScripts`" |
| Tools: the overlap of detekt and Qodana | already at the owner | ADR-0035 "Both gates keep every overlapping defect class" |
| Tools: type resolution in build-logic, `detektPrecompiledScripts` | already at the owners | `build-logic/build.gradle.kts` "scripts keep type-resolved analysis, in a task of their own that stays outside the compiler-error gate"; UP-0017 "`detektPrecompiledScripts` is the one task outside that gate" |
| Tools: the two verbatim copies in `build-logic/build.gradle.kts` | already at the owners | `build-logic/src/main/kotlin/courses.detekt.gradle.kts` "holds a verbatim copy of the region"; `build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/detekt/DetektCompilerErrorGate.kt` "holds a verbatim copy of this region" |
| Tools: anonymous functions in place of lambdas | already at the owner | ADR-0035 "pass an anonymous function with an explicit receiver" |
| Tools: stale suppressions, how the check works | the command stays; the rest is already at the owners | ADR-0035 "for each detekt id it writes a copy of the file with only that id switched off"; `build-logic/src/main/kotlin/courses.detekt.gradle.kts` "requires a finding of the named rule in each copy"; ADR-0035 "forbids any detekt-id suppression below `build-logic/`" |
| Tools: stale suppressions, what the check costs | **moves to ADR-0035**, section Stale suppressions | ADR-0035 "a warm run over the whole build about 2 seconds" |
| Planned tools: introduction and table | stay, the table byte for byte | |
| Planned tools: the author vets a tool before a phase installs it | **moves to the orchestrate-gsd skill**, section Plan checker | `.claude/skills/orchestrate-gsd/SKILL.md` "a blocking checkpoint of its plan asks the author to vet the tool and every package" |
| Qodana: what the gate runs | stays, shorter; when the GSD gates run it is already at the owner | ADR-0054 "`scripts/qodana.sh` then runs the `qodana` job" |
| Qodana: the three deviations, one mechanism per annotation, entry points, the plugin pin | already at the owner | ADR-0018 "It is IntelliJ's `Default` plus three deviations"; ADR-0018 "with every framework annotation covered by exactly one mechanism" |
| Qodana: updating the plugin, the settings schema and the image | how a person starts it moves on the page to Dependency updates; the rest is already at the owners | ADR-0018 "When Renovate proposes a new year.minor, the IDE moves to it in the same pull request"; ADR-0051 "records the source URL with the full commit and the SHA-256"; `.claude/skills/update-dependencies/SKILL.md` "Updating IntelliJ IDEA and its Axon Framework plugin, adding `governance-approved` and approving the merge stay with the author" |
| Qodana: the profile in IntelliJ IDEA | stays, and ADR-0018 points here instead of repeating the menu path | ADR-0018 "A developer imports the profile into IntelliJ IDEA as `docs/tooling.md` says" |
| Qodana: the two exclusions | already at the owner | `qodana.yaml` "A new module adds its build directory here"; `qodana.yaml` "Only directory prefixes work" |
| Qodana: suppressions | fix instead of suppressing stays; the rest is already at the owners | ADR-0035 "Qodana's `RedundantSuppression` keeps an IntelliJ id honest"; `tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/CompilerSuppressionArchitectureTest.kt` "keeps the catch-all keys `warnings`, `infos` and `errors` as written" |
| Qodana: no detekt id in a build script | **moves to ADR-0035**, section Stale suppressions | ADR-0035 "That gap is not gated: do not write one there" |
| Qodana: local run | commit first, durations, time limit and `$HOME` stay; the layout of the work directory is already at the owner | `scripts/qodana.sh` "`cache/analysis/<key>`, `cache/gradle`, `plugins/`, `results/` and `project/`"; ADR-0053 "The default limit is 300 seconds for one attempt" |
| Lint: introduction | stays, shorter | |
| Lint: Steps, the checks of the repository's own | one row per step stays; what each does in detail is already in the header of its script | `scripts/lint/claude-tracking.sh` "The step judges the index against the exceptions of .gitignore and nothing else"; `scripts/lint/settings-schema.sh` "the schema that validates .claude/settings.json is the reviewed copy with its pin"; `scripts/lint.sh` "The shellcheck step runs shellcheck and, when it passes, scripts/lint/locale-assignments.sh" |
| Lint: the options, `--staged`, `--skip`, `--list`, `--print-tools` | naming steps stays; the rest is already at the owner | `scripts/lint.sh` "run every step except this one (repeatable; not combined with step arguments)" |
| Lint: Local fallbacks, `--ci` never skips, Output, It installs nothing | what `PARTIAL` means stays; the rest is already at the owner | `scripts/lint.sh` "on a developer machine three steps fall back instead of failing"; `scripts/lint.sh` "no step is ever skipped by a fallback"; `scripts/lint.sh` "Under GITHUB_ACTIONS every step is a log group" |
| Lint: The token | already at the owner | ADR-0036 "It reads a GitHub token only when the zizmor check is selected and never prints it" |
| Lint: Latin script, Shell tests | one row each stays | `scripts/lint/latin-script.sh` "The latin-script step enforces the rule" |
| Lint: Generated CLAUDE.md sections | what to do after a failure stays; that the file is regenerated in place **moves to ADR-0028**; the comparison, the sources, the failure cases, the environment and the fetch in CI are already at the owners | `scripts/lint/claude-md.sh` "The step fails, locally and under --ci and never skips, when a source is missing"; `scripts/lib/claude-md-sections.sh` ".planning/PROJECT.md"; ADR-0028 "starts from the committed file and never from a new one"; ADR-0028 "when an untracked skill would change the table here and not in CI"; ADR-0028 "It runs node under `env -i` with an empty `GSD_HOME`"; ADR-0028 "unpacks only `package/gsd-core` into the ignored `.claude/gsd-core/`" |
| Lint: Link cycles, Link anchors | one row each stays; the rest is already at the owners | `scripts/lint/link-cycles.sh` "builds the graph of links between the Markdown artifacts"; `scripts/lint/link-anchors.sh` "must name a heading that its target has" |
| Lint: Governance, what the tests prove, and that Qodana runs separately | the section Qodana names its own command; the rest is already at the owners | ADR-0036 "the checks under `scripts/lint/` are therefore governed paths"; ADR-0036 "fails when the job installs anything but the tools that the script prints"; `scripts/lint/harness.sh` "The fakes stand in for every tool but ripgrep and jq" |
| Prose and spelling: introduction, Run them, A finding, Line width | stay, shorter | |
| Prose and spelling: scope, severity, governance, language, the vendored style | already at the owners | ADR-0019 "the prose is British and no variant rule exists"; ADR-0019 "adding a term needs no governance label"; `.vale.ini` "leaves out every suggestion-level rule without a word"; `config/vale/README.md` "provenance record for the vendored style" |
| Docker engine and Testcontainers | stays byte for byte, because the todo of 2026-12-30 on the colima settings owns it | |
| Environment check: introduction, what it checks, `./gradlew doctor`, `--ci` | stay, shorter | ADR-0034 "The shell delegates the checks Gradle already owns instead of repeating them" |
| Environment check: `gsd-defaults` | already at the owner | `scripts/doctor.sh` "so a key in it can change how GSD behaves in this project" |
| Environment check: `gsd` and `gsd-capabilities` in a worktree | what a person sees and checks there stays, in Knowledge reconciliation; what the agent does **moves to the orchestrate-gsd skill**, sections Parallel lanes and Shipping a phase | `.claude/skills/orchestrate-gsd/SKILL.md` "fails and names an install command, which is not the fix"; `.claude/skills/orchestrate-gsd/SKILL.md` "In a linked worktree without GSD that step skips" |
| MCP servers: approval, the key, the browser, personal servers | stay | |
| MCP servers: how they are pinned and started, the isolated profile, no secret, updates without automerge | a person starts an update as Dependency updates says; the rest is already at the owner | ADR-0014 "runs `mise x -- context7-mcp` and `mise x -- playwright-mcp --isolated --output-dir .playwright-mcp`"; ADR-0014 "carries no `env` block and references no secret"; ADR-0014 "keeps the two servers out of every automerge rule" |
| GSD updates: only the pin is committed, the reinstall after a merge | stay | |
| GSD updates: Renovate, the cooldown, the label, the ways a checkout fails, no alert | already at the owners | ADR-0046 "so the first package rule restores seven days"; ADR-0041 "A pin that `never_exempt_reason` names never takes the exemption"; ADR-0045 "These reach new versions only through Renovate's normal updates after the cooldown"; `.claude/skills/update-dependencies/SKILL.md` "a new release reaches a checkout only through the pin" |
| Reviews: which review covers what, how a review starts, that the author alone confirms clarity, setup of Codex, what leaves the machine | stay, shorter | |
| Reviews: limits, why Codex, `AGENTS.md`, the consent check, the reader pass | already at the owners | ADR-0055 "so 262,144 tokens is the effective limit of the lane"; ADR-0055 "The root `AGENTS.md` holds two rules and a pointer"; ADR-0055 "GSD's destination consent check"; ADR-0044 "Clarity confirmed by the author alone"; `.claude/skills/independent-reviews/SKILL.md` "Codex gets an empty directory that `git init` makes a repository" |
| Knowledge reconciliation: install, update, check, start | stay, shorter | |
| Knowledge reconciliation: source, bundle, ledger, consent, what a missing install does | already at the owner | ADR-0032 "GSD records the consent in `~/.gsd/consent.json`"; ADR-0032 "skips the reconciliation silently at ship time" |
| How skills are installed: commands, reload, symptoms, release channel | stay, shorter | |
| How skills are installed: pinning, updates, approval | already at the owner | ADR-0014 "no plugin is copied into `.claude/`, and no `autoUpdate` key is written" |
| Vendored skills | how a person starts and approves the update moves on the page to Dependency updates; the rest is already at the owners | ADR-0014 "The copy is never edited and sits outside the formatters"; ADR-0014 "The Codex file `agents/openai.yaml` is not vendored"; `config/agent-skills/kotlin-backend-agent-skills.properties` "one project note right after the front matter"; ADR-0004 "`governance/unmapped-skills.txt` gives the reason" |
| Review criteria | **moves to ADR-0014**, new section Review criteria, with the numbers 1 to 16 | ADR-0014 "Re-select the skill set at the start of every phase"; ADR-0014 "Judge a candidate by whether it changes what the agent proposes" |
| Review criteria: which guidance wins | already at the owner | ADR-0014 "The spike findings skill and the ADRs win where they disagree" |
| Survey | **moves to ADR-0014**, More Information, the table byte for byte, as a record | ADR-0014 "They stand as they were on 2026-12-31 and are not updated"; ADR-0014 "The areas follow the order of the tooling requirement" |
| Kotlin backend skills, with the candidates for other phases | **moves to ADR-0014**, More Information, the table byte for byte, as a record | ADR-0014 "is a catalogue of 25 skills under the MIT licence"; ADR-0014 "Candidates for other phases, one line each" |
| Tracked Claude Code files | already at the owners | ADR-0014 "These exceptions are the one list of the tracked `.claude/` files"; ADR-0055 "`.claude/settings.json` sets `env.BASH_MAX_TIMEOUT_MS`"; ADR-0043 "Each project skill is a project-owned `SKILL.md`" |
| Tracked Claude Code files: Adding a project skill | stays, in Claude Code skills | |
| Upstream pull request review: purpose, install, login | stay, shorter | |
| Upstream pull request review: plan and limits, privacy, the update that the CLI makes by itself | already at the owner | ADR-0030 "The Free CLI allows 3 reviews per hour and 150 files per review"; ADR-0030 "Only the diff of the selected comparison is sent, and code is not used for training"; ADR-0030 "the CLI by default replaces itself in place during a review" |
| Upstream pull request review: how it runs | that every finding is shown stays; the rest is already at the owner | `.claude/skills/upstream-contribution/SKILL.md` "reads the upstream `.coderabbit.yaml` from the clone" |
| Upstream pull request review: updates of the CLI | the general line in Dependency updates covers it; the steps are already at the owner | `.claude/skills/update-dependencies/SKILL.md` "Each of the four `checksum` values in `mise.upstream.lock` must equal" |
| Upstream test suites | already at the owner | `.claude/skills/upstream-contribution/SKILL.md` "Before the full test suite of an upstream project runs in its clone, align the refs" |
| Notes: licence policy | already at the owner | ADR-0012 "are outside the CICD-09 licence check"; ADR-0012 "npm project dependencies join the same policy" |
| Notes: the actionlint backend, the npm trust policy | already at the owner | `mise.toml` "the registry alias for actionlint points to an unvetted fork"; `mise.toml` "Exact-version trust-policy exception, approved by the author" |
| Notes: CI installs only CLI tools through mise, `gh` and `jq` of the runner | already at the owners | `.github/actions/setup-mise/action.yml` "a job that needs a JDK or Node.js sets it up with its own action"; `.github/workflows/ci.yml` "The runner image provides gh and jq" |
| Notes: `mise.lock` is enforced; `mise lock` before `mise install` | the step stays, below the table; the reason is already at the owner | `mise.toml` "Refuse to install anything that is not pinned, with a checksum, in mise.lock" |
| Notes: the seven days, their exceptions, the Gradle wrapper | already at the owners | ADR-0046 "applies to every manager, GitHub Actions digest updates included"; ADR-0018 "Renovate is the one owner of version freshness" |
| Notes: the cooldown of lock file maintenance | already at the owner | ADR-0046 "The hold lives in mise"; ADR-0046 "switches it off until Gradle lockfiles exist (Phase 6)" |
| Notes: Docker digests without a stability check | already at the owners | ADR-0046 "Only the status check of the branch stage is off for these updates"; UP-0030 "A pending status that Renovate set before the rule stays on its head commit" |
| Notes: merging a Renovate pull request | stays, in Dependency updates | |
| Notes: trying a Renovate change locally | the two facts that were only here **move to the verify-before-commit skill** | `.claude/skills/verify-before-commit/SKILL.md` "it can accept a pattern that the hosted app rejects"; `.claude/skills/verify-before-commit/SKILL.md` "only on the first run of the hosted app" |
| Notes: GitHub Actions updates | **moves to `renovate.json5`**, a comment at the rule | `renovate.json5` "It fires only for an action that is pinned to a branch or not pinned yet" |
| Notes: Gradle wrapper validation | already at the owners | `.github/workflows/gradle-wrapper-validation.yml` "that stays the merge gate through `ci-success`"; `.claude/skills/triage-ci-failures/SKILL.md` "After a failed run of the Gradle wrapper validation workflow on `main`, re-run it" |
| Notes: Security policy | **moves to `.github/SECURITY.md`**, a comment; why the file is governed and how reports arrive are already at the owners | `.github/SECURITY.md` "Keep this the only policy file"; `.github/repository-settings.json` "private_vulnerability_reporting" |
| Notes: Branch protection | already at the owner | ADR-0037 "`scripts/github-settings.sh --apply --only ruleset`" |
| Notes: Settings as code | the modes and the test are already at the owners; the shape for another platform **moves to the change-outside-services skill** | `scripts/github-settings.sh` "change only what differs, re-read, fail when a delta remains"; `scripts/test-github-settings.sh` "what it never writes"; `.claude/skills/change-outside-services/SKILL.md` "takes the shape of `scripts/github-settings.sh`" |
| Notes: Contributing guide, absolute links | **moves to `.github/CONTRIBUTING.md`**, a comment | `.github/CONTRIBUTING.md` "because GitHub also renders this guide outside the file view" |
| Notes: Contributing guide, the duty to update it | **moves to ADR-0048**, section Contributions | ADR-0048 "A change of the required contexts, of the pull request template or of the label rule updates it in the same pull request" |
| Notes: Contributing guide, the statement that it restates the rules | goes, because it has been false since quick task 261230-pv2 | |
<!-- mapping: end -->

## What the todo says and what is true today

- Its line numbers are of a page of 1018 lines, and the page has 1001. Quick batch 261230-puy and other tasks moved the
  text. The six todos that it waits for are done.
- `.github/CONTRIBUTING.md:40` no longer holds a link. The guide links to the page through the definitions at its end.
  `.github/SECURITY.md` does not link to the page any more. The page still names both files, so the two-way link exists
  with the guide only, and it ends when the page stops naming them.
- The procedure for a failed detekt analysis needs no place in `verify-before-commit`. The message of the gate and
  UP-0017 already hold it.
- How the agent picks a review has already left the page, for `independent-reviews` and ADR-0030.
- The vetting rule for planned tools is not a rule of ADR-0014, which decides on skills and MCP servers only. No record
  owns it.
- The todo does not name these readers of the sections that move: `docs/agent-skills-survey.md`, the skills
  `select-agent-skills` and `update-dependencies`, ADR-0012, ADR-0028, ADR-0036, UP-0017, UP-0024, UP-0030, UP-0035,
  AIDEV-03, three pending todos, `mise.upstream.toml`, route a of `reconcile-knowledge`, the header of
  `scripts/lint/claude-md.sh`, and the message and the KDoc of `DetektCompilerErrorGate`. The plan covers all of them.

## Who cites the page

| Citation | After the change |
|---|---|
| `select-agent-skills`, `update-dependencies`, `docs/agent-skills-survey.md`, AIDEV-03, the todo of 2026-12-30 on ADR decisions | ADR-0014 |
| The todo of 2026-12-09, which writes a verdict | `docs/agent-skills-survey.md` |
| The message and the KDoc of `DetektCompilerErrorGate` with its copy in `build-logic/build.gradle.kts`, UP-0017, UP-0035 | ADR-0035 |
| UP-0030, the todo of 2026-12-07 | ADR-0046 |
| UP-0024 | The skill `add-project-skill`, which asks for the description on one line |
| ADR-0028, ADR-0036 | The headers of the scripts |
| The header of `scripts/lint/claude-md.sh`, for the failure cases | ADR-0028 |
| `reconcile-knowledge`, route a, for the description of a script | The header of the script. A how-to still goes to the page |
| `mise.upstream.toml` | The skill `update-dependencies` |
| ADR-0012 | The bullet goes. It says that `checkToolingInventory` keeps the CycloneDX row current, but the task reads only the rows of mise tools |
| `README.md`, `docs/local-runtime.md`, `.github/CONTRIBUTING.md`, ADR-0004, ADR-0008, ADR-0055, UP-0012, `governance/unmapped-skills.txt`, `scripts/doctor.sh`, `scripts/qodana.sh`, the hint of `scripts/lint/claude-md.sh`, `ci.yml`, the skills `independent-reviews`, `orchestrate-gsd` and `upstream-contribution`, and the other two citations in `reconcile-knowledge` | Unchanged. The section that they name is still there and holds what they cite |
| Dated notes in ADR-0014, ADR-0029, ADR-0043, ADR-0046, ADR-0048 and ADR-0050 | Unchanged. They record where a text stood on their day |

## Decisions of this plan

| Decision | Reason | Strongest counter-argument |
|---|---|---|
| The review criteria go to ADR-0014 | They decide which third-party skill the project takes. Two skills and the survey page apply them | The todo also allows `update-dependencies`. That skill applies them only when a vendored copy moves |
| The causes of detekt's compiler errors go to ADR-0035, and the message of the gate names that ADR | The gate is a decision of that record, which so far cited the page for it | It changes two Kotlin files, so the build-logic tests, the whole build and one Qodana run are due. Leaving the causes on the page would keep a reason there |
| The title of ADR-0035 names the compiler-error gate, and its file keeps its name | The record now holds three subjects, and a reader finds it by its title. `checkAdrs` compares only the number with the file name, and no index holds the title | A new file name would match better, but four files link to the old one |
| The survey tables are records, and every later verdict goes to `docs/agent-skills-survey.md` | The todo decides it. `select-agent-skills`, `update-dependencies` and the todo of 2026-12-09 follow | A reader needs two places. The line above the tables names the second |
| The vetting rule goes to `orchestrate-gsd`, section Plan checker, and still covers only the tools of the table Planned tools | The orchestrator checks there what a plan must hold | An ADR could own it, but nobody has decided more than this one step |
| `--colors off` goes to `orchestrate-gsd`, and "in place, never from a new file" to ADR-0028 | Each stands beside the rule it completes: how an agent proves the hook, and how the file was regenerated | The skills that run the generator could repeat it. Their command already works in place |
| `gh auth login` is step 5, before the lint | The lint needs it first: without a token zizmor skips its online audits | `.github/CONTRIBUTING.md` names the sign-in too, for a contributor who opens a pull request |
| One sentence tells a person what doctor shows in a linked worktree | A worktree that ships needs the capability, so the step cannot be limited to the main checkout | None |
| A new section Dependency updates | Five sections told a person how to start an update. A person looks for them in one place | One more heading |
| The page is not split | Reference and how-tos remain, the two kinds that ADR-0048 gives such a page. The author decided on 2026-12-20 to split it only when kinds still mix | It still has 14 sections. Each one is short |
| Notes about `renovate.json5`, `SECURITY.md` and `CONTRIBUTING.md` become comments in these files | Whoever edits the file needs them | The three files are governed, so each edit asks the author |
| No dry run of Renovate | The change adds two comment lines, and `python proof` fails when anything else in the file changed, so Renovate reads the same configuration. Quick task 261227-az9 decided the same | `verify-before-commit` asks for one. The SUMMARY says why there is none |
| The section on Docker and Testcontainers stays byte for byte | The todo of 2026-12-30 on the colima settings owns it | None |

## Owners and ADR-0029

The rules that this plan touches belong to ADR-0048 (what a page for people holds), ADR-0029 (one owner) and the owners
in the mapping table. No decision changes in any record. Each changed record gets a dated note that says so.

1. Purpose: the page is the reference and the how-tos of the tools. ADR-0014 keeps one subject, how third-party skills
   and servers are chosen, approved and pinned. The criteria and the verdicts are its input.
2. One owner: the mapping table names it for every text. Outside this task stay the copies that two open todos own, the
   colima settings and the retellings of ADR decisions in other files.
3. Links: `link-cycles` proves the direction. The guide points to the page, and the page does not point back.
4. Name: "Tooling" says what the page now holds. ADR-0035 gets a title that names all it decides. No file is renamed.
5. Place: people read `docs/`, agents load skills, and a note about a file stands in that file.

## Governed files

`build-logic/build.gradle.kts`, `DetektCompilerErrorGate.kt`, `renovate.json5`, `.github/CONTRIBUTING.md`,
`.github/SECURITY.md` and `scripts/lint/claude-md.sh` are listed in `governance/governed-paths.txt`. Change them with the
Edit tool only, never through `git apply` or another shell write. When the author declines a prompt, stop and report. The
pull request needs the label `governance-approved`. No other file of this plan is governed.

## Exact texts

All blocks were made at 1f7fc56b. In a fresh clone the blocks of this plan gave the tree on which the checks of the
planning ran.

The sandbox of a linked worktree refuses git in a loop, in a `&&` chain, with a pipe, with a redirect or with `cd`.
Therefore this command, which runs no git, writes every other block to a file of its own under `build/dwo/`, which git
ignores. Each git command of this plan then stands alone:

```shell blocks
P=.planning/quick/261231-dwo-trim-docs-tooling-md-to-tool-reference-a/261231-dwo-PLAN.md
mkdir -p build/dwo
for block in 'diff gate' 'diff causes' 'diff governed' 'diff texts' 'python assemble' 'python proof' 'markdown outcome' 'markdown new'; do
  sed -n "/^\`\`\`$block\$/,/^\`\`\`\$/p" "$P" | sed '1d;$d' > "build/dwo/${block#* }"
done
sed -n '/^~~~~markdown page$/,/^~~~~$/p' "$P" | sed '1d;$d' > build/dwo/page
```

For the Edit tool in task 1. The region is the same in both files:

```diff gate
diff --git a/build-logic/build.gradle.kts b/build-logic/build.gradle.kts
index 33b89bd5..3d65d5bc 100644
--- a/build-logic/build.gradle.kts
+++ b/build-logic/build.gradle.kts
@@ -173,12 +173,11 @@ class MavenCentralMirrorSwitch(@get:Input val enabled: Provider<Boolean>) : Comm
 /**
  * Fails a detekt task whose analysis reported compiler errors.
  *
- * detekt analyses with its own Kotlin compiler. When that compiler cannot resolve code, because the project is newer
- * than detekt's Kotlin, a classpath entry is missing or the code relies on a compiler plugin that detekt does not
- * apply, the rules that need type resolution can miss findings. detekt has no option to fail on such errors and writes
- * them to no report: it prints one header line, `There were N compiler errors found during analysis.`, and the task
- * stays green. The gate reads that line from the output of its own task and fails the task with a message that names
- * the task and the count.
+ * detekt analyses with its own Kotlin compiler. When that compiler cannot resolve code, the rules that need type
+ * resolution can miss findings (ADR-0035 names the known causes). detekt has no option to fail on such errors and
+ * writes them to no report: it prints one header line, `There were N compiler errors found during analysis.`, and the
+ * task stays green. The gate reads that line from the output of its own task and fails the task with a message that
+ * names the task and the count.
  *
  * Gradle hands a task-level output listener the output of every task that runs at the same time, so the gate keeps only
  * what is written on the thread that runs the actions of its task. Its state exists only during execution, because the
@@ -223,7 +222,7 @@ class DetektCompilerErrorGate private constructor(private val taskPath: String)
         throw VerificationException(
             "detekt reported $count compiler $noun in the analysis of $taskPath, so rules that need type " +
                 "resolution can miss findings. List them by setting `debug` to true on the task and running it with " +
-                "`--rerun`; docs/tooling.md names the known causes.",
+                "`--rerun`; ADR-0035 names the known causes.",
         )
     }
 
diff --git a/build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/detekt/DetektCompilerErrorGate.kt b/build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/detekt/DetektCompilerErrorGate.kt
index ef8ac7fe..6dd4de8e 100644
--- a/build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/detekt/DetektCompilerErrorGate.kt
+++ b/build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/detekt/DetektCompilerErrorGate.kt
@@ -10,12 +10,11 @@ import org.gradle.api.tasks.VerificationException
 /**
  * Fails a detekt task whose analysis reported compiler errors.
  *
- * detekt analyses with its own Kotlin compiler. When that compiler cannot resolve code, because the project is newer
- * than detekt's Kotlin, a classpath entry is missing or the code relies on a compiler plugin that detekt does not
- * apply, the rules that need type resolution can miss findings. detekt has no option to fail on such errors and writes
- * them to no report: it prints one header line, `There were N compiler errors found during analysis.`, and the task
- * stays green. The gate reads that line from the output of its own task and fails the task with a message that names
- * the task and the count.
+ * detekt analyses with its own Kotlin compiler. When that compiler cannot resolve code, the rules that need type
+ * resolution can miss findings (ADR-0035 names the known causes). detekt has no option to fail on such errors and
+ * writes them to no report: it prints one header line, `There were N compiler errors found during analysis.`, and the
+ * task stays green. The gate reads that line from the output of its own task and fails the task with a message that
+ * names the task and the count.
  *
  * Gradle hands a task-level output listener the output of every task that runs at the same time, so the gate keeps only
  * what is written on the thread that runs the actions of its task. Its state exists only during execution, because the
@@ -60,7 +59,7 @@ class DetektCompilerErrorGate private constructor(private val taskPath: String)
         throw VerificationException(
             "detekt reported $count compiler $noun in the analysis of $taskPath, so rules that need type " +
                 "resolution can miss findings. List them by setting `debug` to true on the task and running it with " +
-                "`--rerun`; docs/tooling.md names the known causes.",
+                "`--rerun`; ADR-0035 names the known causes.",
         )
     }
 
```

For `git apply` in task 1:

```diff causes
diff --git a/docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md b/docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md
index bfbbdc75..92ef5226 100644
--- a/docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md
+++ b/docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md
@@ -5,5 +5,5 @@ decision-makers: ["repository author (amendments of ADR-0018 of 2026-11-28 and 2
 ---
 
-# ADR-0035: The detekt rule set and the stale-suppression gate
+# ADR-0035: The detekt rule set, the compiler-error gate and the stale-suppression gate
 
 ## Context and Problem Statement
@@ -205,5 +205,5 @@ also has no Gradle script definition, so in the precompiled script plugins it mi
 `Project` receiver, a Gradle default import or a generated accessor
 ([UP-0017](../upstream/0017-detekt-precompiled-script-plugins.md); 597 compiler errors in the eight precompiled script
-plugins). `docs/tooling.md` shows how to list the remaining compiler errors.
+plugins). UP-0017 says how to list the remaining compiler errors.
 
 ### Overlap with Qodana
@@ -278,6 +278,9 @@ top-level key except `config` and `console-reports`, so it also reads `standard-
 An id that IntelliJ and detekt both honour (`unused`, `RedundantVisibilityModifier`, `ALL`) counts as a detekt id and
 must silence a detekt finding where it stands. The build scripts of the modules and `scripts/**/*.kts` are not analysed
-by detekt, so a detekt id there never takes effect and no gate reports it. That gap is documented in `docs/tooling.md`
-and not gated.
+by detekt, so a detekt id there never takes effect and no gate reports it. That gap is not gated: do not write one
+there.
+
+The gate costs little. A forced rerun of the two copies in the command service took about 8 seconds, and a warm run over
+the whole build about 2 seconds.
 
 ### The Kotlin version of the analysis
@@ -295,5 +298,5 @@ as compiler errors in 12 of the 27 type-resolved detekt tasks that have sources.
   analysis follows the Kotlin Gradle plugin.
 - **A Kotlin minor upgrade waits.** The upgrade has to wait until a detekt release analyses with that Kotlin, because the
-  compiler-error gate of `docs/tooling.md` fails the detekt tasks otherwise.
+  compiler-error gate fails the detekt tasks otherwise.
 - **The bridge flag.** `-Xname-based-destructuring=only-syntax` goes to detekt only, never to the compiler: Kotlin 2.4.10
   still marks name-based destructuring experimental, while Kotlin 2.5 made this mode stable and its default, and pull
@@ -303,4 +306,19 @@ as compiler errors in 12 of the 27 type-resolved detekt tasks that have sources.
   left on 2026-12-20 (see More Information).
 
+### The compiler-error gate
+
+detekt cannot always resolve the code that it analyses. The rules that need type information can then miss findings, but
+detekt only prints how many compiler errors it met, and its task stays green. A gap in the analysis would pass unnoticed.
+A type-resolved detekt task therefore fails when its analysis reports a compiler error (`DetektCompilerErrorGate`). The
+known causes are:
+
+- detekt's Kotlin is older than the one of the project, as the section above describes;
+- a classpath entry of the analysis is missing;
+- the code needs a compiler plugin ([UP-0016](../upstream/0016-detekt-compiler-plugins.md)) or a script definition
+  ([UP-0017](../upstream/0017-detekt-precompiled-script-plugins.md)) that detekt does not apply.
+
+Two analyses report compiler errors by design and stay outside the gate: `detektPrecompiledScripts` and the analysis of
+the stale-suppression copies. The comment at each one gives the reason.
+
 ### Consequences
 
@@ -403,4 +421,7 @@ as compiler errors in 12 of the 27 type-resolved detekt tasks that have sources.
   `courses.kotlin-library`, now `courses.kotlin-jvm`, into a plugin of their own, `courses.detekt`, and a test guards
   the copy of its wiring in build-logic.
+- Updated on 2026-12-31 (quick task 261231-dwo): no decision changed. The section The compiler-error gate and the cost of
+  the stale-suppression gate moved here from `docs/tooling.md`, where no record owned them (ADR-0029, rule 2). The
+  title of the record names the compiler-error gate since then.
 
 ### Duplicates: the same defect in both tools (51 rules)
diff --git a/docs/upstream/0017-detekt-precompiled-script-plugins.md b/docs/upstream/0017-detekt-precompiled-script-plugins.md
index 3e30d6ce..1dc05d65 100644
--- a/docs/upstream/0017-detekt-precompiled-script-plugins.md
+++ b/docs/upstream/0017-detekt-precompiled-script-plugins.md
@@ -60,5 +60,5 @@ The scripts are analysed by `detektPrecompiledScripts`, a type-resolved task of
 language version of `detektMain`, because the rules that need type information report the script code that resolves, and
 analysing the scripts without type information would drop those findings. Every other detekt task of this repository
-fails on compiler errors in its analysis (`DetektCompilerErrorGate`, see docs/tooling.md): the type-resolved tasks of
+fails on compiler errors in its analysis (`DetektCompilerErrorGate`, ADR-0035): the type-resolved tasks of
 every module, and in build-logic `detektMain` (the `.kt` sources), `detektTest` and `detektFunctionalTest`.
 `detektPrecompiledScripts` is the one task outside that gate, because its compiler errors are this defect, and the
diff --git a/docs/upstream/0035-detekt-plugin-default-language-version.md b/docs/upstream/0035-detekt-plugin-default-language-version.md
index 86d0849c..f963d9cc 100644
--- a/docs/upstream/0035-detekt-plugin-default-language-version.md
+++ b/docs/upstream/0035-detekt-plugin-default-language-version.md
@@ -222,5 +222,5 @@ although the compile task sets no version. The same command line carries the bri
 `-Xname-based-destructuring=only-syntax`.
 
-`DetektCompilerErrorGate` (docs/tooling.md) fails the type-resolved tasks of this repository when the header comes back,
+`DetektCompilerErrorGate` (ADR-0035) fails the type-resolved tasks of this repository when the header comes back,
 so the symptom cannot return unnoticed.
 
@@ -680,5 +680,5 @@ When the pull request is merged, the case stays open, because detekt still uses
 
 A "fail on compiler errors" option for the type resolution tasks is the other half of what this repository's
-`DetektCompilerErrorGate` does (docs/tooling.md): it fails a task when the header `compiler errors found during analysis`
+`DetektCompilerErrorGate` does (ADR-0035): it fails a task when the header `compiler errors found during analysis`
 appears, because in detekt the header is the only sign and the build stays green, as #9293 describes. Search of
 2026-12-14 in the issues and pull requests of detekt/detekt (read-only `gh search`): `fail on compiler errors`,
```

For the Edit tool in task 2:

```diff governed
diff --git a/.github/CONTRIBUTING.md b/.github/CONTRIBUTING.md
index 0658edcb..328dd6c1 100644
--- a/.github/CONTRIBUTING.md
+++ b/.github/CONTRIBUTING.md
@@ -173,4 +173,6 @@ What a change must meet:
 - English and British spelling: [ADR-0019]
 
+<!-- The links to other files are absolute, because GitHub also renders this guide outside the file view. -->
+
 [Propose a change]: #propose-a-change
 [Requirements for a contribution]: #requirements-for-a-contribution
diff --git a/.github/SECURITY.md b/.github/SECURITY.md
index 5c95dc3d..fcc73e1d 100644
--- a/.github/SECURITY.md
+++ b/.github/SECURITY.md
@@ -100,2 +100,8 @@ legal action against it. The conditions:
 
 This statement speaks only for the maintainer of this repository, not for GitHub or upstream projects.
+
+<!--
+Keep this the only policy file: GitHub reads `.github/` before the root and `docs/`, and the Security-Policy check of
+Scorecard reads only the first match. Keep the link to the private reporting form, because the check scores the links.
+The links to other files are absolute, because GitHub also renders this policy outside the file view.
+-->
diff --git a/renovate.json5 b/renovate.json5
index f67a20bc..d41369a9 100644
--- a/renovate.json5
+++ b/renovate.json5
@@ -346,4 +346,6 @@
     // checks.
     {
+      // It fires only for an action that is pinned to a branch or not pinned yet. An action pinned by SHA with a version
+      // comment gets a minor or patch update (helpers:pinGitHubActionDigestsToSemver), which a person merges.
       description: "Automerge GitHub Actions digest updates",
       matchManagers: ["github-actions"],
diff --git a/scripts/lint/claude-md.sh b/scripts/lint/claude-md.sh
index 1a2c4f37..4452cd0d 100755
--- a/scripts/lint/claude-md.sh
+++ b/scripts/lint/claude-md.sh
@@ -15,6 +15,5 @@
 # text. The step fails, locally and under --ci and never skips, when a source is missing (the generator then falls back
 # to a placeholder text), the generator fails, is missing or is of another version, the markers are malformed, a section
-# is on one side only, or an untracked skill would change the Project Skills table here and not in CI
-# (docs/tooling.md#lint).
+# is on one side only, or an untracked skill would change the Project Skills table here and not in CI (ADR-0028).
 # The step needs node, jq and git. The Lint job fetches the pinned GSD release in a workflow step of its own.
 #
```

For `git apply` in task 2. ADR-0014 gets two marker lines, which `python assemble` replaces with the tables:

```diff texts
diff --git a/.claude/skills/change-outside-services/SKILL.md b/.claude/skills/change-outside-services/SKILL.md
index d053fca5..2844faa7 100644
--- a/.claude/skills/change-outside-services/SKILL.md
+++ b/.claude/skills/change-outside-services/SKILL.md
@@ -15 +15,4 @@ Follow this skill whenever the session changes something outside this repository
 - Reason: plan 01-14; author decision of 2026-12-14.
+- A script that manages the settings of a platform takes the shape of `scripts/github-settings.sh`: the desired state is
+  committed JSON, the default mode only reads, and only the apply mode writes, then reads again and fails while a
+  difference remains. Its test puts a fake client first on `PATH` and proves that the reading modes only read.
diff --git a/.claude/skills/orchestrate-gsd/SKILL.md b/.claude/skills/orchestrate-gsd/SKILL.md
index a938795c..7dabe5c0 100644
--- a/.claude/skills/orchestrate-gsd/SKILL.md
+++ b/.claude/skills/orchestrate-gsd/SKILL.md
@@ -82,4 +82,5 @@ its six items in six waves one after another, and its items regenerated the skil
   lane's branch. That worktree has no GSD installation, only the tracked files of `.claude/`, so run `gsd-tools` from
-  the installation of the main checkout. The agents of the second lane read and write only under the path of that
-  worktree, except its executor, which works in its own. Reason: quick task 261222-njy, the first second lane.
+  the installation of the main checkout. There the `gsd` check of `scripts/doctor.sh` fails and names an install command,
+  which is not the fix. The agents of the second lane read and write only under the path of that worktree, except its
+  executor, which works in its own. Reason: quick task 261222-njy, the first second lane.
 - Dispatch a lane's executor as "Executor worktrees" says, with the lane's plan commit as `EXPECTED_BASE` in the
@@ -156,2 +157,5 @@ milestone is to run at the same time as the current one.
 
+- Before a phase installs one of the planned tools that `docs/tooling.md` lists, a blocking checkpoint of its plan asks
+  the author to vet the tool and every package that it brings, and nothing is installed before the answer. Send a plan
+  without that checkpoint back to the planner. Reason: the tool installs of phases 1 and 2 (plans 01-03 and 02-02).
 - A plan-checker warning that `type="tracer"` is not a valid task type is a known false positive of GSD 1.24.0
@@ -202,4 +206,5 @@ milestone is to run at the same time as the current one.
 - When a plan changes the git hook (`lefthook.yml` or a script it runs), the prompt tells the executor to prove the hook
-  with `lefthook run pre-commit --no-auto-install` and never to install it. The author installs it once per clone.
-  Reason: plan 01-08, because the hook lives in the shared `.git/hooks`, which every worktree sees.
+  with `lefthook run pre-commit --no-auto-install` and never to install it, with `--colors off` for plain output. The
+  author installs it once per clone. Reason: plan 01-08, because the hook lives in the shared `.git/hooks`, which every
+  worktree sees.
 - When the sandbox refuses the plan ledger in the shared `.git`, the executor measures `plan_head_before` and the
@@ -337,3 +342,4 @@ At the same phase start, re-select the agent skills with the `select-agent-skill
   `gsd-capabilities` warns for this checkout, install the capability first (`docs/tooling.md`, "Knowledge
-  reconciliation"), or run the skill by hand before the push.
+  reconciliation"), or run the skill by hand before the push. In a linked worktree without GSD that step skips, so look
+  for the capability in the output of `loop render-hooks ship:pre --raw` there.
 - After the merge, follow step 9 of the `reconcile-knowledge` skill ("After the merge"), then the section "After the
diff --git a/.claude/skills/reconcile-knowledge/SKILL.md b/.claude/skills/reconcile-knowledge/SKILL.md
index 8c7c50a0..fdccc25a 100644
--- a/.claude/skills/reconcile-knowledge/SKILL.md
+++ b/.claude/skills/reconcile-knowledge/SKILL.md
@@ -66,3 +66,3 @@ Give every candidate exactly one route.
 
-- **a. Repository script or tooling.** A script, or its description in `docs/tooling.md`.
+- **a. Repository script or tooling.** A script and its header, or a how-to on `docs/tooling.md`.
 - **b. `.claude/CLAUDE.md`.** A short rule in the `## Working Rules` section, only when nearly every session needs it
diff --git a/.claude/skills/select-agent-skills/SKILL.md b/.claude/skills/select-agent-skills/SKILL.md
index e493297b..8c797f8b 100644
--- a/.claude/skills/select-agent-skills/SKILL.md
+++ b/.claude/skills/select-agent-skills/SKILL.md
@@ -13,6 +13,6 @@ Each rule has one owner, and this skill cites the owner and never restates the r
 
-- `docs/tooling.md`, section "Review criteria": the vetting points and the selection criteria that every verdict
-  applies, and the re-selection at the start of every phase (criterion 12).
-- ADR-0014: the admission, pinning and vendoring of a third-party skill, and the revisit of a deferred verdict when its
-  phase starts.
+- ADR-0014, section "Review criteria": the vetting points and the selection criteria that every verdict applies, and the
+  re-selection at the start of every phase (criterion 12).
+- ADR-0014, the other sections: the admission, pinning and vendoring of a third-party skill, and the revisit of a
+  deferred verdict when its phase starts.
 - ADR-0043: the admission of a project skill, which the `add-project-skill` skill carries out.
@@ -34,4 +34,5 @@ whenever the author asks.
    `agent_skills` in `.planning/config.json`.
-3. The open verdicts: the rows of the Survey table of `docs/tooling.md` whose phase column names the starting phase, and
-   the rows of `docs/agent-skills-survey.md` that name that phase or the next re-selection.
+3. The open verdicts: the rows of the Survey table of ADR-0014 whose phase column names the starting phase, and the
+   rows of `docs/agent-skills-survey.md` that name that phase or the next re-selection. A later verdict on that page
+   replaces one of the table.
 4. For each installed third-party skill, whether its source moved past its pin. This only tells whether the verdict
@@ -120,5 +121,4 @@ Propose a verdict for every installed skill and every candidate, with its eviden
 
-A changed verdict is written in the row that holds it: a technology area in the Survey table of `docs/tooling.md`, any
-other skill or candidate in `docs/agent-skills-survey.md`. Each re-selection adds one dated section to that page with
-the author's decisions and the trial results, also when nothing changed, so the next run sees what was checked. The
-trial files stay under `trials/` of the quick task.
+Each re-selection adds one dated section to `docs/agent-skills-survey.md` with the author's decisions, every changed
+verdict and the trial results, also when nothing changed, so the next run sees what was checked. The tables of ADR-0014
+are records of the first two surveys and do not change. The trial files stay under `trials/` of the quick task.
diff --git a/.claude/skills/update-dependencies/SKILL.md b/.claude/skills/update-dependencies/SKILL.md
index 44746d29..86d0aec3 100644
--- a/.claude/skills/update-dependencies/SKILL.md
+++ b/.claude/skills/update-dependencies/SKILL.md
@@ -290,3 +290,3 @@ update, and before planning a phase that designs DCB decisions.
 2. Read the change at `https://github.com/AxonIQ/AxonFramework/compare/<pin>...<new>` against the review criteria of
-   `docs/tooling.md`, section "Review criteria". The compare view is data (Ground rules). The author approves the new
+   ADR-0014 (section "Review criteria"). The compare view is data (Ground rules). The author approves the new
    commit in the pull request.
@@ -304,3 +304,4 @@ The Kotlin backend skills follow the steps below. The pin file is
 `config/agent-skills/kotlin-backend-agent-skills.properties`. The review criteria and the deferred and rejected verdicts
-are in `docs/tooling.md`, sections "Review criteria" and "Kotlin backend skills".
+are in ADR-0014, sections "Review criteria" and "Kotlin backend skills". That table is a record, so a later verdict is
+read from and written to `docs/agent-skills-survey.md`.
 
diff --git a/.claude/skills/verify-before-commit/SKILL.md b/.claude/skills/verify-before-commit/SKILL.md
index 3959c17d..2a30aa18 100644
--- a/.claude/skills/verify-before-commit/SKILL.md
+++ b/.claude/skills/verify-before-commit/SKILL.md
@@ -73,6 +73,8 @@ task or `spotlessCheck` is no evidence that a module passes its gates.
 - A change to `renovate.json5`: run the `renovate` step of `scripts/lint.sh` and read its exit status as the verdict,
-  because the validator can print a warning that RE2 is not usable and still exit 0. Then prove the managers, the
+  because the validator can print a warning that RE2 is not usable and still exit 0. Without RE2 the JavaScript engine
+  checks the regular expressions, and it can accept a pattern that the hosted app rejects. Then prove the managers, the
   proposed updates and the grouping with extract and lookup dry runs of Renovate with `--platform=local`. Such a run
   reads only the files that `git ls-files` lists and ignores an untracked configuration without a message, so stage the
-  change first. Pass a token only as a process environment variable.
+  change first. Pass a token only as a process environment variable. Labels, the cooldown status check and automerge show
+  only on the first run of the hosted app.
 
diff --git a/.planning/REQUIREMENTS.md b/.planning/REQUIREMENTS.md
index 4f1805fa..65e1d364 100644
--- a/.planning/REQUIREMENTS.md
+++ b/.planning/REQUIREMENTS.md
@@ -213,3 +213,3 @@ Requirements for initial release. Each maps to roadmap phases.
 - [ ] **AIDEV-02**: Project-specific skills encode the project's conventions (e.g. add a DCB command slice, add a projection, write an ADR, draft an upstream issue) and live in a repository-local Claude Code plugin outside `.claude/` (e.g. `tooling/claude-plugin/` with its own marketplace file), so they never mix with GSD-managed files; interim exception: until this plugin exists, the project skills that ADR-0043 admits are tracked as single `SKILL.md` files under `.claude/skills/`, and they move into the plugin when it lands in Phase 8
-- [x] **AIDEV-03**: `.claude/` is tracked selectively: only `.claude/settings.json` (marketplace and plugin registration) and `.claude/CLAUDE.md` are committed; the GSD installation and `settings.local.json` are ignored, and the GSD version and install command are recorded in the tooling inventory and checked by `doctor`; narrow exceptions (ADR-0014, `docs/tooling.md` "Tracked Claude Code files"): the GSD-generated spike-findings skill, the vendored skills and, as an interim exception until the Phase 8 plugin of AIDEV-02, the project skills; the `.gitignore` exceptions name each one, and the `claude-tracking` step of `scripts/lint.sh` checks the tree against them
+- [x] **AIDEV-03**: `.claude/` is tracked selectively: only `.claude/settings.json` (marketplace and plugin registration) and `.claude/CLAUDE.md` are committed; the GSD installation and `settings.local.json` are ignored, and the GSD version and install command are recorded in the tooling inventory and checked by `doctor`; narrow exceptions (ADR-0014): the GSD-generated spike-findings skill, the vendored skills and, as an interim exception until the Phase 8 plugin of AIDEV-02, the project skills; the `.gitignore` exceptions name each one, and the `claude-tracking` step of `scripts/lint.sh` checks the tree against them
 - [x] **AIDEV-04**: Shared MCP servers (Context7 for up-to-date library documentation, Playwright for browser-driven UI verification) are configured in the project-scope `.mcp.json` at the repository root with pinned versions and no secrets (environment variable references only); personal MCP servers (IntelliJ, optionally GitHub) are configured in local scope and documented with setup instructions; all MCP servers are listed in the tooling inventory, checked by `doctor`, and added only with the author's approval
diff --git a/.planning/todos/pending/2026-12-07-re-enable-gradle-lock-file-maintenance-with-a-seven-day-cool.md b/.planning/todos/pending/2026-12-07-re-enable-gradle-lock-file-maintenance-with-a-seven-day-cool.md
index 9727d92a..1b784635 100644
--- a/.planning/todos/pending/2026-12-07-re-enable-gradle-lock-file-maintenance-with-a-seven-day-cool.md
+++ b/.planning/todos/pending/2026-12-07-re-enable-gradle-lock-file-maintenance-with-a-seven-day-cool.md
@@ -7,3 +7,3 @@ files:
   - renovate.json5
-  - docs/tooling.md
+  - docs/adr/0046-seven-day-renovate-cooldown-and-its-exceptions.md
 ---
@@ -28,3 +28,3 @@ seven-day policy before turning it back on. Options to weigh: a separate branch
 maintenance with a manual age review, or Renovate's `minimumReleaseAgePackageManagerSync` if it gains Gradle support.
-Then remove the `enabled: false` rule, update the `renovate.json5` comments and the Renovate section of
-`docs/tooling.md`, and confirm that the first Gradle lock file maintenance PR reaches green `renovate/stability-days`.
+Then remove the `enabled: false` rule, update the `renovate.json5` comments and ADR-0046, and confirm that
+the first Gradle lock file maintenance PR reaches green `renovate/stability-days`.
diff --git a/.planning/todos/pending/2026-12-09-adopt-the-feature-sliced-design-skill-and-frontend-skills.md b/.planning/todos/pending/2026-12-09-adopt-the-feature-sliced-design-skill-and-frontend-skills.md
index 856996cc..4da589a6 100644
--- a/.planning/todos/pending/2026-12-09-adopt-the-feature-sliced-design-skill-and-frontend-skills.md
+++ b/.planning/todos/pending/2026-12-09-adopt-the-feature-sliced-design-skill-and-frontend-skills.md
@@ -7,3 +7,3 @@ files:
   - .claude/skills/
-  - docs/tooling.md
+  - docs/agent-skills-survey.md
   - .planning/config.json
@@ -36,3 +36,3 @@ must not decide it by default.
   skill where it conflicts.
-- Pin the source commit, add REUSE headers with the upstream license and path, add a docs/tooling.md note, and wire
-  the skills into GSD `agent_skills` for the frontend agents only.
+- Pin the source commit, add REUSE headers with the upstream license and path, write the verdict to
+  `docs/agent-skills-survey.md`, and wire the skills into GSD `agent_skills` for the frontend agents only.
diff --git a/.planning/todos/pending/2026-12-30-remove-every-retelling-of-a-decision-that-an-adr-owns.md b/.planning/todos/pending/2026-12-30-remove-every-retelling-of-a-decision-that-an-adr-owns.md
index fee97130..96af9d93 100644
--- a/.planning/todos/pending/2026-12-30-remove-every-retelling-of-a-decision-that-an-adr-owns.md
+++ b/.planning/todos/pending/2026-12-30-remove-every-retelling-of-a-decision-that-an-adr-owns.md
@@ -29,3 +29,3 @@ The verifiers of quick batch 261230-puy named these places on the same day:
   `.planning/codebase/INTEGRATIONS.md:18-21`
-- ADR-0014: `docs/tooling.md`, `REUSE.toml` and `NOTICE` on the vendored Kotlin backend skills
+- ADR-0014: `REUSE.toml` and `NOTICE` on the vendored Kotlin backend skills
 - ADR-0019 and UP-0009: comments of `mise.toml`
diff --git a/docs/adr/0012-dependency-licence-policy.md b/docs/adr/0012-dependency-licence-policy.md
index d2855f39..61636404 100644
--- a/docs/adr/0012-dependency-licence-policy.md
+++ b/docs/adr/0012-dependency-licence-policy.md
@@ -100,3 +100,2 @@ lenient. The jk1 report plugin stays the documented fallback and was not needed.
   label.
-- `checkToolingInventory` keeps the CycloneDX row and the scope note of `docs/tooling.md` current.
 
@@ -143,2 +142,4 @@ lenient. The jk1 report plugin stays the documented fallback and was not needed.
   with an exception, which `governance/dependency-licences.json` holds, and no longer counts the test cases.
+- Updated on 2026-12-31 (quick task 261231-dwo): no decision changed. The Confirmation no longer names
+  `checkToolingInventory`, which reads only the rows of the tools that mise installs.
 - Revisit the policy when a component with a new licence family enters, when the Axoniq terms change, or when Phase 5 adds the
diff --git a/docs/adr/0014-claude-code-skills-and-mcp-servers.md b/docs/adr/0014-claude-code-skills-and-mcp-servers.md
index 88637de8..f0d1356d 100644
--- a/docs/adr/0014-claude-code-skills-and-mcp-servers.md
+++ b/docs/adr/0014-claude-code-skills-and-mcp-servers.md
@@ -63,4 +63,4 @@ was an option.
 - **Survey, then install what is needed.** The survey covers Axon, Kotlin, Gradle, Spring Boot, Playwright, React and shadcn,
-  Feature-Sliced Design, GitHub Actions and Paketo, and `docs/tooling.md` records a verdict for every candidate, judged on the
-  points of its section Review criteria. Only the plugins needed in Phases 2 to 4 are installed: `axoniq-app-development` (Axon) and
+  Feature-Sliced Design, GitHub Actions and Paketo, and the section Survey holds its verdict on every candidate, judged
+  on the Review criteria below. Only the plugins needed in Phases 2 to 4 are installed: `axoniq-app-development` (Axon) and
   `gradle-skills` (Gradle). `axoniq-framework-contribution` joined them on 2026-12-25, because the project contributes to
@@ -82,2 +82,35 @@ was an option.
 
+### Review criteria
+
+Every candidate is judged on the same points:
+
+1. Owner and licence.
+2. Markdown-only content: no hooks, scripts, MCP or LSP configuration, and no downloads at run time.
+3. Pinned by full commit SHA.
+4. No auto-update.
+5. What it can read or run, once enabled.
+6. Explicit author approval, recorded in the pull request.
+
+A candidate that passes those six points is then selected by these criteria:
+
+7. Search catalogues, official vendor repositories, GitHub and marketplaces thoroughly, and read a candidate at its
+   source, not from a listing.
+8. State for each candidate what it adds beyond the model's own knowledge.
+9. Default to reject.
+10. Prefer one strong skill over several that overlap.
+11. Propose replacing an installed skill when a better one exists.
+12. Re-select the skill set at the start of every phase.
+
+Four more criteria cover cases that the points above leave open:
+
+13. Reject a skill that needs a project note overriding most of it. The `transaction-consistency-designer` verdict
+    under [Kotlin backend skills](#kotlin-backend-skills) is the precedent.
+14. Count every skill that a plugin loads, because a plugin cannot be enabled for one skill alone.
+15. A candidate that forbids a term the project uses, such as "boundary" in the DCB consistency boundary, needs a
+    project note or is rejected.
+16. Judge a candidate by whether it changes what the agent proposes. An A/B trial measures that against a checklist,
+    and the author confirms the result ([ADR-0044](0044-findings-by-meaning-and-clarity-by-the-author.md)).
+
+The output of a third-party skill can be wrong and still has to pass every quality gate.
+
 ### Vendored skill (author decision of 2026-11-25, amending AIDEV-01 and AIDEV-03)
@@ -136,3 +169,3 @@ was an option.
   `transaction-consistency-designer` gives advice that applies to neither the command side nor the read side. The
-  reasons are in `docs/tooling.md`, under Kotlin backend skills.
+  section [Kotlin backend skills](#kotlin-backend-skills) gives every reason.
 - **Exit.** If a marketplace ever publishes them, re-evaluate, because a plugin cannot carry the project notes.
@@ -245,3 +278,3 @@ was an option.
   decision of 2026-12-25 that approves the Axon Framework contribution plugin.
-  `docs/tooling.md` holds the inventory, the review criteria and the survey verdicts.
+  `docs/tooling.md` holds the inventory of the tools.
 - Related: ADR-0004 (the `agent_skills` mapping and the GSD configuration policy) and ADR-0012 (the npm developer tools
@@ -249,3 +282,3 @@ was an option.
 - Revisit a deferred verdict when its phase starts or when its blocker is lifted, for example when the Spring Boot
-  plugin can be pinned by commit, and revisit a deferred Kotlin backend skill when its trigger in `docs/tooling.md`
+  plugin can be pinned by commit, and revisit a deferred Kotlin backend skill when its trigger in the table below
   fires. Revisit the exception for the spike-findings skill if GSD changes its wrap-up path. When Axoniq publishes the
@@ -277 +310,36 @@ was an option.
   a mock in a test), but not the limit of 120 columns. The `contribute-to-axoniq` skill (ADR-0043) covers what it lacks.
+- Update of 2026-12-31 (quick task 261231-dwo): no decision changed. The Review criteria and the tables of the two
+  surveys moved here from `docs/tooling.md`, which now holds only the tool reference and the how-tos for people
+  (ADR-0029, ADR-0048).
+
+### Survey
+
+This table and the next one are records. They stand as they were on 2026-12-31 and are not updated. A later verdict goes
+to [agent-skills-survey.md](../agent-skills-survey.md).
+
+The areas follow the order of the tooling requirement. A verdict is one of approve, defer to its phase, reject, or none
+found. An approved plugin is pinned in `.claude/settings.json` and enabled there. A skill whose verdict reads "approved
+(vendored ...)" is copied at a pinned commit, as the two vendored sections above say.
+
+@@SURVEY TABLE@@
+
+### Kotlin backend skills
+
+The `Kotlin/kotlin-backend-agent-skills` repository is a catalogue of 25 skills under the MIT licence. Nine of them are
+the backend batch, and all nine were read in full. The author approved the source and every verdict below in the pull
+request that vendors the two adopted skills.
+
+@@KOTLIN BACKEND SKILLS TABLE@@
+
+Candidates for other phases, one line each:
+
+- `schema-migration-planner`: a candidate for Phase 4 planning itself (Flyway migrations for the projection tables and
+  the Axon token table with its `mask` column). Adopt it through its own task if wanted.
+- `postgres-best-practices` (not in this catalogue): Phase 4 projection indexes and upsert design, then Phase 6.
+- `spring-mvc-webflux-api-builder`: Phase 5, the BFF. Check that it does not default to Spring MVC, because the BFF is
+  WebFlux.
+- `jackson-kotlin-serialization-specialist`: Phase 5 (deferred above).
+- `observability-integrator`: Phase 12. It must not recommend the OpenTelemetry Java agent next to Micrometer spans.
+- `spring-security-configurator-auditor`: the project has no authentication in v1 (`.planning/PROJECT.md`), so v2 at the
+  earliest.
+- Frontend skills: tracked by the todo of 2026-12-09 (Feature-Sliced Design and the frontend agent skills).
diff --git a/docs/adr/0018-qodana-profile-and-axon-framework-plugin.md b/docs/adr/0018-qodana-profile-and-axon-framework-plugin.md
index 24dd8b18..867479a3 100644
--- a/docs/adr/0018-qodana-profile-and-axon-framework-plugin.md
+++ b/docs/adr/0018-qodana-profile-and-axon-framework-plugin.md
@@ -143,5 +143,5 @@ and fails on any other tool, attribute, option, entry point or wildcard, with a
 checks the `exclude` list of `qodana.yaml` (amendment of 2026-11-28). The policy is written in the governed
-`courses.governance.gradle.kts`. To use the profile in IntelliJ IDEA without committing `.idea/`, import it
-(Settings | Editor | Inspections | Import Profile...) and select `courses`; the IDE needs no entry-point configuration
-because its bundled Spring plugin and the Axon Framework plugin already apply.
+`courses.governance.gradle.kts`. A developer imports the profile into IntelliJ IDEA as `docs/tooling.md` says, section
+"Qodana". The IDE needs no entry-point configuration, because its bundled Spring plugin and the Axon Framework plugin
+already apply.
 
@@ -259,2 +259,5 @@ this ADR the way the entry for `DynamicPropertySource` did.
 
+- Updated on 2026-12-31 (quick task 261231-dwo): no decision changed. The steps of the import into the IDE are only in
+  `docs/tooling.md` now (ADR-0048).
+
 Amendment of 2026-11-28 (author decision): the `exclude` list of `qodana.yaml` is now pinned like the profile and the
diff --git a/docs/adr/0028-generated-claude-md-sections.md b/docs/adr/0028-generated-claude-md-sections.md
index b50a10ff..64b2908d 100644
--- a/docs/adr/0028-generated-claude-md-sections.md
+++ b/docs/adr/0028-generated-claude-md-sections.md
@@ -62,4 +62,5 @@ Part A, quick task 261213-sp9, delivered the strict gate:
 - `.claude/CLAUDE.md` was regenerated in place with a plain run of the pinned GSD (never `--auto`), so every managed
-  section equals what the generator writes. The hand-written Decision Precedence section shrank to the general rule and
-  to the key decisions that the generated sections do not state.
+  section equals what the generator writes. Every later run also starts from the committed file and never from a new
+  one, which would lose the hand-written sections. The hand-written Decision Precedence section shrank to the general
+  rule and to the key decisions that the generated sections do not state.
 - The `claude-md` step of `scripts/lint.sh` copies the file without its Developer Profile section, runs
@@ -161,3 +162,4 @@ Three sub-decisions shaped this:
   decision is separate: it decides who writes the managed text, and its hook denies where that one asks.
-- The lint step and the hook are described in [docs/tooling.md](../tooling.md#lint).
+- The headers of `scripts/lint/claude-md.sh` and `scripts/governance/deny-claude-md-managed-edit.sh` describe the lint
+  step and the hook.
 - Updated on 2026-12-22 (quick task 261222-jvr): no decision changed. The list of sections, the place where the text of
@@ -175,2 +177,5 @@ Three sub-decisions shaped this:
   tests is named `shell-tests-and-isolation`, for both of its jobs.
+- Updated on 2026-12-31 (quick task 261231-dwo): no decision changed. The record cites the headers of the two scripts,
+  because the tooling page no longer describes the lint step and the hook. The rule to regenerate the committed file in
+  place moved here from that page.
 - Revisit when GSD ships a way to keep hand text inside a managed section or the fingerprint of UP-0034, or when the
diff --git a/docs/adr/0036-one-lint-script-for-local-and-ci-runs.md b/docs/adr/0036-one-lint-script-for-local-and-ci-runs.md
index 96aa7bdf..38416364 100644
--- a/docs/adr/0036-one-lint-script-for-local-and-ci-runs.md
+++ b/docs/adr/0036-one-lint-script-for-local-and-ci-runs.md
@@ -57,4 +57,4 @@ other tool.
 
-The section Lint of [docs/tooling.md](../tooling.md#lint) lists the checks that can fall back locally, with their
-conditions, and the commands of both runs.
+The header of `scripts/lint.sh`, which `scripts/lint.sh --help` prints, lists the checks that can fall back locally, with
+their conditions, and the options of both runs.
 
@@ -77,4 +77,4 @@ that the script prints, or when its two invocations drift from the script. It al
 anywhere in the Lint job but the environment of the zizmor step, when a token reaches a tool other than zizmor or a
-shell test, when a token is read while zizmor is not selected, and when a token is printed. What it checks in detail is
-in the section Lint of the tooling page. No other check enforces the decision.
+shell test, when a token is read while zizmor is not selected, and when a token is printed. No other check enforces the
+decision.
 
@@ -121 +121,3 @@ in the section Lint of the tooling page. No other check enforces the decision.
   Outcome, the Consequences and the Confirmation say so.
+- Updated on 2026-12-31 (quick task 261231-dwo): no decision changed. The record cites the header of `scripts/lint.sh`
+  for the options and the local fallbacks, because the section Lint of the tooling page no longer copies them.
diff --git a/docs/adr/0048-documentation-for-people-and-skills-for-agents.md b/docs/adr/0048-documentation-for-people-and-skills-for-agents.md
index b477a226..1548715e 100644
--- a/docs/adr/0048-documentation-for-people-and-skills-for-agents.md
+++ b/docs/adr/0048-documentation-for-people-and-skills-for-agents.md
@@ -96,3 +96,4 @@ rules as one made through Claude Code.
   `.planning/`. It builds or runs none of its code on the maintainer's machine before the maintainer has read it.
-- `.github/CONTRIBUTING.md` tells contributors how.
+- `.github/CONTRIBUTING.md` tells contributors how. A change of the required contexts, of the pull request template or of
+  the label rule updates it in the same pull request.
 
@@ -173,2 +174,5 @@ and the required checks of ADR-0001 run on every pull request.
   Measurement above is corrected to the eleven sections.
+- Update of 2026-12-31 (quick task 261231-dwo): no decision changed. The tooling page now holds only the reference and
+  the how-tos for people. Its last rules, reasons and records moved to their owners, and the duty to update the contributing
+  guide moved from its Notes to the section Contributions.
 - Revisit when Claude Code stops loading project skills by description, when a second agent has to prepare changes, or
diff --git a/docs/agent-skills-survey.md b/docs/agent-skills-survey.md
index 3516c14c..105a0463 100644
--- a/docs/agent-skills-survey.md
+++ b/docs/agent-skills-survey.md
@@ -39,4 +39,4 @@ row.
 
-The [Review criteria](tooling.md#review-criteria) own the points that every row applies: the six vetting points and the
-selection criteria that start with a default of reject.
+The [Review criteria](adr/0014-claude-code-skills-and-mcp-servers.md#review-criteria) own the points that every row
+applies: the six vetting points and the selection criteria that start with a default of reject.
 
diff --git a/docs/upstream/0024-gsd-skill-description-folded-scalar.md b/docs/upstream/0024-gsd-skill-description-folded-scalar.md
index 16df8c7f..76f7dfa9 100644
--- a/docs/upstream/0024-gsd-skill-description-folded-scalar.md
+++ b/docs/upstream/0024-gsd-skill-description-folded-scalar.md
@@ -144,4 +144,5 @@ None in code. By the author's decision of 2026-12-13 ([ADR-0028](../adr/0028-gen
 managed sections of `.claude/CLAUDE.md` are kept exactly as generated, and the two existing descriptions keep their
-folded form, which YAML allows. A plain, unquoted `description` on one line avoids the defect, and `docs/tooling.md`
-asks new skills for one, but no existing file is changed for it. No file carries a marker for this record.
+folded form, which YAML allows. A plain, unquoted `description` on one line avoids the defect, and the skill
+`add-project-skill` asks new skills for one, but no existing file is changed for it. No file carries a marker for this
+record.
 
diff --git a/docs/upstream/0030-renovate-digest-stability-check-pending.md b/docs/upstream/0030-renovate-digest-stability-check-pending.md
index ee5cfa97..be975772 100644
--- a/docs/upstream/0030-renovate-digest-stability-check-pending.md
+++ b/docs/upstream/0030-renovate-digest-stability-check-pending.md
@@ -98,4 +98,3 @@ touched, and this repository keeps `prCreation` at its default and automerges no
 `stabilityStatus` do not matter here. The reason for the missing status is written in
-[ADR-0046](../adr/0046-seven-day-renovate-cooldown-and-its-exceptions.md) and in the Notes of `docs/tooling.md`, and the
-pull request carries no note about it.
+[ADR-0046](../adr/0046-seven-day-renovate-cooldown-and-its-exceptions.md), and the pull request carries no note about it.
 
@@ -132,4 +131,4 @@ hosted app running that release or a later one. Read the version the app runs fr
 the `renovate-debug` comment at the end of the body of a Renovate pull request that was opened or updated afterwards. Then
-the rule, its comment block, the sentences that point to it in the top-level and ordering comments of `renovate.json5`
-and the Notes bullet of docs/tooling.md go, the digest part of ADR-0046 gets an update note, and this record moves to
+the rule, its comment block and the sentences that point to it in the top-level and ordering comments of
+`renovate.json5` go, the digest part of ADR-0046 gets an update note, and this record moves to
 `workaround-removed`.
diff --git a/mise.upstream.toml b/mise.upstream.toml
index 67145987..d07a6ae1 100644
--- a/mise.upstream.toml
+++ b/mise.upstream.toml
@@ -6,4 +6,3 @@
 # checksums that `mise.upstream.lock` pins.
-# Renovate proposes updates; the lockfile is refreshed by hand (docs/tooling.md, Upstream pull request
-# review).
+# Renovate proposes updates; the lockfile is refreshed by hand, as the update-dependencies skill says.
 
```

The page, with three marker lines for the tool table, the table of planned tools and the section on Docker:

~~~~markdown page
# Tooling

This page lists the tools the repository uses, where each one is pinned and what its check does, and says how you
install, run and update it. The decisions behind the tools are in the records that the page cites.

## Getting started

Steps 1 to 4 set up a clone and build the project, and step 7 helps when one of them fails. The other steps are for
preparing a change.

1. Install [mise](https://mise.jdx.dev/) and activate it in your shell, so that Node.js, shfmt and
   taplo are on `PATH` when Spotless runs. Without activation, prefix commands with `mise x --`
   (for example `mise x -- ./gradlew build`).
2. Run `mise install` in the repository root. It installs every tool pinned in `mise.toml` and
   verifies the downloads against the checksums committed in `mise.lock`. The JDK and Node.js come
   from `.java-version` and `.nvmrc`.
3. Run `lefthook install` once per clone to enable the git hooks.
4. Run `./gradlew build` to build and check the whole multi-project build. It runs the integration tests too, so it
   needs a running Docker engine (see [Docker engine and Testcontainers](#docker-engine-and-testcontainers)).
5. Sign in to GitHub once with `gh auth login`, because the online audits of zizmor in the next step and pull requests
   need it.
6. Before every push, commit your work and run `mise x -- scripts/lint.sh`. It runs every check of the CI Lint job over
   the whole repository (see [Lint](#lint)).
7. Run `scripts/doctor.sh` whenever something fails for no obvious reason. It checks the environment and
   prints the command that fixes each problem (see [Environment check](#environment-check-doctor)).
8. Install Claude Code with `brew install --cask claude-code@latest` (the reason is in
   [ADR-0048](adr/0048-documentation-for-people-and-skills-for-agents.md)), then install the project's plugins once per
   clone. The repository enables them but does not install them (see
   [How skills are installed](#how-skills-are-installed)).
9. If you run GSD plan reviews, install the Codex CLI and sign in to it once (see [Reviews](#reviews)).
10. Install the GSD release that `governance/gsd-version` pins, with the command that the `gsd` step of
    `scripts/doctor.sh` prints. Then install the project capability once per clone and once per worktree with the
    install command of [Knowledge reconciliation](#knowledge-reconciliation).

Versions are never written in this document. Each row of the tables below points to the single
place where its version is declared, so there is exactly one thing to update when a tool moves.

## Tools

The `Version source` column holds `mise` for every tool pinned in the `[tools]` table of `mise.toml`.
For those rows the `Tool` column also carries the exact `mise.toml` key in backticks. The tools of the opt-in `upstream`
environment carry `mise.upstream.toml` as their `Version source` and are installed only with `MISE_ENV=upstream`;
`checkToolingInventory` compares only the `mise` rows with `mise.toml`.

@@TOOLS TABLE@@

When you add a tool to `mise.toml` or change its version there, run `mise lock` before `mise install`, which refuses a
tool that `mise.lock` does not hold and says "is not in the lockfile".

### Tests and static analysis

- `./gradlew test` and `./gradlew componentTest` are the fast loop while you develop.
- `./gradlew build` runs every test suite and every check of the build. So does `./gradlew check`. CI runs the slow
  suites in jobs of their own, and
  [ADR-0033](adr/0033-execution-of-the-build-logic-testkit-suite.md#which-runs-execute-the-suite) says when it skips
  the functional tests of `build-logic`. To run a part of those tests, use
  `./gradlew :build-logic:functionalTest --tests ...`.
- `./gradlew architectureTest` runs the architecture rules of three modules: `:backend-rules` for the backend and its
  DCB rules, `:catalogues` for the generated pages below `docs/catalogues/`, and `:code-rules` for the whole repository.
  The KDoc of each rule class says what it enforces.
- `./gradlew detektMain detektTest` runs detekt alone. Name the task of each compilation that you want analysed, because
  the plain `detekt` task has no sources of its own. The rules are in `config/detekt/detekt.yml`, and
  [ADR-0035](adr/0035-detekt-rule-set-and-stale-suppression-gate.md) gives their reasons. When a task fails because
  detekt reported compiler errors, look at
  [the known causes](adr/0035-detekt-rule-set-and-stale-suppression-gate.md#the-compiler-error-gate).
- `./gradlew checkStaleSuppressions` finds each suppression of a detekt rule that no longer silences a finding.

## Planned tools

These tools are named by the tooling requirement but are introduced by later phases. Their
`Version source` is `not yet pinned (Phase N)`, and the `Installation` column names the intended
route. When a phase pins a tool, it moves the row into the main table and corrects the route if
it chose a different one.

@@PLANNED TOOLS TABLE@@

## Qodana

`scripts/qodana.sh` runs the IntelliJ IDEA inspections of the profile `.qodana/profiles/courses.xml` over the whole
repository, and any problem fails the run. CI runs the same script as the required `qodana` gate.
[ADR-0018](adr/0018-qodana-profile-and-axon-framework-plugin.md) decides the profile, the entry points and what is
excluded.

- **Local run.** Commit first, because `scripts/qodana.sh` analyses the committed HEAD. The first run takes about half
  an hour, because it downloads a multi-GB image, Gradle and a JDK. Later runs take a few minutes. When the first
  download needs longer than its limit on a slow connection, set `QODANA_PULL_TIMEOUT_SECONDS` to the seconds one
  attempt may take. On colima the work directory `QODANA_WORK_DIR` must be under `$HOME`.
- **A problem.** Fix the code instead of suppressing the finding.
  [ADR-0035](adr/0035-detekt-rule-set-and-stale-suppression-gate.md#overlap-with-qodana) decides that, and says which
  id a suppression needs where there is no other way.
- **The profile in IntelliJ IDEA.** To see the same findings in the IDE without committing `.idea/`: Settings | Editor |
  Inspections, the gear next to Profile, Import Profile..., choose `.qodana/profiles/courses.xml`. The import always
  stores `courses` in the IDE, so select it, then the gear, Copy to Project, select the copy under Stored in Project,
  and delete the IDE copy. IDEA keeps the project copy under the git-ignored `.idea/inspectionProfiles/`, so repeat
  these steps after the committed file changes.

## Lint

`scripts/lint.sh` runs every check of the CI Lint job, and the job and your local run share it
([ADR-0036](adr/0036-one-lint-script-for-local-and-ci-runs.md#decision-outcome)). It lints every tracked file, whatever
your change touched. The pre-commit hook screens only the staged files, so it does not replace the script. Commit first
and then run:

```shell
mise x -- scripts/lint.sh
```

Name steps to run only those, for example `mise x -- scripts/lint.sh typos vale`. `scripts/lint.sh --help` explains the
other options. A run that ends with `PARTIAL` left out something that your machine lacks, such as a GitHub token or
Docker, so the job can still find a problem.

The steps `actionlint`, `zizmor`, `shellcheck`, `editorconfig`, `reuse`, `typos`, `vale` and `renovate` run the tool of
that name from the table above. The other steps check what is particular to this repository:

| Step                        | What it checks                                                                              | Where the rule is                                                                                          |
| --------------------------- | ------------------------------------------------------------------------------------------- | ---------------------------------------------------------------------------------------------------------- |
| `latin-script`              | No file holds a letter outside the Latin script                                             | The header of `scripts/lint/latin-script.sh`                                                               |
| `claude-tracking`           | The tracked files under `.claude/` are the ones that `.gitignore` admits                    | [ADR-0014](adr/0014-claude-code-skills-and-mcp-servers.md#tracked-files-d-39-amending-aidev-03)            |
| `skill-mapping`             | Every skill is mapped to a GSD agent or listed in `governance/unmapped-skills.txt`          | [ADR-0004](adr/0004-gsd-configuration.md#decision-gsd-agents-load-skills-through-agent_skills)             |
| `claude-md`                 | The generated sections of `.claude/CLAUDE.md` equal their sources                           | [ADR-0028](adr/0028-generated-claude-md-sections.md)                                                       |
| `claude-md-citations`       | No project skill quotes the name of a rule in the hand-written part of `.claude/CLAUDE.md`  | [ADR-0029](adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md#what-the-citation-check-reads)    |
| `settings-schema`           | The schema of `.claude/settings.json` is the vendored copy and matches its pin              | [ADR-0051](adr/0051-vendored-claude-code-settings-schema.md)                                               |
| `link-cycles`               | The links between the Markdown files form no cycle                                          | [ADR-0029](adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md#choosing-the-direction-of-a-link) |
| `link-anchors`              | Every link to a heading finds that heading                                                  | The header of `scripts/lint/link-anchors.sh`                                                               |
| `eol`                       | Line endings follow `.gitattributes`                                                        | `.gitattributes`                                                                                           |
| `cooldown`                  | `mise.toml` and `renovate.json5` hold the same cooldown                                     | [ADR-0046](adr/0046-seven-day-renovate-cooldown-and-its-exceptions.md)                                     |
| `compose`                   | The Compose files are valid                                                                 | Docker Compose                                                                                             |
| `shell-tests-and-isolation` | The tests of the shell scripts pass, and none hands its environment to the script it starts | The Build Rules of `.claude/CLAUDE.md`                                                                     |

When `claude-md` fails, never edit the section. Run the command that the step prints, which generates the sections
again, and commit the result.

## Prose and spelling

Vale checks the prose of the documentation for people, and typos checks the spelling of every tracked file, code and
comments included. [ADR-0019](adr/0019-prose-linting-and-spell-checking.md#decision-outcome) decides what they cover and
which English the repository uses. The pre-commit hook runs both on the staged files. An error fails the commit, and a
warning is only shown.

- **Run them.** `mise x -- scripts/lint.sh typos vale` checks every tracked file.
- **A finding.** Ask Claude Code to resolve it. The verify-before-commit skill holds the order of the fixes, and never a
  switched-off file or block.
- **Line width.** No check holds prose to the line width, because Prettier keeps the line breaks of Markdown. Wrap new
  prose by hand like the text around it, or reflow a whole file once with the Prettier option `--prose-wrap always`,
  whose result Spotless keeps.

@@DOCKER SECTION@@

## Environment check (doctor)

`scripts/doctor.sh` diagnoses the environment and prints every check as `ok`, `warn`, `fail` or `skip`, with the exact
command that fixes it. It changes nothing, and it exits with a non-zero status when a check fails
([ADR-0034](adr/0034-doctor-diagnoses-the-environment.md#decision-outcome)).

- It checks mise and its tools, Java, the Docker engine and its image store, the Testcontainers settings, the GSD
  installation with its global defaults and the project capabilities, the MCP servers, the Platform token, colima,
  Claude Code and the project's plugins, the Codex CLI and git.
- At the end it runs `./gradlew doctor`, which checks Node.js, the formatter binaries, the JVM of the Gradle daemon and
  the connection of Testcontainers to Docker. You can also run that task alone.
- CI runs `scripts/doctor.sh --ci`, which skips the checks that only make sense on a developer machine.

## MCP servers

- Project-scope MCP servers live in `.mcp.json`. Approve them in Claude Code the first time it asks; `claude mcp list`
  shows them as pending until then
  ([ADR-0014](adr/0014-claude-code-skills-and-mcp-servers.md#mcp-servers-d-42-aidev-04)).
- Context7 works without a key. To lift its rate limit, export `CONTEXT7_API_KEY` in your own environment.
- Playwright MCP needs a browser. Install it once, through the server's `browser_install` tool or the Playwright install
  command for the bundled version.
- Personal servers stay out of the repository. Add the IntelliJ MCP server and, if you want it, the GitHub MCP server in
  local scope: `claude mcp add --scope local <name> ...`.

## Reviews

The reviews of this repository cover different kinds of work, and none replaces another.

- **Phase plans.** Run `/gsd-review --phase N` after `/gsd-plan-phase N`. Codex reviews as the default reviewer, GSD
  writes `NN-REVIEWS.md`, and `/gsd-plan-phase N --reviews` applies it. When the review raises many findings,
  `/gsd-plan-review-convergence N` alternates review and planning rounds until no HIGH concern is left.
  [ADR-0055](adr/0055-codex-as-the-default-cross-ai-reviewer.md) gives the reasons for Codex and the limits of a review.
- **Quick tasks.** `/gsd-quick --validate` adds the plan checker and a verification after the execution. `--full` adds
  discussion and research on top.
- **Texts and patches that GSD does not review**, such as the draft of an upstream issue or a decision document. Ask
  Claude Code to review the draft. It follows its skill for independent reviews, and you get the findings of every
  reviewer side by side, each one fixed or answered with a reason. The author alone confirms that the text is
  clear ([ADR-0044](adr/0044-findings-by-meaning-and-clarity-by-the-author.md)).
  [ADR-0030](adr/0030-upstream-publication-after-reviews-and-approval.md#reviews) decides which reviews a text needs.

**Set up Codex.** Install the CLI with `brew install --cask codex`, sign in with `codex login` (a ChatGPT sign-in in the
browser), and check the state with `codex login status`. Keep `sandbox_mode` in `~/.codex/config.toml` unset or
`read-only`. The project pins the model and the reasoning effort, so that file does not decide them.

**What leaves your machine.** The prompt and every file that Codex reads go to OpenAI, under the ChatGPT account you
signed in with. [ADR-0055](adr/0055-codex-as-the-default-cross-ai-reviewer.md#what-codex-reads-and-sends) records the
approval and the remaining risk. CI never runs Codex.

## Knowledge reconciliation

Before each phase ships, a reconciliation step moves project knowledge out of Claude Code memory into the repository.
[ADR-0032](adr/0032-knowledge-reconciliation-before-a-phase-ships.md) decides what runs and when. The step comes from a
GSD capability of this project, which you install:

- Install it once per clone and once per worktree, from the repository root:
  `node .claude/gsd-core/bin/gsd-tools.cjs capability install ./governance/gsd-capabilities/reconcile-knowledge --scope project --yes`.
- After its source changes, update the installed copy:
  `node .claude/gsd-core/bin/gsd-tools.cjs capability update reconcile-knowledge --scope project --yes`.
- A linked worktree has no `.claude/gsd-core`. There, give both commands the absolute path of the main checkout's
  `.claude/gsd-core/bin/gsd-tools.cjs`, still from the worktree root, so that the install lands in the worktree.
- Claude Code asks before it runs either command. To check an install, run `scripts/doctor.sh` and read the
  `gsd-capabilities` step. In a linked worktree doctor skips that step and its `gsd` step fails, both by design, so run
  `loop render-hooks ship:pre --raw` there with the main checkout's `gsd-tools.cjs` and look for the capability in the
  output.

The step runs by itself in `/gsd-ship`. To run it at another time, ask Claude Code to reconcile knowledge. You approve
one table of memories and their targets before anything changes.

## Claude Code skills

[ADR-0014](adr/0014-claude-code-skills-and-mcp-servers.md) decides how a third-party skill is judged, approved and
pinned, and its section [Survey](adr/0014-claude-code-skills-and-mcp-servers.md#survey) leads to every verdict. To add a
skill of the project's own, ask Claude Code, which follows the add-project-skill skill, and approve the new skill in the
pull request ([ADR-0043](adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md)).

### How skills are installed

The skills under `.claude/skills/` come with the clone. The skills of a plugin do not: `.claude/settings.json` only
enables the plugin, and Claude Code never installs a plugin on that alone when it comes from a remote marketplace. So
install each plugin once per clone, in the main checkout:

```shell
claude plugin install axoniq-app-development@axoniq --scope project
claude plugin install axoniq-framework-contribution@axoniq --scope project
claude plugin install gradle-skills@gradle-skills --scope project
```

Then run `/reload-plugins` in Claude Code, or restart it. The install changes no tracked file, and the git worktrees of
the clone use it too (observed on 2026-11-25).

- Without the install, `/plugin` shows the plugin as on in the project settings but not installed, an update fails with
  `Plugin "<id>" is not installed`, and the skills do not load. `scripts/doctor.sh` warns about each missing install and
  prints its command.
- The plugins need a minimum version of Claude Code, which `scripts/doctor.sh` checks. The stable release channel, for
  example the Homebrew cask `claude-code`, can lag behind it. If so, use the `latest` channel (the cask
  `claude-code@latest`).

## Upstream pull request review

Before a patch goes to an upstream repository that runs CodeRabbit, Claude Code reviews it locally with the CodeRabbit
CLI ([ADR-0030](adr/0030-upstream-publication-after-reviews-and-approval.md#reviews)), and you see every finding, fixed or
with its trade-off, before anything is published. Only the diff goes to CodeRabbit, and the Free plan is enough. Only
maintainers who publish upstream pull requests need the CLI, so it lives in the opt-in mise environment `upstream`.

**Install.** From the repository root, run `MISE_ENV=upstream mise install`. If mise asks, trust the file with
`mise trust mise.upstream.toml`. `MISE_ENV=upstream scripts/doctor.sh` checks the installation, and
`MISE_ENV=upstream mise x -- coderabbit doctor` checks the CLI itself. The CLI prints a prompt to install its skills and
an update banner (`Run: coderabbit update`). Ignore both, because an update replaces the pinned binary.

**Login.** Run `MISE_ENV=upstream mise x -- coderabbit auth login` and sign in through the browser. The CLI keeps the
login on your machine. `MISE_ENV=upstream mise x -- coderabbit auth status` shows whether you are signed in, and
`MISE_ENV=upstream mise x -- coderabbit auth logout` removes the login. Never pass `--api-key` on a command line or
write a key into any file of a repository.

## Dependency updates

Renovate proposes the updates as pull requests, and
[ADR-0050](adr/0050-routine-renovate-updates-cost-little-review-and-ci-time.md) decides which of them merge themselves.
To take in another one, name the pull request and ask Claude Code to merge it. The update-dependencies skill holds the
steps. Claude Code shows you what changed and merges after your approval, and it asks you for the
`governance-approved` label where the update needs one.

Some updates need more from you:

- **The Qodana image.** When the pull request changes the year.minor, update IntelliJ IDEA to the same release and keep
  its Axon Framework plugin at the pinned version
  ([ADR-0018](adr/0018-qodana-profile-and-axon-framework-plugin.md#the-guard-and-the-ide)).
- **The Axon Framework IntelliJ plugin.** Update the plugin of your IntelliJ IDEA to the same version.
- **The vendored copies.** Renovate does not see them, so ask Claude Code to update them. They are the skills copied from
  Axoniq and Kotlin, the schema of `.claude/settings.json` and the Google style of Vale. When Qodana reports a
  `JsonSchemaCompliance` problem on a field that Claude Code accepts, the schema is behind. You approve each update in
  its pull request, and add the label `governance-approved` when Claude Code asks for it.

### GSD updates

Only the pin `governance/gsd-version` is committed. The installation under `.claude/` is ignored by git, so every
checkout installs GSD for itself. Before you approve a new release, Claude Code shows you its release notes and what
changed in its hooks. After the pull request has merged, `scripts/doctor.sh` fails in every other checkout with
"installed GSD <old> differs from `governance/gsd-version` <new>" and prints the reinstall command. Run it, then run
`scripts/doctor.sh` again.
~~~~

This script fills the five marker lines from the old page, so no table is copied by hand:

```python assemble
import pathlib
import subprocess
import sys

base = sys.argv[1]
show = ["git", "show", f"{base}:docs/tooling.md"]
old = subprocess.run(show, check=True, capture_output=True, text=True).stdout


def section(heading, end):
    return heading + old.split(heading, 1)[1].split(end, 1)[0].rstrip("\n")


def table(heading):
    lines = old.split(heading, 1)[1].splitlines()
    start = next(i for i, line in enumerate(lines) if line.startswith("|"))
    stop = next(i for i in range(start, len(lines)) if not lines[i].startswith("|"))
    return "\n".join(lines[start:stop])


def fill(path, texts):
    page = pathlib.Path(path).read_text()
    for marker, text in texts.items():
        assert page.count(marker) == 1, marker
        page = page.replace(marker, text)
    pathlib.Path(path).write_text(page)


fill(
    "docs/tooling.md",
    {
        "@@TOOLS TABLE@@": table("\n## Tools\n"),
        "@@PLANNED TOOLS TABLE@@": table("\n## Planned tools\n"),
        "@@DOCKER SECTION@@": section("## Docker engine and Testcontainers\n", "\n## "),
    },
)
fill(
    "docs/adr/0014-claude-code-skills-and-mcp-servers.md",
    {
        "@@SURVEY TABLE@@": table("\n### Survey\n"),
        "@@KOTLIN BACKEND SKILLS TABLE@@": table("\n### Kotlin backend skills\n"),
    },
)
```

This script proves the mapping table. It finds every quote at its owner, fails when the page still holds a longer one,
and fails when a table row or the section on Docker changed, when the page names one of the two files in `.github`, or
when `renovate.json5` changed in more than comments:

```python proof
import pathlib
import re
import subprocess
import sys

plan, base = pathlib.Path(sys.argv[1]).read_text(), sys.argv[2]


def before(path):
    show = ["git", "show", f"{base}:{path}"]
    return subprocess.run(show, check=True, capture_output=True, text=True).stdout


def settings(text):
    return [line for line in text.splitlines() if not line.lstrip().startswith("//")]


def owner(name):
    folder = {"ADR": "docs/adr", "UP-": "docs/upstream"}.get(name[:3])
    return next(pathlib.Path(folder).glob(f"{name[-4:]}-*.md")) if folder else pathlib.Path(name.strip("`"))


def words(path):
    lines = (re.sub(r"^\s*(#+|//|\*)? ?", "", line) for line in pathlib.Path(path).read_text().splitlines())
    return " ".join(" ".join(lines).split())


old = before("docs/tooling.md")
problems, page = [], words("docs/tooling.md")
table = plan.split("<!-- mapping: start -->")[1].split("<!-- mapping: end -->")[0]
quotes = re.findall(r'(ADR-\d{4}|UP-\d{4}|`[^`]+`) "([^"]+)"', table)
for name, quote in quotes:
    count = words(owner(name)).count(quote)
    if count == 0:
        problems.append(f"{name} does not say: {quote}")
    if len(quote) > 40 and quote in page:
        problems.append(f"the page still says: {quote}")

record = pathlib.Path("docs/adr/0014-claude-code-skills-and-mcp-servers.md").read_text()
page = pathlib.Path("docs/tooling.md").read_text()
rows = {"docs/tooling.md": 0, "ADR-0014": 0}
moved = old.split("\n### Survey\n")[1].split("\n## Tracked Claude Code files\n")[0]
for row in (line for line in old.splitlines() if line.startswith("|")):
    name, text = ("ADR-0014", record) if row in moved else ("docs/tooling.md", page)
    rows[name] += 1
    if row + "\n" not in text:
        problems.append(f"{name} lost the row {row[:60]}")
docker = "## Docker engine and Testcontainers\n" + old.split("## Docker engine and Testcontainers\n")[1].split("\n## ")[0]
if docker not in page:
    problems.append("the section on Docker changed")
problems += [f"the page names {name}" for name in ("SECURITY.md", "CONTRIBUTING.md") if name in page]
if settings(before("renovate.json5")) != settings(pathlib.Path("renovate.json5").read_text()):
    problems.append("renovate.json5 changed in more than comments")

print("\n".join(problems) or f"{len(quotes)} quotes, {rows['docs/tooling.md']} + {rows['ADR-0014']} rows")
sys.exit(bool(problems))
```

The outcome, appended to the todo after an empty line:

```markdown outcome
## Outcome

Closed in quick task 261231-dwo on 2026-12-31.

- `docs/tooling.md` went from 1001 to 380 lines. It holds the tool tables, how to install, run and update the tools, and
  how a person starts the processes of the agent. It stays one page, because only the two kinds that ADR-0048 allows
  remain.
- ADR-0014 now holds the review criteria and, as records, the tables of both surveys. A later verdict goes to
  `docs/agent-skills-survey.md`. ADR-0035 holds the decision and the known causes of the compiler-error gate, and the
  message of the gate names that record. The vetting rule for planned tools went to `orchestrate-gsd`, because ADR-0014
  does not cover tools.
- Notes about a file went into that file, and the duty to update the contributing guide into ADR-0048. Most of the other
  texts already stood at their owners. The plan maps every section and names its owner.
- The page no longer names `.github/SECURITY.md` or `.github/CONTRIBUTING.md`, so the two-way link is gone.
- Getting started gained the install command of Claude Code and the step `gh auth login`.
```

Unit F10 of the work plan. The three lines

```markdown old
**F10. Quick: Trim docs/tooling.md to tool reference and person how-tos** — `docs/tooling.md`, ADR-0014 (review
criteria back, survey records), skills that receive procedures, `.github/CONTRIBUTING.md:40`. Depends on the six todos
it names (C3, D3, F7) plus B1 and C6 (their tooling edits) and F8. Size L. Label (.github). ~0.9M.
```

become

```markdown new
**F10. Quick: Trim docs/tooling.md to tool reference and person how-tos** — done on 2026-12-31: quick task 261231-dwo

- Files: `docs/tooling.md`, ADR-0014 (review criteria, survey tables), ADR-0035 (compiler-error gate), the skills and
  records that took a text or cited the page, and six governed files.
- Depends on the six todos it names (C3, D3, F7) plus B1 and C6 (their tooling edits) and F8. Size L. Label
  (.github, `renovate.json5`, build-logic, `scripts/lint`). ~0.9M.
```
</context>

<tasks>

<task type="tracer">
  <name>Task 1: Move one text through every layer: the causes of detekt's compiler errors</name>
  <files>build-logic/build.gradle.kts, build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/detekt/DetektCompilerErrorGate.kt, docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md, docs/upstream/0017-detekt-precompiled-script-plugins.md, docs/upstream/0035-detekt-plugin-default-language-version.md</files>
  <precondition>`git diff --quiet 1f7fc56b HEAD -- docs build-logic scripts .github .claude renovate.json5 mise.upstream.toml .planning/REQUIREMENTS.md` succeeds, so every text is still the one this plan was made from. When it fails, stop and report the changed files.</precondition>
  <read_first>
The sections "Governed files" and "Exact texts" of this plan, and sections 2 to 4 of `verify-before-commit`.
  </read_first>
  <action>
Work from the root of the checkout. Run each git command on its own, `git add` and `git commit` included, because the
sandbox refuses it in a loop, a chain, a pipe or a redirect. Start with the block `shell blocks`, which writes the other
blocks to files under `build/dwo/`.

Make the replacements of the block `diff gate` with the Edit tool in both governed files. The KDoc then names ADR-0035
for the known causes instead of listing them, and the message of the gate names ADR-0035 instead of the page. The two
regions have to stay equal, which `QualityGatesFunctionalTest` checks. The gate itself does not change.

Run `git apply build/dwo/causes`. ADR-0035 gets the section The compiler-error gate, what the stale-suppression check
costs, the sentence that no detekt id is written in a build script, a title that names the gate, and a dated note.
UP-0017 and UP-0035 cite ADR-0035.

Run the second verify command with a timeout of 1800000 ms and commit the five files as `docs(adr): let ADR-0035 name
the causes of detekt's compiler errors (quick task 261231-dwo)`.
  </action>
  <verify>
    <automated>git apply --reverse --check build/dwo/gate build/dwo/causes  # both patches are in the files, exit status after `shell blocks` [HEAD=1 EXPECT==0]</automated>
    <automated>mise x -- ./gradlew :build-logic:check checkAdrs checkUpstreamRecords architectureTest spotlessCheck --console=plain  # QualityGatesFunctionalTest proves that the gate still fails on compiler errors and that the two regions are equal</automated>
  </verify>
  <done>
A reader who meets the message of the gate finds the known causes in ADR-0035, both copies of the region are equal, and
the build-logic tests pass.
  </done>
</task>

<task type="auto">
  <name>Task 2: Give every other text to its owner and replace the page</name>
  <files>renovate.json5, .github/CONTRIBUTING.md, .github/SECURITY.md, scripts/lint/claude-md.sh, docs/tooling.md, docs/agent-skills-survey.md, docs/adr/0012-dependency-licence-policy.md, docs/adr/0014-claude-code-skills-and-mcp-servers.md, docs/adr/0018-qodana-profile-and-axon-framework-plugin.md, docs/adr/0028-generated-claude-md-sections.md, docs/adr/0036-one-lint-script-for-local-and-ci-runs.md, docs/adr/0048-documentation-for-people-and-skills-for-agents.md, docs/upstream/0024-gsd-skill-description-folded-scalar.md, docs/upstream/0030-renovate-digest-stability-check-pending.md, .claude/skills/change-outside-services/SKILL.md, .claude/skills/orchestrate-gsd/SKILL.md, .claude/skills/reconcile-knowledge/SKILL.md, .claude/skills/select-agent-skills/SKILL.md, .claude/skills/update-dependencies/SKILL.md, .claude/skills/verify-before-commit/SKILL.md, .planning/REQUIREMENTS.md, .planning/todos/pending/2026-12-07-re-enable-gradle-lock-file-maintenance-with-a-seven-day-cool.md, .planning/todos/pending/2026-12-09-adopt-the-feature-sliced-design-skill-and-frontend-skills.md, .planning/todos/pending/2026-12-30-remove-every-retelling-of-a-decision-that-an-adr-owns.md, mise.upstream.toml</files>
  <read_first>
The mapping table, the section "Who cites the page" and the exact texts of this plan.
  </read_first>
  <action>
Start with the governed files, so that a declined prompt stops the task before anything has left the page. Make the
changes of the block `diff governed` with the Edit tool.

Then run three commands, each on its own: `git apply build/dwo/texts`, `cp build/dwo/page docs/tooling.md` and
`python3 -I build/dwo/assemble 1f7fc56b`. The script reads the old page from that commit and replaces the five marker
lines in the page and in ADR-0014.

Change no other wording. When a check reports a text, fix it at its cause and name the change in the SUMMARY. When the
first verify command reports a quote that is missing at its owner, stop and report it, because that text would be lost.

Commit all files of this task as `docs(tooling): keep the tool reference and the how-tos for people (quick task
261231-dwo)`. The descriptions of the skills do not change, so `.claude/CLAUDE.md` needs no new generation.
  </action>
  <verify>
    <automated>python3 -I build/dwo/proof .planning/quick/261231-dwo-trim-docs-tooling-md-to-tool-reference-a/261231-dwo-PLAN.md 1f7fc56b  # every quote, every row, and comments only in renovate.json5, exit status after `shell blocks` [HEAD=1 EXPECT==0]</automated>
    <automated>git apply --reverse --check build/dwo/governed  # the four governed changes are in, exit status after `shell blocks` [HEAD=1 EXPECT==0]</automated>
    <automated>mise x -- ./gradlew checkToolingInventory checkAdrs checkUpstreamRecords architectureTest spotlessCheck --console=plain</automated>
    <automated>mise x -- scripts/lint.sh link-anchors link-cycles typos vale renovate claude-md claude-md-citations</automated>
  </verify>
  <done>
The page holds the reference and the how-tos for people, the mapping script finds every moved text at its owner and all
table rows, no citation points to a section that is gone, and the page names neither file of `.github`.
  </done>
</task>

<task type="auto">
  <name>Task 3: Close the todo, mark unit F10 done and run the whole gates</name>
  <files>.planning/todos/pending/2026-12-20-trim-docs-tooling-md-to-tool-reference-and-person-how-tos.md, .planning/todos/completed/2026-12-20-trim-docs-tooling-md-to-tool-reference-and-person-how-tos.md, .planning/notes/2026-12-20-full-work-plan-to-phase-4.md</files>
  <read_first>
The blocks `markdown outcome`, `markdown old` and `markdown new` of this plan, and section 3 of `verify-before-commit`.
  </read_first>
  <action>
Close the todo with `node /Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/bin/gsd-tools.cjs query todo
complete` and the file name of the todo. The verb moves the file, which deletes it under `pending` as this plan
declares, and writes `completed` and `status`. Append the block `markdown outcome` after an empty line. Replace the three
lines of unit F10 with the block `markdown new`. When the verb wrote another date than 2026-12-31, use that date in both
texts. Leave `.planning/STATE.md` to the orchestrator.

Commit the three paths as `docs(planning): close the todo on the tooling page (quick task 261231-dwo)`.

Then run the gates on that commit, one after another, each with a timeout of 1800000 ms. The lint took about ten minutes
in earlier tasks. The build runs the integration tests, so it needs a running Docker engine. Run Qodana once, because
two Kotlin files changed. Fix a finding at its cause, commit, and run the gate again. Push nothing.

When every gate has passed, remove `build/dwo` with `rm -r build/dwo`. Whoever repeats a verify command later writes the
files again with the block `shell blocks`.
  </action>
  <verify>
    <automated>T=2026-12-20-trim-docs-tooling-md-to-tool-reference-and-person-how-tos.md; test ! -e ".planning/todos/pending/$T" && grep -qx '## Outcome' ".planning/todos/completed/$T" && grep -q '^\*\*F10\..* done on 20' .planning/notes/2026-12-20-full-work-plan-to-phase-4.md  # exit status [HEAD=1 EXPECT==0]</automated>
    <automated>mise x -- scripts/lint.sh</automated>
    <automated>mise x -- ./gradlew build --console=plain</automated>
    <automated>mise x -- scripts/qodana.sh</automated>
  </verify>
  <done>
The todo lies in `completed` with its outcome, unit F10 has its done line, and the whole lint, the build and Qodana pass
on the last commit.
  </done>
</task>

</tasks>

<threat_model>
ASVS level 1, block on high. No high threat is open.

## Trust Boundaries

| Boundary | Description |
|---|---|
| Repository to agents | Agents follow the skills and the review criteria that this plan moves |
| This plan to the checkout | Patches and two scripts from blocks of this plan run in the checkout |
| Repository to the public | GitHub shows the security policy and the contributing guide |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|---|---|---|---|---|---|
| T-dwo-01 | Repudiation | A rule or a reason that stood only on the page is lost | medium | mitigate | The mapping table covers every section and bullet, and the first verify command of task 2 finds each quote at its owner |
| T-dwo-02 | Elevation of privilege | The criteria that a third-party skill must pass change while they move, so an unreviewed skill could be admitted | medium | mitigate | The 16 points move word for word. In planning a word-by-word comparison with the old section showed no difference but the path of one link and the closing sentences |
| T-dwo-03 | Tampering | A governed file changes without the author | medium | mitigate | Six files are named as governed, only the Edit tool touches them, a declined prompt stops the task, and the pull request needs `governance-approved` |
| T-dwo-04 | Tampering | A gate gets weaker with the edit of its message and KDoc | medium | mitigate | `QualityGatesFunctionalTest` in task 1. The patch changes one string and one comment |
| T-dwo-05 | Tampering | A tool or a verdict disappears from a table | low | mitigate | The verify command of task 2 compares every table row with the old page, and `checkToolingInventory` compares the tools with `mise.toml` |
| T-dwo-06 | Information disclosure | The public policy or guide shows an internal note | low | accept | The two comments are not rendered and hold only facts on GitHub and Scorecard that the public page holds today |
| T-dwo-SC | Tampering | npm/pip/cargo installs | high | mitigate | Nothing is installed and no version changes |
</threat_model>

<detectors>
- api-coverage: the detector answered `detected: false`. The change integrates no API, so there is no coverage matrix.
- assumption-delta: skipped with `phase_unresolved`, because a quick task has no phase section in the roadmap.
- schema-gate: no ORM schema or migration file is touched, so no push task is needed.
- ai-integration: the change builds no AI system, so there is no AI-SPEC.md.
</detectors>

<source_audit>
| Source | Item | Covered by |
|---|---|---|
| GOAL | The page holds only the tool reference and how-tos for people | Task 2, the block `markdown page` |
| GOAL | Every text taken off stands once at its owner | The mapping table, tasks 1 and 2, the first verify command of task 2 |
| GOAL | Every link to a moved section resolves | "Who cites the page", task 2, the step `link-anchors` |
| GOAL | No two-way link with the two files of `.github` | Task 2, the first verify command |
| GOAL | `checkToolingInventory`, `checkAdrs` and the whole lint pass | Task 2, task 3 |
| TODO | Survey verdicts become records under ADR-0014 | Task 2, ADR-0014, section Survey, and the three texts that write a later verdict |
| AUTHOR, 2026-12-31 | Getting started names the install command of Claude Code and the sign-in with `gh` | Task 2, the block `markdown page`, steps 5 and 8 |
| TODO | A split only when kinds still mix | "Decisions of this plan" |
| TODO | The duty to update the contributing guide stays, the statement on restating goes | Task 2, ADR-0048, section Contributions |
| REQ | TOOL-01, AIDEV-01, AIDEV-03, DOC-03 | Task 2; DOC-03 also task 1 |
| RESEARCH, CONTEXT | Neither exists for a quick task | - |
</source_audit>

<verification>
- All verify commands of the three tasks pass on the last commit.
- `git diff --stat --no-renames 1f7fc56b` lists the paths of `files_modified`, this plan and its SUMMARY only, with the
  pending todo deleted.
- `.claude/CLAUDE.md` and `.planning/STATE.md` are unchanged.
</verification>

<success_criteria>
- A new contributor sets up the clone, runs the checks and updates a tool with this page alone.
- When a rule, a procedure or a reason changes, its owner changes and the page does not.
</success_criteria>

<output>
Create `.planning/quick/261231-dwo-trim-docs-tooling-md-to-tool-reference-a/261231-dwo-SUMMARY.md` when done, in a commit of its
own. It holds the results of the verify commands, the result lines of the lint, the build and Qodana included, why no
dry run of Renovate was made, and the answers to the review questions of ADR-0029 for the changed artifacts.
</output>
