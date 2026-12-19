---
phase: quick-261219-gto
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - .claude/CLAUDE.md
  - .claude/skills/orchestrate-gsd/SKILL.md
  - docs/adr/0004-gsd-configuration.md
  - .planning/quick/261219-gto-move-the-agent-git-workflow-procedure-out-of-the-hand-writte/261219-gto-SUMMARY.md
autonomous: true

must_haves:
  truths:
    - "The hand-written part of `.claude/CLAUDE.md` has no git workflow section any more. Its Working Rules hold the short git rules a session needs before any skill loads, each in at most two lines (the frequency rule of ADR-0032, route b of the reconciliation): pull requests only from `gsd/phase-<N>-<slug>` branches with the rename of an `EnterWorktree` branch (GH-06, GH-07), no force-push, no `git stash`, git in a worktree (one command at a time, no git at the main checkout, no terminal step handed to the human), and governed paths (file tools only, citing ADR-0015, and a report when the author declines). A one-sentence pointer names the Orchestrate GSD skill in plain words, with no link form"
    - "The Orchestrate GSD skill owns the moved procedures, each with its reason: the section Executor worktrees (isolated dispatch, the committed PLAN and its parent as allowed bases, the `worktree.cleanup-wave` merge back with literal manifest and refs, the governed diff read before the author confirms the merge prompt) and the section Leaving a worktree (the six steps after the merge and the case of a worktree the human deleted). Both of its shipping sections point to Leaving a worktree instead of `.claude/CLAUDE.md`. Its front matter, and so the generated skills table, is unchanged"
    - "Every moved rule has one owner (ADR-0029, rule 2): none of the moved steps is left in `.claude/CLAUDE.md`, and the skill cites the Working Rules of `.claude/CLAUDE.md` for the sandbox refusal and ADR-0015 for the hooks instead of restating them"
    - "No live artifact still names the removed section: ADR-0004 cites the skill's Executor worktrees section, and reconcile-knowledge, `AGENTS.md`, `docs/tooling.md` and `.github/CONTRIBUTING.md` hold no reference. Records stay untouched (ADR-0048, `.planning/` history)"
    - "The generated sections of `.claude/CLAUDE.md` and every other hand-written line are unchanged. The `claude-md` and `link-cycles` steps pass, and so do `checkAdrs`, `spotlessCheck`, both architecture suites and the full `scripts/lint.sh` on the final commit"
  artifacts:
    - path: ".claude/skills/orchestrate-gsd/SKILL.md"
      provides: "The executor worktree steps and the steps for leaving a worktree after the merge, as the one owner of both"
      contains: "## Leaving a worktree"
    - path: ".claude/CLAUDE.md"
      provides: "The short git rules every session needs, and a pointer to the skill in plain words"
      contains: "**Worktree procedures.**"
    - path: "docs/adr/0004-gsd-configuration.md"
      provides: "The citation of the isolated executor dispatches, repointed to the skill"
      contains: "`orchestrate-gsd` skill (\"Executor worktrees\")"
  key_links:
    - from: ".claude/skills/orchestrate-gsd/SKILL.md"
      to: ".claude/CLAUDE.md"
      via: "the citation of Working Rules for the sandbox refusal in Leaving a worktree (a use, in the direction the skill already depends on)"
    - from: "docs/adr/0004-gsd-configuration.md"
      to: ".claude/skills/orchestrate-gsd/SKILL.md"
      via: "the code-span skill name with the section Executor worktrees (a link out of a record, which link-cycles does not read)"
    - from: ".claude/CLAUDE.md"
      to: ".claude/skills/orchestrate-gsd/SKILL.md"
      via: "the plain-words pointer of the Worktree procedures rule, with no code span and no path, so link-cycles sees no edge and no cycle can close"
---

<objective>
Move the Agent Git Workflow procedure out of the hand-written part of `.claude/CLAUDE.md` into the `orchestrate-gsd`
skill, as ADR-0048 decides (Where agent instructions live). The section is replaced by the short git rules every session
needs, placed in Working Rules, plus a pointer.

