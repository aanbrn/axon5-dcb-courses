---
status: "accepted"
date: "2027-01-02"
decision-makers: ["repository author (debug session ask-rules-skip-worktree-agents)", "repository author (2026-11-24)"]
---

# ADR-0015: Governance hooks guard governed paths in every worktree and at merge time

## Context and Problem Statement

AIDEV-08 requires the author to confirm every agent edit of a governed path. Phase 1 implemented it as one
`Edit(/<entry>)` ask rule per entry of `governance/governed-paths.txt` in `.claude/settings.json`, kept in step by
`checkClaudeGovernanceSettings`.

GSD dispatches executors as subagents with `isolation: worktree`, which work under `.claude/worktrees/<name>/`. In the
quick tasks 261123-mub and 261123-rzt such executors edited governed files (the governance package,
`courses.root.gradle.kts`, `governance/governed-paths.txt`, `.claude/settings.json`) and nobody was asked. A debug
session found two independent gaps:

- **Anchoring.** Claude Code resolves a `/`-anchored rule from the project settings against the session's primary
  working directory, the directory the session started in. A subagent inherits the parent's rules with that anchor, so
  `Edit(/mise/**)` means `<main checkout>/mise/**` and never matches `<main checkout>/.claude/worktrees/agent-x/mise/**`.
  Live probes on Claude Code 2.1.330 confirmed it: auto mode accepted a worktree subagent's Write to its own
  `mise/ask-rule-probe.txt`, the same rule asked for the file in the main checkout, and the path-independent
  `Bash(*config-set*)` rule asked inside the worktree subagent. Asks raised in background subagents reach the author.
- **Coverage.** Edit rules see neither shell writes (a redirect into a governed path in the main checkout was accepted
  without an ask) nor the `git merge` with which `worktree.cleanup-wave` brings executor branches into the main checkout.
  The transcripts show executors writing governed files with `sed -i`, `perl -pi`, heredocs and Python, which auto mode's
  preference for shell edits encourages.

Both gaps must close for AIDEV-08 to hold for delegated work.

Once the hooks were live, a second problem showed. Quick task 261124-c1g, whose executor edited governed files in its
agent worktree, raised dozens of prompts, one per Edit or Write, for changes that cannot reach the main checkout before
the merge prompt, which lists them anyway. Many prompts about the same change set wear down the attention each prompt
deserves. The author decided on 2026-11-24 that an agent worktree needs no per-edit prompt and that the merge prompt is
its single confirmation point.

## Decision Drivers

- The author is asked before a governed change reaches the main checkout: per edit in the main checkout and in worktrees
  that are not agent worktrees, and once per merge for the work of an agent worktree.
- Governed content that reaches a worktree through any write channel is caught before it enters the main checkout.
- Prompts stay few enough to be read.
- One source of truth: the hooks read `governance/governed-paths.txt` with the grammar the pull request gate and
  `checkClaudeGovernanceSettings` use.
- Fail closed: a hook that cannot decide asks, and a hook that cannot start blocks.
- `check` verifies the setup, as it verifies the ask rules.
- Ordinary work stays fast and free of prompts.

## Considered Options

- Worktree twins of every ask rule, `Edit(/.claude/worktrees/*/<entry>)`.
- A PreToolUse hook for the file tools that matches the edited path against every worktree root (chosen).
- A merge gate: a PreToolUse hook for Bash that asks before a merge that brings changes to governed paths (chosen, in the
  strict form), or a lighter rule in `.claude/CLAUDE.md` that the orchestrator checks the branch and asks before it
  merges.
- Coverage of shell writes at write time: heuristics over shell commands, or a sandbox `denyWrite` on governed paths.
- Process only: plans that touch governed paths run inline in the main session.

For edits inside an agent worktree, once the hooks were live (2026-11-24):

- Keep the per-edit ask in the agent worktree. Rejected by the author: dozens of prompts per task about changes that
  cannot reach the main checkout before the merge prompt.
- Remember an approval per task with a time to live. Rejected by the author.
- No per-edit ask inside an agent worktree, with the merge hook as the single confirmation point (chosen).

