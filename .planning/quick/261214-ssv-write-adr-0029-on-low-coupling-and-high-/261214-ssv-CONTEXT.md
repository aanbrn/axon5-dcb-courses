# Quick Task 261214-ssv: Write ADR-0029 on low coupling and high cohesion for every repository artifact, audit, and note the context_window decision - Context

**Gathered:** 2026-12-14
**Status:** Ready for planning

<domain>
## Task Boundary

Do the todo `.planning/todos/pending/2026-12-14-follow-low-coupling-and-high-cohesion-explicitly.md`:

- write ADR-0029, which owns low coupling and high cohesion for every repository artifact (skills, documents, ADRs,
  templates, scripts, planning procedures), including a definition of what an owner is;
- add a short Working Rules line to `.claude/CLAUDE.md`, outside the generated markers, that points to the ADR;
- add the automatic check and the review question decided below;
- audit the existing skills, ADRs, templates and `docs/tooling.md` and file the todos decided below;
- close the todo with an outcome.

Also add to `.planning/todos/pending/2026-12-10-plan-phase-4-and-review-its-plans-with-codex.md` that before
`/gsd-plan-phase 4` the author decides `context_window` in `.planning/config.json`, because `plan-phase.md` loads the
`LEARNINGS.md` of earlier phases only when it is at least 500000, and the key is unset (default 200000); the agent
proposes a value with its trade-off at that point.

</domain>

<decisions>
## Implementation Decisions

### Scope of artifacts
- Every artifact written and maintained in the repository falls under the rule.
- Agent auto-memory is never the owner of a project rule: a rule found there is routed to its owner in the repository by
  the `reconcile-knowledge` skill.
- The generated sections of `.claude/CLAUDE.md` are owned by their sources (ADR-0028); the rule applies to the sources.
- Installed GSD files (`.claude/gsd-core/`, GSD agents and commands) are out of scope: they are an upstream release the
  repository does not edit.

### What an owner is
- The owner of a rule is the one artifact where the rule is written: an ADR, `.claude/CLAUDE.md` (outside the generated
  markers), a project skill, a page in `docs/`, a template, a `.planning/codebase/` document or another planning source.
- A comment in a config file or in code owns only a fact about the line or block it sits on (for example why Renovate
  looks Axon Server up on Docker Hub). A rule that applies beyond that file needs a document owner.

### Automatic checks
- A lint step finds cycles in the links between skills, documents, templates and ADRs. Reason citations written as plain
  text (a record ID, a decision ID, a date) are not links and do not count.
- One purpose per artifact, one owner per rule and no copies stay a review question, added to the reviews of new skills
  and documents.
- Decided after research (author, 2026-12-14, option 1): links out of ADRs, upstream records (`docs/upstream/`) and
  Event Modeling pages (`docs/event-model/`) are reason citations, not dependencies: these records are the bottom of the
  graph. Links into them stay ordinary user-to-owner dependencies. Every other link between skills, documents,
  templates and the hand-written part of `.claude/CLAUDE.md` counts. The check covers that whole scope from the start,
  with no include or exclude list, and this task fixes the remaining 10-node cycle (`docs/tooling.md`, `.claude/CLAUDE.md`,
  `docs/templates/upstream-record.md` and 7 skills, see RESEARCH.md) so the step passes.
- Decided after the plan revision (author, 2026-12-14, alternative C): the record class also includes the planning
  history (`.planning/phases/`, `.planning/quick/`, `.planning/todos/`, `.planning/debug/`, `.planning/spikes/`,
  `.planning/seeds/`, `.planning/research/`, `.planning/notes/`, `.planning/RETROSPECTIVE.md`, the knowledge
  reconciliation log and the milestone audit) and `.planning/REQUIREMENTS.md`, because a requirement is an approved
  decision like an ADR and naming the artifact that fulfils it is traceability. Their outgoing links are citations; links
  into them are dependencies. `.planning/PROJECT.md`, `.planning/ROADMAP.md`, `.planning/STATE.md` and
  `.planning/codebase/*.md` are read as ordinary artifacts. The check reads the whole tracked scope with exactly this
  record class and no other include or exclude list; ADR-0029 states the record class and lists alternatives A, B and D
  in Considered Options. The two extra cuts (`.planning/PROJECT.md:128`, `docs/tooling.md:416`) are made in this task.
- Decided at the plan-checker escalation (author, 2026-12-14): proceed with the single plan (the per-plan file
  budget is a phase-plan heuristic; quick mode requires one plan). After the executor returns, the orchestrator has
  ADRs 0001-0028 read in full by audit agents in slices of about 200 KB (stop-and-report rule, coverage checked against
  line counts); their verdicts, in the plan's verdict format, replace the partial-depth ADR verdicts, and every ADR
  with a violation gets its own todo before verification.
- The check is a step of `scripts/lint.sh` (precedent: the `latin-script` and `claude-md` steps), with a shell test
  under the `env -i` rule; `scripts/lint.sh` is a governed path, so the pull request needs the author's
  `governance-approved` label (the orchestrator asks at merge).
- The review question is written once, in the Confirmation section of ADR-0029; `docs/tooling.md` ("Adding a project
  skill", "Reviews"), `docs/templates/adr.md` and `docs/templates/doc-page.md` get one pointer sentence each, no copy.
- `.planning/config.json` is not edited: the `context_window` note goes only into the plan-phase-4 todo.

### Found violations
- One todo per artifact that violates the rule, grouping all its violations; fixed after the ADR merges, each with its
  own review. The writing-for-readers todo already exists and counts as the first.

</decisions>

<specifics>
## Specific Ideas

- Candidate rules from the todo: one purpose and one reason to change per artifact, stated in one sentence; one owner
  per rule, written once and never copied; dependencies point one way, from the artifact that uses a rule to its owner,
  never back, with no cycle; reason citations justify a rule and are not dependencies.
- The pending todo "Route the learnings of phases 1-3 to their owners" depends on the owner definition.
- The ADR follows `docs/templates/adr.md` and passes `checkAdrs`; the author alone confirms that its text is clear.

</specifics>

<canonical_refs>
## Canonical References

- `.planning/todos/pending/2026-12-14-follow-low-coupling-and-high-cohesion-explicitly.md`
- `.planning/todos/pending/2026-12-14-route-the-learnings-of-phases-1-3-to-their-owners.md`
- `.planning/todos/pending/2026-12-14-keep-only-the-skill-s-own-rules-in-writing-for-readers.md`
- `docs/templates/adr.md`, `docs/adr/0028-generated-claude-md-sections.md`, `docs/adr/0026-one-narrow-decision-model-per-slice.md`
- `scripts/lint.sh` (where a new lint step is wired), `docs/tooling.md`

</canonical_refs>
