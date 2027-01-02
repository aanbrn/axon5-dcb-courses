---
status: "accepted"
date: "2027-01-02"
decision-makers: ["repository author (the rule on 2026-12-19, the hook on 2026-12-20)"]
---

# ADR-0060: Every quick task and quick batch runs with the plan check and the verification

## Context and Problem Statement

GSD does small work as quick tasks: `/gsd-quick` plans and executes one, and `/gsd-quick-batch` several at once. By
default nobody checks the plan before it is executed, and nobody verifies the result afterwards. Both checks come with a
flag of the command, `--validate`. For a single task `--full` brings them too, together with a discussion and research.

Quick tasks that ran without the checks left loose ends that were found later by hand. In quick task 261220-ovo, which
ran with them, the verifier found a rule restated in a second document while the task was still open. So on 2026-12-19
the author decided that every quick task and every batch runs with both checks.

GSD has no setting for this ([UP-0036](../upstream/0036-gsd-quick-validate-default.md)), and it reads the flag only from
the command line. The decision was therefore a written rule, and it held only while the agent or the author remembered
the flag. GSD's own hints and routes name the command without it. After a forgotten flag the session had to notice the
omission, stop the run and ask the author to start it again.

The question is what makes the decision hold when somebody forgets the flag.

## Considered Options

- The written rule, with a session that notices a missing flag and asks for a new start.
- A Claude Code hook that refuses the start (chosen).
- A setting in GSD.

## Decision Outcome

Chosen option: "a Claude Code hook that refuses the start", because it acts before the workflow begins, for the agent
and for the author alike, and nobody has to remember the rule. The setting in GSD would be better still, and this
repository has proposed it. Until a release has it, the hook is the workaround.

- **What is refused.** `/gsd-quick` without `--validate` or `--full`, and `/gsd-quick-batch` without `--validate`, which
  is the only one of the two flags that a batch has. A resumed batch needs the flag as well, because GSD takes it from
  the command that resumes and not from the one that began. `--discuss` and `--research` alone are refused too, because
  neither brings the checks. The reason names this decision and gives the command to use instead.
- **What passes.** The subcommands `list`, `status <slug>` and `resume <slug>` of `/gsd-quick`, because GSD takes no flag
  there. Every other skill, command and message is left alone.
- **Two events, one script.** An agent starts a command through the Skill tool, which fires `PreToolUse`. A command that
  the author types fires `UserPromptExpansion` instead. `scripts/governance/deny-unvalidated-quick-task.sh` answers
  both, so the two ways to start a task cannot follow different rules.
- **A refusal and no question.** A start without the checks is never right here, and the right command is known. A
  question would only invite a wrong yes, as [ADR-0028](0028-generated-claude-md-sections.md) found for its own hook.
- **A call that the hook cannot read.** It fails closed, through the protocol of
  [ADR-0015](0015-governance-hooks-for-worktrees-and-merges.md). `PreToolUse` asks the author. `UserPromptExpansion`
  has no question, so the command is blocked. An input that does not even name its event is blocked too, in the one form
  that stops both.
- **Stricter than GSD where the two could differ.** GSD leaves it to the model to tell `list` from a task such as "list
  the unused keys". The hook takes only the exact forms above for a subcommand and refuses the rest. The cost of a wrong
  refusal is one more start, and the cost of a wrong pass is a task without the checks.

### Consequences

- Good, because a forgotten flag costs one new start instead of a run that has to be stopped.
- Good, because the agent reads the right command in the refusal and can go on by itself.
- Bad, because `/gsd-quick resume <slug>` goes on without the checks, whatever flag the task was started with. The hook
  lets it pass, because it could name no command that brings them.
- Bad, because the hook sees only the start of a command. An agent that reads the workflow file of GSD and follows it
  without the command passes it by. So does a session that loads no project settings, or one with all hooks switched
  off.
- Bad, because a broken hook, for example on a machine without `jq`, asks before every skill that an agent starts.
  Claude Code can select a hook by the name of the Skill tool only, not by the skill, so the hook has to read each call
  to find the two commands. A typed command has no such cost, because there Claude Code selects by the command name.
- Bad, because the hook repeats how GSD reads its arguments, so a GSD release that changes them needs a look at it.

### Confirmation

- `test-deny-unvalidated-quick-task.sh` runs the hook for both events with the starts that pass, the starts that are
  refused and the calls it cannot read, and proves that `.claude/settings.json` registers it exactly once for each event.
- `test-hook-protocol.sh` proves the answers of the protocol for both events.

## Pros and Cons of the Options

### The written rule with a session that notices

- Good, because it needs no code.
- Bad, because it depends on memory at the one moment when nobody thinks of it, and it acts after the run has begun.

### A Claude Code hook

- Good, because Claude Code runs it at every start, whoever starts the task.
- Bad, because it works in Claude Code only, and it has to follow GSD's arguments.

### A setting in GSD

- Good, because the workflow itself would turn the checks on, and no flag could be forgotten at a new start.
- Bad, because no release has it, and the one that is proposed does not reach a resumed task or batch. The files of the
  GSD installation cannot be changed here either, because every update replaces them and the doctor reports a changed
  one.

## More Information

- Revisit when the Removal criteria of UP-0036 are met. Then GSD itself takes the place of the hook, and this decision
  stays.
- Revisit when a GSD release changes the flags or the subcommands of the two commands.