## Decision Outcome

Chosen options: the edit hook and the strict merge gate, because together they close both gaps. The edit hook restores
the edit-level prompt of AIDEV-08 in the main checkout and in every worktree that is not an agent worktree, and the
merge hook catches every other write channel at the point where worktree work enters the main checkout.

Amendment of 2026-11-24 (author decision): inside an agent worktree the edit hook stays silent, and the merge hook is
the single confirmation point for the work done there. AIDEV-08's intent holds because the settings, hooks and governed
list the session runs on come from `${CLAUDE_PROJECT_DIR}`, so a governed change in an agent worktree has no effect on
the session until it is merged, and the merge prompt names every governed file. The main checkout and the worktrees that
are not agent worktrees keep the per-edit ask, because their changes reach a pull request branch without a merge the
hook sees. The exemption belongs to the edited file's worktree, not to the caller: the hook never asks who is editing,
only where the file lives.

### The hooks

- **`scripts/governance/ask-governed-edit.sh`** (matcher `Edit|Write|MultiEdit|NotebookEdit`). It takes the absolute
  path of the call, normalised twice (with `.` and `..` applied, and with the symbolic links of its longest existing
  prefix and of its final component resolved), relative to the session root, the main worktree root, every worktree that
  `git worktree list` reports and any `.claude/worktrees/<name>/` below the session or main root. When a relative path
  matches a governed entry, ignoring ASCII case as the default macOS file system does, it asks and names the entry and
  the worktree, except for a match relative to an agent worktree.
  - **Agent worktree.** A worktree that `git worktree list --porcelain -z` of the session's repository reports, that is
    on a branch (not detached, bare or `prunable`), whose path both as written and with symbolic links resolved is exactly
    `<session root or main worktree root>/.claude/worktrees/agent-<id>` (`<id>` made of A-Z, a-z, 0-9, dot, underscore
    and hyphen, compared byte for byte), whose branch is `agent-<id>` or `worktree-agent-<id>`, and which is neither the
    session root nor the main worktree root. The exemption covers a match relative to that root and a match relative to
    a root that contains it (the main or session root, whose `**/<name>` entries would otherwise match
    `.claude/worktrees/agent-<id>/<file>`), and only for a path that starts with the agent root followed by a slash,
    byte for byte. Every other match and every resolved spelling is still checked, so a `..` path, a symbolic link into
    the main checkout, a directory replaced by a link, and a different case spelling of the directory all ask. No
    environment variable and no tool-input field beyond the file path and `cwd` takes part in the decision.
  - **Still asking.** The main checkout and a session started inside an agent worktree (its own tree). EnterWorktree
    worktrees (`worktree-<name>`, later renamed to `gsd/phase-*` and pushed as the pull request branch without a merge
    into the main checkout). Worktrees outside `.claude/worktrees/`. Workflow-tool worktrees (`worktree-wf_*`), which
    the decision does not cover. Agent worktrees nested under a worktree that is neither the session nor the main root.
    Unregistered directories, whatever they are named.
