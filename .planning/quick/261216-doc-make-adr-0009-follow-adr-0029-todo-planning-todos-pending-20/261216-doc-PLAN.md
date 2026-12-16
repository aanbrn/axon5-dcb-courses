---
phase: quick-261216-doc
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - docs/adr/0009-repository-layout-and-project-naming.md
  - docs/adr/0038-contracts-carry-framework-annotations-as-metadata-only.md
  - .planning/todos/completed/2026-12-14-make-adr-0009-follow-adr-0029.md
  - .planning/quick/261216-doc-make-adr-0009-follow-adr-0029-todo-planning-todos-pending-20/261216-doc-SUMMARY.md
files_deleted:
  - .planning/todos/pending/2026-12-14-make-adr-0009-follow-adr-0029.md
autonomous: true

must_haves:
  truths:
    - "ADR-0038 (`docs/adr/0038-contracts-carry-framework-annotations-as-metadata-only.md`) states the framework policy of the contracts modules once, in its current form: Axon and Jackson only as annotations with the libraries as `compileOnly` dependencies, no framework at runtime, the import scope of `ContractsArchitectureTest` (Spring banned in every source set, Axon and Jackson imports restricted to the annotation packages in `src/main` only), the allowed configurations of a contracts build script, and the test-scope allowance with its consequence, its option, its pros and cons, its confirmation, the acceptance of 2026-11-23 and its revisit criterion, naming D-04 and D-44 of Phase 2"
    - "ADR-0009 keeps the repository layout, the flat project names, the contracts split by message kind (D-02) and the command service as a library (D-43) word for word; no line before its More Information names D-04 or D-44, and its D-02 bullet cites ADR-0038 by plain ID for the framework a contracts module may carry"
    - "The two records cite each other by plain-text ID only, with no Markdown link: ADR-0038 cites ADR-0009 for the contracts modules it applies to and in its origin note, ADR-0009 cites ADR-0038 at the contracts split and in its dated update note"
    - "Both ADRs carry the execution day as `date`; ADR-0038 follows docs/templates/adr.md with no aggregate subsection, no template comment and no optional empty keys"
    - "The todo is in `.planning/todos/completed/` with one `## Outcome` section naming ADR-0038 and is gone from `.planning/todos/pending/`"
    - "The SUMMARY lists every place outside the planning history that cites ADR-0009, every backend file that cites D-04 or D-44, and every known restatement of the moved policy, each classified with its owner, and answers the three review questions of ADR-0029 for both ADRs"
    - "Only the files of `files_modified` and `files_deleted` (and this plan) change: no code, build script, codebase map, skill, ADR-0007 or `docs/tooling.md`"
    - "`checkAdrs` reports nothing but the gaps ADR-0036 and ADR-0037 that the sibling items 261216-doa and 261216-dob fill; Prettier on both ADRs, `spotlessCheck`, both architecture suites and the full `scripts/lint.sh` pass on the committed tree"
  artifacts:
    - path: "docs/adr/0038-contracts-carry-framework-annotations-as-metadata-only.md"
      provides: "The framework policy of the contracts modules, split out of ADR-0009, in its current form"
      contains: "# ADR-0038: The contracts carry framework annotations as metadata only"
    - path: "docs/adr/0009-repository-layout-and-project-naming.md"
      provides: "The repository layout, the project naming and the contracts split only"
      contains: "Which framework a contracts module may carry is decided in ADR-0038"
    - path: ".planning/todos/completed/2026-12-14-make-adr-0009-follow-adr-0029.md"
      provides: "The closed todo with its Outcome note"
      contains: "## Outcome"
    - path: ".planning/quick/261216-doc-make-adr-0009-follow-adr-0029-todo-planning-todos-pending-20/261216-doc-SUMMARY.md"
      provides: "The move map, the citation list, the ADR-0029 answers, the notes for the orchestrator and the Verification list"
      contains: "## Citations of ADR-0009"
  key_links:
    - from: "docs/adr/0009-repository-layout-and-project-naming.md"
      to: "docs/adr/0038-contracts-carry-framework-annotations-as-metadata-only.md"
      via: "the D-02 bullet and the dated update note under More Information name ADR-0038 as a plain ID"
    - from: "docs/adr/0038-contracts-carry-framework-annotations-as-metadata-only.md"
      to: "docs/adr/0009-repository-layout-and-project-naming.md"
      via: "the Context names ADR-0009 as a plain ID for the contracts modules the policy applies to, and the origin note under More Information names the record that held the policy until the split"
    - from: ".planning/todos/completed/2026-12-14-make-adr-0009-follow-adr-0029.md"
      to: "docs/adr/0038-contracts-carry-framework-annotations-as-metadata-only.md"
      via: "the Outcome note says what moved to ADR-0038 and that the SUMMARY lists every citation to repoint"
---

<objective>
Make ADR-0009 follow rule 1 of ADR-0029 (one purpose, one reason to change). ADR-0009 decides two things that change
for different reasons: where the backend code lives and how its Gradle projects are named (layout reasons), and how much
framework a contracts module may carry (dependency-policy reasons, D-04 and D-44 of Phase 2). Move the second into the
new record `docs/adr/0038-contracts-carry-framework-annotations-as-metadata-only.md`, stated once in its current form;
ADR-0009 keeps the layout, the project naming and the contracts split by message kind, and cites ADR-0038 at the
contracts split. Close the todo `.planning/todos/pending/2026-12-14-make-adr-0009-follow-adr-0029.md` with an Outcome
note. Edit no code, build script or other document; list every place that cites ADR-0009 (or D-04 and D-44) for the
moved policy in the SUMMARY.

Purpose: a reader who asks where the framework policy of the contracts is written gets one answer, a record whose title
says so, and a change of the module layout no longer touches the record of the dependency policy (or the other way
round).

Output: the new ADR-0038, the narrowed ADR-0009, the todo in `completed/` with its Outcome note, and the SUMMARY with
the move map, the citation list, the ADR-0029 answers and the Verification list.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/STATE.md
@.claude/CLAUDE.md
@.planning/todos/pending/2026-12-14-make-adr-0009-follow-adr-0029.md
@docs/adr/0009-repository-layout-and-project-naming.md
@docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md
@docs/templates/adr.md
@.claude/skills/writing-for-readers/SKILL.md
@.claude/skills/verify-touched-modules/SKILL.md

Facts gathered at planning time (HEAD 639cfc95, the batch base, 2026-12-16):

