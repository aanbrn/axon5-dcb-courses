# Quick Task 261210-jq8: Audit the project memory into procedures and build a knowledge reconciliation step - Context

**Gathered:** 2026-12-10
**Status:** Ready for planning

<domain>
## Task Boundary

1. One-off audit of Claude's auto-memory for this project
   (`/Users/afanasyev/.claude/projects/-Users-afanasyev-Development-axon5-dcb-courses/memory/`): classify every memory as
   (a) repository script or tooling, (b) project procedure for `.claude/CLAUDE.md`, (c) a new project skill under
   `.claude/skills/` (at least `upstream-contribution`, complementing ADR-0013), (d) stays in memory as personal working
   style, or (e) stale or wrong (delete, or move to `.planning` as a todo or seed). Do not duplicate what the
   repository already records (CLAUDE.md "Agent Git Workflow", the verify-touched-modules skill, the ADRs); reference
   it instead.
2. A project skill `reconcile-knowledge` and a GSD capability that calls it through a step hook at `ship:pre` of each
   phase: run `/gsd-extract-learnings` for the phase, review the memories created or changed since the last
   reconciliation, classify them with the categories above, and route them (project knowledge into the phase
   LEARNINGS.md, procedures into CLAUDE.md or a skill, personal style stays, stale entries go). Every promotion needs
   the author's approval. `features.global_learnings` stays off. If a project-defined capability is not supported or
   clashes with the governance rules (ADR-0015, the GSD config policy), stop and report the options to the author.
3. ADR-0004 records the decision; `docs/tooling.md` describes the procedure.

</domain>

<decisions>
## Implementation Decisions

### Approval of the memory classification
- One table: each memory, its target (script, CLAUDE.md, skill, stays, delete or move to `.planning`) and the reason.
  The author approves it as a whole and names only the exceptions.
- The table is shown to the author before any change to the memory or to the repository that follows from it.
  Memory files are edited by the orchestrator only after that approval.

### Local mirror of the CI lint job
- One script for both: the lint steps move into a repository script (for example `scripts/ci/lint.sh`) that the CI
  lint job and the developer both run, so the two cannot drift. This changes `.github/workflows/ci.yml` (governed).
- The current scratch mirror
  (`/private/tmp/claude-501/-Users-afanasyev-Development-axon5-dcb-courses/4869e5f8-6bcc-481f-b6c0-b7049ad8fd53/scratchpad/ci-lint.sh`)
  is a reference for the step list only; the CI job is the source of truth.

### CLAUDE.md or skills
- Frequency rule: `.claude/CLAUDE.md` gets only short rules needed in almost every session (for example how quick and
  docs branches ship, no half measures, a full check of the touched modules after fixes). Long procedures for rare
  situations (upstream contributions, knowledge reconciliation, agent dispatch details) become project skills.

### Approved after research (author, 2026-12-10)
- The Q1 classification table in `261210-jq8-RESEARCH.md` is approved as a whole, with no exceptions: 5 memories
  become a short `.claude/CLAUDE.md` section, 13 go to the skills `upstream-contribution` (8) and `orchestrate-gsd`
  (5), 2 become tooling or documentation (#29 → `scripts/lint.sh`; #1 stays in memory until the skills survey), 11
  are deleted or moved to `.planning` todos, 9 stay in memory.
- The repository contradictions found by the research are fixed in this task: ADR-0013 step 4 (`qodana.recommended`
  → the committed IDE profile plus a planted probe, the author's choice of 2026-12-08), `docs/tooling.md`
  editorconfig-checker `hook` claim (add the lefthook job), and the stricter CodeRabbit rule (#18) as an ADR-0013
  amendment.
- Capability: project scope (`--scope project`, installed per clone and per worktree), advisory only (an
  `orchestrator` contribution at `ship:pre` naming the `reconcile-knowledge` skill, no blocking gate), a doctor check
  and a ship-time self-check in the skill against the silent per-worktree miss, and an ask rule for
  `capability install` in `.claude/settings.json`. Source under `governance/gsd-capabilities/reconcile-knowledge/`.
- The plan starts with a spike in a scratch project with a temporary `GSD_HOME`; if the spike does not show the
  contribution active in `loop render-hooks ship:pre`, stop and report to the author before touching the repository.
- The non-English-text lint step is out of scope: record it as a todo.
- Memory files are edited by the orchestrator, not the executor, after the repository changes are merged.

### Claude's Discretion
- The exact script name and location, the mise task wiring, the skill names other than `upstream-contribution` and
  `reconcile-knowledge`, and how the capability is packaged, within the rules above and the research findings.

</decisions>

<specifics>
## Specific Ideas

- Repository artifacts are in English and carry no personal facts about the author.
- Planning, PR and approval follow the project's usual path: branch `gsd/phase-4-knowledge-reconciliation`,
  `gh pr create` with squash auto-merge, `governance-approved` label by the author.

</specifics>

<canonical_refs>
## Canonical References

- `.claude/CLAUDE.md` (Agent Git Workflow, Build Rules, GSD Workflow Enforcement)
- `docs/adr/0004-gsd-configuration.md`, `docs/adr/0013-upstream-records-and-workaround-markers.md`,
  `docs/adr/0014-claude-code-skills-and-mcp-servers.md`, `docs/adr/0015-*.md` (governed paths)
- `docs/tooling.md` (Reviews, GSD updates, Tracked Claude Code files)
- `.github/workflows/ci.yml` (lint job)
- `.claude/gsd-core/workflows/extract-learnings.md`, `.claude/gsd-core/workflows/graduation.md`,
  `.claude/gsd-core/workflows/ship.md`, `.claude/gsd-core/bin/lib/capability-*.cjs`

</canonical_refs>
