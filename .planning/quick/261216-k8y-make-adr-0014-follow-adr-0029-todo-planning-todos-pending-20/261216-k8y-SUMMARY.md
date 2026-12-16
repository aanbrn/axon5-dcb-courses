---
phase: quick-261216-k8y
plan: 01
subsystem: docs
tags: [adr, adr-0029, claude-code-skills, project-skills]
requires:
  - phase: ADR-0029
    provides: the four rules and the review question that this split applies to ADR-0014
provides:
  - ADR-0043, the interim placement of the five project skills before the plugin of AIDEV-02, split out of ADR-0014 in its current form
  - ADR-0014 narrowed to the admission of pinned third-party skills and MCP servers and the tracked-files rule, with owner citations instead of four copies
affects: [docs/tooling.md, ADR-0004, codebase map, .gitignore, scripts/doctor.sh, .planning/REQUIREMENTS.md, reconcile-knowledge skill]
actuals:
  tokens: 4700
  tasks: 3
  commits: 3
tech-stack:
  added: []
  patterns: [one ADR per reason to change, reason citations as plain-text IDs, citations of owners instead of copies]
key-files:
  created:
    - docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md
    - .planning/todos/completed/2026-12-14-make-adr-0014-follow-adr-0029.md
  modified:
    - docs/adr/0014-claude-code-skills-and-mcp-servers.md
key-decisions:
  - "ADR-0043 owns where the project's own skills live until the plugin of AIDEV-02 exists; ADR-0014 keeps third-party admission and the tracked-files rule"
  - "The review criteria are owned by docs/tooling.md, section Review criteria; the frequency rule by the routing of the reconcile-knowledge skill (with ADR-0032)"
  - "The two records cite each other by plain-text ID only, never by Markdown link"
requirements-completed: []
duration: about 40 min
completed: 2026-12-16
status: complete
plan_head_before: 1d7cb5d308e54b5ca48b8123a3ff40e2cfb2736c
plan_head_after: c7bb16b78cc94b16258692893ef5bf0d5afae263
commits: 3
---

# Phase quick-261216-k8y Plan 01: Make ADR-0014 follow ADR-0029 Summary

**The interim placement of the project's own skills (tracked in `.claude/skills/` until the plugin of AIDEV-02) now lives in ADR-0043; ADR-0014 decides only how third-party skills and MCP servers are admitted and which `.claude/` files are tracked, and cites the owners of the skill list, the DCB update steps and the review criteria instead of copying them.**

## Performance

- **Tasks:** 3 of 3
- **Files:** 2 ADRs changed (one new), 1 todo moved to `completed/`, this SUMMARY
- **Commits:** `0e96aeaf` (Task 1), `243dc13c` (Task 2), `c7bb16b7` (Task 3, the todo)

## Accomplishments

- ADR-0043 states the placement once: the rule and the amendment of AIDEV-02 and AIDEV-03, the five admitted skills with
  their dates and reasons, the controls, the exit to the plugin, the options with the day each was weighed, the
  consequences (the executor and the code fixer run the gate commands included), the confirmation, the pros and cons, the
  origin note and the revisit criterion. It cites the frequency rule, the mapping and the admitted paths by their owners.
- ADR-0014 names no project skill any more. It keeps the title, driver line 28, the spike-findings exception, D-40 to
  D-42, the vendored skills, the MCP rules and the Pros and Cons of the third-party options, cites ADR-0043 in the
  tracked-files rule, in one consequence and in a dated update note, and carries the execution day.
- Four copies became citations: the skill list (twice: the tracked-files rule and the Confirmation) cites the
  `claude-tracking` allow-list of `scripts/doctor.sh`; the DCB update steps cite the Update section of the README of
  the skill; the six review criteria cite `docs/tooling.md`, section Review criteria; the frequency rule is cited in
  ADR-0043 by its owner.
- The todo is closed with an Outcome note.

## Decisions

The planning decisions D-A to D-H applied as written:

