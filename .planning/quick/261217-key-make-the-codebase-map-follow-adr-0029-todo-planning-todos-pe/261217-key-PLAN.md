---
phase: quick-261217-key
plan: 01
type: execute
wave: 3
depends_on: ["261217-kez", "261217-kf0", "261217-kf1", "261217-kf2", "261217-kf3", "261217-kf4", "261217-kf5", "261217-kf6"]
files_modified:
  - .claude/skills/codebase-map-citations/SKILL.md
  - .gitignore
  - scripts/doctor.sh
  - scripts/test-doctor.sh
  - .planning/config.json
  - governance/gsd-config-policy.json
  - .claude/CLAUDE.md
  - docs/adr/0004-gsd-configuration.md
  - docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md
  - .planning/REQUIREMENTS.md
  - .claude/skills/orchestrate-gsd/SKILL.md
  - .planning/codebase/ARCHITECTURE.md
  - .planning/codebase/CONVENTIONS.md
  - .planning/codebase/STACK.md
  - .planning/codebase/TESTING.md
  - .planning/codebase/STRUCTURE.md
  - .planning/codebase/INTEGRATIONS.md
  - .planning/codebase/CONCERNS.md
  - .planning/todos/completed/2026-12-14-make-the-codebase-map-follow-adr-0029.md
  - .planning/quick/261217-key-make-the-codebase-map-follow-adr-0029-todo-planning-todos-pe/261217-key-SUMMARY.md
files_deleted:
  - .planning/todos/pending/2026-12-14-make-the-codebase-map-follow-adr-0029.md
autonomous: true
requirements: []

must_haves:
  truths:
    - "Every gsd-codebase-mapper spawn of /gsd-map-codebase receives the project skill codebase-map-citations: `gsd-tools query agent-skills gsd-codebase-mapper` emits its SKILL.md, `.planning/config.json` and `governance/gsd-config-policy.json` map it identically, and checkGsdConfigPolicy passes (author decision of 2026-12-17, point 2)"
    - "The skill tells a mapper, and anyone who edits the map by hand, to start each document from its committed version, to keep the lines the code still bears out and the lines another artifact points to, and to cite the owner of a rule in the citation form instead of restating it; it restates no rule that another artifact owns (ADR-0029)"
    - "The skill is admitted like every project skill: `.gitignore` tracks only its SKILL.md, the claude-tracking step of `scripts/doctor.sh` accepts it with a case in `scripts/test-doctor.sh`, ADR-0043 and AIDEV-02 record it, and the generated Project Skills table of `.claude/CLAUDE.md` lists it"
    - "ADR-0004 records that the codebase map is regenerated at the start of every phase, with its reasons, its accepted cost, the options weighed on 2026-12-17, the mapper row of agent_skills, a revisit trigger and a dated update note, and no longer states the earlier rare cadence; orchestrate-gsd tells the orchestrating session to run /gsd-map-codebase after a phase merges and before /gsd-discuss-phase of the next one (author decision of 2026-12-17, point 1)"
    - "No document of .planning/codebase/ restates a rule of ADR-0026 or ADR-0010, every map line that an earlier ADR-0029 item or a sibling of this batch left to this todo cites its current owner or is listed in the SUMMARY as kept with the reason, the lines that other artifacts point to stay, and no analysis date or stamp field of the map changes (author decision of 2026-12-17, point 3)"
    - "The generated sections of .claude/CLAUDE.md equal a fresh generate-claude-md run, link-cycles finds no cycle, the full mise x -- scripts/lint.sh passes on the final commit, only the files of files_modified and files_deleted change, and the todo is closed with an Outcome note"
  artifacts:
    - path: ".claude/skills/codebase-map-citations/SKILL.md"
      provides: "the instruction for every mapper run: start from the committed document, keep what others rely on, cite owners in the citation form"
      contains: "name: codebase-map-citations"
    - path: ".planning/config.json"
      provides: "agent_skills.gsd-codebase-mapper naming the new skill"
      contains: "gsd-codebase-mapper"
    - path: "governance/gsd-config-policy.json"
      provides: "the same mapping in the whole-file policy"
      contains: "codebase-map-citations"
    - path: "scripts/doctor.sh"
      provides: "the claude-tracking allow-list admitting the skill's SKILL.md"
      contains: "codebase-map-citations"
    - path: "docs/adr/0004-gsd-configuration.md"
      provides: "the per-phase remap in the mapper decision, options 34-36, the mapper row of agent_skills and a dated update note"
      contains: "261217-key"
    - path: "docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md"
      provides: "the admission of codebase-map-citations of 2026-12-17"
      contains: "codebase-map-citations"
    - path: ".claude/skills/orchestrate-gsd/SKILL.md"
      provides: "the next-step rule: /gsd-map-codebase before /gsd-discuss-phase of every new phase"
      contains: "gsd-map-codebase"
    - path: ".planning/codebase/ARCHITECTURE.md"
      provides: "citations of ADR-0026, ADR-0010, ADR-0038 and ADR-0024 with this repository's code facts"
      contains: "ADR-0038"
    - path: ".planning/codebase/CONVENTIONS.md"
      provides: "citations of ADR-0026, ADR-0010, ADR-0035, ADR-0038, ADR-0040 and ADR-0042; the map-owned rules other artifacts point to kept"
      contains: "ADR-0035"
    - path: ".planning/todos/completed/2026-12-14-make-the-codebase-map-follow-adr-0029.md"
      provides: "the closed todo with an Outcome note"
      contains: "## Outcome"
  key_links:
    - from: ".planning/config.json"
      to: ".claude/skills/codebase-map-citations/SKILL.md"
      via: "agent_skills.gsd-codebase-mapper; map-codebase.md injects AGENT_SKILLS_MAPPER from `gsd-tools query agent-skills gsd-codebase-mapper` into each of the four mapper prompts"
      pattern: "gsd-codebase-mapper"
    - from: ".planning/config.json"
      to: "governance/gsd-config-policy.json"
      via: "checkGsdConfigPolicy compares the two parsed documents whole-file (ADR-0004)"
    - from: ".claude/skills/codebase-map-citations/SKILL.md"
      to: ".claude/CLAUDE.md"
      via: "generate-claude-md copies the skill description into the Project Skills table (ADR-0028)"
      pattern: "codebase-map-citations"
    - from: ".claude/skills/orchestrate-gsd/SKILL.md"
      to: "docs/adr/0004-gsd-configuration.md"
      via: "the next-step paragraph cites ADR-0004 for the per-phase remap and states no reason of its own"
      pattern: "ADR-0004"
    - from: ".planning/codebase/CONVENTIONS.md"
      to: ".claude/CLAUDE.md"
      via: "generate-claude-md copies headings and the first line of every '- ' bullet of CONVENTIONS, STACK and ARCHITECTURE into the generated sections"
---

<objective>
Make the codebase map follow ADR-0029 as the author decided on 2026-12-17, and close the todo
`.planning/todos/pending/2026-12-14-make-the-codebase-map-follow-adr-0029.md`.

The author's decision has three points, and the plan has one task per point, in the order that makes each next step
checkable:

1. Point 2 of the decision, the mapper instruction (Task 1, the tracer): a new project skill, `codebase-map-citations`,
   is written, admitted and mapped through `agent_skills.gsd-codebase-mapper`, so that every mapper run receives it.
   It tells the mapper to start from the committed document, so the map-owned and hand-routed lines survive, and to cite
   owners instead of restating their rules, in the citation form the old checkpoint proposed.
2. Point 1, the remap cadence (Task 2): ADR-0004 records that the map is regenerated with /gsd-map-codebase at the start
   of every phase, which replaces the earlier rare cadence; ADR-0043 and AIDEV-02 record the admission; orchestrate-gsd
   tells the orchestrating session to run the remap after a phase merges and before discuss-phase.
3. Point 3, the conversion (Task 3): every candidate line of the map is converted once by hand with the skill's citation
   form, `.claude/CLAUDE.md` is regenerated with the pinned generator, and the todo closes.

