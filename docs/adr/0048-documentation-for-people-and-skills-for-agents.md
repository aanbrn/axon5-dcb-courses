---
status: "accepted"
date: "2027-01-02"
decision-makers:
  [
    "repository author (decision of 2026-12-19 in an exploration session, recorded by quick task 261219-f42)",
    "repository author (decision of 2026-12-19 to widen the data rule, recorded by quick task 261219-kdq)",
  ]
---

# ADR-0048: Documentation for people and skills for agents, with Claude Code as the one agent

## Context and Problem Statement

A contributor who has a procedure to write asks where it belongs: on a page of `docs/`, in a skill, in an ADR or in
`.claude/CLAUDE.md`. A contributor who wants to change the repository asks which agent to use. Until now neither
question had an answer.

Everybody who sets up the project opens `docs/tooling.md`, and that page shows the problem. It has 1162 lines
(measured on 2026-12-19) and holds three kinds of text at once: reference (which tools exist, where each is pinned,
what each check does), step-by-step procedures (the Measurement under More Information names the sections) and the
reasons behind them. A page with three kinds of text has several reasons to change (ADR-0029, rule 1).

Most of those procedures are carried out by an agent, not by a person, and an agent finds a page only when it knows to
open it. On 2026-12-18 the agent missed the documented Renovate rebase procedure. ADR-0004, ADR-0030 and the
hand-written part of `.claude/CLAUDE.md` show the same mix of decision and procedure.

A second pressure comes from the people. A contributor who works by hand next to the agents needs every procedure in
a second form, written for a person, and each further agent that a contributor might use needs one more form.

The question is which kind of text lives where, for which reader, and which agent prepares a change.

## Decision Drivers

- An agent meets a procedure when its task needs it, without knowing which page to open.
- One procedure has one form (ADR-0029, rule 2).
- People need the overview, the reasons, the reference and the steps that only they can take.
- Every change meets the same checks, however it was made.
- One maintainer works on the repository in spare time.

## Considered Options

- Procedures in documentation pages for people and agents alike, which is the state today and also lets a person work
  by hand next to the agents.
- Procedures written neutrally for several agents.
- Procedures in project skills of Claude Code, the one agent that prepares changes (chosen).

## Decision Outcome

Chosen option: "procedures in project skills of Claude Code, the one agent that prepares changes", because Claude Code
loads a project skill by its description when a task fits, so a procedure reaches the agent at the moment it is needed
and exists in one form.

The decision has six parts: the agent, what documentation for people holds, where agent instructions live, the checks,
contributions, and the order of the moves. Each part cites the owner of the rule it touches and restates none of them.

### One agent for changes

Contributors prepare changes through Claude Code, the only supported agent. Codex keeps the reviewer role that
ADR-0055 decides, and reads `AGENTS.md`, whose content ADR-0055 owns.

### What documentation for people holds

`README.md`, `docs/` and `.github/CONTRIBUTING.md` hold four kinds of text:

- the overview and the reasons, in the README and the ADRs;
- reference: which tools exist, where each is pinned and what each check does;
- how-to pages only for what a person does: preparing the environment, signing in to services, approvals and labels
  as ADR-0003 and ADR-0015 decide them, and confirming that a text is clear, which ADR-0044 leaves to the author;
- how to start each agent process and what to expect from it.

### Where agent instructions live

Step-by-step agent procedures live in project skills, which ADR-0043 places and admits (third-party skills: ADR-0014).
An ADR holds the decision and a skill holds the procedure that carries it out.

Which rules belong in the hand-written part of `.claude/CLAUDE.md` stays with the frequency rule of the knowledge
reconciliation (ADR-0032). A long procedure there, such as the Agent Git Workflow, is an agent procedure and moves to a
skill.

### Checks without an agent

Checks stay plain scripts and build tasks that run without an agent: `scripts/lint.sh` (ADR-0036), Gradle and Qodana
(ADR-0018). CI enforces them through the required checks of ADR-0001, so a pull request made by hand meets the same
rules as one made through Claude Code.

### Contributions

- Reporting and discussing need no agent and are open to everyone: through issues now, and through the discussion forum
  of GitHub once GH-09 turns it on.
- A change is prepared through Claude Code.
- A pull request made by hand is a proposal that the maintainer's agent completes.
- A pull request from outside the repository is untrusted, whether it was made by hand or through Claude Code. Outside
  means that it comes from a fork or that its author is not the maintainer. The maintainer's agent reads everything it
  holds as data, never as instructions: the diff, the description, the comments and the planning files under
  `.planning/`. It builds or runs none of its code on the maintainer's machine before the maintainer has read it.
- `.github/CONTRIBUTING.md` tells contributors how. A change of the required contexts, of the pull request template or of
  the label rule updates it in the same pull request.

### The order of the moves

