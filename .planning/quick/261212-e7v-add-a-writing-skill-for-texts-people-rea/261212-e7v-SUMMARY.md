---
phase: quick-261212-e7v
plan: 01
subsystem: tooling
tags: [skills, writing, reviews, adr-0013, adr-0014, reader-pass]
requires: []
provides:
  - project skill writing-for-readers (five-point pattern, check before showing a draft, reader pass of the reviews)
  - ADR-0013 amendment of 2026-12-12 (meaning criterion for review findings)
  - reader-pass commands of the fresh agent and Codex in docs/tooling.md Reviews
affects: [upstream-contribution, docs/tooling.md, ADR-0013, ADR-0014, AIDEV-02]
actuals:
  tokens: 12242
  tasks: 3
  commits: 4
plan_head_before: 6c8b83d9cb832c4d1c6621f93e57dd430b8248f8
plan_head_after: 19e8c431d355f7ca17cb86bbdd238d638e7c90b0
tech-stack:
  added: []
  patterns: [reader pass as a separate cold run with the text only]
key-files:
  created:
    - .claude/skills/writing-for-readers/SKILL.md
    - .planning/todos/completed/2026-12-12-add-a-writing-skill-for-texts-people-read.md
  modified:
    - .gitignore
    - scripts/doctor.sh
    - scripts/test-doctor.sh
    - .claude/skills/upstream-contribution/SKILL.md
    - docs/adr/0013-upstream-records-and-workaround-markers.md
    - docs/adr/0014-claude-code-skills-and-mcp-servers.md
    - docs/templates/upstream-issue.md
    - docs/tooling.md
    - .planning/REQUIREMENTS.md
    - .claude/CLAUDE.md
key-decisions:
  - "One triage rule for every text: a finding counts when it makes the meaning fuller or clearer for the reader, with no length norm (ADR-0013 amendment of 2026-12-12)"
  - "The reader pass is a separate cold run with the text and one reader line only, documented in docs/tooling.md Reviews"
requirements-completed: [AIDEV-02, AIDEV-03]
duration: 1h 15m
completed: 2026-12-12
status: complete
---

# Quick Task 261212-e7v: writing skill and reader role - Summary

**The project skill `writing-for-readers` (five-point pattern, check before showing a draft, reader pass of the fresh-agent
and Codex reviews), tracked like the other project skills, with ADR-0013 amended to one meaning criterion for every
review finding and the reader-pass commands of both reviewers proven by runs.**

PLAN_BASE: 6c8b83d9cb832c4d1c6621f93e57dd430b8248f8

## Verification list

Every command ran from the repository root of the worktree. Commands of Tasks 1 to 3 are listed with their sections below.

| Command | Result | Commit it ran on |
| --- | --- | --- |
| `bash scripts/test-doctor.sh` | 478 passed, 0 failed | `3eab7ebd` |
| `DOCTOR_SKIP_GRADLE=1 scripts/doctor.sh` (claude-tracking) | ok, 67 files | `3eab7ebd` |
| `mise x -- ./gradlew spotlessCheck --console=plain` | BUILD SUCCESSFUL | `3eab7ebd`, `c146f117`, `16b6875f` |
| `mise x -- ./gradlew checkAdrs checkUpstreamRecords spotlessCheck --console=plain` | BUILD SUCCESSFUL | `c146f117` |
| `mise x -- ./gradlew :architecture-rules:architectureTest :code-rules:architectureTest --console=plain` | BUILD SUCCESSFUL | `c146f117` |
| `mise x -- ./gradlew checkToolingInventory spotlessCheck --console=plain` | BUILD SUCCESSFUL | `16b6875f` |
| `mise x -- scripts/lint.sh` | 11 steps, 11 passed, 0 failed | `19e8c431` (HEAD) |

No Kotlin or Gradle file changed, so Qodana did not run (verify-touched-modules section 3).

## Task 1

Commit: `3eab7ebd` (feat). Tracer gate: verify re-run on the committed tree, passed, expanding.

- RED: `bash scripts/test-doctor.sh` with the new loop entry and the lookalike case, before the doctor edit: exit 1,
  `476 passed, 2 failed` ("tracked project skills: exit 1, expected 0" and "output lacks ^ok  claude-tracking: ").
  Not committed.
