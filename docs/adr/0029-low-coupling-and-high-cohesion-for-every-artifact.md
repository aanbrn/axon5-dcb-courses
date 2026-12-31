---
status: "accepted"
date: "2026-12-31"
decision-makers:
  [
    "repository author (quick task 261214-ssv, 2026-12-14)",
    "repository author (direction of 2026-12-19, quick task 261219-bp9)",
    "repository author (decision of 2026-12-19 on the naming question and a second audit, recorded by quick task 261219-syb)",
    "repository author (decision of 2026-12-20 on the grouping of the second audit)",
    "repository author (decision of 2026-12-21 on skills citing .claude/CLAUDE.md, quick task 261221-nx7)",
    "repository author (decision of 2026-12-28 on the place of a change, quick task 261228-atk)",
    "repository author (agreement of 2026-12-31 to written answers on the place of new code, quick task 261231-qfl)",
  ]
---

# ADR-0029: Low coupling and high cohesion for every repository artifact

## Context and Problem Statement

A reader who asks where a rule is written wants one answer. For code, only the slices of the command service had such a
rule: [ADR-0026](0026-one-narrow-decision-model-per-slice.md) keeps every command slice to one decision model, and
`SliceArchitectureTest` fails the build when a slice imports another slice. Low coupling and high cohesion are checked
there.

The other artifacts had no such rule: skills, documentation pages, ADRs, templates and planning procedures. On
2026-12-14 the skill `writing-for-readers` showed what that costs. It had three reasons to change: how to write, the
shape of each kind of text, and the reader pass of the reviews. It linked to `upstream-contribution`, to
`docs/tooling.md`, to ADR-0013 and to two templates, and every one of them linked back. It also held copies of rules
that other artifacts own, and the copies had drifted from the originals. Quick batch 261214-nzq removed its navigation
links, but nothing would have caught the next one.

A measurement of the links across the whole repository the same day found the problem was not one skill. Thirteen
artifacts formed one cycle: the hand-written part of `.claude/CLAUDE.md`, `docs/tooling.md`, seven skills, one template,
the Vale README, `.planning/PROJECT.md` and `.planning/codebase/STACK.md`. Each of them pointed to the others, so none
could change without the others being checked.

On 2026-12-19 the author directed that the rules apply to every agent in every kind of work, and to program code as well.
Three gaps stood in the way. The link check reads Markdown only. The review question was asked in four reviews, so an
agent that planned, executed or reviewed code never asked it. And no check looked for rings between packages outside the
slices.

The question is how every artifact, program code included, keeps one purpose and one-way dependencies, how every agent
meets the rules in whatever it does, and how a violation is caught when the artifact is created and not by a later
clean-up.

## Decision Drivers

- Catch a violation when an artifact is created, not by a clean-up afterwards.
- Change a rule in one place.
- Use a check where the form of the text decides reliably, and a review question where judgment is needed.
- Models give findings only, never a verdict on clarity; the author alone confirms that a text is clear (ADR-0044).
- No baseline, exclusion or relaxed gate for the check.
- Installed GSD files cannot be edited, so the rule cannot reach them.

## Considered Options

Seven options, from the least checked to the chosen one and its variants. The numbers come from one measurement of
2026-12-14 on commit 6699acdc, described under More Information.

- A review question only.
- A cycle check that starts with skills and templates and widens with each audit.
- A cycle check that counts the links out of every record.
- Alternative C (chosen): a cycle check over the whole tracked scope, with the ADRs, upstream records, Event Modeling
  pages, planning history and requirements as records at the bottom: 13 artifacts in the cycle, 28 places to change.
- Alternative A: the same check with all of `.planning/` read as ordinary artifacts: 16 artifacts, 35 places.
- Alternative B: the same check with the planning history as records and the requirements ordinary: 14 artifacts, 31
  places.
- Alternative D: the same check with `.planning/` left out by path: 11 artifacts, 26 places.

## Decision Outcome

Chosen option: "alternative C", a check of the whole tracked scope with a fixed record class, plus one review question.
It is the only option that catches a cycle when it is written, keeps no list of exceptions beyond the record class
below, and leaves what a check cannot judge (one purpose, a name that states it, one owner, copies, the right place) to
a question that has one written text.

