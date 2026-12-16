---
phase: quick-261216-ans
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md
  - docs/adr/0018-qodana-profile-and-axon-framework-plugin.md
  - .planning/todos/completed/2026-12-14-make-adr-0018-follow-adr-0029.md
files_deleted:
  - .planning/todos/pending/2026-12-14-make-adr-0018-follow-adr-0029.md
autonomous: true
requirements: [DOC-03]

must_haves:
  truths:
    - "`docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md` follows `docs/templates/adr.md` and states the four detekt decisions once, in their current form: the active rules of detekt 2.0.0-alpha.7 (142 active rules, CD-1 to CD-4, three rules left inactive with their reasons), the four rules that repeat compiler warnings with build-logic compiling with warnings as errors and one merged probe matrix, the overlap with Qodana with one merged corpus (51 duplicate rules, 11 partial or disjoint, 80 detekt-only grouped by the alpha.7 rule sets, and the Qodana-only inspections), and the stale-suppression gate"
    - "`docs/adr/0018-qodana-profile-and-axon-framework-plugin.md` keeps lines 1-230 of commit 39501581 word for word, the Gradle version freshness and pinned Claude Code settings schema sections word for word, and the pinned `qodana.yaml` exclude list with a date lead and its Qodana-only confirmation; it holds none of the moved detekt passages and cites ADR-0035 in one new More Information bullet; its date is 2026-12-16"
    - "No other file changes: no code, no `config/detekt/**`, no `docs/tooling.md`, no other ADR, no `.planning/STATE.md`"
    - "In the isolated worktree `checkAdrs` reports exactly the five missing numbers ADR-0030 to ADR-0034, which the sibling items of the batch add, and nothing else; `spotlessCheck`, both architecture suites and the full `scripts/lint.sh` pass on the committed tree"
    - "The todo sits under `.planning/todos/completed/` with an Outcome note, and the pending copy is gone from the tree"
    - "The SUMMARY gives the verdict on where the overlap corpus belongs with its reasons, maps every moved passage to its new place, lists the history left out, lists every place that cites ADR-0018 for a moved rule (flagging the three section anchors of `docs/tooling.md` that no longer resolve), and records the ADR-0029 answers for both ADRs"
  artifacts:
    - path: "docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md"
      provides: "The detekt decisions: active rules, rules that repeat compiler warnings, overlap with Qodana with its corpus, stale suppressions"
      contains: "# ADR-0035: The detekt rule set and the stale-suppression gate"
    - path: "docs/adr/0018-qodana-profile-and-axon-framework-plugin.md"
      provides: "The Qodana decisions only: profile, Spring entry points, Axon Framework plugin, exclude-list pin, Gradle version freshness, pinned settings schema"
      contains: "0035-detekt-rule-set-and-stale-suppression-gate.md"
    - path: ".planning/todos/completed/2026-12-14-make-adr-0018-follow-adr-0029.md"
      provides: "The closed todo with its Outcome note"
      contains: "## Outcome"
  key_links:
    - from: "docs/adr/0018-qodana-profile-and-axon-framework-plugin.md"
      to: "docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md"
      via: "the new More Information bullet; a record cites a record, which ADR-0029 rule 4 counts as a reason, not a dependency"
    - from: "docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md"
      to: "docs/upstream/0016-detekt-compiler-plugins.md"
      via: "the build-logic limits of detekt (UP-0016, and UP-0017 in docs/upstream/0017-detekt-precompiled-script-plugins.md)"
    - from: "docs/tooling.md"
      to: "docs/adr/0018-qodana-profile-and-axon-framework-plugin.md"
      via: "three section anchors (duplicates table, detekt 2.0.0-alpha.7, compiler warnings in build-logic) that stop resolving; out of scope here, listed in the SUMMARY for the repoint task"
---

<objective>
Do the todo `.planning/todos/pending/2026-12-14-make-adr-0018-follow-adr-0029.md` (read it in full) as the quick
item scopes it: move the detekt decisions out of ADR-0018 into the new ADR
`docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md` (the only number this item may use), stated once in their
current form and shaped by `docs/templates/adr.md`; ADR-0018 keeps the Qodana profile, the Spring entry points, the Axon
Framework plugin and the Qodana-inspection amendments, and cites ADR-0035. Then apply the review question of ADR-0029 to
both ADRs and close the todo with an Outcome note.

Purpose: rule 1 of ADR-0029 (one purpose and one reason to change per artifact). The detekt passages change when
detekt changes, not when Qodana changes, and they grew ADR-0018 to 765 lines.

Output: one new ADR, one trimmed ADR, the todo moved to `completed/` with an Outcome note, and a SUMMARY that carries
the overlap-corpus verdict, the passage map, the history left out, the citation inventory and the ADR-0029 answers.
No code, no `config/detekt/**` and no other document changes; places that cite ADR-0018 for a moved rule are listed,
not edited.
</objective>

<planning_decisions>
Decisions taken at planning time (report them at the final approval; do not reopen them during execution):

- File and title. `docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md` with the title line
  `# ADR-0035: The detekt rule set and the stale-suppression gate`. Its purpose in one sentence: which detekt rules run
  and how a detekt suppression is kept honest; it changes when detekt, its configuration or a compilation it relies on
  changes.
- The overlap corpus goes to ADR-0035, with its policy, the two-id suppression rule, the contradiction check, the
  tables and the Qodana-only paragraph. Reasons, for the SUMMARY: every table row is keyed by an active detekt rule and
  the totals equal the active detekt rule count (142); the corpus grew by 17 probes because of the detekt upgrade and is
  re-run first on a detekt version change; the policy decides detekt's configuration (no rule switched off for overlap,
  a narrow `ignoreAnnotated` for a framework-invoked member) and which tool's id a suppression uses. Left in ADR-0018,
  every detekt release would change the Qodana ADR again, the failure rule 1 removes. The Qodana side keeps its own
  rule in ADR-0018: the pinned exclude list, which holds paths whose findings are expected and no check that another
  tool owns. A change of the Qodana image also re-runs the corpus; ADR-0018 points there in its new bullet.
- The pinned `qodana.yaml` exclude list (lines 299-305 at 39501581) stays in ADR-0018: it is Qodana configuration
  pinned by `checkQodanaProfile`, as the todo's full-read audit says. It loses the overlap paragraph that dated it, so it
  gets the lead "Amendment of 2026-11-28 (author decision): " and its confirmation keeps only the Qodana half.