- **`scripts/governance/ask-governed-merge.sh`** (matcher `Bash`). A command that mentions neither `merge` nor
  `cleanup-wave` leaves at once, once quotes, backslashes, `$` and line continuations are removed from the text (so
  `git mer''ge` and `git mer\<newline>ge` count as mentions); the test is linear, because bash pattern substitution on a
  long command is quadratic in bash 3.2 and would run into the hook's timeout. Otherwise a small lexer,
  `shell-lexer.sh`, finds `git ... merge <ref>...`, also with `-C` and `--attr-source <tree>`, after `cd`, in lists, pipelines, subshells,
  command substitutions, `bash -c`, `eval`, heredocs and here-strings fed to a shell, behind `env` (also `env -S`),
  `sudo` and `doas`, behind programs that take git or `bash -c` among their arguments (`mise x -- git merge`, `stdbuf`,
  `caffeinate`, `script`), and GSD's `worktree.cleanup-wave --manifest <file>`, which merges every branch of the
  manifest. `<<` inside `$((...))` or `((...))` is arithmetic, not a heredoc. For each merged ref the hook lists the
  files changed since the merge base with the target's `HEAD` (`git diff --no-renames --name-only HEAD...<ref>`, so a
  file moved out of a governed path counts) and asks when one is governed, listing them. `git merge --abort` and
  `--quit` pass. It also asks when a shell reads its script from standard input (a pipe, `/dev/stdin`, a process
  substitution, a heredoc fed to another command), when a script, `eval` text or program comes from a shell expansion, or
  when the lexing is left incomplete (an unterminated quote, substitution or heredoc), if the command mentions a merge
  anywhere. Since the amendment it is the single confirmation point for governed work done in an agent worktree.
  - **Shell options.** Behind a shell the hook reads the options the way bash does: a cluster takes a value for each `o`
    and `O` (`bash -euo pipefail -c`, `-oo pipefail errexit`, `+eo pipefail`), `--rcfile` and `--init-file` take a file,
    `--` and a lone `-` end the options, and a script behind them is analysed. An unknown long option, or an option word
    from a shell expansion, asks when the command mentions a merge.
  - **Wrapper options.** `env`, `sudo` and `doas` options are read as clusters and long options. A directory change
    (`env -C`, `--chdir`, `sudo -D`, also inside a cluster or attached to it) makes the repository unknown and asks, and
    `env -iS'...'` is analysed like `env -S`.
  - **Repository variables.** A command that merges and also assigns, exports or declares `GIT_DIR`, `GIT_WORK_TREE`,
    `GIT_COMMON_DIR` or `GIT_CEILING_DIRECTORIES` anywhere asks, because git then works in another repository than the
    hook checks. Other `GIT_` variables do not matter.
  - **Brace expansion.** An unquoted `{a,b}` or `{a..b}` counts as a shell expansion, so a program, subcommand, ref or
    script that holds one asks, as does an argument of another program that holds one and names git or a merge
    (`mise x -- {git,merge,x}`). Quoted braces and a group command's `{ ... }` are not expansions.
  - **Moved refs.** The hook checks the refs as they are when the command starts. A command that merges and also runs a
    git subcommand that can move a ref or HEAD to a commit that is not a descendant of the current one asks, in either
    order: `fetch`, `pull`, `checkout`, `switch`, `reset`, `rebase`, `update-ref`, `symbolic-ref`, `replace`, `bisect`,
    `filter-branch` and `remote`; `branch` and `tag` with a force option (and `branch -M` or `-C`); `stash branch`;
    `worktree add`. `commit`, `revert`, `cherry-pick`, `am`, `stash`, `branch -d` and another merge only add commits and
    do not ask.
  - **Reason.** The reason lists each governed file and each problem once, in the order they were found, with problems
    capped at ten and a count of the rest, so a repeated problem cannot push the governed files or the other problems
    out of the prompt.
- **Shared code.** `governed-paths.sh` holds the grammar and the glob matcher and is also sourced by
  `check-governed-files.sh`. Three files hold what the hooks share, each with one purpose: `hook-protocol.sh` the
  protocol below, which the CLAUDE.md hook of [ADR-0028](0028-generated-claude-md-sections.md) and the quick task hook of
  [ADR-0060](0060-quick-tasks-run-with-plan-check-and-verification.md) use too, each with its own reason prefix and
  confirmation sentence; `governed-hook.sh` the governed-path part of the two hooks of this decision,
  which reads the governed list from the session's tree and matches a path in folded ASCII case; and `hook-paths.sh` the
  reading of a path as written and with its symbolic links followed, by one helper.
  [ADR-0003](0003-governance-gate-trust-boundary.md) does not require the gate to be self-contained: `governed-paths.sh`
  lies under the same governed `scripts/governance/**` and comes from the same tree. `checkClaudeGovernanceSettings` runs
  its functions too, so the grammar and the matcher have one implementation.