The decision has eight parts: the scope and the owner, four rules, how to choose the direction of a link, what the link
check reads, what the citation check reads, what checks program code, the policy for violations that already exist, and
the review question in Confirmation.

### Scope and owner

The rule covers every artifact written and maintained in the repository, program code included: every module (the
backend services, contracts, serialization, test support, build logic and tooling), their tests, the shell scripts, the
workflows and the configuration. In program code the owner of a piece of knowledge is the one declaration that holds it,
and other code uses it instead of copying it. ADR-0026 keeps the stricter rules of the command slices. Three limits:

- Agent auto-memory never owns a project rule. A rule found there is routed to its owner in the repository.
- The generated sections of `.claude/CLAUDE.md` are owned by their sources
  ([ADR-0028](0028-generated-claude-md-sections.md)), so the rule applies to the sources.
- Installed GSD files (`.claude/gsd-core/`, GSD agents and commands) are out of scope, because they are an upstream
  release that the repository does not edit.

The owner of a rule is the one artifact where the rule is written: an ADR, the hand-written part of
`.claude/CLAUDE.md`, a project skill, a page in `docs/`, a template, a `.planning/codebase/` document or another
planning source. A comment in a config file or in code owns only a fact about the line or block it sits on, for example
why Renovate looks Axon Server up on Docker Hub. A rule that applies beyond that file needs a document owner.

### The four rules

1. One purpose and one reason to change per artifact, which can be stated in one sentence: a skill's description, an
   ADR's title, a document's purpose, the KDoc of a module's main type, of a package, of a class or of a function. The
   artifact's name states that purpose, because a reader often meets the name alone, in a list of skills, files or
   tasks.
2. One owner per rule. A rule is written once and never copied, and other artifacts depend on its owner.
3. Dependencies point one way, from the artifact that uses a rule to its owner, never back, and form no cycle.
4. Reason citations justify a rule and are not dependencies: a record ID, a decision ID, a date, and every link out of
   a record. Records are therefore the bottom of the graph. A link into a record is an ordinary dependency.

### Choosing the direction of a link

When two artifacts link to each other, keep the link that uses a rule, command, shape or fact that the other artifact
owns, and drop the link that only mentions the other. Examples of a mention are an inventory entry, a list of tracked
files, a routing line to a skill, and an owner's pointer to where its rule is described or applied. Claude Code loads a
skill by its description, so no artifact needs a routing line to one.

The author amended this on 2026-12-21. Every session loads `.claude/CLAUDE.md`, so its rules are in context before any
skill is read. A skill therefore never cites or points back to the file, to one of its rules or to one of its sections.
It states its own procedure, or cites the ADR that owns the rule. A rule of `.claude/CLAUDE.md` may point to the skill
that holds its procedure, so between the file and a skill a link runs only from the file to the skill. A skill may still
name the file as something it works on, for example when it regenerates the file, edits it as
[ADR-0028](0028-generated-claude-md-sections.md) allows, routes a rule into it, or writes the map documents that feed
its generated sections.

When both links are uses, a rule sits in the wrong artifact. Move it to its owner and let the other artifact point to
it. When the link to drop sits in a file that a GSD workflow regenerates, such as `.planning/codebase/*.md`, a cut
there would not last: drop the link on the other side and point to the record that owns the fact.

### What the link check reads

An artifact is a tracked Markdown file, except that a skill directory (`.claude/skills/<name>/` with a tracked
`SKILL.md`) is one artifact. A link is one of three forms:

- A Markdown link target, inline as `](target)` or as a reference definition `[label]: target`, without its `#anchor`.
  URL schemes and anchor-only targets are skipped. A target that starts with `/` is read from the repository root, any
  other from the directory of the source file. The target is read as CommonMark reads it: the `<...>` form may hold
  spaces, a bare target may hold balanced parentheses, a title may follow, and `%XX` escapes are decoded (`d%20e.md` is
  `d e.md`). Text that CommonMark would not take as a link, such as a bare target with a space in it, is no link.