Purpose: discuss-phase, the planner and the executors read the map as their picture of the code, and three of its
documents are the sources of generated sections of `.claude/CLAUDE.md`, which every session reads. A rule copied there
from an ADR drifts when the ADR changes (ADR-0029, rule 2). The mappers write each document fresh from a template and
read neither the committed map nor the owners, so a hand fix alone would be undone by the next remap, which now runs
every phase.

Output: the new skill and its admission, the mapping in the configuration and its policy, the records in ADR-0004,
ADR-0043 and AIDEV-02, the next-step paragraph of orchestrate-gsd, the converted map, a regenerated `.claude/CLAUDE.md`,
the closed todo and `261217-key-SUMMARY.md` with the routing table of every candidate line.
</objective>

<execution_context>
@.claude/gsd-core/workflows/execute-plan.md
@.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/todos/pending/2026-12-14-make-the-codebase-map-follow-adr-0029.md
@docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md
@docs/adr/0028-generated-claude-md-sections.md
@docs/adr/0004-gsd-configuration.md
@docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md
@.claude/skills/orchestrate-gsd/SKILL.md
@.claude/skills/writing-for-readers/SKILL.md
@.claude/skills/verify-touched-modules/SKILL.md

The author's decision of 2026-12-17 (recorded by the orchestrator; the old Task 1 checkpoint is answered):

1. The codebase map is regenerated with /gsd-map-codebase at the start of every phase, before discuss-phase and planning,
   right after the previous phase merges. Reason: discuss-phase, the planner and the executors read the map as their
   picture of the code (ADR-0004, mapper decision), Phase 4 adds services the current map does not know, and
   hand-patching the map between remaps is what produced the copies. Cost accepted: a full run on opus at high effort per
   phase. This replaces the earlier cadence statement in ADR-0004.
2. The second option of the old checkpoint (listed there as "option-a", the mapper instruction): a new project skill,
   mapped through `agent_skills.gsd-codebase-mapper` in `.planning/config.json`, that instructs every mapper run to cite
   owners instead of restating their rules and to start from the committed document, so that map-owned and hand-routed
   lines survive. Admitted with everything a new project skill needs in this repository.
3. The conversion of the map stays in scope and is done once by hand in this item, with the skill's citation form.