Purpose: ADR-0048 decides that a long procedure in `.claude/CLAUDE.md` is an agent procedure and belongs in a skill.
ADR-0032 keeps only short rules that nearly every session needs in the hand-written part. The executor dispatch, the
merge back and the cleanup after a merge are steps of the dispatch and ship flows that `orchestrate-gsd` already owns.
Its shipping sections already send the session to this section of `.claude/CLAUDE.md` for the cleanup.

Output: a shorter hand-written `.claude/CLAUDE.md`, two new sections in `.claude/skills/orchestrate-gsd/SKILL.md`, one
repointed citation in ADR-0004 and the SUMMARY.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.claude/CLAUDE.md
@.claude/skills/orchestrate-gsd/SKILL.md
@.claude/skills/reconcile-knowledge/SKILL.md
@.claude/skills/verify-touched-modules/SKILL.md
@docs/adr/0048-documentation-for-people-and-skills-for-agents.md
@docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md
@docs/adr/0028-generated-claude-md-sections.md
@docs/adr/0015-governance-hooks-for-worktrees-and-merges.md
@docs/adr/0004-gsd-configuration.md

Facts measured at planning time (HEAD c89330e9, the batch base):

- `.claude/CLAUDE.md` holds the hand-written section `## Agent Git Workflow` between Build Rules and Working Rules: an
  intro paragraph and seven bullets (Branch names, No force-push, Finish the job yourself, Plain git commands in a
  worktree, No `git stash`, GSD executors run isolated, Governed paths ask in the main checkout and at merge). No text
  between GSD markers mentions it.
- Live references to the section: the last bullet of "Shipping a phase" and step 6 of "Shipping a quick-task or docs
  branch" in `.claude/skills/orchestrate-gsd/SKILL.md`, and the bullet on `claude` in the runtime decision of
  `docs/adr/0004-gsd-configuration.md`. reconcile-knowledge, `AGENTS.md`, `docs/tooling.md`, `.github/CONTRIBUTING.md`
  and `.planning/codebase/` hold none. ADR-0048 names the section as the example of its decision, and
  `.planning/notes/`, `.planning/todos/`, `.planning/RETROSPECTIVE.md` and `.planning/STATE.md` mention it. All of these
  are records and stay as they are (ADR-0029, record class).
- No touched file is a governed path (`governance/governed-paths.txt`), so no ask hook fires. `.claude/` is outside
  Spotless and editorconfig-checker, so line width is held by the gates below (120 columns, the repository width).
- The bullets come from pull request #15 of 2026-11-22 (branches, force-push, finishing, plain git, executor isolation),
  pull request #21 of phase 2 (the governed-path bullet, ADR-0015) and pull request #178 of 2026-12-15 (no `git stash`).
- `link-cycles` passes at HEAD with 115 dependencies between 81 artifacts. `orchestrate-gsd` already links to
  `.claude/CLAUDE.md` (code-span path), so a code span of the skill name or a `.claude/skills/orchestrate-gsd` path in
  `.claude/CLAUDE.md` would close a cycle.

