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
- Twelve audit todos are filed, one per violating artifact. `writing-for-readers` keeps its existing todo.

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
- `docs/adr/0001-workflow-permissions-and-required-checks.md`: no violation found; read headings and lines 7
  The title names one decision. Only the title and the heading list were read.
- `docs/adr/0002-codeql-kotlin-analysis.md`: no violation found; read headings and lines 7, 45, 64
  One decision about CodeQL scope, by the title and headings.
- `docs/adr/0003-governance-gate-trust-boundary.md`: no violation found; read headings and lines 7, 147
  One decision about the gate's trust boundary, by the title and headings.
- `docs/adr/0004-gsd-configuration.md`: todo `2026-12-14-make-adr-0004-follow-adr-0029.md`; read headings and lines 7-19, 107-112, 472-490 and 515-531
  Rule 1: the reconciliation decision (472-531) is not a configuration key and says `config.json` is untouched
  (line 524).
- `docs/adr/0005-axon-server-licence-and-platform-token.md`: no violation found; read headings and lines 7, 89, 96, 103, 109
  One decision about the licence and token variable, by the title and headings.
- `docs/adr/0006-decision-record-capture.md`: no violation found; read headings and lines 7, 107, 114, 123
  One decision (the capture decorator), by the title and headings.
- `docs/adr/0007-kotlin-ids-tags-and-serialization.md`: no violation found; read headings and lines 7, 42, 61, 79, 122, 128, 134, 140, 148
  The title joins IDs, tags and serialization of one value path; the headings stay inside it.
- `docs/adr/0008-container-images-with-buildpacks.md`: no violation found; read headings and lines 7, 43, 62, 82, 126, 132, 139, 145
  One decision (images with buildpacks); the frontend and Boot image sections share its reason to change.
- `docs/adr/0009-repository-layout-and-project-naming.md`: no violation found; read headings and lines 7, 201, 212, 226, 235, 242, 247, 252, 256, 263
  One decision about the module layout and the contracts split, by the title and headings.
- `docs/adr/0010-test-levels-as-jvm-test-suites.md`: no violation found; read headings and lines 7, 41-60, 365, 379, 407-457
  One purpose (test levels as suites). The bullets of the Decision Outcome (naming, coverage, libraries) all follow
  from that choice.
- `docs/adr/0011-local-runtime-and-doctor.md`: no violation found; read headings and lines 7, 44, 68, 111, 118, 123, 129, 136, 143, 148
  The title joins the compose runtime and `doctor`. They share the reason to change (the local environment), but
  the author may judge them two decisions.
- `docs/adr/0012-dependency-licence-policy.md`: no violation found; read headings and lines 7, 73, 106, 111, 117, 123, 128, 135
  One decision about the licence check, by the title and headings.
- `docs/adr/0013-upstream-records-and-workaround-markers.md`: todo `2026-12-14-make-adr-0013-follow-adr-0029.md`; read headings and lines 7, 42-46, 69-72, 81-84 and 413-461
  Rule 1: records and markers (line 42), the advisory (line 69) and publication (line 81) change for different reasons.
- `docs/adr/0014-claude-code-skills-and-mcp-servers.md`: todo `2026-12-14-make-adr-0014-follow-adr-0029.md`; read headings and lines 7-14, 54-72 and 149-202
  Rule 1: tracked files, vendored skills, project skills and MCP servers are independent decisions (lines 59-203).
- `docs/adr/0015-governance-hooks-for-worktrees-and-merges.md`: no violation found; read headings and lines 7, 82, 188
  One decision about the hooks, by the title and headings.
- `docs/adr/0016-ci-dependency-downloads.md`: no violation found; read headings and lines 7, 97, 104, 110, 116, 122, 128
  One decision about CI downloads, by the title and headings.
- `docs/adr/0017-diagrams-rendered-to-svg.md`: no violation found; read headings and lines 7, 81, 87, 96, 105
  One decision about diagram rendering, by the title and headings.
- `docs/adr/0018-qodana-profile-and-axon-framework-plugin.md`: todo `2026-12-14-make-adr-0018-follow-adr-0029.md`; read headings and lines 7, 223-236, 392-396, 483-490, 544-552 and 616-640
  Rule 1: amendments on detekt (232, 392, 616) in a Qodana ADR.
- `docs/adr/0019-prose-linting-and-spell-checking.md`: no violation found; read headings and lines 7
  One decision about prose checks, by the title. No headings below the standard ones.
- `docs/adr/0020-decision-records-as-diagnostic-events.md`: no violation found; read headings and lines 7, 11, 35, 149, 156, 163, 169, 173, 177, 182
  One decision, by the title and headings.
- `docs/adr/0021-idempotency-keys-inside-the-decision.md`: no violation found; read headings and lines 7, 11, 36, 146, 152, 159, 164, 170, 176
  One decision, by the title and headings.
- `docs/adr/0022-valid-by-construction-command-values.md`: no violation found; read headings and lines 7, 11, 40, 211, 216, 222, 227, 232, 237
  The title joins value types and the course name normalisation, which both follow from "valid by construction".
- `docs/adr/0023-event-catalogue-and-versioning.md`: no violation found; read headings and lines 7, 11, 32, 139, 144, 150, 156, 161
  One decision, by the title and headings.
- `docs/adr/0024-bounded-conflict-retry-and-typed-overload.md`: no violation found; read headings and lines 7, 11, 36, 207, 212, 218, 235, 241, 247, 253, 259
  One decision with amendments that refine it, by the title and headings.
- `docs/adr/0025-uuidv7-identifiers-from-one-generator.md`: no violation found; read headings and lines 7, 263, 269, 274, 280, 286, 291, 297, 303, 309, 315, 324
  One decision, by the title and headings.
- `docs/adr/0026-one-narrow-decision-model-per-slice.md`: no violation found; read headings and lines 7, 11, 30, 136, 141, 148, 156
  One decision, by the title and headings.
- `docs/adr/0027-axon-held-at-5-4-1-until-5-4-3.md`: no violation found; read headings and lines 7, 100, 105, 112, 118, 124, 130
  One decision, by the title and headings.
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
