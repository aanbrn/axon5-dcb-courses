---
created: 2026-12-14T17:48:59+0700
title: Follow low coupling and high cohesion explicitly in every repository artifact
area: tooling
severity: major
files:
  - docs/adr/
  - .claude/CLAUDE.md
  - .claude/skills/
  - docs/tooling.md
completed: 2026-12-14
status: completed
---

## Problem

The project follows low coupling and high cohesion in its code (one narrow decision model per slice, ADR-0026; slices
import no cross-cutting package, `SliceArchitectureTest`), but no rule states the principle for the other artifacts:
skills, documentation, ADRs, templates, scripts and planning procedures. On 2026-12-14 the author found that the skill
`writing-for-readers` violates it:

- low cohesion: the skill held the writing discipline, the upstream process rules and the order of the review runs,
  three reasons to change;
- high coupling: it linked to `upstream-contribution`, `docs/tooling.md`, ADR-0013 and two templates, which link back to
  it, and it held copies of their rules that drift from the owners.

Quick batch 261214-nzq removed its navigation links, and the pending todo "Keep only the skill's own rules in
writing-for-readers" removes the copied rules. The author decided on 2026-12-14 that the project follows the principle
explicitly from now on, so the same problem is caught when an artifact is created, not by a clean-up afterwards.

## Solution

