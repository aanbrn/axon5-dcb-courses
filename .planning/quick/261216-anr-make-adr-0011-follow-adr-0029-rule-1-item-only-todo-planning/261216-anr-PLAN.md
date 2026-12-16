---
phase: quick-261216-anr
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - docs/adr/0011-local-runtime-and-doctor.md
  - docs/adr/0034-doctor-diagnoses-the-environment.md
  - .planning/todos/pending/2026-12-14-make-adr-0011-follow-adr-0029.md
  - .planning/quick/261216-anr-make-adr-0011-follow-adr-0029-rule-1-item-only-todo-planning/261216-anr-SUMMARY.md
autonomous: true

must_haves:
  truths:
    - "ADR-0034 (`docs/adr/0034-doctor-diagnoses-the-environment.md`) states the decision on how the environment is checked once, in its current form: the entry point with the shell and Gradle split, one implementation per check (D-48), diagnose only (four statuses with the fix command, a non-zero exit on a failure, nothing installed, updated, started or deleted, no secret printed), the rule for a check that reads another tool's state file as a plain rule with no amendment lead, and the `--ci` mode with its skip list; with its three options, their pros and cons, its consequences and its confirmation"
    - "ADR-0011 holds only the local runtime: no line before its More Information mentions `doctor`, and every runtime rule (the compose include structure, the generated `compose/versions.env`, the DCB context with the fixed hostname, one PostgreSQL server with a database per service, loopback-only ports, both connection scenarios) stays word for word"
    - "Each ADR names the other's ID only in its More Information, as the reason of the split, with no Markdown link between the two"
    - "Both ADRs carry the execution day as `date`; ADR-0011's update note of the execution day replaces its note of 2026-12-15, and ADR-0034's More Information keeps the reason of the state-file rule"
    - "The todo stays in `.planning/todos/pending/` with an Outcome note saying that only the `docs/tooling.md` item remains and that it cites ADR-0034"
    - "The SUMMARY lists every place outside the two ADRs and the todo that cites ADR-0011, each classified as a moved rule or fact to repoint, a runtime citation that stays, or a planning record, and answers the three review questions of ADR-0029 for both ADRs"
    - "Only the files of `files_modified` (and this plan) change: `docs/tooling.md`, `scripts/doctor.sh` and `tooling/doctor` are untouched"
    - "`checkAdrs` reports no problem except the numbering gaps ADR-0030 to ADR-0033 that the sibling items of batch 261216-ann fill; `spotlessCheck`, both architecture suites, the Prettier check and the full `scripts/lint.sh` pass on the committed tree"
  artifacts:
    - path: "docs/adr/0034-doctor-diagnoses-the-environment.md"
      provides: "The doctor decision, split out of ADR-0011, in its current form"
      contains: "pwd -P"
    - path: "docs/adr/0011-local-runtime-and-doctor.md"
      provides: "The local runtime decision only"
      contains: "AXONIQ_AXONSERVER_STANDALONE_DCB=true"
    - path: ".planning/todos/pending/2026-12-14-make-adr-0011-follow-adr-0029.md"
      provides: "The pending todo with the Outcome note of the Rule 1 item"
      contains: "## Outcome ("
    - path: ".planning/quick/261216-anr-make-adr-0011-follow-adr-0029-rule-1-item-only-todo-planning/261216-anr-SUMMARY.md"
      provides: "The citation list, the ADR-0029 answers, the notes for the orchestrator and the Verification list"
      contains: "## Citations of ADR-0011"
  key_links:
    - from: "docs/adr/0011-local-runtime-and-doctor.md"
      to: "docs/adr/0034-doctor-diagnoses-the-environment.md"
      via: "the update note under More Information names ADR-0034 as a plain ID, the reason why the environment check left this record"
    - from: "docs/adr/0034-doctor-diagnoses-the-environment.md"
      to: "docs/adr/0011-local-runtime-and-doctor.md"
      via: "the origin note under More Information names ADR-0011 as a plain ID, the record that held the decision until the split"
    - from: ".planning/todos/pending/2026-12-14-make-adr-0011-follow-adr-0029.md"
      to: "docs/adr/0034-doctor-diagnoses-the-environment.md"
      via: "the Outcome note points the remaining docs/tooling.md item at ADR-0034, the new owner of the rules that page restates"
---

<objective>
Make ADR-0011 follow rule 1 of ADR-0029 (one purpose, one reason to change). ADR-0011 holds two decisions that change
for different reasons: how the local runtime is composed (new services, new infrastructure versions) and how the
environment is checked (new environment checks). Split the second into the new record
`docs/adr/0034-doctor-diagnoses-the-environment.md`, stated once in its current form, its amendment of 2026-12-15
folded in as a plain rule; ADR-0011 keeps the compose runtime. Each record names the other's ID only as the reason of
the split. This item does the Rule 1 part of the todo
`.planning/todos/pending/2026-12-14-make-adr-0011-follow-adr-0029.md` only: `docs/tooling.md` stays untouched, and the
todo stays pending with a note that only its `docs/tooling.md` item remains, now citing ADR-0034.

Purpose: a reader who asks where the doctor rules are written gets one answer, a record whose title says so, and a
change of the runtime no longer touches the record of the environment check (or the other way round).

Output: the new ADR-0034, the trimmed ADR-0011, the todo with its Outcome note, and the SUMMARY with the list of every
place that cites ADR-0011, the ADR-0029 answers and the Verification list.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/STATE.md
@.claude/CLAUDE.md
@.planning/todos/pending/2026-12-14-make-adr-0011-follow-adr-0029.md
@docs/adr/0011-local-runtime-and-doctor.md
@docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md
@docs/templates/adr.md
@.claude/skills/writing-for-readers/SKILL.md
@.claude/skills/verify-touched-modules/SKILL.md

