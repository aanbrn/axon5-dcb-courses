---
phase: quick-261221-vds
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - .claude/skills/write-codebase-map/SKILL.md
  - .claude/skills/handle-outside-pull-request/SKILL.md
  - .gitignore
  - .planning/config.json
  - governance/gsd-config-policy.json
  - governance/unmapped-skills.txt
  - .claude/CLAUDE.md
  - docs/adr/0004-gsd-configuration.md
  - docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md
  - docs/agent-skills-survey.md
  - .planning/todos/pending/2026-12-20-name-catalog-keys-and-pin-files-instead-of-versions-in-map-d.md
  - .planning/todos/pending/2026-12-20-split-shipping-ci-triage-and-outside-changes-out-of-orchestr.md
  - .planning/todos/completed/2026-12-20-rename-the-codebase-map-citations-skill-to-write-codebase-ma.md
  - .planning/todos/completed/2026-12-20-rename-the-complete-hand-made-pull-request-skill-to-handle-o.md
files_deleted:
  - .claude/skills/codebase-map-citations/SKILL.md
  - .claude/skills/complete-hand-made-pull-request/SKILL.md
  - .planning/todos/pending/2026-12-20-rename-the-codebase-map-citations-skill-to-write-codebase-ma.md
  - .planning/todos/pending/2026-12-20-rename-the-complete-hand-made-pull-request-skill-to-handle-o.md
autonomous: true
requirements: [AIDEV-02, AIDEV-03]

estimate:
  tokens: 90000
  raw_tokens: 180000
  tasks: 3
  confidence: high

must_haves:
  truths:
    - "The codebase map skill lives at .claude/skills/write-codebase-map/SKILL.md with `name: write-codebase-map` and the heading `# Write the codebase map`, every other line unchanged; git records the move as a rename and nothing remains under the old directory"
    - "The outside pull request skill lives at .claude/skills/handle-outside-pull-request/SKILL.md with `name: handle-outside-pull-request` and its unchanged heading `# Handle a pull request from outside the repository`, every other line unchanged; git records the move as a rename and nothing remains under the old directory"
    - "Every session and every GSD agent meets both skills under their new names: the .gitignore exceptions name the new directories and claude-tracking passes; agent_skills of gsd-codebase-mapper in .planning/config.json and governance/gsd-config-policy.json names .claude/skills/write-codebase-map, checkGsdConfigPolicy passes and the agent-skills verb prints the new SKILL.md path with no warning; governance/unmapped-skills.txt lists handle-outside-pull-request in its alphabetical place under its unchanged reason and skill-mapping passes; the Project Skills table of .claude/CLAUDE.md, from one plain generate-claude-md run, lists both new names and claude-md passes"
    - "Every live citation names the new skills: ADR-0004 and ADR-0043 outside their dated notes, the two rows of docs/agent-skills-survey.md in the form `<new> (renamed from <old>)`, and the two pending todos that cite them; ADR-0043 carries one dated note per rename and ADR-0004 one for the mapper skill, each naming quick task 261221-vds and the old name"
    - "The record rule of planning decision 1, run as one command over the whole tree, reports no hit of either old name in any spelling outside its four classes, and no record file changed except the two completed rename todos"
    - "Both rename todos are in .planning/todos/completed/ with an Outcome section, and .planning/STATE.md is unchanged on the branch, because the orchestrator refreshes it"
    - "mise x -- scripts/lint.sh passes every step, mise x -- bash scripts/test-doctor.sh passes, and spotlessCheck, checkAdrs, checkGsdConfigPolicy and both architecture suites pass; no Kotlin or Gradle file changes, so Qodana does not run"
  artifacts:
    - path: ".claude/skills/write-codebase-map/SKILL.md"
      provides: "The codebase map skill under its new name"
      contains: "name: write-codebase-map"
    - path: ".claude/skills/handle-outside-pull-request/SKILL.md"
      provides: "The outside pull request skill under its new name"
      contains: "name: handle-outside-pull-request"
    - path: ".gitignore"
      provides: "The exceptions that track both renamed skill directories, the one list of tracked skills"
      contains: "!/.claude/skills/write-codebase-map/"
    - path: ".planning/config.json"
      provides: "agent_skills of gsd-codebase-mapper with the new skill path"
      contains: ".claude/skills/write-codebase-map"
    - path: "governance/gsd-config-policy.json"
      provides: "The whole-file policy that pins the same agent_skills"
      contains: ".claude/skills/write-codebase-map"
    - path: "governance/unmapped-skills.txt"
      provides: "The entry of the outside pull request skill under its new name, with its reason"
      contains: "handle-outside-pull-request"
    - path: "docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md"
      provides: "Both admitted skills under their new names and one dated note per rename"
      contains: "261221-vds"
  key_links:
    - from: ".planning/config.json"
      to: ".claude/skills/write-codebase-map/SKILL.md"
      via: "agent_skills entry of gsd-codebase-mapper, resolved by the agent-skills verb at every mapper spawn"
      pattern: "\\.claude/skills/write-codebase-map"
    - from: "governance/gsd-config-policy.json"
      to: ".planning/config.json"
      via: "checkGsdConfigPolicy compares the whole file with the policy"
      pattern: "\\.claude/skills/write-codebase-map"
    - from: ".gitignore"
      to: ".claude/skills/handle-outside-pull-request/SKILL.md"
      via: "the exceptions that the claude-tracking step of scripts/lint.sh checks the tree against (both skills)"
      pattern: "!/\\.claude/skills/(write-codebase-map|handle-outside-pull-request)/"
    - from: "governance/unmapped-skills.txt"
      to: ".claude/skills/handle-outside-pull-request/SKILL.md"
      via: "the skill-mapping step of scripts/lint.sh, which fails on a tracked skill that is neither mapped nor listed"
      pattern: "^handle-outside-pull-request$"
    - from: ".claude/skills/write-codebase-map/SKILL.md"
      to: ".claude/CLAUDE.md"
      via: "generate-claude-md builds the Project Skills rows from the front matter of both skills"
      pattern: "^\\| (write-codebase-map|handle-outside-pull-request) \\|"
---

<objective>
Rename two project skills as the author decided on 2026-12-20 (decisions 4 and 5 of
`.planning/notes/2026-12-20-adr-0029-audit-decisions.md`, work plan unit C7, ADR-0029 audit findings T-06 and T-10):
`codebase-map-citations` becomes `write-codebase-map`, because writing a document of the codebase map is its purpose and
citing the owner of a rule is only one of its three rules; `complete-hand-made-pull-request` becomes
`handle-outside-pull-request`, its own title, because it handles every pull request from outside the repository and
merges one prepared through Claude Code without completing it. Both old names broke question 4 of ADR-0029.

The end state: each skill lives under its new directory, moved with `git mv` so its history follows; every session and
every GSD agent meets it under the new name; every live citation names it; the old names survive only in the four
classes of planning decision 1, as one reproducible command proves; both todos are closed with an Outcome.

Owners of the rules this plan touches (ADR-0029, Working Rule "Coupling and cohesion"):

- Which project skills exist and under which name: ADR-0043, section The admitted skills; what a skill covers: the
  `description` in its `SKILL.md` (ADR-0043 says so), which this plan leaves unchanged.
