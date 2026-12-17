---
phase: quick-261217-key
plan: 01
type: execute
wave: 3
depends_on: ["261217-kf2", "261217-kf3"]
files_modified:
  - .claude/skills/orchestrate-gsd/SKILL.md
  - .planning/codebase/ARCHITECTURE.md
  - .planning/codebase/CONVENTIONS.md
  - .planning/codebase/STACK.md
  - .planning/codebase/TESTING.md
  - .planning/codebase/STRUCTURE.md
  - .planning/codebase/INTEGRATIONS.md
  - .planning/codebase/CONCERNS.md
  - .claude/CLAUDE.md
  - .planning/todos/completed/2026-12-14-make-the-codebase-map-follow-adr-0029.md
files_deleted:
  - .planning/todos/pending/2026-12-14-make-the-codebase-map-follow-adr-0029.md
autonomous: false
requirements: []

must_haves:
  truths:
    - "The author chose how a regenerated codebase map keeps its citations (Task 1), and the choice with its date is recorded in the SUMMARY and in the Outcome note of the closed todo"
    - "No document of .planning/codebase/ restates a rule of ADR-0026 or ADR-0010: each such line names the rule's title, the owner's ID and the enforcing check where one exists, and keeps this repository's code facts (classes, files, checks)"
    - "Every map line that an earlier ADR-0029 item (261216-anr, -ans, -doc, -k8v, -k8w, -k8y, -k8z, -l5e, -nei, 261216-gi1, 261215-i6i) or a sibling of this batch (261217-kf0, 261217-kf3) left to the codebase map now cites its current owner or is listed in the SUMMARY as kept, with the reason; none is left without an owner"
    - "A session that runs /gsd-map-codebase loads orchestrate-gsd (its description names the workflow) and finds the step that restores what the map owns, turns restatements into citations and regenerates .claude/CLAUDE.md before the push"
    - "The generated sections of .claude/CLAUDE.md equal a fresh generate-claude-md run, link-cycles finds no cycle, and the full mise x -- scripts/lint.sh passes on the final commit"
  artifacts:
    - path: ".claude/skills/orchestrate-gsd/SKILL.md"
      provides: "the codebase-map step for /gsd-map-codebase, with the citation form the author approved, and a description that names the workflow"
      contains: "gsd-map-codebase"
    - path: ".planning/codebase/ARCHITECTURE.md"
      provides: "citations of ADR-0026, ADR-0010, ADR-0038 and ADR-0024 with the code facts of this repository"
      contains: "ADR-0038"
    - path: ".planning/codebase/CONVENTIONS.md"
      provides: "citations of ADR-0026, ADR-0010, ADR-0035, ADR-0038, ADR-0040 and ADR-0042"
      contains: "ADR-0035"
    - path: ".planning/codebase/STACK.md"
      provides: "the doctor citation repointed to ADR-0034 and the contracts dependency line as a citation of ADR-0038"
      contains: "ADR-0034"
    - path: ".planning/codebase/TESTING.md"
      provides: "citations of ADR-0010 and ADR-0038"
      contains: "ADR-0010"
    - path: ".planning/codebase/STRUCTURE.md"
      provides: "the tracked .claude content and the module boundaries as citations of ADR-0043 and ADR-0010"
      contains: "ADR-0043"
    - path: ".planning/codebase/INTEGRATIONS.md"
      provides: "the project skills as a citation of ADR-0043 and the governance scripts with their current owner"
      contains: "ADR-0043"
    - path: ".claude/CLAUDE.md"
      provides: "generated Project Skills, Conventions, Technology Stack and Architecture sections regenerated from the edited sources"
    - path: ".planning/todos/completed/2026-12-14-make-the-codebase-map-follow-adr-0029.md"
      provides: "the closed todo with an Outcome note"
      contains: "## Outcome"
  key_links:
    - from: ".claude/skills/orchestrate-gsd/SKILL.md"
      to: ".planning/codebase/ARCHITECTURE.md"
      via: "the codebase-map step runs after the commit_codebase_map step of /gsd-map-codebase and checks every regenerated document of .planning/codebase/"
      pattern: "gsd-map-codebase"
    - from: ".planning/codebase/ARCHITECTURE.md"
      to: ".claude/CLAUDE.md"
      via: "generate-claude-md copies headings and the first line of every '- ' bullet into the Architecture section (ADR-0028)"
    - from: ".planning/codebase/CONVENTIONS.md"
      to: ".claude/CLAUDE.md"
      via: "generate-claude-md copies headings and the first line of every '- ' bullet into the Conventions section"
    - from: ".claude/skills/orchestrate-gsd/SKILL.md"
      to: ".claude/CLAUDE.md"
      via: "the skill description becomes the orchestrate-gsd row of the generated Project Skills table"
      pattern: "orchestrate-gsd.*gsd-map-codebase"