- The Gradle version freshness and the pinned Claude Code settings schema sections stay word for word, as the item
  says (both are Qodana inspections: `LatestMinorVersion` and `JsonSchemaCompliance`). The todo's full-read audit
  suggested separate ADRs for the settings schema and for the build-logic compiler flag; the item scopes them otherwise,
  and the Outcome note says so with the reason.
- Build-logic compiling with warnings as errors moves with the four compiler-duplicate rules, as the item says: the
  only consequence ADR-0018 recorded for the flag is the verdict on those detekt rules. The general rule that every
  compilation treats warnings as errors stays with INFRA-12 and the conventions.
- Current form means: the amendments merge into one statement per decision; the tables merge (32 + 9 duplicate rows for
  51 rules, 10 partial rows for 11 rules, one detekt-only table for 80 rules grouped by the rule sets of detekt
  2.0.0-alpha.7); evidence keeps its date and the versions it was measured on; no probe is re-run and no claim of a new
  measurement is made. Upgrade narrative and amendment-relative wording leave the text (the SUMMARY lists them).
- Structure of ADR-0035, fixed so the gates can check it: the six level-2 sections of ADR-0029 in its order (Context and
  Problem Statement, Decision Drivers, Considered Options, Decision Outcome, Pros and Cons of the Options, More
  Information). Decision Outcome holds, in this order, the level-3 sections Active rules, Rules that repeat compiler
  warnings, Overlap with Qodana, Stale suppressions, Consequences and Confirmation. More Information holds the level-3
  corpus sections Duplicates: the same defect in both tools (51 rules), Partial or disjoint overlaps (11 rules), Rules
  that only detekt has (80 rules) and Qodana-only inspections, and the executor may add one level-3 section for the
  corpus notes. No aggregates subsection: it is a tooling decision, as the template says.
- ADR-0018 gets no stub headings for the moved sections. The anchors that `docs/tooling.md` links to stop resolving;
  the item forbids editing other documents, so the SUMMARY flags them for the repoint task.
- ADR numbering. The batch pre-assigned 0030 to 0035, so in this item's isolated worktree `checkAdrs` fails with exactly
  the five gaps 0030 to 0034 and nothing else. It passes once the whole batch has merged.
- The todo is closed with `gsd_run query todo complete` and committed with plain git, because a scoped GSD commit drops
  the staged removal of the pending file (UP-0033). The orchestrator updates `.planning/STATE.md`.
</planning_decisions>

<checkpoint_detectors>
Planner contributions of plan:pre, run at planning time:

- API coverage (`workflow.api_coverage_gate` on): the detector over this plan body returned `detected: false` with no
  signals, so no coverage matrix.
- Assumption delta: `gsd_run query assumption-delta scan 261216-ans --json` returned `skipped: phase_unresolved`,
  because a quick item has no ROADMAP phase section; the checkpoint does not fire.
- Schema push detection (`workflow.schema_push_detection` not set): no ORM schema file is in scope (two ADRs and one
  todo, all Markdown), so no push task.
- Security (`security_asvs_level` 1, `security_block_on` high): the threat model below; no threat reaches high.
</checkpoint_detectors>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.claude/CLAUDE.md
@.planning/todos/pending/2026-12-14-make-adr-0018-follow-adr-0029.md
@docs/adr/0018-qodana-profile-and-axon-framework-plugin.md
@docs/templates/adr.md
@.claude/skills/writing-for-readers/SKILL.md
@.claude/skills/verify-touched-modules/SKILL.md

Line numbers below are those of commit 39501581 (the batch base). Re-locate every passage with grep before cutting,
and cut from the bottom of the file upwards so earlier numbers stay valid.

Map of ADR-0018 at 39501581 (blank separator lines at 231, 248, 279, 298, 306, 311, 391, 482 and 615):

- 1-230: Qodana decision and the first two More Information bullets. Stays word for word.
- 232-247: amendment on the stale detekt suppression gate. Moves (Task 1).
- 249-278: amendment on the detekt and Qodana overlap: policy, suppression ids, contradiction check. Moves (Task 2).
- 280-297: the compiler-duplicate probe paragraph with its first matrix. Moves (Task 1).
- 299-305: the pinned `qodana.yaml` exclude list. Stays, with a date lead (Task 2).
- 307-310: confirmation of the overlap amendment. Its Qodana half stays (Task 2).
- 312-390: the four corpus sections (duplicates, partial, detekt-only, Qodana-only). Move (Task 2).
- 392-481: the section on compiler warnings in build-logic. Moves (Task 1).
- 483-542: Gradle version freshness. Stays word for word.
- 544-614: pinned Claude Code settings schema. Stays word for word.
- 616-765: the section on the detekt 2.0.0-alpha.7 upgrade, to the end of the file. Moves (Task 2).

Other sources to read (only these ranges):

- `docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md` lines 80-99 (the four rules, link direction)
  and 165-179 (Confirmation, the review question).
- `docs/adr/0026-one-narrow-decision-model-per-slice.md`: its title only (cited for `OneTopLevelClassOrObjectPerFile`).
- The detekt 2.0.0-alpha.7 default configuration, for the rule set of each detekt-only rule: the entry
  `default-detekt-config.yml` of the `detekt-core` 2.0.0-alpha.7 jar in the Gradle cache
  (`~/.gradle/caches/modules-2/files-2.1/dev.detekt/detekt-core/2.0.0-alpha.7/`), read with `unzip -p`.
</context>

<tasks>

<task type="tracer">
  <name>Task 1: Create ADR-0035 with the stale-suppression gate and the compiler-duplicate rules, and cite it from ADR-0018</name>
  <files>docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md, docs/adr/0018-qodana-profile-and-axon-framework-plugin.md</files>
  <precondition>`git diff --quiet 39501581 -- docs/adr/0018-qodana-profile-and-axon-framework-plugin.md` exits 0 and `docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md` does not exist, so the line map of the context holds.</precondition>
  <read_first>
    - docs/adr/0018-qodana-profile-and-axon-framework-plugin.md (the whole file, once)
    - docs/templates/adr.md (the whole file)
    - .claude/skills/writing-for-readers/SKILL.md (Before drafting, The pattern, Check before showing a draft)
    - docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md lines 80-99
  </read_first>
  <action>
One decision pair goes the whole way: the new ADR with its full frame, two of its four parts, the cuts in ADR-0018, the
citation, and the gates.

1. Before the first sentence, write for yourself the reader line of `writing-for-readers` (a developer of this build,
   or a reader of the reference project, who wants to know why detekt runs the rules it runs and why a stale
   suppression fails the build) and sketch the detail tree of the whole ADR: the four parts at the top level, in the
   order Active rules, Rules that repeat compiler warnings, Overlap with Qodana, Stale suppressions.