- The list of tracked skill directories: the exceptions of `.gitignore`, checked by the `claude-tracking` step of
  `scripts/lint.sh`.
- Which GSD agents load which skill, and the rule that every tracked skill is mapped or listed with a reason: ADR-0004,
  decision "GSD agents load skills through `agent_skills`"; the data: `agent_skills` in `.planning/config.json`,
  pinned whole-file by `governance/gsd-config-policy.json`, and `governance/unmapped-skills.txt` (its own header owns
  its format); the check: the `skill-mapping` step of `scripts/lint.sh`.
- The steps of adding, and so of renaming, a project skill: the `add-project-skill` skill; the steps of a configuration
  change: the `orchestrate-gsd` skill, section "Changing the GSD configuration".
- The generated sections of `.claude/CLAUDE.md`: their sources, written only by `generate-claude-md` (ADR-0028),
  checked by the `claude-md` step.
- The date and update note of an ADR: `docs/templates/adr.md`.
- The record class: ADR-0029, section "What the link check reads"; planning decision 1 narrows it for history.
- How a map document is edited by hand: the codebase map skill itself. No map document names either skill (`rg` over
  `.planning/codebase/` at 8b627644: none; the map cites ADR-0043 for the skill set), so no map document changes.

Purpose: an agent that asks "how do I write a map document" or "how do I handle an outside pull request" meets the
skill by its name.

Output: the two renamed skills, the repointed tracking, configuration, mapping list and citations, three dated ADR notes,
the two closed todos, and a SUMMARY with the record classification and the ADR-0029 answers per touched artifact.
</objective>

<execution_context>
@.claude/gsd-core/workflows/execute-plan.md
@.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/STATE.md
@.claude/CLAUDE.md
@.planning/todos/pending/2026-12-20-rename-the-codebase-map-citations-skill-to-write-codebase-ma.md
@.planning/todos/pending/2026-12-20-rename-the-complete-hand-made-pull-request-skill-to-handle-o.md
@.claude/skills/add-project-skill/SKILL.md
@docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md
@governance/unmapped-skills.txt
</context>

<planning_decisions>
1. **The record rule, reproducible.** A hit of an old name in any spelling (the pattern
   `codebase[ _-]map[ _-]citations|complete[ _-]hand[ _-]made[ _-]pull[ _-]request`, any case) is allowed only in one of
   four classes; every other hit is a live citation that names the new skill after this plan.
   - R1, a history path: `.planning/quick/`, `.planning/quick-batches/`, `.planning/phases/`, `.planning/debug/`,
     `.planning/todos/completed/`, `.planning/notes/`, `.planning/spikes/`, `.planning/seeds/`, `.planning/research/`,
     `docs/upstream/`, `.planning/RETROSPECTIVE.md`, `.planning/knowledge-reconciliation.md` and any
     `.planning/*-MILESTONE-AUDIT.md`, the same list as the rename of quick task 261221-f3l. Decided per file at
     8b627644: both notes are history (the audit decisions as made on 2026-12-20, and the approved work plan whose unit
     C7 must name what it renames); the batch manifests `261217-kex` and `261219-gtj` and the five completed todos that
     name an old name are history; the two rename todos become history when Task 3 closes them, and their text stays.
   - R2, a dated line inside a live file: in `docs/adr/*.md`, a bullet below `## More Information` that starts with
     `- Updated on <date>` or `- Update of <date>` (ADR-0004 line 563, ADR-0043 lines 160, 166 and 168, and the three
     notes of this plan); in `.planning/STATE.md`, a row of the table under `### Quick Tasks Completed` (line 551), the
     front matter line `last_activity_desc:` and the line `Last activity:`.
   - R3, the two bullets under `### Pending Todos` of `.planning/STATE.md` that link the two rename todos (lines 228 and
     229). They are live, but STATE.md belongs to the orchestrator in this task: it refreshes Pending Todos after the
     merge (step update_state of check-todos), which removes both. The executor does not edit STATE.md.
   - R4, the first cell of the two rows of `docs/agent-skills-survey.md` in the form `<new> (renamed from <old>)`, the
     form of the `verify-before-commit` row that the gap fix of quick task 261221-f3l set and the author accepted.
   The pending todos and the ADR text outside the dated notes stay live: they state the current skill set. At 8b627644
   the rule reports 42 unclassified lines in 14 files; afterwards none. Every `rg` call reads `</dev/null`, because
   ripgrep searches its standard input instead of the tree when that input is a pipe, which hung the rule in a
   background shell at planning time.
2. **Names and headings.** `write-codebase-map` changes its `name` line and its heading `# Codebase map citations` to
   `# Write the codebase map`, because the heading is the name a reader sees first (ADR-0029, rule 1).
   `handle-outside-pull-request` changes only its `name` line: its heading already states the purpose, and the author
   took the new name from it. Both descriptions already state the purpose and stay, so each Project Skills row changes
   only in its name and its place. No body line changes, so the line references of the pending todos stay valid.
3. **One commit per rename carries the move and everything that loads the skill.** The `git mv`, the `.gitignore`
   exception, the `agent_skills` entry and its policy or the `unmapped-skills.txt` entry, the regenerated Project Skills
   table and the citations of that skill go into one commit, so no commit of the branch has a tracked skill without its
   exception, a configured path without its skill, a skill neither mapped nor listed, or a table that differs from the
   generator. Task 1 renames the codebase map skill first, because its path is the riskier one: an `agent_skills` entry
   that resolves to nothing is skipped with only a warning (threat T-261221-vds-01).
4. **No doctor or script change.** `scripts/doctor.sh` lists no project skill (its only mention, line 372, says that
   skills are not GSD's), and no script, workflow, build-logic file, Kotlin source or test names either skill (`rg` at
   8b627644). The `skill-mapping`, `claude-tracking`, `claude-md` and `link-cycles` steps read the renamed paths, so they
   run in Tasks 1 and 2; the full `scripts/lint.sh` and `scripts/test-doctor.sh` run in Task 3, as the task description
   lists them.
5. **The Gradle checks.** The changed files that Gradle reads are `docs/adr/*.md` (`checkAdrs`, and the architecture
   suites, which `verify-before-commit` requires for `docs/adr/`), `.planning/config.json` with its policy
   (`checkGsdConfigPolicy`), and the Prettier-formatted `docs/*.md` and `governance/*.json` (`spotlessCheck`; Spotless
   excludes `.planning/` and `.claude/`, and formats neither `.gitignore` nor `governance/unmapped-skills.txt`). No
   module check or Qodana run is due, because no Kotlin, Gradle or resource file changes.
6. **ADR notes.** ADR-0043 owns the skill set, so it gets one note per rename (step 4 of `add-project-skill`). ADR-0004
   names only the mapper skill (its `agent_skills` table and the mapper decision), so it gets one note for that rename;
   it names no unmapped skill, because `governance/unmapped-skills.txt` holds them. Body text of both ADRs states the
   current names, and the notes record the old ones, as the note of 261221-f3l did. The front matter `date` of each is
   the day of the edit; at planning both already read 2026-12-21.
