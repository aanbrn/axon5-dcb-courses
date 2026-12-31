---
status: "accepted"
date: "2026-12-23"
decision-makers: ["repository author (quick tasks 261213-sp9 and 261213-v8a, 2026-12-13)"]
---

# ADR-0028: The GSD-managed sections of CLAUDE.md hold only what generate-claude-md writes

## Context and Problem Statement

Agents read `.claude/CLAUDE.md` at the start of every session, so what it says shapes every change that follows. GSD
writes seven of its sections between a start marker line and an end marker line: Project, Technology Stack, Conventions,
Architecture, Project Skills, GSD Workflow Enforcement and Developer Profile. Each one is copied from a source: the
Project section from `.planning/PROJECT.md`, the next three from the codebase map in `.planning/codebase/`, the skills
table from the `description` in the front matter of each skill. The rest of the file, such as Decision Precedence, Build
Rules and Working Rules, is written by hand.

Two things went wrong with the generated part.

Hand text went inside a section. GSD's wrap-up steps after a spike or a sketch ask the agent to add a routing line for
the new skill, and they do not say where. The lines landed inside the Project Skills section (commits 9ae2d94b, 5d73cf95
and d1cfa670). `generate-claude-md --auto` then kept the section as edited, so new skills never appeared in the table,
until commit 11dce00 handed the section back to the generator on 2026-12-05.

Sections went stale. The decision of 2026-12-05 left the stack, conventions and architecture sections as they were,
because four defects of the generator ([UP-0022](../upstream/0022-gsd-claude-md-link-mode-relative-imports.md),
[UP-0023](../upstream/0023-gsd-claude-md-embed-mode-drops-content.md),
[UP-0024](../upstream/0024-gsd-skill-description-folded-scalar.md) and
[UP-0025](../upstream/0025-gsd-claude-md-auto-false-manual-edit.md)) made a regeneration lose or mangle text. By
2026-12-13 the stack section was still the early research snapshot and the other two were GSD's fallback text, because
`/gsd-map-codebase` does not refresh the file
([UP-0027](../upstream/0027-gsd-map-codebase-claude-md-not-refreshed.md)). GSD records nothing about what it wrote, so it
cannot tell a hand edit from its own text ([UP-0034](../upstream/0034-gsd-claude-md-section-fingerprint.md)).

The question is how to keep the generated part of the file saying what its sources say, when the tool that writes it
cannot help.

## Decision Drivers

- A section says what its source says, and exactly one writer produces that text.
- A fault is stopped at the edit, again before the push and again in CI.
- No list of expected differences, because such a list grows until it hides the next real drift.
- The repository holds no personal data, so a generated developer profile stays out.
- An agent that is stopped learns where the text belongs, instead of only being refused.

## Considered Options

- A rule in Working Rules alone.
- The rule and a lint step that compares the file with the generator's output.
- The rule, the lint step and a hook that denies a file-tool edit inside a managed section (chosen).
- An allowlist of the differences the project accepts.

## Decision Outcome

Chosen option: "the rule, the lint step and a deny hook", because each layer closes a gap of the one before it. A rule
alone relies on an agent reading it at the right moment. A lint step alone speaks only at the next lint run, after the
edit, and cannot tell an agent where the text belongs before it writes. The hook speaks at the edit. The lint step still
stands behind it, because the hook sees only the file tools and not a write made from a shell.

Part A, quick task 261213-sp9, delivered the strict gate:

- `.claude/CLAUDE.md` was regenerated in place with a plain run of the pinned GSD (never `--auto`), so every managed
  section equals what the generator writes. Every later run also starts from the committed file and never from a new
  one, which would lose the hand-written sections. The hand-written Decision Precedence section shrank to the general
  rule and to the key decisions that the generated sections do not state.