- A code span that is only a path with at least one `/` in it, ending in `.md`, with an optional `#anchor`. It is read
  from the repository root first and then from the directory of the source.
- A code span that is only the name of a skill, or any occurrence of `.claude/skills/<name>` in a line.

A bare file name such as `README.md` is no link, because several tracked files share one name. On 2026-12-14 a bare
`README.md` that meant the DCB skill's README resolved to the root README and pulled it, and `docs/quick-start.md`, into
the cycle through a link that did not exist. Self links are dropped, and so are the links between the files of one
skill. A plain-text citation such as ADR-0013, UP-0035, D-16 or a date matches no form. In `.claude/CLAUDE.md` the
lines between the GSD markers are skipped, because their sources own them. A start marker with no end marker fails the
step, because it would hide every later line without a word.

Fenced code is not read, because no reader sees a link there: an example of a link inside a fence is no dependency. A
fence opens with three or more backticks or tildes, indented by at most three spaces, and closes with at least as many
of the same character, as in CommonMark; a fence that never closes runs to the end of the file. A fence inside a
block quote, or indented by four or more spaces as in a deep list item, is not recognised, so a link inside it is still
read.

The record class is a fixed list, and it is the only path list of the check:

- `docs/adr/`, `docs/upstream/` and `docs/event-model/`;
- the planning history: `.planning/phases/`, `.planning/quick/`, `.planning/todos/`, `.planning/debug/`,
  `.planning/spikes/`, `.planning/seeds/`, `.planning/research/` and `.planning/notes/`, then
  `.planning/RETROSPECTIVE.md`, the knowledge reconciliation log `.planning/knowledge-reconciliation.md` and every
  milestone audit, a file directly under `.planning/` whose name ends in `-MILESTONE-AUDIT.md`;
- `.planning/REQUIREMENTS.md`, because a requirement is an approved decision like an ADR, and naming the artifact that
  fulfils it is traceability.

A directory entry matches as a path prefix, a file entry exactly. A record stays an artifact, so a link into it counts
as a dependency. The check reads no link out of it, because its links cite reasons. This is not an exclusion: no file
leaves the graph. Every other tracked Markdown file is read as an ordinary artifact, among them `.planning/PROJECT.md`,
`.planning/ROADMAP.md`, `.planning/STATE.md` and `.planning/codebase/*.md`. A change of the record class amends this ADR
and the check together.

The check is the `link-cycles` step of `scripts/lint.sh`. It reads the whole tracked scope from the start with exactly
this record class, no other include or exclude list and no baseline, and prints each cycle with the file and line of
every link in it. Installed GSD files are untracked, so it never reads them. The check is lexical, so a dependency
written in plain text escapes it, and the review question covers that.

### What the citation check reads

The `claude-md-citations` step of `scripts/lint.sh` enforces the amendment above. It reads two things and applies one
rule:

- The names of the sections and rules of `.claude/CLAUDE.md`. They come from the file itself, so the step keeps no list.
  A name is the text of a heading, or the bold text that opens a line, directly or after `- ` and with one final `.` or
  `:` removed. Only the lines outside the GSD markers count, split as the `claude-md` step splits the file. The names of
  the generated sections are left out, because their sources own them ([ADR-0028](0028-generated-claude-md-sections.md))
  and a quote of one cites its source.
- The text of every tracked file under `.claude/skills/`, read paragraph by paragraph: a run of lines that are neither
  empty nor blank, joined with single spaces. A name that wraps onto the next line is found.
- The rule: a citation is a name in straight double quotes, the form in which the repository cites a section or a rule.
  The step prints the file, the line where the quote opens and the name, and nothing else of the file.

Naming the file passes, and so does a heading written as a code span, such as the `## Working Rules` heading that a
skill routes a rule into. The step fails when the file is missing, cannot be split at its markers or yields no name,
because it would then check nothing. A tracked path with a newline fails it too, so that every printed line starts with
the prefix of the step. It has no exclusion: the vendored skills are read like the others, because upstream text cannot
cite the rules of this repository, and a chance match is decided in the update that brings it. The check is lexical: a
citation that paraphrases a rule without quoting its name escapes it, and question 3 of the review covers that.