7. **The mapping list keeps its order.** The header of `governance/unmapped-skills.txt` says the entries run in
   alphabetical order with the two vendored skills together, so the entry moves, with its unchanged reason, from after
   `add-project-skill` to after the vendored pair and before `independent-reviews`. The reason (decision D-04 of quick
   task 261219-gtp) still holds for the renamed skill, so no mapping question reopens (step 5 of `add-project-skill`).
8. **Governed paths.** `.planning/config.json`, `governance/gsd-config-policy.json` and
   `governance/unmapped-skills.txt` are governed (`governance/governed-paths.txt`): edit them with the Edit tool only,
   and the pull request needs the author's `governance-approved` label, which the orchestrator asks for. The skills,
   `.gitignore`, the documents and the todos are not governed. When a hook asks and the author declines, stop and
   report.
9. **STATE.md stays with the orchestrator.** The executor neither edits nor commits `.planning/STATE.md`: the
   orchestrator records the quick task and refreshes Pending Todos after the merge (R3).
10. **ADR-0029 findings.** The executor asks the four questions of ADR-0029 Confirmation about every touched artifact
    as a whole (step 6 of `add-project-skill`). A "no" that this change causes is fixed here. A "no" that a pending todo
    already covers (for example "Split shipping, CI triage and outside changes out of orchestrate-gsd" for the outside
    pull request skill's citations of `orchestrate-gsd`, "Split ADR-0004 into agent wiring, gates and review tooling",
    "Name catalog keys and pin files instead of versions in map documents" for the codebase map skill) is reported with
    that todo. A "no" that no todo covers and this change did not cause goes into the SUMMARY with the artifact, the
    question and the evidence, for the orchestrator; it is not fixed and no todo is filed here.
11. **Diffs against the fork point.** Gates that compare with `main` use `origin/main...HEAD`, so a merge on `main`
    during the task changes nothing.
12. **Worktree.** The executor runs in an agent worktree, where `.claude/gsd-core` is absent. `$T` below is
    `.claude/gsd-core/bin/gsd-tools.cjs` of the checkout when it exists, else the same path under the main checkout,
    read from the `gitdir:` line of the worktree's `.git` file. Each git command runs on its own, never inside a loop,
    an `&&` chain or a redirect (Working Rule "Git in a worktree"). An Edit of a front matter line sends the whole front
    matter block as `old_string`, because auto mode refused a one-line edit of it in quick task 261221-f3l.
</planning_decisions>

<detector_outcomes>
- API coverage (`workflow.api_coverage_gate` true): the detector of `bin/lib/api-coverage.cjs` over this plan returned
  `detected: false` (exit 1, no signals). The plan integrates no external API, so no `COVERAGE.md` is written.
- Assumption delta (`workflow.assumption_delta` unset): the query `assumption-delta scan 261221-vds` returned
  `skipped: true, reason: phase_unresolved`, because a quick task has no ROADMAP section, so the checkpoint does not
  fire. A direct scan of this plan text fired two `pluralization` signals, "alongside" and "second", both inside the
  `<assumption_delta_decision>` block below, which says that no second name is kept; they name no second identity. The
  block records the decision anyway.
- Schema push gate (`workflow.schema_push_detection` unset): no schema-relevant file (Payload, Prisma, Drizzle, Supabase
  or TypeORM pattern) is in scope; skipped.
- Security (`workflow.security_enforcement` true, ASVS level 1, block on `high`): the `<threat_model>` below; its one
  high threat, T-261221-vds-01, is mitigated in Task 1.
</detector_outcomes>

<assumption_delta_decision>
- Primary noun: each skill's one name, `write-codebase-map` and `handle-outside-pull-request`, used by its directory,
  its `name` field, the `.gitignore` exception, `agent_skills` or the mapping list, and every live citation.
- Decision: promote. Each new name replaces the old one everywhere it is live; nothing keeps an old name alongside (no
  alias directory, no second `agent_skills` entry, no second list entry). The old names stay only in the four classes
  of planning decision 1.
</assumption_delta_decision>

<tasks>

<task type="tracer">
  <name>Task 1: End-to-end "the codebase mapper loads write-codebase-map": move, tracking, agent_skills, ADRs, citations and the skills table</name>
  <files>.claude/skills/write-codebase-map/SKILL.md, .gitignore, .planning/config.json, governance/gsd-config-policy.json, docs/adr/0004-gsd-configuration.md, docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md, docs/agent-skills-survey.md, .planning/todos/pending/2026-12-20-name-catalog-keys-and-pin-files-instead-of-versions-in-map-d.md, .claude/CLAUDE.md</files>
  <precondition>The plan commit is on the branch `gsd/phase-4-skill-renames`, `origin/main` is fetched, and the GSD installation of the main checkout is at the version of `governance/gsd-version` (the claude-md lint step proves it).</precondition>
  <read_first>
    - .claude/skills/codebase-map-citations/SKILL.md lines 1-8
    - .gitignore lines 25-55
    - .planning/config.json lines 125-132 and governance/gsd-config-policy.json lines 115-123
    - .claude/skills/orchestrate-gsd/SKILL.md, section "Changing the GSD configuration"
    - docs/adr/0004-gsd-configuration.md lines 1-5, 172-197, 430-437, 534-540 and 548-597
    - docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md lines 1-5, 25-32, 66-72 and 153-198
    - docs/templates/adr.md lines 14-20 (the date and update-note rule)
    - docs/agent-skills-survey.md lines 70-77
    - .planning/todos/pending/2026-12-20-name-catalog-keys-and-pin-files-instead-of-versions-in-map-d.md
    - .claude/skills/writing-for-readers/SKILL.md (for the two notes)
  </read_first>
  <action>
<!-- planner-discipline-allow: codebase-map-citations -->
Rename per decision 5 of the author's decisions of 2026-12-20 (planning decisions 2, 3 and 6); all nine paths land in
one commit. Keep every other word and the 120-column wrapping of each file; the new name is four characters shorter, so
no line needs a new break unless a step says so.

1. `.gitignore` lines 38-40: the three lines of the exception (the directory, the ignore of its content, its
   `SKILL.md`) name `write-codebase-map` in place of `codebase-map-citations`. Their position and the ADR-0043 comment
   above the block stay.
2. Move the directory with `git mv .claude/skills/codebase-map-citations .claude/skills/write-codebase-map`, as a git
   command on its own. Then, in the moved `SKILL.md`, line 2 becomes `name: write-codebase-map` (one Edit with the whole
   front matter as `old_string`, planning decision 12) and line 6 becomes `# Write the codebase map`. Change nothing
   else; the description stays (planning decision 2). `.claude/` is outside Prettier, so do not format it.
3. `.planning/config.json` (governed, Edit tool only): the entry of `gsd-codebase-mapper` in `agent_skills` becomes
   `.claude/skills/write-codebase-map`. Make the same change on the one-line entry in
   `governance/gsd-config-policy.json` (governed, Edit tool only). Then read `git diff -- .planning/config.json` (a git
   command on its own), as step 3 of "Changing the GSD configuration" in `orchestrate-gsd` says: it must be exactly that
   one path line, and any key that a GSD run wrote at runtime goes back to its committed value.