---

<objective>
Make the codebase map follow ADR-0029, following the solution of the todo
`.planning/todos/pending/2026-12-14-make-the-codebase-map-follow-adr-0029.md`: first the author decides how a map that
/gsd-map-codebase regenerates keeps its citations (Task 1), then the map's restatements of ADR-0026 and ADR-0010, and
the map lines that earlier ADR-0029 items left to this todo, become citations of their owners; `.claude/CLAUDE.md` is
regenerated and the todo is closed.

Purpose: the codebase map is the source of three generated sections of `.claude/CLAUDE.md`, which every session reads.
A rule copied there from an ADR drifts when the ADR changes (ADR-0029, rule 2). Converting the lines by hand is not
enough: the mappers write each document fresh from its template and read neither the committed map nor the owners, so
the next regeneration would bring the copies back. The fix therefore has two parts, the conversion and the step that
keeps it.

Output: the codebase-map step in `.claude/skills/orchestrate-gsd/SKILL.md` (for the recommended option), the edited
documents of `.planning/codebase/`, a regenerated `.claude/CLAUDE.md`, the closed todo, and
`261217-key-SUMMARY.md` with a routing table of every candidate line.
</objective>

<execution_context>
@.claude/gsd-core/workflows/execute-plan.md
@.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/todos/pending/2026-12-14-make-the-codebase-map-follow-adr-0029.md
@docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md
@docs/adr/0028-generated-claude-md-sections.md
@docs/adr/0026-one-narrow-decision-model-per-slice.md
@docs/adr/0010-test-levels-as-jvm-test-suites.md
@.claude/skills/orchestrate-gsd/SKILL.md
@.claude/skills/writing-for-readers/SKILL.md
@.claude/skills/verify-touched-modules/SKILL.md

Facts established at planning time (base 714f74af; the item runs after 261217-kf2, so the executor re-checks them):

- The mappers of /gsd-map-codebase (`.claude/agents/gsd-codebase-mapper.md`) write every document fresh from a template
  and do not read the existing map. The workflow (`.claude/gsd-core/workflows/map-codebase.md`) ends with
  `stamp_codebase_map`, `scan_for_secrets` and `commit_codebase_map`; it neither regenerates `.claude/CLAUDE.md` nor
  offers a capability hook. The only project-controlled input to a mapper is the `agent_skills.gsd-codebase-mapper`
  list of `.planning/config.json`, which has no entry; `gsd-tools query agent-skills gsd-codebase-mapper` emits the
  configured skills into the mapper prompt (checked at planning time in a scratch project). The codebase-drift gate is
  at its default (warn): `.planning/config.json` sets nothing for it, so a remap always starts from /gsd-map-codebase.
- generate-claude-md copies from CONVENTIONS.md, STACK.md and ARCHITECTURE.md only `##`/`###` headings and the first
  line of every `- ` bullet (STACK.md also tables); continuation lines and `**Label:**` paragraphs never reach
  `.claude/CLAUDE.md`. The Project Skills table copies each skill's `description`. TESTING.md, STRUCTURE.md,
  INTEGRATIONS.md and CONCERNS.md feed no generated section.
- `mise x -- scripts/lint.sh claude-md link-cycles` passes at the base; link-cycles reports "117 dependencies from 199
  links between 78 artifacts, no cycle". link-cycles reads Markdown links, code-span paths that contain `/` and end in
  `.md`, and skill names. INTEGRATIONS.md:189 and STRUCTURE.md:272 name project skills today. ADR text is a record at
  the bottom of the graph, so a plain `ADR-NNNN` citation adds no edge.
- In an agent worktree `.claude/gsd-core/` does not exist (git-ignored); the claude-md step of `scripts/lint.sh`
  (`claude_md_check`) then uses the GSD of the main checkout, found through
  `git rev-parse --path-format=absolute --git-common-dir`.
- `.planning` and `.claude` are outside the Spotless formatting contract; Prettier is never run on the map documents or
  on `.claude/CLAUDE.md`. The map documents wrap at 120 columns.