### What checks program code

A tool decides one part of the rules for code, which is a ring in the dependencies. Three checks cover it, one for each
level where a ring can form, and the review questions of Confirmation cover what no tool decides:

- Modules: Gradle. A build whose project dependencies form a ring fails with "Circular dependency between the following
  tasks". It was measured on 2026-12-19 with two throwaway projects that depended on each other, and the run ended with
  `BUILD FAILED` naming `:a:compileJava`, `:b:compileJava` and `:a:compileJava` again. The repository adds no rule of its
  own for modules.
- Packages: `PackageCycleArchitectureTest` in the `architectureTest` suite of `:code-rules`, which `check` runs. It
  fails on a ring of packages inside one Kotlin source set. The definition is below.
- Slices of the command service: ADR-0026 with `SliceArchitectureTest`, unchanged.

The package rule reads every Kotlin source below a `src` directory of the backend, tooling and build-logic modules, the
same scope as the other repository-wide rules, and holds no exclusion, allowlist or baseline. It asserts that its graph
is not empty. The definition:

- A node is one package of one source set of one module, for example `io.github.aanbrn.courses.command.capture` in
  `main` of `:command-service`.
- An edge is an import whose name, or its longest dotted prefix, is the full name of a top-level declaration of the
  repository. It points to the node of every file that declares that name. An import of a library is no edge, an import
  that lands on its own node is no edge, and an import alias counts by the full name.
- A ring is a set of two or more nodes that each reach the others through edges.

Two choices of the definition need a reason:

- A node belongs to one source set, because Gradle compiles each source set as a unit and the units form no ring, so a
  real ring lies inside one unit. Merging the source sets of a module reports rings that do not exist. The measurement of
  2026-12-19 found three: in `backend/architecture-rules`, where the architecture tests of package
  `io.github.aanbrn.courses.architecture` import the `catalogue` package of `main`, which imports
  `io.github.aanbrn.courses.architecture` back; in `backend/command-service`, where tests import fixtures that import
  production packages; and in `backend/contracts/kernel`, for the same reason.
- Imports are enough. A reference inside one package needs no import, but it connects a source set only to itself or
  to one it depends on, and those dependencies form no ring, so such a reference cannot close one. detekt's
  `WildcardImport` rule is active, so every import names its declaration. No Kotlin code names a package of the
  repository by its full name outside an import. The full name appears only in KDoc, in string constants such as the
  package names of `BackendScopes`, and in the build scripts that the TestKit tests of build-logic hold in string
  literals.

Two tools were looked at and left as they are. detekt has no dependency or cycle rule: its default configuration of the
release in `gradle/libs.versions.toml` (2.0.0-alpha.8) was read, and `config/detekt/detekt.yml` adds none. The Qodana
profile `.qodana/profiles/courses.xml` names no cycle inspection, and both gate configurations stay as they are. ArchUnit
has a slice cycle assertion, but it is on the classpath of `:backend-rules` only, and that suite reads only the
compiled `main` classes of the backend modules (`IdentifierArchitectureTest`, ADR-0025). Tooling, build-logic and every
test source set would stay unchecked, and a second check for the backend subset would be a second owner of the same
rule, so Konsist is the one check.

### Found violations

Artifacts that already break the rules are audited once, when this decision is made. Each violating artifact gets one
todo that groups all its violations. The todos are fixed after this ADR merges, each with its own review. The todo for
`writing-for-readers` is the first.

For program code the measurement of 2026-12-19 found no ring in any source set, so no code needed a fix and no todo was
opened. The questions that need judgment, one responsibility, a name that states it, one owner per piece of knowledge
and the right place, apply whenever an agent creates, changes or reviews code, with no separate audit of the existing
code.

The author amended this on 2026-12-19: the existing artifacts, program code included, are audited once more, against the
four questions that Confirmation had on that day. For that audit this paragraph replaces the statement above that the
existing code gets no separate audit. Each violating artifact gets one todo that groups all its violations, as the first
paragraph says. The update of quick task 261219-syb under More Information gives the reason.