4. ADR-0004 (decision D-14, the `agent_skills` decision): line 180, the dated addition of 2026-12-17, names
   `write-codebase-map` in its code span; the Skills cell of the `gsd-codebase-mapper` row (line 196) reads
   `write codebase map`, the prose form of the other cells; line 436 says the lines routed by hand are kept through the
   `write-codebase-map` skill of the `agent_skills` table above; line 538 says every mapper spawn loads the
   `write-codebase-map` skill. Line 563 is the note of 2026-12-18 and stays. Set `date` to the day of the edit
   (2026-12-21 at planning) and append to More Information, after the note of quick task 261221-tz3 and before
   `### When to revisit`, a note in the form of the notes there: updated on that day (recorded by quick task
   261221-vds), the skill of the codebase mapper is named `write-codebase-map`, after the author renamed it from
   `codebase-map-citations` on 2026-12-20 (ADR-0043); `.planning/config.json` and `governance/gsd-config-policy.json`
   name its new directory; no decision changed.
5. ADR-0043: line 29 (Considered Options) and the bold label of the admitted skill at line 69 name
   `write-codebase-map`; the rest of that entry stays. Line 160 is the note of 2026-12-18 and stays. `date` is the day
   of the edit. Add a note after the note of quick task 261221-tz3 and before the `- Decisions:` bullet: updated on that
   day (recorded by quick task 261221-vds), the author renamed `codebase-map-citations` to `write-codebase-map` on
   2026-12-20, because writing a document of the codebase map is the skill's purpose and citing the owner of a rule is
   one of its three rules (ADR-0029, question 4 of Confirmation); the rule, the controls and the exit did not change.
6. `docs/agent-skills-survey.md` line 76: the first cell becomes `write-codebase-map (renamed from
   codebase-map-citations)`, plain text without code spans like row 53 (planning decision 1, R4); the other cells stay.
7. The pending todo "Name catalog keys and pin files instead of versions in map documents" (live work, planning
   decision 1): the `files:` entry at line 19 becomes `.claude/skills/write-codebase-map/SKILL.md`; in the Solution
   (lines 39-41) the skill is named `write-codebase-map` alone, with the clause about the rename and its todo dropped,
   and the paragraph rewrapped within 120 columns. `.planning/` is outside Prettier.
8. Run `mise x -- ./gradlew spotlessApply --console=plain`, which re-pads the tables of ADR-0004 and the survey page,
   and check with `git status --short` (a git command on its own) that only the paths of this task changed.
9. Regenerate `.claude/CLAUDE.md` with one plain run of GSD's generator, never by hand and never with `--auto`
   (ADR-0028): resolve `$T` as planning decision 12 says and run
   `env GSD_HOME="$(mktemp -d)" node "$T" generate-claude-md --output .claude/CLAUDE.md` from the checkout root. The
   diff must be the Project Skills row of the old name leaving and a row starting `| write-codebase-map |` with the
   same description arriving at its alphabetical place, numstat `1 1` (measured at planning on a scratch copy of
   8b627644); anything else means stop and report the diff.
10. Run the verify block. Stage the changed paths with plain `git add` (the move is staged already), each git command
    on its own, and commit: `docs(quick-261221-vds): rename the codebase-map-citations skill to write-codebase-map`.
  </action>
  <verify>
    <automated>T=.claude/gsd-core/bin/gsd-tools.cjs; test -f "$T" || T="$(sed -n 's|^gitdir: \(.*\)/\.git/worktrees/.*$|\1|p' .git)/$T"; A4=docs/adr/0004-gsd-configuration.md; A43=docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md; S=.claude/skills/write-codebase-map/SKILL.md; TD=.planning/todos/pending/2026-12-20-name-catalog-keys-and-pin-files-instead-of-versions-in-map-d.md; P='codebase[ _-]map[ _-]citations'; N='write[ _-]codebase[ _-]map'; o=$(node "$T" agent-skills gsd-codebase-mapper --cwd "$PWD" 2>&1); printf '%s\n' "$o"; test "$(printf '%s\n' "$o" | grep -c -F '@.claude/skills/write-codebase-map/SKILL.md')" -ge 1 && test "$(printf '%s\n' "$o" | grep -c 'WARNING')" = 0 && test "$(sed -n 2p "$S")" = 'name: write-codebase-map' && test "$(sed -n 6p "$S")" = '# Write the codebase map' && test ! -e .claude/skills/codebase-map-citations && test "$(grep -c -F 'write-codebase-map' .gitignore)" -ge 3 && test "$(grep -c -i -E "$P" .gitignore)" = 0 && test "$(grep -c -F '".claude/skills/write-codebase-map"' .planning/config.json)" -ge 1 && test "$(grep -c -F '".claude/skills/write-codebase-map"' governance/gsd-config-policy.json)" -ge 1 && test "$(cat .planning/config.json governance/gsd-config-policy.json | grep -c -i -E "$P")" = 0 && test "$(grep -c '^| write-codebase-map |' .claude/CLAUDE.md)" -ge 1 && test "$(grep -c -i -E "$P" .claude/CLAUDE.md)" = 0 && test "$(awk '/^## More Information/{exit} {print}' "$A4" | grep -c -i -E "$P")" = 0 && test "$(awk '/^## More Information/{exit} {print}' "$A4" | grep -c -i -E "$N")" -ge 4 && test "$(awk '/^## More Information/,0' "$A4" | grep -c '261221-vds')" -ge 1 && test "$(awk '/^## More Information/{exit} {print}' "$A43" | grep -c -i -E "$P")" = 0 && test "$(awk '/^## More Information/{exit} {print}' "$A43" | grep -c -i -E "$N")" -ge 2 && test "$(awk '/^## More Information/,0' "$A43" | grep -c '261221-vds')" -ge 1 && test "$(sed -n 3p "$A4")" = "date: \"$(date +%F)\"" && test "$(sed -n 3p "$A43")" = "date: \"$(date +%F)\"" && test "$(grep -c -F '| write-codebase-map (renamed from codebase-map-citations) ' docs/agent-skills-survey.md)" -ge 1 && test "$(grep -c -F 'renamed write-codebase-map by C7' docs/agent-skills-survey.md)" = 0 && test "$(grep -c -i -E "$P" "$TD")" = 0 && test "$(grep -c -F '.claude/skills/write-codebase-map/SKILL.md' "$TD")" -ge 1 && mise x -- scripts/lint.sh claude-tracking skill-mapping claude-md claude-md-citations link-cycles && mise x -- ./gradlew spotlessCheck checkAdrs checkGsdConfigPolicy :architecture-rules:architectureTest :code-rules:architectureTest --console=plain