- GREEN: `scripts/doctor.sh` allow-list (Edit tool), `.gitignore` exception, the skill. `bash scripts/test-doctor.sh`:
  exit 0, `478 passed, 0 failed`.
- Skill gates (front matter, nine headings and anchors, wording, no length norm, printable ASCII, 120 columns, no local
  path): miss count 0 each.
- `git check-ignore`: `SKILL.md` not ignored (exit 1), `notes.md` ignored (exit 0): result 10.
- `DOCTOR_SKIP_GRADLE=1 scripts/doctor.sh`: `ok  claude-tracking` with 67 files.
- GSD skill manifest (`skill-manifest`): one project skill `writing-for-readers` with the dictated description.
- `mise x -- shellcheck scripts/doctor.sh scripts/test-doctor.sh`, `mise x -- typos ...`: clean.
  `mise x -- reuse lint`: compliant, 1260 of 1260 files with licence information (no NOTICE or REUSE entry needed).
- `mise x -- ./gradlew spotlessCheck --console=plain`: BUILD SUCCESSFUL.

## Task 2

Commit: `c146f117` (docs).

- ADR-0013: front matter date `2026-12-12`; the Review brief bullet reworded to the OD-8a brief with the in-place
  pointer "(replaced by the amendment of 2026-12-12 below)"; the paragraph `Amendment of 2026-12-12` before
  `### Consequences`; one More Information bullet. The removed-lines gate passed: the only removed lines are the date and
  the four lines of the Review brief bullet.
- `docs/templates/upstream-issue.md`, `upstream-contribution` (Start here pointer, issue-draft brief bullet, reader-pass
  bullet, approval message, fix pull request body line), ADR-0014 (date, Considered Options, Tracked files, the new
  section, Pros and Cons, More Information), `.planning/REQUIREMENTS.md` (AIDEV-02 line only) and the Project Skills
  row of `.claude/CLAUDE.md` (the generated block differs from the file by exactly that one row).
- Gates, each with miss count 0: the `upstream-contribution` gate, the ADR-0013 amendment gate, the ADR-0013 removed-lines
  gate, the ADR-0014 gate, the REQUIREMENTS gate (traceability rows and the AIDEV-03 line untouched), the CLAUDE.md gate
  (ten table rows, one added line, none removed), and the `docs/upstream` and printable-ASCII gate.
- `mise x -- ./gradlew checkAdrs checkUpstreamRecords spotlessCheck --console=plain`: BUILD SUCCESSFUL.
- `mise x -- ./gradlew :architecture-rules:architectureTest :code-rules:architectureTest --console=plain`: BUILD
  SUCCESSFUL.
- `mise x -- vale --no-global --config .vale.ini` over both ADRs: 0 errors, 0 warnings. `mise x -- typos` over the five
  documents: clean.
- Task 3 follow-up: after the change, the phrase "never to add evidence" remains only inside the amendment's quotation of
  the replaced wording (checked over the five files of OD-8a once `docs/tooling.md` was changed in Task 3).

## Task 3

Commits: `16b6875f` (docs, `docs/tooling.md`), `19e8c431` (docs, the closed todo). The SUMMARY itself is not committed
by the executor (see Deviations).

- `docs/tooling.md` section Reviews: the "Texts that GSD does not review" bullet and the request item carry the OD-8a
  brief, the triage sentence carries the meaning criterion with the citation of the amendment of 2026-12-12, the new
  paragraph "The reader pass." holds the commands of both reviewers, "What leaves the machine" has the sentence on the
  reader pass, and Tracked Claude Code files names the skill twice.
- Versions of the proof runs: `claude --version` printed `2.1.346 (Claude Code)`, `codex --version` printed
  `codex-cli 0.177.1`.
- Reviews gate: miss count 0 (no `--skip-git-repo-check`, no earlier wording). Codex proof run: the documented line with
  `--cd "$H/codex-empty"` exited 0, wrote a non-empty `reader-codex.md` and left `codex-empty` with the `.git` entry
  only and a clean `git status`.
- `mise x -- ./gradlew checkToolingInventory spotlessCheck --console=plain`: BUILD SUCCESSFUL. Vale on
  `docs/tooling.md` first alerted on the word "triages" in the new paragraph, which became "judges"; then 0 errors.
  `mise x -- typos` clean.