- No path of `files_modified` is in `governance/governed-paths.txt` (its `.claude` and `.planning` entries are
  `.claude/settings.json` and `.planning/config.json`), and ADR-0043 states that no project skill is a governed path.
- ADR-0043 lists the admitted project skills by name and date, so it is the owner of which skills the repository holds.

Candidate lines at the base (re-check every number; the sweeps in Tasks 2 and 3 may add lines):

| Document | Lines | What | Owner named by |
|----------|-------|------|----------------|
| ARCHITECTURE.md | 81 | ADR-0026 type restriction of the criteria axes | the todo |
| ARCHITECTURE.md | 170 | Key Abstractions pattern sentence before the Kotlin example (ADR-0026) | the todo |
| ARCHITECTURE.md | 272-276 | anti-pattern "Shared or wide decision models", Do this instead (ADR-0026) | sweep |
| ARCHITECTURE.md | 260 | test-fixtures constraint (ADR-0010) | the todo, 261216-nei |
| ARCHITECTURE.md | 296-299 | anti-pattern "Production code in testFixtures" (ADR-0010) | sweep |
| ARCHITECTURE.md | 87, 102 | contracts at runtime: stale ADR-0009 owner, copy of the ADR-0038 policy | 261216-doc, 261216-gi1 |
| ARCHITECTURE.md | 139, 253, 257, 292-293 | retry placement and the retry chain (ADR-0024) | 261216-k8v |
| CONVENTIONS.md | 21-25, 63, 212, 214-225 | slice file, criteria builder, type restriction, one model per slice, creator choice (ADR-0026) | sweep |
| CONVENTIONS.md | 398-402 | `**Test fixtures:**` paragraph (ADR-0010) | the todo |
| CONVENTIONS.md | 53 | flat project names and `projectDir` (ADR-0009) | 261216-doc |
| CONVENTIONS.md | 130-135 | detekt rule set (ADR-0035) | 261216-ans |
| CONVENTIONS.md | 169-171 | contracts import only annotations, `compileOnly` (ADR-0038) | 261216-doc |
| CONVENTIONS.md | 193-195 | explicit message names and versions (ADR-0042) | 261216-k8w |
| CONVENTIONS.md | 477-479 | CI policy logic in a tested script (ADR-0040) | 261216-k8z |
| STACK.md | 142 | contracts take Axon `compileOnly` (ADR-0038) | 261216-doc |
| STACK.md | 219-220 | doctor citation (owner now ADR-0034) | 261216-anr |
| TESTING.md | 56, 64, 429, 466-467 | check aggregates, suites, H2, test fixtures (ADR-0010) | the todo, sweep |
| TESTING.md | 307 | contracts carry Axon only `compileOnly` (ADR-0038) | 261216-doc |
| STRUCTURE.md | 45, 272 | stale count and list of tracked skills (ADR-0043) | 261216-k8y |
| STRUCTURE.md | 208 | contracts dependency direction (ADR-0009 D-02) | 261216-doc |
| STRUCTURE.md | 229-230 | where utilities and test helpers live (ADR-0010) | sweep |
| INTEGRATIONS.md | 139 | governance scripts cite ADR-0003 (governed-list scope now ADR-0041) | 261216-l5e |
| INTEGRATIONS.md | 188-190 | stale list of project skills (ADR-0043) | 261216-k8y |
| ARCHITECTURE.md 88, CONVENTIONS.md 343-345, STRUCTURE.md 220 and 257, CONCERNS.md 11 | | the `UPSTREAM:` marker convention (ADR-0013) | 261217-kf0 leaves these to this item |
| INTEGRATIONS.md 125, CONCERNS.md 145 | | SHA-pinned actions described without an owner (the pin rule moves to ADR-0040 in 261217-kf3) | 261217-kf3 |
| CONCERNS.md | 58 | consequence of `checkTestFixtures` for `:contracts-queries` | sweep |

Each earlier item's SUMMARY in `.planning/quick/<id>-*/` names the owner it moved the rule to; read the row of the
item before converting its line. The siblings 261217-kf0 and 261217-kf3 run before this item (kf3 through
`depends_on`, because the owner of the pin rule changes there); read their SUMMARYs in the batch directory
`.planning/quick/261217-kf0-*/` and `.planning/quick/261217-kf3-*/` for the owner they settled. 261215-i6i left "how a
regenerated map keeps hand-routed rules" to this todo, which the codebase-map step answers. A map line that only
describes this repository (a fact or a consequence) stays, and may gain the owner's ID in parentheses where the fact
follows from an owned rule.