- D-A: new record `docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md`, title as the plan gives it,
  `status: "accepted"`, `date` the execution day (2026-12-16), `decision-makers: ["repository author"]`, no aggregate
  subsection, no template comment, no optional empty keys.
- D-B: ADR-0043 is one consolidated statement in current form, not three dated sections side by side. The ordinal counts
  of ADR-0014's exceptions ("third", "fifth") are dropped.
- D-C: ADR-0043 states no per-skill `agent_skills` mapping. It names ADR-0004 once as the owner of the mapping.
- D-D: the frequency rule is cited by the routing of the `reconcile-knowledge` skill, with ADR-0032. The item expected
  ADR-0004 or ADR-0032; neither states the rule after batch 1 (ADR-0004 only records the move, ADR-0032 leaves the
  routing to the skill), so the skill is the only record that holds it.
- D-E: `docs/tooling.md`, section Review criteria, owns the six criteria. Reasons: the More Information of ADR-0014
  already named it as the holder of the review criteria; its list is the fuller current form (point 2 names hooks,
  scripts, MCP or LSP configuration and run-time downloads); the page applies the criteria in its survey table and in the
  update of the vendored skills, so a change of a criterion is one edit of one page; and ADR-0014 keeps the decision that
  each admission is approved by the author, which its title states.
- D-F: ADR-0014 keeps its file name, title and driver line 28. The tracked-files rule names the narrow exceptions by kind
  and cites the allow-list; the Confirmation lost its second copy of the paths; the Bad consequence on the four kinds of
  hole now says "the project skills of ADR-0043".
- D-G: the two records cite each other by plain-text ID; ADR-0014 names `docs/tooling.md`, `scripts/doctor.sh` and the
  README by path in code spans.
- D-H: the todo moved with `git mv` and a plain `git commit`, not `gsd-tools query commit` (UP-0033).
- The starting commit of Task 1 is `1d7cb5d308e54b5ca48b8123a3ff40e2cfb2736c`, the same as `plan_head_before`. Step 1 of
  Task 1 found the tracked paths in `.gitignore` and in the `claude-tracking` allow-list of `scripts/doctor.sh`, the
  aggregate annotation of `REUSE.toml`, AIDEV-02 and AIDEV-03 and the `agent_skills` block as the plan states them.

## Move map

Lines are those of `docs/adr/0014-claude-code-skills-and-mcp-servers.md` at the batch base (`1d7cb5d3`).

| ADR-0014 passage (line) | Destination | Form |
| --- | --- | --- |
| 39-41 option bullet of `verify-touched-modules` (2026-11-30) | ADR-0043 Considered Options | consolidated into one list of options, each with the day it was weighed |
| 42-44 option bullet of the three memory-audit skills (2026-12-10) | ADR-0043 Considered Options | consolidated |
| 45-47 option bullet of `writing-for-readers` (2026-12-12) | ADR-0043 Considered Options | consolidated |
| 61-67 list of every skill directory in the tracked-files rule | ADR-0014 tracked-files rule: kinds of exception, ADR-0043 and the `claude-tracking` allow-list | replaced by a citation of its owner |
| 68-71 spike-findings explanation, ignored GSD installation | ADR-0014 | verbatim |
| 76-78 six review criteria in the survey bullet | `docs/tooling.md`, section Review criteria | replaced by a citation of its owner |
| 104-105 README "holds the verify and update steps" | ADR-0014 | verbatim |
| 108-112 reasons against a Renovate manager | ADR-0014 | verbatim (the decision keeps its reasons) |
| 112-114 "The update is by hand: check whenever ... in the pull request" | the Update section of the README of the DCB skill | replaced by a citation of its owner |
| 149-167 section Project skill before the plugin | ADR-0043 "The admitted skills", "Controls", "Exit" | consolidated; the sentence on the plugin and on `.claude/skills/` became drivers; the per-skill mapping statement dropped (D-C) |
| 169-185 section Project skills from the memory audit | ADR-0043 "The admitted skills", "Controls", "Exit" | consolidated; the restated frequency rule replaced by its owner (D-D); the governance of the GSD capability that names `reconcile-knowledge` left to ADR-0032 |
| 187-201 section Project skill for texts people read | ADR-0043 "The admitted skills", "Controls", "Exit" | consolidated; the "not mapped" statement dropped (D-C) |
| 231 Good consequence on the executor and the code fixer | ADR-0043 Consequences | verbatim |
| 234-236 Bad consequence, four kinds of hole | ADR-0014 | reworded: "the project's verification skill" became "the project skills of ADR-0043" |
| 247-251 Confirmation, "Its tracked-file check names ..." | ADR-0014 Confirmation | replaced by a citation of the `claude-tracking` step of `scripts/doctor.sh`; the strip-and-hash sentence kept |
| 293-301 Pros and Cons, tracking a project skill | ADR-0043 Pros and Cons of the Options | consolidated; the ordinals "third" and "fifth" dropped because they depend on another record's list |
| 316-320 Decisions line, three project-skill decisions | ADR-0043 More Information | moved; ADR-0014 keeps the other decisions and the sentence on what `docs/tooling.md` holds |
| 326-328 revisit sentence that moves the five skills into the plugin | ADR-0043 More Information and "Exit" | moved |
| front matter `date` | ADR-0014 and ADR-0043 `2026-12-16` | updated with the dated note |
| (new) update note | ADR-0014 More Information, last bullet; ADR-0043 More Information, first bullet | new, each names the other record by plain ID |

