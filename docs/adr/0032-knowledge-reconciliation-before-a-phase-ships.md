---
status: "accepted"
date: "2026-12-16"
decision-makers: ["repository author (decision of 2026-12-10, quick task 261210-jq8)"]
---

# ADR-0032: Knowledge reconciliation before a phase ships, through a project GSD capability

## Context and Problem Statement

Claude Code keeps an auto-memory for this project on each machine, and sessions save working rules and procedures into
it. Procedures that live only in the memory of one machine are not reviewed, not shared and lost with the machine. The
author decided on 2026-12-10 to move them into the repository and to keep a recurring step that holds them there. The
project skill `reconcile-knowledge` owns that step: its procedure and its routing, which decides where each piece of
knowledge goes.

The question is how the step reaches the orchestrator at every phase ship, so that it is not skipped when it is not on
the author's mind, while it never blocks the ship and changes nothing in the GSD configuration that ADR-0004 pins.

## Considered Options

- A project GSD capability that asks the orchestrator to run the skill before a phase ships, installed per checkout and
  advisory (chosen).
- A rule in `.claude/CLAUDE.md` and the reconciliation skill run by hand, with no capability. Nothing reminds the
  orchestrator at ship time, so the step would be skipped as soon as it is not on the author's mind.
- A `step` hook with `ref.skill`. GSD dispatches the skill as `gsd-<stem>`, the stem must be owned by the capability
  itself, and a project skill with a `gsd-` name is pruned by the GSD installer.
- A global-scope install of the capability. It applies to every project on the machine, not only this repository.
- A blocking gate that halts the ship until a reconciliation record exists. The author chose an advisory step.
- Switching `features.global_learnings` on. It copies learnings out of the repository into a store that no pull request
  reviews.
- Editing the memory at ship time, before the pull request merges. Knowledge would leave memory before `main` holds it.

## Decision Outcome

Chosen option: "a project GSD capability that asks the orchestrator to run the skill before a phase ships", because only
a hook at ship time reminds the orchestrator of the step, and the capability needs no key in `.planning/config.json`.

### What runs, and when

Before a phase ships, the orchestrator runs the project skill `reconcile-knowledge`
(`.claude/skills/reconcile-knowledge/SKILL.md`). A project GSD capability, an extension that the repository defines for
GSD and each checkout installs, delivers the call. Its source is
`governance/gsd-capabilities/reconcile-knowledge/capability.json`: one contribution for the `orchestrator` role at
`ship:pre` (in `/gsd-ship`, before the phase branch is pushed), an inline fragment that names the skill, no `when`, no
configuration key and no gate. Its `engines.gsd` range, held only in that source, accepts the pinned GSD minor release
and stops below the next one. The range is capped on purpose: a GSD minor update then turns the hook into a deliberate
review item of the pin pull request, because the loop and contribution contract can change between releases. The skill
owns the procedure, the author's approval of every change included.

`.planning/config.json` is untouched, so `checkGsdConfigPolicy` is unaffected. `features.global_learnings` stays unset
and therefore off, and `features.graduation` is unchanged. Graduation promotes recurring clusters across phases with its
own approval, and this step does not repeat it.

### How a checkout installs it

The capability is installed per clone and per worktree with `capability install --scope project`. Only the source is
committed, like the GSD pin. The bundle under `.gsd/capabilities/` and the ledger `.gsd-capabilities.json` are ignored.
GSD records the consent in `~/.gsd/consent.json`, bound to the content hash of the bundle and to the path of the
project, so a cloned repository cannot activate a capability by itself.

### The record of each run

Each run appends one section to `.planning/knowledge-reconciliation.md`. Memory edits follow only after the phase pull
request merges.

### Consequences

- Good, because the project knowledge of each phase reaches reviewed repository files before the phase ships, instead of
  staying in the memory of one machine.
- Bad, because a clone or a worktree without the capability install skips the reconciliation silently at ship time. Only
  doctor's warning and the skill's self-check say so.
- Bad, because a GSD minor update needs a bump of the `engines.gsd` range of the capability, or its hook disappears.
- Bad, because every phase ship costs an extraction and an approval round.

### Confirmation

Four controls keep the step in place:

- Doctor's `gsd-capabilities` step warns, with the exact install, update or enable command, when a source is not
  installed, not active, different from its installed copy, outside the `engines.gsd` range of the installed GSD (the
  fix is to raise the range in the source and update, because an install is refused by the same range) or listed as
  active while `loop render-hooks` does not list its hook (a configuration toggle can turn the hook off without
  changing the list row). A list that is not an array of objects is a warning too, never an abort.
- The skill checks the install itself at ship time.
- `.claude/settings.json` asks before `capability install` and `capability update`, because both replace the bundle and
  record consent.
- The source lives under `governance/`, a governed path, so a change needs the `governance-approved` label.

## More Information

- Moved from ADR-0004 on 2026-12-16 (quick task 261216-anp), where the decision was recorded on 2026-12-10, because it
  pins no key of `.planning/config.json` (ADR-0029, rule 1). The decision did not change; the routing of knowledge and
  the steps of the procedure are left to the skill that owns them.

### Spike of 2026-12-10

The decision rests on a run in a scratch project with a temporary `GSD_HOME`, with GSD 1.24.0:

- The install with `--scope project --yes` reported `installed`. It wrote only the ledger
  `.gsd-capabilities.json` and `.gsd/capabilities/reconcile-knowledge/capability.json` into the project, and the consent
  record into the temporary `GSD_HOME`.
- `capability list --scope project --json` showed one row with scope `project` and status `active`.
  `loop render-hooks ship:pre --raw` listed exactly one `contribution` into `orchestrator` from `reconcile-knowledge`,
  next to the first-party `security` gate. Its fragment was equal to the source.
- A second scratch project without an install had no entry. This is the silent miss of a fresh clone or a new
  worktree, which the doctor step and the skill's self-check cover.
- After the consent record was deleted, the row was `inactive` with the reason "no user consent record", and the hook was
  gone. A new install with `--yes` made it `active` again.
- After one character of the installed copy changed, the row was `inactive` again, so the consent is bound to the
  content. `capability update reconcile-knowledge --scope project --yes` replaced the bundle from the source and made it
  `active`. Without `--scope project`, `update` looks in the global scope and fails.
- After the source changed, the row stayed `active` with the old installed copy until `update` ran. The doctor step
  compares the files for that reason.
- The validator required a `runtimeCompat` object, as the first-party manifests have it. That was the only change to the
  draft manifest.
- The install does not make the installed bundle self-ignored: `.gsd/` has no ignore file of its own in a fresh
  checkout, so `.gitignore` names `/.gsd/` and `/.gsd-capabilities.json`.

### When to revisit

Revisit when a GSD release changes the capability or loop contract (check this during the GSD update review of the
`update-dependencies` skill), when the orchestrator skips a reconciliation despite the contribution (that
would argue for the blocking gate), and when a second maintainer arrives.