2. Create `docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md` with the Write tool, following
   `docs/templates/adr.md` and deleting its comment:
   - Front matter: status "accepted", date "2026-12-16", decision-makers
     ["repository author (amendments of ADR-0018 of 2026-11-28 and 2026-12-07)"]. No consulted or informed keys.
   - Title line exactly `# ADR-0035: The detekt rule set and the stale-suppression gate`.
   - Context and Problem Statement, with no level-3 subsection: enter through what every build does today (detekt runs
     type-resolved on every Kotlin compilation with the shared `config/detekt/detekt.yml`, no baseline, and a
     suppression only while it is needed, D-27; every module and build-logic compile with warnings as errors; Qodana
     runs the IDE inspections as a second gate, ADR-0018). Then the four questions this leaves: which rules run when a
     detekt release activates new ones; whether a rule the compiler already reports can go; whether a rule Qodana also
     reports can go; and what catches a detekt suppression that silences nothing (Qodana's `RedundantSuppression`
     ignores detekt ids, detekt 2.0.0-alpha.7 has no unused-suppression rule, and compiler-diagnostic suppressions are
     forbidden outright by `CompilerSuppressionArchitectureTest`).
   - Decision Drivers, taken only from the source text: zero findings with no baseline, no suppression and no
     exclusion (D-27); a suppression exists only while it is needed; fast feedback in every local build without Docker;
     follow detekt's defaults unless the project deviates on purpose; a mechanism that stops working turns the gate red;
     prefer a tool's supported path and record its limit.
   - Considered Options as four labelled groups, one per part, listing only options the source names or rejects.
     Active rules: fix the code for a rule a release activates and follow detekt's defaults (chosen, CD-1, CD-2a);
     switch the rule off, raise its threshold, list ignored characters, a baseline or a suppression (rejected, CD-1);
     activate seven more rules that report nothing today (chosen, CD-3); activate the three rules left inactive
     (rejected). Rules that repeat compiler warnings: keep the four rules (chosen); switch a rule off where every
     compilation that detekt analyses fails on what it reports (the condition, not met); raise the language and API
     version of build-logic's compile tasks (rejected). Overlap with Qodana: keep both gates with every overlapping
     defect class (chosen); the wholesale de-duplication of 20 detekt rules and 22 Qodana inspections (rejected). Stale
     suppressions: a mutation check per detekt id over the stock detekt task (chosen); reproducing detekt's own
     handling of aliases, prefixes, excludes and inactive rules, or a hook that sees a suppressed finding, which detekt
     does not offer (rejected).
   - Decision Outcome: one opening sentence per part with its chosen option, as the top level of the tree; then the
     level-3 sections in the order of planning decisions. In this task fill Rules that repeat compiler warnings and
     Stale suppressions; Task 2 fills Active rules and Overlap with Qodana in their places.
   - Rules that repeat compiler warnings, from lines 280-297 and 392-481, in current form: build-logic compiles with
     warnings as errors through the project-level `kotlin { compilerOptions { allWarningsAsErrors } }` of
     `build-logic/build.gradle.kts`, like every module (INFRA-12), reaching `compileKotlin` with the bodies of the
     precompiled script plugins, the test compilation and `compileFunctionalTestKotlin`; the switch-off rule (a detekt
     rule is switched off only if every compilation that detekt analyses fails on what the rule reports); the
     observation on the `kotlin-dsl` plugin's language and API version 2.2 and the 2.3 and 2.4 scratch results, with the
     sentence that the ADR names no language feature behind it; one merged probe matrix with the columns `!!` on a
     non-null value, `?.` on a non-null value, impossible cast, unused unary `+2` and continuation `+ 3 + 4`, and the
     rows `:contracts-kernel:compileKotlin`, `:contracts-kernel:compileTestKotlin` and
     `:command-service:compileComponentTestKotlin` (from the first probe; "not probed" where a cell was not measured),
     the four build-logic rows with the flag, the two scratch rows (built without the flag in a copy of the then
     unchanged base, as the source says), and the detekt row; the notes under the matrix; the per-rule outcome for the
     three rules and for `UnusedUnaryOperator`; the rejected alternative with its reasons; the two limits of detekt in
     build-logic with their links to `../upstream/0016-detekt-compiler-plugins.md` and
     `../upstream/0017-detekt-precompiled-script-plugins.md`, re-verified with alpha.7 on 2026-12-07 (lines 753-756). Date the evidence
     (2026-11-28; Gradle 9.9.2, `kotlin-dsl` 6.7.13, Kotlin 2.4.21). Drop the first probe's build-logic row without
     the flag and the statement that build-logic did not set the flag: they describe the state before the change.
   - Stale suppressions, from lines 232-247, 262-266 (only the sentence that a shared id counts as a detekt id),
     748-750 (the catalogue parser) and 752-753 (alpha.7 still has no unused-suppression rule), in current form: `checkStaleSuppressions` in every Kotlin module, part of `check` and named by the CI build
     step; the mutation and why it was chosen; the id catalogue read from every top-level key of the
     `default-detekt-config.yml` of `detekt-core` except `config` and `console-reports` (so `standard-library` too);
     shared ids (`unused`, `RedundantVisibilityModifier`, `ALL`) count as detekt ids and must silence a detekt finding
     where they stand; `BuildLogicDetektSuppressionArchitectureTest` with its empty allowlist and its reason; the
     module build scripts and `scripts/**/*.kts`, which detekt does not analyse, a gap documented in `docs/tooling.md`
     and not gated. The two-id rule for sites both tools report belongs to Overlap with Qodana (Task 2).
   - Consequences and Confirmation: write the items of the two filled parts, taken only from statements in the source
     (a stale suppression fails `check`; detekt is the only gate for three constructs in build-logic, with the two
     limits; a detekt id in a module build script never takes effect). Confirmation: the fixtures of
     `StaleSuppressionCheckFunctionalTest`, the probe suppressions of 2026-11-28 in a module and in build-logic that each
     failed their gate and passed once removed, CI naming the task, the stale `SwallowedException` suppression in
     `TypedId.kt` that the first run found and removed, the compiler probe logs in
     `~/.cache/axon5-dcb-courses/ol9-evidence/`, and the scratch copy in which each of the four compilations failed on
     an unused expression. Write paths in that home-relative form only.
   - Pros and Cons of the Options: one level-3 section per rejected option of the two filled parts whose source gives
     reasons (the raised language version; reproducing detekt's suppression handling).
   - More Information: the origin, as a reason citation (recorded first as amendments of ADR-0018 on 2026-11-28, quick
     tasks 261128-j6u and 261128-ol9, and on 2026-12-07, quick task 261207-d05; moved here on 2026-12-16, quick task
     261216-ans, because they change when detekt changes, rule 1 of ADR-0029); the revisit criteria of the filled parts
     (a Gradle upgrade that raises the `kotlin-dsl` language version to 2.3 or later, read on the compatibility page in
     the Renovate pull request; a detekt version change; once build-logic fails on the first three constructs those
     rules qualify for removal, while `UnusedUnaryOperator` stays as long as the continuation form compiles silently).
   - Keep the original sentences where they are already current; reword only to merge amendments, to drop
     amendment-relative wording (references to another amendment by its position) and to use current module names.
     Wrap prose at 120 columns. Markdown links go only to records (other ADRs and UP records); name any other document
     as a code span.
3. In ADR-0018, cut lines 392-482, 280-298 and 232-248 (in that order, bottom up), after checking with grep that each
   range starts with the expected first line and ends on a blank line. Use a line-range command; the file is not a
   governed path.
4. In ADR-0018, set the front matter date to "2026-12-16" and add one bullet to More Information directly after the
   bullet that starts "Revisit when the image's year.minor changes", wrapped at 120 columns with a two-space
   continuation indent, with this wording: "On 2026-12-16 the detekt decisions that the amendments of 2026-11-28 and
   2026-12-07 had added to this ADR moved to [ADR-0035](0035-detekt-rule-set-and-stale-suppression-gate.md): the
   stale-suppression gate, the overlap with Qodana with its probe corpus, the compiler warnings in build-logic, and the
   rule set of detekt 2.0.0-alpha.7. They change when detekt changes, not when Qodana changes, which rule 1 of
   [ADR-0029](0029-low-coupling-and-high-cohesion-for-every-artifact.md) keeps apart. A change of the year.minor of the
   image also re-runs the probe corpus of ADR-0035." No other kept sentence changes in this task.
5. Run `mise x -- ./gradlew spotlessApply --console=plain` (Spotless excludes `.planning/` and `.claude/`), then check
   with `git status --short` that only the two ADRs changed.
6. Commit the two ADRs: `docs(261216-ans): start ADR-0035 with the stale-suppression gate and compiler-duplicate rules`.
  </action>
  <verify>
    <automated>N=docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md; O=docs/adr/0018-qodana-profile-and-axon-framework-plugin.md; test -f "$N" && grep -qx '# ADR-0035: The detekt rule set and the stale-suppression gate' "$N" && grep -qx 'status: "accepted"' "$N" && grep -qx 'date: "2026-12-16"' "$N" && grep -qx '### Rules that repeat compiler warnings' "$N" && grep -qx '### Stale suppressions' "$N" && grep -q 'checkStaleSuppressions' "$N" && grep -q 'BuildLogicDetektSuppressionArchitectureTest' "$N" && grep -q 'allWarningsAsErrors' "$N" && grep -q 'UP-0016' "$N" && grep -q 'UP-0017' "$N" && test "$(awk '/^## Context and Problem Statement/{f=1;next} /^## /{f=0} f && /^### /' "$N" | wc -l | tr -d ' ')" = 0 && ! grep -q '/Users/' "$N" && grep -q '0035-detekt-rule-set-and-stale-suppression-gate.md' "$O" && grep -qx 'date: "2026-12-16"' "$O" && test "$(awk '/Amendment of 2026-11-28/{n++} END{print n+0}' "$O")" = 1 && test "$(awk '/^### /{n++} END{print n+0}' "$O")" = 20 && test "$(awk '/^\| /{n++} END{print n+0}' "$O")" = 76 && rm -f build/reports/governance/adrs.txt && { mise x -- ./gradlew checkAdrs --console=plain -q >/dev/null 2>&1 || true; } && test "$(cat build/reports/governance/adrs.txt)" = "$(printf 'docs/adr: ADR-%s is missing; numbering runs from 0001 without gaps\n' 0030 0031 0032 0033 0034)" && mise x -- ./gradlew spotlessCheck --console=plain && mise x -- scripts/lint.sh editorconfig reuse typos vale latin-script link-cycles</automated>
    <!-- ADR-0035 file, title, front matter and the two filled sections: [HEAD=absent EXPECT==present @39501581] -->
    <!-- level-3 subsections in the Context of ADR-0035 (none for a tooling decision): [HEAD=error:2 EXPECT==0 @39501581] -->
    <!-- absolute home path in ADR-0035, guarded by the test -f before it: [HEAD=error:2 EXPECT==absent @39501581] -->
    <!-- citation of ADR-0035 in ADR-0018: [HEAD=absent EXPECT==present @39501581] -->
    <!-- ADR-0018 date line 2026-12-16 (2026-12-06 at HEAD): [HEAD=absent EXPECT==present @39501581] -->
    <!-- 'Amendment of 2026-11-28' lead lines in ADR-0018, the overlap lead remaining until Task 2: [HEAD=3 EXPECT==1 @39501581] -->
    <!-- level-3 heading lines in ADR-0018: [HEAD=21 EXPECT==20 @39501581] -->
    <!-- table lines in ADR-0018, the two compiler matrices (6 + 11 lines) leaving: [HEAD=93 EXPECT==76 @39501581] -->
    <!-- gap lines in the checkAdrs report, which must equal ADR-0030..ADR-0034 exactly: [HEAD=0 EXPECT==5 @39501581] -->
    <!-- spotlessCheck and the six lint steps pass at HEAD; they guard the edit. -->
  </verify>
  <done>ADR-0035 exists with its full frame and the two filled parts in current form; ADR-0018 lost the stale-suppression
  amendment, the compiler-duplicate probe and the build-logic section, cites ADR-0035 and carries the new date;
  `checkAdrs` reports only the five expected gaps; spotlessCheck and the lint steps pass; one commit holds both ADRs.</done>
</task>

<task type="auto">
  <name>Task 2: Move the active rules and the overlap with Qodana with its corpus, and leave ADR-0018 with Qodana only</name>
  <files>docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md, docs/adr/0018-qodana-profile-and-axon-framework-plugin.md</files>
  <read_first>
    - docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md (as Task 1 left it)
    - the detekt 2.0.0-alpha.7 default configuration named in the context, through `unzip -p`
  </read_first>
  <action>
1. Fill Active rules in ADR-0035, from lines 616-662 at 39501581, in current form: detekt 2.0.0-alpha.7 (the catalog
   key `detekt`) runs 142 active rules, 129 of detekt's defaults, the six `comments` rules that the config activates
   and the seven rules of CD-3. Then the decisions with their IDs: CD-1 (`StringShouldBeRawString` active with its
   defaults; code uses raw strings with the same runtime value; a regex with three consecutive quotes writes the run as
   `"{3}`; the 203 findings fixed on 2026-12-07 as dated evidence; the rejected loosenings and why), CD-2a
   (`maxDestructuringEntries` follows detekt's default of 5 with no config entry, and why), CD-3 (the seven rules and
   their rule sets, each with a reason comment in `config/detekt/detekt.yml`; each reported nothing and fired on its
   probe), the three rules left inactive with their reasons (`ForbiddenSuperclass`; `MissingStackTraceRecoverable`,
   revisited with the coroutine-based BFF; `OneTopLevelClassOrObjectPerFile`, which contradicts
   [ADR-0026](0026-one-narrow-decision-model-per-slice.md), `.planning/codebase/CONVENTIONS.md` and
   `CommandContractArchitectureTest`), and CD-4 as a policy (no rule is deactivated or loosened and no suppression,
   baseline or exclude is added when a detekt release activates a rule). Do not turn a statement about the alpha.7
   change into a claim about the whole config file. A rule-set move changes the section of a rule in the config, not
   its id. Leave out as history: the Renovate pull request that triggered the upgrade, the renamed task property, the
   default count of alpha.6 and the report-processor key.
2. Fill Overlap with Qodana in ADR-0035, from lines 249-278, 307-310 (the corpus half) and 664-733, in current form: the
   policy that both gates keep every overlapping defect class, with the reason for each gate; no Qodana inspection is
   excluded and no detekt rule switched off for overlap; the rejected wholesale de-duplication with its costs; the
   suppression ids (a suppression uses the id of the tool that reports the finding, both ids where both report, each
   kept honest by its own gate, fixing stays the default, and no suppression of an overlapping class existed when the
   corpus ran); the contradiction check with the `FunctionNaming` test exclude and the latent differences, the
   stricter verdict standing, and the narrow detekt `ignoreAnnotated` that mirrors the Qodana entry points for a
   framework-invoked member only detekt flags (each such change amends this ADR); the corpus method merged (160
   one-construct probes of 2026-11-28 with detekt 2.0.0-alpha.6, Qodana image 2026.3, five Qodana runs and four detekt
   runs; 18 more files of 2026-12-07 with detekt 2.0.0-alpha.7, one Qodana run and two detekt runs; positive controls;
   evidence in `~/.cache/axon5-dcb-courses/m4x-evidence/` and `~/.cache/axon5-dcb-courses/d05-evidence/`); the totals
   51, 11 and 80, which add up to the 142 active rules; and the revisit criterion: run the corpus again when the detekt
   version or the year.minor of the Qodana image changes. Add the Consequences and Confirmation items and the Pros and
   Cons sections of the two parts filled here, taken only from statements in the source, and the m4x and d05 origin
   (quick tasks 261128-m4x and 261207-d05) to the origin bullet of More Information.
3. Write the corpus sections in More Information. Build the tables from the rows of ADR-0018 at 39501581 (read them
   with `git show 39501581:docs/adr/0018-qodana-profile-and-axon-framework-plugin.md` and a line range into a file in
   the scratchpad, not from memory):
   - Duplicates: the same defect in both tools (51 rules): the verdict legend of lines 314-315, the 32 rows of lines
     319-350 and the 9 rows of lines 675-683 (verdict EXACT or Q>D), 41 rows. A row that cites the compiler probe points
     to Rules that repeat compiler warnings.
   - Partial or disjoint overlaps (11 rules): the 10 rows of lines 356-365, unchanged except that a pointer to "the
     compiler probe above" names Rules that repeat compiler warnings.
   - Rules that only detekt has (80 rules): one row per rule set of detekt 2.0.0-alpha.7 with its count in the form
     `standard-library (15)`, taking the set of each rule from the default configuration, not from the old table. The
     72 rules of lines 373-381 and the 8 detekt-only rows of lines 684-691 give these counts: comments 6, complexity 7,
     coroutines 2, empty-blocks 4, exceptions 11, naming 3, performance 2, potential-bugs 9, standard-library 15, style
     21. Keep the existing parenthetical notes, and add one for a new rule when its probe evidence names a Qodana
     inspection that stayed silent or reported a different defect. If a count differs, stop and report it instead of
     forcing the table.
   - Qodana-only inspections: the paragraph of lines 385-390 with its measured count and date, without naming as
     Qodana-only an inspection that the duplicates table now pairs with a detekt rule (for example the unused-import
     inspection), and with one sentence that the rules of 2026-12-07 gave further inspections a detekt twin.
   - Corpus notes, as evidence in current form: the observations of lines 697-709 without the "expected by the plan"
     framing, the twin pairs and the two unshown overlaps of lines 711-719, and the retained-rule observations of lines
     721-733. Drop the rule-set mapping of lines 735-744, the first sentence of line 746 (the other moved rules)
     and the report-processor sentence of line 750: the tables already use the current sets, and Task 1 and step 1
     carry the rest of lines 746-750.
   - The evidence paragraph (lines 758-761) and the confirmation (lines 763-765) of the upgrade feed the corpus method,
     the revisit criterion and the Confirmation items of step 2.
4. In ADR-0018 the numbers above are those of 39501581; Task 1 shifted them, so locate each passage by its first line
   with grep. Bottom up: cut the blank line before the section of the detekt 2.0.0-alpha.7 upgrade through the end of
   the file (lines 615-765), so the file ends with the last revisit bullet of the settings-schema section and one
   newline; cut lines 312-391; replace the confirmation of lines 307-310 with "Confirmation: the
   fixtures of `QodanaProfileCheckFunctionalTest` that each failed before the pin existed, and the green gates of the
   change (the CI build command, the functional tests, the lint tools and Qodana with zero findings on the committed
   result)."; give the paragraph of lines 299-305 the lead "Amendment of 2026-11-28 (author decision): " with "The" made
   lowercase, rewrapped at 120 columns with no other word changed; cut lines 249-279. Then check that the More
   Information bullet of Task 1 still names exactly what moved; no other kept sentence changes.
5. Run `mise x -- ./gradlew spotlessApply --console=plain` (it aligns the tables), check with `git status --short` that
   only the two ADRs changed, and read the finished ADR-0035 once through the questions of Check before showing a draft
   in `writing-for-readers`; fix each "no" in the text. Do not ask a model whether the text is clear.
6. Commit the two ADRs: `docs(261216-ans): move the detekt rule set and the Qodana overlap corpus to ADR-0035`.
  </action>
  <verify>
    <automated>N=docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md; O=docs/adr/0018-qodana-profile-and-axon-framework-plugin.md; grep -qx '### Active rules' "$N" && grep -qx '### Overlap with Qodana' "$N" && grep -qx '### Duplicates: the same defect in both tools (51 rules)' "$N" && grep -qx '### Partial or disjoint overlaps (11 rules)' "$N" && grep -qx '### Rules that only detekt has (80 rules)' "$N" && grep -qx '### Qodana-only inspections' "$N" && test "$(awk '/^### Duplicates: /{f=1;next} /^### /{f=0} f && /^\| `/' "$N" | wc -l | tr -d ' ')" = 41 && test "$(awk '/^### Partial or disjoint/{f=1;next} /^### /{f=0} f && /^\| `/' "$N" | wc -l | tr -d ' ')" = 10 && test "$(awk '/^### Rules that only detekt has/{f=1;next} /^### /{f=0} f && /^\| [a-z-]+ +\([0-9]+\)/{match($0,/\([0-9]+\)/); s+=substr($0,RSTART+1,RLENGTH-2)} END{print s+0}' "$N")" = 80 && grep -q 'standard-library (15)' "$N" && grep -q 'CD-1' "$N" && grep -q 'CD-2a' "$N" && grep -q 'CD-3' "$N" && grep -q 'CD-4' "$N" && grep -q 'OneTopLevelClassOrObjectPerFile' "$N" && grep -q '142' "$N" && ! grep -q -i -e 'this amendment' -e 'previous amendment' -e 'earlier amendment' -e 'the amendment above' "$N" && ! grep -q '/Users/' "$N" && test "$(grep -E '^## ' "$N" | tr '\n' '|')" = '## Context and Problem Statement|## Decision Drivers|## Considered Options|## Decision Outcome|## Pros and Cons of the Options|## More Information|' && test "$(grep -E '^### ' "$O" | tr '\n' '|')" = '### The profile|### The Spring entry point|### The Axon Framework plugin|### One mechanism per annotation|### `RejectionCode` is not a value class|### The guard and the IDE|### Consequences|### Confirmation|### Entry points through the `bootstrap` key|### Entry points installed by the launcher|### The `plugins:` key of `qodana.yaml`|### The pinned plugin mounted by the launcher|### Axon annotations as entry points|### Gradle version freshness|### Pinned Claude Code settings schema|' && ! grep -q '^| ' "$O" && test "$(awk '/Amendment of 2026-11-28/{n++} END{print n+0}' "$O")" = 1 && grep -q 'Amendment of 2026-11-28 (author decision): the `exclude` list' "$O" && tail -n 1 "$O" | grep -q 'becomes stricter than an optional string\.$' && B=$(git show 39501581:"$O") && test "$(printf '%s\n' "$B" | sed -n '1,230p' | sed '3d')" = "$(sed -n '1,230p' "$O" | sed '3d')" && test "$(printf '%s\n' "$B" | sed -n '483,614p')" = "$(sed -n '/^### Gradle version freshness$/,$p' "$O")" && rm -f build/reports/governance/adrs.txt && { mise x -- ./gradlew checkAdrs --console=plain -q >/dev/null 2>&1 || true; } && test "$(cat build/reports/governance/adrs.txt)" = "$(printf 'docs/adr: ADR-%s is missing; numbering runs from 0001 without gaps\n' 0030 0031 0032 0033 0034)" && mise x -- ./gradlew spotlessCheck --console=plain && mise x -- scripts/lint.sh editorconfig reuse typos vale latin-script link-cycles</automated>
    <!-- the two remaining parts and the four corpus sections in ADR-0035: [HEAD=absent EXPECT==present @39501581] -->
    <!-- duplicate rows in ADR-0035 (32 in ADR-0018 plus 9): [HEAD=error:2 EXPECT==41 @39501581] -->
    <!-- partial rows in ADR-0035: [HEAD=error:2 EXPECT==10 @39501581] -->
    <!-- detekt-only rule count summed over the rule-set rows of ADR-0035 (72 in ADR-0018 plus 8): [HEAD=error:2 EXPECT==80 @39501581] -->
    <!-- amendment-relative phrases and absolute home paths in ADR-0035: [HEAD=error:2 EXPECT==absent @39501581] -->
    <!-- the six level-2 sections of ADR-0035 in the order of ADR-0029: [HEAD=absent EXPECT==present @39501581] -->
    <!-- the 15 kept level-3 headings of ADR-0018 as its whole heading list (checked against HEAD minus the six moved ones at planning time): [HEAD=absent EXPECT==present @39501581] -->
    <!-- table lines in ADR-0018: [HEAD=93 EXPECT==0 @39501581] -->
    <!-- 'Amendment of 2026-11-28' lead lines in ADR-0018, now the exclude-list lead: [HEAD=3 EXPECT==1 @39501581] -->
    <!-- exclude-list lead and the last line of the settings-schema section as the end of ADR-0018: [HEAD=absent EXPECT==present @39501581] -->
    <!-- lines 1-230 of ADR-0018 without the date line equal to 39501581: [HEAD=present EXPECT==present @39501581 GUARD MUTATION: rewording any kept sentence of lines 1-230 turns the gate red] -->
    <!-- ADR-0018 from the Gradle version freshness heading to its end equal to lines 483-614 of 39501581: [HEAD=absent EXPECT==present @39501581 GUARD MUTATION: rewording a sentence of the two kept sections or leaving a line after them turns the gate red] -->
    <!-- gap lines in the checkAdrs report, ADR-0030..ADR-0034 exactly: [HEAD=0 EXPECT==5 @39501581] -->
    <!-- spotlessCheck and the six lint steps pass at HEAD; they guard the edit. -->
  </verify>
  <done>ADR-0035 holds all four parts and the merged corpus in current form; ADR-0018 holds only its Qodana decisions,
  the dated exclude-list pin with its Qodana confirmation, the two kept sections and the citation; the gates pass; one
  commit holds both ADRs.</done>
</task>

<task type="auto">
  <name>Task 3: Inventory the citations, apply the ADR-0029 review question, close the todo and run the full gates</name>
  <files>.planning/todos/completed/2026-12-14-make-adr-0018-follow-adr-0029.md, docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md and docs/adr/0018-qodana-profile-and-axon-framework-plugin.md (only for a fix of step 2)</files>
  <precondition>`command -v gsd_run` prints a path, so the GSD todo verb is reachable from the worktree.</precondition>
  <read_first>
    - docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md lines 165-179
    - docs/tooling.md lines 155-215 and 285-315
    - .planning/codebase/STACK.md lines 10-16 and .planning/codebase/CONVENTIONS.md lines 145-156
    - build-logic/build.gradle.kts lines 24-29
  </read_first>
  <action>
1. Citation inventory, read only, for the SUMMARY. Run `git grep -n -E 'ADR-0018|0018-qodana' -- . ':!docs/adr/0018-*'
   ':!docs/adr/0035-*'` and classify every hit:
   a. Cites ADR-0018 for a moved rule, to be repointed to ADR-0035 by a later task. Expected at 39501581:
      `build-logic/build.gradle.kts` 24-28 (build-logic warnings as errors, detekt as the gate for three constructs);
      `docs/tooling.md` 159-162, 163-165 and 166-171, whose anchors `#duplicates-the-same-defect-in-both-tools-42-rules`,
      `#detekt-200-alpha7` and `#compiler-warnings-in-build-logic` no longer resolve (flag them; give the ADR-0035
      anchor each should take); `docs/tooling.md` 295-296 (the overlap is not excluded on the Qodana side);
      `.planning/codebase/STACK.md` 15 (build-logic at the `kotlin-dsl` language level 2.2; a generated codebase-map
      file); `.planning/todos/pending/2026-12-14-make-docs-tooling-md-follow-adr-0029.md` 43-44 (line 44 cites the
      two-id rule that moved; line 43 cites the exclude pin, which stays but whose line numbers changed).
   b. Records that cite ADR-0018 for a moved rule as a reason, which stay as history: `docs/upstream/0016-detekt-compiler-plugins.md`
      27, `.planning/RETROSPECTIVE.md` 120, the resolved debug sessions, and the completed todos, quick tasks and phase
      artifacts (give their count and the grep that lists them, not each line).
   c. Cites ADR-0018 for a rule that stays: list each file and line in one group (`.qodana/*`, `qodana.yaml`,
      `renovate.json5`, `scripts/governance/check-pr.sh`, `governance/governed-paths.txt`,
      `config/json-schemas/claude-code-settings.properties`, the Qodana sources and tests of build-logic,
      `docs/adr/0004-gsd-configuration.md`, the remaining `docs/tooling.md` lines, `.claude/CLAUDE.md`, the codebase map,
      `.planning/PROJECT.md`, `.planning/ROADMAP.md`, `.planning/STATE.md`).
   Report any hit that fits none of the groups. Edit none of these files.
2. ADR-0029 review question, for ADR-0018 as it is now and for ADR-0035: answer the three questions of its Confirmation
   for each ADR, yes or no, with one line of reason. Fix a "no" that this plan caused (a copy between the two ADRs, a
   sentence that still names a moved part as present) in the ADR, in a new commit, rerunning the Task 2 gate. Record a
   "no" that predates the plan with the pending todo that owns it, unfixed: the restatements in `docs/tooling.md`
   (lines 157-171, 199-212, 301-313) belong to `.planning/todos/pending/2026-12-14-make-docs-tooling-md-follow-adr-0029.md`,
   and those in `.planning/codebase/CONVENTIONS.md` (lines 148-154) to
   `.planning/todos/pending/2026-12-14-make-the-codebase-map-follow-adr-0029.md`. A "no" that the item's scope decides,
   such as the settings schema staying in ADR-0018, is recorded with the item's reason and not acted on. A "no" is a
   finding, never a verdict on clarity.
3. Close the todo: from the worktree root run `gsd_run query todo complete 2026-12-14-make-adr-0018-follow-adr-0029.md`,
   then append with the Edit tool a section headed `## Outcome` to
   `.planning/todos/completed/2026-12-14-make-adr-0018-follow-adr-0029.md`, wrapped at 120 columns, in the voice of the
   other Outcome notes: 2026-12-16, quick task 261216-ans; the four detekt decisions and the overlap corpus moved to
   ADR-0035, with the one-line reason for the corpus; ADR-0018 keeps the profile, the Spring entry points, the Axon
   Framework plugin, the pinned exclude list, the `LatestMinorVersion` switch and the pinned settings schema, and cites
   ADR-0035; the audit's suggestion of separate ADRs for the settings schema and the build-logic compiler flag was not
   followed, with the two reasons of the planning decisions; the SUMMARY lists the places that still cite ADR-0018 for a
   moved rule, among them three `docs/tooling.md` anchors that no longer resolve. Do not edit `.planning/STATE.md`.
4. Stage the move with one plain git command, `git add -A -- .planning/todos/pending/2026-12-14-make-adr-0018-follow-adr-0029.md .planning/todos/completed/2026-12-14-make-adr-0018-follow-adr-0029.md`,
   then commit with plain git, not with `gsd_run query commit` (UP-0033):
   `docs(261216-ans): close the ADR-0018 todo with its outcome`. Run each git command on its own.
5. Full gates on the committed tree, per `verify-touched-modules` for a change under `docs/adr/`: the architecture
   suites, `spotlessCheck`, `checkAdrs` (expecting the five gaps only) and the full `mise x -- scripts/lint.sh`. No Kotlin
   or Gradle file changed, so no Qodana run. Fix a failure at its cause in a new commit, with no suppression and no
   relaxed check; a failure outside the three paths of this plan is reported, not fixed.
  </action>
  <verify>
    <automated>T=2026-12-14-make-adr-0018-follow-adr-0029.md; C=.planning/todos/completed/$T; test ! -e .planning/todos/pending/$T && test -f "$C" && grep -qx '## Outcome' "$C" && grep -q '261216-ans' "$C" && grep -q 'ADR-0035' "$C" && test -z "$(git ls-files -- .planning/todos/pending/$T)" && test -n "$(git ls-files -- "$C")" && git diff --quiet HEAD -- && D=$(git diff --name-only 39501581 HEAD -- . ':!.planning/quick' ':!.planning/quick-batches') && test "$(printf '%s\n' "$D" | LC_ALL=C sort | tr '\n' ' ')" = ".planning/todos/completed/$T .planning/todos/pending/$T docs/adr/0018-qodana-profile-and-axon-framework-plugin.md docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md " && rm -f build/reports/governance/adrs.txt && { mise x -- ./gradlew checkAdrs --console=plain -q >/dev/null 2>&1 || true; } && test "$(cat build/reports/governance/adrs.txt)" = "$(printf 'docs/adr: ADR-%s is missing; numbering runs from 0001 without gaps\n' 0030 0031 0032 0033 0034)" && mise x -- ./gradlew :architecture-rules:architectureTest :code-rules:architectureTest spotlessCheck --console=plain && mise x -- scripts/lint.sh</automated>
    <!-- pending todo in the tree: [HEAD=present EXPECT==absent @39501581] -->
    <!-- completed todo with its Outcome section: [HEAD=absent EXPECT==present @39501581] -->
    <!-- paths changed since the batch base outside the quick directories, exactly the two todo paths and the two ADRs: [HEAD=0 EXPECT==4 @39501581 GUARD MUTATION: any edit of code, config/detekt, docs/tooling.md, another ADR or STATE.md turns the gate red] -->
    <!-- gap lines in the checkAdrs report, ADR-0030..ADR-0034 exactly: [HEAD=0 EXPECT==5 @39501581] -->
    <!-- The clean-tree check, the architecture suites, spotlessCheck and the full lint pass at HEAD and guard the change. -->
  </verify>
  <done>The citation inventory and the ADR-0029 answers are ready for the SUMMARY; the todo is closed with its Outcome
  note in one plain-git commit; the full gates pass on the committed tree with only the five expected ADR gaps.</done>
</task>

</tasks>

<source_audit>
| Source item (quick item description and todo) | Plan coverage |
|---|---|
| Read the todo in full; move the detekt decisions into ADR-0035, no other number | Task 1 (frame, stale suppressions, compiler warnings), Task 2 (active rules, overlap and corpus) |
| checkStaleSuppressions | Task 1, Stale suppressions |
| Compiler warnings in build-logic | Task 1, Rules that repeat compiler warnings |
| detekt 2.0.0-alpha.7 and its extra rules (CD-1 to CD-4) | Task 2, Active rules and the corpus rows of 2026-12-07 |
| Judge where the overlap corpus belongs, say why in the SUMMARY | Planning decisions (ADR-0035, with reasons); Output |
| Follow `docs/templates/adr.md`; state each moved rule once in its current form | Task 1 step 2, Task 2 steps 1-3; level-2 order gate; amendment-wording gate |
| ADR-0018 keeps the profile, Spring entry points, the Axon plugin and the Qodana-inspection amendments, and cites ADR-0035 | Task 1 step 4, Task 2 step 4; kept-heading gate, lines 1-230 gate, last-line gate |
| Do not edit code, config/detekt or other documents | Task 3 gate on the changed-file set |
| List every place that cites ADR-0018 for a moved rule | Task 3 step 1; Output |
| Apply the review question of ADR-0029 | Task 2 step 5 (writing check), Task 3 step 2 |
| Close the todo with an Outcome note | Task 3 steps 3-4 |
| Todo: check the overlap corpus section, read the whole file | Task 1 read_first (whole ADR-0018) and the planning decision on the corpus |
| Todo audit: exclude-list pin and LatestMinorVersion stay in ADR-0018 | Task 2 step 4 |
| Todo audit: separate ADRs for the settings schema and the build-logic flag | Not followed, by the item's scope; the Outcome note and the SUMMARY give the reasons |
| Writing for readers (new ADR is a text for readers) | Task 1 step 1, Task 2 step 5 |
| Verification by `scripts/lint.sh`; no Prettier write on `.planning/` or `.claude/` | Every task gate; Spotless excludes both directories |
</source_audit>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| decision record to every later change | ADRs are the record that later reviews, upgrades and agents follow; a lost or altered decision changes later work silently |
| batch item to the merged main branch | The five items of the batch each add one ADR number; `checkAdrs` passes only when all of them land |
| repository text to the public | Both ADRs become public when the batch merges |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-261216-ans-01 | Tampering | a moved detekt decision | medium | mitigate | Positive gates on the decision IDs, rule names and totals in ADR-0035 (Tasks 1-2); the tables are built from the rows of 39501581 through `git show`, not retyped; the SUMMARY maps every moved line range to its new section and lists the history left out |
| T-261216-ans-02 | Tampering | the kept Qodana decision | medium | mitigate | Lines 1-230 compared with 39501581, the kept heading list compared exactly, the last line checked (Task 2) |
| T-261216-ans-03 | Denial of service | ADR numbering on main | medium | mitigate | Only number 0035 is used; `checkAdrs` must report exactly the five gaps 0030-0034 and nothing else; the orchestrator merges the batch as a whole |
| T-261216-ans-04 | Repudiation | evidence of the probes | low | mitigate | Every measurement keeps its date and tool versions; no probe is re-run and no new measurement is claimed (planning decisions) |
| T-261216-ans-05 | Information disclosure | added text | low | mitigate | Evidence paths stay in the home-relative form and the gates reject an absolute home path; `typos`, `vale` and `latin-script` run on every commit |
| T-261216-ans-06 | Tampering | links from `docs/tooling.md` into ADR-0018 | low | transfer | Three anchors stop resolving because the item forbids editing other documents; the SUMMARY lists them with their new anchors for the repoint task |
| T-261216-ans-SC | Tampering | npm, pip or cargo installs | low | accept | No package is installed; Spotless, the lint tools and Gradle run the versions pinned by `mise.toml` and `gradle/libs.versions.toml` |
</threat_model>

<verification>
- Every automated gate of Tasks 1-3 passes on the committed tree of the worktree.
- `git diff --name-only 39501581 HEAD`, outside the quick directories, lists only the two ADRs and the two todo paths.
- `checkAdrs` reports only the five gaps 0030-0034; it passes on main once the batch has merged.
</verification>

<success_criteria>
ADR-0018 has one purpose, the Qodana gate, and cites ADR-0035 for the detekt decisions it used to carry; ADR-0035
states those decisions once, in their current form, in the template's shape; nothing else in the repository changed;
the todo is closed; the SUMMARY gives the author what the later repoint task and the review need.
</success_criteria>

<output>
Create `.planning/quick/261216-ans-make-adr-0018-follow-adr-0029-todo-planning-todos-pending-20/261216-ans-SUMMARY.md`
when done. Besides the usual sections it holds:

- the verdict on the overlap corpus (it went to ADR-0035) with the reasons of the planning decisions;
- a table with one row per moved passage of ADR-0018 (line range at 39501581) and the ADR-0035 section that states it,
  or "left out as history" with where it remains (ADR-0018 at 39501581, the SUMMARYs of quick tasks 261128-j6u,
  261128-m4x, 261128-ol9 and 261207-d05);
- the citation inventory of Task 3 step 1 in its three groups, the three `docs/tooling.md` anchors that no longer
  resolve with the ADR-0035 anchor each should take, and any unclassified hit;
- the ADR-0029 answers for both ADRs, each "no" with the todo that owns it or the item's reason;
- the note that `checkAdrs` passes on main only when ADR-0030 to ADR-0034 of the sibling items have merged;
- a Verification list as `verify-touched-modules` prescribes.
</output>
