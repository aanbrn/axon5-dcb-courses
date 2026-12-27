---
status: "accepted"
date: "2026-12-27"
decision-makers: ["repository author"]
---

# ADR-0043: Project skills are tracked in `.claude/skills/` until the repository-local plugin exists

## Context and Problem Statement

The project writes skills of its own: instructions that Claude Code loads when their description fits a task. AIDEV-02
places them in a repository-local plugin outside `.claude/`, and that plugin arrives in Phase 8. ADR-0014 decides which
files under `.claude/` are tracked and how third-party skills are admitted.

From 2026-11-30 on, the project needed skills of its own before that plugin exists, and had five of them by 2026-12-12.
The question is where they live until the plugin arrives, and on what terms.

## Decision Drivers

- AIDEV-02: the project's own skills belong in a repository-local plugin outside `.claude/`, which arrives in Phase 8.
- Claude Code loads project skills only from `.claude/skills/`.
- A procedure that lives in the memory of one machine is not reviewed and not shared.
- Each admission is a decision of the author.

## Considered Options

- Tracking each project skill in `.claude/skills/` until the plugin of AIDEV-02 exists (chosen on 2026-11-30 for
  `verify-before-commit`, and on the same terms on 2026-12-10 for `upstream-contribution`, `orchestrate-gsd` and
  `reconcile-knowledge`, on 2026-12-12 for `writing-for-readers`, on 2026-12-17 for `write-codebase-map`, on
  2026-12-19 for `independent-reviews`, `update-dependencies` and `handle-incoming-pull-request` and on 2026-12-20
  for `select-agent-skills`, `add-project-skill`, `ship-pull-request`, `triage-ci-failures` and
  `change-outside-services`, on 2026-12-22 for `merge-pull-request`, on 2026-12-25 for `contribute-to-axoniq`, on
  2026-12-26 for `contribute-to-gsd-core` and on 2026-12-27 for `contribute-to-detekt`).
- Building the plugin now, ahead of Phase 8 (weighed on 2026-11-30).
- A directory outside `.claude/` that only GSD's `agent_skills` reads (weighed on 2026-11-30).
- Keeping the content of the three skills of 2026-12-10 in Claude Code memory on one machine (weighed on 2026-12-10).
- Putting all of that content into `.claude/CLAUDE.md` (weighed on 2026-12-10).
- Adopting a community writing skill as a vendored copy or a pinned plugin (weighed on 2026-12-12).
- Adding the writing rules to `upstream-contribution` only (weighed on 2026-12-12).

## Decision Outcome

Chosen option: "tracking each project skill in `.claude/skills/` until the plugin of AIDEV-02 exists", because Claude Code
loads project skills only from there, so every session and every GSD agent gets them now with no install step, and the
plugin arrives only in Phase 8.

### The rule

Each project skill is a project-owned `SKILL.md` under `.claude/skills/<name>/`, tracked by name as a narrow exception of
the tracked `.claude/` files of ADR-0014 until the plugin of AIDEV-02 exists. A further project skill before the plugin
is admitted on the same terms by a decision of the author that this ADR records.

### The admitted skills

Each entry names a project skill, the decision of the author that admitted it, and why the knowledge became a skill of
its own, as things stood on the day of the admission. The `description` in the front matter of the skill's `SKILL.md`
owns what the skill covers, so no entry restates it, and a change of that scope leaves this section as it is.

- **`verify-before-commit` (2026-11-30).** On 2026-11-30 the phase 03 regression gate failed twice on a test fixture of
  `:contracts-kernel`, in detekt on the `testFixtures` source set and then in Qodana, because the code fixers had
  verified only targeted tests and Spotless. GSD has no configuration key for the code fixer's verification command,
  and its syntax check has no Kotlin row. The author named the path in the task of 2026-11-30.
- **`upstream-contribution`, `orchestrate-gsd` and `reconcile-knowledge` (2026-12-10).** An audit of the Claude Code
  memory of this project found procedures that lived on one machine only, and the frequency rule, which the routing of
  the `reconcile-knowledge` skill owns (ADR-0032), sent each of them to a skill. The author admitted the three skills on
  2026-12-10.
- **`writing-for-readers` (2026-12-12).** Texts for people came out as walls of correct terms and analysis, and reviews
  that asked for evidence made them longer (UP-0026 and UP-0031). No community skill covered the pattern: the closest
  covered about two of its five points and were single-author or carried no licence file, so the project wrote its own
  and credited the ideas it adapted, with no text copied. The author admitted it on 2026-12-12.
