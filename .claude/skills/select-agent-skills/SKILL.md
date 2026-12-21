---
name: select-agent-skills
description: How the orchestrating session re-selects the agent skill set, by surveying the installed skills and the community candidates against the Review criteria, running A/B trials of a shortlisted skill and recording the verdicts that the author confirms. Use it at the start of every phase, right after the codebase map refresh and before /gsd-discuss-phase, whenever the author asks to survey, add, replace or drop an agent skill, and when a trial of a skill is designed, run or scored.
---

# Select agent skills

The skill set of the agents is chosen again at every phase, because the phase brings new technology and new kinds of
agent work. The orchestrating session runs the re-selection as a GSD quick task, so the record changes and the trial
files land in one reviewed change. No GSD agent loads this skill through `agent_skills`.

Each rule has one owner, and this skill cites the owner and never restates the rule:

- `docs/tooling.md`, section "Review criteria": the vetting points and the selection criteria that every verdict
  applies, and the re-selection at the start of every phase (criterion 12).
- ADR-0014: the admission, pinning and vendoring of a third-party skill, and the revisit of a deferred verdict when its
  phase starts.
- ADR-0043 and the `reconcile-knowledge` skill, section "Adding a project skill": the admission of a project skill.
- ADR-0004: which GSD agent loads which skill.
- ADR-0044: a model gives findings only, and the author alone confirms a verdict.
- `docs/agent-skills-survey.md`: the record of every re-selection so far.

## 1. When it runs

At the start of every phase, right after the codebase map refresh of that phase and before `/gsd-discuss-phase`, so the
phase is discussed and planned with a set that the author confirmed. This is the timing of criterion 12. It also runs
whenever the author asks.

## 2. Scope

1. The goal and the requirements of the starting phase (`.planning/ROADMAP.md`, `.planning/REQUIREMENTS.md`), and the
   technology areas and the kinds of agent work that the phase brings.
2. The installed set: the tracked directories under `.claude/skills/`, `enabledPlugins` in `.claude/settings.json` and
   `agent_skills` in `.planning/config.json`.
3. The open verdicts: the rows of the Survey table of `docs/tooling.md` whose phase column names the starting phase, and
   the rows of `docs/agent-skills-survey.md` that name that phase or the next re-selection.
4. For each installed third-party skill, whether its source moved past its pin. This only tells whether the verdict
   still rests on the text that was read. Moving a pin is a dependency update and not part of the re-selection.

## 3. Survey

1. Search with the commands that worked on 2026-12-20: `gh search code` with `filename:SKILL.md` and the phrases of each
   need, `gh search repos` with the same phrases and the word skill, and the official vendor repositories of the phase's
   stack. Use registries and listings for names only, because they carry summaries and their star counts differ
   between pages.
2. Read every candidate that a listing does not already rule out at its source, at a full commit, through `gh api`: the
   owner, the licence, the last push, the commit of the default branch, its `SKILL.md` and its file list. Never run a
   candidate's files. Install or vendor nothing before the author's approval (ADR-0014).
3. Judge every installed skill and every read candidate against the Review criteria.
4. Give each one a verdict in these forms. An installed skill is keep, replace (naming the replacement) or drop. A
   candidate is reject with the reason, reject unread (marked as an assumption), or shortlisted for a trial, which is
   right only when a trial alone can tell whether it changes what an agent proposes.
5. For a candidate meant for a GSD agent, name the agent and the bytes that its `SKILL.md` adds to every spawn of that
   agent.
6. Say plainly where no skill exists for a need.

## 4. The author's answer before any trial

Show the verdicts and the shortlist. For each trial show the agent with its model and effort, the input commit and the
workspace file list, the arms, the ground truth with its leak terms, the checklist and the cap per arm. Run only the
trials and the arms that the author approves.

## 5. How a trial runs

Seven points apply to every trial.

1. The agents run as print-mode Claude Code processes, because the executor has no tool to spawn an agent. Each approved
   arm is one run with the read-only tools `Read,Grep,Glob` in safe mode, with no session persistence and in a
   workspace outside the checkout. The arm has no `Agent` tool, so a lever of a skill that spawns sub-agents cannot
   run. Start each run from the workspace of its arm, with stdin from `/dev/null` and the output in the JSON file of
   the arm. The model of the agent comes from the gsd-tools verb `resolve-model <agent>` and its effort from the
   `effort:` line of its file under `.claude/agents/`.

   ```bash
   claude -p --safe-mode --no-session-persistence --tools "Read,Grep,Glob" \
     --model <model> --effort <effort> --max-budget-usd <cap> --output-format json \
     "$(cat "$BRIEF")" </dev/null >"$ARM_JSON"
   ```

2. The workspace is made with `git archive` of a named commit and a curated list of tracked files, so no untracked file
   and no ground truth can enter. Choose an input state that neither states the ground truth nor holds a document that
   prescribes what the trial asks for, because such an input steers every arm (trial T1 of 2026-12-20). A leak check
   greps the workspace for the distinctive terms of the ground truth, and a file that hits is removed and the removal is
   recorded.
3. The brief is the `<role>` block of the agent file, the task, and an answer limit of about 600 words. Drop the `@`
   include lines of the role block and record the removal, because an arm with `Read` would follow them out of its
   workspace. Ask in the brief for nothing that a checklist item scores, because that makes the item trivial for every
   arm. A skill arm adds the full `SKILL.md` of the candidate at its pinned commit and says that its other files are
   under `skill/`, which mirrors how `agent_skills` forces `SKILL.md` and leaves the reference files to be read on
   demand.
4. Every approved arm runs once with `--max-budget-usd` set to the cap that the author approved for it. That per-run
   cap is the only budget control, with no total ceiling and no stop rule. A run that stops at its cap or fails is
   recorded as such, and the other runs go on. The real cost of a run is the `total_cost_usd` field of its JSON, and
   the answer is the `result` field.
5. The score is a checklist. Each item is a fact that an answer states or omits. An item counts as present only with a
   verbatim quote from that arm's answer.
6. No arm is graded and no winner is declared. The session proposes a verdict per candidate and the author confirms it,
   because a model gives findings only and the author alone confirms quality (ADR-0044).
7. The raw JSON, the briefs, the checklists, the extracted answers and the cost of every arm are kept under
   `trials/<trial>/` in the directory of the quick task that runs the re-selection, one directory per trial.

Every result states three limits:

- Each arm ran once, so a difference of one item cannot be told from the variation of a single run.
- The checklist counts facts and not clarity or usefulness, so a change of form goes unmeasured.
- The arms have no `Agent` tool, so a lever that spawns sub-agents does not run. The planner and the code reviewer of
  this project run without sub-agents too (decision 8 of 2026-12-20).

## 6. Verdicts

Propose a verdict for every installed skill and every candidate, with its evidence. The author confirms each one
(ADR-0044), and nothing is added, replaced, dropped or wired before that. After the confirmation:

- A third-party skill is admitted as ADR-0014 decides.
- A project skill is admitted as ADR-0043 decides, through the steps of the `reconcile-knowledge` skill.
- A change of `agent_skills` is a change of the GSD configuration (ADR-0004).
- A dropped skill leaves every place that admitted it.

## 7. The record

A changed verdict is written in the row that holds it: a technology area in the Survey table of `docs/tooling.md`, any
other skill or candidate in `docs/agent-skills-survey.md`. Each re-selection adds one dated section to that page with
the author's decisions and the trial results, also when nothing changed, so the next run sees what was checked. The
trial files stay under `trials/` of the quick task.