- **Protocol.** A hook prints one JSON object with `permissionDecision: "ask"`, or nothing, and exits 0. It never returns
  `allow`, so it only adds prompts; when hooks disagree, Claude Code lets `ask` win over `allow`. An EXIT trap turns any
  unexpected failure into an ask, a missing `jq` gets a fixed JSON answer, and an input, list, ref, manifest or directory
  that cannot be resolved is an ask with the reason. The scripts run under bash 3.2, the first bash on the macOS `PATH`.
  Each hook keeps a copy of the fixed answer of `hook-protocol.sh` above its first `source`, so it asks even when the
  shared files cannot be loaded. It loads them in one guard that also checks that the functions it uses are
  defined, so a missing or empty file makes it ask too. `test-hook-protocol.sh` keeps every copy equal to the
  protocol's text. The deny answer of the protocol serves only the CLAUDE.md hook and the quick task hook. The quick task
  hook also serves the event `UserPromptExpansion`, which a typed command fires and which has no ask. There every answer
  of the protocol, an unexpected failure included, blocks the command: the reason goes to standard error and the hook
  exits 2.
- **Registration.** `.claude/settings.json` registers each hook in exec form, `"command": "bash"` with
  `"args": ["${CLAUDE_PROJECT_DIR}/scripts/governance/<hook>.sh"]`, and with `"onFailure": "block"`, so a hook that cannot
  start or times out blocks the call instead of letting it through. `${CLAUDE_PROJECT_DIR}` is the directory the session
  started in and does not follow a worktree, so the scripts and the governed list always come from the session's own
  tree, never from a worktree an agent edits. The project ask rules stay: they guard the session's own tree on their own.

### Consequences

- Good, because an edit of a governed path in the main checkout or in a worktree that is not an agent worktree prompts
  the author, in auto mode and in background subagents: a hook's ask goes to the permission prompt, not to the auto mode
  classifier.
- Good, because the work of an agent worktree costs one prompt per merge instead of one per edit (apart from the
  `Edit(/**/<name>)` ask rules named under Residual risks), and the prompt lists the governed files.
- Good, because governed content that shell commands, scripts or git wrote in a worktree is caught when it is merged
  through `git merge` or `worktree.cleanup-wave`, with the governed files listed in the prompt. That holds for the forms
  the hook analyses or, failing that, asks about; the forms under Residual risks stay outside.
- Good, because the hooks fail closed, and `checkClaudeGovernanceSettings` fails the build when a registration, a
  script or its governance is missing.
- Bad, because every Edit and Write pays for a hook run, about 80 ms, and every Bash command for a short one; a command
  that mentions `merge` pays for the full check.
- Bad, because a merge the hook cannot resolve, such as `git merge "$BRANCH"`, asks even when it brings nothing
  governed, and an executor that merges the base branch into its own worktree is asked when the base changed governed
  paths.
- Bad, because a command that merges and also fetches, checks out, resets or force-moves a branch asks even when the
  ref moves after the merge, and an executor that fetches and merges the base branch in one command is asked.
- Bad, because failing closed also asks for some commands that only mention a merge next to a script the hook cannot
  read (a pipe into a shell, `eval "$x"`), and an argument list that names git and merge, such as `echo git merge x`, is
  checked as a merge.
- Bad, because shell writes and file-tool edits in an agent worktree are not prompted when they happen, only when they
  are merged.
- Bad, because the merge prompt names the governed files but does not show their content, so the author reads the diff
  (for example `git diff HEAD...<branch>`) before confirming.
- Bad, because an executor that rewrites a governed file it should not touch is noticed only at the merge.
- Bad, because the hooks need git 2.36 or newer: the edit hook calls `git worktree list --porcelain -z` (2.36) and
  `git rev-parse --path-format=absolute` (2.31). On an older git both calls fail, the hook fails closed and asks for
  every edit with a reason that names git rather than the version, so `scripts/doctor.sh` checks the git version on
  developer machines (its `git` check, skipped by `--ci`), and `docs/tooling.md` points to that check.

### Residual risks