Not moved, deliberately: lines 9-28 (Context and drivers), 48-52 and the options of D-39 to D-42, 94-147 (vendored
skills), 203-221 (MCP servers), 223-241 apart from the two consequences above, 255-291 and 303-312, and the related
line of More Information.

## ADR-0029 review

The three questions of the Confirmation section of ADR-0029.

| Question | ADR-0014 | ADR-0043 |
| --- | --- | --- |
| 1. Purpose in one sentence, one reason to change? | Yes: how pinned third-party skills and MCP servers are admitted and which `.claude/` files are tracked for them; it changes with a new third-party skill or server. | Yes: where the project's own skills live until the plugin of AIDEV-02 exists; it changes when a project skill is admitted or when the plugin lands. |
| 2. Every rule written only here, copied from no owner and by no other artifact? | No, and it predates the split: other artifacts copy its reasons against a Renovate manager (`docs/tooling.md:890-897`, the README of the DCB skill, lines 59-63). The record states each rule once and cites the four owners above. Owners: the todo `2026-12-14-make-docs-tooling-md-follow-adr-0029.md` for the page; none for the README (see the notes). | No, and it predates the split: the interim placement is restated in `docs/tooling.md`, ADR-0004, `.planning/REQUIREMENTS.md`, the codebase map, the comments of `.gitignore` and `scripts/doctor.sh` (second table below). The record states each rule once, with the frequency rule, the mapping and the admitted paths cited by their owners. |
| 3. Every link points to the owner of something it uses, none back to a user or only mentioning another artifact? | Yes: it names ADR-0043 as the owner of the project-skill exception that its tracked-files rule lists, and `docs/tooling.md`, the README of the DCB skill and `scripts/doctor.sh` as the owners of what it cites. No Markdown link. | Yes: it names ADR-0014 as the owner of the tracked `.claude/` files, ADR-0004 as the owner of the mapping, ADR-0032 as the record that leaves the frequency rule to the skill, ADR-0013 for the texts of `upstream-contribution` and ADR-0029 for the review question. The two records cite each other by plain ID, which ADR-0029 (rule 4) treats as reason citations. |

A "no" here is a finding, never a verdict on clarity. No "no" was caused by this plan, so no fix commit was needed.

## Citations of ADR-0014

`git grep -n -e 'ADR-0014' -e '0014-claude-code'` outside ADR-0014, ADR-0043, `.planning/todos`, `.planning/quick`,
`.planning/phases` and `.planning/quick-batches`, at the final commit.

Verdicts: (a) a moved rule, to repoint to ADR-0043, with the owner of the change; (b) a rule that stays in ADR-0014;
(c) no rule, a planning or debug record.