- The `claude-md` step of `scripts/lint.sh` copies the file without its Developer Profile section, runs
  `generate-claude-md` of the pinned GSD on the copy, and compares every section with the committed one by name, the
  start marker included. It never writes the committed file. It runs node under `env -i` with an empty `GSD_HOME`, so no
  user-level GSD state changes the text, and it proves with `runtime-identity` that the installation is `@opengsd/gsd-core`
  at the version of `governance/gsd-version`. A linked worktree uses the installation of its main checkout. The step
  fails and never skips when a source is missing and the generator fell back to placeholder text, when the generator
  fails, when the markers are malformed, when a section is on one side only, or when an untracked skill would change the
  table here and not in CI.
- The Developer Profile section is compared with the placeholder that GSD writes when a file has none, instead of being
  skipped.

Part B, quick task 261213-v8a, added the front layer:

- The bullet "Generated sections." at the end of Working Rules states the rule.
- The hook `scripts/governance/deny-claude-md-managed-edit.sh`, registered for `Edit|Write|MultiEdit` in
  `.claude/settings.json`, computes the text of a file named `CLAUDE.md` as the call would leave it, compares the
  managed sections before and after, and denies the call when one changes, appears, disappears or ends up with broken
  markers. Its reason names each section, says where the text belongs (the same map the lint step prints), gives the
  regeneration command and says that a project skill needs no routing line. When it cannot tell what a call does, it
  asks; it never answers allow.

Three sub-decisions shaped this:

- **How CI gets the generator.** The Lint job reads `governance/gsd-version`, runs `npm pack --ignore-scripts` of
  `@opengsd/gsd-core` at that version (npm checks the tarball against the registry's integrity value, and no lifecycle
  script and no dependency is installed), unpacks only `package/gsd-core` into the ignored `.claude/gsd-core/` and writes
  `VERSION` from the `package.json` inside the tarball. This beat tracking the installation in git, which the tracking rules of
  [ADR-0014](0014-claude-code-skills-and-mcp-servers.md) do not allow, a mise `npm:` tool, which is a second GSD pin to
  keep in step with `governance/gsd-version`, and the full installer, which runs install logic and installs
  dependencies.
- **Deny instead of ask.** An edit inside a managed section is never right, so a prompt would only invite a wrong yes
  and wear down the attention that the governed-path prompts of [ADR-0015](0015-governance-hooks-for-worktrees-and-merges.md)
  need. A denial with a reason also teaches the agent the right place in the same turn.
- **The profile is compared, not skipped.** A generated profile describes a person, and the repository holds no personal
  facts. Comparing the section with the placeholder keeps the section covered and keeps the profile out.

### Consequences

- Good, because every session reads sections that equal their sources, and a drift fails the lint run and the Lint job.
- Good, because an agent that reaches for a managed section is told where the text belongs before it writes.
- Good, because one map of "where the text belongs", in `scripts/lib/claude-md-sections.sh`, feeds the lint failure and
  the hook reason.
- Bad, because a GSD workflow that changes `.planning/PROJECT.md` or the codebase map, a changed skill description and
  every GSD pin bump need a regeneration of the file in the same change.
- Bad, because the embed summary of the generator is lossy ([UP-0023](../upstream/0023-gsd-claude-md-embed-mode-drops-content.md)).
  The author accepted that on 2026-12-13.
- Bad, because the Lint job downloads one npm tarball.
- Bad, because every file-tool edit runs one more hook. It leaves after reading the file name when the file is not a
  `CLAUDE.md`.
- Bad, because a write made from a shell is caught by the lint step only.
- Bad, because Claude Code reads hooks when a session starts, so the hook applies to sessions started after it lands.

### Confirmation

- The `claude-md` step of `scripts/lint.sh`, run before every push and in the Lint job, with its cases in
  `scripts/lint/test-claude-md.sh`, and the check of the fetch step in `scripts/test-lint.sh`.
- `scripts/governance/test-deny-claude-md-managed-edit.sh` for the hook and its registration, run by the
  `shell-tests-and-isolation` step of `scripts/lint.sh`.