The author amended the grouping of that audit on 2026-12-20: a piece of knowledge copied into several artifacts, such
as a rule, a value, a list or a helper, becomes one todo filed at the artifact that should own it, and that todo lists
every copy. Every other violation stays one todo per artifact. The update of 2026-12-20 under More Information gives
the reason.

### Consequences

- Good, because a rule changes in one place, and the artifacts that use it do not carry a copy that can drift.
- Good, because a cycle fails the Lint job when it is written, with the file and line of every link in it.
- Good, because a ring of packages fails the build when it is written, in every source set of the repository, with the
  path and line of every import in it.
- Good, because the owner definition gives the routing of learnings (to a skill, a document or `.claude/CLAUDE.md`) its
  targets.
- Bad, because links that only mention another artifact go away, so a reader sometimes finds a related artifact through
  its directory or description and not through a link.
- Bad, because the check is lexical: a dependency written in plain text escapes it, and the review question covers it.
- Bad, because the code check reads imports, so a full name written in code instead of an import escapes it. detekt
  rejects wildcard imports, and the review questions cover the rest.
- Bad, because existing violations remain until their todos close.

### Confirmation

Four checks and one review question:

- The `link-cycles` step, run in the CI Lint job and locally with `mise x -- scripts/lint.sh`. Its fixture cases in
  `scripts/lint/test-link-cycles.sh` cover each link form, the record class entry by entry and the generated sections.
- The `claude-md-citations` step, run in the CI Lint job and locally with `mise x -- scripts/lint.sh`. Its fixture cases
  in `scripts/lint/test-claude-md-citations.sh` cover a planted citation, a wrapped name, the bold names, a generated
  name and the allowed mentions of the file.
- `PackageCycleArchitectureTest`, run by `check` through the `architectureTest` suite of `:code-rules`. Its planted
  cases prove that it finds a ring and keeps source sets apart, and it asserts that its graph holds the sources of the
  backend, tooling and build-logic modules.
- Gradle itself, for the project dependencies of the modules.
- The review question, written only here. Every agent asks it, in every kind of work, about every artifact it creates,
  changes or reviews: when it plans, before each commit when it executes, and in every review, the code review and the
  reviews by Codex included. A review with a separate cold reader pass has the fact pass ask it. The agent asks every
  question below about the whole artifact, not only about its diff, because a name or a purpose that a change leaves
  alone can still be wrong. They are yes-or-no questions, each with its form for program code where the wording differs:
  1. Can the artifact's purpose be stated in one sentence, with one reason to change? For code: one responsibility for
     each module, package, class and function.
  2. Is every rule it states written only here, copied from no owner and copied by no other artifact? For code: one
     owner for each piece of knowledge, which other code uses and does not copy.
  3. Does every link point to the owner of something the artifact uses, with none pointing back to a user or only
     mentioning another artifact? For code: dependencies point one way, from the user to the owner, with no ring between
     modules or packages.
  4. Does the artifact's name state its one purpose? This covers the name of a file, a skill, a document, a workflow or
     a script, and the title of an ADR. For code: the name of each module, package, class, function, Gradle task and
     script states its one responsibility.
  5. Does the artifact stand in the place where it belongs, and does each of its parts, be it code, a test or a text?
     For what the change adds or moves, answer with facts: which places were compared, who passes through each of them
     (the callers of a function, the runs of a test suite, the readers of a page), where the neighbours stand, and where
     the project put similar things before. Without these facts the answer is "no". For code, the answer is written
     down, one line for each new class, each new field that holds state (a cache above all) and each new helper: who
     nearby already does the same, and why this is not their job. The one who writes the code gives the lines in the
     summary of the work, the one who reviews it gives them in the report, and a review without them is incomplete.

A "no" is a finding. It is never a verdict on whether a text is clear, which the author alone decides.

## Pros and Cons of the Options

### A review question only

- Good, because it costs nothing to run.
- Bad, because nothing notices a cycle. The thirteen-artifact cycle formed with no one choosing it.

### A cycle check that starts with skills and templates and widens with each audit

