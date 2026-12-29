---
status: "accepted"
date: "2026-12-29"
decision-makers: ["repository author (decisions of 2026-12-10, first recorded in ADR-0004)"]
---

# ADR-0055: Codex is the default cross-AI reviewer

## Context and Problem Statement

Claude writes the phase plans of this project. An independent model family should review the plans in
`/gsd-review --phase N` and in `/gsd-plan-review-convergence`. GSD skips the Claude lane when the host runtime is Claude
(`SELF_CLI`, set from `CLAUDE_CODE_ENTRYPOINT`), so a setup with Claude alone gives no cross-model review.
`docs/tooling.md`, section "Reviews", lists every review mechanism of the project.

The question is which reviewer runs by default, what decides its model and its limits, and what it may read and send.

## Considered Options

The chosen option is Codex as the default reviewer, with its model, effort and context window pinned in this repository.
The rejected alternatives, by the part of the decision they concern:

The reviewer, its model and its limits:

1. Leaving `review.default_reviewers` unset. GSD then uses every detected reviewer CLI, so the set depends on the
   machine, and inside Claude Code GSD skips the Claude lane, so a host without another CLI reviews nothing.
2. Leaving `review.effort.codex` unset. The lane default `high` then applies silently, and a GSD release that changes
   the default changes the reviews without a diff in this repository.
3. `review.effort.codex = "inherit"` with no model key, so that `~/.codex/config.toml` decides both. The reviews then
   depend on the machine that runs them, and the window in `review.context_window_tokens.codex` belongs to a model that
   this repository does not name.
4. Leaving the context window of the Codex lane at its 272,000 tokens. GSD refuses a prompt above 65% of it, and a
   phase of Phase 3's size (about 221,000 tokens) is above that.
5. Setting the window to `0`. It switches the guard off, so an oversized prompt reaches the model.

The setup around it:

6. The Codex CLI in an opt-in mise environment, as for the CodeRabbit CLI. It is then not on `PATH` where GSD looks for
   it, and `/gsd-review` fails with "all configured reviewers unavailable". The CLI in `mise.toml` is rejected too,
   because the CI doctor job installs every tool of that file, and the CLI must not run in CI.
7. Leaving the Bash cap at its default. Claude Code then stops a foreground call after 10 minutes, and the lane runs up
   to 20.
8. No repository `AGENTS.md`. The final message of a review is stored as a file of the repository, and nothing makes it
   English.
9. The English rule only in the GSD prompt. GSD owns that prompt, and a GSD update can change it.

## Decision Outcome

Chosen option: Codex as the default reviewer, with its model, effort and context window pinned in this repository,
because its model is of another family than the one that writes the plans, and the pinned values are then the same on
every machine that runs a review.

Four keys under `review` are set: `default_reviewers`, `models.codex`, `effort.codex` and
`context_window_tokens.codex`, and `.planning/config.json` holds their values. `review.parallel_lanes` and
`review.timeouts.codex` stay unset. The author decided on 2026-12-10 that Codex is the default reviewer and approved
sending planning artifacts and drafts to OpenAI through it.

### The review lane

- The model and the effort are pinned (author decision, 2026-12-10), so a review does not depend on the configuration
  of the machine that runs it, and the window below belongs to the model that `models.codex` names. GSD passes the
  model as `--model` and the effort as `-c model_reasoning_effort`. `codex exec --help` of codex-cli 0.175.0 marks
  `-c` as deprecated but has no dedicated effort option, so the lane uses it until Codex offers one. REVIEWS.md
  records the model with the effort as a `(reasoning=<effort>)` suffix. A new model is a manual change of
  `models.codex` and the window together; Renovate does not track model names.
- The window. The lane assumes 272,000 tokens and refuses a prompt above 65% of it, never trimming it. The prompt holds
  the first 80 lines of PROJECT.md, the roadmap section of the phase and every PLAN, CONTEXT and RESEARCH file of the
  phase, plus REQUIREMENTS.md. Phase 3 measured 884,383 characters, about 221,000 tokens by GSD's estimate (characters
  divided by 4), which the default cap of 176,800 tokens would refuse. The model cache of the CLI
  (`~/.codex/models_cache.json`, fetched on 2026-12-10) gives the pinned model a `context_window` of 500000, so the
  cap becomes 325,000 tokens. The CLI sets a lower limit: it refuses a turn whose input exceeds 1,048,576 characters
  (`input_too_large`, quick task 261215-fy2), 262,144 tokens by the same estimate. A prompt between the two limits
  passes GSD and fails in the CLI, so 262,144 tokens is the effective limit of the lane, and a phase of Phase 3's
  size fits.
- Parallel lanes and the timeout stay unset. One lane has nothing to run in parallel, and the lane floor of 20 minutes
  matches the workflow's own guidance.
- `.claude/settings.json` sets `env.BASH_MAX_TIMEOUT_MS` to `"1800000"` (30 minutes). Claude Code caps a foreground Bash
  call at 10 minutes by default, the lane runs up to 20, and the workflow says to raise the host cap through this
  variable. The author approved the value on 2026-12-10. The file is a governed path, so the edit and merge hooks of
  [ADR-0015](0015-governance-hooks-for-worktrees-and-merges.md) and the `governance-approved` label cover it, and
  `checkClaudeGovernanceSettings` covers its ask rules.