Planner contributions (plan:pre), recorded per detector:

- API coverage checkpoint (`workflow.api_coverage_gate` true): the detector run on the item scope returned
  `detected: false` with no signals. The checkpoint does not fire; no COVERAGE.md.
- Assumption delta: `workflow.assumption_delta` is not set and a quick item has no phase section, so it does not fire.
- Schema push gate: `workflow.schema_push_detection` is not set and no ORM or schema file is touched, so it does not
  fire.
- Security: `security_enforcement` true, ASVS level 1, block on high. The threat model is below; there are no package
  installs, so no supply-chain threat row.
</context>

<tasks>

<task type="checkpoint:decision" gate="blocking-human">
  <name>Task 1: The author decides how a regenerated codebase map keeps its citations</name>
  <decision>How does the codebase map cite an ADR instead of restating its rule, so that a map that /gsd-map-codebase regenerates keeps the citation? This is the decision the todo's solution reserves for the author.</decision>
  <context>
Present this to the author in this order, as a story from what the author knows to what is new (writing-for-readers):

1. What the map is. `.planning/codebase/` holds seven documents that /gsd-map-codebase writes. Three of them
   (ARCHITECTURE, CONVENTIONS, STACK) are the sources of the generated sections of `.claude/CLAUDE.md` (ADR-0028), so
   every session reads their bullet heads.
2. What goes wrong. Some map lines restate rules that an ADR owns: ARCHITECTURE.md:81 and :170 the ADR-0026 type
   restriction of criteria, ARCHITECTURE.md:260 and CONVENTIONS.md:398-402 the ADR-0010 test-fixtures rule. The
   ADR-0029 items of 2026-12-15 and 2026-12-16 left about twenty more map lines to this todo: stale owners such as the
   doctor and contracts citations, and copies of ADR-0024, ADR-0035, ADR-0038, ADR-0040, ADR-0042 and ADR-0043 rules.
3. Why a hand fix does not last. The mappers write each document fresh from its template. They read neither the
   committed map nor the ADRs, so the next remap brings the copies back and drops the rules that hand routing gave the
   map. GSD offers one way to instruct the mappers: the `agent_skills.gsd-codebase-mapper` list in
   `.planning/config.json`, which injects named project skills into every mapper prompt. The workflow has no other
   hook, and the drift gate is at its default warn, so every remap starts from a /gsd-map-codebase run in the
   orchestrating session.
4. The citation form, which applies to every option that keeps citations: a map line that touches a rule another
   artifact owns names the rule's title, the owner's ID and the check that enforces it, and keeps this repository's
   code facts (classes, files, checks, line references). It drops the rule's body: conditions, exceptions, steps and
   reasons. The citation sits on the first line of its bullet, so the generated CLAUDE.md sections carry it. A rule
   that no other artifact states belongs to the map and stays as it is.
5. The options below, with the recommendation and why.
  </context>
  <options>
    <option id="option-c">
      <name>A codebase-map step in the orchestrate-gsd skill (recommended)</name>
      <pros>The smallest change that fully meets the goal: one section and a phrase in the description of an existing skill, plus the map edits. The session that runs a remap must already regenerate .claude/CLAUDE.md in the same change (ADR-0028), so the step joins work that has to happen anyway. The fix lands on the remap's own branch before the push, so main never holds the copies. No governed path, no new skill admission, no overlap with the sibling items of the batch.</pros>
      <cons>It cleans up after generation instead of preventing the copies at creation, which ADR-0029's driver prefers. It relies on the session loading the skill, which its description makes likely but not mechanical. The session diffs the regenerated map against the version before the run to find the rules the mappers dropped.</cons>
    </option>
    <option id="option-a">
      <name>A mapper instruction: a new project skill mapped through agent_skills.gsd-codebase-mapper</name>
      <pros>Every mapper run receives the instruction mechanically, so copies are avoided at creation; the skill could also tell the mappers to start from the committed document.</pros>
      <cons>A new project skill needs an ADR-0043 admission and about nine more files, five of them governed (.gitignore, scripts/doctor.sh, scripts/test-doctor.sh, .planning/config.json, governance/gsd-config-policy.json), plus the mapping table of ADR-0004 and the AIDEV lines of REQUIREMENTS.md. It overlaps sibling items 261217-kf1 and 261217-kf4 (scripts/doctor.sh) and 261217-kf6 (ADR-0004, .planning/config.json). A mapper still cannot be forced to follow the skill, so the orchestrating session still checks the diff and regenerates CLAUDE.md, which is option C on top. This plan stops and the item is re-planned.</cons>
    </option>
    <option id="option-b">
      <name>Accept the map as a generated summary that names its owner (amend ADR-0029)</name>
      <pros>The least work: no conversion and no new step.</pros>
      <cons>The copies stay and drift whenever an owner changes; the earlier ADR-0029 items already found about twenty such map lines, several of them with stale owners. It contradicts the batch item, which asks for citations. This plan stops and the item is re-planned.</cons>
    </option>
  </options>
  <resume-signal>Reply option-c, option-a or option-b, optionally with a change to the citation form. On option-c the continuation agent runs Tasks 2 and 3 with the answer, its date and any change to the citation form. On option-a or option-b the executor makes no edit and returns; the orchestrator re-plans this item with the answer.</resume-signal>