- Line map of `docs/adr/0009-repository-layout-and-project-naming.md` (285 lines). Front matter lines 1-5 (`date`
  line 3, "2026-12-05"); title line 7. Context: line 16 "Four questions followed:", the questions lines 18-21, of
  which line 20 is the framework question. Decision Drivers lines 25-37, of which line 28 (the contracts are shared by
  every service and by the BFF) is the policy's. Considered Options lines 41-50: lines 47-48 are the option of
  `compileOnly` metadata versus pure Kotlin contracts versus deciding by spike. Decision Outcome: the chosen-option
  sentence lines 54-56 names "annotation-only framework use" among the chosen parts; bullets Layout (58-63), Flat names
  (64-82), Contracts by message kind (D-02) (83-85), Metadata only (D-04, D-44) (86-91) and The command service starts
  as a library (D-43) (92-94); the amendment paragraphs of 2026-12-05 (96-168) are layout and stay. Consequences lines
  172-189: line 174-175 (a consumer receives annotations and nothing else) and lines 177-180 (the rule is looser than
  the strictest reading; the test-scope allowance and the vector test) are the policy's. Confirmation lines 193-197:
  the first bullet (193-195) joins the import rules and the allowed configurations (policy) with the check that exactly
  the four contracts modules have a build script (layout, D-02). Pros and Cons lines 199-268: the section
  `` ### `compileOnly` annotations `` (256-261) is the policy's. More Information lines 270-285: the Decisions line 272
  names D-04 and D-44 with D-01, D-02 and D-43; lines 273-275 record the author's acceptance of the looser scope on
  2026-11-23 (policy); lines 276-279 the amendment of 2026-12-05 (layout); lines 280-283 the revisit criterion, whose
  last clause (from "and tighten" to "the vector test uses") is the policy's; line 285 the `[empty-projects]` link.
- Measured at HEAD in ADR-0009 (whitespace normalised): every moved phrase occurs once; `ContractsArchitectureTest`
  occurs on 3 lines before More Information (87, 123, 193) and once in it (275); exactly 1 line before More
  Information names D-04 or D-44 (line 86); `ADR-0038` occurs 0 times.
- The current form matches the moved text: `backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/ContractsArchitectureTest.kt`
  bans Spring imports in every contracts source set, bans `tools.jackson` and restricts `org.axonframework` and
  `com.fasterxml.jackson` imports to the annotation packages in production sources only (the packages are listed in
  `BackendScopes.allowedAxonPackages` and `BackendScopes.ALLOWED_JACKSON_PACKAGE`), checks that exactly the four
  contracts modules have a build script, and allows Axon and Jackson libraries in a contracts build script only as
  `compileOnly`, `testImplementation` or `testRuntimeOnly`. Its header KDoc cites D-04, D-44 and INFRA-02. The four
  contracts build scripts declare Axon and Jackson only as `compileOnly`, plus `testImplementation(libs.jackson.dataformat.yaml)`
  in the kernel (the vector test).
- Decision IDs: Phase 2 D-04 is the metadata-only rule for Axon annotations and D-44 extends it to
  `jackson-annotations` (`.planning/phases/02-runtime-infrastructure-dcb-spikes/02-CONTEXT.md` lines 55-57 and
  244-247). D-44 also chose `@JsonTypeInfo` on the sealed results over the spike's mix-in, which ADR-0007 records
  (lines 84-86, 143-146, 157). Phase 3 reuses the ID D-04 for the decision reference of the capture (ADR-0020:103 and
  four command-service files), a different decision. INFRA-02 (`.planning/REQUIREMENTS.md:22`) asks for contracts
  modules with no Spring or framework logic.