- **`write-codebase-map` (2026-12-17).** The `gsd-codebase-mapper` agents write each document of the codebase map
  fresh and read neither the committed map nor the owners of the rules, the map is regenerated at the start of every
  phase, and `agent_skills` (ADR-0004) is the only project-controlled input of a mapper, so an instruction for the
  mappers has to be a skill. The author decided this on 2026-12-17.
- **`independent-reviews` (2026-12-19).** The commands of the fresh-agent and Codex reviews sat on a page for people,
  where an agent finds them only when it knows to open it (ADR-0048). No admitted skill covered them:
  `upstream-contribution` covered upstream texts and patches only, while decision documents for the author get the
  same reviews (ADR-0044); `writing-for-readers` held how to write only and was self-contained, so commands of two
  command line tools would have given it a second reason to change; and `orchestrate-gsd` covered GSD workflows, which
  these reviews are not. The author allowed one new project skill for a procedure that no admitted skill covers when
  approving quick batch 261219-gtj on 2026-12-19.
- **`update-dependencies` (2026-12-19).** ADR-0048 moved the agent procedures out of `docs/tooling.md`, and no admitted
  skill covered the dependency updates: `orchestrate-gsd` held refinements of GSD workflows, so Renovate behaviour
  would have given it a second reason to change (ADR-0029, rule 1). On 2026-12-18 an agent missed the Renovate rebase
  procedure that lived only on that page. The author decided this on 2026-12-19 through item 261219-gtl of quick batch
  261219-gtj.
- **`handle-incoming-pull-request` (2026-12-19).** ADR-0048 decides how the maintainer's agent handles a pull request
  from outside the repository, and that an agent procedure lives in a skill. The author decided this on 2026-12-19
  through quick batch 261219-gtj.
- **`select-agent-skills` (2026-12-20).** No admitted skill fitted: `orchestrate-gsd` held refinements of GSD workflows,
  and a survey method with a trial instrument would have given it a second reason to change (ADR-0029, rule 1). The
  trial instrument sat on a page for people, where an agent finds it only when it knows to open it (ADR-0048). The
  author chose a skill over a section of `orchestrate-gsd` on 2026-12-20 (decision 7 of the agent skills survey).
- **`add-project-skill` (2026-12-20).** The steps of adding a project skill sat in the `reconcile-knowledge` skill and
  gave it a second purpose, so an agent that added a skill outside a knowledge reconciliation did not meet them by the
  name of a skill (ADR-0029, questions 1 and 4). A procedure belongs in a skill (ADR-0048). The author decided this on
  2026-12-20 in the triage of the second ADR-0029 audit.
- **`ship-pull-request`, `triage-ci-failures` and `change-outside-services` (2026-12-20).** Next to its refinements of
  GSD workflows, `orchestrate-gsd` held three procedures that run outside any GSD workflow: the shipping of a pull
  request, the triage of a failed CI run and a change to GitHub or a third-party service. Other skills depended on
  exactly those sections, which showed three separate purposes, while the skill's name stated only GSD (ADR-0029,
  questions 1 to 4, audit finding T-04). The author decided the split on 2026-12-20.
- **`merge-pull-request` (2026-12-22).** The first version of `ship-pull-request` held two purposes: shipping the
  session's own branch, and the rules that every pull request of the repository follows until it merges and right
  after. Skills that merge a pull request they did not open cited the whole shipping skill for the second purpose
  (ADR-0029, questions 1, 3 and 4). The author decided on 2026-12-22 to split the second purpose into its own skill.
- **`contribute-to-axoniq` (2026-12-25).** `upstream-contribution` holds the steps for every upstream project, so the
  rules of one organisation would give it a second reason to change (ADR-0029, rule 1). The official plugin of the
  organisation (ADR-0014) holds neither the line limit of its repositories nor the commands of their checks, and names
  a file that is gone. ADR-0030 asks for a skill of each upstream project. The author decided this on 2026-12-25.
- **`contribute-to-gsd-core` (2026-12-26).** ADR-0030 asks for a skill of each upstream project, and open-gsd/gsd-core
  had got three pull requests from this repository without one. `upstream-contribution` held a paragraph on the test
  suite of this one project, which gave the steps for every project a second reason to change (ADR-0029, rule 1). The
  author decided this on 2026-12-26.
- **`contribute-to-detekt` (2026-12-27).** ADR-0030 asks for a skill of each upstream project, and detekt/detekt had got
  a pull request from this repository without one (UP-0035). The author decided this on 2026-12-27.

### Controls