</task>

<task type="tracer">
  <name>Task 2: One refresh path end to end: the codebase-map step, the three CLAUDE.md sources and the regenerated CLAUDE.md</name>
  <files>.claude/skills/orchestrate-gsd/SKILL.md, .planning/codebase/ARCHITECTURE.md, .planning/codebase/CONVENTIONS.md, .planning/codebase/STACK.md, .claude/CLAUDE.md</files>
  <precondition>Task 1 has an answer naming option-c, and the GSD installation of the worktree or of the main checkout reports the version pinned in governance/gsd-version (the claude-md step of scripts/lint.sh checks this through runtime-identity).</precondition>
  <read_first>
    - .claude/skills/orchestrate-gsd/SKILL.md (the voice of its sections: a rule, then a Reason line with the record and the author decision date)
    - .claude/skills/writing-for-readers/SKILL.md
    - docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md (the four rules and the review question)
    - .claude/gsd-core/workflows/map-codebase.md, steps stamp_codebase_map to commit_codebase_map
    - scripts/lint.sh, function claude_md_check (how the tools path is found and how node runs under env -i with an empty GSD_HOME)
    - the SUMMARY rows of 261216-doc, 261216-k8v, 261216-k8w, 261216-k8z, 261216-ans, 261216-anr and 261216-nei for their map lines
  </read_first>
  <action>
Record the answer of Task 1 for the SUMMARY: the option, the date and any change the author made to the citation form.
Use the citation form as the author approved it everywhere below.

Write the codebase-map step into `.claude/skills/orchestrate-gsd/SKILL.md` as a new section in the voice of the others,
placed where it reads naturally among the workflow sections (for example before Next-step suggestions). It says what
the orchestrating session does after the commit_codebase_map step of /gsd-map-codebase and before the branch is
pushed: compare every regenerated document of `.planning/codebase/` with its version before the run; restore each rule
the map owns that the mappers dropped, when the code still bears it out; apply the review question of ADR-0029 to
each rule the map states and turn every rule that another artifact owns into the approved citation form; regenerate
`.claude/CLAUDE.md` (ADR-0028) and run the claude-md and link-cycles steps of `scripts/lint.sh`; commit the result on
the same branch. State the citation form itself in the section, because the skill becomes its owner. End with a Reason
line: the mappers write each document fresh and read neither the committed map nor the owners, so a regeneration
drops the citations (the todo of 2026-12-14), with the author decision date from Task 1. Name the map documents by
their directory, never as a code-span path of a single `.md` document, so link-cycles gains no edge from the skill to
a map document. Add to the single-line `description` that the skill is for running /gsd-map-codebase, in the style of
its other use cases. Follow writing-for-readers.

Trace one line through every layer first: convert ARCHITECTURE.md:81 to the citation form (keep the title, ADR-0026
and the `SubscriptionDecision.criteria` fact with its file; drop the sentence on how each axis is restricted), then
regenerate `.claude/CLAUDE.md` and run `mise x -- scripts/lint.sh claude-md link-cycles`. Regenerate from the worktree
root with a plain run of the pinned generator, never `--auto` and never a file-tool edit of the file (ADR-0028; the
deny hook refuses edits inside managed sections). Use `.claude/gsd-core/bin/gsd-tools.cjs` when it exists in the
worktree, otherwise the same path under the main checkout root derived from
`git rev-parse --path-format=absolute --git-common-dir`. Run node as the lint step does, under `env -i` with only
`PATH`, `HOME` and `GSD_HOME` set to a fresh empty directory from mktemp, with the argument `generate-claude-md`.
Afterwards `git status --short` shows only the expected files; revert and report anything else the generator wrote.