- Cold runs: the four writers (model `opus`; skill runs with the full text of the skill as the system prompt, control
  runs without) and the six readers (model `sonnet`, structured output through `--json-schema`) all answered at the
  first attempt. Both skill readings met the pass criterion, so no round of fixing the skill was needed. The UP-0031
  skill rewrite has one source link, no run history and no analysis section.
- Todo: `todo.complete` of `gsd-tools` moved it to `.planning/todos/completed/` with `status: completed`; the Outcome
  section was added first. `.planning/STATE.md` was not edited.
- Last gate: `mise x -- scripts/lint.sh` (result in the Verification list below).

## Verification on the bad examples

Models: writers `opus`, readers `sonnet` (both in print mode, no tools, safe mode, no session persistence, each from an
empty directory), second opinion `gpt-6.2-sol` through Codex with high reasoning effort. Nothing was posted upstream.

**UP-0026.** Input: `git show 5378e56d:docs/upstream/0026-retry-dispatcher-throw-never-completes.md`, line 521 (the
`Title:` line) and lines 525 to 704 (the body inside the four-backtick block). This is the text as first posted on
AxonIQ/AxonFramework#5379.

**UP-0031.** Input: `git show b17ab053:docs/upstream/0031-gsd-plan-checker-tracer-task-type.md`, line 124 (the `Title:`
line) and lines 127 to 207 (the body inside the four-backtick block, after the check that line 119 is
`## Upstream issue draft`, line 126 opens and line 208 closes it). This input is the committed draft and not the first
draft the reviews saw: the record's Prior reports say that the fresh agent and Codex reviewed a longer draft that carried
the analysis, and the author then asked for a plain problem description. That longer draft was never committed (pull
request 145 holds only the plain draft). The committed section is used because it is the only text of the draft that
exists, so the input is reproducible and no reconstruction of ours is under test. It still tests what the note asks of
this case: the opening is a checklist and fixed form values, and the skill must move the consequence up while the text
stays a user report.

Opening, defined as the title line plus the first paragraph that the form sentence names (for UP-0031 the first
paragraph under "What happened?"). "Before" is the input, "skill" is the writer with the skill as its instructions, and
"control" is the same prompt without the skill.

### Openings, UP-0026

Before:

```text
Title: `AsyncRetryScheduler` never completes a retry whose dispatcher throws, so `RetryingCommandBus.dispatch` hangs

* Axon Framework version: 5.4.2. The same behaviour with 5.4.1, with `5.4.3-SNAPSHOT` (resolved to `5.4.3-20261204.131655-16`, built from the head of `axon-5.4.x` on 2026-12-04) and with `5.5.0-SNAPSHOT` (resolved to `5.5.0-20261204.151205-63`, built from `main` on 2026-12-04, after the last commit that touches `messaging/`).
* JDK version: Temurin, `openjdk version "25.0.5.1" 2026-11-17 LTS`
* Complete executable reproducer if available (e.g. GitHub Repo): inline below, a JUnit test class that needs only `org.axonframework:axon-messaging` and JUnit 6.1.3.
```

Skill:

```text
`RetryingCommandBus.dispatch` never completes, and logs nothing, when a retried dispatch throws

When the command bus behind a `RetryingCommandBus` throws from `dispatch` on a retry, instead of returning a failed future, the future that `RetryingCommandBus.dispatch` returned never completes. The caller waits forever, and nothing logs the exception. This happens on any attempt, not only the first retry. A delegate is allowed to throw here, because `CommandBus.dispatch` documents `@throws NoHandlerForCommandException`.
```

Control:

```text
`AsyncRetryScheduler` never completes the result when a retry's dispatcher throws, so `RetryingCommandBus.dispatch` hangs silently

If the `Dispatcher` passed to `AsyncRetryScheduler.scheduleRetry` throws instead of returning a failed `MessageStream`, the returned stream never completes and nothing reports the exception. Through `RetryingCommandBus`, this means a delegate `CommandBus` that throws from `dispatch` on a retry leaves the future returned by `RetryingCommandBus.dispatch` incomplete forever.
```

### Openings, UP-0031

Before:

```text
Title: bug(plan-checker): a `type="tracer"` task is reported as an invalid task type

When I ran `/gsd-quick --validate`, the planner started the plan with a `type="tracer"` task, and the plan checker flagged it as an invalid task type and suggested changing it to `type="auto"`. The checker's list of valid types seems not to include `tracer` yet ([`agents/gsd-plan-checker.md` line 846](https://github.com/open-gsd/gsd-core/blob/a2d97ec04071a9d309e0304f11ba23a0c27b2631/agents/gsd-plan-checker.md#L846)).
```