- The bullet "Generated sections." in Working Rules of `.claude/CLAUDE.md`.

## Pros and Cons of the Options

### A rule in Working Rules alone

- Good, because it costs nothing to run.
- Bad, because nothing notices a violation, and the earlier routing lines were added by GSD's own steps, which the rule
  does not reach.

### The rule and a lint step

- Good, because a drift cannot reach `main`, whoever or whatever wrote it, a shell write included.
- Bad, because it speaks after the edit, so the agent finds out at the next lint run and has to redo the change.

### The rule, the lint step and a deny hook (chosen)

- Good, because the agent is stopped at the edit and told where the text belongs, and the lint step still covers the
  writes the hook cannot see.
- Bad, because there is one more hook to keep in step with the lint step; both read the section map and the marker
  grammar from one sourced file, which keeps them in step.

### An allowlist of the differences the project accepts

- Good, because it would let hand text stay inside a section.
- Bad, because the list is the exact thing that hides the next drift, and nobody reads it once it is long.

## More Information

- The upstream records behind the decision:
  [UP-0022](../upstream/0022-gsd-claude-md-link-mode-relative-imports.md),
  [UP-0023](../upstream/0023-gsd-claude-md-embed-mode-drops-content.md),
  [UP-0024](../upstream/0024-gsd-skill-description-folded-scalar.md),
  [UP-0025](../upstream/0025-gsd-claude-md-auto-false-manual-edit.md),
  [UP-0027](../upstream/0027-gsd-map-codebase-claude-md-not-refreshed.md) and
  [UP-0034](../upstream/0034-gsd-claude-md-section-fingerprint.md). None of them is a workaround, because the gate is a
  project rule that stays when GSD fixes the defects.
- [ADR-0015](0015-governance-hooks-for-worktrees-and-merges.md) governs how the author confirms governed changes. This
  decision is separate: it decides who writes the managed text, and its hook denies where that one asks.
- The headers of `scripts/lint/claude-md.sh` and `scripts/governance/deny-claude-md-managed-edit.sh` describe the lint
  step and the hook.
- Updated on 2026-12-22 (quick task 261222-jvr): no decision changed. The list of sections, the place where the text of
  each belongs, derived from its source, and the grammar of the markers live in one sourced file,
  `scripts/lib/claude-md-sections.sh`, which the `claude-md`, `claude-md-citations` and `link-cycles` steps of
  `scripts/lint.sh` and the hook read
  ([ADR-0029](0029-low-coupling-and-high-cohesion-for-every-artifact.md), rule 2). The hook splits a file with the `awk`
  splitter of that file instead of a `jq` copy, loads it only for a file named `CLAUDE.md`, and asks when it cannot load
  or use it or when a text holds a NUL byte. The entry `scripts/lib/**` of `governance/governed-paths.txt` governs it.
- Updated on 2026-12-22 (quick task 261222-n01): no decision changed. The `claude-md` check moved from
  `scripts/lint.sh` into `scripts/lint/claude-md.sh`, which the `claude-md` step runs, and its cases into
  `scripts/lint/test-claude-md.sh`. The sourced file of the sections is now read by the `claude-md`,
  `claude-md-citations` and `link-cycles` checks under `scripts/lint/` and by the hook.
- Updated on 2026-12-23 (quick task 261222-x36): no decision changed. The step of `scripts/lint.sh` that runs the shell
  tests is named `shell-tests-and-isolation`, for both of its jobs.
- Updated on 2026-12-31 (quick task 261231-dwo): no decision changed. The record cites the headers of the two scripts,
  because the tooling page no longer describes the lint step and the hook. The rule to regenerate the committed file in
  place moved here from that page.
- Revisit when GSD ships a way to keep hand text inside a managed section or the fingerprint of UP-0034, or when the
  sections move to link mode once UP-0022 is fixed. The rule still covers the generated import lines then.