- The merge hook does not see other integration channels: `git pull`, `cherry-pick`, `rebase`, `reset`,
  `checkout <ref> -- <path>`, `apply` and `am`, git aliases, programs other than git that move refs (`gh pr checkout`),
  and programs that run git themselves, except the wrappers and the argument lists it analyses (see The hooks). The pull
  request gate
  (`governance-success`) and the maintainer's review stay the control there, as ADR-0003 records.
- Unapproved governed edits can accumulate in an agent worktree. They are gated only at the merge prompt and at the pull
  request, where `governance-success` (`check-governed-files.sh`) requires the `governance-approved` label (ADR-0001,
  ADR-0003).
- The integration channels the merge hook does not see (`cherry-pick`, `rebase`, `checkout <ref> -- <path>`, a shell
  copy from the agent worktree into the main checkout) now carry file-tool edits as well as shell writes.
- A human worktree that is given an agent-shaped name and branch (`.claude/worktrees/agent-<id>` on `agent-<id>`) is
  treated as an agent worktree.
- An agent's edit of the governed `.claude/settings.json` or hook scripts in its own worktree does not change the
  running session, which loads them from `${CLAUDE_PROJECT_DIR}`, but would apply to a session started inside that
  worktree.
- The hook never sees a merge word or git subcommand that the command text does not mention: one assembled by a
  parameter expansion or a command substitution (`git mer${E}ge`), by ANSI-C escapes (`$'...'` with a hex or octal
  escape) or by a brace expansion inside one word (`mer{g,}e`) leaves at the early probe.
- A value of a merge option that splits into several words (`git merge -m {x,feat} y`, an unquoted `$MSG`) shifts the
  refs the hook reads. The lexer does not record whether an expansion is quoted, and asking for every `-m "$MSG"` would
  add prompts for ordinary merges.
- The `Edit(/**/<name>)` ask rules for `.editorconfig`, `.gitattributes`, `REUSE.toml`, `.shellcheckrc` and `shellcheckrc`
  still prompt per edit inside an agent worktree: they anchor at the session root and match any depth, so they match
  `.claude/worktrees/agent-<id>/<file>`, and `checkClaudeGovernanceSettings` requires one `Edit(/<entry>)` rule per
  entry.
  Explicit directory entries would drop coverage of nested configs that these tools read from any directory, so the
  prompts stay. That is safe, only extra.
- A script file that a shell or `source` runs counts with the programs that run git themselves: the hook does not read
  the file. A script file named by a shell expansion (`bash "$HOME/run.sh"`) is different: it asks when the command
  mentions a merge, because the expanded word may also be an option such as `-c` that turns the next word into a
  script.
- A shell that reads standard input behind a program the hook does not know as a wrapper (for example
  `echo ... | stdbuf bash`) is not asked about.
- A shell write by the main session into a governed path of its own tree is not prompted. That is unchanged since
  Phase 1, and the same review covers it.
- `disableAllHooks` in the untracked `.claude/settings.local.json` or in the user settings switches the hooks off;
  `checkClaudeGovernanceSettings` checks only the tracked project settings.
- The hooks are a guard rail, not a security boundary. A confirmed edit of the hook scripts, or a session started
  outside the repository root, where the project settings do not load, is beyond them.

### Confirmation

- `checkClaudeGovernanceSettings` (`ClaudeSettingsGovernanceCheck` with `GovernanceHooks`) checks, besides the ask
  rules, that `.claude/settings.json` registers each hook exactly once with its matcher, command, `args` and
  `onFailure: "block"`, without `if` or `async`, that `disableAllHooks` is not true, and that both scripts exist and are
  governed paths. Its TestKit tests are in `ClaudeSettingsGovernanceCheckHooksFunctionalTest`.