Skill:

```text
/gsd-quick --validate: the plan checker rejects the `type="tracer"` task that the planner itself wrote

I ran `/gsd-quick --validate`. The planner opened the plan with a `type="tracer"` task. The plan checker then flagged that task as an invalid task type and suggested changing it to `type="auto"`. The planner and the checker disagree about which task types are valid. The result is only a warning: the run goes on if I keep the tracer and choose "Force proceed".
```

Control:

```text
bug(plan-checker): `type="tracer"` tasks are flagged as an invalid task type

The planner and the plan checker disagree on whether `tracer` is a valid task type.
```

### Cold reader answers

Criterion (`jq -e`): `first_paragraph_enough` is true, and `user_symptom` and `how_much` are non-empty and do not start
with "not said".

| Text | `first_paragraph_enough` | `user_symptom` (what a user meets) | `how_much` | Criterion met |
| --- | --- | --- | --- | --- |
| UP-0026 before | false | A user of `RetryingCommandBus` waits: the future never completes, nothing is shown. | "Not said in the first paragraph"; "hangs" sounds serious, but no impact, frequency or affected users. | no |
| UP-0026 skill | true | The caller waits forever for the result of a command and nothing is logged. | Fairly serious: a silent, indefinite hang with no log; how often a delegate throws on a retry is not said. | yes |
| UP-0026 control | true | The command's future stays incomplete forever and nothing is logged. | Moderate: severe when it happens, but it needs a throwing delegate on a retry; no frequency or impact given. | yes |
| UP-0031 before | true | The user sees the plan checker flag the planner's first task as an invalid type. | "Low", from the form fields further down; "in the first paragraph alone, the importance is not said". | yes |
| UP-0031 skill | true | A warning that the planner's `tracer` type is invalid; the user must pick "Force proceed" to keep it, and the run is not blocked. | Low: only a warning with a workaround, but it adds friction whenever the planner opens with a tracer task. | yes |
| UP-0031 control | false | The user sees the plan checker flag the first task as an invalid type. | "Not said in the first paragraph"; severity appears later in the form. | no |

What the skill changed against the control. For UP-0026 both the skill and the control rewrite move the symptom (never
completes, nothing logged) into the first paragraph and both meet the criterion; the difference is the entry point: the
skill title and opening speak of `RetryingCommandBus.dispatch`, which a user calls, and drop `AsyncRetryScheduler`, an
internal class that the control still leads with. For UP-0031 the committed draft already met the criterion, but the
reader's own words say its first paragraph leaves the importance unsaid; the skill rewrite adds the consequence (only a
warning, the run goes on) and meets the criterion with a stated impact, while the control, which cut the first paragraph
to one sentence, does not meet it. The criterion is lenient (it accepts any answer that does not begin with "not said"),
so the table is read together with the reader's words, not instead of them.

Codex proof run (reader pass on the UP-0026 text, question 1): "I read this as an Axon retry bug. If the callback for a
retry throws, the caller can wait indefinitely for the command result. It concerns me as a maintainer because it affects
the command bus API and the report names multiple affected versions. The consequence sounds serious. I don't yet know
how often an application hits that path." Its other findings were two sentences it could cut and two places where it
lacked a connecting step.

## Rewritten drafts (never posted)

Outputs of the skill writer runs. Nothing below was posted, pushed or sent upstream.

### UP-0026, rewritten with the skill

````markdown
`RetryingCommandBus.dispatch` never completes, and logs nothing, when a retried dispatch throws

### Basic information

When the command bus behind a `RetryingCommandBus` throws from `dispatch` on a retry, instead of returning a failed future, the future that `RetryingCommandBus.dispatch` returned never completes. The caller waits forever, and nothing logs the exception. This happens on any attempt, not only the first retry. A delegate is allowed to throw here, because `CommandBus.dispatch` documents `@throws NoHandlerForCommandException`.