| File and line | Cites | Lives now in | Verdict and owner |
| --- | --- | --- | --- |
| `docs/tooling.md:1025` | "The project skills (ADR-0014), each admitted by name" | ADR-0043 | (a) the todo `2026-12-14-make-docs-tooling-md-follow-adr-0029.md` |
| `docs/tooling.md:1034` | "Adding a project skill" lists ADR-0014 among the places to change | ADR-0043 | (a) the same todo |
| `.gitignore:13` | "the project's verify-touched-modules skill is a third narrow exception" | ADR-0043 | (a) governed file; no pending todo |
| `.gitignore:23` | "the project skills upstream-contribution, orchestrate-gsd, ..." | ADR-0043 | (a) governed file; no pending todo |
| `scripts/doctor.sh:936` | the comment of the `claude-tracking` step cites ADR-0014 for the whole list | ADR-0043 for the project skills | (a) governed file; no pending todo |
| `.planning/REQUIREMENTS.md:213` | AIDEV-02 interim exception "(ADR-0014)" | ADR-0043 | (a) no pending todo |
| `docs/adr/0004-gsd-configuration.md:200` | the verification skill is tracked as a narrow exception "(ADR-0014)" | ADR-0043 | (a) a record; no pending todo |
| `.planning/REQUIREMENTS.md:214` | AIDEV-03 tracked files "(ADR-0014 ...)" | ADR-0014 for the rule; its project-skill clause is ADR-0043's | (b) stays; the clause follows with line 213 |
| `.claude/skills/dynamic-consistency-boundaries/README.md:14` | "ADR-0014, Vendored skill" | ADR-0014 | (b) stays |
| `.claude/skills/dynamic-consistency-boundaries/README.md:19` | exit of the vendored skill "(ADR-0014)" | ADR-0014 | (b) stays |
| `.claude/skills/dependency-conflict-resolver/SKILL.md:6` | project note, vendored skill | ADR-0014 | (b) stays |
| `.claude/skills/spring-context-di-reasoning/SKILL.md:6` | project note, vendored skill | ADR-0014 | (b) stays |
| `.gitignore:11` | vendored DCB skill | ADR-0014 | (b) stays |
| `.gitignore:15` | vendored Kotlin backend skills | ADR-0014 | (b) stays |
| `config/agent-skills/kotlin-backend-agent-skills.properties:2` | the pin of the vendored skills | ADR-0014 | (b) stays |
| `docs/adr/0004-gsd-configuration.md:189` | vendored DCB skill, SHA in the README | ADR-0014 | (b) stays |
| `docs/adr/0004-gsd-configuration.md:203` | vendored Kotlin backend skills | ADR-0014 | (b) stays |
| `docs/adr/0004-gsd-configuration.md:228` | vendored skills, mapping | ADR-0014 | (b) stays |
| `docs/adr/0012-dependency-licence-policy.md:83` | npm developer tools, AIDEV-04 gate | ADR-0014 | (b) stays |
| `docs/adr/0028-generated-claude-md-sections.md:92` | marketplace and mise rules for agent tooling | ADR-0014 | (b) stays |
| `.planning/codebase/INTEGRATIONS.md:188` | MCP servers | ADR-0014 | (b) stays |
| `docs/tooling.md:928` | vendored skills and Kotlin backend skills | ADR-0014 | (b) stays |
| `.planning/STATE.md:158` | the todo line, path under `pending/` | the todo is now in `completed/` | (c) the batch completion updates it |
| `.planning/STATE.md:236` | quick task 261125-pep | no rule | (c) planning history, stays |
| `.planning/ROADMAP.md:160` | plan 02-23 | no rule | (c) planning history, stays |
| `.planning/RETROSPECTIVE.md:28` | retrospective note | no rule | (c) planning history, stays |
| `.planning/debug/knowledge-base.md:72` | a debug fix record | no rule | (c) debug record, stays |
| `.planning/debug/knowledge-base.md:73` | the files that fix changed | no rule | (c) debug record, stays |
| `.planning/debug/resolved/subscribe-race-test-hang.md:334` | the caveat of ADR-0004 and ADR-0014 | no rule | (c) debug record, stays |
| `.planning/debug/resolved/subscribe-race-test-hang.md:364` | file list of the fix | no rule | (c) debug record, stays |