git ls-files -- .claude/skills/write-codebase-map/SKILL.md
git ls-files -- .claude/skills/codebase-map-citations/
git diff -M --name-status origin/main...HEAD -- .claude/skills/
git diff --numstat origin/main...HEAD -- .claude/CLAUDE.md .planning/config.json governance/gsd-config-policy.json</automated>
    <!-- agent-skills lines naming the new SKILL.md: [HEAD=0 EXPECT>=1 @8b627644] -->
    <!-- agent-skills WARNING lines, a guard paired with the line above: [HEAD=0 EXPECT==0 @8b627644 GUARD MUTATION: leave the agent_skills entry on a directory that does not exist] -->
    <!-- line 2 and line 6 of the new SKILL.md: [HEAD=absent EXPECT==present @8b627644] -->
    <!-- the old skill directory: [HEAD=present EXPECT==absent @8b627644] -->
    <!-- .gitignore lines naming the new directory: [HEAD=0 EXPECT>=3 @8b627644]; old name, whole file on purpose: [HEAD=3 EXPECT==0 @8b627644] -->
    <!-- new path in config.json, and in the policy: [HEAD=0 EXPECT>=1 @8b627644]; old name in both together: [HEAD=2 EXPECT==0 @8b627644] -->
    <!-- Project Skills row of the new name: [HEAD=0 EXPECT>=1 @8b627644]; old name in .claude/CLAUDE.md: [HEAD=1 EXPECT==0 @8b627644] -->
    <!-- ADR-0004 before More Information, old name in any spelling: [HEAD=4 EXPECT==0 @8b627644]; new name in any spelling: [HEAD=0 EXPECT>=4 @8b627644]; notes naming 261221-vds: [HEAD=0 EXPECT>=1 @8b627644] -->
    <!-- ADR-0043 before More Information, old name: [HEAD=2 EXPECT==0 @8b627644]; new name: [HEAD=0 EXPECT>=2 @8b627644]; notes naming 261221-vds: [HEAD=0 EXPECT>=1 @8b627644] -->
    <!-- date line 3 of each ADR equal to the day of the edit, 2026-12-21 in both at planning: [HEAD=present EXPECT==present @8b627644 GUARD MUTATION: run on a later day and leave the date unchanged] -->
    <!-- survey row in its new form: [HEAD=0 EXPECT>=1 @8b627644]; the old wording of this row: [HEAD=1 EXPECT==0 @8b627644] -->
    <!-- pending todo, old name: [HEAD=2 EXPECT==0 @8b627644]; new path: [HEAD=0 EXPECT>=1 @8b627644] -->
    <!-- git ls-files of the new SKILL.md: [HEAD=absent EXPECT==present]; of the old directory: [HEAD=present EXPECT==absent] -->
    <!-- name-status after the commit, one line R<score> from the old path to the new one: [HEAD=absent EXPECT==present] -->
    <!-- numstat after the commit, exactly "1 1" for each of the three files: [HEAD=absent EXPECT==present] -->
  </verify>
  <done>The codebase map skill is tracked at `.claude/skills/write-codebase-map/SKILL.md` as a git rename with the new
  name and heading; the `.gitignore` exception, `agent_skills` of `gsd-codebase-mapper` and its policy name the new
  directory; GSD resolves it for the mapper with no warning; ADR-0004 and ADR-0043 name it outside their dated notes and
  carry a note of 261221-vds; the survey row and the pending todo name it; the Project Skills table lists it; the five
  lint steps and the Gradle checks pass; one commit holds the nine paths.</done>
</task>

<task type="auto">
  <name>Task 2: Rename complete-hand-made-pull-request to handle-outside-pull-request: move, tracking, mapping list, ADR-0043, citations and the skills table</name>
  <files>.claude/skills/handle-outside-pull-request/SKILL.md, .gitignore, governance/unmapped-skills.txt, docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md, docs/agent-skills-survey.md, .planning/todos/pending/2026-12-20-split-shipping-ci-triage-and-outside-changes-out-of-orchestr.md, .claude/CLAUDE.md</files>
  <precondition>Task 1 is committed.</precondition>
  <read_first>
    - .claude/skills/complete-hand-made-pull-request/SKILL.md lines 1-8
    - .gitignore lines 44-52
    - governance/unmapped-skills.txt (whole file, its header owns the format)
    - docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md lines 25-32, 84-88 and the notes added by Task 1
    - docs/agent-skills-survey.md lines 60-65
    - .planning/todos/pending/2026-12-20-split-shipping-ci-triage-and-outside-changes-out-of-orchestr.md
  </read_first>
  <action>
<!-- planner-discipline-allow: complete-hand-made-pull-request -->
Rename per decision 4 of the author's decisions of 2026-12-20 (planning decisions 2, 3, 6 and 7); all seven paths land
in one commit. Keep every other word and the 120-column wrapping of each file.

1. `.gitignore` lines 47-49: the three lines of the exception name `handle-outside-pull-request` in place of
   `complete-hand-made-pull-request`; their position stays.
2. Move the directory with `git mv .claude/skills/complete-hand-made-pull-request .claude/skills/handle-outside-pull-request`,
   as a git command on its own. In the moved `SKILL.md`, line 2 becomes `name: handle-outside-pull-request` (one Edit
   with the whole front matter as `old_string`). The heading at line 6 already reads
   `# Handle a pull request from outside the repository` and stays; change nothing else (planning decision 2).
3. `governance/unmapped-skills.txt` (governed, Edit tool only): the entry reads `handle-outside-pull-request`, and the
   entry moves together with its three reason lines, unchanged, from between `add-project-skill` and the vendored pair
   to between `spring-context-di-reasoning` and the reason of `independent-reviews`, each block separated by one blank
   line as before (planning decision 7). The header stays.
4. ADR-0043: line 30 (Considered Options) and the bold label of the admitted skill at line 85 name
   `handle-outside-pull-request`; the rest of that entry stays. Lines 166 and 168 are notes of 2026-12-19 and stay. Add
   a note after the note that Task 1 added and before the `- Decisions:` bullet: updated on the day of the edit
   (recorded by quick task 261221-vds), the author renamed `complete-hand-made-pull-request` to
   `handle-outside-pull-request` on 2026-12-20, because the skill handles every pull request from outside the
   repository, as its title says, and merges one prepared through Claude Code without completing it (ADR-0029, question
   4 of Confirmation); the rule, the controls and the exit did not change.
5. `docs/agent-skills-survey.md` line 64: the first cell becomes `handle-outside-pull-request (renamed from
   complete-hand-made-pull-request)`, plain text like row 53 (R4); the other cells stay.
6. The pending todo "Split shipping, CI triage and outside changes out of orchestrate-gsd" (live work): the four
   `files:` entries at lines 15-18 name `.claude/skills/handle-outside-pull-request/SKILL.md` with their line numbers
   unchanged (planning decision 2 keeps them valid); the code span at line 28 names
   `handle-outside-pull-request/SKILL.md:48`; at lines 38-39 the dependants are `handle-outside-pull-request` and
   `update-dependencies`, with the clause about the rename and its todo dropped and the paragraph rewrapped within 120
   columns.
7. Run `mise x -- ./gradlew spotlessApply --console=plain` and check with `git status --short` (on its own) that only the
   paths of this task changed.
8. Regenerate `.claude/CLAUDE.md` exactly as Task 1 step 9 does. The diff against the Task 1 commit must be the Project
   Skills row of the old name leaving and a row starting `| handle-outside-pull-request |` with the same description
   arriving at its alphabetical place; numstat against the fork point is then `2 2` (measured at planning on a scratch
   copy of 8b627644 with both renames); anything else means stop and report the diff.