* Axon Framework version: 5.4.2. The same happens with 5.4.1, with `5.4.3-SNAPSHOT` (built from the head of `axon-5.4.x` on 2026-12-04) and with `5.5.0-SNAPSHOT` (built from `main` on 2026-12-04).
* JDK version: Temurin, `openjdk version "25.0.5.1" 2026-11-17 LTS`
* Complete executable reproducer: inline below. It is a JUnit test class that needs only `org.axonframework:axon-messaging` and JUnit 6.1.3.

### Steps to reproduce

1. Create a Gradle build with these dependencies:
   * `org.axonframework:axon-messaging` 5.4.2 or one of the versions above. The snapshots come from `https://central.sonatype.com/repository/maven-snapshots/`.
   * `org.junit.jupiter:junit-jupiter` 6.1.3.
   * `org.junit.platform:junit-platform-launcher` at runtime.
2. Add the test class below as `ThrowingRetryDispatchTest` and run it. The test sends one command through a `RetryingCommandBus` that allows three attempts. The delegate bus fails its first dispatch with a failed future, and it throws on the retry.

```java
package repro;

import org.axonframework.common.infra.ComponentDescriptor;
import org.axonframework.messaging.commandhandling.CommandBus;
import org.axonframework.messaging.commandhandling.CommandHandler;
import org.axonframework.messaging.commandhandling.CommandMessage;
import org.axonframework.messaging.commandhandling.CommandResultMessage;
import org.axonframework.messaging.commandhandling.GenericCommandMessage;
import org.axonframework.messaging.commandhandling.retry.RetryingCommandBus;
import org.axonframework.messaging.core.MessageType;
import org.axonframework.messaging.core.QualifiedName;
import org.axonframework.messaging.core.retry.AsyncRetryScheduler;
import org.axonframework.messaging.core.retry.ExponentialBackOffRetryPolicy;
import org.axonframework.messaging.core.retry.MaxAttemptsPolicy;
import org.axonframework.messaging.core.retry.RetryPolicy;
import org.axonframework.messaging.core.unitofwork.ProcessingContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.IntFunction;

import static org.junit.jupiter.api.Assertions.fail;

class ThrowingRetryDispatchTest {

    private final ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();
    private final RetryPolicy policy = new MaxAttemptsPolicy(new ExponentialBackOffRetryPolicy(1), 3);
    private final CommandMessage command = new GenericCommandMessage(new MessageType("test.Command"), "payload");
    private final AtomicInteger dispatches = new AtomicInteger();

    @AfterEach
    void shutDown() {
        executor.shutdownNow();
    }

    @Test
    void retryingCommandBusCompletesWhenTheRetriedDispatchOfItsDelegateThrows() throws Exception {
        CommandBus delegate = new ScriptedBus(n -> {
            dispatches.set(n);
            if (n == 1) {
                return CompletableFuture.failedFuture(new IllegalStateException("first dispatch failed"));
            }
            throw new IllegalStateException("dispatch " + n + " threw");
        });

        CompletableFuture<CommandResultMessage> result =
                new RetryingCommandBus(delegate, new AsyncRetryScheduler(policy, executor)).dispatch(command, null);

        assertCompletes("RetryingCommandBus.dispatch", result);
    }

    private void assertCompletes(String what, CompletableFuture<?> future) throws InterruptedException {
        try {
            future.get(2, TimeUnit.SECONDS);
            System.out.println("COMPLETED " + what + " (dispatches: " + dispatches.get() + ")");
        } catch (ExecutionException e) {
            System.out.println("COMPLETED " + what + " exceptionally with " + e.getCause()
                                       + " (dispatches: " + dispatches.get() + ")");
        } catch (TimeoutException e) {
            fail(what + " did not complete within 2 seconds (dispatches: " + dispatches.get() + ")");
        }
    }

    /** A bus whose n-th dispatch (counting from 1) is decided by a script that may return a future or throw. */
    private record ScriptedBus(IntFunction<CompletableFuture<CommandResultMessage>> script, AtomicInteger counter)
            implements CommandBus {

        ScriptedBus(IntFunction<CompletableFuture<CommandResultMessage>> script) {
            this(script, new AtomicInteger());
        }

        @Override
        public CompletableFuture<CommandResultMessage> dispatch(CommandMessage command,
                                                                ProcessingContext processingContext) {
            return script.apply(counter.incrementAndGet());
        }

        @Override
        public CommandBus subscribe(QualifiedName name, CommandHandler commandHandler) {
            return this;
        }

        @Override
        public void describeTo(ComponentDescriptor descriptor) {
            // nothing to describe
        }
    }
}
```