- The Codex CLI is a host tool, like Claude Code (option 6). The setup of the CLI is in `docs/tooling.md`, section
  "Reviews", and the second-opinion command is in the project skill `independent-reviews`.

### What Codex reads and sends

- The root `AGENTS.md` holds two rules and a pointer. Codex merges personal instructions from `~/.codex/AGENTS.md` into
  every run, and probe runs of GSD-shaped review prompts on 2026-12-10 did not reliably come back in English without a
  repository file. The first rule therefore says that the final message of `codex exec` is a repository file and is
  written in English; a project `AGENTS.md` with only that rule made four of four probe runs English, and a marker probe
  showed that `codex exec` loads a project `AGENTS.md` without project trust. The second rule tells Codex never to open,
  read, print or quote `.env` or any other git-ignored file that can hold secrets. The pointer sends Codex, in every
  review in this repository, to the review questions of
  [ADR-0029](0029-low-coupling-and-high-cohesion-for-every-artifact.md). It is in `AGENTS.md` because Codex reads that
  file in every run and never reads `.claude/CLAUDE.md`, where Claude agents meet the same trigger.
- What goes to OpenAI: the review prompt, which holds the planning files listed above, and every file that Codex reads
  while it checks claims. The author approved this on 2026-12-10. GSD's destination consent check
  (`egress_host_changed`) runs only for HTTP lanes and installed third-party reviewer capabilities, so it does not cover
  this first-party lane, which runs the local `codex` binary under the signed-in ChatGPT account. This ADR and ADR-0030
  record the approval instead.
- The sandbox. `codex exec` runs in a read-only sandbox by default and the lane passes no sandbox option; the setup in
  `docs/tooling.md`, section "Reviews", keeps it read-only. The read-only sandbox stops writes and network access of the
  commands that Codex runs, not reads.
- Residual risk, accepted by the author on 2026-12-10 after the question was put to them directly: Codex can open the
  git-ignored `.env`. The rule of `AGENTS.md` is honoured by the model, not enforced by the sandbox, and Codex 0.175 has
  no per-file read deny. No review prompt points at such files. The Platform token in `.env` is a development credential
  that can be rotated.

### Consequences

- Every `/gsd-review` and convergence run sends planning artifacts to OpenAI and needs the Codex CLI on `PATH` with a
  ChatGPT login. Doctor warns when the CLI is missing.
- REVIEWS.md records the model with its effort suffix.
- A Bash call may run 30 minutes.
- Keeping Codex away from `.env` rests on the model following `AGENTS.md`.

### Confirmation

`checkGsdConfigPolicy` fails when a key under `review` changes without the policy
([ADR-0004](0004-gsd-configuration.md#decision-the-policy-pins-the-whole-file)), and REVIEWS.md shows the model and the
effort that a review ran with. No check enforces the rule on `.env`, as the residual risk above says.

## More Information

- This decision was first recorded in ADR-0004 on 2026-12-10 (quick task 261210-fuf). Quick task 261229-o5l moved it
  here on 2026-12-29, because it changes with the reviewer, its CLI and its model and not with the agents of GSD
  (ADR-0029, rule 1). This ADR supersedes that part of ADR-0004. No decision changed. The options are numbered anew. The
  updates below date from the time in ADR-0004, so "this ADR" and "here" mean ADR-0004 in them.
- Updated on 2026-12-16 (recorded by quick task 261216-anp). The Codex decision cites `docs/tooling.md`, section
  "Reviews", for the setup of the CLI instead of restating it (ADR-0029, rule 2). No decision changed.
- Updated on 2026-12-19 (recorded by quick task 261219-bp9): the root `AGENTS.md` gained a pointer to the review
  questions of ADR-0029, so that Codex meets them in every review, because Codex never reads `.claude/CLAUDE.md`. No
  decision of this ADR changed.
- Updated on 2026-12-19 (recorded by quick task 261219-gtk): the second-opinion command moved from the Reviews section
  of `docs/tooling.md` to the project skill `independent-reviews`, as ADR-0048 decides; the setup of the CLI stays on
  the page. No decision changed.
- Updated on 2026-12-21 (recorded by quick task 261221-hto): the Codex decision names the keys under `review` but no
  longer their values, which `.planning/config.json` holds and `governance/gsd-config-policy.json` pins, so no other
  text restates them (ADR-0029, rule 2). The limit that the Codex CLI sets on the input of a turn moved here from
  `docs/tooling.md`, section "Reviews", which now cites this decision for the limits of the lane. No decision
  changed.

### When to revisit

- When a newer Codex model is available (change `models.codex` and read its `context_window` again), when Codex adds a
  dedicated effort option or drops `-c`, or when a Codex release adds a per-file read deny to its sandbox or
  configuration (then enforce the `.env` rule there).
- When a GSD release changes the Codex lane (default effort, window, timeout or arguments), when GSD gains a
  project-level language or instruction key for reviewer prompts (then the English rule of `AGENTS.md` may go), or when
  a GSD install for the Codex runtime would write its own `AGENTS.md`.
- When Claude Code raises its default Bash cap.
- When a second maintainer prefers another reviewer.