- The skills are Markdown only and project-owned, so the aggregate MIT annotation of `REUSE.toml` covers them.
- `.gitignore` admits each skill by name, the one list of the tracked skills, and the `claude-tracking` step of
  `scripts/lint.sh` fails on a skill directory that git does not track in full.
- Which GSD agents load a project skill is the `agent_skills` mapping of ADR-0004, pinned by its whole-file policy. The
  skills that no agent loads are listed in `governance/unmapped-skills.txt`, and ADR-0004 owns the rule that every
  tracked skill is mapped or listed. Every session and every agent also finds a project skill by its description.
- No project skill is a governed path, because a skill cannot make a CI gate pass. `verify-before-commit` only tells
  agents to run the gates that CI runs anyway.

### Exit

When the plugin of AIDEV-02 lands in Phase 8, every project skill moves into it, an `agent_skills` entry changes to the
plugin reference and the exception goes.

### Consequences

- Good, because GSD agents and every session get the project skills now with no install step, and every contributor and
  every worktree gets them as reviewed repository files.
- Good, because the executor and the code fixer run the gate commands, scoped to what they touch, before they commit.
- Bad, because the tracked `.claude/` files of ADR-0014 carry one more narrow exception, and the skills move again when
  the plugin arrives.

### Confirmation

- The `claude-tracking` step of `scripts/lint.sh` fails on a file under `.claude/skills/` that git does not track, on a
  tracked skill directory without its `SKILL.md` and on a `.claude/` file tracked against `.gitignore`, locally and in
  the CI Lint job.
- The author reviews a new or changed project skill with the review question of ADR-0029.

## Pros and Cons of the Options

### Tracking each project skill in `.claude/skills/` until the plugin exists

- Good, because GSD agents and ordinary sessions get it now with no install step.
- Bad, because it is a narrow exception to the tracked `.claude/` files of ADR-0014, and it moves again when the plugin
  arrives.

### Building the plugin now, or a directory outside `.claude/`

- Building the plugin now would pull Phase 8 work (a marketplace file and a per-clone install) forward for one skill, and
  a directory outside `.claude/` would reach the GSD agents only.

### Claude Code memory or `.claude/CLAUDE.md` for the three skills of 2026-12-10

- Keeping the content in memory leaves it on one machine without review, and putting all of it into `.claude/CLAUDE.md`
  would load long rare procedures into every session.

### A community writing skill, or `upstream-contribution` only

- A community skill does not fit: the closest cover about two of the five points of `writing-for-readers` and are
  single-author or carry no licence file.
- Adding the rules to `upstream-contribution` would tie them to upstream texts, while the rules apply to every text a
  person reads.

## More Information

- Until 2026-12-16 this decision was part of ADR-0014, in three sections dated 2026-11-30, 2026-12-10 and 2026-12-12.
  ADR-0014 keeps the admission of third-party skills and MCP servers and the tracked `.claude/` files. Quick task
  261216-k8y moved the decision here because it changes for a different reason, the plugin of AIDEV-02 (ADR-0029,
  rule 1). This ADR supersedes that part of ADR-0014. The rules are stated in their current form, and no decision
  changed.
- Updated on 2026-12-18 (recorded by quick task 261217-key): the author admitted `codebase-map-citations` on 2026-12-17
  on the terms above. The rule, the controls and the exit did not change.
- Updated on 2026-12-19 (recorded by quick task 261219-gtk): the author admitted `independent-reviews` on 2026-12-19
  on the terms above. The rule, the controls and the exit did not change.
- Updated on 2026-12-19 (recorded by quick task 261219-gtl): the author admitted `update-dependencies` on 2026-12-19
  on the terms above. The rule, the controls and the exit did not change.
- Updated on 2026-12-19 (recorded by quick task 261219-gtp): the author admitted `complete-hand-made-pull-request` on
  2026-12-19 on the terms above. The rule, the controls and the exit did not change.
- Updated on 2026-12-19 (recorded by quick task 261219-kdq): the scope of `complete-hand-made-pull-request` widened to
  every pull request from outside the repository, as ADR-0048 now decides. The rule, the controls and the exit did not
  change.
- Updated on 2026-12-19 (recorded by quick task 261219-p72): the scope of `update-dependencies` widened from the
  vendored skills to every vendored copy that no manager tracks, as the author decided through item 261219-p72 of quick
  batch 261219-p70 (ADR-0048). The rule, the controls and the exit did not change.
- Updated on 2026-12-19 (recorded by quick task 261219-p73): the scope of `reconcile-knowledge` widened to the steps of
  adding a project skill, which moved there from `docs/tooling.md` (ADR-0048), as the author decided through item
  261219-p73 of quick batch 261219-p70. The rule, the controls and the exit did not change.