Planning records that name ADR-0014 stay as they are (ADR-0029, rule 4): `.planning/todos/` 8 files with 29 lines,
`.planning/quick/` 30 files with 274 lines, `.planning/phases/` 3 files with 16 lines and `.planning/quick-batches/` 1
file with 2 lines, besides this item's own plan and the closed todo.

Copies that cite no ADR, each with its owner and the todo that owns the change:

| File and line | What it restates | Owner of the change |
| --- | --- | --- |
| `docs/tooling.md:1026-1027`, `:1029-1030` | the interim exception and that every project skill moves into the Phase 8 plugin | `2026-12-14-make-docs-tooling-md-follow-adr-0029.md`; ADR-0043 is the owner |
| `docs/adr/0004-gsd-configuration.md:194-199` | the reason for `verify-touched-modules` and its interim exception | none; ADR-0043 is the owner |
| `docs/adr/0004-gsd-configuration.md:519-520` | a revisit criterion that names the plugin taking the skill over | none; ADR-0043 is the owner |
| `.planning/codebase/STRUCTURE.md:45` | "three project skills" (stale) | `2026-12-14-make-the-codebase-map-follow-adr-0029.md`; regenerated by the map |
| `.planning/codebase/INTEGRATIONS.md:190` | the list of project skills (stale) | the same codebase-map todo |
| `docs/tooling.md:811-812` | the frequency rule | `2026-12-14-make-docs-tooling-md-follow-adr-0029.md`; the owner is the routing of `.claude/skills/reconcile-knowledge/SKILL.md` (route b) |
| `.claude/CLAUDE.md:535` | the lead of `## Working Rules` restates the frequency rule | `2026-12-14-make-the-hand-written-claude-md-follow-adr-0029.md` |
| `docs/adr/0032-knowledge-reconciliation-before-a-phase-ships.md:13-15` | leaves the routing to the skill (the record that cites the owner, no copy) | `2026-12-14-make-the-reconcile-knowledge-skill-follow-adr-0029.md` makes the skill the only owner |
| `docs/tooling.md:890-897`, `.claude/skills/dynamic-consistency-boundaries/README.md:49-50` and `:59-63` | the reasons against a Renovate manager and the DCB update steps | the tooling page: its todo; the README: none (it is the owner of the steps) |
| `docs/tooling.md:931-944` | the owner of the review criteria | `2026-12-14-make-docs-tooling-md-follow-adr-0029.md`; its item on one owner of the review criteria is settled here |
| `.planning/config.json` (`agent_skills`) and `docs/adr/0004-gsd-configuration.md:164-181` | the mapping: `writing-for-readers` is mapped to `gsd-executor` and `gsd-doc-writer` in the config, but the mapping list of ADR-0004 does not name it | none; ADR-0004 and the config own it (see the notes) |

## Notes for the orchestrator

- `checkAdrs` in this worktree reports exactly the gap lines of ADR-0040, ADR-0041 and ADR-0042, the records of the
  sibling items. The merged batch must run `mise x -- ./gradlew checkAdrs --console=plain` and find
  `build/reports/governance/adrs.txt` empty.
- `.planning/STATE.md:158` still points to `.planning/todos/pending/2026-12-14-make-adr-0014-follow-adr-0029.md`; the
  batch completion updates it to the closed todo.
- The frequency-rule owner differs from the item's expectation (decision D-D): neither ADR-0004 nor ADR-0032 states it
  after batch 1, so ADR-0043 cites the routing of the `reconcile-knowledge` skill and ADR-0032.