9. Run the verify block, stage the changed paths with plain `git add`, each git command on its own, and commit:
   `docs(quick-261221-vds): rename the complete-hand-made-pull-request skill to handle-outside-pull-request`.
  </action>
  <verify>
    <automated>A43=docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md; S=.claude/skills/handle-outside-pull-request/SKILL.md; U=governance/unmapped-skills.txt; TD=.planning/todos/pending/2026-12-20-split-shipping-ci-triage-and-outside-changes-out-of-orchestr.md; P='complete[ _-]hand[ _-]made[ _-]pull[ _-]request'; N='handle[ _-]outside[ _-]pull[ _-]request'; test "$(sed -n 2p "$S")" = 'name: handle-outside-pull-request' && test "$(sed -n 6p "$S")" = '# Handle a pull request from outside the repository' && test ! -e .claude/skills/complete-hand-made-pull-request && test "$(grep -c -F 'handle-outside-pull-request' .gitignore)" -ge 3 && test "$(grep -c -i -E "$P" .gitignore)" = 0 && test "$(grep -v -e '^#' -e '^$' "$U" | tr '\n' ' ')" = 'add-project-skill dependency-conflict-resolver spring-context-di-reasoning handle-outside-pull-request independent-reviews orchestrate-gsd reconcile-knowledge select-agent-skills update-dependencies upstream-contribution ' && awk 'prev ~ /quick task 261219-gtp/ && $0 == "handle-outside-pull-request" {f=1} {prev=$0} END {exit !f}' "$U" && test "$(grep -c -i -E "$P" "$U")" = 0 && test "$(grep -c '^| handle-outside-pull-request |' .claude/CLAUDE.md)" -ge 1 && test "$(grep -c -i -E "$P" .claude/CLAUDE.md)" = 0 && test "$(awk '/^## More Information/{exit} {print}' "$A43" | grep -c -i -E "$P")" = 0 && test "$(awk '/^## More Information/{exit} {print}' "$A43" | grep -c -i -E "$N")" -ge 2 && test "$(awk '/^## More Information/,0' "$A43" | grep -c '261221-vds')" -ge 2 && test "$(grep -c -F '| handle-outside-pull-request (renamed from complete-hand-made-pull-request) ' docs/agent-skills-survey.md)" -ge 1 && test "$(grep -c -F 'renamed handle-outside-pull-request by C7' docs/agent-skills-survey.md)" = 0 && test "$(grep -c -i -E "$P" "$TD")" = 0 && test "$(grep -c -F '.claude/skills/handle-outside-pull-request/SKILL.md:' "$TD")" -ge 4 && mise x -- scripts/lint.sh claude-tracking skill-mapping claude-md claude-md-citations link-cycles && mise x -- ./gradlew spotlessCheck checkAdrs :architecture-rules:architectureTest :code-rules:architectureTest --console=plain
git ls-files -- .claude/skills/handle-outside-pull-request/SKILL.md
git ls-files -- .claude/skills/complete-hand-made-pull-request/
git diff -M --name-status origin/main...HEAD -- .claude/skills/
git diff --numstat origin/main...HEAD -- .claude/CLAUDE.md governance/unmapped-skills.txt</automated>
    <!-- line 2 and line 6 of the moved SKILL.md (line 6 unchanged on purpose): [HEAD=absent EXPECT==present @8b627644] -->
    <!-- the old skill directory: [HEAD=present EXPECT==absent @8b627644] -->
    <!-- .gitignore lines naming the new directory: [HEAD=0 EXPECT>=3 @8b627644]; old name: [HEAD=3 EXPECT==0 @8b627644] -->
    <!-- entries of the mapping list in the literal order of the gate (at HEAD the old name follows add-project-skill): [HEAD=absent EXPECT==present @8b627644] -->
    <!-- reason line of decision D-04 directly above the new entry: [HEAD=absent EXPECT==present @8b627644]; old name in the list: [HEAD=1 EXPECT==0 @8b627644] -->
    <!-- Project Skills row of the new name: [HEAD=0 EXPECT>=1 @8b627644]; old name in .claude/CLAUDE.md: [HEAD=1 EXPECT==0 @8b627644] -->
    <!-- ADR-0043 before More Information, old name: [HEAD=2 EXPECT==0 @8b627644]; new name: [HEAD=0 EXPECT>=2 @8b627644]; notes naming 261221-vds, one after Task 1: [HEAD=0 EXPECT>=2 @8b627644] -->
    <!-- survey row in its new form: [HEAD=0 EXPECT>=1 @8b627644]; the old wording of this row: [HEAD=1 EXPECT==0 @8b627644] -->
    <!-- pending todo, old name: [HEAD=6 EXPECT==0 @8b627644]; new path with a line number: [HEAD=0 EXPECT>=4 @8b627644] -->
    <!-- name-status after the commit, two R<score> lines, one per renamed skill: [HEAD=absent EXPECT==present] -->
    <!-- numstat after the commit: .claude/CLAUDE.md exactly "2 2"; governance/unmapped-skills.txt equal added and deleted counts: [HEAD=absent EXPECT==present] -->
  </verify>
  <done>The outside pull request skill is tracked at `.claude/skills/handle-outside-pull-request/SKILL.md` as a git
  rename with the new name; the `.gitignore` exception and the mapping list name it, the entry in its alphabetical place
  under its unchanged reason; ADR-0043 names it outside its dated notes and carries a second note of 261221-vds; the
  survey row and the pending todo name it; the Project Skills table lists it; the five lint steps and the Gradle checks
  pass; one commit holds the seven paths.</done>
</task>

<task type="auto">
  <name>Task 3: Close both rename todos and prove the record rule, the full lint run, the doctor tests and the Gradle checks</name>
  <files>.planning/todos/completed/2026-12-20-rename-the-codebase-map-citations-skill-to-write-codebase-ma.md, .planning/todos/completed/2026-12-20-rename-the-complete-hand-made-pull-request-skill-to-handle-o.md</files>
  <precondition>Tasks 1 and 2 are committed.</precondition>
  <read_first>
    - .planning/todos/completed/2026-12-20-rename-the-verify-touched-modules-skill-to-verify-before-com.md, section Outcome (the form)
    - .claude/skills/verify-before-commit/SKILL.md, sections 2 and 4 (the checks and how to wait for a long run)
  </read_first>
  <action>
<!-- planner-discipline-allow: codebase-map-citations -->
<!-- planner-discipline-allow: complete-hand-made-pull-request -->
1. Close each todo through GSD with `node "$T" todo complete <file name>` ($T of planning decision 12), one command per
   todo: `2026-12-20-rename-the-codebase-map-citations-skill-to-write-codebase-ma.md` and
   `2026-12-20-rename-the-complete-hand-made-pull-request-skill-to-handle-o.md`. Leave their existing text as it is
   (they are records now, R1).
2. Append to each, with the Edit tool, a section `## Outcome` in the form of the completed todo named in read_first:
   done in quick task 261221-vds (the day of the edit) on the branch `gsd/phase-4-skill-renames`; the skill lives at
   its new `SKILL.md` path; for the codebase map skill, the `.gitignore` exception, `agent_skills` of
   `gsd-codebase-mapper` (with its policy), ADR-0043, ADR-0004, the survey page and every live citation name it; for
   the outside pull request skill, the `.gitignore` exception, its entry in `governance/unmapped-skills.txt`, ADR-0043,
   the survey page and every live citation name it; the old name remains only in records, dated notes and the
   renamed-from cell of the survey page; the plan and the summary are in
   `.planning/quick/261221-vds-rename-two-project-skills-work-plan-unit/`, in a code span.