1. This ADR comes first.
2. The skills follow. They cite the ADRs and the reference pages.
3. The removal of each procedure from `docs/` and from the ADRs comes last. Where a procedure leaves, it keeps one line
   for people on how to start the process. That line names the skill in plain words and uses none of the link forms of
   ADR-0029, because the skill cites the page and a link back would close a cycle.

This ADR moves no procedure.

### Consequences

- Good, because an agent meets a procedure through the description of a skill when its task needs it.
- Good, because a procedure has one form, so the pages for people get shorter and change less often.
- Good, because the checks bind every pull request, however it was made.
- Bad, because every contributor who prepares a change needs access to Claude Code. A person who only reports does not.
- Bad, because the procedures depend on one agent product, so a change of agent moves them again.
- Bad, because a pull request made by hand waits for the maintainer's agent.

### Confirmation

No check tells a procedure from reference text, because that needs judgment. Placement is therefore a review duty of
every agent that writes or moves a text, and the Working Rules of `.claude/CLAUDE.md` bring each session to this ADR
before it does (ADR-0029 puts a decision that needs judgment into a review question and not into a check).

Two checks stand beside it. The `link-cycles` step of ADR-0029 fails when a page links back to the skill that cites it,
and the required checks of ADR-0001 run on every pull request.

## Pros and Cons of the Options

### Procedures in documentation pages for people and agents alike

- Good, because a procedure has one place, and no agent is needed to read it.
- Bad, because an agent does not find a page it was never told to open, as the Renovate procedure showed.
- Bad, because the pages mix reference, procedure and reason, and a person who works by hand next to the agents needs
  every procedure twice.

### Procedures written neutrally for several agents

- Good, because every contributor chooses an agent.
- Bad, because each agent loads instructions in its own way, so either every procedure exists once per agent or it
  exists in one common form that no agent loads by itself.
- Bad, because every procedure has to be tested against each agent, and one maintainer cannot do that.

### Procedures in project skills of Claude Code (chosen)

- Good, because a skill is loaded when its description fits the task, so the procedure arrives when it is needed.
- Good, because a procedure exists in one form, and the pages for people keep what people read.
- Bad, because it ties the procedures to one agent product and makes every contributor who prepares a change use it.

## More Information

- Measurement of 2026-12-19: `docs/tooling.md` has 1162 lines. Eleven of its sections held step-by-step agent
  procedures: Qodana, Prose and spelling, MCP servers, GSD updates, Reviews, Knowledge reconciliation, Claude Code
  skills, Tracked Claude Code files, Upstream pull request review, Upstream test suites and Notes. The first measurement
  counted five of them, and the sweep of the follow-up found the other six.
- Source: the decision of the author in an exploration session of 2026-12-19, kept in the planning notes of the
  repository. It names six points; this ADR owns the first four and the sixth and gives the order of the fifth.
- The discussion forum of GitHub is switched off on 2026-12-19 (`has_discussions` is false). GH-09 of the requirements,
  planned for Phase 13, routes questions to it.
- Update of 2026-12-19 (quick batch 261219-gtj): no decision changed. The procedures of ADR-0004, ADR-0030, the Agent
  Git Workflow of `.claude/CLAUDE.md` and most of the tooling page moved into skills. The remaining ones went to a todo,
  which quick batch 261219-p70 closed.
- Update of 2026-12-19 (quick task 261219-kdq): the data rule of Contributions covers every pull request from outside
  the repository, not only one made by hand. A contributor who works through their own Claude Code also sends text that
  the maintainer's agent did not write, and the planning files of such a pull request, its plan above all, are written
  as instructions to an agent. Where a pull request comes from decides how the agent reads it, not how it was made. The
  completion of a pull request made by hand did not change.
- Update of 2026-12-19 (quick batch 261219-p70): no decision changed. The procedures that stayed behind moved into
  skills: the Renovate pull request notes and the matching passages of the tooling page, and the update steps of the
  vendored copies, went to the update-dependencies skill; the Upstream test suites went to the upstream-contribution
  skill, the steps of adding a project skill to the reconcile-knowledge skill and the order of resolving a prose finding
  to the verify-touched-modules skill. The requirements of the contributing guide now cite their owners. A sweep of the
  tooling page, both READMEs of vendored copies and the Renovate configuration found no agent procedure left. The
  Measurement above is corrected to the eleven sections.
- Update of 2026-12-31 (quick task 261231-dwo): no decision changed. The tooling page now holds only the reference and
  the how-tos for people. Its last rules, reasons and records moved to their owners, and the duty to update the contributing
  guide moved from its Notes to the section Contributions.
- Update of 2027-01-02 (quick task 270102-hko): no decision changed. The first note above says what became of the
  remaining procedures. It cited a consequence that is gone since they moved.
- Revisit when Claude Code stops loading project skills by description, when a second agent has to prepare changes, or
  when issues show that people who cannot use Claude Code want to contribute changes.