- An ADR owns the principle for every repository artifact. Candidate rules:
  - one purpose and one reason to change per artifact, stated in one sentence (a skill's description, an ADR's title, a
    document's purpose);
  - one owner per rule: a rule is written once, in its owner, and never copied; another artifact that needs it depends
    on the owner;
  - dependencies point one way, from the artifact that uses a rule to its owner, never back, and form no cycle;
  - reason citations (records, decisions, dates) justify a rule and are not dependencies.
- A short line in the Working Rules of `.claude/CLAUDE.md` (outside the generated markers) points to the ADR.
- Decide which part a check can enforce (for example, links between skills or a cycle between documents) and which
  stays a review question; add the question to the reviews of new skills and documents.
- Audit the existing skills, ADRs, templates and `docs/tooling.md` against the rule and file a todo per violation; the
  writing-for-readers clean-up is the first case.
- Related: the architecture track of the pending todo "Survey agent skills with an architecture track and A/B trials"
  looks for skills that raise the agent's design thinking, low coupling and high cohesion included.

## Outcome (2026-12-14)

Done by quick task 261214-ssv.

- ADR-0029 records the principle: one purpose, one owner, one-way links, and reason citations that are no
  dependencies. It defines the artifact (a tracked Markdown file, a skill directory as one), the owner of a rule, the
  record class, and the review question in its Confirmation section.
- `.claude/CLAUDE.md` Working Rules has one line, "Coupling and cohesion", that points to ADR-0029.
- The `link-cycles` step of `scripts/lint.sh` fails a cycle between artifacts, with fixture tests in
  `scripts/test-lint.sh` that run real awk and sort. `docs/tooling.md` documents it in the Lint section.
- The record class of the chosen alternative C is a fixed list in the step: ADRs, upstream records, Event Modeling
  pages, planning phases, quick tasks, todos, debug sessions, spikes, seeds, research and notes, the retrospective, the
  knowledge reconciliation log, the milestone audits and the requirements. Links out of a record are not read, links
  into it are dependencies. `PROJECT.md`, `ROADMAP.md`, `STATE.md` and `.planning/codebase/` are ordinary artifacts.
- The first measurement found one cycle of 13 artifacts: `.claude/CLAUDE.md`, seven project skills,
  `.planning/PROJECT.md`, `.planning/codebase/STACK.md`, `config/vale/README.md`, `docs/templates/upstream-record.md` and
  `docs/tooling.md`. It was broken in 28 places by one rule: keep the link that uses what the other artifact owns, and
  drop the link that only mentions it. The two planning cuts were the tooling inventory mention in
  `.planning/PROJECT.md` and the source sentence for the Technology Stack in `docs/tooling.md`, so the regenerated
  `.planning/codebase/` files stay untouched. The step now reports no cycle.
- The review question of ADR-0029 has four pointers: the Working Rules line, `docs/tooling.md` (Which review covers
  what, and Adding a project skill) and the comments of the templates `docs/templates/adr.md` and
  `docs/templates/doc-page.md`.
- `.planning/todos/pending/2026-12-10-plan-phase-4-and-review-its-plans-with-codex.md` has a first step: the author
  decides `context_window` in `.planning/config.json` before `/gsd-plan-phase 4`, because the plan workflow loads the
  earlier phases' files only from 500000 up.
- The todo "Route the learnings of phases 1-3 to their owners" can now use the owner definition of ADR-0029.
- Twenty-four audit todos are filed, one per violating artifact: twelve from the first audit and twelve from the
  full-read audit of the ADRs below. `writing-for-readers` keeps its existing todo.

### Audit verdicts

Depth words: "in full" means every line was read; "headings and lines" means the heading list plus the named lines
only, so a "no violation found" at that depth covers those lines and no more. A vendored skill body is upstream text, so
only its project note and project-owned files can violate.

- `.claude/skills/dependency-conflict-resolver/`: todo `2026-12-14-make-the-dependency-conflict-resolver-skill-follow-adr-0029.md`; read headings and lines 1-24
  Rule 2: the project note restates the version authority, the mise rule and a roadmap fact (SKILL.md:8-13).
- `.claude/skills/dynamic-consistency-boundaries/`: no violation found; read headings and lines 1-59 of README.md and 13-103 of SKILL.md
  The README is a provenance record with one purpose. Its update procedure is the owner, so the restatement is in
  `docs/tooling.md` (see that verdict). SKILL.md is vendored upstream text and was not judged.
- `.claude/skills/orchestrate-gsd/`: no violation found; read in full
  Rule 1: ten sections, one purpose (the orchestrating session's refinements of GSD workflows). Rule 2: the label and
  auto-merge rules (SKILL.md:117-150) appear nowhere else as rules; `docs/adr/0015-*.md:196` and `docs/tooling.md:255`
  only name the label. Links point from the skill to `.claude/CLAUDE.md` and `docs/tooling.md`, never back.
- `.claude/skills/reconcile-knowledge/`: todo `2026-12-14-make-the-reconcile-knowledge-skill-follow-adr-0029.md`; read in full
  Rule 2: two owners of the procedure (SKILL.md:10-11 against `docs/tooling.md:778-791`) and the frequency rule in three
  places (SKILL.md:70-71, `docs/tooling.md:785-786`, ADR-0004:483-486).
- `.claude/skills/spike-findings-axon5-dcb-courses/`: todo `2026-12-14-make-the-spike-findings-skill-follow-adr-0029.md`; read headings and lines 1-55 of SKILL.md, 1-87 of references/decision-capture-and-retries.md, 71-99 of references/kotlin-ids-tags-serialization.md, 45-59 of references/axon-server-runtime.md and 52-60 of references/container-images.md
  Rule 2: references state as rules what ADR-0024, ADR-0027, ADR-0007, ADR-0008 and ADR-0005 own (for example
  `references/decision-capture-and-retries.md:41-47`). GSD may regenerate this skill; the todo says so.
- `.claude/skills/spring-context-di-reasoning/`: todo `2026-12-14-make-the-spring-context-di-reasoning-skill-follow-adr-0029.md`; read headings and lines 1-24
  Rule 2: the project note restates `proxyBeanMethods = false`, the mise rule and the no-suppression rule
  (SKILL.md:8-16).
- `.claude/skills/upstream-contribution/`: todo `2026-12-14-make-the-upstream-contribution-skill-follow-adr-0029.md`; read in full
  Rule 2: the review brief and the reader-pass rule are copies (SKILL.md:38-48) of ADR-0013 and `docs/tooling.md`.
- `.claude/skills/verify-touched-modules/`: no violation found; read in full
  One purpose: the verification before a commit. It names `checkAdrs` and `checkGsdConfigPolicy` as a user of owners,
  never back.
- `.claude/skills/writing-for-readers/`: existing todo `2026-12-14-keep-only-the-skill-s-own-rules-in-writing-for-readers.md`; read in full
  Rule 2: the "By kind of text" shapes and the clarity-confirmation rule copy ADR-0013, `upstream-contribution` and the
  templates. The existing todo holds the fix.
- `docs/adr/0001-workflow-permissions-and-required-checks.md`: todo `2026-12-14-make-adr-0001-follow-adr-0029.md`; read in full
  Rule 1: The title decides workflow token permissions and the two required contexts; the amendment of 2026-12-10 adds a
  second decision, local/CI parity of the lint checks through scripts/lint.sh (two-step job, local fallbacks, how to add
  a lint check), which changes when the lint toolchain changes, not when permissions or required contexts change; Rule
  2: The amendment restates as binding the operational rules that the Lint section of docs/tooling.md owns: --ci never
  skips, a local run skips exactly three named checks (zizmor online audits without a token, compose without docker, eol
  while the tree differs from HEAD), the two invocations with the token only in the zizmor step, and test-lint.sh
  proving the two cover every step once; Rule 2: The consequence about the bypass-free ruleset restates ADR-0003's
  amendment almost word for word (a context that cannot pass could be worked around only by an administrator editing the
  ruleset, which the project never does; the repair arrives in a pull request whose own tree runs the repaired
  workflow), although the same bullet cites ADR-0003 as the owner.
- `docs/adr/0002-codeql-kotlin-analysis.md`: no violation found; read in full
  A full read (lines 1-77) found no second decision and no restated rule of another owner..
- `docs/adr/0003-governance-gate-trust-boundary.md`: todo `2026-12-14-make-adr-0003-follow-adr-0029.md`; read in full
  Rule 1: The title decides the trigger and checkout of the governance gate (runs from the pull request's own tree).
- `docs/adr/0004-gsd-configuration.md`: todo `2026-12-14-make-adr-0004-follow-adr-0029.md`; read in full
  Rule 1: Eight separate decisions under one title, each with its own reason and its own revisit trigger: the whole-file
  policy pin, planner web search, the agent_skills mapping, the execute-phase gate commands, explicit runtime/model-ID
  keys, the codebase mapper model/effort, Codex as default reviewer (incl; Rule 2: The knowledge-routing rule (a short
  rule nearly every session needs goes to .claude/CLAUDE.md, a long rare procedure becomes a project skill, memory keeps
  personal style and facts about the author) is written as a rule here and also in the reconcile-knowledge skill and in
  docs/tooling.md; Rule 2: The Codex section restates setup rules that the Reviews section of docs/tooling.md owns and
  which the ADR itself cites as the setup owner: ~/.codex/config.toml must not set a wider sandbox_mode, and the CLI is
  a host tool (Homebrew cask, codex login, not pinned in mise, never in CI, checked by doctor).
- `docs/adr/0005-axon-server-licence-and-platform-token.md`: no violation found; read in full
  A full read (lines 1-124) found no second decision and no restated rule of another owner..
- `docs/adr/0006-decision-record-capture.md`: todo `2026-12-14-make-adr-0006-follow-adr-0029.md`; read in full
  Rule 2: The 'Retries on the handling side' bullet states the retry placement as binding (decorator at Int.MIN_VALUE +
  10 below DistributedCommandBus, no RetryScheduler component), which ADR-0024 owns and states again; the copy here has
  drifted: it still names Axon's RetryingCommandBus with exponential backoff, while ADR-0024 records
  ConflictRetryingCommandBus since 2026-12-05 and capped full jitter; Rule 1: The 'Creation commands' bullet decides a
  DCB modelling rule unrelated to capture (a creation slice that needs a 'does not exist yet' guarantee must source its
  own criteria); the same rule is also written as binding in the spike-findings skill.
- `docs/adr/0007-kotlin-ids-tags-and-serialization.md`: todo `2026-12-14-make-adr-0007-follow-adr-0029.md`; read in full
  Rule 1: Beyond entity IDs, tags and serialization, the record decides message naming and versioning (namespace
  courses, class name as name, explicit version, one-way once persisted, D-03), which has its own revisit trigger and
  changes for event-evolution reasons; ADR-0023 states the same naming rule again as binding for events.
- `docs/adr/0008-container-images-with-buildpacks.md`: no violation found; read in full
  A full read (lines 1-158) found no second decision and no restated rule of another owner..
- `docs/adr/0009-repository-layout-and-project-naming.md`: todo `2026-12-14-make-adr-0009-follow-adr-0029.md`; read in full
  Rule 1: Besides the layout and project naming of the title, the record decides the framework policy of the contracts
  (Axon/Jackson only as compileOnly annotations, allowed configurations, scope of ContractsArchitectureTest, D-04/D-44),
  which has its own revisit trigger and is cited by ADR-0007 as the owner of 'no framework at runtime in the contracts';
  it changes for dependency-policy reasons, not layout reasons.
- `docs/adr/0010-test-levels-as-jvm-test-suites.md`: todo `2026-12-14-make-adr-0010-follow-adr-0029.md`; read in full
  Rule 1: The title decides the test levels and that check runs every suite, but four amendments decide how the
  build-logic TestKit suite runs on CI: skipping it on pull requests by a git input diff (2026-12-01), parallel fixture
  modes plus a read-only and a CI dependency cache (2026-12-02), four balanced lanes, hang diagnostics with a watchdog
  and dump script, and TOML-aware mise input filtering (second 2026-12-02); Rule 2: The test-fixtures rule owned by
  ADR-0010 (amendment of 2026-12-05) is restated as a binding rule, nearly verbatim, in the hand-written Build Rules of
  .claude/CLAUDE.md.
- `docs/adr/0011-local-runtime-and-doctor.md`: todo `2026-12-14-make-adr-0011-follow-adr-0029.md`; read in full
  Rule 1: The record states outright that it holds two decisions: how the local runtime is composed (compose include
  structure, generated versions.env, DCB context, PostgreSQL layout, loopback ports) and how the environment is checked
  (doctor split, one implementation per check, diagnose only, --ci mode); Rule 2: The doctor rules decided here
  (statuses ok/warn/fail/skip with the fix command, non-zero exit, installs/updates/starts/deletes nothing, never prints
  a secret, one implementation per check, the shell/Gradle split, the --ci skip list) are restated as rules in
  docs/tooling.md 'Environment check (doctor)' without citing ADR-0011, and the two check lists have drifted (tooling.md
  adds gsd-capabilities, plugins, Codex CLI, git release, upstream-removal reminder).
- `docs/adr/0012-dependency-licence-policy.md`: no violation found; read in full
  A full read (lines 1-144) found no second decision and no restated rule of another owner..
- `docs/adr/0013-upstream-records-and-workaround-markers.md`: todo `2026-12-14-make-adr-0013-follow-adr-0029.md`; read in full
  Rule 1: The title decides upstream records, two-way workaround markers and their check (plus the dependency-update
  advisory); Rule 2: The ADR itself records that its rules are restated elsewhere: the meaning criterion is 'stated' by
  writing-for-readers for every text (line 348), and docs/tooling.md, the record template and upstream-contribution
  'repeat' the CodeRabbit and Codex rules (lines 443-459).
- `docs/adr/0014-claude-code-skills-and-mcp-servers.md`: todo `2026-12-14-make-adr-0014-follow-adr-0029.md`; read in full
  Rule 2: The vendored DCB skill's update procedure (when to check, review the upstream diff against the criteria,
  re-copy, record approval) is restated as the ADR's rule, although the ADR itself says the README beside the copy
  'holds the verify and update steps'; Rule 2: The six review criteria for third-party skills are listed inline in the
  ADR, while the ADR's own More Information names docs/tooling.md as the holder of the review criteria, which lists the
  same six points as its rule; Rule 2: The frequency rule (short every-session rule to .claude/CLAUDE.md, long rare
  procedure to a skill) is restated in full, uncited, as the reason for the three memory-audit skills; Rule 1: Besides
  the admission policy for third-party skills and MCP servers that the title names (pinned, approved, never
  auto-updated; AIDEV-01, AIDEV-04), the record also decides where the project's own skills live until the AIDEV-02
  plugin exists (four interim admissions of project-owned, unpinned skills).
- `docs/adr/0015-governance-hooks-for-worktrees-and-merges.md`: no violation found; read in full
  A full read (lines 1-261) found no second decision and no restated rule of another owner..
- `docs/adr/0016-ci-dependency-downloads.md`: no violation found; read in full
  A full read (lines 1-138) found no second decision and no restated rule of another owner..
- `docs/adr/0017-diagrams-rendered-to-svg.md`: no violation found; read in full
  A full read (lines 1-118) found no second decision and no restated rule of another owner..
- `docs/adr/0018-qodana-profile-and-axon-framework-plugin.md`: todo `2026-12-14-make-adr-0018-follow-adr-0029.md`; read in full
  Rule 1: The title decides the Qodana profile, Spring entry points and the pinned Axon plugin, but amendments add five
  separate decisions that change for other reasons: (a) the detekt stale-suppression gate checkStaleSuppressions and
  BuildLogicDetektSuppressionArchitectureTest; (b) the detekt/Qodana overlap policy with its 142-rule verdict tables and
  the two-id suppression rule; (c) build-logic compiling with allWarningsAsErrors and the compiler-duplicate detekt
  rules; (d) a vendored, checksum-pinned SchemaStore schema for .claude/settings.json; (e) the detekt 2.0.0-alpha.7
  upgrade with decisions CD-1 to CD-4 on detekt rule activation.
- `docs/adr/0019-prose-linting-and-spell-checking.md`: no violation found; read in full
  A full read (lines 1-128) found no second decision and no restated rule of another owner..
- `docs/adr/0020-decision-records-as-diagnostic-events.md`: todo `2026-12-14-make-adr-0020-follow-adr-0029.md`; read in full
  Rule 2: The Decision Outcome bullet 'Type restriction' states as a rule of this ADR that every decision criterion
  restricts by event type, and says itself that this is not needed for the diagnostics isolation.
- `docs/adr/0021-idempotency-keys-inside-the-decision.md`: no violation found; read in full
  A full read (lines 1-201) found no second decision and no restated rule of another owner..
- `docs/adr/0022-valid-by-construction-command-values.md`: todo `2026-12-14-make-adr-0022-follow-adr-0029.md`; read in full
  Rule 1: The title joins two decisions with 'and', and the outcome says 'Chosen options' in the plural; Rule 2: The
  bullet 'Where the key lives' restates two rules that other ADRs own.
- `docs/adr/0023-event-catalogue-and-versioning.md`: no violation found; read in full
  A full read (lines 1-178) found no second decision and no restated rule of another owner..
- `docs/adr/0024-bounded-conflict-retry-and-typed-overload.md`: no violation found; read in full
  A full read (lines 1-302) found no second decision and no restated rule of another owner..
- `docs/adr/0025-uuidv7-identifiers-from-one-generator.md`: no violation found; read in full
  A full read (lines 1-345) found no second decision and no restated rule of another owner..
- `docs/adr/0026-one-narrow-decision-model-per-slice.md`: no violation found; read in full
  A full read (lines 1-182) found no second decision and no restated rule of another owner..
- `docs/adr/0027-axon-held-at-5-4-1-until-5-4-3.md`: no violation found; read in full
  A full read (lines 1-144) found no second decision and no restated rule of another owner..
- `docs/adr/0028-generated-claude-md-sections.md`: no violation found; read in full
  One purpose: what the generated sections hold. It owns the rule that other artifacts point to.
- `docs/templates/adr.md`: no violation found; read in full
  It restates what `AdrCheck.kt` enforces, which is the template's own shape and no copy.
- `docs/templates/doc-page.md`: no violation found; read in full
  Its comment states the shape of a page and points to ADR-0029 in plain text.
- `docs/templates/event-model-slice.md`: no violation found; read in full
  The rules in its comment (diagram, Given/When/Then, boundary) are the shape of the page; line 23-24 is a history
  note about the template and breaks no rule.
- `docs/templates/upstream-issue.md`: todo `2026-12-14-make-the-upstream-issue-template-follow-adr-0029.md`; read in full
  Rule 2: lines 5-17 restate the review brief and the search rule of ADR-0013.
- `docs/templates/upstream-record.md`: todo `2026-12-14-make-the-upstream-record-template-follow-adr-0029.md`; read in full
  Rule 2: lines 42-67 and 110-133 restate the publication, CodeRabbit and contract rules of ADR-0013.
- `docs/tooling.md`: todo `2026-12-14-make-docs-tooling-md-follow-adr-0029.md`; read headings and lines 378-385, 626-716, 752-795 and 837-875
  Rules 1 and 2: the reconciliation procedure (778-791), the shell-test rule (381-385), the review brief (640-645,
  696-712) and the vendored-skill update procedure (864-870) are copies; the file also holds the procedures at 626, 752,
  796, 979 and 1018.

### Full-read audit of the ADRs

At the author's decision of 2026-12-14, four audit agents read ADR-0001 to ADR-0027 in full in slices of about 200 KB,
each checked against the line count of every file; ADR-0028 had been read in full already. Their verdicts replace the
partial-depth ADR verdicts above. New todos: `2026-12-14-make-adr-0001-follow-adr-0029.md`,
`2026-12-14-make-adr-0003-follow-adr-0029.md`, `2026-12-14-make-adr-0006-follow-adr-0029.md`,
`2026-12-14-make-adr-0007-follow-adr-0029.md`, `2026-12-14-make-adr-0009-follow-adr-0029.md`,
`2026-12-14-make-adr-0010-follow-adr-0029.md`, `2026-12-14-make-adr-0011-follow-adr-0029.md`,
`2026-12-14-make-adr-0020-follow-adr-0029.md`, `2026-12-14-make-adr-0022-follow-adr-0029.md`,
`2026-12-14-make-the-hand-written-claude-md-follow-adr-0029.md`, `2026-12-14-make-the-vale-readme-follow-adr-0029.md`,
`2026-12-14-make-the-codebase-map-follow-adr-0029.md`. The existing todos of ADR-0004, ADR-0013, ADR-0014, ADR-0018,
`docs/tooling.md`, `upstream-contribution`, `writing-for-readers`, the spike findings skill and `reconcile-knowledge`
gained a section with the full-read findings.