Then expand over the three CLAUDE.md sources, ARCHITECTURE.md, CONVENTIONS.md and STACK.md, line by line through the
candidate table of the context and a sweep: `git grep -n -e ADR-0026 -e ADR-0010` in the three documents, plus a read
of each section the table names for sentences that state an ADR-0026 or ADR-0010 rule without citing it. For every
candidate line decide with one method. Search for the owner (`git grep` of a key phrase in `docs/adr/`,
`.claude/skills/`, `docs/`, `.planning/PROJECT.md` and the hand-written sections of `.claude/CLAUDE.md`). If another
artifact states the rule, write the citation form. If the line only names an owner that no longer holds the rule,
repoint the ID: the contracts lines to ADR-0038, the doctor line to ADR-0034, the detekt rule set to ADR-0035, the CI
policy line to ADR-0040, the message-naming line to ADR-0042 and the retry lines to ADR-0024, each as its earlier
item's SUMMARY row says. If no other artifact states the rule, the map owns it and the line stays. Keep the code
examples of ARCHITECTURE.md (they are code facts), keep the anti-pattern headings and their What-happens lines, and
reduce Why-it's-wrong and Do-this-instead to the owner, the check and the code facts. Keep every edited bullet's
citation on its first line. Leave the map's analysis dates and stamp fields unchanged: this is a routing edit, not a
remap. Keep the 120-column wrap and run no Prettier.

Keep a working list of routing rows for the SUMMARY (document and line, what the line stated, the owner, and the
disposition: citation, repointed or kept with the reason). Regenerate `.claude/CLAUDE.md` once more after the last
edit, run `mise x -- scripts/lint.sh claude-md link-cycles`, and commit the five files with a docs(quick-261217-key)
message whose trailer is exactly `Co-Authored-By: Claude Opus 5.5 <noreply@anthropic.com>`.
  </action>
  <verify>
    <automated>mise x -- scripts/lint.sh claude-md link-cycles</automated>
    <automated>test "$(grep -c 'gsd-map-codebase' .claude/skills/orchestrate-gsd/SKILL.md)" -ge 2  # [HEAD=0 EXPECT>=2]</automated>
    <automated>test "$(sed -n 3p .claude/skills/orchestrate-gsd/SKILL.md | grep -c 'gsd-map-codebase')" -eq 1  # description line [HEAD=0 EXPECT==1]</automated>
    <automated>test "$(grep -c 'orchestrate-gsd.*gsd-map-codebase' .claude/CLAUDE.md)" -eq 1  # [HEAD=0 EXPECT==1]</automated>
    <automated>test "$(grep -c 'Each axis is restricted by' .planning/codebase/ARCHITECTURE.md)" -eq 0  # [HEAD=1 EXPECT==0]</automated>
    <automated>test "$(grep -c 'Each axis is restricted by' .claude/CLAUDE.md)" -eq 0  # [HEAD=1 EXPECT==0]</automated>
    <automated>test "$(grep -c 'Code that any `main` needs lives in `main`' .planning/codebase/ARCHITECTURE.md)" -eq 0  # [HEAD=1 EXPECT==0]</automated>
    <automated>test "$(grep -c 'Code that any `main` needs lives in `main`' .claude/CLAUDE.md)" -eq 0  # [HEAD=1 EXPECT==0]</automated>
    <automated>test "$(grep -c 'depend on it with a plain project dependency' .planning/codebase/ARCHITECTURE.md)" -eq 0  # [HEAD=1 EXPECT==0]</automated>
    <automated>test "$(grep -c 'A module whose only code is test fixtures is a' .planning/codebase/CONVENTIONS.md)" -eq 0  # [HEAD=1 EXPECT==0]</automated>
    <automated>test "$(grep -c 'ADR-0009 D-04' .planning/codebase/ARCHITECTURE.md)" -eq 0  # [HEAD=1 EXPECT==0]</automated>
    <automated>test "$(grep -c 'ADR-0009 D-04' .claude/CLAUDE.md)" -eq 0  # [HEAD=1 EXPECT==0]</automated>
    <automated>test "$(grep -c 'ADR-0011' .planning/codebase/STACK.md)" -eq 0  # [HEAD=1 EXPECT==0]</automated>
    <automated>test "$(grep -c 'ADR-0038' .planning/codebase/ARCHITECTURE.md)" -ge 1  # [HEAD=0 EXPECT>=1]</automated>
    <automated>test "$(grep -c 'ADR-0034' .planning/codebase/STACK.md)" -ge 1  # [HEAD=0 EXPECT>=1]</automated>
    <automated>for adr in ADR-0035 ADR-0038 ADR-0040 ADR-0042; do test "$(grep -c "$adr" .planning/codebase/CONVENTIONS.md)" -ge 1 || echo "missing $adr"; done  # each [HEAD=0 EXPECT>=1], no output expected</automated>
  </verify>
  <done>The skill names /gsd-map-codebase in its description and holds the codebase-map step with the approved citation form; ARCHITECTURE.md, CONVENTIONS.md and STACK.md cite the owners of every candidate line or keep the line with a recorded reason; .claude/CLAUDE.md equals a fresh generate-claude-md run; claude-md and link-cycles pass; the five files are committed.</done>