- Updated on 2026-12-21 (recorded by quick task 261221-9zi): the author admitted `select-agent-skills` on 2026-12-20
  on the terms above. The rule, the controls and the exit did not change.
- Updated on 2026-12-21 (recorded by quick task 261221-ccr): `.gitignore` became the one list of the admitted skills and
  the check moved to the lint step. The rule, the admission by the author and the exit did not change.
- Updated on 2026-12-21 (recorded by quick task 261221-f3l): the author renamed `verify-touched-modules` to
  `verify-before-commit` on 2026-12-20, because the skill verifies any change before it is committed and not only the
  touched modules (ADR-0029, question 4 of Confirmation). The rule, the controls and the exit did not change.
- Updated on 2026-12-21 (recorded by quick task 261221-htl): each entry of The admitted skills names the skill, the
  decision of the author that admitted it and why the knowledge became a skill of its own, as things stood on the day
  of the admission. The `description` in the skill's `SKILL.md` owns what the skill covers, so no entry restates it and
  a change of that scope needs no note here (ADR-0029, question 2 of Confirmation; audit finding T-14). The sentences
  on which GSD agents load a skill went as well, because the `agent_skills` mapping of ADR-0004 owns them. The rule,
  the controls and the exit did not change.
- Updated on 2026-12-21 (recorded by quick task 261221-q5e): the author admitted `add-project-skill` on 2026-12-20 on
  the terms above. The steps of adding a project skill moved there from the `reconcile-knowledge` skill, which keeps the
  reconciliation alone. The paragraph of The rule that only named the requirements citing this ADR went (ADR-0029,
  question 3), and `.planning/REQUIREMENTS.md` keeps the citation. The rule, the controls and the exit did not change.
- Updated on 2026-12-21 (recorded by quick task 261221-tz3): the controls cite ADR-0004 for the skills that no agent
  loads and for their list. The rule, the controls and the exit did not change.
- Updated on 2026-12-21 (recorded by quick task 261221-vds): the author renamed `codebase-map-citations` to
  `write-codebase-map` on 2026-12-20, because writing a document of the codebase map is the skill's purpose and citing
  the owner of a rule is one of its three rules (ADR-0029, question 4 of Confirmation). The rule, the controls and the
  exit did not change.
- Updated on 2026-12-21 (recorded by quick task 261221-vds): the author renamed `complete-hand-made-pull-request` to
  `handle-outside-pull-request` on 2026-12-20, because the skill handles every pull request from outside the repository,
  as its title says, and merges one prepared through Claude Code without completing it (ADR-0029, question 4 of
  Confirmation). The rule, the controls and the exit did not change.
- Updated on 2026-12-22 (recorded by quick task 261222-d53): the author admitted `ship-pull-request`,
  `triage-ci-failures` and `change-outside-services` on 2026-12-20 on the terms above, and `orchestrate-gsd` keeps the
  refinements of GSD workflows. The rule, the controls and the exit did not change.
- Updated on 2026-12-22 (recorded by quick task 261222-d53): the author admitted `merge-pull-request` on 2026-12-22 on
  the terms above. The rule, the controls and the exit did not change.
- Updated on 2026-12-22 (recorded by quick task 261222-d53): the author renamed `handle-outside-pull-request` to
  `handle-incoming-pull-request` on 2026-12-22, because "outside" also reads as a pull request from this repository to
  an upstream project, while the skill handles only one that a contributor opens against this repository (ADR-0029,
  question 4 of Confirmation). The rule, the controls and the exit did not change.
- Updated on 2026-12-25 (recorded by quick task 261225-umz): the author admitted `contribute-to-axoniq` on 2026-12-25
  on the terms above. The rule, the controls and the exit did not change.
- Updated on 2026-12-26 (recorded by quick task 261226-c7m): the author admitted `contribute-to-gsd-core` on 2026-12-26
  on the terms above. The rule, the controls and the exit did not change.
- Updated on 2026-12-27 (recorded by quick task 261227-7vp): the author admitted `contribute-to-detekt` on 2026-12-27
  on the terms above. The rule, the controls and the exit did not change.
- Decisions: the author decisions of 2026-11-30, 2026-12-10, 2026-12-12, 2026-12-17, 2026-12-19, 2026-12-20,
  2026-12-22, 2026-12-25, 2026-12-26 and 2026-12-27. Requirements: AIDEV-02 and AIDEV-03.
- Revisit this decision when the plugin of AIDEV-02 lands.