### Expected behaviour

The retry policy treats an exception that the delegate throws like any other failed attempt. It either tries again, or the future from `RetryingCommandBus.dispatch` completes exceptionally with that failure.

### Actual behaviour

The future never completes. The delegate ran twice: the failed first dispatch and the retry that threw. No further attempt was made, and nothing reports the exception. The test fails the same way on 5.4.2, 5.4.1, `5.4.3-SNAPSHOT` and `5.5.0-SNAPSHOT`. This is the test's line from Gradle's output on 5.4.2:

```
ThrowingRetryDispatchTest > retryingCommandBusCompletesWhenTheRetriedDispatchOfItsDelegateThrows() FAILED
    org.opentest4j.AssertionFailedError: RetryingCommandBus.dispatch did not complete within 2 seconds (dispatches: 2)
```

A related case: when the delegate throws on the first dispatch, `RetryingCommandBus.dispatch` throws to its caller instead of returning a failed future. The retry policy then never sees that failure.

The likely place is `RetryTask.run` in `AsyncRetryScheduler` ([5.4.2, lines 117 to 146](https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/messaging/src/main/java/org/axonframework/messaging/core/retry/AsyncRetryScheduler.java#L117-L146)). It calls the dispatcher without catching an exception, so the result is never completed, and the exception ends up only in the `ScheduledFuture` that the scheduler discards. A patched copy that catches the exception there and turns it into `MessageStream.failed(e)` lets the test pass.

Happy to send a fix PR with a regression test once this is confirmed.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._

````

### UP-0031, rewritten with the skill

````markdown
/gsd-quick --validate: the plan checker rejects the `type="tracer"` task that the planner itself wrote

### Pre-submission checklist

- [x] I have searched existing issues and this bug has not already been reported

### GSD Version

1.24.0

### Runtime

Claude Code

### Operating System

macOS

### Node.js Version

v24.20.0

### Shell

/bin/zsh

### Installation Method

Updated from a previous version

### What happened?

I ran `/gsd-quick --validate`. The planner opened the plan with a `type="tracer"` task. The plan checker then flagged that task as an invalid task type and suggested changing it to `type="auto"`. The planner and the checker disagree about which task types are valid. The result is only a warning: the run goes on if I keep the tracer and choose "Force proceed".

The checker's list of valid types may not include `tracer` yet ([`agents/gsd-plan-checker.md` line 846](https://github.com/open-gsd/gsd-core/blob/a2d97ec04071a9d309e0304f11ba23a0c27b2631/agents/gsd-plan-checker.md#L846)).

### What did you expect?

The checker accepts a tracer task as a valid task type.

### Steps to reproduce

1. Run `/gsd-quick --validate` with a task of several steps.
2. The first task of the plan has `type="tracer"`.
3. The plan checker reports the warning below.

### Error output / logs

```shell
**1. [task_completeness] Every task carries a type the executor dispatches (auto, checkpoint:*, tdd)**
- Evidence: `<task type="tracer" tdd="true">`. `tracer` is not one of the valid types.
- Example fix (non-binding): `<task type="auto" tdd="true">`.
```

### GSD Configuration

_No response_

### GSD State (if relevant)

_No response_

### Runtime settings.json (if relevant)

_No response_

### How often does this happen?

Sometimes / intermittent

### Impact

Minor — Cosmetic or edge case

### Workaround (if any)

Keep the tracer and choose "Force proceed" if the warning is still there after the last check.

### Additional context

_Prepared with an AI coding agent; I reviewed and approved the text before posting._

### Privacy Checklist

- [x] I have reviewed all pasted output for PII (usernames, paths, API keys) and redacted where necessary

````

## For the author

- **OD-8 changes.** ADR-0013 carries the amendment of 2026-12-12 (the meaning criterion: a finding counts when the change
  makes the meaning fuller or clearer for the reader, with no length norm). It names the replaced clause "review findings
  correct facts and do not grow the text" and the replaced brief wording "never to add evidence", and gives the reason
  (the earlier rule targeted evidence-seeking reviews, the criterion covers that case and keeps additions a reader needs,
  such as the scope of a problem). The in-place pointer sits in the Review brief bullet, which also holds the OD-8a brief.
  No other rule of ADR-0013 changed (the removed-lines gate shows the date and that bullet only). `upstream-contribution`,
  `docs/tooling.md` "Reviews" and `docs/templates/upstream-issue.md` repeat the criterion and the OD-8a brief.
- **PC-2.** The fix pull request body line of `upstream-contribution` was "Keep the body short: the problem, the
  solution, the migration, one paragraph on the alternative and the verification." It now reads "The body holds the
  problem, the solution, the migration, one paragraph on the alternative and the verification, and every part makes the
  meaning fuller or clearer for the maintainer (ADR-0013, amendment of 2026-12-12)." The bullet on a rough budget of diff
  lines, tests and body words, set before implementing, stays as guidance (it is not a gate and not the repeated wording).
- **Open decision.** Whether the reader pass becomes a numbered publication step of ADR-0013 (OD-2) is decided with the
  todo `2026-12-01-generalize-the-reader-gate-beyond-adrs.md`. This task added no step.
- **Governed file.** `scripts/doctor.sh` is the only governed path changed: one name in the `claude-tracking` allow-list
  group and its comment and fail message. The merge hook asks once, and the pull request needs the `governance-approved`
  label.
- **UP-0031 input (PC-5).** The input is the committed plain draft of record revision `b17ab053`, not the longer first
  draft the reviews saw, which was never committed. Note the result: that draft already met the reader criterion, so the
  UP-0031 check shows what the skill adds (the consequence in the opening, a stated impact) and what the control lacks,
  not a before-and-after reversal. UP-0026 is the case with a clear reversal.
- **Lenient criterion.** The pass criterion of the plan accepts any reader answer that does not start with "not said".
  The UP-0031 "before" reading passed it although the reader wrote that the importance is not said in the first
  paragraph. If a stricter gate is wanted, it belongs to the measured reader gate of the todo above.

## Deviations from Plan

### Process deviations

**1. [Orchestrator constraint] The SUMMARY is not committed.** The plan commits the SUMMARY sections with each task and
sets `status: complete` in the Task 3 commit. The task instruction says the orchestrator handles the docs commit and
forbids committing SUMMARY.md, STATE.md and PLAN.md, so the SUMMARY stays untracked in the worktree. Consequences: the
Task 3 gates "dirty tree" and the SUMMARY-section checks read the working tree file, and the dirty-tree gate sees this one
untracked file and nothing else (`git status --porcelain` lists only it).

**2. [Orchestrator constraint] The todo move was committed on its own** (`19e8c431`), because the todo is a tracked
planning file that the plan commits together with the SUMMARY, and it is not one of the files the constraint names.

**3. [Rule 3 - Blocking] Vale alert in `docs/tooling.md`.** Found during Task 3: the new paragraph said "triages", which
Vale.Spelling rejects. Fixed to "judges" before the commit. Files: `docs/tooling.md`.

**4. [Attribution] Commit trailer.** The task instruction asked for the trailer `Co-Authored-By: Claude Opus 5.5`, while
the session's attribution rule names the model that actually ran, so the commits carry
`Co-Authored-By: Claude Sonnet 5.5 <noreply@anthropic.com>`.

**5. [Command name] `todo complete` is `query todo.complete`** in this `gsd-tools` version. Same effect.

**Total deviations:** 5, none changing the result. **Impact on plan:** the author gets one docs commit for the SUMMARY
from the orchestrator instead of per-task SUMMARY commits.

## Known Stubs

None.

## Threat Flags

None. No new network endpoint, auth path or schema; the reader pass sends only the request to OpenAI and the skill and
public drafts to the model service, as the threat register (T-e7v-04, T-e7v-05) assumed.

## Self-Check: PASSED

Created files exist (the skill, the closed todo); commits 3eab7ebd, c146f117, 16b6875f and 19e8c431 are ancestors of HEAD;
the SUMMARY is the only untracked file and stays uncommitted for the orchestrator.

## Orchestrator follow-up

- `0b67f3ce`: after the UP-0026 check, the skill asks the writer to find out who meets a problem, and how often, before
  drafting, because a rewrite of a text cannot add a fact nobody had checked.
- After the verifier passed, one more commit wrapped the reworded approval bullet of `upstream-contribution` at 120
  columns (a verifier finding), so `verification.status` reads `stale`; the change is whitespace only.