- `scripts/governance/test-ask-governed-edit.sh` and `test-ask-governed-merge.sh` run the real hooks against throwaway
  repositories with linked worktrees and branches; CI runs every `scripts/*/test-*.sh`. The edit hook's cases cover
  agent worktrees on both branch namespaces (silent, for every edit tool), the main checkout, a session started inside
  an agent worktree and the worktrees that are not agent worktrees (ask), and every attempt to pass as an agent
  worktree (ask): an unregistered directory, a different branch, a detached HEAD, another agent's branch, a worktree
  outside `.claude/worktrees/`, a `..` or relative path into the main checkout, symbolic links into the main checkout, a
  registered directory replaced by a symbolic link, and a different case spelling. A leading `**/` entry
  (`.editorconfig`) inside an agent worktree is silent for the worktree's own path and still asks for a different case
  spelling of the directory and for a symbolic link into the main checkout. The merge hook's cases cover the shell
  option clusters, wrapper option clusters, `--attr-source`, the repository variables, brace expansion, the moved refs
  and the deduplicated reasons.
- `scripts/governance/test-shell-lexer.sh` runs the lexer of the merge hook alone: words and quotes, command boundaries,
  expansions, substitutions, redirections, here-strings, heredocs, arithmetic and incomplete text, and the shell names.
- `scripts/governance/test-hook-protocol.sh` runs the answers, the EXIT trap and the fixed answer of the protocol.
  It compares the copy of the fixed answer in each hook with the protocol's text byte for byte and checks that the
  copy stands above the hook's first `source`, on planted changes too. It also runs each hook with every library
  that the hook loads missing, and with each guarded library empty, and requires the fixed answer.
- `scripts/test-doctor.sh` covers the `git` check of `scripts/doctor.sh` with an older version, the minimum and a
  version that cannot be read, and the `--ci` skip.
- Live check: with the hooks registered, a worktree subagent's Write to a governed path of its own worktree passes
  without a prompt, the `worktree.cleanup-wave` merge that brings it into the main checkout asks once and lists the
  file, and a Write to the same path in the main checkout asks.

## More Information

- The debug session `ask-rules-skip-worktree-agents` under `.planning/debug/` holds the evidence, the probes and the
  eliminated hypotheses. The quick task 261124-dvp implemented the amendment of 2026-11-24.
- Claude Code documentation: hooks reference (Hook locations, Matcher patterns, Exit code output, Block the action when a
  hook fails, Reference scripts by path, PreToolUse decision control, PreToolUse `ask` decisions in auto mode) and
  permissions (how path patterns match).
- Revisit when Claude Code anchors project rules at a subagent's worktree, which would make the edit hook redundant, when
  GSD or Claude Code brings agent worktree work into the main checkout by a means other than `git merge`, or when agent
  worktrees run sessions that load their own project settings.
- Update of 2026-12-23 (quick task 261223-ksx): no decision changed. The hook protocol moved into
  `hook-protocol.sh`, which all three hooks source, the CLAUDE.md hook included; the governed-path part into
  `governed-hook.sh`; and the reading of paths, with one helper that follows symbolic links, into `hook-paths.sh`
  ([ADR-0029](0029-low-coupling-and-high-cohesion-for-every-artifact.md), rules 1 and 2).
- Update of 2026-12-24 (quick task 261224-uyu): no decision changed. The lexer of the merge hook moved into
  `shell-lexer.sh`, which has its own test. The merge hook now takes the shell names, the two merge words and the capped
  list of a reason from one owner each, and the edit hook finds the agent worktrees in one function
  ([ADR-0029](0029-low-coupling-and-high-cohesion-for-every-artifact.md), questions 1 and 2).
- Update of 2026-12-29 (quick task 261229-qay): no decision changed. `checkClaudeGovernanceSettings` runs the functions of
  `governed-paths.sh` instead of a second implementation in Kotlin, as the author decided on 2026-12-20
  ([ADR-0029](0029-low-coupling-and-high-cohesion-for-every-artifact.md), question 2). It needs `bash` on the `PATH`.
- Update of 2027-01-01 (quick task 270101-ikk): no decision changed. The gate script that also sources
  `governed-paths.sh` is named `check-governed-files.sh` after the rule it holds
  ([ADR-0029](0029-low-coupling-and-high-cohesion-for-every-artifact.md), question 4). Its name was `check-pr.sh`.
- Update of 2027-01-02 (quick task 270102-f2l): no decision changed. A fourth hook, the quick task hook of ADR-0060, uses
  the protocol, which now also answers the event `UserPromptExpansion` for it.