Facts gathered at planning time (HEAD 39501581, 2026-12-16):

- Line map of `docs/adr/0011-local-runtime-and-doctor.md` (174 lines). Context lines 9-17: the first sentence (lines
  11-12, INFRA-03 and INFRA-04) is about the runtime; the sentences from "The environment that makes this work is
  fragile" to "without reading the build." (lines 12-15) motivate the environment check; line 17 is "Two decisions
  follow: ...". Decision Drivers lines 21-26, of which line 25 ("A diagnosis must never change the machine, ...") is the
  environment check's. Considered Options lines 30-37: lines 35, 36 and 37 are the three `doctor` options. Decision
  Outcome: the chosen-option sentence (lines 41-42) names both halves; `### The runtime (D-23 to D-26, D-46)` lines
  44-66; `` ### `doctor` (D-27 to D-29, D-48) `` lines 68-83 with the bullets Entry point (70-75), One implementation per
  check (76-77), Diagnose only (78-80) and `--ci` mode (81-83); the paragraph of 2026-12-15 on a check that reads
  another tool's state file (lines 85-91). Consequences lines 95-109: line 95 joins both halves ("one command starts
  the runtime ..., and one command explains why it does not"), line 97 (a diagnosis is safe) and line 109 (`.env` and
  the token) are the check's, the others the runtime's. Confirmation lines 113-115: line 113 (`scripts/test-doctor.sh`
  and the `Doctor` job) is the check's. Pros and Cons: lines 119-142 the runtime's, lines 144-159 the three `doctor`
  sections. More Information lines 163-173: the update note of 2026-12-15 (163-164) records the doctor amendment;
  spikes 003 and 004 (165-166) are the runtime's (spike 004 is the Platform token of the compose file, ADR-0005); the
  Decisions line (167-168) mixes D-23 to D-26 and D-46 with INFRA-03 and INFRA-04 (runtime) and D-27 to D-29 and D-48
  with TOOL-03 and TOOL-04 (check); the upstream line (169-171) holds UP-0013 (runtime) and UP-0011 and UP-0012 with
  ADR-0008 (the colima and image-store checks of `doctor`); the revisit line (172-173) is the runtime's.
- `.planning/REQUIREMENTS.md`: TOOL-03 is the `doctor` command, TOOL-04 the colima setup that `doctor` checks; INFRA-03
  and INFRA-04 are the runtime. The phase 2 context names D-23 to D-26 and D-46 for the runtime and D-27 to D-29 and
  D-48 for `doctor`.
- `checkAdrs` (`build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/AdrCheck.kt`) requires the
  front matter keys `status`, `date` and `decision-makers`, the title `# ADR-NNNN: <title>` with the file's number, the
  non-empty sections Context and Problem Statement, Considered Options and Decision Outcome, and numbers from 0001
  without gaps (lines 150-163). It writes its problems to `build/reports/governance/adrs.txt` before it fails; the file
  was empty at HEAD (run on 2026-12-16, `BUILD SUCCESSFUL`). The sibling items of batch 261216-ann create ADR-0030 to
  ADR-0033 in their own worktrees, so in this worktree the report holds exactly the lines
  `docs/adr: ADR-0030 is missing; numbering runs from 0001 without gaps` to the same line for ADR-0033, and nothing
  else when this item is correct. The merged batch fills the gaps.
- `docs/adr/**` is not a governed path (`governance/governed-paths.txt` line 72); `scripts/doctor.sh` is governed. The
  batch rule: this item edits only ADR-0011, its new ADR and its own todo (plus its SUMMARY).
- Formatting: Prettier formats Markdown with `proseWrap: preserve`, so new prose is wrapped by hand at 120 columns;
  ADR-0011 already has 24 lines longer than 120, and no check limits Markdown line length
  (`.editorconfig-checker.json` disables MaxLineLength). Moved lines may keep their wrapping. Prettier at the catalog
  version passes on ADR-0011 and on the todo at HEAD. Vale lints `docs/**/*.md` with the vendored Google style and the
  project style: British spelling, no first person, no future tense, no serial comma, ISO dates, "for example" instead
  of Latin abbreviations. Lint steps read `git ls-files`, so a new file must be staged before they see it.
- `link-cycles` reads `docs/adr/`, `.planning/todos/` and `.planning/quick/` as records: a link out of them is a
  citation and is not read. This item adds no link between ADR-0011 and ADR-0034 in either direction.