- The citations of verdict (a) in governed files (`.gitignore:13` and `:23`, the comment of `scripts/doctor.sh:936`) and
  in `.planning/REQUIREMENTS.md:213`, `docs/adr/0004-gsd-configuration.md:200` and the copies of ADR-0004 at `:194-199`
  and `:519-520` are named by no pending todo, so a todo should take them. This item edits none of them.
- The mapping list of ADR-0004 (lines 164-181) lacks the addition of 2026-12-12: `writing-for-readers` is mapped to
  `gsd-executor` and `gsd-doc-writer` in `.planning/config.json`. ADR-0014 called it unmapped; that statement went with
  the move and ADR-0043 states no mapping. No todo covers the drift in ADR-0004.
- The item of the todo `2026-12-14-make-docs-tooling-md-follow-adr-0029.md` that asks for one owner of the review
  criteria is settled: `docs/tooling.md`, section Review criteria, owns them (decision D-E).
- The gate of Task 1 contains `grep -qx 'decision-makers: ["repository author"]'`, where the brackets are read as a
  regular expression and match one character, so the check cannot match the line that decision D-A prescribes. It was run
  as a fixed-string match (`-qxF`) in a copy outside the repository; the plan file is unchanged.

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 1 - Bug] Task 1 gate matched a regular expression where a literal line was meant**
- **Found during:** Task 1
- **Issue:** `grep -qx 'decision-makers: ["repository author"]'` treats `[...]` as a character class, so the gate exits 1
  without output for a correct file.
- **Fix:** Ran the gate with `grep -qxF` for that one check, in a copy kept in the scratchpad. The ADR content follows
  decision D-A and needed no change.
- **Files modified:** none in the repository
- **Verification:** the whole gate then passed (Prettier, Vale, typos, link-cycles, latin-script, `checkAdrs`).

**Total deviations:** 1 (a defect of a check, no repository change). **Impact on plan:** none; the plan executed as
written, and the correction of the check is for the orchestrator to carry into later plans.

## Issues Encountered

None besides the gate defect above.

## Known Stubs

None.

## Threat Flags

None. The change adds no endpoint, no auth path, no file access and no schema.

## Verification

All commands ran from the worktree root on the committed tree (HEAD `c7bb16b7`; the SUMMARY is untracked).

| Command | Result | Commit |
| --- | --- | --- |
| `mise x -- npx --yes prettier@3.10.2 --check docs/adr/0014-claude-code-skills-and-mcp-servers.md docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md` | `All matched files use Prettier code style!` | `c7bb16b7` (also `0e96aeaf`, `243dc13c`) |
| `rm -f build/reports/governance/adrs.txt; mise x -- ./gradlew checkAdrs --console=plain` | fails as expected in this worktree: the report holds only `ADR-0040`, `ADR-0041` and `ADR-0042 is missing; numbering runs from 0001 without gaps`, the sibling records; nothing else | `c7bb16b7` (also `0e96aeaf`, `243dc13c`) |
| `mise x -- ./gradlew spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain` | `BUILD SUCCESSFUL` | `c7bb16b7` |
| `mise x -- scripts/lint.sh` | `lint summary: 14 steps, 14 passed, 0 failed, 0 skipped, 0 partial` | `c7bb16b7` |
| `mise x -- scripts/lint.sh vale typos link-cycles latin-script` | 4 of 4 passed | `0e96aeaf`, `243dc13c` |
| the three `<automated>` gates of the plan | passed (Task 1 with the `-qxF` correction named under Deviations); Task 3's passed as written | `0e96aeaf`, `243dc13c`, `c7bb16b7` |

No Kotlin or Gradle file changed, so Qodana did not run. The pre-commit hook (format, gitleaks, reuse, typos, vale,
editorconfig) passed on each commit.

## Self-Check: PASSED

- Files: `docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md`,
  `docs/adr/0014-claude-code-skills-and-mcp-servers.md` and
  `.planning/todos/completed/2026-12-14-make-adr-0014-follow-adr-0029.md` exist; the todo is gone from `pending/`.
- Commits `0e96aeaf`, `243dc13c` and `c7bb16b7` are ancestors of HEAD.