</task>

<task type="auto">
  <name>Task 3: The other map documents cite their owners, and the todo closes</name>
  <files>.planning/codebase/TESTING.md, .planning/codebase/STRUCTURE.md, .planning/codebase/INTEGRATIONS.md, .planning/codebase/CONCERNS.md, .planning/todos/completed/2026-12-14-make-the-codebase-map-follow-adr-0029.md, .planning/todos/pending/2026-12-14-make-the-codebase-map-follow-adr-0029.md</files>
  <read_first>
    - the SUMMARY rows of 261216-doc, 261216-k8y and 261216-l5e for their map lines (l5e says which governance citation moved to ADR-0041)
    - docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md (the admitted skills)
    - an Outcome note of an earlier closed todo of the ADR-0029 batches in .planning/todos/completed/, for the voice
  </read_first>
  <action>
Apply the method of Task 2 to TESTING.md, STRUCTURE.md, INTEGRATIONS.md and CONCERNS.md, through their rows of the
candidate table and the same sweep for ADR-0026 and ADR-0010 restatements. The test-fixtures line of TESTING.md becomes the citation
form of ADR-0010 with `checkTestFixtures`; whether the KDoc note on the same bullet stays is decided by the owner
search. The contracts line of TESTING.md cites ADR-0038 and keeps its fact about reflection. The stale count and list
of tracked skills in STRUCTURE.md and the stale list of project skills in INTEGRATIONS.md become a citation of ADR-0043
as the owner of which skills the repository holds, without naming individual skills (no link-cycles edge, and no list
to go stale again). The governance scripts line of INTEGRATIONS.md cites the owner that the 261216-l5e SUMMARY gives
for each part. The SHA-pin descriptions of INTEGRATIONS.md and CONCERNS.md and the marker lines that 261217-kf0 left
here follow the fact rule of the context: they stay as descriptions and gain the owner's ID where the fact follows
from an owned rule (ADR-0040 for the pins once 261217-kf3 has moved the rule there, ADR-0013 for the markers). If the
sweep finds a restatement in a document outside this plan's files, make no edit there: record it in the SUMMARY and
report it to the orchestrator as an open item before finishing.

Close the todo: from the worktree root run `gsd_run query todo complete 2026-12-14-make-the-codebase-map-follow-adr-0029.md`,
then append with the Edit tool a section headed `## Outcome` to the completed file, wrapped at 120 columns, in the
voice of the other Outcome notes: 2026-12-17, quick task 261217-key; the option the author chose and its date; the
citation form; that orchestrate-gsd now holds the codebase-map step; which documents changed; and the lines kept with
the reason. Commit the changed documents and both todo paths with plain git, because a scoped GSD commit drops the
staged removal of the pending file (UP-0033), with a docs(quick-261217-key) message and the trailer
`Co-Authored-By: Claude Opus 5.5 <noreply@anthropic.com>`.

