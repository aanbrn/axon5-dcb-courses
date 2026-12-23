# Quick Task 261214-ssv: ADR-0029 on low coupling and high cohesion - Research

**Researched:** 2026-12-14
**Domain:** repository documentation architecture, `scripts/lint.sh` step, ADR shape
**Confidence:** HIGH for the shapes and the measured link graph, MEDIUM for the recommended scope of the check (it needs the author's confirmation, see Open Questions)

<user_constraints>
## User Constraints (from CONTEXT.md)

### Locked Decisions

Scope of artifacts
- Every artifact written and maintained in the repository falls under the rule.
- Agent auto-memory is never the owner of a project rule: a rule found there is routed to its owner in the repository by the `reconcile-knowledge` skill.
- The generated sections of `.claude/CLAUDE.md` are owned by their sources (ADR-0028); the rule applies to the sources.
- Installed GSD files (`.claude/gsd-core/`, GSD agents and commands) are out of scope: they are an upstream release the repository does not edit.

What an owner is
- The owner of a rule is the one artifact where the rule is written: an ADR, `.claude/CLAUDE.md` (outside the generated markers), a project skill, a page in `docs/`, a template, a `.planning/codebase/` document or another planning source.
- A comment in a config file or in code owns only a fact about the line or block it sits on (for example why Renovate looks Axon Server up on Docker Hub). A rule that applies beyond that file needs a document owner.

Automatic checks
- A lint step finds cycles in the links between skills, documents, templates and ADRs. Reason citations written as plain text (a record ID, a decision ID, a date) are not links and do not count.
- One purpose per artifact, one owner per rule and no copies stay a review question, added to the reviews of new skills and documents.

Found violations
- One todo per artifact that violates the rule, grouping all its violations; fixed after the ADR merges, each with its own review. The writing-for-readers todo already exists and counts as the first.

Task boundary (domain)
- Write ADR-0029 (owner of low coupling and high cohesion for every repository artifact, with a definition of an owner); add a short Working Rules line to `.claude/CLAUDE.md` outside the generated markers that points to the ADR; add the automatic check and the review question; audit the existing skills, ADRs, templates and `docs/tooling.md` and file the todos; close the todo with an outcome.
- Also add to `.planning/todos/pending/2026-12-10-plan-phase-4-and-review-its-plans-with-codex.md` that before `/gsd-plan-phase 4` the author decides `context_window` in `.planning/config.json`, because `plan-phase.md` loads the `LEARNINGS.md` of earlier phases only when it is at least 500000, and the key is unset (default 200000); the agent proposes a value with its trade-off at that point.

### Claude's Discretion

None stated. Candidate rules (Specific Ideas, not locked): one purpose and one reason to change per artifact, stated in one sentence; one owner per rule, written once and never copied; dependencies point one way, from the artifact that uses a rule to its owner, never back, with no cycle; reason citations justify a rule and are not dependencies. The ADR follows `docs/templates/adr.md` and passes `checkAdrs`; the author alone confirms that its text is clear.

### Deferred Ideas (OUT OF SCOPE)

None stated. (The pending todo "Route the learnings of phases 1-3 to their owners" depends on the owner definition and runs after this task.)
</user_constraints>

## Project Constraints (from CLAUDE.md)

- Every step goes through a GSD command or `gsd-tools` verb. A todo is written by the `add-todo` workflow (`.claude/gsd-core/workflows/add-todo.md`: `gsd_run query generate-slug`, file `.planning/todos/pending/${date}-${slug}.md`, then `STATE.md` "Pending Todos" is replaced wholesale from `init.todos`). Do not hand-write todos or hand-edit that STATE.md block.
- No suppression, baseline, exclude entry, skipped task or relaxed gate ("Never add a suppression annotation, a baseline, an exclude entry, a disabled test, a skipped task or a relaxed ..."). This bears directly on how the new lint step is scoped (Open Question 1).
- Generated sections of `.claude/CLAUDE.md` are written only by `generate-claude-md` (ADR-0028). The Working Rules line goes outside the markers; the deny hook `scripts/governance/deny-claude-md-managed-edit.sh` stops an edit inside them. A skill gets no routing line.
- Generated sections change with their sources only. Changing a skill `description` or `.planning/codebase/*.md` means regenerating the whole file with a plain `node .claude/gsd-core/bin/gsd-tools.cjs generate-claude-md` run.
- `scripts/lint.sh` is a governed path: the edit hook asks the author, and the pull request needs the `governance-approved` label. `scripts/test-lint.sh` is not governed. `docs/adr/**`, `docs/templates/**`, `.claude/CLAUDE.md`, `.claude/skills/**` and `.planning/todos/**` are not governed (`governance/governed-paths.txt` read in full).
- A shell test starts every repository script with `env -i` and an explicit allowlist; `shell-tests` of `scripts/lint.sh` fails otherwise. All scripts run under bash 3.2.
- All text in English; Vale (British prose, Google + Courses styles) lints `docs/**/*.md`, typos and the latin-script step lint everything tracked, Spotless runs Prettier (printWidth 120, `proseWrap: preserve`) over `**/*.md`.
- Models give findings only; the author alone confirms that a text is clear. No clarity gate by a model.
- Run `verify-touched-modules` checks before each commit: for `docs/adr/` that is `mise x -- ./gradlew checkAdrs spotlessCheck --console=plain`, for `scripts/lint.sh` its test `scripts/test-lint.sh` plus `mise x -- scripts/lint.sh`.

## Summary

ADR-0029 is the next number (last file is `0028-generated-claude-md-sections.md`; `checkAdrs` requires numbering from 0001 without gaps). `checkAdrs` only enforces front matter, numbering and the three required sections, so a small ADR passes easily; the template's `### Coming from aggregates` is for DCB-departing decisions only and does not apply here. There is no ADR index file to update; an ADR is found by its file name.

The cycle check is feasible as a new `lint.sh` step in plain bash + grep/sed/awk + `tsort`, following the precedent of the `latin-script` and `claude-md` steps (text checks over tracked files with cases in `scripts/test-lint.sh`). I prototyped it under bash 3.2.57 and it agrees with an independent Python Tarjan run. The important finding is that **the natural definition of "link" finds large cycles today**: over all in-scope files there is one 42-node strongly connected component (SCC) plus 3 among upstream records; if ADRs, upstream records and event-model pages are only link targets, one 10-node SCC remains around `docs/tooling.md`, `.claude/CLAUDE.md`, seven skills and one template; over skills and templates alone exactly one two-node cycle remains (`orchestrate-gsd` and `reconcile-knowledge`). A red check cannot merge, and the project forbids baselines and exclusions, so the plan must settle the scope of the first version before it writes the step (Open Question 1).

**Primary recommendation:** write ADR-0029 with the owner definition and the four rules; add a `links` step (name suggestion: `link-cycles`) to `scripts/lint.sh` whose scope is an explicit include list that starts with the skills and templates (one cycle, fixed by one rewording in `reconcile-knowledge`), and make ADR-0029 say that the include list only widens, one layer per audit todo, until it covers all four kinds; the review question lives once in ADR-0029 Confirmation and is pointed to, never copied, from `docs/tooling.md` "Adding a project skill" and the doc and ADR templates.

## 1. ADR shape

- Front matter (Read `docs/templates/adr.md` lines 1-7, `AdrCheck.kt` lines 100-109): required keys `status`, `date`, `decision-makers`; optional `consulted`, `informed`; double-quoted strings. Verbatim from `AdrCheck.kt`: `private val STATUSES = listOf("proposed", "accepted", "rejected", "deprecated")`, `private val SUPERSEDED = Regex("^superseded by ADR-([0-9]{4})$")`, `private val TITLE = Regex("^# ADR-([0-9]{4}): (\\S.*)$")`, `private val SECTIONS = listOf("Context and Problem Statement", "Considered Options", "Decision Outcome")`, `val FILE_NAME = Regex("^([0-9]{4})-[a-z0-9-]+\\.md$")`. [VERIFIED: build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/AdrCheck.kt:100-109]
- File: `docs/adr/0029-<lowercase-slug>.md`; title `# ADR-0029: <title>`; the three sections above must exist and be non-empty. Headings in code fences do not count. Decision Drivers, Pros and Cons, More Information are optional; ADR-0028 (Read in full) uses Context and Problem Statement, Decision Drivers, Considered Options, Decision Outcome with `### Consequences` and `### Confirmation`, Pros and Cons of the Options, More Information. Mirror that shape. [VERIFIED: docs/adr/0028-generated-claude-md-sections.md]
- Front matter of ADR-0028 for reference: `status: "accepted"`, `decision-makers: ["repository author (quick tasks 261213-sp9 and 261213-v8a, 2026-12-13)"]`. For ADR-0029 use `status: "accepted"` only if the author accepts it at merge; otherwise `"proposed"`. Use `date: "2026-12-14"`. [VERIFIED: docs/adr/0028-generated-claude-md-sections.md:1-5]
- Omit `### Coming from aggregates` and `### In this project`: the template says to leave both out when an aggregate design would decide the same way, "as for most tooling and infrastructure decisions". `scripts/adr/shape-check.sh` only acts on ADRs that have the subsection. [VERIFIED: docs/templates/adr.md:30-33]
- No ADR index or list exists to update (`docs/adr/` holds only the numbered files; no README there). `docs/tooling.md` and ADR-0014 name ADRs inline; nothing needs a new row. [VERIFIED: `ls docs/adr`]
- Links inside an ADR are relative Markdown links (`[ADR-0015](0015-governance-hooks-for-worktrees-and-merges.md)`, `[docs/tooling.md](../tooling.md#lint)`). Under the new rule these are exactly what the check counts, so write the new ADR with plain-text citations (ADR-0026, UP-0035, 2026-12-14) and at most the links it truly needs; it should not link to the artifacts it audits.
- Vale lints it (`docs/**/*.md`; `Google.Headings = NO`, `Google.Colons = NO`, British prose, no first person, no "we"). The Courses rule `Axoniq` is an error; write "Axon Server" and "Axon Framework" as the reject list expects. typos and latin-script cover it too. Run Prettier through `spotlessApply`.
- Run: `mise x -- ./gradlew checkAdrs spotlessCheck --console=plain`; `mise x -- scripts/lint.sh typos vale latin-script` for prose.

## 2. The cycle-check lint step

### Where it belongs

`lint.sh` (shell), not build-logic. Precedent: the `latin-script` and `claude-md` steps are text checks over tracked files written as step functions with their cases in `scripts/test-lint.sh`; the Gradle checks under `build-logic/.../governance/` (`checkAdrs`, `checkToolingInventory`, `checkUpstreamRecords`) validate one document family against its own format and carry TestKit tests. A cross-family link graph is repository hygiene, the Lint job already has no JVM, and the author's decision says "a lint step". [VERIFIED: scripts/lint.sh:1-60, 592-602; build-logic/src/main/kotlin/courses.governance.gradle.kts task list]

### What to change when a step is added (all must move together)

- `scripts/lint.sh`: `STEP_IDS` (`readonly STEP_IDS=(actionlint zizmor shellcheck editorconfig reuse typos vale latin-script claude-md eol renovate compose` + continuation `shell-tests)`, lines 51-52), the header comment "Steps, in CI order: ..." (line 19), `binary_of` (a step that needs `tsort` returns `tsort`; the base-system tools `grep sed awk` need no entry), a `step_<id>` function (dashes become underscores: `"step_${id//-/_}"`, line 733). The step runs in the existing `--ci --skip zizmor` invocation automatically. [VERIFIED: scripts/lint.sh]
- `scripts/test-lint.sh`: the `STEPS=` list (line 43 by grep), the `--skip` of every step (line 475 by grep), and the CI-coverage assertions (lines ~433). Add fixture-repository cases like the `latin-script` ones (pass, a two-node cycle, a three-node cycle, a self link ignored, a plain-text citation ignored, a skill collapsed into one node). [ASSUMED: line numbers from grep, read before editing]
- `docs/tooling.md` section Lint: "Thirteen, in this order" (line 329) becomes fourteen, add the step to the list and a bullet in the style of **Latin script** / **Generated CLAUDE.md sections**. [VERIFIED: docs/tooling.md:329-338]
- The step needs no new mise tool, so `MISE_TOOLS` and the workflow `install_args` stay unchanged (`scripts/test-lint.sh` compares them).
- `scripts/lint.sh` is governed: the executor must expect the edit hook's ask and the `governance-approved` label on the pull request.

### What counts as a link (the definition to write into ADR-0029)

A link is a reference from artifact A to artifact B that makes B something A needs. Three lexical forms, all of which the writing-for-readers incident used (links to `upstream-contribution` and `docs/tooling.md` were backticked names and paths, not only Markdown links):

1. A Markdown link target `](path)` or `](path#anchor)` that resolves to a tracked file (resolve against the source's directory, normalise `..` without `realpath`, which macOS bash 3.2 lacks; `awk` does it, see the prototype).
2. A backticked repository path to a tracked Markdown file, `` `docs/tooling.md` `` or `` `docs/tooling.md#lint` `` (strip the anchor; try repository-relative first, then source-relative).
3. A backticked name of a project skill (`` `reconcile-knowledge` ``) or a path under `.claude/skills/<name>/`.

Not links, by construction (the lexical forms above never match them): `ADR-0013`, `UP-0035`, `D-16`, `261212-e7v`, dates, "amendment of 2026-12-12", and a bare skill name in running text without backticks (my probe found no bare-name mention that a backticked one did not already cover, so excluding bare names costs nothing today). `docs/tooling.md, "Reviews"` is a link by form 2 (a path), which is intended: it is a dependency.

Node granularity: one node per skill directory (`SKILL.md` and `references/` collapse; an edge inside a skill is dropped), otherwise one node per file. Self edges are dropped. For `.claude/CLAUDE.md` read only the text outside `<!-- GSD:<name>-start ... -->` / `<!-- GSD:<name>-end -->` (the generated sections are owned by their sources, ADR-0028); the awk that splits markers exists in `lint.sh` (`claude_md_awk_program`), but a 3-line awk is simpler than reusing it.

### Detection

Emit `from to` lines (sorted, unique), run `tsort`, and treat any stderr output as "a cycle exists". BSD `tsort` (macOS) prints `tsort: cycle in data` plus the loop members on stderr and **exits 0**; GNU `tsort` (ubuntu runner) prints `input contains a loop` on stderr and exits 1 [ASSUMED: GNU behaviour from coreutils knowledge, not run here], so the portable test is "stderr non-empty", never the exit status. `tsort` lists nodes of a loop but not which edge closes it; on failure print each edge whose two ends are both in a reported loop together with its `file:line` (collect the line number with `grep -n` while extracting) so the author sees which sentence to change. If exact reporting of every strongly connected component is wanted, a Tarjan in awk is the alternative (BSD awk supports recursion); `tsort` is the simpler robust choice and its output names every loop it finds.

### Prototype result (bash 3.2.57, run in this repository)

My throwaway `cycles.sh` (kept in the scratchpad, not for commit) reproduces the Python graph. Skills + templates: 27 edges, one cycle, `skill:orchestrate-gsd` and `skill:reconcile-knowledge`. Adding `docs/tooling.md` and `.claude/CLAUDE.md`: 75 edges and eight overlapping loops through `docs/tooling.md`, `.claude/CLAUDE.md` and the skills. [VERIFIED: ran `cycles.sh`; cross-checked with a Python Tarjan over the same files]

### The graph TODAY (every cycle found; link = the three forms above)

| Scope | Result |
|-------|--------|
| Skills (each a node) + `docs/templates/*` | 1 cycle: `skill:orchestrate-gsd` -> `skill:reconcile-knowledge` (`orchestrate-gsd/SKILL.md` lines 98 and 101 name `reconcile-knowledge`) and `skill:reconcile-knowledge` -> `skill:orchestrate-gsd` (`reconcile-knowledge/SKILL.md` line 72, route c: "A long or rare procedure goes to `upstream-contribution`, `orchestrate-gsd`, `verify-touched-modules`, this skill or a new skill") |
| All of `.claude/skills/**`, `docs/*.md`, `docs/templates`, hand-written `.claude/CLAUDE.md`; `docs/adr`, `docs/upstream`, `docs/event-model` as link targets only (their own outgoing links ignored) | 1 SCC of 10 nodes: `.claude/CLAUDE.md`, `docs/tooling.md`, `docs/templates/upstream-record.md` and the skills `dependency-conflict-resolver`, `dynamic-consistency-boundaries`, `orchestrate-gsd`, `reconcile-knowledge`, `spring-context-di-reasoning`, `upstream-contribution`, `verify-touched-modules` (31 edges; `docs/tooling.md` -> 9 skill edges, `.claude/CLAUDE.md` -> 4 skill edges; skills -> `docs/tooling.md` 5; skills -> `.claude/CLAUDE.md` 4; `docs/templates/upstream-record.md` <-> `docs/tooling.md`) |
| Everything above plus ADRs, upstream records, event-model pages as sources | one 42-node SCC (ADR <-> ADR 42 edges, 12 of them forward links to a higher number; ADR -> `docs/tooling.md` 10, `docs/tooling.md` -> ADR 10; ADR -> skill 17) and one 3-node SCC among upstream records `0004`, `0005`, `0020` (mutual "see also" links) |

So the check as the author worded it, over all four kinds, is red on a large component today. The cycles are mostly "owner points back to its user": ADRs link to `docs/tooling.md` which links back; `docs/tooling.md` names the skills it inventories and the skills name its sections. [VERIFIED: ran my graph script; evidence lines below]

## 3. The review question: one owner

Today no review is named "of new skills and documents". The nearest owners are: `docs/tooling.md` "Reviews" -> "Which review covers what" (lines 620-635: plan reviews, quick tasks, "Texts that GSD does not review: upstream issue, comment and pull request drafts ... and decision documents that put options to the author") and the paragraph **Adding a project skill.** in `docs/tooling.md` "Tracked Claude Code files" (line 998), which `reconcile-knowledge` step 8.2 follows "in full" and says "Do not work from a copy of that list" (a precedent of exactly one owner for a checklist). The doc-page template (`docs/templates/doc-page.md`) already says "Link to the decisions and the tests instead of repeating them: an ADR owns the reasoning, a test owns the proof." [VERIFIED: docs/tooling.md:616-635, 998-1005; .claude/skills/reconcile-knowledge/SKILL.md:98-100; docs/templates/doc-page.md:12-14]

Recommendation (one owner): the question is written once, in ADR-0029 Decision Outcome / Confirmation, as three yes/no items (one purpose stated in one sentence? every rule it states written only here, none copied from an owner or copied by another artifact? every dependency points to an owner and none points back?). `docs/tooling.md` "Adding a project skill" and "Reviews" and the two templates `adr.md` and `doc-page.md` get one sentence each that says "answer the review question of ADR-0029" and no copy of its text. The fresh-agent review of a decision document and the author's review of a new skill then apply it. Do **not** put the text in `writing-for-readers` (a different purpose: how to write) or in `orchestrate-gsd` (how the orchestrator runs workflows), or it breaks the rule it adds.

Direction check for these pointers: `docs/tooling.md` -> ADR-0029 and templates -> ADR-0029 are user-to-owner; ADR-0029 must not link back to them (the ADR may name them in plain text only if the check's definition would not count it, so name them by "Adding a project skill" and "the templates" without a path or backticked name).

## 4. First-pass audit list (for the executor to confirm, not a fix)

Rule keys: P = more than one purpose / reason to change, C = a rule copied from its owner, B = a link back from an owner to its user, Y = cycle. Evidence is file:line from files I read or grepped; confirm by reading before filing.

**Skills**
- `writing-for-readers` (existing todo "Keep only the skill's own rules in writing-for-readers"; counts as the first): C - "By kind of text" section (SKILL.md 68-83) copies shapes owned by ADR-0013, `upstream-contribution` and the templates; lines 8-12 restate the author-confirms-clarity rule of ADR-0013's second amendment; "Reader pass in the reviews" (102-136) and the Triage block hold the review process whose commands `docs/tooling.md` 701-722 own and `docs/tooling.md` 703 points back to the skill. Section "Why" quotes UP records as reasons (fine).
- `upstream-contribution`: C - lines 38-48 repeat the review brief of `docs/tooling.md` "Reviews" (compare tooling.md 628-635 and 688-697 word for word: "to check the facts, to cut what a user who hit the problem would not write, and to add only what makes the meaning fuller or clearer for the reader"); links to `writing-for-readers` at lines 14, 46 and 78 (a skill depending on a skill); links to `docs/tooling.md` at 18, 38, 47, 109 and to both upstream templates at 19, 67; P - one skill holds drafting, fix-size rules, verification, approval, publication and status reporting (six `##` sections).
- `orchestrate-gsd`: P - ten `##` sections with ten reasons to change (plan checker false positive, executor dispatch context, checkpoint returns, post-merge gate, UAT, verification before merge, next steps, shipping a phase, shipping a quick/docs branch, the `governance-approved` label and auto-merge rules at lines 120-150); Y - lines 98, 101 name `reconcile-knowledge` while `reconcile-knowledge` line 72 names it back; B/C - lines 96, 102, 106, 115 point to `.claude/CLAUDE.md` sections "Working Rules" and "Agent Git Workflow" that are the owners (user-to-owner, fine) while `.claude/CLAUDE.md` Working Rules names `orchestrate-gsd` (back).
- `reconcile-knowledge`: Y (above, line 72); C - `docs/tooling.md` 766-779 "The procedure in brief" restates the skill's procedure while the skill (line 11) points to the doc as description: two owners of one procedure; C - route b (lines 70-71) restates the frequency rule that `docs/tooling.md` 773-774 also states.
- `verify-touched-modules`: likely clean on cohesion (one purpose: verification before a commit); confirm. It names `checkToolingInventory` and build-logic paths (line 72), user-to-owner.
- `dependency-conflict-resolver`, `spring-context-di-reasoning` (vendored, only `SKILL.md`, the project note between `<!-- project-note:begin -->` markers is the project's own text): C - the note of `dependency-conflict-resolver` (lines 8-14) restates the version-authority rule of `.claude/CLAUDE.md` "Decision Precedence" ("never add a version in a module build script", `:platform`); `spring-context-di-reasoning` lines 11-13 restate "add no suppression or baseline" (owner `verify-touched-modules` and CLAUDE.md). Only the note may change; the vendored body is byte for byte upstream (never edit).
- `dynamic-consistency-boundaries` (vendored): `SKILL.md` and `references/` must stay byte for byte; only the project-owned `README.md` may change. B/Y - `README.md` lines 14, 20, 61 point to `docs/tooling.md` which names the skill back (tooling.md 91, 828, 982, 920). Fix on the `docs/tooling.md` side or in the README.
- `spike-findings-axon5-dcb-courses` (GSD-generated by a spike wrap-up): C - `references/` (`container-images.md`, `kotlin-ids-tags-serialization.md`, `decision-capture-and-retries.md`, `axon-server-runtime.md`) hold decisions that ADR-0006, 0007, 0008, 0020 and 0024 own; only `decision-capture-and-retries.md` mentions an ADR at all (grep: 1 hit, other files 0). Treat as "likely copies of ADR content", confirm each. Regeneration by GSD may rewrite it, so the todo should say so.

**ADRs** (decision records; the owner of a decision, so outgoing links to users are back links)
- ADR-0013 (461 lines): P - three decisions under one title: records and markers (heading line 42), the dependency-update advisory (69), publication (81, with amendments to line 367); C - "More Information" lines 440-453 state that `docs/tooling.md`, the record template and both upstream templates "repeat" the CodeRabbit and Codex rules; line 348 and 353 name `writing-for-readers`.
- ADR-0014 (328 lines): P - tracked files, third-party skills, vendored skills, project skills, MCP servers in one record; B - lists every project skill by name (e.g. lines 187-202 for `writing-for-readers`), which `docs/tooling.md` "Tracked Claude Code files" repeats in a second list (967-1007, "Adding a project skill" repeats the places to change).
- ADR-0004 (606 lines), ADR-0010 (477 lines), ADR-0018 (765 lines): P - candidates by size; confirm whether each holds more than one decision. ADR-0004 forward-links to ADR-0010, 0014, 0015, 0018.
- The 12 forward ADR links (cycles: 0001->0003, 0001->0015, 0003->0015, 0004->0010, 0004->0014, 0004->0015, 0004->0018, 0006->0024, 0007->0025, 0020->0025, 0021->0025, 0024->0027) and ADR-0001 <-> ADR-0003: Y/B. A later ADR citing an earlier one cannot cycle; an earlier one linking forward can. The fix is plain-text citation of the later ADR number.
- ADR -> `docs/tooling.md` (10 links, for example ADR-0028 More Information: "`[docs/tooling.md](../tooling.md#lint)`", ADR-0001): B/Y with `docs/tooling.md` -> ADR (10 links).
- Upstream records `0004`, `0005`, `0020` link each other (Y, 3 nodes) if `docs/upstream` is in scope.

**Templates**
- `docs/templates/adr.md` (lines 14-28, 30-45): C - restates what `AdrCheck.kt` enforces (statuses, required sections, numbering; the KDoc of `AdrCheck` lists the same rules) and what `scripts/adr/shape-check.sh` (header lines 3-17) enforces for `### Coming from aggregates`; three owners of one rule set. Mitigated by "`./gradlew checkAdrs` validates the result"; confirm.
- `docs/templates/upstream-record.md` and `upstream-issue.md`: C/B - lines 5-14 and 49-67, 84, 113, 124-132 restate ADR-0013 amendments ("ADR-0013, amendment of 2026-12-11") and the review rules of `docs/tooling.md` "Reviews" (upstream-issue.md 9-14); `upstream-record.md` 128 and `docs/tooling.md` 1075 point at each other (Y).
- `docs/templates/doc-page.md`, `event-model-slice.md`: likely clean; confirm.

**`docs/tooling.md`** (1248 lines): P - at least ten reasons to change under one roof: Tools, Qodana, Lint, Prose and spelling, Docker and Testcontainers, doctor, MCP servers, GSD updates, Reviews, Knowledge reconciliation, Claude Code skills (install, vendored skills, review criteria, survey), Tracked Claude Code files, Upstream pull request review, Upstream test suites (headings at lines 28, 230, 319, 470, 502, 529, 563, 579, 616, 740, 784, 967, 1008, 1092). C - "Knowledge reconciliation" restates the skill procedure (see above); the Shell tests bullet (lines 380-405) is also written out in `.claude/CLAUDE.md` Build Rules (line 469: "A shell test starts every repository script it runs, and every copy of one, with `env -i` and an explicit allowlist") - two owners of one rule. B/Y - names every skill (9 edges) and `.claude/CLAUDE.md`, and the skills and CLAUDE.md point to it.

**`.claude/CLAUDE.md` (outside the markers)**: B/Y - Working Rules line 510 names `upstream-contribution`, `orchestrate-gsd`, `reconcile-knowledge`, `verify-touched-modules` (and "Shipping" / "Verify after every fix round" bullets name two of them again), while the skills point back to CLAUDE.md sections; this also contradicts the note "A skill gets no routing line" of the Generated sections bullet in spirit. C - Build Rules repeat the `docs/tooling.md` Shell tests rule (above). Side note, not for this task: the generated Technology Stack section says `docs/adr/0001..0027-*.md` while 0028 exists; its source is `.planning/codebase/STACK.md`.

## 5. Pitfalls

- **Governed path:** the `lint.sh` edit needs the author's confirmation in the main checkout or at the merge of an agent worktree, and the `governance-approved` label; plan the checkpoint. Everything else (ADR, CLAUDE.md Working Rules, templates, skills, `docs/tooling.md`, todos) is ungoverned. `.planning/config.json` is governed (the `context_window` todo only describes a later change, so do not edit the config in this task). [VERIFIED: governance/governed-paths.txt read in full]
- **Generated markers:** put the Working Rules line below the existing bullets of `## Working Rules`, outside `<!-- GSD:... -->` blocks, written with the Edit tool (the deny hook allows it). Do not mention a skill by name in it. Do not touch Project Skills; if an audit fix changes a skill `description`, regenerate the whole file (ADR-0028). Keep each Working Rules bullet short ("Keep each rule to two lines at most" is the frequency rule of `reconcile-knowledge`).
- **The new ADR must pass its own check:** if the lint scope includes `docs/adr`, the text of ADR-0029 must use plain-text citations only for ADRs, records and the artifacts it audits; a `[docs/tooling.md](../tooling.md)` link would be the first back link. Name the Lint section of the tooling doc by its title only if the title is not a path.
- **Vale/typos/Prettier:** Vale applies to `docs/**/*.md`, not to `.claude/` or `.planning/`. British spelling, no "we"/first person, avoid "will" (Google.Will is a warning). typos is isolated (`_typos.toml`) and applies to the new ADR; "Axoniq"/"Axon Server" spellings come from the vocabulary. Run `spotlessApply` so Prettier wraps at 120 columns.
- **Todos through GSD:** about 12 todos (one per violating artifact) each pass through `add-todo` and each rewrites the STATE.md Pending Todos block; capture them in one pass, then refresh STATE.md once from `init.todos` (the workflow replaces the block wholesale). Check `grep -l` for duplicates first (the workflow does), the writing-for-readers todo already exists.
- **Vendored skills are byte for byte:** `typos` excludes `/.claude/skills/dynamic-consistency-boundaries/SKILL.md` and its `references/`, and `docs/tooling.md` says they are never edited. A todo for that skill may touch `README.md` and the tooling side only.
- **bash 3.2:** no associative arrays, no `mapfile`, no `realpath`, no `${var,,}`; `tsort` exits 0 on a cycle on macOS (use stderr). Use `grep -oE`, `sed`, `awk`, `while IFS= read -r`, and `LC_ALL=C` like the other steps. The step must pass `shellcheck` and keep `set -euo pipefail` in mind: a `grep` with no match returns 1, so guard it (`|| true`) inside pipelines of the step.
- **`env -i` in shell tests:** `scripts/test-lint.sh` runs `lint.sh` through its own runner; keep new cases in its fixture style (fixture repository, fake PATH, real `grep sed awk tsort`). Add `tsort` to the tools the fixture PATH exposes (the PATH of a case holds no perl and only listed tools).
- **`context_window` todo:** `.planning/config.json` has no `context_window` key (it has `context_window_tokens` under another block); `plan-phase.md` line 98 reads `config-get context_window` with default `200000`, and the cross-phase enrichment (3 recent CONTEXT/SUMMARY/LEARNINGS) runs only `${CONTEXT_WINDOW >= 500000 ? ...}` (lines 770-777). Add the note to `2026-12-10-plan-phase-4-and-review-its-plans-with-codex.md` Solution as a step before `/gsd-plan-phase 4`; the agent proposes the value and its trade-off then. [VERIFIED: .claude/gsd-core/workflows/plan-phase.md:98, 770-777; grep of .planning/config.json]

## Don't Hand-Roll

| Problem | Don't build | Use instead | Why |
|---------|-------------|-------------|-----|
| Cycle detection | a recursive bash DFS | `tsort` (base system on macOS and ubuntu) | portable, reports loop members; stderr is the signal on BSD and GNU |
| Path normalisation | `realpath`/`readlink -f` | the 6-line `awk` in the prototype | not on macOS bash 3.2 |
| Splitting CLAUDE.md markers | a second marker parser | a 3-line awk skip of `<!-- GSD:x-start` .. `<!-- GSD:x-end -->` | same markers as `claude_md_awk_program` |
| Todo files | hand-written files and STATE.md edits | the `add-todo` workflow (`generate-slug`, `init.todos`) | project rule: no deviation from GSD |

## Assumptions Log

| # | Claim | Section | Risk if Wrong |
|---|-------|---------|---------------|
| A1 | GNU `tsort` writes `input contains a loop` on stderr and exits 1 on the ubuntu runner | 2 Detection | If it wrote nothing to stderr the Lint job would pass a cycle; run the step on the runner (or in a Linux container) before merging |
| A2 | Line numbers of `scripts/test-lint.sh` (43, 433, 475) come from grep, not a full read | 2 What to change | Executor reads the file first; low risk |
| A3 | Audit items marked "likely" (ADR-0004/0010/0018 size, templates `doc-page`/`event-model-slice`, `verify-touched-modules`, spike-findings references) are not confirmed by reading | 4 | A todo could be filed for a clean artifact; confirm each before filing |
| A4 | The recommended phasing of the check scope (Open Question 1) matches what the author wants | Summary | The author may prefer to fix the 10-node component in this task, or to scope differently |

## Open Questions

1. **Scope of the first version of the check (needs the author's decision before planning).**
   - What we know: over all four kinds the check is red today (42-node SCC; 10-node SCC with records as sinks); the project forbids baselines, exclusions and relaxed gates, and `lint.sh` is a required CI job, so a red step cannot merge. The todo fixes violations after the ADR merges.
   - What's unclear: whether the author accepts a first version scoped to artifact classes where it is green (skills and templates, one fix), widening by one class per audit todo, or wants the whole graph green in this task (about 20 sentences across `docs/tooling.md`, `.claude/CLAUDE.md`, five skills, one template, plus 12 forward ADR links and ~35 ADR back links).
   - Recommendation: phase it. The include list is explicit in the script, ADR-0029 states the final scope (all four kinds, hand-written `.claude/CLAUDE.md` included, `.planning/` and GSD files excluded) and that the list only grows; each audit todo that closes adds its layer. This is a growing include list, not an exclusion list. Fix `reconcile-knowledge` line 72 (reword route c to "the project skill that owns the topic, or a new skill") in this task so the first scope is green. Put the choice to the author at the plan checkpoint.
2. **Do links from ADRs count as dependencies?** ADRs are records; their citations of later or sibling ADRs and of `docs/tooling.md` produce most of the large component. Recommendation: yes, they count in the final scope (the author's wording includes ADRs), fixed by plain-text citation; that is why the todos are per ADR.
3. **Does the review question belong to a review that exists?** No dedicated review of new skills or documents exists. Recommendation: ADR-0029 Confirmation owns the question; "Adding a project skill" and the templates point to it (Section 3).

## Validation Architecture

| Property | Value |
|----------|-------|
| Framework | bash fixture tests `scripts/test-lint.sh` (run by the `shell-tests` step), Gradle `checkAdrs` |
| Quick run | `bash scripts/test-lint.sh` ; `mise x -- ./gradlew checkAdrs spotlessCheck --console=plain` |
| Full run | `mise x -- scripts/lint.sh` (after committing) ; `mise x -- ./gradlew build` only if build-logic changed (it does not) |

| Behaviour | Test | Command | Exists |
|-----------|------|---------|--------|
| ADR-0029 shape | checkAdrs | `mise x -- ./gradlew checkAdrs --console=plain` | yes |
| Step finds a cycle, ignores plain-text citations, collapses a skill to one node, drops self edges | fixture repo cases | `bash scripts/test-lint.sh` | add cases in Wave 0 |
| Step passes on this tree at the chosen scope | real run | `mise x -- scripts/lint.sh link-cycles` | after the fix of `reconcile-knowledge` |
| Step output is deterministic and ASCII | fixture assertion (like latin-script) | `bash scripts/test-lint.sh` | add |
| Working Rules edit leaves generated sections equal | claude-md step | `mise x -- scripts/lint.sh claude-md` | yes |
| Prose | typos, vale, latin-script | `mise x -- scripts/lint.sh typos vale latin-script` | yes |

Mutation proof expected by project habit: add a deliberate back link in a fixture and in a scratch copy of a skill and show the step fails with the file and line, then remove it. Run the step on a Linux runner or container once (A1).

## Security Domain

Not applicable to a documentation and shell-lint change that handles no credentials, network or untrusted input beyond tracked files. The step reads tracked file text only, never executes it, writes only to a `mktemp -d` directory removed by a trap (as the other steps), and must quote every path (`git ls-files -z`, `--` before paths).

## Sources

### Primary (HIGH)
- `docs/templates/adr.md`, `docs/adr/0028-generated-claude-md-sections.md`, `docs/adr/0013-...md` (headings and lines 344-356, 440-453), `docs/adr/0014-...md` (headings), `build-logic/.../governance/AdrCheck.kt`, `scripts/adr/shape-check.sh`, `scripts/lint.sh` (lines 1-300, 400-857), `docs/tooling.md` (319-468, 616-830, 967-1007), `governance/governed-paths.txt`, `.vale.ini`, `_typos.toml`, `.prettierrc.yaml`, the four process skills and `writing-for-readers`, `.claude/gsd-core/workflows/add-todo.md`, `.claude/gsd-core/workflows/plan-phase.md` (98, 770-777).
- Prototype and Python graph runs in this session (macOS, bash 3.2.57, BSD `tsort`).

### Tertiary (LOW)
- GNU `tsort` behaviour (A1), from memory.

## Metadata

**Confidence breakdown:** ADR shape HIGH (read the check); lint step mechanics HIGH (read `lint.sh`, ran a prototype); graph facts HIGH for the stated link definition, which is my reading of the author's decision; audit list MEDIUM (first pass, evidence by line but not every file read in full); scope recommendation MEDIUM.
**Research date:** 2026-12-14. **Valid until:** the next change to `scripts/lint.sh` or `docs/tooling.md` (about 7 days given the pace of this repository).