- Citations of ADR-0011 at HEAD outside the planning history (`git grep -n -e 'ADR-0011' -e '0011-local-runtime'`):
  `.planning/codebase/STACK.md:224` ("`scripts/doctor.sh` plus `./gradlew doctor` ... diagnose the environment
  (ADR-0011)"), `docs/adr/0009-repository-layout-and-project-naming.md:109` and `:189` ("The project path appears in
  `settings.gradle.kts` and in ADR-0011", meaning `:doctor`, which moves to ADR-0034 with the Entry point bullet),
  `.planning/todos/pending/2026-12-14-make-docs-tooling-md-follow-adr-0029.md:49` ("restate the doctor rules of
  ADR-0011:70-83"), `.planning/todos/pending/2026-12-14-make-the-spike-findings-skill-follow-adr-0029.md:24`
  (`references/axon-server-runtime.md` lines 45-59 restate the init-container, hostname and healthcheck rules, which
  stay in ADR-0011) and `.planning/STATE.md:161` (the title of this todo). No script, Kotlin source, build script,
  workflow or skill cites ADR-0011. The rest are planning records: `.planning/phases/`, `.planning/quick/`,
  `.planning/quick-batches/` and `.planning/todos/completed/`.
- `docs/tooling.md` section Environment check (doctor) (lines 553-590) restates the doctor rules without citing an ADR,
  lists more checks than ADR-0011 (the living inventory, which the todo's Rule 2 item gives to that page), and states
  two behaviours that no ADR records: the script runs as many checks as it can instead of stopping at the first
  failure, and it calls `./gradlew doctor` last with `--continue`. This item does not edit the page.

Decisions taken at planning (Claude's discretion, each with its reason):

- New file `docs/adr/0034-doctor-diagnoses-the-environment.md`, title
  `` # ADR-0034: `doctor` diagnoses the environment without changing it `` (the second half of ADR-0011's title, so
  the decision keeps its name). ADR-0011's title becomes `# ADR-0011: The local runtime is one compose project`.
- ADR-0011 keeps its file name. Planning records cite the path, and the number is the record's identity; the title
  states its purpose (ADR-0029 rule 1 names an ADR's title). A rename changes no rule and is not needed for the goal.
- ADR-0034 front matter: `status: "accepted"`, because the decision was accepted in Phase 2 (D-27 to D-29, D-48) and
  the split changes none; `decision-makers: ["repository author"]`, as ADR-0011; no `consulted` or `informed`.
- ADR-0034 has no aggregate-comparison subsection: a tooling decision that an aggregate design would make the same way
  (template rule), so its Context has neither of the two level-3 headings.
- The check lists of the Entry point bullet and of the `--ci` mode bullet move as they stand. The todo's audit gave
  the living check inventory to `docs/tooling.md` (its Rule 2 item) and kept the record's list; adding the checks
  that only `docs/tooling.md` lists would copy that inventory into the record.
- Spike 004 and UP-0013 stay in ADR-0011 (the Platform token of the compose file and the v1 context flag are runtime
  facts); UP-0011, UP-0012 and their ADR-0008 citation move to ADR-0034.
</context>

<planner_contributions>
- API Coverage Decision Checkpoint (`workflow.api_coverage_gate: true`): `api-coverage.cjs --json` over the item
  description and this plan returned `detected: false` (exit 1, no signal). The item integrates no external API, so
  no coverage matrix is written.
- Assumption-Delta Architecture Checkpoint (`workflow.assumption_delta` unset, advisory): a quick-batch item has no
  ROADMAP phase, so `assumption-delta.cjs --json` ran over the item description and this plan. It returned
  `detected: true` on prose words only ("second" half of the record, "another" tool's state file, "also", a lint
  "fallback", the template's "optional" keys, the "chosen"-option sentence). No identity model, key or abstraction
  gains a second case: one record is split into two records of one kind. Decision recorded below.
- Schema Push Detection Gate (`workflow.schema_push_detection` unset): no schema file is in scope (the item changes two
  Markdown records, a todo and a SUMMARY; no ORM pattern of the gate matches), so no push task is injected.
- Security (`workflow.security_enforcement: true`, ASVS level 1, block on high): the `<threat_model>` block below; no
  threat is rated high, so none blocks.
</planner_contributions>

<assumption_delta_decision>
- Primary noun: the decision record (an ADR), unchanged.
- Decision: no-change. The detector fired on prose; the split gives each decision its own record under the existing
  one-record-per-decision model of `docs/adr/`, and no invariant test applies to a documentation move.
</assumption_delta_decision>

<tasks>

<task type="tracer">
  <name>Task 1: Create ADR-0034 with the diagnose-only rule, moved out of ADR-0011, end to end</name>
  <files>docs/adr/0034-doctor-diagnoses-the-environment.md, docs/adr/0011-local-runtime-and-doctor.md</files>
  <read_first>
    - docs/adr/0011-local-runtime-and-doctor.md (the whole file, once)
    - docs/templates/adr.md (the whole file, once)
    - .planning/todos/pending/2026-12-14-make-adr-0011-follow-adr-0029.md
  </read_first>
  <action>
One rule goes the whole way first: the new record with the required sections, the move out of ADR-0011, the gates.
The rule is diagnose-only together with its state-file refinement of 2026-12-15, because that refinement applies it.

0. Record the starting commit for the SUMMARY: `git rev-parse HEAD`.
1. Create `docs/adr/0034-doctor-diagnoses-the-environment.md` from `docs/templates/adr.md`, as decided at planning:
   front matter `status: "accepted"`, `date: "<execution day, YYYY-MM-DD>"`, `decision-makers: ["repository author"]`;
   delete the template comment, the optional keys and the two Context subsection headings with their placeholder; the
   title line exactly `` # ADR-0034: `doctor` diagnoses the environment without changing it ``.
2. Context and Problem Statement of ADR-0034: move ADR-0011's sentences from "The environment that makes this work is
   fragile" to "without reading the build." (lines 12-15) and give them an entry the reader knows, for example: "A
   contributor builds, tests and runs the system on their own machine, and the environment that makes this work is
   fragile: ... A contributor who sees a failure needs to learn the cause and the fix without reading the build. The
   question is how that environment is checked." Apply the check of `writing-for-readers` (section Check before
   showing a draft) to these sentences only; the moved rules keep their words. Name no other ADR here.
3. Considered Options of ADR-0034: move ADR-0011's option bullet of line 36 (the doctor that prints the fix command,
   versus a fixing mode) word for word.
4. Decision Outcome of ADR-0034: a chosen-option sentence for this option, reasoned with the words of ADR-0011 line 42
   ("tells the contributor what to run without running it"); then, as bullets directly under it, the
   **Diagnose only.** bullet of ADR-0011 lines 78-80 word for word, and right after it the paragraph of lines 85-91
   folded into one bullet with a bold label such as **A check that reads another tool's state.**: drop the paragraph's
   dated lead (who recorded it, from which retrospective) and its last sentence (that it applies diagnose-only and
   weakens no rule), and keep every rule sentence between them word for word. Then `### Consequences` with ADR-0011's
   line 97 (a diagnosis is safe to run at any time and in CI), and `### Confirmation` with ADR-0011's line 113.
5. Pros and Cons of the Options of ADR-0034: move ADR-0011's section `### Diagnose and print the fix, or fix` (lines
   151-154) word for word.
6. More Information of ADR-0034: one bullet with the reason of the state-file rule: it comes from the interim
   retrospective of phases 1-3 of 2026-12-14 and was recorded on 2026-12-15 by quick task 261215-i6k.
7. In ADR-0011 remove what moved: the sentences of step 2, the option bullet of line 36, the bullet of lines 78-80, the
   paragraph of lines 85-91, the consequence of line 97, the confirmation of line 113 and the pros-and-cons section of
   lines 151-154. Change nothing else in ADR-0011 in this task; Task 2 finishes it.
8. Stage both files (`git add`), so the lint steps, which read `git ls-files`, see the new record. Run the gates below.
   If the Prettier check fails, run `mise x -- ./gradlew spotlessApply --console=plain`, confirm with
   `git status --short` that only the two ADRs changed, and stage them again. Never run Prettier with `--write` on a
   file under `.planning/` or `.claude/`.
9. Commit both files: `docs(261216-anr): move the diagnose-only rule of doctor into ADR-0034`.
  </action>
  <!-- planner-discipline-allow: Diagnose only -->
  <verify>
    <automated>F=docs/adr/0011-local-runtime-and-doctor.md; N=docs/adr/0034-doctor-diagnoses-the-environment.md; R=build/reports/governance/adrs.txt; test -f "$N" && grep -qx '# ADR-0034: `doctor` diagnoses the environment without changing it' "$N" && tr '\n' ' ' < "$N" | tr -s ' ' | grep -q -F 'It installs, updates, starts and deletes nothing, and never prints a secret.' && tr '\n' ' ' < "$N" | tr -s ' ' | grep -q -F "runs none of the tool's commands, because a command can write that state" && grep -q -F 'pwd -P' "$N" && grep -q -F 'scripts/test-doctor.sh' "$N" && ! grep -q 'Amendment of' "$N" && ! grep -q -F 'pwd -P' "$F" && ! grep -q -F -- '--fix' "$F" && ! grep -q 'Diagnose only' "$F" && grep -q 'AXONIQ_AXONSERVER_STANDALONE_DCB=true' "$F" && mise x -- npx --yes "prettier@$(sed -n 's/^prettier = "\(.*\)"$/\1/p' gradle/libs.versions.toml)" --check "$F" "$N" && mise x -- scripts/lint.sh vale typos link-cycles latin-script && { rm -f "$R"; mise x -- ./gradlew checkAdrs --console=plain; test -f "$R" && ! grep -v -x -E 'docs/adr: ADR-003[0-3] is missing; numbering runs from 0001 without gaps' "$R"; }</automated>
    <!-- ADR-0034 file, title and moved rule phrases: [HEAD=absent EXPECT==present @39501581] -->
    <!-- dated lead in ADR-0034: [HEAD=absent EXPECT==absent @39501581 GUARD MUTATION: keeping the dated lead of the folded paragraph turns the gate red] -->
    <!-- state-file rule (pwd -P, 1 line) in ADR-0011: [HEAD=present EXPECT==absent @39501581] -->
    <!-- fixing-mode option (3 lines) in ADR-0011: [HEAD=present EXPECT==absent @39501581] -->
    <!-- diagnose-only bullet and its mention (2 lines) in ADR-0011: [HEAD=present EXPECT==absent @39501581] -->
    <!-- runtime guard in ADR-0011: [HEAD=present EXPECT==present @39501581 GUARD MUTATION: deleting the DCB context bullet turns the gate red] -->
    <!-- Prettier check, the four lint steps and an empty checkAdrs report pass at HEAD; after the edit the report may hold only the sibling gap lines 0030-0033 -->
  </verify>
  <done>ADR-0034 exists with the required sections and carries the diagnose-only rule and the state-file rule as plain
  rules with their option, consequence, confirmation and pros and cons; ADR-0011 no longer holds them; Prettier, Vale,
  typos, link-cycles and latin-script pass; `checkAdrs` reports nothing but the sibling gaps; one commit holds both
  files.</done>
</task>

<task type="auto">
  <name>Task 2: Move the rest of the environment check and leave ADR-0011 with the runtime only</name>
  <files>docs/adr/0034-doctor-diagnoses-the-environment.md, docs/adr/0011-local-runtime-and-doctor.md</files>
  <read_first>
    - docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md lines 80-87 (the four rules)
  </read_first>
  <action>
Line numbers below are those of HEAD 39501581; Task 1 shifted them, so find each passage by its words.

1. Move from ADR-0011 to ADR-0034, word for word:
   a. the Decision Drivers bullet of line 25, into a new section Decision Drivers of ADR-0034 (between Context and
      Considered Options);
   b. the option bullets of lines 35 and 37, into Considered Options of ADR-0034, in the order 35, 36 (already there),
      37;
   c. the bullets Entry point (lines 70-75) and One implementation per check (76-77) before the diagnose-only bullet,
      and the `--ci` mode bullet (81-83) after the state-file bullet, so ADR-0034 reads in ADR-0011's order with the
      state-file rule directly after the rule it applies. The check lists in Entry point and in the `--ci` mode stay
      as they are (decision at planning: `docs/tooling.md` owns the living inventory);
   d. the consequence of line 109 (`doctor` reads `.env` for the token), as the Bad bullet after the Good ones;
   e. the pros-and-cons sections of lines 144-149 and 156-159, in ADR-0034 in the order of its options;
   f. from More Information: D-27 to D-29 and D-48, TOOL-03 and TOOL-04 into a Decisions bullet of ADR-0034, and the
      upstream links to UP-0011 and UP-0012 with "(the colima and image-store checks of `doctor`, ADR-0008)" into an
      upstream bullet of ADR-0034.
2. Split ADR-0011's consequence of line 95: ADR-0011 keeps "Good, because one command starts the runtime from a fresh
   clone."; ADR-0034 gets its second half as its first Good bullet, worded for the reader of the new record, for
   example "Good, because one command explains why the environment does not work and what fixes it."
3. Rewrite the chosen-option sentence of ADR-0034 to name its three chosen options (a diagnose-only `doctor`, a shell
   bootstrap plus a Gradle task, run in CI as well), with the reason of ADR-0011 line 42 and, from the moved pros and
   cons, that it runs when Java or mise is missing. ADR-0011's chosen-option sentence keeps only its half:
   "an included compose project with a self-creating DCB context", because it needs no helper container and keeps one
   source for every version.
4. Finish ADR-0011: title exactly `# ADR-0011: The local runtime is one compose project`; front matter `date` the
   execution day; replace the sentence "Two decisions follow: ..." by one sentence that names this record's question,
   how the runtime is composed, with no mention of the environment check; remove the now-empty level-3 section of the
   environment check with its heading; reduce the Decisions bullet of More Information to D-23 to D-26 and D-46 with
   INFRA-03 and INFRA-04, and the upstream bullet to UP-0013; keep the spikes bullet, the loopback threat-model
   sentence and the revisit bullet as they are. Replace the first More Information bullet (lines 163-164, the update
   note that described the moved refinement) by the update note of the execution day, for example: "Updated on
   <day> (quick task 261216-anr): how the environment is checked, the `doctor` decision with its refinement of
   2026-12-15, moved to ADR-0034, because it changes for other reasons than the runtime (ADR-0029, rule 1). No
   decision changed." That bullet is the only place ADR-0011 names ADR-0034: plain ID, no Markdown link.
5. Finish ADR-0034: More Information opens with an origin bullet, for example: "Until <day> this decision was the
   second half of ADR-0011, which keeps the local runtime. Quick task 261216-anr moved it here because it changes for
   other reasons (ADR-0029, rule 1); the rules are stated in their current form and no decision changed." That bullet
   is the only place ADR-0034 names ADR-0011: plain ID, no Markdown link. Order of More Information: origin, the reason
   of the state-file rule (Task 1), Decisions, upstream records. Add no revisit criterion; the moved text has none.
6. Read ADR-0034 once as its reader would (a contributor who meets `doctor` for the first time) and apply the check of
   `writing-for-readers` to the sentences this plan wrote (Context, chosen option, the split consequence, the two
   notes); the moved rules keep their words. A section of more than about seven points at one level is regrouped,
   never shortened.
7. Stage both files and run the gates below (Prettier failure: `spotlessApply` as in Task 1). Commit:
   `docs(261216-anr): split the doctor decision out of ADR-0011 into ADR-0034`.
  </action>
  <!-- planner-discipline-allow: doctor -->
  <!-- planner-discipline-allow: ADR-0034 -->
  <!-- planner-discipline-allow: ADR-0011 -->
  <verify>
    <automated>F=docs/adr/0011-local-runtime-and-doctor.md; N=docs/adr/0034-doctor-diagnoses-the-environment.md; R=build/reports/governance/adrs.txt; D=$(date +%F); grep -qx '# ADR-0011: The local runtime is one compose project' "$F" && grep -qx "date: \"$D\"" "$F" && grep -qx "date: \"$D\"" "$N" && ! awk '/^## More Information/{exit} 1' "$F" | grep -q -i 'doctor' && ! awk '/^## More Information/{exit} 1' "$F" | grep -q 'ADR-0034' && awk '/^## More Information/{m=1} m' "$F" | grep -q 'ADR-0034' && ! grep -q -E 'D-(27|29|48)|TOOL-0[34]|UP-001[12]' "$F" && ! grep -q -F '](0034-' "$F" && ( for p in 'AXONIQ_AXONSERVER_STANDALONE_DCB=true' 'hostname: axonserver' 'generateComposeVersions' 'checkComposeVersions' 'D-23 to D-26, D-46' 'INFRA-03' 'INFRA-04' 'UP-0013' 'T-02-24 to T-02-27' 'spikes/003-axon-server-compose-dcb-hostname' 'spikes/004-axon-server-licence-restart-token' 'docker compose config --quiet' 'pre-vote loop' 'Every published port binds to `127.0.0.1`'; do tr '\n' ' ' < "$F" | tr -s ' ' | grep -q -F -- "$p" || { echo "ADR-0011 lost: $p"; exit 1; }; done ) && ! awk '/^## More Information/{exit} 1' "$N" | grep -q 'ADR-0011' && awk '/^## More Information/{m=1} m' "$N" | grep -q 'ADR-0011' && ! grep -q -F '](0011-' "$N" && ( for p in 'D-27 to D-29' 'D-48' 'TOOL-03' 'TOOL-04' 'UP-0011' 'UP-0012' 'ADR-0008' '`:doctor`' 'One implementation per check' 'runs the checks that must work before Gradle can start or that Gradle does not own' 'The shell delegates the checks Gradle already owns instead of repeating them.' '(GSD, its defaults, MCP, the Platform token, colima and the Claude Code release) are reported as `skip`.' 'reads `.env` for the token' '## Decision Drivers' '## Pros and Cons of the Options' '### A shell bootstrap plus a Gradle task' '### Diagnose and print the fix, or fix'; do tr '\n' ' ' < "$N" | tr -s ' ' | grep -q -F -- "$p" || { echo "ADR-0034 lacks: $p"; exit 1; }; done ) && mise x -- npx --yes "prettier@$(sed -n 's/^prettier = "\(.*\)"$/\1/p' gradle/libs.versions.toml)" --check "$F" "$N" && mise x -- scripts/lint.sh vale typos link-cycles latin-script && { rm -f "$R"; mise x -- ./gradlew checkAdrs --console=plain; test -f "$R" && ! grep -v -x -E 'docs/adr: ADR-003[0-3] is missing; numbering runs from 0001 without gaps' "$R"; }</automated>
    <!-- new ADR-0011 title and both dates: [HEAD=absent EXPECT==present @39501581] -->
    <!-- lines naming doctor before More Information of ADR-0011: [HEAD=15 EXPECT==0 @39501581] -->
    <!-- ADR-0034 named in ADR-0011, only under More Information: [HEAD=0 EXPECT>=1 @39501581] -->
    <!-- check IDs D-27/D-29/D-48, TOOL-03/04, UP-0011/12 in ADR-0011: [HEAD=present EXPECT==absent @39501581] -->
    <!-- links between the two records: [HEAD=absent EXPECT==absent @39501581 GUARD MUTATION: adding a Markdown link from either record to the other turns the gate red] -->
    <!-- runtime phrases of ADR-0011: [HEAD=present EXPECT==present @39501581 GUARD MUTATION: deleting any runtime bullet, the token concern, a spike or the threat-model sentence turns the gate red] -->
    <!-- ADR-0011 named in ADR-0034, only under More Information: [HEAD=absent EXPECT==present @39501581] -->
    <!-- moved IDs, rules, skip list and sections in ADR-0034: [HEAD=absent EXPECT==present @39501581] -->
  </verify>
  <done>ADR-0034 holds the whole environment-check decision in its current form; ADR-0011 holds the runtime only, with
  its new title, date and update note; each names the other only in More Information, without a link; Prettier, the
  four lint steps and `checkAdrs` (sibling gaps only) pass; one commit holds both files.</done>
</task>

<task type="auto">
  <name>Task 3: Leave the todo pending with its remaining item, list the citations of ADR-0011 and verify everything</name>
  <files>.planning/todos/pending/2026-12-14-make-adr-0011-follow-adr-0029.md, .planning/quick/261216-anr-make-adr-0011-follow-adr-0029-rule-1-item-only-todo-planning/261216-anr-SUMMARY.md</files>
  <read_first>
    - docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md lines 165-179 (the review question)
    - docs/tooling.md lines 553-590 (read only, to word the remaining item)
  </read_first>
  <action>
1. Todo `.planning/todos/pending/2026-12-14-make-adr-0011-follow-adr-0029.md` stays in `pending/`, title unchanged:
   a. add `docs/adr/0034-doctor-diagnoses-the-environment.md` and `docs/tooling.md` to its front matter `files:` list;
   b. append a section `## Outcome (<execution day>, Rule 1 item)` after Solution, in the style of the other Outcome
      notes of the todos: quick task 261216-anr moved how the environment is checked, with its refinement of
      2026-12-15, into ADR-0034 and left the local runtime in ADR-0011, each naming the other only as the reason; only
      the Rule 2 item on `docs/tooling.md` remains, and it now cites ADR-0034, not ADR-0011, as the owner of the doctor
      rules (the line numbers 70-83 of its Problem text refer to the rules that moved). Add one sentence that the
      section Environment check (doctor) also states two behaviours no ADR records, that the script runs as many checks
      as it can and calls `./gradlew doctor` last with `--continue`, so the remaining item decides whether they are
      usage that stays on the page or a rule that belongs to ADR-0034. The todo stays pending until then.
   c. Change no other line. Check it with Prettier, never with `--write`. Commit:
      `docs(261216-anr): note the remaining tooling item of the ADR-0011 todo`.
2. Citations: run
   `git grep -n -e 'ADR-0011' -e '0011-local-runtime' -- . ':!docs/adr/0011-local-runtime-and-doctor.md' ':!docs/adr/0034-doctor-diagnoses-the-environment.md' ':!.planning/todos/pending/2026-12-14-make-adr-0011-follow-adr-0029.md' ':!.planning/quick/261216-anr-*'`
   and read each hit outside `.planning/phases/`, `.planning/quick/`, `.planning/quick-batches/` and
   `.planning/todos/completed/` in its context. In the SUMMARY section `## Citations of ADR-0011`, give a table with
   file and line, what it cites, and one of three verdicts: (a) a moved rule or fact, to repoint to ADR-0034 by its
   owner, naming that owner (expected: `.planning/codebase/STACK.md:224`, regenerated by `/gsd-map-codebase` and
   covered by the codebase-map todo; `docs/adr/0009-repository-layout-and-project-naming.md:109` and `:189`, where
   the `:doctor` project path now appears in ADR-0034, a record that only an amendment the author decides changes;
   `.planning/todos/pending/2026-12-14-make-docs-tooling-md-follow-adr-0029.md:49`); (b) a runtime citation that stays
   (expected: the spike-findings todo line 24) or no rule at all (`.planning/STATE.md:161`, the todo's title); (c) the
   planning records, counted per directory and left as they are, because a record cites the reason of its date
   (ADR-0029 rule 4). Say also that no script, Kotlin source, build script, workflow or skill cites ADR-0011, and that
   `docs/tooling.md` restates the moved rules without citing any ADR (the remaining todo item). If the grep finds a hit
   that the planning facts do not list, classify it the same way. Edit none of these files.
3. Answer the three review questions of ADR-0029 (Confirmation) with yes or no for ADR-0011 and for ADR-0034 in the
   SUMMARY. A "no" that this plan caused (a copy, a link between the two records, a rule stated twice) is fixed in a new
   commit before the SUMMARY. A "no" that predates it is reported with the todo that owns it, unfixed: the copy of the
   doctor rules in `docs/tooling.md` (the remaining item of this todo and line 49 of the docs/tooling.md todo), the
   runtime rules restated by the spike-findings skill (its todo). A "no" is a finding, never a verdict on clarity.
4. In the SUMMARY also record: the starting commit of Task 1; the planning decisions applied (file name of ADR-0011
   kept, status accepted, check lists kept as they stand, spike 004 and UP-0013 stay); and the note for the
   orchestrator that `checkAdrs` in this worktree reports exactly the gaps ADR-0030 to ADR-0033 of the sibling items,
   so the merged batch must run `mise x -- ./gradlew checkAdrs --console=plain` with an empty
   `build/reports/governance/adrs.txt`.
5. Verify on the committed tree (the `eol` step needs a clean tree), per `verify-touched-modules`:
   `mise x -- ./gradlew spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain`
   (`BUILD SUCCESSFUL`; the architecture suites run because `docs/adr/` changed), the `checkAdrs` report gate of the
   verify below, the Prettier check of the two ADRs and the todo, the scope gate below, and `mise x -- scripts/lint.sh`
   with every step (report a local fallback that skips a step with the notice it printed). No Kotlin or Gradle file
   changes, so Qodana does not run. Fix a failure at its cause in a new commit, with no suppression and no relaxed
   check; a `checkAdrs` line other than the four sibling gaps is a failure of this item.
6. Write the SUMMARY with `status: complete` in its front matter and the Verification list of `verify-touched-modules`
   section 7 (command, result, commit). Do not commit it: in a quick batch the orchestrator commits the SUMMARY and
   the PLAN after the merge. The untracked SUMMARY does not stop the `eol` step, which compares tracked files only.
  </action>
  <verify>
    <automated>F=docs/adr/0011-local-runtime-and-doctor.md; N=docs/adr/0034-doctor-diagnoses-the-environment.md; T=.planning/todos/pending/2026-12-14-make-adr-0011-follow-adr-0029.md; S=.planning/quick/261216-anr-make-adr-0011-follow-adr-0029-rule-1-item-only-todo-planning/261216-anr-SUMMARY.md; R=build/reports/governance/adrs.txt; test -f "$T" && test ! -e .planning/todos/completed/2026-12-14-make-adr-0011-follow-adr-0029.md && grep -q '^## Outcome (' "$T" && grep -qx '  - docs/adr/0034-doctor-diagnoses-the-environment.md' "$T" && awk '/^## Outcome \(/{m=1} m' "$T" | grep -q 'ADR-0034' && awk '/^## Outcome \(/{m=1} m' "$T" | grep -q 'docs/tooling.md' && grep -q '^## Citations of ADR-0011' "$S" && L=$(git grep -l -e 'ADR-0011' -e '0011-local-runtime' -- . ':!docs/adr/0011-local-runtime-and-doctor.md' ':!docs/adr/0034-doctor-diagnoses-the-environment.md' ':!.planning/todos/pending/2026-12-14-make-adr-0011-follow-adr-0029.md' ':!.planning/quick' ':!.planning/phases' ':!.planning/quick-batches' ':!.planning/todos/completed') && test -n "$L" && printf '%s\n' "$L" | ( ok=0; while IFS= read -r p; do grep -q -F -- "$p" "$S" || { echo "SUMMARY misses $p"; ok=1; }; done; exit $ok ) && G=$(git log --format= --name-only -E --grep='^docs\(261216-anr\)') && H=$(git log --format=%H -E --grep='^docs\(261216-anr\)') && test "$(printf '%s\n' "$H" | sed '/^$/d' | wc -l | tr -d ' ')" -ge 3 && ! printf '%s\n' "$G" | sed '/^$/d' | sort -u | grep -v -x -E 'docs/adr/0011-local-runtime-and-doctor\.md|docs/adr/0034-doctor-diagnoses-the-environment\.md|\.planning/todos/pending/2026-12-14-make-adr-0011-follow-adr-0029\.md|\.planning/quick/261216-anr-[^/]+/261216-anr-(PLAN|SUMMARY)\.md' && git diff --quiet 39501581 HEAD -- docs/tooling.md scripts/doctor.sh tooling/doctor && mise x -- npx --yes "prettier@$(sed -n 's/^prettier = "\(.*\)"$/\1/p' gradle/libs.versions.toml)" --check "$F" "$N" "$T" && { rm -f "$R"; mise x -- ./gradlew checkAdrs --console=plain; test -f "$R" && ! grep -v -x -E 'docs/adr: ADR-003[0-3] is missing; numbering runs from 0001 without gaps' "$R"; } && mise x -- ./gradlew spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain && mise x -- scripts/lint.sh</automated>
    <!-- todo file in pending/: [HEAD=present EXPECT==present @39501581 GUARD MUTATION: moving the todo to completed/ turns the gate red] -->
    <!-- Outcome note naming ADR-0034 and docs/tooling.md in the todo: [HEAD=absent EXPECT==present @39501581] -->
    <!-- SUMMARY listing every live citation of ADR-0011 (at HEAD: STATE.md, STACK.md, ADR-0009 and two pending todos): [HEAD=absent EXPECT==present @39501581] -->
    <!-- item commits (Task 1, Task 2, the todo; the orchestrator commits the SUMMARY): [HEAD=0 EXPECT>=3 @39501581] -->
    <!-- changes to docs/tooling.md, scripts/doctor.sh and tooling/doctor since the batch base: [HEAD=absent EXPECT==absent @39501581 GUARD MUTATION: any edit of these paths turns the gate red] -->
    <!-- Prettier, spotlessCheck, both architecture suites and the full lint pass at HEAD; checkAdrs may report only the sibling gaps 0030-0033 -->
  </verify>
  <done>The todo is pending with an Outcome note that leaves only the `docs/tooling.md` item, pointed at ADR-0034; the
  SUMMARY lists and classifies every citation of ADR-0011, answers the ADR-0029 review question for both records,
  records the decisions and the `checkAdrs` note for the orchestrator, and holds the Verification list; every gate
  passes on the committed tree.</done>
</task>

</tasks>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| decision record to binding rules | ADR-0034 becomes the owner of the doctor rules; what it says is what contributors and later tasks follow |
| executor worktree to governed paths | `scripts/doctor.sh` is governed; the batch rule keeps `docs/tooling.md` and the doctor sources out of this item |
| documentation to the public repository | The two ADRs, the todo and the SUMMARY become public on merge |
| executor shell to the npm registry | The Prettier check downloads one package through `npx` |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-261216-anr-01 | Tampering | ADR-0034 rules | medium | mitigate | The split must not weaken a rule: Tasks 1 and 2 move every rule word for word and gate each by phrase (no install, update, start or delete; no secret printed; one implementation per check; the state-file rule; the `--ci` skip list), and the dated lead and closing sentence are the only words of the refinement that go |
| T-261216-anr-02 | Tampering | ADR-0011 runtime rules | medium | mitigate | Task 2's guard list fails when any runtime bullet, the token concern, a spike, the upstream record or the loopback threat-model sentence leaves ADR-0011 |
| T-261216-anr-03 | Repudiation | citations of ADR-0011 | low | mitigate | The SUMMARY lists every live citation found by `git grep`, checked by Task 3's gate, with the owner that repoints it, and the todo's Outcome note points the remaining item at ADR-0034, so no reader is left following ADR-0011 for a moved rule without a record |
| T-261216-anr-04 | Elevation of privilege | governed and excluded paths | low | mitigate | `files_modified` names no governed path; Task 3's scope gate fails on any file outside the item's four files and its plan, and on any change to `docs/tooling.md`, `scripts/doctor.sh` or `tooling/doctor` |
| T-261216-anr-05 | Information disclosure | ADR-0034 and SUMMARY | low | mitigate | The moved text names the Platform token and `.env` only as names, never a value; no command output with environment values goes into the SUMMARY; gitleaks runs in the pre-commit hook and `scripts/lint.sh` |
| T-261216-anr-SC | Tampering | npx Prettier | low | mitigate | `npx` runs the exact Prettier version of the catalog, the package Spotless already installs for every build; no new dependency enters the toolchain |
</threat_model>

<verification>
- Task gates: each task's automated verify passes on its commit; Task 3's on the final commit.
- Content: ADR-0034 holds the whole environment-check decision with the folded state-file rule and no amendment lead;
  ADR-0011 holds the runtime only, with its new title, the execution day as `date` and one update note; each names the
  other only under More Information, without a Markdown link.
- Gates on the committed tree:
  `mise x -- ./gradlew spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain`
  ends `BUILD SUCCESSFUL`; `mise x -- ./gradlew checkAdrs --console=plain` leaves in
  `build/reports/governance/adrs.txt` only the gap lines of ADR-0030 to ADR-0033 (empty once the batch merges); the
  Prettier check at the catalog version passes on both ADRs and the todo; `mise x -- scripts/lint.sh` passes with
  every step.
- Scope: only the item's four files and its plan change; `docs/tooling.md`, `scripts/doctor.sh` and `tooling/doctor`
  are unchanged.
- No Kotlin or Gradle file changes, so Qodana does not run.
</verification>

<success_criteria>
- A reader who asks where the doctor rules are written finds one record, ADR-0034, whose title says so, and ADR-0011
  answers only how the local runtime is composed.
- No doctor or runtime rule is lost or weakened in the move, and none is stated twice.
- The todo is pending with only its `docs/tooling.md` item left, pointed at ADR-0034.
- The SUMMARY lists every place that cites ADR-0011, with what each needs and who owns the change, and answers the
  ADR-0029 review question for both records.
- Every gate passes on the committed tree; `checkAdrs` waits only for the sibling items' ADR-0030 to ADR-0033.
</success_criteria>

<output>
Create `.planning/quick/261216-anr-make-adr-0011-follow-adr-0029-rule-1-item-only-todo-planning/261216-anr-SUMMARY.md`
when done
</output>