Decisions of this plan (Claude's discretion, reported in the SUMMARY):

- PD-1 Target: `orchestrate-gsd`, not a new skill. Its description already triggers on dispatching `gsd-executor`
  agents and on shipping a phase or a quick-task or docs branch, and the moved steps refine exactly those two flows. A
  new skill would be a second owner of the shipping path. The description stays unchanged, so the generated skills
  table of `.claude/CLAUDE.md` needs no regeneration (ADR-0028).
- PD-2 What stays: the rules a session must know before any skill loads. These are branches (with GH-06 and GH-07),
  no force-push, no `git stash`, git in a worktree (the first half of the old finishing bullet and the plain-commands
  bullet, merged), and governed paths (file tools, plus the declined-prompt rule). They go into Working Rules, because
  route b of the reconciliation (ADR-0032) sends a short rule there and limits it to two lines. The old intro sentence
  becomes part of the Branches rule. The bot prefixes `renovate/*` and `release-please--*` are dropped, because no
  session creates them and `scripts/governance/check-pr.sh` holds the full pattern. The hook description is dropped
  because ADR-0015 owns it and is cited.
- PD-3 Pointer: one Working Rule names "the Orchestrate GSD skill" (its title) in plain words. It uses none of the link
  forms of ADR-0029, as ADR-0048 prescribes for the line that a moved procedure leaves behind, because the skill cites
  `.claude/CLAUDE.md`. The item asks for a pointer. The no-routing-line remark of the Generated sections rule is about
  routing lines in the generated skills table. This pointer is a placement statement of ADR-0048 and no use-it-when
  line, so the two do not conflict. Report this choice to the author in the SUMMARY.
- PD-4 What moves: the executor isolation and merge back, the literal manifest and refs, and the governed diff read go
  to a new section Executor worktrees. The cleanup steps after the merge and the deleted-worktree case go to a new
  section Leaving a worktree. Each carries a Reason line, as every rule of the skill does.

Constraints:

- Never edit text between `<!-- GSD:` markers of `.claude/CLAUDE.md`. The deny hook and the `claude-md` lint step
  enforce ADR-0028. Use the Edit tool for every change.
- Records stay untouched: `docs/upstream/`, ADR-0048 and the planning history.
- Apply the ADR-0029 review questions to every touched artifact, and record the answers in the SUMMARY.
- Text in this plan written `Line N: <text>` means that the file line is exactly the text after `Line N: ` up to the end
  of the plan line, leading spaces included. A line written `Line N:` with nothing after it is an empty line.
- Commit subjects of this task contain `(261219-gto)`. The verify blocks take their base `B` as the newest commit whose
  message does not contain it, so they hold before and after each commit and after the batch merge.
</context>

<checkpoint_detectors>
Planner contributions of plan:pre, run at planning time:

- API coverage (`workflow.api_coverage_gate` true): `api-coverage.cjs --json` over this plan returned
  `detected: false` with no signal (exit 1, a real negative). The item integrates no external API, because it moves
  Markdown text between repository files, so no `COVERAGE.md` is written.
- Assumption delta: `workflow.assumption_delta` is unset, so the contribution is inactive. The scan
  `gsd-tools query assumption-delta scan 261219-gto --json` returned `{"skipped": true, "reason": "phase_unresolved"}`,
  because a quick item has no ROADMAP phase section. Read by hand, nothing goes from singular to plural, from required
  to optional or from derived to chosen: one procedure changes its owner. Decision: no-change.
- Schema push detection: `workflow.schema_push_detection` is unset, and no file of any ORM schema pattern is in scope.
  Detected: false, so no push task.
- Security (`security_asvs_level` 1, `security_block_on` high): the threat model below; no threat is high.
</checkpoint_detectors>

<assumption_delta_decision>
Primary noun: the owner of the agent git workflow procedure, which is now the `orchestrate-gsd` skill.
Decision: no-change. Rationale: no second case of anything is introduced; a procedure moves from one owner to another
and the short rules stay where every session reads them.
</assumption_delta_decision>

<!-- planner-discipline-allow: ## Agent Git Workflow -->
<!-- planner-discipline-allow: Agent Git Workflow -->

<tasks>

<task type="tracer">
  <name>Task 1: Move the git workflow into the orchestrate-gsd skill and keep the short git rules in Working Rules</name>
  <files>.claude/skills/orchestrate-gsd/SKILL.md, .claude/CLAUDE.md</files>
  <precondition>`grep -c -x -F '## Agent Git Workflow' .claude/CLAUDE.md` prints 1 and `grep -c -F 'Agent Git Workflow' .claude/skills/orchestrate-gsd/SKILL.md` prints 2; otherwise a sibling item already moved part of the text: stop and report.</precondition>
  <read_first>.claude/CLAUDE.md (only the hand-written part after `<!-- GSD:profile-end -->`), .claude/skills/orchestrate-gsd/SKILL.md (whole), .claude/skills/reconcile-knowledge/SKILL.md (step 5, route b), docs/adr/0048-documentation-for-people-and-skills-for-agents.md (Where agent instructions live; The order of the moves), docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md (What the link check reads; Confirmation), docs/adr/0015-governance-hooks-for-worktrees-and-merges.md (Consequences, the bullet on the merge prompt)</read_first>
  <action>
Prove the whole move on one path: the procedure lands in its skill, the session-wide rules shrink to short rules with a
pointer, and the `claude-md` and `link-cycles` steps still pass (ADR-0048, ADR-0032, ADR-0028, ADR-0029; PD-1 to PD-4).

1. Assert the precondition.
2. In `.claude/skills/orchestrate-gsd/SKILL.md`, with Edit (PD-1, PD-4):
   a. Insert these lines directly before the heading `## Checkpoint returns`, so the new section follows Executor
      dispatch context:
Line 1: ## Executor worktrees
Line 2:
Line 3: - Dispatch every `gsd-executor` with `isolation: "worktree"`, which the GSD agent isolation guard requires.
Line 4: - For a quick task, commit its PLAN first, and pass the plan commit and its parent as the allowed bases in the embedded
Line 5:   worktree branch check.
Line 6: - Merge the executor's branch back with `gsd-tools query worktree.cleanup-wave --manifest <file>`. Pass the manifest and
Line 7:   the refs as literal values, so the merge hook of ADR-0015 can resolve them.
Line 8: - When the merge brings governed files, read the governed diff of the branch (`git diff HEAD...<branch>`) before the
Line 9:   author confirms the merge prompt.
Line 10: - Reason: the agent git workflow of 2026-11-22 (pull request #15), and the governance hooks of ADR-0015 (phase 2, pull
Line 11:   request #21).
Line 12:
   b. In "Shipping a phase", replace the last bullet (two lines, the one that names step 9 of `reconcile-knowledge` and
      the cleanup in `.claude/CLAUDE.md`) by:
Line 1: - After the merge, follow step 9 of the `reconcile-knowledge` skill ("After the merge"), then "Leaving a worktree"
Line 2:   below.
   c. In "Shipping a quick-task or docs branch", replace step 6 by:
Line 1: 6. After the merge, leave the worktree as "Leaving a worktree" below says.
   d. Append at the end of the file, after the last bullet of the shipping section, one empty line and then:
Line 1: ## Leaving a worktree
Line 2:
Line 3: While the session sits in a worktree, git in the main checkout is refused (`.claude/CLAUDE.md`, "Working Rules"), so
Line 4: take these steps yourself once the pull request has merged.
Line 5:
Line 6: 1. Leave the worktree with `ExitWorktree` (`action: remove`). Pass `discard_changes: true` only when its branch is
Line 7:    already squash-merged.
Line 8: 2. In the main checkout, check `git status --short`.
Line 9: 3. Run `git pull --ff-only`.
Line 10: 4. Delete the local branch.
Line 11: 5. Run `git fetch --prune`.
Line 12: 6. When `mise.toml` or `mise.lock` changed, run `mise install`.
Line 13:
Line 14: When the human deleted the session's worktree, run `ExitWorktree` (`action: keep`) before `EnterWorktree` creates a new
Line 15: one.
Line 16:
Line 17: Reason: the agent git workflow of 2026-11-22 (pull request #15).
      The file ends with that line and one newline. Leave the front matter and every other line as they are.
3. In `.claude/CLAUDE.md`, with Edit, outside every GSD marker (PD-2, PD-3):
   a. Delete the whole hand-written section titled Agent Git Workflow: its heading, intro paragraph and seven bullets,
      together with the empty line before its heading. Build Rules then ends with one empty line followed by the heading
      `## Working Rules`.
   b. Insert these twelve lines directly after the two-line Shipping bullet of Working Rules (the one that ends
      `squash auto-merge.`) and before the No half measures bullet:
Line 1: - **Branches.** Every change reaches `main` through a pull request from a `gsd/phase-<N>-<slug>` branch (GH-06, GH-07),
Line 2:   or `governance-success` fails. Rename an `EnterWorktree` branch (`worktree-<name>`) before the first push.
Line 3: - **No force-push.** Never rewrite a pushed branch. After a rebase, push the result under a new branch name and delete
Line 4:   the old remote branch.
Line 5: - **No `git stash`.** Every worktree of the clone shares one stash stack, so a pop can take another session's changes.
Line 6:   Set work aside with a temporary commit on the own branch instead.
Line 7: - **Git in a worktree.** Run each git command on its own, and never hand the human a terminal step: the sandbox
Line 8:   refuses git mixed with loops, `&&` chains, redirects or `cd`, and git aimed at the main checkout, `!` commands too.
Line 9: - **Governed paths.** Edit a path that `governance/governed-paths.txt` lists with the file tools, never with a shell
Line 10:   write, so the hooks of ADR-0015 can ask. When the author declines a prompt, stop and report, never work around it.
Line 11: - **Worktree procedures.** The dispatch of isolated executors, their merge back and leaving a worktree after a merge
Line 12:   are steps of the Orchestrate GSD skill.
   c. Change no other line of the file. Do not write the skill's name in a code span or as a `.claude/skills/` path
      anywhere in the hand-written part, because the skill links to `.claude/CLAUDE.md` and that would close a
      cycle (ADR-0029, ADR-0048).
4. Run the verify block. Then commit the two files with the subject
   `docs(261219-gto): move the agent git workflow into the orchestrate-gsd skill`. Fix a failed gate at its cause in a
   new commit, and amend nothing.
  </action>
  <verify>
    <automated>B=$(git log --format=%H --invert-grep --fixed-strings --grep='(261219-gto)' -n 1) && test -n "$B" || B=MISSING-BASE; C=.claude/CLAUDE.md; S=.claude/skills/orchestrate-gsd/SKILL.md
OC=$(git show "$B:$C") || OC='READ OF THE BASE FAILED'; OS=$(git show "$B:$S") || OS='READ OF THE BASE FAILED'
wr() { awk '/^## Working Rules$/{f=1;next} /^## /{f=0} f'; }; hw() { awk '/<!-- GSD:profile-end -->/{f=1;next} f'; }
dropnew() { awk '/^- \*\*/{s=($0 ~ /^- \*\*(Branches|No force-push|No `git stash`|Git in a worktree|Governed paths|Worktree procedures)\.\*\*/)} !s'; }
newlen() { awk '/^- \*\*/{n=0; s=($0 ~ /^- \*\*(Branches|No force-push|No `git stash`|Git in a worktree|Governed paths|Worktree procedures)\.\*\*/)} s && /^  /{n++; if (n>1) bad++} s && length($0)>120 {bad++} END{print bad+0}'; }
rest() { awk '/^## (Agent Git Workflow|Working Rules)$/{s=1;next} /^## /{s=0} !s'; }
grep -c -x -F '## Agent Git Workflow' "$C" # [HEAD=1 EXPECT==0]
wr < "$C" | grep -c -E '^- \*\*(Branches|No force-push|No `git stash`|Git in a worktree|Governed paths|Worktree procedures)\.\*\*' # [HEAD=0 EXPECT==6]
wr < "$C" | newlen # [HEAD=0 EXPECT==0 GUARD MUTATION: a new rule of three lines or a line over 120 columns]
grep -c -E 'ExitWorktree|pull --ff-only|fetch --prune|cleanup-wave|isolation: "worktree"|allowed bases|HEAD\.\.\.<branch>' "$C" # [HEAD=8 EXPECT==0]
hw < "$C" | grep -c -F 'Orchestrate GSD skill' # [HEAD=0 EXPECT==1]
diff <(printf '%s\n' "$OC" | rest) <(rest < "$C") | wc -l | tr -d ' ' # [HEAD=0 EXPECT==0 GUARD MUTATION: change a line outside Working Rules, generated sections included]
diff <(printf '%s\n' "$OC" | wr | dropnew) <(wr < "$C" | dropnew) | wc -l | tr -d ' ' # [HEAD=0 EXPECT==0 GUARD MUTATION: change an existing Working Rule]
for p in 'ExitWorktree' 'git pull --ff-only' 'git fetch --prune' 'worktree.cleanup-wave --manifest' 'isolation: "worktree"' 'allowed bases' 'git diff HEAD...<branch>' 'action: keep' 'discard_changes: true' 'mise install'; do grep -q -F -- "$p" "$S" || echo "missing $p"; done | wc -l | tr -d ' ' # [HEAD=10 EXPECT==0]
grep -c -x -E '## (Executor worktrees|Leaving a worktree)' "$S" # [HEAD=0 EXPECT==2]
grep -c -F 'Agent Git Workflow' "$S" # [HEAD=2 EXPECT==0]
tr '\n' ' ' < "$S" | tr -s ' ' | grep -o -F '"Leaving a worktree" below' | wc -l | tr -d ' ' # [HEAD=0 EXPECT==2]
diff <(printf '%s\n' "$OS" | sed -n 1,4p) <(sed -n 1,4p "$S") | wc -l | tr -d ' ' # [HEAD=0 EXPECT==0 GUARD MUTATION: change the front matter]
awk '/^## (Executor worktrees|Leaving a worktree)$/{f=1} /^## /&&!/^## (Executor worktrees|Leaving a worktree)$/{f=0} f && length($0)>120' "$S" | wc -l | tr -d ' ' # [HEAD=0 EXPECT==0 GUARD MUTATION: a new line over 120 columns]
mise x -- scripts/lint.sh claude-md link-cycles typos latin-script # [EXPECT 4 of 4 steps passed]</automated>
  </verify>
  <done>
The skill holds Executor worktrees and Leaving a worktree, with reasons, and its two shipping sections point to Leaving
a worktree. `.claude/CLAUDE.md` has no git workflow section. Its Working Rules carry the six new two-line rules after
Shipping, the pointer names the skill in plain words, and every other line of the file is unchanged. The `claude-md`,
`link-cycles`, `typos` and `latin-script` steps pass, and one `docs(261219-gto):` commit holds both files.
  </done>
</task>

<task type="auto">
  <name>Task 2: Repoint ADR-0004, sweep the remaining references and run the full verification</name>
  <files>docs/adr/0004-gsd-configuration.md, .planning/quick/261219-gto-move-the-agent-git-workflow-procedure-out-of-the-hand-writte/261219-gto-SUMMARY.md</files>
  <precondition>Task 1 is committed: `grep -c -x -F '## Leaving a worktree' .claude/skills/orchestrate-gsd/SKILL.md` prints 1.</precondition>
  <read_first>docs/adr/0004-gsd-configuration.md (the decision on `resolve_model_ids` and `runtime`, the bullet that starts with `claude` is the runtime), .claude/skills/verify-touched-modules/SKILL.md (whole), docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md (Confirmation, the three questions)</read_first>
  <action>
1. In `docs/adr/0004-gsd-configuration.md`, with Edit, find the three lines of the `claude` runtime bullet. They end
   with "which the isolated executor dispatches of", then the code-span path of `.claude/CLAUDE.md` with the quoted
   section name, then "rely on. The project key comes before the per-install marker wherever GSD resolves the
   runtime." Replace them by these three lines:
Line 1:   descriptor declares `dispatch.isolation: harness-worktree`, which the isolated executor dispatches of the
Line 2:   `orchestrate-gsd` skill ("Executor worktrees") rely on. The project key comes before the per-install marker wherever
Line 3:   GSD resolves the runtime.
   This is a citation-only edit. The ADR keeps its `date` and its More Information, as quick task 261216-gi1 did for
   repointed citations. A sibling item of this batch may have reworded the paragraph first. In that case, repoint the
   one citation of the removed section wherever it now stands, in the same words. When ADR-0004 no longer cites the
   section at all, change nothing and say so in the SUMMARY.
2. Sweep the repository for the moved text:
   `git grep -n -F 'Agent Git Workflow'` and
   `git grep -n -E 'Finish the job yourself|GSD executors run isolated|Governed paths ask in|Plain git commands in a worktree'`.
   The expected hits are records only: ADR-0048 (its decision names the section as an example) and the planning
   history under `.planning/` (notes, todos, quick, phases, debug, `RETROSPECTIVE.md`, `STATE.md`). Leave them
   untouched. Any other live artifact that still points to the section is outside this plan's `files_modified`: stop
   and report it with its path and line, and change nothing.
3. Apply the three review questions of ADR-0029 to `.claude/CLAUDE.md` (hand-written part), the skill and ADR-0004.
   Check placement against ADR-0048: every moved step is an agent procedure, and every kept rule is one a session needs
   before a skill loads.
4. Run the full verification as the `verify-touched-modules` skill asks. No Kotlin or Gradle file changed, so Qodana
   does not run. Commit ADR-0004 with the subject
   `docs(261219-gto): cite the orchestrate-gsd skill for the isolated executor dispatches in ADR-0004`.
5. Write the SUMMARY with these sections, then commit it with a `docs(261219-gto):` subject:
   - `## Decisions for the author`: PD-1 to PD-4 with their outcome. Name PD-3 openly: the pointer names the skill in
     plain words, by ADR-0048's form, and is not a link.
   - `## Where each rule went`: one row per old bullet and for the intro sentence, giving the old label, the new place
     (a Working Rule or a skill section) and what was dropped with its owner.
   - `## ADR-0029 review`: the three answers per touched artifact.
   - `## Reference sweep`: the hits of step 2, each with its record class.
   - `## Verification`: each command with its result and the commit it ran on.
  </action>
  <verify>
    <automated>B=$(git log --format=%H --invert-grep --fixed-strings --grep='(261219-gto)' -n 1) && test -n "$B" || B=MISSING-BASE; A=docs/adr/0004-gsd-configuration.md
OA=$(git show "$B:$A") || OA=''
grep -c -F 'Agent Git Workflow' "$A" # [HEAD=1 EXPECT==0]
grep -c -F '`orchestrate-gsd` skill ("Executor worktrees") rely on.' "$A" # [HEAD=0 EXPECT==1]
echo $(( $(printf '%s\n' "$OA" | wc -l) - $(wc -l < "$A") )) # [HEAD=0 EXPECT==0 GUARD MUTATION: add or drop a line of ADR-0004]
G=$(git grep -l -F 'Agent Git Workflow' -- . ':!.planning/quick' ':!.planning/quick-batches' ':!.planning/phases' ':!.planning/todos' ':!.planning/notes' ':!.planning/debug' ':!.planning/RETROSPECTIVE.md' ':!.planning/STATE.md' ':!docs/adr/0048-documentation-for-people-and-skills-for-agents.md'); rc=$?; test "$rc" -le 1 || G='GIT GREP FAILED'; printf '%s\n' "$G" | sed '/^$/d' | wc -l | tr -d ' ' # [HEAD=3 EXPECT==0]
mise x -- ./gradlew checkAdrs spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain # [EXPECT BUILD SUCCESSFUL]
mise x -- scripts/lint.sh # [EXPECT lint: all selected steps passed]</automated>
  </verify>
  <done>
ADR-0004 cites the Executor worktrees section of the skill, with no other change. No live artifact names the removed
section, and the records are untouched. `checkAdrs`, `spotlessCheck`, both architecture suites and the full
`scripts/lint.sh` pass on the final commit. The SUMMARY records the decisions, where each rule went, the ADR-0029 review,
the sweep and the verification.
  </done>
</task>

</tasks>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| repository instructions to every Claude session | `.claude/CLAUDE.md` is loaded by every session, and the skill by its description. Both steer what an agent does with git, worktrees and governed paths |
| agent worktree to the main checkout | the executor's branch reaches the main checkout through `worktree.cleanup-wave`, which the merge hook of ADR-0015 gates |
| link graph of ADR-0029 | a link written back from `.claude/CLAUDE.md` to the skill would close a cycle that fails the Lint job |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-261219-gto-01 | Elevation of privilege | governed-path and force-push rules in `.claude/CLAUDE.md` | medium | mitigate | The rules that guard governance and history (file tools for governed paths, a report on a declined prompt, no force-push, no `git stash`) stay in Working Rules, where every session reads them. Task 1 gates count all six new rules and prove that every older rule and every other line is unchanged |
| T-261219-gto-02 | Tampering | merge back of an executor's governed changes | medium | mitigate | The literal manifest and refs and the governed diff read before the author confirms move intact into Executor worktrees, with ADR-0015 cited; the hooks themselves are unchanged and still ask whatever the text says; the skill loads on dispatching `gsd-executor` agents and the Working Rule pointer names it |
| T-261219-gto-03 | Repudiation | post-merge cleanup skipped, leaving a stale worktree or branch | low | mitigate | Both shipping sections of the skill point to Leaving a worktree, and the Working Rule pointer names the cleanup; the Task 1 gates prove the six steps and the deleted-worktree case are in the skill |
| T-261219-gto-04 | Tampering | generated sections of `.claude/CLAUDE.md` | low | mitigate | The edits stay outside the GSD markers (deny hook of ADR-0028). A guard proves that every line outside Working Rules is unchanged, and the `claude-md` step compares each section with `generate-claude-md` |
| T-261219-gto-05 | Denial of service | Lint job through a link cycle | low | mitigate | The pointer uses no link form (PD-3), and `link-cycles` runs in Task 1 and in the full lint |
| T-261219-gto-SC | Tampering | npm/pip/cargo installs | low | accept | No package-manager install is planned; every tool runs from the existing `mise.lock` pins |
</threat_model>

<verification>
- Owners: the agent git workflow procedure lives only in `.claude/skills/orchestrate-gsd/SKILL.md` (Executor
  worktrees, Leaving a worktree). The hand-written `.claude/CLAUDE.md` keeps six short rules in Working Rules and names
  the skill in plain words. ADR-0004 cites the skill section.
- Unchanged: the generated sections and every other hand-written line of `.claude/CLAUDE.md`, the front matter of the
  skill, and every record.
- Gates on the final commit: `checkAdrs`, `spotlessCheck`, `:architecture-rules:architectureTest`,
  `:code-rules:architectureTest` and the full `mise x -- scripts/lint.sh` (with `claude-md` and `link-cycles`). No
  Kotlin or Gradle file changed, so Qodana does not run.
</verification>

<success_criteria>
- The Agent Git Workflow procedure has one owner, the `orchestrate-gsd` skill (ADR-0048, ADR-0029 rule 2).
- The hand-written part of `.claude/CLAUDE.md` holds only short git rules of at most two lines each and a plain-words
  pointer (ADR-0032 frequency rule).
- No live reference to the removed section remains, and no link cycle is created.
- Every gate above passes on the final commit, and the SUMMARY is committed with the decisions, the rule map, the
  ADR-0029 review, the sweep and the verification.
</success_criteria>

<output>
Create `.planning/quick/261219-gto-move-the-agent-git-workflow-procedure-out-of-the-hand-writte/261219-gto-SUMMARY.md`
with the sections named in Task 2, step 5, and commit it.
</output>