Planning decisions (applied as written; the author sees them in the SUMMARY and in the planner's report):

- D-A. The skill is named `codebase-map-citations`: no `gsd-` prefix (the GSD installer prunes those), and the name says
  what the skill is for. It is a single `SKILL.md`, like the other project skills of ADR-0043.
- D-B. The cadence is recorded in ADR-0004 as a dated amendment in place, not as a new Decision section. ADR-0004 records
  one decision per configuration key ("Recording later keys"), and the precedent of quick task 261216-anp moved a
  decision that pins no key out of it (ADR-0029, rule 1). The cadence pins no key, but it is the cost basis of the mapper
  decision ("the codebase mapper runs on opus at high effort", whose Cost paragraph states the cadence today) and the
  reason for the new `agent_skills` row. So the Cost paragraph states the new cadence, the `agent_skills` table gains the
  mapper row, Considered Options gains the three options the author weighed on 2026-12-17, the Consequences and revisit
  bullets of the mapper follow, and a dated update note with a new `date` goes under More Information.
- D-C. orchestrate-gsd gets one paragraph in "Next-step suggestions": after a phase merges, the next step is
  /gsd-map-codebase before /gsd-discuss-phase of the next phase, then the CLAUDE.md regeneration (ADR-0028) and a read of
  the map diff. Without it nothing on the orchestrating session's path carries the cadence: sessions do not read ADR-0004,
  and GSD's Next Up names discuss-phase. The paragraph cites ADR-0004 and states no reason of its own, and it names no
  skill (Claude Code loads a skill by its description, ADR-0029). The skill's description already covers "when a
  workflow suggests the next step", so it does not change and `.claude/CLAUDE.md` needs no regeneration for it.
- D-D. `scripts/test-doctor.sh` gets the new name in the existing loop of tracked project skills. The lookalike and
  extra-file cases already prove that the anchored alternation of the allow-list admits only the exact `SKILL.md`
  paths, so a further lookalike case for the new name adds no protection (Simplest first).
- D-E. The executor does not commit the SUMMARY; in a quick batch the orchestrator commits the PLAN and the SUMMARY after
  the merge. The executor does not edit `.planning/STATE.md`.

Facts established at planning time (base 827f9df1, which equals 714f74af for every file below except the plan
directories; this item runs after all eight siblings merged, so the executor re-checks every line number):

- The mapping and its injection. `agent_skills` in `.planning/config.json` (line 90) and in
  `governance/gsd-config-policy.json` (line 90, Prettier-formatted: a one-element list sits on one line) has eight agent
  keys and no `gsd-codebase-mapper` key; the two `agent_skills` objects are equal. `gsd-codebase-mapper` already appears
  twice in each file, under `model_overrides` and `effort.agent_overrides`. `node .claude/gsd-core/bin/gsd-tools.cjs query
  agent-skills gsd-codebase-mapper` prints nothing today and prints a block with one line per skill of the form
  `- @<skill dir>/SKILL.md` once a key exists (checked with `gsd-doc-writer`). The query reads the configuration of the
  nearest `.planning/` above the working directory, so in a worktree it reads the worktree's file, and it skips with a
  warning a path whose `SKILL.md` does not exist. `.claude/gsd-core/workflows/map-codebase.md` sets `AGENT_SKILLS_MAPPER`
  from that query (line 83) and appends it to each of the four mapper prompts (lines 199, 225, 251 and 276); the mapper
  agent file also self-loads its agent skills and has the tools Read, Bash, Grep, Glob, Write and Skill.
- The remap. The `check_existing` step of map-codebase.md offers Refresh, which deletes `.planning/codebase/` before the
  mappers run, Update and Skip. So a mapper that starts from the committed document reads it from git (`HEAD`), not from
  the working tree. The mappers write each document from its template and are told to overwrite every date stamp; the
  workflow then stamps `last_mapped_commit` and commits (`commit_codebase_map`); it never regenerates `.claude/CLAUDE.md`
  (UP-0027). ADR-0028 owns the rule that a source change regenerates the managed sections, and the claude-md lint step
  enforces it.
- The cadence today. The only statement of how often the map is refreshed is the Cost paragraph of the mapper decision
  in ADR-0004 (line 407-408), with the mapper bullets of Consequences (478-479) and When to revisit (525-527).
  `git grep` over the tracked files outside the planning history finds no other statement.
- ADR-0004 at the base: 535 lines; front matter `date` on line 3; Considered Options is a numbered list of rejected
  alternatives 1-33 (lines 22-96); `### Decision: GSD agents load skills through agent_skills` lines 163-228 with dated
  prose 165-170 and the table 172-180; the mapper decision 389-408; Consequences 462-486; More Information 488-495 with
  one update note; When to revisit 503-535. Item 261217-kf6 (a dependency) adds a sentence of 2026-12-12 to the dated
  prose, a `gsd-doc-writer` row as the last table row, an update note and a new `date`; this item builds on its result.
- ADR-0043 at the base: the first Considered Options bullet (lines 24-26) lists the admission dates; "The rule" ends with
  the amendment sentence that counts the skills AIDEV-02 names (line 49); "The admitted skills" (lines 52-67); "Controls"
  names `.gitignore`, the claude-tracking allow-list and the `agent_skills` mapping of ADR-0004; More Information has no
  update note yet.
- The admission procedure is owned by `docs/tooling.md`, section "Adding a project skill" (read the merged version:
  items 261217-kf1 and 261217-kf3 edit that page): the `.gitignore` exception, the claude-tracking allow-list with a test
  case, ADR-0043, the AIDEV-02 and AIDEV-03 lines, a plain single-line description (UP-0024), a plain regeneration of
  the whole `.claude/CLAUDE.md`, and the ADR-0029 review question. At the base AIDEV-02 (`.planning/REQUIREMENTS.md`
  line 213) lists the five project skills by name; AIDEV-03 (line 214) names the project skills only as a group. REUSE's
  aggregate MIT annotation covers the new file.
- Tracking at the base: `.gitignore` lines 24-34 hold the ADR-0043 comment and one three-line block per project skill;
  `scripts/doctor.sh` lines 932-955 hold the claude-tracking comment, the allow-list regular expression (one alternation
  group for the single-`SKILL.md` skills) and the fail message that lists the skills; `scripts/test-doctor.sh` lines
  1378-1386 hold the loop of tracked project skills. `DOCTOR_SKIP_GRADLE=1 mise x -- scripts/doctor.sh --ci` prints
  `ok  claude-tracking: only project-owned files are tracked under .claude (67 files)` in under two seconds.
- Governed paths of this plan (`governance/governed-paths.txt`): `.planning/config.json`, `governance/gsd-config-policy.json`
  (under `governance/**`) and `scripts/doctor.sh`. They are edited with the Edit or Write tool only, never through a
  shell write or `config-set`; the merge hook of ADR-0015 asks the author when the orchestrator merges the worktree, and
  the pull request needs the `governance-approved` label. `.gitignore`, `scripts/test-doctor.sh`, the ADRs, the skills
  and the planning files are not governed.
- generate-claude-md copies from CONVENTIONS.md, STACK.md and ARCHITECTURE.md only `##`/`###` headings and the first
  line of every `- ` bullet (STACK.md also tables); the Project Skills table copies each skill's `description`.
  TESTING.md, STRUCTURE.md, INTEGRATIONS.md and CONCERNS.md feed no generated section. In an agent worktree
  `.claude/gsd-core/` does not exist; the claude-md lint step then uses the GSD of the main checkout, found through
  `git rev-parse --path-format=absolute --git-common-dir`. The pin in `governance/gsd-version` is 1.24.0.
- link-cycles reads Markdown links, code spans that are only a path with a `/` ending in `.md`, code spans that are only
  a skill name, and any `.claude/skills/<name>` in a line; fenced code is not read, and ADRs, REQUIREMENTS.md and the
  planning history are records whose out-links are not read. Map lines that cite `verify-touched-modules` as the owner of
  a rule (ARCHITECTURE.md:262, CONVENTIONS.md:12 and :141, TESTING.md:58) are uses of an owner and stay.
- Pointers into the map from other artifacts: ADR-0035 line 112 names the rule of CONVENTIONS.md that a command, its
  sealed result and its rejection table share one file. Sibling 261217-kez reported that the spike-findings skill now
  points to CONVENTIONS.md by file and rule name for the rule on `proxyBeanMethods` (CONVENTIONS.md:264-265, two
  occurrences of the setting at the base) and the rule on `!!` (CONVENTIONS.md:155-156). These rules are map-owned and
  stay in CONVENTIONS.md; this item does not edit the spike-findings skill.
- `.planning` and `.claude` are outside the Spotless formatting contract; Prettier is never run on the map documents or on
  `.claude/CLAUDE.md`. The map documents wrap at 120 columns. `docs/adr/` and `governance/*.json` are formatted by
  Spotless (Prettier).

Candidate map lines at the base (re-check every number; the sweeps of Task 3 may add lines):

| Document | Lines | What | Owner named by |
|----------|-------|------|----------------|
| ARCHITECTURE.md | 81 | ADR-0026 type restriction of the criteria axes | the todo |
| ARCHITECTURE.md | 170 | Key Abstractions pattern sentence before the Kotlin example (ADR-0026) | the todo |
| ARCHITECTURE.md | 272-276 | anti-pattern "Shared or wide decision models", Do this instead (ADR-0026) | sweep |
| ARCHITECTURE.md | 260 | test-fixtures constraint (ADR-0010) | the todo, 261216-nei |
| ARCHITECTURE.md | 296-299 | anti-pattern "Production code in testFixtures" (ADR-0010) | sweep |
| ARCHITECTURE.md | 87, 102 | contracts at runtime: a stale ADR-0009 owner and a copy of the ADR-0038 policy | 261216-doc, 261216-gi1 |
| ARCHITECTURE.md | 139, 253, 257, 292-293 | retry placement and the retry chain (ADR-0024) | 261216-k8v |
| CONVENTIONS.md | 21-25, 63, 212, 214-225 | slice file, command file, criteria builder, type restriction, one model per slice, creator choice (ADR-0026); the command-file rule is pointed to by ADR-0035 | sweep |
| CONVENTIONS.md | 398-402 | `**Test fixtures:**` paragraph (ADR-0010) | the todo |
| CONVENTIONS.md | 53 | flat project names and `projectDir` (ADR-0009) | 261216-doc |
| CONVENTIONS.md | 130-135 | detekt rule set (ADR-0035) | 261216-ans |
| CONVENTIONS.md | 169-171 | contracts import only annotations, `compileOnly` (ADR-0038) | 261216-doc |
| CONVENTIONS.md | 193-195 | explicit message names and versions (ADR-0042) | 261216-k8w |
| CONVENTIONS.md | 477-479 | CI policy logic in a tested script (ADR-0040) | 261216-k8z |
| CONVENTIONS.md | 155-156, 264-265 | the `!!` rule and the `proxyBeanMethods` rule, pointed to by the spike-findings skill | 261217-kez (keep) |
| STACK.md | 142 | contracts take Axon `compileOnly` (ADR-0038) | 261216-doc |
| STACK.md | 219-220 | doctor citation (owner now ADR-0034) | 261216-anr |
| TESTING.md | 56, 64, 429, 466-467 | check aggregates, suites, H2, test fixtures (ADR-0010) | the todo, sweep |
| TESTING.md | 307 | contracts carry Axon only `compileOnly` (ADR-0038) | 261216-doc |
| STRUCTURE.md | 45, 272 | stale count and list of tracked skills (ADR-0043) | 261216-k8y |
| STRUCTURE.md | 208 | contracts dependency direction (ADR-0009 D-02) | 261216-doc |
| STRUCTURE.md | 229-230 | where utilities and test helpers live (ADR-0010) | sweep |
| INTEGRATIONS.md | 21-23 | Axon Server environment, among it the update-checker variable that the runtime reference of the spike-findings skill keeps | 261217-kez |
| INTEGRATIONS.md | 139 | governance scripts cite ADR-0003 (governed-list scope now ADR-0041) | 261216-l5e |
| INTEGRATIONS.md | 188-190 | stale list of project skills (ADR-0043) | 261216-k8y |
| ARCHITECTURE.md 88, CONVENTIONS.md 343-345, STRUCTURE.md 220 and 257, CONCERNS.md 11 | | the `UPSTREAM:` marker convention (ADR-0013) | 261217-kf0 leaves these to this item |
| INTEGRATIONS.md 125, CONCERNS.md 145 | | SHA-pinned actions described without an owner (the pin rule moves to ADR-0040 in 261217-kf3) | 261217-kf3 |
| CONCERNS.md | 58 | consequence of `checkTestFixtures` for `:contracts-queries` | sweep |

Each earlier item's SUMMARY in `.planning/quick/<id>-*/` names the owner it moved the rule to; read the row of the item
before converting its line. The siblings' SUMMARYs are in `.planning/quick/261217-<id>-*/`. 261215-i6i left "how a
regenerated map keeps hand-routed rules" to this todo; the skill of Task 1 answers it. A map line that only describes
this repository (a fact or a consequence) stays, and may gain the owner's ID in parentheses where the fact follows from
an owned rule.

Why this item depends on every sibling: 261217-kf1 and 261217-kf4 edit `scripts/doctor.sh` and 261217-kf6 edits
`docs/adr/0004-gsd-configuration.md`, which this item edits too; and the conversion routes every map line to the owner
that holds the rule after the batch, which kez (three skills), kf0 (markers, two skills), kf1 (rules of
`docs/tooling.md`), kf2 (PROJECT.md Key Decisions), kf3 (pin rule to ADR-0040) and kf5 (hook coverage of ADR-0003)
settle. kf1 and kf3 also change the admission procedure of `docs/tooling.md` that Task 1 follows. No sibling depends on
this item, so no cycle arises.
</context>

<planner_contributions>
Rerun on 2026-12-18 for this revision, per the verbatim JSON of the four active planner contributions:

- API Coverage Decision Checkpoint (`workflow.api_coverage_gate: true`): `api-coverage.cjs --json` over the item
  description and the todo, and again over this plan body, returned `detected: false` (exit 1, no signal). The item
  integrates no external API, so no coverage matrix is written.
- Assumption-Delta Architecture Checkpoint (`workflow.assumption_delta` unset, advisory): a quick-batch item has no
  ROADMAP phase, so `assumption-delta.cjs --json` ran over the item description and the todo and returned
  `detected: false`. Over this plan body it fires `pluralization` on "another" (another artifact that points to a map
  line), "second" (the second option of the old checkpoint) and "also" (the mapper agent also self-loads its skills);
  none marks a second case of an identity model, key or abstraction. Decision recorded below.
- Schema Push Detection Gate (`workflow.schema_push_detection` unset): no ORM or schema file is in scope, so no push task
  is injected.
- Security (`workflow.security_enforcement: true`, ASVS level 1, block on high): the `<threat_model>` block below; no
  threat is rated high, so none blocks. No package is installed, so the supply-chain row is accepted.
</planner_contributions>

<assumption_delta_decision>
- Primary noun: the owner of a rule (ADR-0029), unchanged; the map cites it and does not hold a second copy.
- Decision: no-change. The `agent_skills` mapping gains one agent key of the existing shape, and no identity model, key
  or abstraction gains a second case; no invariant test applies to a documentation and configuration change.
</assumption_delta_decision>

<tasks>

<task type="tracer">
  <name>Task 1: The mapper skill end to end: written, tracked, mapped to gsd-codebase-mapper, injected and listed in CLAUDE.md</name>
  <files>.claude/skills/codebase-map-citations/SKILL.md, .gitignore, scripts/doctor.sh, scripts/test-doctor.sh, .planning/config.json, governance/gsd-config-policy.json, .claude/CLAUDE.md</files>
  <precondition>All eight siblings have merged: none of the todos 2026-12-14-make-the-dependency-conflict-resolver-skill-follow-adr-0029.md, 2026-12-14-make-the-spike-findings-skill-follow-adr-0029.md, 2026-12-14-make-the-spring-context-di-reasoning-skill-follow-adr-0029.md, 2026-12-16-cite-owners-for-the-leftover-copies-of-batch-4.md, 2026-12-16-state-the-one-run-reports-every-check-rule-in-adr-0034.md, 2026-12-16-give-the-tooling-page-rules-without-an-owner-an-owner.md, 2026-12-16-make-project-md-key-decisions-and-the-adr-template-cite-owners.md, 2026-12-16-move-the-action-sha-pinning-rule-out-of-adr-0001.md, 2026-12-16-remove-the-reconcile-knowledge-copies-outside-the-skill.md, 2026-12-16-cite-adr-0015-for-the-hook-coverage-in-adr-0003.md and 2026-12-16-add-writing-for-readers-to-the-agent-skills-mapping-of-adr-0004.md is left in .planning/todos/pending/ and each is in .planning/todos/completed/; and the GSD installation of the worktree or of the main checkout reports the version of governance/gsd-version through runtime-identity.</precondition>
  <read_first>
    - docs/tooling.md, section "Adding a project skill" (the merged version; it owns the admission procedure)
    - .claude/skills/writing-for-readers/SKILL.md (the text of the new skill follows it)
    - docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md, sections "The four rules", "Choosing the direction of a link" and "What the check reads"
    - docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md, section "Controls"
    - .gitignore lines 1-40; scripts/doctor.sh, function check_claude_tracking; scripts/test-doctor.sh, the claude-tracking cases
    - the agent_skills object of .planning/config.json and of governance/gsd-config-policy.json
    - scripts/lint.sh, function claude_md_check (how the tools path is found and how node runs under env -i with an empty GSD_HOME)
    - the SUMMARY of 261217-kez (its notes on the pointers of the spike-findings skill into the map)
  </read_first>
  <action>
Record the starting commit for the SUMMARY with `git rev-parse HEAD`, and check the precondition with a loop over the
eleven todo names (each absent from `.planning/todos/pending/` and present in `.planning/todos/completed/`); stop and
report when one is not closed.

Write `.claude/skills/codebase-map-citations/SKILL.md` per D-A, following writing-for-readers for a reader that is a
mapper agent or a session editing the map, and ADR-0029: the skill cites owners by plain ID and restates no rule another
artifact owns. Front matter: `name: codebase-map-citations` and a plain single-line `description` (no folded scalar,
UP-0024) that says what the skill holds (how a document of the codebase map in `.planning/codebase/` is written in this
repository: start from the committed document and cite the owner of a rule instead of restating it) and when to use it
(a gsd-codebase-mapper writing or updating a map document in /gsd-map-codebase, a map document edited by hand, and the
check of a regenerated map's diff). The body, short and in this order:
1. What the map is for and why the skill exists, in a few sentences with IDs only: discuss-phase, the planner and the
   executors read the map (ADR-0004, mapper decision), three documents are the sources of generated sections of
   `.claude/CLAUDE.md` (ADR-0028), the map is regenerated every phase (ADR-0004), and a mapper writes each document from
   its template without reading the committed map or the owners, which brought back copies of owned rules and dropped
   lines routed by hand.
2. Start from the committed document. Before writing a document, read its committed version from git at `HEAD`, because
   the Refresh choice of /gsd-map-codebase deletes the directory before the mappers run. Carry over every line the code
   still bears out: the lines that cite an owner, the rules the map owns, and the lines another artifact points to (a
   `git grep` for the `.planning/codebase/` path outside `.planning/` finds them; ADR-0035 and the spike-findings skill
   point to rules of the conventions document). Change a line where the code changed, add what is new, and drop only
   what the code no longer bears out.
3. Cite, do not restate (ADR-0029, rule 2). The citation form: a line that touches a rule another artifact owns names the
   rule's title, the owner's ID and the check that enforces it where one exists, and keeps this repository's code facts
   (classes, files, checks, line references); it drops the rule's body (conditions, exceptions, steps and reasons). The
   citation sits on the first line of its bullet, because the generator copies only that line into `.claude/CLAUDE.md`
   (ADR-0028). A rule that no other artifact states belongs to the map and stays as written.
4. Find the owner: `git grep` a key phrase in `docs/adr/`, `.claude/skills/`, `docs/`, `.planning/PROJECT.md` and the
   hand-written part of `.claude/CLAUDE.md`; when an ADR says that a rule moved, cite where it is now.
5. Lists of the repository's project skills are mentions (ADR-0029, choosing the direction of a link): cite ADR-0043,
   which owns which skills the repository holds, instead of listing them. A line that uses a rule a skill owns cites that
   skill like any other owner.
Name map documents only by bare file name or by their directory, and put any command that holds a document path in a
fenced block, so link-cycles reads no link from the skill into the map.

Admit the skill as the "Adding a project skill" procedure says. In `.gitignore`, add the new name to the ADR-0043 comment
of the project skills and add its three-line block (the directory, everything in it, its `SKILL.md`) after the last
project skill. In `scripts/doctor.sh` (governed: Edit tool only), add the name to the claude-tracking comment, to the
alternation of the single-`SKILL.md` skills in the allow-list expression and to the list of the fail message; leave the
lines that 261217-kf1 and 261217-kf4 changed alone. In `scripts/test-doctor.sh`, add the name to the loop of the tracked
project skills (D-D).

Map the skill (governed: Edit tool only, never `config-set`): add the key `gsd-codebase-mapper` with the one entry
`.claude/skills/codebase-map-citations` as the last key of `agent_skills`, in `.planning/config.json` and in
`governance/gsd-config-policy.json` alike, then run `mise x -- ./gradlew spotlessApply --console=plain` (it formats the
policy) and check with `git status --short` that only this task's files changed.

Regenerate `.claude/CLAUDE.md` from the worktree root with a plain run of the pinned generator, never `--auto` and never
a file-tool edit of a managed section (ADR-0028). Use `.claude/gsd-core/bin/gsd-tools.cjs` when it exists in the
worktree, otherwise the same path under the main checkout root derived from
`git rev-parse --path-format=absolute --git-common-dir`. Run node as the lint step does, under `env -i` with only `PATH`,
`HOME` and `GSD_HOME` set to a fresh empty directory from mktemp, with the argument `generate-claude-md`. Afterwards
`git status --short` shows only the expected files; revert and report anything else the generator wrote.

Prove the slice end to end with the gates below, then commit the seven files with plain git as
`feat(261217-key): add the codebase-map-citations skill for the codebase mapper`, with the trailer exactly
`Co-Authored-By: Claude Opus 5.5 <noreply@anthropic.com>`. Answer the three review questions of ADR-0029 for the new
skill and keep the answers for the SUMMARY as findings, never as a verdict on clarity; the author reviews the skill text
before the merge (ADR-0043, Confirmation).
  </action>
  <verify>
    <automated>T=.claude/gsd-core/bin/gsd-tools.cjs; [ -f "$T" ] || T="$(dirname "$(git rev-parse --path-format=absolute --git-common-dir)")/.claude/gsd-core/bin/gsd-tools.cjs"; O=$(node "$T" query agent-skills gsd-codebase-mapper) && test "$(printf '%s\n' "$O" | grep -c -x -F -- '- @.claude/skills/codebase-map-citations/SKILL.md')" -ge 1  # [HEAD=0 EXPECT>=1 @827f9df1]</automated>
    <automated>L=$(git ls-files -- .claude/skills/codebase-map-citations) && test "$(printf '%s\n' "$L" | grep -c -x -F .claude/skills/codebase-map-citations/SKILL.md)" -ge 1  # [HEAD=0 EXPECT>=1 @827f9df1]</automated>
    <automated>test "$(grep -c -x 'name: codebase-map-citations' .claude/skills/codebase-map-citations/SKILL.md)" -ge 1  # [HEAD=error:2 EXPECT>=1 @827f9df1]</automated>
    <automated>test "$(awk 'NR==3' .claude/skills/codebase-map-citations/SKILL.md | grep -c -E '^description: [^>|]')" -ge 1  # plain one-line description on line 3 [HEAD=0 EXPECT>=1 @827f9df1]</automated>
    <automated>test "$(awk 'NR==1 || NR==4' .claude/skills/codebase-map-citations/SKILL.md | grep -c -x -e '---')" -ge 2  # front matter closes on line 4 [HEAD=0 EXPECT>=2 @827f9df1]</automated>
    <automated>mise x -- node -e 'const fs=require("fs");const want=JSON.stringify([".claude/skills/codebase-map-citations"]);for(const f of [".planning/config.json","governance/gsd-config-policy.json"]){const got=JSON.stringify((JSON.parse(fs.readFileSync(f,"utf8")).agent_skills||{})["gsd-codebase-mapper"]);if(got!==want){console.error(f+": agent_skills.gsd-codebase-mapper is "+got);process.exit(1)}}'</automated>
    <automated>test "$(grep -c 'codebase-map-citations' scripts/doctor.sh)" -ge 1  # [HEAD=0 EXPECT>=1 @827f9df1]</automated>
    <automated>O=$(DOCTOR_SKIP_GRADLE=1 mise x -- scripts/doctor.sh --ci 2>&1 || true); test "$(printf '%s\n' "$O" | grep -c '^ok  claude-tracking:')" -ge 1  # [HEAD=1 EXPECT>=1 @827f9df1 GUARD MUTATION: tracking the new SKILL.md without its allow-list entry turns the line into a fail line]</automated>
    <automated>mise x -- bash scripts/test-doctor.sh</automated>
    <automated>test "$(grep -c 'codebase-map-citations' .claude/CLAUDE.md)" -ge 1  # [HEAD=0 EXPECT>=1 @827f9df1]</automated>
    <automated>mise x -- ./gradlew checkGsdConfigPolicy spotlessCheck --console=plain</automated>
    <automated>mise x -- scripts/lint.sh claude-md link-cycles</automated>
    <human-check>The author reads the new skill with the review question of ADR-0029 before the pull request merges (ADR-0043, Confirmation); models give findings only.</human-check>
  </verify>
  <done>The skill exists as a tracked single SKILL.md with a plain single-line description; `query agent-skills gsd-codebase-mapper` emits it; both configuration files map it identically and checkGsdConfigPolicy passes; doctor's claude-tracking accepts it and test-doctor passes; the Project Skills table lists it and claude-md and link-cycles pass; the seven files are committed.</done>
</task>

<task type="auto">
  <name>Task 2: Record the per-phase remap and the admission, and make the orchestrating session run the remap</name>
  <files>docs/adr/0004-gsd-configuration.md, docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md, .planning/REQUIREMENTS.md, .claude/skills/orchestrate-gsd/SKILL.md</files>
  <read_first>
    - docs/adr/0004-gsd-configuration.md: front matter, Considered Options, the agent_skills decision as 261217-kf6 left it, the mapper decision, Consequences, More Information and When to revisit (read each range once)
    - docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md (whole file, 134 lines at the base)
    - docs/templates/adr.md, the comment on `date` and update notes
    - .planning/REQUIREMENTS.md lines 212-214 (AIDEV-01 to AIDEV-03)
    - .claude/skills/orchestrate-gsd/SKILL.md, sections "Next-step suggestions" and "Shipping a phase"
  </read_first>
  <action>
ADR-0004, per D-B (the author decision of 2026-12-17, points 1 and 2):
1. In the agent_skills decision, add one sentence after the dated sentence of 2026-12-12 that 261217-kf6 added: on
   2026-12-17 the author added the project's `codebase-map-citations` skill for the codebase mapper. Add a last table row
   after `gsd-doc-writer`: Agent `gsd-codebase-mapper`, Skills "codebase map citations" (plain words, like the other
   project skills of the table), and a Reason that says why the agent needs it (it regenerates the map every phase, and a
   regeneration without it brought back copies of owned rules and dropped lines routed by hand) without saying what the
   skill contains, which ADR-0043 and the skill own.
2. In the mapper decision ("the codebase mapper runs on opus at high effort"), keep the first sentence of the Cost
   paragraph (the cost of one run) and replace the sentence after it, the one about how often maps are refreshed and the
   drift gate, with the decision of 2026-12-17: the map is regenerated with /gsd-map-codebase at the start of every
   phase, after the previous phase merges and before /gsd-discuss-phase, so the cost recurs once per phase and the author
   accepted it; the reasons (the readers of the map named in the Why paragraph above, a phase adds code the map does not
   know, as Phase 4 adds services, and hand edits of the map between remaps produced copies of rules that other artifacts
   own); and that a regenerated document keeps its citations and the lines routed by hand through the skill of the
   agent_skills table.
3. Append three rejected alternatives to Considered Options, numbered 34 to 36, each with the reason it lost, as the
   author weighed them on 2026-12-17: refreshing the map rarely (the earlier decision: discuss-phase and the planner read
   a map that misses recent code, and the hand edits made between remaps became copies); a step of the orchestrating
   session that converts restatements after each remap (it cleans up after generation instead of preventing the copies,
   and it depends on the session remembering it); and accepting the map as a generated summary that names its owners
   (the copies stay and drift whenever an owner changes).
4. Extend the mapper bullet of Consequences with the per-phase cost and the skill that enters every mapper spawn, and the
   mapper bullet of When to revisit with two triggers: when a remap still brings back copies of owned rules although the
   mappers load the skill, and when GSD offers its own way to instruct the mappers or to regenerate a document from its
   committed version.
5. Add an update note as the last bullet of More Information, after the note of 261217-kf6, in the form "Updated on
   <execution day, YYYY-MM-DD> (recorded by quick task 261217-key): ...": the per-phase remap replaced the earlier cadence
   statement of the mapper decision, the mapper loads `codebase-map-citations` through agent_skills, options 34 to 36
   record what the author weighed, and no other decision changed. Set the front matter `date` to the same day. Leave
   `decision-makers` as it is.

ADR-0043, per the decision's point 2: add "and on 2026-12-17 for `codebase-map-citations`" to the first Considered
Options bullet; in "The rule", raise the count in the amendment sentence about AIDEV-02 from five to six; add a bullet
to "The admitted skills" headed with the skill name and 2026-12-17 that says, in the voice of the other bullets, what the
single `SKILL.md` holds, that every gsd-codebase-mapper spawn loads it through agent_skills (ADR-0004), why the project
needs it (the mappers write each document fresh and read neither the committed map nor the owners, the map is
regenerated every phase, and `agent_skills` is the only project-controlled input of a mapper), and that it is the
author's decision of 2026-12-17; add an update note under More Information in the form of ADR-0004's notes ("Updated on
<execution day> (recorded by quick task 261217-key): ...") and set `date` to that day.

`.planning/REQUIREMENTS.md`: add `codebase-map-citations` to the list of named project skills in the AIDEV-02 line, in
the same form as the other names. Check that the AIDEV-03 line names the project skills only as a group and leave it
unchanged if so; report it otherwise.

`.claude/skills/orchestrate-gsd/SKILL.md`, per D-C: add one paragraph to "Next-step suggestions", in the voice of the
skill: after a phase merges, the next step is a full /gsd-map-codebase run (the Refresh choice) committed on the branch
of the next phase before /gsd-discuss-phase, even when a workflow's Next Up block names the discussion; then regenerate
`.claude/CLAUDE.md` (ADR-0028), read the diff of the map against its committed version and fix, in a follow-up commit on
that branch, any line that lost a citation or a line routed by hand or that restates a rule another artifact owns. End
with "Reason: ADR-0004, author decision of 2026-12-17." Name no skill, state no reason beyond the citation, and leave the
front matter unchanged, so the Project Skills table does not change.

Run `mise x -- ./gradlew spotlessApply --console=plain`, check with `git status --short` that only the four files
changed, run the gates below, and commit with plain git as
`docs(261217-key): record the per-phase remap and the codebase-map-citations skill`, with the trailer exactly
`Co-Authored-By: Claude Opus 5.5 <noreply@anthropic.com>`. The pre-commit hook runs Vale and typos; fix a finding in the
text, with no suppression.
  </action>
  <verify>
    <automated>test "$(grep -c 'refreshed rarely' docs/adr/0004-gsd-configuration.md)" -eq 0  # [HEAD=1 EXPECT==0 @827f9df1]</automated>
    <automated>test "$(grep -c '^| `gsd-codebase-mapper`' docs/adr/0004-gsd-configuration.md)" -ge 1  # [HEAD=0 EXPECT>=1 @827f9df1]</automated>
    <automated>test "$(grep -c -E '^3[4-6]\. ' docs/adr/0004-gsd-configuration.md)" -ge 3  # [HEAD=0 EXPECT>=3 @827f9df1]</automated>
    <automated>F=docs/adr/0004-gsd-configuration.md; D=$(sed -n 's/^date: "\(.*\)"$/\1/p' "$F"); test -n "$D" && test "$(awk '/^## More Information$/{m=1;next} m' "$F" | tr '\n' ' ' | tr -s ' ' | grep -c -F "Updated on $D (recorded by quick task 261217-key)")" -ge 1  # [HEAD=0 EXPECT>=1 @827f9df1]</automated>
    <automated>F=docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md; D=$(sed -n 's/^date: "\(.*\)"$/\1/p' "$F"); test -n "$D" && test "$(awk '/^## More Information$/{m=1;next} m' "$F" | tr '\n' ' ' | tr -s ' ' | grep -c -F "Updated on $D (recorded by quick task 261217-key)")" -ge 1  # [HEAD=0 EXPECT>=1 @827f9df1]</automated>
    <automated>test "$(grep -c 'codebase-map-citations' docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md)" -ge 2  # [HEAD=0 EXPECT>=2 @827f9df1]</automated>
    <automated>test "$(grep -E '^- \[ \] \*\*AIDEV-02\*\*' .planning/REQUIREMENTS.md | grep -c 'codebase-map-citations')" -ge 1  # [HEAD=0 EXPECT>=1 @827f9df1]</automated>
    <automated>test "$(grep -c 'gsd-map-codebase' .claude/skills/orchestrate-gsd/SKILL.md)" -ge 1  # [HEAD=0 EXPECT>=1 @827f9df1]</automated>
    <automated>O=$(git show 827f9df1:.claude/skills/orchestrate-gsd/SKILL.md) && test "$(grep -c -x -F -- "$(printf '%s\n' "$O" | sed -n 3p)" .claude/skills/orchestrate-gsd/SKILL.md)" -ge 1  # description line unchanged [HEAD=1 EXPECT>=1 @827f9df1 GUARD MUTATION: any edit of the description line turns it red]</automated>
    <automated>mise x -- ./gradlew spotlessCheck checkAdrs :architecture-rules:architectureTest :code-rules:architectureTest --console=plain</automated>
    <automated>mise x -- scripts/lint.sh vale typos claude-md link-cycles</automated>
  </verify>
  <done>ADR-0004 states the per-phase remap with its reasons and accepted cost in the mapper decision, lists options 34-36, has the gsd-codebase-mapper row, extended consequence and revisit bullets, and a dated update note matching its date; ADR-0043 admits the skill with the date and an update note; AIDEV-02 names the skill; orchestrate-gsd tells the session to remap after a phase merges and before discuss-phase, citing ADR-0004, with an unchanged front matter; Spotless, checkAdrs, both architecture suites and the lint steps pass; the four files are committed.</done>
</task>

<task type="auto">
  <name>Task 3: Convert the map with the skill's citation form, regenerate CLAUDE.md and close the todo</name>
  <files>.planning/codebase/ARCHITECTURE.md, .planning/codebase/CONVENTIONS.md, .planning/codebase/STACK.md, .planning/codebase/TESTING.md, .planning/codebase/STRUCTURE.md, .planning/codebase/INTEGRATIONS.md, .planning/codebase/CONCERNS.md, .claude/CLAUDE.md, .planning/todos/completed/2026-12-14-make-the-codebase-map-follow-adr-0029.md, .planning/todos/pending/2026-12-14-make-the-codebase-map-follow-adr-0029.md, .planning/quick/261217-key-make-the-codebase-map-follow-adr-0029-todo-planning-todos-pe/261217-key-SUMMARY.md</files>
  <read_first>
    - .claude/skills/codebase-map-citations/SKILL.md (Task 1; its citation form and its rules on owners and on lines others point to govern every edit below)
    - the SUMMARY rows of 261216-doc, 261216-k8v, 261216-k8w, 261216-k8z, 261216-ans, 261216-anr, 261216-nei, 261216-k8y and 261216-l5e for their map lines
    - the SUMMARYs of 261217-kez, 261217-kf0 and 261217-kf3 for the owners they settled and the map lines they left here
    - an Outcome note of an earlier closed todo of the ADR-0029 batches in .planning/todos/completed/, for the voice
  </read_first>
  <action>
Apply the skill to the committed map by hand, once, per the decision's point 3. Leave every analysis date, stamp field
and `last_mapped_*` front matter unchanged: this is a routing edit, not a remap. Keep the 120-column wrap and run no
Prettier on `.planning/` or `.claude/CLAUDE.md`.

Method for every candidate line of the context table and for every line the sweeps find (a `git grep -n -e ADR-0026 -e
ADR-0010` in the map, plus a read of each section the table names for sentences that state an ADR-0026 or ADR-0010 rule
without citing it): first check whether another artifact points to the line (`git grep` for the `.planning/codebase/`
path outside `.planning/`); such a line is map-owned and stays, as do the rules on `!!` and `proxyBeanMethods` and the
command-file rule of CONVENTIONS.md. Otherwise search for the owner as the skill says. If another artifact states the
rule, write the citation form. If the line only names an owner that no longer holds the rule, repoint the ID: the
contracts lines to ADR-0038, the doctor citation of STACK.md to ADR-0034, the detekt rule set to ADR-0035, the CI policy
line to ADR-0040, the message-naming line to ADR-0042 and the retry lines to ADR-0024, each as its earlier item's SUMMARY
row says. If no other artifact states the rule, the map owns it and the line stays. Keep the code examples of
ARCHITECTURE.md, the anti-pattern headings and their What-happens lines, and reduce Why-it's-wrong and Do-this-instead
to the owner, the check and the code facts. Keep every edited bullet's citation on its first line.

Specific dispositions, besides the method: ARCHITECTURE.md:81 keeps its title, ADR-0026 and the
`SubscriptionDecision.criteria` fact with its file, and drops the sentence on how each axis is restricted. The
test-fixtures line of TESTING.md becomes the citation form of ADR-0010 with `checkTestFixtures`; the owner search decides
whether the KDoc note on the same bullet stays. The contracts line of TESTING.md cites ADR-0038 and keeps its fact about
reflection. The count and list of tracked skills in STRUCTURE.md and the list of project skills in INTEGRATIONS.md
become a citation of ADR-0043 without naming individual skills. The governance scripts line of INTEGRATIONS.md cites
the owner that the 261216-l5e SUMMARY gives for each part. The Axon Server environment lines of INTEGRATIONS.md follow
the kez SUMMARY for the update-checker variable. The SHA-pin descriptions of INTEGRATIONS.md and CONCERNS.md and the
marker lines that 261217-kf0 left here stay as descriptions and gain the owner's ID where the fact follows from an owned
rule (ADR-0040 for the pins as 261217-kf3 settled, ADR-0013 for the markers).

Work in two commits so that a continuation can resume between them. First ARCHITECTURE.md, CONVENTIONS.md and STACK.md
(the CLAUDE.md sources), then regenerate `.claude/CLAUDE.md` exactly as Task 1 describes, run
`mise x -- scripts/lint.sh claude-md link-cycles`, and commit the four files as
`docs(261217-key): cite the owners in the CLAUDE.md sources of the codebase map`. Then TESTING.md, STRUCTURE.md,
INTEGRATIONS.md and CONCERNS.md. If a sweep finds a restatement in a document outside this plan's files, make no edit
there: record it in the SUMMARY and report it to the orchestrator. Keep a routing list (document and line, what the line
stated, the owner, and the disposition: citation, repointed, or kept with the reason) in the SUMMARY draft as you go, so
that a continuation agent can resume from it. If the context runs low, stop after a commit and report which documents
remain; never shorten the conversion.

Close the todo: `git mv` it from `.planning/todos/pending/` to `.planning/todos/completed/`, then append with the Edit
tool a section headed `## Outcome`, wrapped at 120 columns, in the voice of the other Outcome notes: the execution day
and quick task 261217-key; the author's decision of 2026-12-17 (the per-phase remap, the mapper skill, the conversion by
hand); the citation form now owned by the skill; the records in ADR-0004 and ADR-0043 and the next-step paragraph of
orchestrate-gsd; which documents changed; and the lines kept with the reason. Commit the four documents and both todo
paths with plain git, because a scoped GSD commit drops the staged removal of the pending file (UP-0033), as
`docs(261217-key): cite the owners in the rest of the codebase map and close the todo`, with the trailer exactly
`Co-Authored-By: Claude Opus 5.5 <noreply@anthropic.com>`.

Write the SUMMARY (not committed, D-E) with these sections: `## Decisions` (D-A to D-E as applied, the starting commit
of Task 1 and the date of every record); `## Routing table` (every row of the context table and every row the sweeps
added, with the disposition); `## ADR-0029 review` (the three questions for the new skill, the orchestrate-gsd paragraph
and the map as a whole, as findings, never as a verdict on clarity); `## Notes for the orchestrator` (the governed paths
`.planning/config.json`, `governance/gsd-config-policy.json` and `scripts/doctor.sh`, so the merge hook asks and the
pull request needs the `governance-approved` label; that the author reviews the new skill text before the merge per
ADR-0043; that `.planning/STATE.md` lists this todo with its pending path; any restatement found outside this plan's
files); and `## Verification` (command, result and commit for every gate, per verify-touched-modules section 7). Run
the full `mise x -- scripts/lint.sh` on the final commit (ADR-0036); no Kotlin changed, so Qodana does not apply.
  </action>
  <verify>
    <automated>test "$(grep -c 'Each axis is restricted by' .planning/codebase/ARCHITECTURE.md)" -eq 0  # [HEAD=1 EXPECT==0 @827f9df1]</automated>
    <automated>test "$(grep -c 'Each axis is restricted by' .claude/CLAUDE.md)" -eq 0  # [HEAD=1 EXPECT==0 @827f9df1]</automated>
    <automated>test "$(grep -c 'Code that any `main` needs lives in `main`' .planning/codebase/ARCHITECTURE.md)" -eq 0  # [HEAD=1 EXPECT==0 @827f9df1]</automated>
    <automated>test "$(grep -c 'Code that any `main` needs lives in `main`' .claude/CLAUDE.md)" -eq 0  # [HEAD=1 EXPECT==0 @827f9df1]</automated>
    <automated>test "$(grep -c 'depend on it with a plain project dependency' .planning/codebase/ARCHITECTURE.md)" -eq 0  # [HEAD=1 EXPECT==0 @827f9df1]</automated>
    <automated>test "$(grep -c 'A module whose only code is test fixtures is a' .planning/codebase/CONVENTIONS.md)" -eq 0  # [HEAD=1 EXPECT==0 @827f9df1]</automated>
    <automated>test "$(grep -c 'ADR-0009 D-04' .planning/codebase/ARCHITECTURE.md)" -eq 0  # [HEAD=1 EXPECT==0 @827f9df1]</automated>
    <automated>test "$(grep -c 'ADR-0009 D-04' .claude/CLAUDE.md)" -eq 0  # [HEAD=1 EXPECT==0 @827f9df1]</automated>
    <automated>test "$(grep -c 'ADR-0011' .planning/codebase/STACK.md)" -eq 0  # [HEAD=1 EXPECT==0 @827f9df1]</automated>
    <automated>test "$(grep -c 'Never put code that `main` needs there' .planning/codebase/TESTING.md)" -eq 0  # [HEAD=1 EXPECT==0 @827f9df1]</automated>
    <automated>test "$(grep -c 'three project skills' .planning/codebase/STRUCTURE.md)" -eq 0  # [HEAD=1 EXPECT==0 @827f9df1]</automated>
    <automated>test "$(grep -c 'spike-findings-axon5-dcb-courses' .planning/codebase/INTEGRATIONS.md)" -eq 0  # [HEAD=1 EXPECT==0 @827f9df1]</automated>
    <automated>test "$(grep -c 'spike-findings-axon5-dcb-courses' .planning/codebase/STRUCTURE.md)" -eq 0  # [HEAD=1 EXPECT==0 @827f9df1]</automated>
    <automated>( for p in STACK:ADR-0034 ARCHITECTURE:ADR-0038 CONVENTIONS:ADR-0035 CONVENTIONS:ADR-0038 CONVENTIONS:ADR-0040 CONVENTIONS:ADR-0042 TESTING:ADR-0038 STRUCTURE:ADR-0043 INTEGRATIONS:ADR-0043 INTEGRATIONS:ADR-0040 CONCERNS:ADR-0040; do test "$(grep -c "${p#*:}" ".planning/codebase/${p%%:*}.md")" -ge 1 || { echo "missing ${p#*:} in ${p%%:*}.md"; exit 1; }; done )  # each pair [HEAD=0 EXPECT>=1 @827f9df1]</automated>
    <automated>test "$(grep -c 'proxyBeanMethods = false' .planning/codebase/CONVENTIONS.md)" -ge 1  # [HEAD=2 EXPECT>=1 @827f9df1 GUARD MUTATION: deleting the map-owned rule that the spike-findings skill points to turns it red]</automated>
    <automated>test "$(grep -c 'Never use `!!`' .planning/codebase/CONVENTIONS.md)" -ge 1  # [HEAD=1 EXPECT>=1 @827f9df1 GUARD MUTATION: deleting the map-owned rule that the spike-findings skill points to turns it red]</automated>
    <automated>H=$(git log --format=%H -E --grep='^(feat|docs)\(261217-key\)') && B=$(printf '%s\n' "$H" | sed '/^$/d' | tail -1) && test -n "$B" && D=$(git diff "$B^" HEAD -- .planning/codebase/) && test "$(printf '%s\n' "$D" | grep -c -E '^[-+](\*\*Analysis Date|last_mapped_|<!-- refreshed)')" -eq 0  # stamps unchanged [HEAD=0 EXPECT==0 @827f9df1 GUARD MUTATION: a changed Analysis Date line turns it red]</automated>
    <automated>P=.planning/todos/pending/2026-12-14-make-the-codebase-map-follow-adr-0029.md; test ! -e "$P" && test -z "$(git ls-files -- "$P")"</automated>
    <automated>test "$(grep -c -x '## Outcome' .planning/todos/completed/2026-12-14-make-the-codebase-map-follow-adr-0029.md)" -ge 1  # [HEAD=error:2 EXPECT>=1 @827f9df1]</automated>
    <automated>H=$(git log --format=%H -E --grep='^(feat|docs)\(261217-key\)') && B=$(printf '%s\n' "$H" | sed '/^$/d' | tail -1) && test -n "$B" && G=$(git diff --name-only "$B^" HEAD) && test -z "$(printf '%s\n' "$G" | sed '/^$/d' | grep -v -x -E '\.claude/skills/codebase-map-citations/SKILL\.md|\.gitignore|scripts/doctor\.sh|scripts/test-doctor\.sh|\.planning/config\.json|governance/gsd-config-policy\.json|\.claude/CLAUDE\.md|docs/adr/0004-gsd-configuration\.md|docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists\.md|\.planning/REQUIREMENTS\.md|\.claude/skills/orchestrate-gsd/SKILL\.md|\.planning/codebase/(ARCHITECTURE|CONVENTIONS|STACK|TESTING|STRUCTURE|INTEGRATIONS|CONCERNS)\.md|\.planning/todos/(pending|completed)/2026-12-14-make-the-codebase-map-follow-adr-0029\.md|\.planning/quick/261217-key-[^/]+/261217-key-(PLAN|SUMMARY)\.md')" && ( for f in .claude/skills/codebase-map-citations/SKILL.md .gitignore scripts/doctor.sh scripts/test-doctor.sh .planning/config.json governance/gsd-config-policy.json .claude/CLAUDE.md docs/adr/0004-gsd-configuration.md docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md .planning/REQUIREMENTS.md .claude/skills/orchestrate-gsd/SKILL.md .planning/codebase/ARCHITECTURE.md .planning/codebase/CONVENTIONS.md .planning/codebase/STACK.md .planning/codebase/TESTING.md .planning/codebase/STRUCTURE.md .planning/codebase/INTEGRATIONS.md .planning/codebase/CONCERNS.md .planning/todos/completed/2026-12-14-make-the-codebase-map-follow-adr-0029.md .planning/todos/pending/2026-12-14-make-the-codebase-map-follow-adr-0029.md; do printf '%s\n' "$G" | grep -q -x -F -- "$f" || { echo "declared but unchanged: $f"; exit 1; }; done )  # scope gate: no file outside files_modified and files_deleted changed, and every declared file did (the SUMMARY is committed by the orchestrator)</automated>
    <automated>mise x -- scripts/lint.sh</automated>
  </verify>
  <done>No map document restates an ADR-0026 or ADR-0010 rule; every candidate line cites its current owner or is kept with a recorded reason; the rules other artifacts point to stay; the stamps are unchanged; .claude/CLAUDE.md equals a fresh generate-claude-md run; the todo is in completed/ with one Outcome note; the item's diff is exactly the declared set; the SUMMARY holds the decisions, the routing table, the ADR-0029 review, the notes for the orchestrator and the Verification list; the full lint passes on the final commit.</done>
</task>

</tasks>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| `agent_skills` mapping to every mapper spawn | A mapped skill enters the prompt of every gsd-codebase-mapper run; ADR-0004 calls the mapping a trust boundary |
| codebase map to every session | Three map documents feed the generated sections of `.claude/CLAUDE.md`, which every agent session follows; a wrong or lost rule there changes later work silently |
| executor worktree to governed paths | `.planning/config.json`, `governance/gsd-config-policy.json` and `scripts/doctor.sh` are governed; a change reaches main only through the merge hook and the `governance-approved` label |
| documentation to the public repository | the skill, the ADRs, the map and the closed todo become public on merge |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-261217-key-01 | Tampering | `agent_skills.gsd-codebase-mapper` | medium | mitigate | The entry names one tracked project skill; Task 1 pins both files to exactly that list and runs checkGsdConfigPolicy, so the configuration and the whole-file policy cannot diverge; the governed-path merge hook and the label make the change a reviewed diff |
| T-261217-key-02 | Elevation of privilege | claude-tracking allow-list of `scripts/doctor.sh` | medium | mitigate | The name joins the anchored alternation of single-`SKILL.md` skills; Task 1 runs `scripts/test-doctor.sh`, whose lookalike and extra-file cases fail when the expression admits more than the exact path, and doctor's own run must report ok |
| T-261217-key-03 | Tampering | a converted map line | medium | mitigate | Each line is converted only after an owner search finds the rule elsewhere, a line another artifact points to stays, and the SUMMARY routing table lists every candidate with its owner and disposition, so a lost rule is visible in review |
| T-261217-key-04 | Tampering | generated sections of `.claude/CLAUDE.md` | medium | mitigate | Regenerated only by the pinned generate-claude-md in a plain run under `env -i` with an empty GSD_HOME, never edited by hand; the claude-md lint step compares the sections with a fresh run (Tasks 1 and 3) |
| T-261217-key-05 | Tampering | a later remap | medium | mitigate | Every mapper spawn loads the skill that starts from the committed document and cites owners; the orchestrate-gsd paragraph makes the session read the map diff and fix a lost citation before the push |
| T-261217-key-06 | Repudiation | the author's decision | low | mitigate | The dated sentences and update notes of ADR-0004 and ADR-0043, the Outcome note and the SUMMARY record the decision of 2026-12-17 and who recorded it |
| T-261217-key-07 | Elevation of privilege | edits outside the declared files | low | mitigate | A restatement found outside `files_modified` is reported, not edited; Task 3's scope gate fails on any file outside the declared set and on a declared file that did not change |
| T-261217-key-08 | Information disclosure | skill, ADRs, map, todo, SUMMARY | low | accept | The texts hold names, paths, dates and IDs only; no command output with environment values goes into them; gitleaks runs in the pre-commit hook and in `scripts/lint.sh` |
| T-261217-key-SC | Tampering | package installs | low | accept | The plan installs no npm, pip or cargo package; Prettier runs through Spotless at the catalog version the build already uses |
</threat_model>

<verification>
- Task gates: Task 1's on its commit, Task 2's on its commit, Task 3's on the final commit of the worktree.
- `gsd-tools query agent-skills gsd-codebase-mapper` emits `.claude/skills/codebase-map-citations/SKILL.md`.
- The SUMMARY routing table covers every row of the candidate table and every row the sweeps added.
- `git diff --name-only <parent of the first item commit> HEAD` lists exactly the paths of `files_modified` and
  `files_deleted` (the SUMMARY is committed by the orchestrator).
- No Kotlin or Gradle file changes, so Qodana does not run.
</verification>

<success_criteria>
- Every mapper run receives the new skill, which keeps the committed map's citations and map-owned lines and cites
  owners instead of restating their rules; the skill is admitted like every project skill.
- ADR-0004 records the per-phase remap with reasons, cost, weighed options, revisit triggers and the mapper row; ADR-0043
  and AIDEV-02 record the admission; orchestrate-gsd makes the session run the remap before discuss-phase.
- No map document restates an ADR-0026 or ADR-0010 rule, and every line deferred to this todo cites its current owner or
  is kept with a reason.
- `.claude/CLAUDE.md` matches a fresh generate-claude-md run; claude-md, link-cycles, the config policy, test-doctor and
  the full lint pass; the todo is closed with an Outcome note in the item's last code commit.
</success_criteria>

<output>
Create `.planning/quick/261217-key-make-the-codebase-map-follow-adr-0029-todo-planning-todos-pe/261217-key-SUMMARY.md`
when done
</output>