- Good, because the first version is green with one change of wording.
- Bad, because the scope is an include list that grows, so the rule is unchecked for the artifacts that were not yet
  added, and the author decided against a check with a partial scope.

### A cycle check that counts the links out of every record

- Good, because it applies one definition to every file.
- Bad, because a record cites the reasons it was written for, so it links to many later artifacts and sibling records.
  The graph measured 59 artifacts in one component, plus a cycle of three upstream records (0004, 0005 and 0020), and
  the research estimated about 20 sentences to change, 12 forward ADR links and about 35 back links from ADRs.

### Alternative C (chosen)

- Good, because the check covers the whole tracked scope from the start, with a record class that follows a reason: a
  record cites, an artifact depends.
- Good, because the places to change are 28, all in artifacts that still use their text, and none in a record.
- Bad, because the record class is a list that has to be kept in step with the check, which one amendment of this ADR
  covers.

### Alternative A: all of `.planning/` ordinary

- Good, because it has no special entries in the record class beyond the documents.
- Bad, because it adds 7 places to change, among them edits of the knowledge reconciliation log, a record written once,
  and of approved requirements. Every owner that cites a planning record risks a new cycle.

### Alternative B: the planning history as records, `.planning/REQUIREMENTS.md` ordinary

- Good, because the requirements are checked like any document.
- Bad, because it adds 3 places to change, in `.planning/REQUIREMENTS.md`, and the approved requirements TOOL-01,
  AIDEV-02 and AIDEV-03 lose the names of the artifacts that fulfil them.

### Alternative D: `.planning/` left out by path

- Good, because it has the fewest places to change.
- Bad, because it is a path exclusion, which the decision forbids, and the links of `.planning/PROJECT.md` and of the
  codebase map go unchecked, although both are owners by the definition above.

## More Information

- Measurement of 2026-12-14 on commit 6699acdc, with the definition above:

  | Record class                                                 | Artifacts in the cycle | Places to change |
  | ------------------------------------------------------------ | ---------------------- | ---------------- |
  | D: `.planning/` left out by path                             | 11                     | 26               |
  | C (chosen): planning history and the requirements as records | 13                     | 28               |
  | B: planning history as records, requirements ordinary        | 14                     | 31               |
  | A: all of `.planning/` ordinary                              | 16                     | 35               |
  | Links out of every record counted (third option)             | 59, and a cycle of 3   | not measured     |

  The first research counted ten artifacts in the cycle, because its file set left out the Vale README, the root
  README, `docs/quick-start.md` and all of `.planning/`. The root README and `docs/quick-start.md` dropped out when a
  bare file name stopped being a link.

- The places that changed, by kind. The hand-written `.claude/CLAUDE.md` no longer names a skill to route to, and it
  states no description of a rule that another artifact owns. `docs/tooling.md` names no project skill. The owners of a
  pin or a procedure no longer point back to the page that lists them. The reconciliation skill's route lists no skills,
  and the verification skill's example names no document. `.planning/PROJECT.md` no longer names the page that holds
  the tooling inventory. `docs/tooling.md` names the codebase-map sources of the generated sections through ADR-0028,
  because `/gsd-map-codebase` regenerates `.planning/codebase/STACK.md`.
- The audit of the existing skills, ADRs, templates and `docs/tooling.md` was part of quick task 261214-ssv. Its todos
  group the violations per artifact, and the completed source todo of that task lists a verdict and the depth of
  reading for every audited artifact.
- Two pending todos build on this decision: routing the learnings of phases 1 to 3 to their owners, and the
  architecture track of the agent skills survey.
- Measurement of 2026-12-19 for program code, on the commit of quick task 261219-bp9 that added the package rule: 228
  Kotlin files, which are every `.kt` file below a `src` directory (backend 144, tooling 13, build-logic 71), in 24
  source sets and 47 packages. They hold 685 edges, of which 666 start in the backend, 19 in build-logic and none in
  tooling, whose modules keep each source set in one package. The graph has no ring. With the source sets of a module
  merged it had three false rings, described under "What checks program code". Gradle refused the ring of two
  throwaway projects. detekt 2.0.0-alpha.8 has no dependency or cycle rule and keeps `WildcardImport` active, and the
  Qodana profile names no cycle inspection.