Write the SUMMARY with the full routing table of Tasks 2 and 3 (document and line, what it stated, the owner, the
disposition) and with the answers to the three review questions of ADR-0029 for the orchestrate-gsd section and for
the map as a whole. Run the full `mise x -- scripts/lint.sh` on the final commit (ADR-0036); no Kotlin changed, so
Qodana does not apply. The orchestrator updates `.planning/STATE.md`.
  </action>
  <verify>
    <automated>mise x -- scripts/lint.sh</automated>
    <automated>test "$(grep -c 'Never put code that `main` needs there' .planning/codebase/TESTING.md)" -eq 0  # [HEAD=1 EXPECT==0]</automated>
    <automated>test "$(grep -c 'three project skills' .planning/codebase/STRUCTURE.md)" -eq 0  # [HEAD=1 EXPECT==0]</automated>
    <automated>test "$(grep -c 'ADR-0038' .planning/codebase/TESTING.md)" -ge 1  # [HEAD=0 EXPECT>=1]</automated>
    <automated>test "$(grep -c 'ADR-0043' .planning/codebase/STRUCTURE.md)" -ge 1  # [HEAD=0 EXPECT>=1]</automated>
    <automated>test "$(grep -c 'ADR-0043' .planning/codebase/INTEGRATIONS.md)" -ge 1  # [HEAD=0 EXPECT>=1]</automated>
    <automated>test -f .planning/todos/completed/2026-12-14-make-the-codebase-map-follow-adr-0029.md</automated>
    <automated>test ! -e .planning/todos/pending/2026-12-14-make-the-codebase-map-follow-adr-0029.md</automated>
    <automated>test "$(grep -c '^## Outcome' .planning/todos/completed/2026-12-14-make-the-codebase-map-follow-adr-0029.md)" -eq 1  # [HEAD=0 EXPECT==1]</automated>
  </verify>
  <done>TESTING.md, STRUCTURE.md, INTEGRATIONS.md and CONCERNS.md cite the owners of every candidate line or keep it with a recorded reason; the todo is in .planning/todos/completed/ with an Outcome note; the SUMMARY holds the routing table and the review answers; the full lint passes on the final commit.</done>
</task>

</tasks>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| codebase map to every session | Three map documents feed the generated sections of `.claude/CLAUDE.md`, which every agent session follows; a wrong or lost rule there changes later work silently |
| GSD regeneration to the committed map | /gsd-map-codebase rewrites the map without reading it, so hand-made citations cross this boundary only through the new step |
| batch item to the merged main branch | 261217-kf2 also regenerates `.claude/CLAUDE.md`; this item runs after it |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-261217-key-01 | Tampering | a converted map line | medium | mitigate | Each line is converted only after an owner search finds the rule in another artifact; a rule the map owns stays; the SUMMARY routing table lists every candidate with its owner and disposition, so a lost rule is visible in review |
| T-261217-key-02 | Tampering | generated sections of `.claude/CLAUDE.md` | medium | mitigate | Regenerated only by the pinned generate-claude-md in a plain run under `env -i` with an empty GSD_HOME, never edited by hand; the claude-md lint step compares the sections with a fresh run (Tasks 2-3) |
| T-261217-key-03 | Repudiation | the author's decision | low | mitigate | Task 1 is a blocking-human checkpoint with no auto_select; the answer and its date go into the SUMMARY, the Outcome note and the Reason line of the skill section |
| T-261217-key-04 | Denial of service | link-cycles gate | low | mitigate | The skill names map documents only by directory and the map names no skills; link-cycles runs after every regeneration |
| T-261217-key-05 | Tampering | a later remap | medium | mitigate | The codebase-map step of orchestrate-gsd restores dropped rules and re-applies the citation form before the push; the description names /gsd-map-codebase so the session loads it |
| T-261217-key-06 | Elevation of privilege | edits outside the declared files | low | mitigate | A restatement found outside `files_modified` is reported, not edited; `git status --short` is checked after each generator run |
</threat_model>

<verification>
- Every automated gate of Tasks 2 and 3 passes on the committed tree of the worktree.
- `git diff --name-only <base> HEAD`, outside the quick directory, lists only the paths of `files_modified` and
  `files_deleted`.
- The SUMMARY routing table covers every row of the candidate table, and every row added by the sweeps.
</verification>

<success_criteria>
- The author's choice of how a regenerated map keeps citations is recorded, and option C is implemented as approved.
- No map document restates an ADR-0026 or ADR-0010 rule, and every line deferred to this todo cites its current owner
  or is kept with a reason.
- `.claude/CLAUDE.md` matches a fresh generate-claude-md run; claude-md, link-cycles and the full lint pass.
- The todo is closed with an Outcome note in the item's code commit.
</success_criteria>

<output>
Create `.planning/quick/261217-key-make-the-codebase-map-follow-adr-0029-todo-planning-todos-pe/261217-key-SUMMARY.md` when done
</output>