3. Stage the two deletions and the two new files with plain `git add` on the four paths, each git command on its own,
   because the GSD commit helper drops deletions (UP-0033). Do not stage `.planning/STATE.md` (planning decision 9).
   Commit: `docs(quick-261221-vds): close the two skill rename todos`.
4. Run every gate over the whole tree, as the Working Rules "Lint before every push" and "Verify after every fix round"
   ask: the verify block below, which holds the record rule of planning decision 1, the full `mise x -- scripts/lint.sh`,
   `mise x -- bash scripts/test-doctor.sh` and the Gradle checks of planning decision 5. Wait for a long run as section 4
   of `verify-before-commit` says. Fix each finding at its root with no suppression, baseline or skipped step, following
   `verify-before-commit` (for a Vale or typos finding, its section on prose findings), and commit each fix. Qodana does
   not run: no Kotlin or Gradle file changed.
5. Classify every remaining hit for the SUMMARY: run
   `git grep -n -i -E 'codebase[ _-]map[ _-]citations|complete[ _-]hand[ _-]made[ _-]pull[ _-]request'` on its own and
   give, per class R1 to R4, the file count and the lines of R2 to R4, so a reader can check the record rule by hand.
6. Collect the ADR-0029 answers for every touched artifact as a whole (planning decision 10) for the SUMMARY.
  </action>
  <verify>
    <automated>P='codebase[ _-]map[ _-]citations|complete[ _-]hand[ _-]made[ _-]pull[ _-]request'; C=.planning/todos/completed; D=.planning/todos/pending; A=2026-12-20-rename-the-codebase-map-citations-skill-to-write-codebase-ma.md; B=2026-12-20-rename-the-complete-hand-made-pull-request-skill-to-handle-o.md; test -f "$C/$A" && test -f "$C/$B" && test ! -e "$D/$A" && test ! -e "$D/$B" && test "$(cat "$C/$A" "$C/$B" | grep -c '^## Outcome')" -ge 2 && test "$(cat "$C/$A" "$C/$B" | grep -c -F '261221-vds')" -ge 2 && test "$(mise x -- rg --hidden -l -i -e "$P" -g '!.git/' </dev/null | wc -l)" -ge 40 && out=$(mise x -- rg --hidden -l -i -e "$P" -g '!.git/' -g '!.planning/quick/**' -g '!.planning/quick-batches/**' -g '!.planning/phases/**' -g '!.planning/debug/**' -g '!.planning/todos/completed/**' -g '!.planning/notes/**' -g '!.planning/spikes/**' -g '!.planning/seeds/**' -g '!.planning/research/**' -g '!docs/upstream/**' -g '!.planning/RETROSPECTIVE.md' -g '!.planning/knowledge-reconciliation.md' -g '!.planning/*-MILESTONE-AUDIT.md' </dev/null | sort | while IFS= read -r f; do awk -v f="$f" '/^## /{mi=0; qt=0; pt=0} /^## More Information/{mi=1} /^### /{qt=0; pt=0} /^### Quick Tasks Completed/{qt=1} /^### Pending Todos/{pt=1} /^- /{b=$0} tolower($0) ~ /codebase[ _-]map[ _-]citations|complete[ _-]hand[ _-]made[ _-]pull[ _-]request/ { ok = (f ~ /^docs\/adr\// && mi && b ~ /^- Update(d on| of) [0-9][0-9][0-9][0-9]-/) || (f == ".planning/STATE.md" && ((qt && /^\| /) || /^last_activity_desc: / || /^Last activity: / || (pt && /\(\.planning\/todos\/pending\/2026-12-20-rename-the-(codebase-map-citations|complete-hand-made-pull-request)-skill-/))) || (f == "docs/agent-skills-survey.md" && /^\| (write-codebase-map|handle-outside-pull-request) \(renamed from (codebase-map-citations|complete-hand-made-pull-request)\) +\|/); if (!ok) print f ":" NR }' "$f"; done) && printf 'unclassified: %s\n' "$out" && test -z "$out" && mise x -- scripts/lint.sh && mise x -- bash scripts/test-doctor.sh && mise x -- ./gradlew spotlessCheck checkAdrs checkGsdConfigPolicy :architecture-rules:architectureTest :code-rules:architectureTest --console=plain
git diff --numstat origin/main...HEAD -- .claude/CLAUDE.md
git diff -M --name-status origin/main...HEAD -- .claude/skills/ .planning/todos/
git diff --name-only origin/main...HEAD -- .planning/quick-batches .planning/phases .planning/debug .planning/todos/completed .planning/notes docs/upstream .planning/RETROSPECTIVE.md .planning/STATE.md</automated>
    <!-- completed rename todos, each with an Outcome naming 261221-vds: [HEAD=absent EXPECT==present @8b627644]; pending copies: [HEAD=present EXPECT==absent @8b627644] -->
    <!-- files that hold an old name, which proves the search ran and sees the records: [HEAD=59 EXPECT>=40 @8b627644 GUARD MUTATION: rg not on the mise PATH, or rg reading a piped stdin, so the search lists nothing and the record rule would pass empty] -->
    <!-- unclassified lines of the record rule, in 14 files at HEAD: [HEAD=42 EXPECT==0 @8b627644] -->
    <!-- numstat of .claude/CLAUDE.md against the fork point, exactly "2 2": [HEAD=absent EXPECT==present] -->
    <!-- name-status: two R lines for the skills and two R lines for the todos moved from pending/ to completed/: [HEAD=absent EXPECT==present] -->
    <!-- changed record files and STATE.md: only the two completed rename todos: [HEAD=absent EXPECT==present] -->
  </verify>
  <done>Both rename todos are completed with an Outcome; the record rule reports no unclassified hit of either old
  name; no record file and not STATE.md changed beyond the two completed todos; `.claude/CLAUDE.md` differs from the
  fork point in exactly the two Project Skills rows; the full lint run, the doctor tests and every Gradle check of
  planning decision 5 pass on the committed tree.</done>
</task>

</tasks>