- Updated on 2026-12-19 (recorded by quick task 261219-bp9, on the direction of the author): the scope now names program
  code in every module, the code form of the three review questions and the agents that ask them, in every kind of work
  and not in four reviews, replace the list of four reviews, and the package ring check and the ring rule of Gradle are
  named as the checks of program code. The trigger reaches an agent through the hand-written part of `.claude/CLAUDE.md`
  for Claude and through `AGENTS.md` for Codex, which never reads `.claude/CLAUDE.md`. No decision of the link check
  changed.
- Updated on 2026-12-19 (recorded by quick task 261219-syb, on the decision of the author): the review question gains a
  fourth question on the name of an artifact, with its form for program code, rule 1 says that the name states the
  purpose, the agent asks all four questions about the whole artifact and not only about its diff, and Found violations
  records a second audit of the existing artifacts against all four questions. The reason: the name of the project skill
  `verify-touched-modules` says that it verifies the touched modules, while its responsibility is to verify a change
  before it is committed. The skill passed questions 1 to 3, which ask about purpose, owners and links and not about a
  name, and an agent that changed an artifact asked the questions about its diff only, so a name that no diff touched
  was never questioned. No decision of the link check or of the code checks changed.
- Updated on 2026-12-20 (on the decision of the author in the triage of the second audit): Found violations files a
  copied piece of knowledge as one todo at its owner that lists every copy. The reason: one fix at the owner removes
  every copy at once, while one todo per artifact would leave each of them to decide the owner again, and two of them
  could decide differently. No decision of the link check or of the code checks changed.
- Updated on 2026-12-21 (recorded by quick task 261221-nx7, on the decision of the author): the amendment of "Choosing
  the direction of a link" and the section "What the citation check reads" say that a skill never cites
  `.claude/CLAUDE.md` or one of its rules or sections, and the `claude-md-citations` step checks it. The reason: two
  skills cited rules of a file that every session already reads, which adds nothing and makes the one-way relation
  between the file and a skill two-way, and a planned change was about to add one more. No decision of the link check or
  of the code checks changed.
- Updated on 2026-12-22 (quick task 261222-n01): no decision changed. The `link-cycles` and `claude-md-citations` checks
  moved from `scripts/lint.sh` into `scripts/lint/link-cycles.sh` and `scripts/lint/claude-md-citations.sh`, which the
  steps of the same names run, and their fixture cases into `scripts/lint/test-link-cycles.sh` and
  `scripts/lint/test-claude-md-citations.sh`.
- Updated on 2026-12-28 (recorded by quick task 261228-atk, on the decision of the author): the review question gains a
  fifth question, on the place of an artifact and its parts, and the sentences around the questions no longer count
  them. The reason: on 2026-12-27 the new tests of detekt/detekt#9993 went into `detekt-cli`, although the code that
  they test is in `detekt-core` (UP-0035). The reviews asked for the place of a documentation text only, and the author
  asked about the tests the next day. The question wants facts, because an agent that chose a place finds it right. No
  decision of the link check or of the code checks changed.
- Updated on 2026-12-31 (quick task 261231-qfl): the agent proposed that the answer to question 5 is written down for
  program code, and the author approved it. The reason: in AxonIQ/AxonFramework#5387 (UP-0004) the Kotlin tag resolver
  had a cache of its own beside the cache of its base class, although a comment in the sketch that it was built from
  said to move that cache into the base class. The reviews had question 5 in their brief and checked that the cache is
  thread-safe and lets classes unload, but none asked whether it belongs there, until the maintainer did on 2026-12-31.
  An answer given only in the mind is easily "yes", while a written one shows a weak reason.
- Revisit when an artifact kind appears that the three link forms cannot see, or when a record class entry stops being
  a citation-only file. Revisit the code check when Kotlin code names a declaration of another package by its full name
  instead of an import, when Konsist gains a cycle assertion of its own, or when a second JVM language joins the
  repository. Revisit the citation check when a skill cites a rule of `.claude/CLAUDE.md` without its quoted name, or
  when a vendored update brings a quote that matches a name by chance.