- Citations of ADR-0009 at HEAD outside the planning history
  (`git grep -n -e 'ADR-0009' -e '0009-repository-layout'`): `.claude/CLAUDE.md:298` (a generated line, source
  `.planning/codebase/ARCHITECTURE.md:87`, ADR-0028), `.planning/codebase/ARCHITECTURE.md:87` ("Contracts are
  framework-free at runtime (ADR-0009 D-04, D-44)", the moved policy), `.planning/codebase/CONVENTIONS.md:53`
  (`projectDir`, layout), `.planning/codebase/STRUCTURE.md:13`, `:57` and `:208` (layout and D-02),
  `.planning/STATE.md:158` (the todo line), `:334` and `:335` (the quick tasks of the amendment of 2026-12-05),
  `docs/adr/0007-kotlin-ids-tags-and-serialization.md:25` and `:118` (the moved policy),
  `docs/adr/0025-uuidv7-identifiers-from-one-generator.md:307` (the module layout), and
  `build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/AdrCheckFunctionalTest.kt:121`
  and `:127` (a fixture string that names ADR number 0009, no citation). The rest are planning records:
  `.planning/quick/` (9 files, 103 lines), `.planning/phases/` (4 files, 14 lines) and `.planning/todos/completed/`
  (2 files, 10 lines).
- Decision-ID citations in the backend (`git grep -n -w -e 'D-04' -e 'D-44' -- backend`): Phase 2 D-04 or D-44 in
  `ContractsArchitectureTest.kt:15` and `:91`, `BackendScopes.kt:39` and `:49`, the build scripts of the commands
  (`:7`), events (`:6`) and queries (`:7`, `:8`) contracts and of `backend/serialization-jackson` (`:9`, `:15`), and
  `backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/UuidGenerator.kt:16`; Phase 3
  D-04 in `CommandServiceConfigurationEnhancer.kt:60`, `capture/DecisionReferenceProvider.kt:11` and the tests
  `DecisionReferenceProviderTest.kt:16` and `DecisionReferenceTest.kt:37`. Decision IDs travel with their rule, so none
  of these needs a change. ADR-0025 cites "Phase 2 D-04" on lines 29, 37, 50 and 272.
- Restatements of the moved policy that cite no ADR (copies under ADR-0029 rule 2): `.planning/codebase/ARCHITECTURE.md:102`,
  `.planning/codebase/CONVENTIONS.md:169-171`, `.planning/codebase/STACK.md:146`, `.planning/codebase/TESTING.md:307`,
  `docs/tooling.md:110` (a mention), ADR-0007 lines 85-86 and 144 (the `compileOnly` half of D-44), and
  `.claude/skills/spike-findings-axon5-dcb-courses/references/kotlin-ids-tags-serialization.md:54` ("Contracts need no
  Jackson dependency", a spike-era statement that D-44 superseded). Pending todos that own some of these:
  `2026-12-14-make-the-codebase-map-follow-adr-0029.md` (the map is regenerated by `/gsd-map-codebase`, so a hand edit
  does not last), `2026-12-14-make-adr-0007-follow-adr-0029.md` (its text covers message naming only),
  `2026-12-14-make-the-spike-findings-skill-follow-adr-0029.md` and `2026-12-14-make-docs-tooling-md-follow-adr-0029.md`.
- `checkAdrs` (`build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/AdrCheck.kt`) requires the
  front matter keys `status`, `date` and `decision-makers`, the title `# ADR-NNNN: <title>` with the file's number, the
  non-empty sections Context and Problem Statement, Considered Options and Decision Outcome, and numbers from 0001
  without gaps. It writes its problems to `build/reports/governance/adrs.txt` before it fails; the file was empty at
  HEAD (run on 2026-12-16). `docs/adr/` runs 0001 to 0035 at HEAD. The sibling items 261216-doa and 261216-dob create
  ADR-0036 and ADR-0037 in their own worktrees, so in this worktree the report holds exactly the lines
  `docs/adr: ADR-0036 is missing; numbering runs from 0001 without gaps` and the same line for ADR-0037, and nothing
  else when this item is correct. The merged batch fills the gaps.
- Checks that read `docs/adr/`: `checkAdrs` (Gradle, root); the `link-cycles` step of `scripts/lint.sh`, which reads
  `docs/adr/` as records (a link out of an ADR is a citation and is not followed); Vale (`docs/**/*.md`), typos,
  latin-script, editorconfig and reuse steps of `scripts/lint.sh`, which read `git ls-files`, so a new file must be
  staged before they see it; Spotless (Prettier for Markdown), which formats `docs/` but excludes `.planning` and
  `.claude`. No Konsist rule reads an ADR file, but `verify-touched-modules` runs both architecture suites whenever
  `docs/adr/` changes. `scripts/adr/shape-check.sh` applies only to an ADR with a `### Coming from aggregates`
  subsection, which neither ADR has. At HEAD the Prettier check (catalog version 3.10.2) passes on ADR-0009 and the
  todo, and `scripts/lint.sh vale typos link-cycles latin-script` passes (4 of 4).
- Formatting: Prettier formats Markdown with `proseWrap: preserve`, so new prose is wrapped by hand at 120 columns and
  moved lines may keep their wrapping. Vale lints `docs/**/*.md` with the vendored Google style and the project style:
  British spelling, no first person, no future tense, no serial comma, ISO dates, "for example" instead of Latin
  abbreviations.
- `docs/adr/**` is not a governed path (`governance/governed-paths.txt` line 72 lists it among the paths a Gradle check
  owns). No governed file is in scope.

Decisions taken at planning (Claude's discretion, each with its reason):

- New file `docs/adr/0038-contracts-carry-framework-annotations-as-metadata-only.md`, title
  `# ADR-0038: The contracts carry framework annotations as metadata only`, which states the rule in one sentence
  (ADR-0029 rule 1). Front matter `status: "accepted"` (the decision was accepted in Phase 2 and the split changes
  none), `date` the execution day, `decision-makers: ["repository author"]` as ADR-0009; no `consulted` or `informed`.
  No aggregate-comparison subsection: an aggregate design would choose the same dependency policy (template rule), so the
  Context has neither of the two level-3 headings.
- ADR-0009 keeps its file name and title: the title names the layout, the flat names and the contracts split, none of
  which moves.
- The two records cite each other by plain-text ID, never by Markdown link, as ADR-0009 already cites ADR-0011 and as
  ADR-0007 cites ADR-0009; a plain ID is a reason citation that `link-cycles` does not read (ADR-0029, What the check
  reads). ADR-0038 names ADR-0009 in its Context for the modules the policy applies to, instead of listing the four
  modules again (a copy of D-02). ADR-0009 names ADR-0038 once at the D-02 bullet, as the item asks ("cites the new
  ADR for the contracts split"), and once in the dated update note.
- The moved text keeps its words with two exceptions: the clause of the rule bullet that says when the author accepted
  its scope becomes "with this scope", because the moved More Information bullet keeps the acceptance with its date;
  and the revisit clause cut from ADR-0009's revisit bullet becomes a sentence of its own.
- ADR-0038 names "D-04 and D-44 of Phase 2", because Phase 3 reuses the ID D-04, and adds INFRA-02 as the requirement
  the rule serves (the header KDoc of `ContractsArchitectureTest` cites it). It does not cite ADR-0007: ADR-0007 uses
  this policy (its driver on line 25), so a citation back would point to a user. The SUMMARY records that D-44 has two
  owners: ADR-0007 for `@JsonTypeInfo` on the sealed results, ADR-0038 for the `compileOnly` dependency.
- ADR-0009 keeps its Context question on how the message types are packaged and what they depend on: the D-02 module
  graph answers it.
- The `ContractsArchitectureTest` confirmation is split: the check of the four contracts modules stays with D-02 in
  ADR-0009, the import and configuration checks move to ADR-0038.
- The todo has a single item, so it is closed: moved with `git mv` to `.planning/todos/completed/` and committed with
  plain git, not `gsd-tools query commit`, which can drop a file deletion (UP-0033).
</context>

<planner_contributions>
- API Coverage Decision Checkpoint (`workflow.api_coverage_gate: true`): `api-coverage.cjs --json` over the item
  description and this plan returned `detected: false` (exit 1, no signal). The item integrates no external API, so
  no coverage matrix is written.
- Assumption-Delta Architecture Checkpoint (`workflow.assumption_delta` unset, advisory): a quick-batch item has no
  ROADMAP phase, so `assumption-delta.cjs --json` ran over the item description (`detected: false`) and over the item
  description plus this plan (`detected: true`, on prose words only: "second" decision of the record, D-44 "also"
  chose, a lint "fallback", the template's "optional" keys, the "chosen"-option sentence, an aggregate design would
  "choose"). No identity model, key or abstraction gains a second case. Decision recorded below.
- Schema Push Detection Gate (`workflow.schema_push_detection` unset): no schema file is in scope (two Markdown
  records, a todo and a SUMMARY; no ORM pattern of the gate matches), so no push task is injected.
- Security (`workflow.security_enforcement: true`, ASVS level 1, block on high): the `<threat_model>` block below; no
  threat is rated high, so none blocks.
</planner_contributions>

<assumption_delta_decision>
- Primary noun: the decision record (an ADR), unchanged.
- Decision: no-change. One record is split into two records of one kind under the existing one-record-per-decision
  model of `docs/adr/`; no identity model, key or abstraction gains a second case, and no invariant test applies to a
  documentation move.
</assumption_delta_decision>

<tasks>

<task type="tracer">
  <name>Task 1: Create ADR-0038 with the metadata-only rule, moved out of ADR-0009, end to end</name>
  <files>docs/adr/0038-contracts-carry-framework-annotations-as-metadata-only.md, docs/adr/0009-repository-layout-and-project-naming.md</files>
  <read_first>
    - docs/adr/0009-repository-layout-and-project-naming.md (the whole file, once)
    - docs/templates/adr.md (the whole file, once)
    - .planning/todos/pending/2026-12-14-make-adr-0009-follow-adr-0029.md
    - backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/ContractsArchitectureTest.kt
    - backend/contracts/kernel/build.gradle.kts, backend/contracts/commands/build.gradle.kts, backend/contracts/events/build.gradle.kts, backend/contracts/queries/build.gradle.kts
  </read_first>
  <action>
One rule goes the whole way first: the new record with its required sections, the rule moved out of ADR-0009, its
option, its pros and cons and its confirmation, and the gates. Line numbers are those of HEAD 639cfc95.

0. Record the starting commit for the SUMMARY: `git rev-parse HEAD`.
1. Check the current form: compare the rule bullet of ADR-0009 (lines 86-91) and its confirmation (lines 193-195) with
   `ContractsArchitectureTest` and the four contracts build scripts. They matched at planning. If a sentence no longer
   matches the code, stop and report it: this item moves a decision and changes none.
2. Create `docs/adr/0038-contracts-carry-framework-annotations-as-metadata-only.md` from `docs/templates/adr.md`, as
   decided at planning: front matter `status: "accepted"`, `date: "<execution day, YYYY-MM-DD>"`,
   `decision-makers: ["repository author"]`; delete the template comment, the keys `consulted` and `informed`, and the
   two Context subsection headings with their placeholder; title line exactly
   `# ADR-0038: The contracts carry framework annotations as metadata only`.
3. Context and Problem Statement of ADR-0038, two or three sentences that start from what the reader knows and end
   with the moved question of ADR-0009 line 20, for example: "The contracts modules that ADR-0009 lays out hold the
   messages that every service and the BFF share. A message describes itself to the frameworks with annotations: Axon
   reads its name, version and tags from them, and Jackson reads from one which case of a sealed command result it
   is. The question is how much framework a contracts module may carry." Name ADR-0009 as a plain ID, never as a
   Markdown link, and list no module (D-02 is ADR-0009's). Apply the check of `writing-for-readers` (section Check
   before showing a draft) to these sentences only. Task 2 removes the question from ADR-0009.
4. Considered Options of ADR-0038: move ADR-0009's option bullet of lines 47-48 word for word.
5. Decision Outcome of ADR-0038: a chosen-option sentence for this option, reasoned from the moved pros and cons, for
   example `Chosen option: "framework annotations as `compileOnly` metadata in the contracts", because a message keeps
   its name, version and tags on its own type while the contracts carry no framework at runtime.` Under it, the rule
   bullet of ADR-0009 lines 86-91 with its bold label word for word, except one clause: the words between "enforces
   it" and the colon, which say when the author accepted the scope, become "with this scope" (the acceptance moves with
   its date in Task 2). Then `### Confirmation` with one bullet: `ContractsArchitectureTest` in `:architecture-rules`
   checks the import rules and the allowed configurations in the contracts build scripts, and `check` runs it with
   every other suite (the words of ADR-0009 lines 193-195 for these two checks).
6. Pros and Cons of the Options of ADR-0038: move ADR-0009's section of lines 256-261 (heading and three bullets) word
   for word.
7. In ADR-0009 remove what moved: the option bullet of lines 47-48, the rule bullet of lines 86-91 and the section of
   lines 256-261, and reduce the Confirmation bullet of lines 193-195 to the check that stays with D-02:
   "`ContractsArchitectureTest` in `:architecture-rules` checks that exactly the four contracts modules have a build
   script. `check` runs it with every other suite." Change nothing else in ADR-0009 in this task; Task 2 finishes it.
8. Stage both files (`git add`), so the lint steps, which read `git ls-files`, see the new record. Run the gates below.
   If the Prettier check fails, run `mise x -- ./gradlew spotlessApply --console=plain` (Spotless formats `docs/` and
   excludes `.planning` and `.claude`), confirm with `git status --short` that only the two ADRs changed, and stage them
   again. Never run Prettier with `--write` on a file under `.planning/` or `.claude/`. If the sandbox refuses a gate
   chain because it mixes git with other commands, run the git command on its own and the rest unchanged.
9. Commit both files: `docs(261216-doc): move the metadata-only rule of the contracts into ADR-0038`.
  </action>
  <verify>
    <automated>F=docs/adr/0009-repository-layout-and-project-naming.md; N=docs/adr/0038-contracts-carry-framework-annotations-as-metadata-only.md; R=build/reports/governance/adrs.txt; has() { tr '\n' ' ' < "$2" | tr -s ' ' | grep -q -F -- "$1"; }; test -f "$N" && grep -qx '# ADR-0038: The contracts carry framework annotations as metadata only' "$N" && grep -qx 'status: "accepted"' "$N" && ! grep -q -F '<!--' "$N" && ( for p in '## Context and Problem Statement' '## Considered Options' '## Decision Outcome' '### Confirmation' 'The contracts may carry Axon and Jackson annotations, with the libraries as `compileOnly` dependencies, so a contracts module has no framework at runtime.' 'Spring is banned in every source set, while Axon and Jackson imports are banned in `src/main` only, restricted to the annotation packages.' 'never as `implementation`, `api` or `runtimeOnly`.' 'Framework annotations as `compileOnly` metadata in the contracts (chosen)' '### `compileOnly` annotations' 'the spikes confirmed that the annotations work as metadata (spike 002)' 'checks the import rules and the allowed configurations in the contracts build scripts'; do has "$p" "$N" || { echo "ADR-0038 lacks: $p"; exit 1; }; done ) && ( for p in 'accepted its scope when it was written'; do has "$p" "$N" && { echo "ADR-0038 keeps: $p"; exit 1; }; done; exit 0 ) && ( for p in '**Metadata only (D-04, D-44).**' 'never as `implementation`, `api` or `runtimeOnly`' '### `compileOnly` annotations' 'Framework annotations as `compileOnly` metadata' 'checks the import rules, the allowed configurations'; do has "$p" "$F" && { echo "ADR-0009 keeps: $p"; exit 1; }; done; exit 0 ) && ( for p in 'checks that exactly the four contracts modules have a build script' '**Contracts by message kind (D-02).**' '**The command service starts as a library (D-43).**' '**Flat names.**' '### Contracts split by message kind' 'MessageArchitectureTest'; do has "$p" "$F" || { echo "ADR-0009 lost: $p"; exit 1; }; done ) && mise x -- npx --yes "prettier@$(sed -n 's/^prettier = "\(.*\)"$/\1/p' gradle/libs.versions.toml)" --check "$F" "$N" && mise x -- scripts/lint.sh vale typos link-cycles latin-script && { rm -f "$R"; mise x -- ./gradlew checkAdrs --console=plain; test -f "$R" && ! grep -v -x -E 'docs/adr: ADR-003[67] is missing; numbering runs from 0001 without gaps' "$R"; }</automated>
    <!-- ADR-0038 file, title, required sections and moved rule phrases: [HEAD=absent EXPECT==present @639cfc95] -->
    <!-- dated acceptance clause in the ADR-0038 rule bullet: [HEAD=absent EXPECT==absent @639cfc95 GUARD MUTATION: moving the bullet without the one reword turns the gate red] -->
    <!-- rule bullet, configuration sentence, option, pros-and-cons heading and joint confirmation in ADR-0009 (once each at HEAD): [HEAD=present EXPECT==absent @639cfc95] -->
    <!-- four-modules confirmation of ADR-0009 in its reduced form (HEAD has only the joint form): [HEAD=absent EXPECT==present @639cfc95] -->
    <!-- layout guards in ADR-0009 (D-02 bullet, D-43 bullet, Flat names, D-02 pros and cons, MessageArchitectureTest): [HEAD=present EXPECT==present @639cfc95 GUARD MUTATION: deleting any of them turns the gate red] -->
    <!-- Prettier check and the four lint steps pass at HEAD; checkAdrs report empty at HEAD, after the edit only the sibling gap lines 0036 and 0037 -->
  </verify>
  <done>ADR-0038 exists with the required sections and carries the metadata-only rule in its current form with its
  option, confirmation and pros and cons; ADR-0009 no longer holds them and keeps the four-modules check; Prettier,
  Vale, typos, link-cycles and latin-script pass; `checkAdrs` reports nothing but the sibling gaps; one commit holds
  both files.</done>
</task>

<task type="auto">
  <name>Task 2: Move the rest of the framework policy and leave ADR-0009 with the layout and the naming</name>
  <files>docs/adr/0038-contracts-carry-framework-annotations-as-metadata-only.md, docs/adr/0009-repository-layout-and-project-naming.md</files>
  <read_first>
    - docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md lines 80-87 (the four rules)
  </read_first>
  <action>
Line numbers below are those of HEAD 639cfc95; Task 1 shifted them, so find each passage by its words.

1. Move from ADR-0009 to ADR-0038, word for word:
   a. the Decision Drivers bullet of line 28, into a new section Decision Drivers of ADR-0038 between Context and
      Considered Options;
   b. the Consequences bullets of lines 174-175 (Good) and 177-180 (Bad), into a new `### Consequences` of ADR-0038
      between the rule bullet and `### Confirmation`, Good before Bad;
   c. the More Information bullet of lines 273-275 (the author's acceptance of 2026-11-23, plan 02-11 and the header
      comment of `ContractsArchitectureTest`);
   d. the revisit clause of lines 282-283, from "tighten" to "the vector test uses", as a sentence of its own, for
      example "Tighten the test-scope allowance if a contracts module ever needs a test library beyond the one the
      vector test uses."
2. Finish ADR-0038: More Information in this order: an origin bullet, for example "Until <day> this decision was part
   of ADR-0009, which keeps the repository layout and the project naming. Quick task 261216-doc moved it here because
   it changes for dependency-policy reasons, not layout reasons (ADR-0029, rule 1); it supersedes that part of
   ADR-0009, the rules are stated in their current form and no decision changed."; then "Decisions: D-04 and D-44 of
   Phase 2. Requirement: INFRA-02."; then the acceptance bullet of step 1c; then the revisit sentence of step 1d.
   ADR-0009 appears in ADR-0038 only in the Context (Task 1) and in the origin bullet, as a plain ID; ADR-0007 is not
   named (decision at planning).
3. Finish ADR-0009, changing nothing else:
   a. front matter `date` the execution day; title unchanged;
   b. Context: line 16 says "Three questions followed:" and the question of line 20 is gone;
   c. Decision Drivers: the bullet of line 28 is gone;
   d. the chosen-option sentence of lines 54-56 drops "annotation-only framework use" and reads "... together with four
      contracts modules and the wiring in a plain library, because ...";
   e. the D-02 bullet (lines 83-85) ends with one new sentence: "Which framework a contracts module may carry is
      decided in ADR-0038." (plain ID, no Markdown link);
   f. Consequences: the two bullets of step 1b are gone;
   g. More Information: the Decisions line reads exactly "- Decisions: D-01 (amends Phase 1 D-03), D-02, D-43."; the
      acceptance bullet is gone; the revisit bullet ends after "(Gradle advises a flat structure for builds with only a
      few projects)." with a full stop, rewrapped at 120 columns; the amendment bullet of lines 276-279 and the
      `[empty-projects]` link stay; a last bullet records the move, for example "Update of <day> (quick task
      261216-doc): the framework policy of the contracts (D-04, D-44), with its test-scope allowance, the import and
      configuration scope of `ContractsArchitectureTest` and the author's acceptance of 2026-11-23, moved to ADR-0038,
      which supersedes that part of this record, so that each ADR has one reason to change (ADR-0029). No decision
      changed."
4. Read ADR-0038 once as its reader would (a developer who meets the contracts modules for the first time) and apply
   the check of `writing-for-readers` to the sentences this plan wrote (Context, chosen option, origin bullet, revisit
   sentence, ADR-0009's citation sentence and update note); the moved rules keep their words.
5. Stage both files and run the gates below (Prettier failure: `spotlessApply` as in Task 1). Commit:
   `docs(261216-doc): split the contracts framework policy out of ADR-0009 into ADR-0038`.
  </action>
  <verify>
    <automated>F=docs/adr/0009-repository-layout-and-project-naming.md; N=docs/adr/0038-contracts-carry-framework-annotations-as-metadata-only.md; R=build/reports/governance/adrs.txt; D=$(date +%F); has() { tr '\n' ' ' < "$2" | tr -s ' ' | grep -q -F -- "$1"; }; pre() { awk '/^## More Information/{exit} 1' "$1"; }; mi() { awk '/^## More Information/{m=1} m' "$1"; }; grep -qx '# ADR-0009: Backend code lives under `backend/` with flat Gradle project names and contracts split by message kind' "$F" && grep -qx "date: \"$D\"" "$F" && grep -qx "date: \"$D\"" "$N" && grep -qx -- '- Decisions: D-01 (amends Phase 1 D-03), D-02, D-43.' "$F" && ! pre "$F" | grep -q -w -E 'D-04|D-44' && awk '/\*\*Contracts by message kind \(D-02\)\.\*\*/{f=1;print;next} f&&/^- \*\*/{f=0} f' "$F" | grep -q 'ADR-0038' && mi "$F" | grep -q 'ADR-0038' && mi "$F" | grep -q '261216-doc' && ! grep -q -F '](0038-' "$F" && ( for p in 'How much framework may a contracts module carry?' 'a framework in them would reach every consumer' 'annotation-only framework use' 'a consumer receives annotations and nothing else' 'looser than the strictest reading' 'The author accepted the looser scope' 'tighten the test-scope allowance' 'Four questions followed'; do has "$p" "$F" && { echo "ADR-0009 keeps: $p"; exit 1; }; done; exit 0 ) && ( for p in 'Three questions followed' '`backend/contracts/{kernel,commands,events,queries}`' 'project(":x").projectDir = file("...")' 'Avoid Unintentionally Creating Empty Projects' '**`tooling/doctor` (`:doctor`).**' 'The move landed in quick task 261205-dbi' 'Revisit the flat names when' 'checks that exactly the four contracts modules have a build script' '### `backend/` directories with flat project names' '### Contracts by domain area' '### The wiring in `backend/command-service`' '[empty-projects]: https://docs.gradle.org'; do has "$p" "$F" || { echo "ADR-0009 lost: $p"; exit 1; }; done ) && pre "$N" | grep -q 'ADR-0009' && mi "$N" | grep -q 'ADR-0009' && mi "$N" | grep -q '261216-doc' && ! grep -q -F '](0009-' "$N" && ! grep -q -E '^### (Coming from aggregates|In this project)' "$N" && ! grep -q -E '^(consulted|informed):' "$N" && tr '\n' ' ' < "$N" | tr -s ' ' | grep -q -i 'how much framework a contracts module may carry' && ( for p in '## Decision Drivers' '### Consequences' '## Pros and Cons of the Options' '## More Information' 'a framework in them would reach every consumer' 'a consumer receives annotations and nothing else from the contracts' 'looser than the strictest reading' '`tools.jackson.dataformat.yaml`' 'The author accepted the looser scope of the contracts rules' 'plan 02-11' 'a test library beyond the one the vector test uses' 'D-04' 'D-44' 'Phase 2' 'INFRA-02' 'ADR-0029'; do has "$p" "$N" || { echo "ADR-0038 lacks: $p"; exit 1; }; done ) && mise x -- npx --yes "prettier@$(sed -n 's/^prettier = "\(.*\)"$/\1/p' gradle/libs.versions.toml)" --check "$F" "$N" && mise x -- scripts/lint.sh vale typos link-cycles latin-script && { rm -f "$R"; mise x -- ./gradlew checkAdrs --console=plain; test -f "$R" && ! grep -v -x -E 'docs/adr: ADR-003[67] is missing; numbering runs from 0001 without gaps' "$R"; }</automated>
    <!-- ADR-0009 title unchanged: [HEAD=present EXPECT==present @639cfc95 GUARD MUTATION: renaming the title of ADR-0009 turns the gate red] -->
    <!-- execution day as date in both ADRs (ADR-0009 has 2026-12-05 at HEAD, ADR-0038 does not exist): [HEAD=absent EXPECT==present @639cfc95] -->
    <!-- ADR-0009 Decisions line without D-04 and D-44: [HEAD=absent EXPECT==present @639cfc95] -->
    <!-- lines naming D-04 or D-44 before More Information of ADR-0009: [HEAD=1 EXPECT==0 @639cfc95] -->
    <!-- ADR-0038 cited in the D-02 bullet and in More Information of ADR-0009 (each region): [HEAD=0 EXPECT>=1 @639cfc95] -->
    <!-- Markdown links between the two records: [HEAD=absent EXPECT==absent @639cfc95 GUARD MUTATION: adding a link from either record to the other turns the gate red] -->
    <!-- moved policy phrases in ADR-0009 (once each at HEAD): [HEAD=present EXPECT==absent @639cfc95] -->
    <!-- layout and naming guards of ADR-0009: [HEAD=present EXPECT==present @639cfc95 GUARD MUTATION: deleting any layout bullet, the tooling regrouping, the revisit criterion or the link reference turns the gate red] -->
    <!-- ADR-0009 named in ADR-0038 Context and More Information, moved phrases and IDs in ADR-0038: [HEAD=absent EXPECT==present @639cfc95] -->
  </verify>
  <done>ADR-0038 holds the whole framework policy of the contracts in its current form, with drivers, consequences,
  confirmation, pros and cons, the acceptance of 2026-11-23, the revisit criterion and an origin note; ADR-0009 holds
  the layout, the naming and the contracts split, cites ADR-0038 at the D-02 bullet and in a dated update note, and
  carries the execution day; no Markdown link joins the two; Prettier, the four lint steps and `checkAdrs` (sibling
  gaps only) pass; one commit holds both files.</done>
</task>

<task type="auto">
  <name>Task 3: Close the todo, list every citation of ADR-0009 and of D-04 and D-44, answer the ADR-0029 review and verify</name>
  <files>.planning/todos/completed/2026-12-14-make-adr-0009-follow-adr-0029.md, .planning/quick/261216-doc-make-adr-0009-follow-adr-0029-todo-planning-todos-pending-20/261216-doc-SUMMARY.md</files>
  <read_first>
    - docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md lines 165-179 (the review question)
    - .planning/todos/completed/2026-12-14-make-adr-0013-follow-adr-0029.md (the form of an Outcome note)
    - .planning/quick/261216-ano-make-adr-0013-follow-adr-0029-todo-planning-todos-pending-20/261216-ano-SUMMARY.md (the form of the move map and the citation table)
  </read_first>
  <action>
1. Citations: run
   `git grep -n -e 'ADR-0009' -e '0009-repository-layout' -- . ':!docs/adr/0009-repository-layout-and-project-naming.md' ':!docs/adr/0038-contracts-carry-framework-annotations-as-metadata-only.md' ':!.planning/todos' ':!.planning/quick' ':!.planning/phases' ':!.planning/quick-batches'`
   and `git grep -n -w -e 'D-04' -e 'D-44' -- backend`, and read each hit in its context. In the SUMMARY section
   `## Citations of ADR-0009`, give a table with file and line (the full repository-relative path as `git grep` prints
   it, because the gate looks for that path), what it cites, where that now lives, and one verdict:
   (a) the moved policy, to repoint to ADR-0038 by its owner, naming that owner: expected
   `.planning/codebase/ARCHITECTURE.md:87` (regenerated by `/gsd-map-codebase`; the codebase-map todo), the generated
   line `.claude/CLAUDE.md:298` (its source is that map line, ADR-0028), and
   `docs/adr/0007-kotlin-ids-tags-and-serialization.md:25` and `:118` (a record; no pending todo covers them, see the
   notes); (b) a layout, naming or D-02 citation that stays: `.planning/codebase/CONVENTIONS.md:53`,
   `.planning/codebase/STRUCTURE.md:13`, `:57` and `:208`, `docs/adr/0025-uuidv7-identifiers-from-one-generator.md:307`;
   (c) no rule: `.planning/STATE.md:158`, `:334` and `:335`, and the fixture strings of `AdrCheckFunctionalTest.kt:121`
   and `:127`; (d) a decision-ID citation that stays valid because the ID moved with its rule: the Phase 2 D-04 and D-44
   hits in the backend and ADR-0025 lines 29, 37, 50 and 272, each with whether it names D-04, D-44 or both; (e) a
   different decision that shares the ID: the Phase 3 D-04 hits (confirm each by its context). Then a second table of
   the restatements that cite no ADR (planning facts list them: the four codebase-map lines, `docs/tooling.md:110`,
   ADR-0007 lines 85-86 and 144, the spike-findings reference line 54), each with the todo that owns it or "none". Count
   the planning records per directory and leave them as they are (ADR-0029 rule 4). If a grep finds a hit that the
   planning facts do not list, classify it the same way. Edit none of these files.
2. Answer the three review questions of ADR-0029 (Confirmation) with yes or no for ADR-0009 and for ADR-0038 in the
   SUMMARY section `## ADR-0029 review`, each with one sentence of purpose. A "no" that this plan caused (a copy, a
   Markdown link between the two records, a rule stated twice) is fixed in a new commit
   `docs(261216-doc): <what it fixes>` before the SUMMARY. A "no" that predates it is reported with the todo that owns
   it, unfixed. Say for question 2 that D-44 has two owners by subject (ADR-0007 the placement of `@JsonTypeInfo`,
   ADR-0038 the `compileOnly` dependency). A "no" is a finding, never a verdict on clarity.
3. Close the todo: `git mv .planning/todos/pending/2026-12-14-make-adr-0009-follow-adr-0029.md
   .planning/todos/completed/2026-12-14-make-adr-0009-follow-adr-0029.md`; add
   `  - docs/adr/0038-contracts-carry-framework-annotations-as-metadata-only.md` to its front matter `files:` list; and
   append one section `## Outcome` after Solution, in the form of the ADR-0013 todo's note: the day and quick task
   261216-doc; what moved to ADR-0038 (the metadata-only rule with its import and configuration scope, the test-scope
   allowance, D-04 and D-44 of Phase 2, the acceptance of 2026-11-23 and its revisit criterion), that ADR-0038
   supersedes that part, that ADR-0009 keeps the layout, the project naming, the contracts split and the command service
   as a library and cites ADR-0038 at the contracts split and in a dated update note; the findings of step 2; and that
   the SUMMARY lists every citation to repoint. Change no other line. Stage it and commit with plain git (`git add`,
   then `git commit`), not `gsd-tools query commit`, which can drop the deletion (UP-0033):
   `docs(261216-doc): close the todo that makes ADR-0009 follow ADR-0029`. Do not edit `.planning/STATE.md`; the batch
   completion updates its todo line. Never run Prettier with `--write` on `.planning/` files.
4. Write the rest of the SUMMARY: `## Decisions` (the planning decisions applied, and the starting commit of Task 1);
   `## Move map` (every moved passage of ADR-0009 by its line at 639cfc95, its destination and its form: verbatim,
   reworded with the reason, split, or dropped with the reason); `## Notes for the orchestrator` (that `checkAdrs` in
   this worktree reports exactly the gaps ADR-0036 and ADR-0037 of the sibling items, so the merged batch must run
   `mise x -- ./gradlew checkAdrs --console=plain` with an empty `build/reports/governance/adrs.txt`; that the todo
   line `.planning/STATE.md:158` points to the pending path until the batch completion updates it; that the ADR-0007
   citations on lines 25 and 118 need a repointing that no pending todo names, so the ADR-0007 todo or a new todo should
   take them; that `.planning/codebase/ARCHITECTURE.md:87` and the generated `.claude/CLAUDE.md:298` keep the old
   citation until the codebase map is refreshed); and `## Verification`.
5. Verify on the committed tree (the `eol` step needs a clean tree), per `verify-touched-modules`: the gate below, which
   runs the Prettier check of both ADRs, the `checkAdrs` report gate,
   `mise x -- ./gradlew spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain`
   (`BUILD SUCCESSFUL`; the architecture suites run because `docs/adr/` changed) and `mise x -- scripts/lint.sh` with
   every step (report a local fallback that skips a step with the notice it printed). No Kotlin or Gradle file changes,
   so Qodana does not run. Fix a failure at its cause in a new commit, with no suppression and no relaxed check; a
   `checkAdrs` line other than the two sibling gaps is a failure of this item.
6. Write the SUMMARY with `status: complete` in its front matter and the Verification list of `verify-touched-modules`
   section 7 (command, result, commit). Do not commit it: in a quick batch the orchestrator commits the SUMMARY and the
   PLAN after the merge. The untracked SUMMARY does not stop the `eol` step, which compares tracked files only.
  </action>
  <verify>
    <automated>F=docs/adr/0009-repository-layout-and-project-naming.md; N=docs/adr/0038-contracts-carry-framework-annotations-as-metadata-only.md; T=.planning/todos/completed/2026-12-14-make-adr-0009-follow-adr-0029.md; S=.planning/quick/261216-doc-make-adr-0009-follow-adr-0029-todo-planning-todos-pending-20/261216-doc-SUMMARY.md; R=build/reports/governance/adrs.txt; test ! -e .planning/todos/pending/2026-12-14-make-adr-0009-follow-adr-0029.md && test -f "$T" && grep -q -x '## Outcome' "$T" && grep -qx '  - docs/adr/0038-contracts-carry-framework-annotations-as-metadata-only.md' "$T" && awk '/^## Outcome$/{m=1} m' "$T" | grep -q 'ADR-0038' && ( for s in '## Decisions' '## Move map' '## ADR-0029 review' '## Citations of ADR-0009' '## Notes for the orchestrator' '## Verification'; do grep -q -x -F -- "$s" "$S" || { echo "SUMMARY lacks section: $s"; exit 1; }; done ) && L=$(git grep -l -e 'ADR-0009' -e '0009-repository-layout' -- . ':!docs/adr/0009-repository-layout-and-project-naming.md' ':!docs/adr/0038-contracts-carry-framework-annotations-as-metadata-only.md' ':!.planning/todos' ':!.planning/quick' ':!.planning/phases' ':!.planning/quick-batches') && M=$(git grep -l -w -e 'D-04' -e 'D-44' -- backend) && test -n "$L" && test -n "$M" && printf '%s\n' "$L" "$M" .planning/codebase/STACK.md .planning/codebase/TESTING.md docs/tooling.md .claude/skills/spike-findings-axon5-dcb-courses/references/kotlin-ids-tags-serialization.md | ( ok=0; while IFS= read -r p; do grep -q -F -- "$p" "$S" || { echo "SUMMARY misses $p"; ok=1; }; done; exit $ok ) && H=$(git log --format=%H -E --grep='^docs\(261216-doc\)') && test "$(printf '%s\n' "$H" | sed '/^$/d' | wc -l | tr -d ' ')" -ge 3 && G=$(git log --format= --name-only -E --grep='^docs\(261216-doc\)') && ! printf '%s\n' "$G" | sed '/^$/d' | sort -u | grep -v -x -E 'docs/adr/0009-repository-layout-and-project-naming\.md|docs/adr/0038-contracts-carry-framework-annotations-as-metadata-only\.md|\.planning/todos/(pending|completed)/2026-12-14-make-adr-0009-follow-adr-0029\.md|\.planning/quick/261216-doc-[^/]+/261216-doc-(PLAN|SUMMARY)\.md' && git diff --quiet 639cfc95 HEAD -- backend build-logic docs/tooling.md docs/adr/0007-kotlin-ids-tags-and-serialization.md docs/adr/0025-uuidv7-identifiers-from-one-generator.md .planning/codebase && mise x -- npx --yes "prettier@$(sed -n 's/^prettier = "\(.*\)"$/\1/p' gradle/libs.versions.toml)" --check "$F" "$N" && { rm -f "$R"; mise x -- ./gradlew checkAdrs --console=plain; test -f "$R" && ! grep -v -x -E 'docs/adr: ADR-003[67] is missing; numbering runs from 0001 without gaps' "$R"; } && mise x -- ./gradlew spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain && mise x -- scripts/lint.sh</automated>
    <!-- todo in pending/: [HEAD=present EXPECT==absent @639cfc95]; todo in completed/ with one Outcome section naming ADR-0038 and the new ADR in files: [HEAD=absent EXPECT==present @639cfc95] -->
    <!-- SUMMARY sections and every live citation of ADR-0009 (at HEAD: CLAUDE.md, STATE.md, three codebase-map files, ADR-0007, ADR-0025, AdrCheckFunctionalTest.kt), every backend file citing D-04 or D-44 (11 at HEAD) and the four further restatement files: [HEAD=absent EXPECT==present @639cfc95] -->
    <!-- item commits (Task 1, Task 2, the todo; the orchestrator commits the SUMMARY): [HEAD=0 EXPECT>=3 @639cfc95] -->
    <!-- files of item commits outside the declared set, and changes to code, build logic, docs/tooling.md, ADR-0007, ADR-0025 and the codebase map since the batch base: [HEAD=absent EXPECT==absent @639cfc95 GUARD MUTATION: any edit of these paths turns the gate red] -->
    <!-- Prettier, spotlessCheck, both architecture suites and the full lint pass at HEAD; checkAdrs may report only the sibling gaps 0036 and 0037 -->
  </verify>
  <done>The todo is in `completed/` with an Outcome note and gone from `pending/`; the SUMMARY maps every moved passage,
  lists and classifies every citation of ADR-0009 and of D-04 and D-44 and every known restatement with its owner,
  answers the ADR-0029 review question for both records, records the decisions and the notes for the orchestrator, and
  holds the Verification list; every gate passes on the committed tree.</done>
</task>

</tasks>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| decision record to binding rules | ADR-0038 becomes the owner of the framework policy of the contracts; what it says is what contributors, `ContractsArchitectureTest` reviews and later tasks follow |
| executor worktree to excluded paths | The item may not edit code, build scripts, the codebase map, skills, ADR-0007 or `docs/tooling.md`; only its two ADRs, its todo and its SUMMARY |
| documentation to the public repository | The two ADRs, the todo and the SUMMARY become public on merge |
| executor shell to the npm registry | The Prettier check downloads one package through `npx` |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-261216-doc-01 | Tampering | ADR-0038 rules | medium | mitigate | The split must not weaken the policy: Tasks 1 and 2 move the rule, the allowed configurations, the import scope, the test-scope allowance and its consequence word for word and gate each by phrase; the one reworded clause (the acceptance date) is gated absent from the rule and present under More Information; Task 1 step 1 stops the item if the code no longer matches the moved text |
| T-261216-doc-02 | Tampering | ADR-0009 layout rules | medium | mitigate | Task 1 and Task 2 guard lists fail when a layout bullet, the flat names, the D-02 or D-43 bullet, the four-modules confirmation, the tooling regrouping, the revisit criterion or the link reference leaves ADR-0009; the title is checked unchanged |
| T-261216-doc-03 | Repudiation | citations of ADR-0009 | low | mitigate | The SUMMARY lists every live citation of ADR-0009 and every backend citation of D-04 and D-44, checked by Task 3's gate, with the owner that repoints it; the notes name the ADR-0007 lines and the codebase-map line that keep the old citation, so no reader is left following ADR-0009 for the moved policy without a record |
| T-261216-doc-04 | Elevation of privilege | excluded paths | low | mitigate | `files_modified` names no governed path and no code; Task 3's scope gate fails on any file of an item commit outside the declared set and on any change to `backend`, `build-logic`, `docs/tooling.md`, ADR-0007, ADR-0025 or the codebase map since 639cfc95 |
| T-261216-doc-05 | Information disclosure | ADR-0038 and SUMMARY | low | accept | The moved text names libraries, configurations and decision IDs only, and no command output with environment values goes into the SUMMARY; gitleaks runs in the pre-commit hook and `scripts/lint.sh` |
| T-261216-doc-SC | Tampering | npx Prettier | low | mitigate | `npx` runs the exact Prettier version of the catalog (3.10.2 at HEAD), the package Spotless already installs for every build; no new dependency enters the toolchain |
</threat_model>

<verification>
- Task gates: each task's automated verify passes on its commit; Task 3's on the final commit.
- Content: ADR-0038 holds the whole framework policy of the contracts in its current form, with the acceptance date
  under More Information and no history clause in the rule; ADR-0009 holds the layout, the naming and the contracts
  split, with the execution day as `date`, one citation of ADR-0038 at the D-02 bullet and one dated update note; the
  two records cite each other by plain ID only.
- Gates on the committed tree:
  `mise x -- ./gradlew spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain`
  ends `BUILD SUCCESSFUL`; `mise x -- ./gradlew checkAdrs --console=plain` leaves in
  `build/reports/governance/adrs.txt` only the gap lines of ADR-0036 and ADR-0037 (empty once the batch merges); the
  Prettier check at the catalog version passes on both ADRs; `mise x -- scripts/lint.sh` passes with every step.
- Scope: only the declared files change; no code, build script, codebase map, skill, ADR-0007, ADR-0025 or
  `docs/tooling.md`.
- No Kotlin or Gradle file changes, so Qodana does not run.
</verification>

<success_criteria>
- A reader who asks where the framework policy of the contracts is written finds one record, ADR-0038, whose title
  says so, and ADR-0009 answers only where the code lives, how the projects are named and how the contracts are split.
- No rule of the policy or of the layout is lost or weakened in the move, and none is stated twice.
- The todo is closed with an Outcome note.
- The SUMMARY lists every place that cites ADR-0009, D-04 or D-44 for the moved policy, and every restatement of it,
  with what each needs and who owns the change, and answers the ADR-0029 review question for both records.
- Every gate passes on the committed tree; `checkAdrs` waits only for the sibling items' ADR-0036 and ADR-0037.
</success_criteria>

<output>
Create `.planning/quick/261216-doc-make-adr-0009-follow-adr-0029-todo-planning-todos-pending-20/261216-doc-SUMMARY.md`
when done
</output>