<source_audit>
| Source item (task description, both todos, work plan unit C7, author decisions 4 and 5 of 2026-12-20) | Plan coverage |
|---|---|
| GOAL: `complete-hand-made-pull-request` is `handle-outside-pull-request`, moved with `git mv` | Task 2 step 2, Task 2 verify (name-status R line) |
| GOAL: `codebase-map-citations` is `write-codebase-map`, moved with `git mv` | Task 1 step 2, Task 1 verify (name-status R line) |
| Frontmatter name of each skill | Task 1 step 2, Task 2 step 2, planning decision 2 (heading of the map skill too) |
| `.gitignore` exception of each skill | Task 1 step 1, Task 2 step 1; claude-tracking in both tasks and Task 3 |
| Entry in `governance/unmapped-skills.txt` (outside pull request skill) | Task 2 step 3, planning decision 7; skill-mapping step |
| `agent_skills` of `gsd-codebase-mapper` in `.planning/config.json` and `governance/gsd-config-policy.json` | Task 1 step 3, planning decision 8; checkGsdConfigPolicy and the agent-skills verb |
| ADR-0043, a dated note per rename | Task 1 step 5, Task 2 step 4, planning decision 6 |
| ADR-0004 (the mapper skill) with a dated note | Task 1 step 4, planning decision 6 |
| `docs/agent-skills-survey.md` | Task 1 step 6, Task 2 step 5 (R4 form of row 53) |
| Every citing skill | None cites either skill (`rg` at 8b627644); both skills change only their own front matter and heading |
| The doctor list, if any | `scripts/doctor.sh` lists no skill (planning decision 4) |
| Every live document of the codebase map | No map document names either skill (objective, owners list) |
| `.claude/CLAUDE.md` regenerated with one plain `generate-claude-md` run | Task 1 step 9, Task 2 step 8 (one plain run per rename; the generated file of the final commit is one plain run's output) |
| Historical records keep the old names | Planning decision 1 (R1 to R4, decided per file); Task 3 verify lists changed record files |
| Proof: `git grep -n` per old name finds only historical records | Planning decision 1, Task 3 verify (record rule), Task 3 step 5 (classification by `git grep -n`) |
| Proof: `mise x -- scripts/lint.sh` passes every step (skill-mapping, claude-tracking, claude-md, link-cycles included) | Tasks 1 and 2 (the five steps), Task 3 (full run) |
| Proof: `bash scripts/test-doctor.sh` passes | Task 3 verify |
| Proof: `./gradlew checkGsdConfigPolicy checkAdrs` passes | Tasks 1 to 3 verify, with spotlessCheck and the architecture suites (planning decision 5) |
| Both todos closed with an Outcome | Task 3 steps 1-3 |
| Apply ADR-0029 to every touched artifact as a whole | Planning decision 10, Task 3 step 6, output section |
| Live pending todos that cite the old names (`name-catalog-keys...`, `split-shipping...`) | Task 1 step 7, Task 2 step 6 |
| STATE.md left to the orchestrator | Planning decision 9, R3 of planning decision 1 |
| Governed paths with the Edit tool only; the `governance-approved` label | Planning decision 8 |
| Steps of `add-project-skill` (no `gsd-` prefix, one-line description, `.gitignore`, ADR-0043 note, mapping choice, ADR-0029 review, plain regeneration) | Tasks 1 and 2, planning decisions 2, 6, 7 and 10; the author's admission and naming are decisions 4 and 5 of 2026-12-20 |
| Branch `gsd/phase-4-skill-renames` | Task 1 precondition, Task 3 Outcome |
| REQ AIDEV-02, AIDEV-03 | AIDEV-02: the interim tracking of project skills (ADR-0043) keeps working under the new names; AIDEV-03: the selective tracking of `.claude/` (the `.gitignore` exceptions). Neither requirement line names a skill. |
</source_audit>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| repository configuration to every GSD agent spawn | `agent_skills` decides which instructions the codebase mapper reads; a path that does not resolve is skipped with only a warning |
| tracked `.claude/skills/` to every clone and CI | A skill that is not tracked under its new name exists on one machine only |
| the governed mapping list to the Lint job | `governance/unmapped-skills.txt` exempts a skill from mapping; a wrong entry fails the job or hides a skill |
| sources to the generated sections of `.claude/CLAUDE.md` | Every session reads the file; a hand edit inside the markers drifts from its source |
| completed records to readers of the history | Records state what happened under the old names; rewriting them falsifies the history |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-261221-vds-01 | Denial of service | `agent_skills` of `gsd-codebase-mapper` pointing at a missing directory, so the next remap runs without the map rules and brings back copies of owned rules | high | mitigate | Task 1 moves the skill and changes the entry and the policy in one commit; its verify requires the agent-skills verb to print the new `SKILL.md` and no WARNING line; `checkGsdConfigPolicy` |
| T-261221-vds-02 | Tampering | governed `.planning/config.json`, its policy and `governance/unmapped-skills.txt` | medium | mitigate | Edit tool only, so the hooks of ADR-0015 apply; numstat `1 1` for each JSON file; the literal entry-order gate and the reason-line gate for the list; the pull request needs the author's `governance-approved` label |
| T-261221-vds-03 | Tampering | generated sections of `.claude/CLAUDE.md` | medium | mitigate | Only `generate-claude-md` writes them (ADR-0028, deny hook); the claude-md lint step compares every section; numstat `2 2` against the fork point |
| T-261221-vds-04 | Tampering | a renamed skill tracked only locally, or a stray untracked copy | low | mitigate | Each `.gitignore` exception lands with its move; the claude-tracking step runs in every task |
| T-261221-vds-05 | Elevation of privilege | the outside pull request skill silently mapped into agent spawns, or listed without its reason | low | mitigate | The skill-mapping step fails on a skill that is both or neither and on an entry without a reason; the Task 2 gate pins the reason line of decision D-04 directly above the entry |
| T-261221-vds-06 | Repudiation | completed records rewritten to the new names | low | mitigate | Planning decision 1 keeps every record as written; the Task 3 gate lists the changed record files, which must be only the two completed rename todos |
| T-261221-vds-07 | Denial of service | a stale citation that sends an agent to an old, missing path (pending todo line references, ADR text) | medium | mitigate | The record rule gate of Task 3 fails on any live hit in any spelling |
| T-261221-vds-08 | Information disclosure | paths and names printed in logs | low | accept | Only repository paths and skill names are printed; all are public tracked files |
| T-261221-vds-SC | Tampering | npm, pip or cargo installs | low | accept | No package is installed; the gates run the tools pinned by `mise.toml` and `gradle/libs.versions.toml` |
</threat_model>

<verification>
- Every automated gate of Tasks 1-3 passes on the committed tree.
- `git diff -M --name-status origin/main...HEAD`, outside `.planning/quick/`, lists the two skill renames, the two todo
  moves and exactly the other files of `files_modified`; `.planning/STATE.md` is not among them.
- `mise x -- scripts/lint.sh` passes every step, and `mise x -- bash scripts/test-doctor.sh` passes.
- The record rule of planning decision 1 reports no live hit, and
  `git grep -n -i -E 'codebase[ _-]map[ _-]citations|complete[ _-]hand[ _-]made[ _-]pull[ _-]request'` shows only the R1
  paths, the R2 dated lines, the two R3 bullets and the two R4 cells.
</verification>

<success_criteria>
Both skills are tracked and met by every session and every GSD agent under `write-codebase-map` and
`handle-outside-pull-request`; every live citation names them; the old names remain only where a rule that one command
checks allows them; `.claude/CLAUDE.md` came from plain generator runs; both todos are closed; lint, the doctor tests and
the Gradle checks pass.
</success_criteria>

<output>
Create `.planning/quick/261221-vds-rename-two-project-skills-work-plan-unit/261221-vds-SUMMARY.md` when done. Besides
the usual sections it holds:

- the classification of every remaining hit of the old names per R1 to R4 (Task 3 step 5);
- the answers to the four review questions of ADR-0029 for every touched artifact as a whole, each "no" with its
  covering pending todo, its fix in this task, or the evidence for the orchestrator (planning decision 10);
- the owner of each rule the change touches, as the objective lists them;
- the note that the pull request touches the governed `.planning/config.json`, `governance/gsd-config-policy.json` and
  `governance/unmapped-skills.txt` and needs the author's `governance-approved` label;
- the note for the orchestrator that the two Pending Todos bullets of `.planning/STATE.md` (R3) go when it refreshes the
  section after the merge;
- a Verification list as `verify-before-commit` prescribes (each command verbatim, its result and the commit).
</output>
