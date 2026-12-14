---
phase: quick-261214-nzt
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - .claude/skills/orchestrate-gsd/SKILL.md
autonomous: true
requirements: [GH-07]

must_haves:
  truths:
    - "The section `## Shipping a quick-task or docs branch` of the orchestrate-gsd skill holds a rule for a pull request whose `governance-success` failed before the author added the `governance-approved` label: before waiting on auto-merge, `gh pr checks <N> --required` must show `governance-success` passing; otherwise the newest governance run created after the label is rerun with `gh run rerun <id>` (never a run created before the label), and the author is asked when no run started after the label. The rule names the real mechanism: `.github/workflows/governance.yml` runs on the `labeled` type, `scripts/governance/check-pr.sh` reads the labels from the event payload (`github.event.pull_request.labels`), a rerun replays the payload of its original event, and `cancel-in-progress` cancels an older run of the same pull request. Reason: pull request #168 on 2026-12-14"
    - "The same section holds a rule for pushing to a pull request whose auto-merge is enabled: run `gh pr merge <N> --disable-auto` first, confirm with `gh pr view <N> --json state,autoMergeRequest` that the state is `OPEN` with no auto-merge request, push, then enable auto-merge again with step 4; when the state is `MERGED`, the commits ship in a new pull request from a new `gsd/phase-<N>-<slug>` branch. The rule names why: auto-merge merges as soon as the required checks pass, GitHub then deletes the head branch (`delete_branch_on_merge`), and a later push still succeeds and recreates the branch with no pull request. Reason: pull request #168 merged before two pushes on 2026-12-14 and needed pull request #169"
    - "Step 4 of the section (`gh pr merge --squash --auto`) points to the two rules with the sentence `The rules at the end of this section hold until it merges.`; the section keeps its six numbered steps and its closing paragraph on the author's merge approval"
    - "Nothing outside that section changes: the front matter (and so the `description` that feeds the generated `.claude/CLAUDE.md`, ADR-0028) and every earlier section keep their planning-time SHA-256, and no other file is edited; `.planning/STATE.md` is left to the batch coordinator"
    - "`mise x -- ./gradlew spotlessCheck --console=plain` passes and `mise x -- scripts/lint.sh` passes every step on the committed tree, with no step skipped or partial"
  artifacts:
    - path: ".claude/skills/orchestrate-gsd/SKILL.md"
      provides: "The governance rerun rule and the auto-merge push rule of the quick-task and docs shipping procedure"
      contains: "--disable-auto"
  key_links:
    - from: ".claude/skills/orchestrate-gsd/SKILL.md"
      to: ".github/workflows/governance.yml"
      via: "the governance rerun rule names the `labeled` pull request type and the `cancel-in-progress` concurrency of the workflow"
      pattern: "cancel-in-progress"
    - from: ".claude/skills/orchestrate-gsd/SKILL.md"
      to: "scripts/governance/check-pr.sh"
      via: "the rule says the check reads the labels from the event payload, which a rerun replays unchanged"
      pattern: "github.event.pull_request.labels"
---

<objective>
Record two shipping lessons of 2026-12-14 in `.claude/skills/orchestrate-gsd/SKILL.md`, section "Shipping a quick-task
or docs branch", each as a rule with its mechanism and its reason in the skill's style:

1. Governance rerun: when the author adds the `governance-approved` label after `governance-success` already failed,
   confirm that a governance run started after the label passed, and rerun that run (not the failed one) before waiting
   on auto-merge.
2. Auto-merge and late pushes: a push to a pull request branch whose auto-merge is enabled can arrive after the squash
   merge, so disable auto-merge before pushing further commits to it.

Purpose: pull request #168 merged on 2026-12-14 before two further pushes to its branch, which needed pull request #169;
on the same pull request `governance-success` failed on its opening run and turned green only through the run of the
`labeled` event. The orchestrating session needs both rules at the moment it waits on auto-merge.

Output: the amended skill section, committed. The `Last activity` line of `.planning/STATE.md` (UP-0035 published as
detekt issue #9992 and pull request #9993 on 2026-12-14) is corrected by the batch coordinator, not by this plan
(single-writer rule of the quick batch).
</objective>

<execution_context>
@.claude/gsd-core/workflows/execute-plan.md
@.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.claude/CLAUDE.md
@.claude/skills/orchestrate-gsd/SKILL.md
@.claude/skills/verify-touched-modules/SKILL.md
@.github/workflows/governance.yml

Read only these ranges:

- `scripts/governance/check-pr.sh` lines 75-90 (`validate_inputs` and `has_label`, which read `PR_LABELS_JSON`).
- `.claude/skills/writing-for-readers/SKILL.md` section "The pattern": each rule opens with the situation the reader is
  in, then what to do, then why.

Planning evidence (observed on 2026-12-14 with GET requests only; the executor does not need to repeat them, except the
precondition of Task 2):

- `.github/workflows/governance.yml`: `on.pull_request.types` is `[opened, synchronize, reopened, labeled, unlabeled,
  edited]`; `concurrency.group` is `governance-${{ github.event.pull_request.number }}` with `cancel-in-progress: true`;
  the step "Check governance policy" passes `PR_LABELS_JSON: ${{ toJSON(github.event.pull_request.labels.*.name) }}` to
  `scripts/governance/check-pr.sh`; job `governance-success` needs `governance` and succeeds only when every needed job
  succeeded.
- GitHub persists the original event payload and replays it on a rerun ("deterministic re-runs", GitHub changelog of
  2019-09-30), so a rerun of a run created before the label still sees the old label list and fails again.
- Pull request #168 (`gsd/phase-4-up0035-detekt-language-version`): opened 08:32:26 UTC; governance run 49245099144
  (opening event) failed at 08:32:52; auto-merge enabled 08:32:35; label `governance-approved` added 08:35:29;
  governance run 49245583210 created 08:35:32 succeeded at 08:35:45; merged 08:42:38; head branch deleted 08:42:40.
  `gh pr checks 168 --required` now shows `governance-success` pass from run 49245583210, so the newest run on the head
  commit is the one the ruleset reads.
- Repository settings: `delete_branch_on_merge` true, `allow_auto_merge` true, `allow_squash_merge` true. The branch
  `gsd/phase-4-up0035-detekt-language-version` exists on the remote again, recreated by the pushes after the merge.
- Pull request #169 (`gsd/phase-4-up0035-pr-text`, merged 10:01:17) "Carries the two text commits that were pushed to
  the UP-0035 branch after its pull request had already merged".
- `gh` 2.x offers `gh pr merge <N> --disable-auto`, `gh run rerun <id>`, `gh pr checks <N> --required` and
  `gh run list --workflow <file> --branch <branch> --json databaseId,createdAt,status,conclusion`.
- `.claude/skills/**` is not a governed path (`governance/governed-paths.txt`), so the pull request needs no label.
  Edit the file with the file tools anyway.
- Planning-time SHA-256 values of `.claude/skills/orchestrate-gsd/SKILL.md` at the batch base `c78062c3`: lines 1-4
  (front matter) `593730723f4fa124e6aa2663402309d871e60831ac41c2d7c040c90be4177722`; everything before the line
  `## Shipping a quick-task or docs branch` `7400426d892525754bbc9912c00195c109705c0cb94272296e0b37a97304c1c5`. No
  sibling item of the batch touches this file.
</context>

<tasks>

<task type="tracer">
  <name>Task 1: Governance rerun rule end to end: rule text, step-4 pointer, format check, commit</name>
  <files>.claude/skills/orchestrate-gsd/SKILL.md</files>
  <read_first>.claude/skills/orchestrate-gsd/SKILL.md, .github/workflows/governance.yml, scripts/governance/check-pr.sh lines 75-90</read_first>
  <action>
Edit only the section `## Shipping a quick-task or docs branch`, the last section of the file.

Step 4. Append to step 4 (`Run gh pr merge --squash --auto.`) the sentence `The rules at the end of this section hold
until it merges.` Keep the six numbered steps and their numbers.

After the closing paragraph of the section (the one on the author's merge approval and "Merge without waiting"), add a
lead line such as "Until the pull request merges, two rules hold." and then the first rule as one top-level bullet whose
details are nested bullets (the style of "Executor dispatch context"), wrapped at 120 columns like the rest of the file.
In the order of the writing-for-readers pattern:

- The situation: `governance-success` failed because the pull request lacked the `governance-approved` label, and the
  author adds the label afterwards.
- What to do, before waiting on auto-merge: run `gh pr checks <N> --required`, which must show `governance-success`
  passing. When it does not, take the newest governance run created after the label (`gh run list --workflow
  governance.yml --branch <head branch> --json databaseId,createdAt,status,conclusion`; the label time is the `labeled`
  event of `gh api 'repos/{owner}/{repo}/issues/<N>/timeline'`) and rerun it with `gh run rerun <id>` when it failed or
  was cancelled. When no run started after the label, ask the author. Never rerun a run created before the label, and
  never add the label yourself, because the label is the author's approval.
- Why: the label starts a new run of `.github/workflows/governance.yml`, whose `pull_request` types include `labeled`.
  `scripts/governance/check-pr.sh` reads the labels from the event payload (`github.event.pull_request.labels`, passed as
  `PR_LABELS_JSON`), and a rerun replays the payload of its original event, so a rerun of the failed run fails again.
  A later event of the same pull request cancels a governance run still in progress (`cancel-in-progress`), so the run
  that counts is the newest one created after the label.
- `Reason:` pull request #168 on 2026-12-14: the run of its opening failed without the label, the author added the
  label three minutes later, and the run of the `labeled` event turned `governance-success` green.

Use the literals exactly as written above (`labeled` in backticks, `github.event.pull_request.labels`,
`cancel-in-progress`, `gh run rerun`, `gh pr checks`, `--required`, `.github/workflows/governance.yml`,
`scripts/governance/check-pr.sh`, `pull request #168`, `2026-12-14`), because the gate reads them. Keep `owner/repo#N`
references out of the skill text, as the section's step 2 asks for pull request bodies. Do not edit the front matter:
its `description` feeds the generated `.claude/CLAUDE.md` (ADR-0028). Do not edit `.planning/STATE.md`; the batch
coordinator writes it.

Run `mise x -- ./gradlew spotlessCheck --console=plain` (fix with `spotlessApply` if it fails) and commit as one docs
commit, for example `docs(quick-261214-nzt): record the governance rerun rule in orchestrate-gsd`, ending with the
attribution line of the session.
  </action>
  <verify>
    <automated>F=.claude/skills/orchestrate-gsd/SKILL.md; S="$(awk '/^## Shipping a quick-task or docs branch$/{p=1;next} p&&/^## /{exit} p' "$F" | tr '\n' ' ' | tr -s ' ')"; miss=0; for k in '`labeled`' 'github.event.pull_request.labels' 'cancel-in-progress' 'gh run rerun' 'gh pr checks' '--required' '.github/workflows/governance.yml' 'scripts/governance/check-pr.sh' 'pull request #168' '2026-12-14' 'The rules at the end of this section hold until it merges.'; do printf '%s' "$S" | grep -Fq -- "$k" || { miss=$((miss+1)); echo "lacks: $k"; }; done; echo "$miss"; test "$miss" -eq 0   # governance rerun rule in the shipping section; prints the miss count [HEAD=11 EXPECT==0]</automated>
    <automated>F=.claude/skills/orchestrate-gsd/SKILL.md; test "$(sed -n 1,4p "$F" | shasum -a 256 | cut -c1-64)" = 593730723f4fa124e6aa2663402309d871e60831ac41c2d7c040c90be4177722 && test "$(sed '/^## Shipping a quick-task or docs branch$/,$d' "$F" | shasum -a 256 | cut -c1-64)" = 7400426d892525754bbc9912c00195c109705c0cb94272296e0b37a97304c1c5 && test "$(awk '/^## Shipping a quick-task or docs branch$/{p=1;next} p&&/^## /{exit} p' "$F" | grep -oE '^[0-9]+\. ' | tr -d ' \n')" = '1.2.3.4.5.6.'   # exit status; front matter, earlier sections and the six steps unchanged [HEAD=0 EXPECT==0 GUARD MUTATION: an edit of the description or of an earlier section, or a renumbered step list, makes it exit 1]</automated>
    <automated>mise x -- ./gradlew spotlessCheck --console=plain</automated>
  </verify>
  <done>The shipping section holds the governance rerun rule with its situation, commands, mechanism and reason, and step 4 points to it; the gate prints 0, the guard exits 0, `spotlessCheck` passes; the change is committed.</done>
</task>

<task type="auto">
  <name>Task 2: Auto-merge push rule, then every check on the committed tree</name>
  <files>.claude/skills/orchestrate-gsd/SKILL.md</files>
  <read_first>.claude/skills/orchestrate-gsd/SKILL.md (the section as Task 1 left it), .claude/CLAUDE.md section "Agent Git Workflow"</read_first>
  <precondition>`gh api 'repos/{owner}/{repo}' --jq .delete_branch_on_merge` (GET) prints `true`; otherwise stop and report, because the rule's mechanism names the branch deletion.</precondition>
  <action>
In the section `## Shipping a quick-task or docs branch`, after the governance rule of Task 1, add the second rule as
one top-level bullet with nested bullets, in the same order and style:

- The situation: a further commit is to be pushed to a pull request whose auto-merge is enabled (step 4).
- What to do: run `gh pr merge <N> --disable-auto` first, then `gh pr view <N> --json state,autoMergeRequest`, which
  must show the state `OPEN` and no auto-merge request (`autoMergeRequest` null). Push, then enable auto-merge again with
  step 4 once the branch holds everything that should merge; a fix after the verification also follows "Verification
  before the merge". When the state is `MERGED`, the commits go to `main` in a new pull request from a new
  `gsd/phase-<N>-<slug>` branch, as pull request #169 did.
- Why: with auto-merge on, GitHub squash-merges as soon as `ci-success` and `governance-success` pass and then deletes
  the head branch (`delete_branch_on_merge`). A push after that still succeeds: it recreates the branch with no pull
  request, and its commits never reach `main`.
- `Reason:` pull request #168 merged on 2026-12-14 before two further pushes to its branch, whose commits reached `main`
  only through pull request #169.

Use the literals `--disable-auto`, `autoMergeRequest`, `delete_branch_on_merge`, `MERGED` and `pull request #169`
exactly, because the gate reads them. Keep every line of the section within 120 columns. Do not touch the front matter,
the earlier sections or `.planning/STATE.md`.

Run `mise x -- ./gradlew spotlessCheck --console=plain` and commit as one docs commit, for example
`docs(quick-261214-nzt): record the auto-merge push rule in orchestrate-gsd`. Then, on the committed tree with no tracked file changed,
run every remaining command of this verify block, each git command on its own (sandbox rule of `.claude/CLAUDE.md`).
No Kotlin or Gradle file changes, so Qodana does not run (verify-touched-modules section 3).
  </action>
  <verify>
    <automated>F=.claude/skills/orchestrate-gsd/SKILL.md; S="$(awk '/^## Shipping a quick-task or docs branch$/{p=1;next} p&&/^## /{exit} p' "$F" | tr '\n' ' ' | tr -s ' ')"; miss=0; for k in '--disable-auto' 'autoMergeRequest' 'delete_branch_on_merge' 'MERGED' 'pull request #169'; do printf '%s' "$S" | grep -Fq -- "$k" || { miss=$((miss+1)); echo "lacks: $k"; }; done; test "$(awk '/^## Shipping a quick-task or docs branch$/{p=1;next} p&&/^## /{exit} p' "$F" | grep -o 'Reason:' | wc -l | tr -d ' ')" = 2 || { miss=$((miss+1)); echo "Reason count"; }; echo "$miss"; test "$miss" -eq 0   # auto-merge push rule and one reason per rule; prints the miss count [HEAD=6 EXPECT==0]</automated>
    <automated>F=.claude/skills/orchestrate-gsd/SKILL.md; test "$(awk '/^## Shipping a quick-task or docs branch$/{p=1} p && length > 120' "$F" | wc -l | tr -d ' ')" -eq 0 && test "$(grep -Ec '/Users/|/var/folders/|/private/tmp|claude-501|afanasyev|scratchpad|\.cache/gsd' "$F")" -eq 0 && test "$(sed -n 1,4p "$F" | shasum -a 256 | cut -c1-64)" = 593730723f4fa124e6aa2663402309d871e60831ac41c2d7c040c90be4177722 && test "$(sed '/^## Shipping a quick-task or docs branch$/,$d' "$F" | shasum -a 256 | cut -c1-64)" = 7400426d892525754bbc9912c00195c109705c0cb94272296e0b37a97304c1c5   # exit status; no long line, no local path or user name, front matter and earlier sections unchanged [HEAD=0 EXPECT==0 GUARD MUTATION: a line over 120 columns, a home or scratch path, or an edit outside the section makes it exit 1]</automated>
    <automated>mise x -- ./gradlew spotlessCheck --console=plain</automated>
    <automated>mise x -- scripts/lint.sh   # after the commit, with no tracked file changed (the eol step needs it); exit status; the summary shows every step of `scripts/lint.sh --list` (13 at planning) passed with none skipped or partial, the claude-md step included [HEAD=0 EXPECT==0 GUARD MUTATION: a typos, editorconfig, latin-script or claude-md finding makes it exit 1]</automated>
    <automated>git diff --quiet BASE_SHA HEAD -- . ':(exclude).claude/skills/orchestrate-gsd/SKILL.md' ':(exclude).planning/quick/261214-nzt-record-in-claude-skills-orchestrate-gsd-skill-md-section-shi'   # alone (sandbox rule), after the last commit; replace BASE_SHA with the base SHA from this executor's worktree branch check (the commit that holds the batch's committed plans); exit status, 0 when no path outside the skill file and this task's planning directory changed between the base and HEAD [HEAD=0 EXPECT==0 GUARD MUTATION: a committed change of `.planning/STATE.md` or any other file makes it exit 1; checked at planning against an older base, exit 1]</automated>
    <automated>git status --porcelain --untracked-files=all -- .claude/skills/orchestrate-gsd/SKILL.md .planning/quick/261214-nzt-record-in-claude-skills-orchestrate-gsd-skill-md-section-shi   # alone, after the last commit, in this executor's worktree; scoped to this item's paths, so sibling items and coordinator files do not count; the number of lines printed [HEAD=0 EXPECT==0 GUARD MUTATION: an uncommitted edit of the skill or a stray file in this task's directory prints a line]</automated>
  </verify>
  <done>The shipping section holds both rules, each with its situation, commands, mechanism and one `Reason:` line; the gate prints 0; the guards exit 0; `spotlessCheck` and `scripts/lint.sh` pass on the committed tree; the scope guard exits 0 (nothing changed outside the skill and this task's planning directory); the scoped status prints nothing.</done>
</task>

</tasks>

<detector_outcomes>
- API coverage gate (`workflow.api_coverage_gate`): `.claude/gsd-core/bin/lib/api-coverage.cjs --json` over this PLAN
  body returned `{"detected": false, "signals": []}` (exit 1, a real negative); no COVERAGE.md is needed. The task
  integrates no external API: it documents `gh` commands of the shipping procedure in a skill.
- Assumption-delta gate: `gsd-tools query assumption-delta scan 261214-nzt --json` returned
  `{"skipped": true, "reason": "phase_unresolved"}` (a quick task has no roadmap phase); not a verdict, no checkpoint.
- Schema push gate: no ORM schema path is in scope; no `[BLOCKING]` schema push task.
</detector_outcomes>

<threat_model>
ASVS level 1; findings of severity high block (workflow.security_asvs_level=1, workflow.security_block_on=high).

## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| Repository rules to the orchestrating session | The skill steers what the session does with pull requests, runs and labels; a rule that is too broad could let it act on the author's approval |
| Session to GitHub | The rules name `gh` commands that change state (rerun, auto-merge off and on, push); the label stays the author's act |
| Committed documents to the public repository | The skill is public; local paths and user names must stay out |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-nzt-01 | Elevation of privilege | Governance rerun rule | medium | mitigate | The rule only inspects and reruns governance runs; it states that the session never adds the `governance-approved` label, which stays the author's approval, asks the author when no run started after the label, and leaves the "never bypass the `main` ruleset" sentence of the section unchanged (Task 1 action and guard) |
| T-nzt-02 | Tampering | Commits pushed after an auto-merge | low | mitigate | The rule disables auto-merge and confirms `OPEN` with no auto-merge request before a push, and routes commits that missed the merge to a new pull request instead of a force-push (Agent Git Workflow) (Task 2 gate) |
| T-nzt-03 | Tampering | Generated `.claude/CLAUDE.md` drifting from the skill description | low | mitigate | The front matter keeps its planning-time SHA-256 (Tasks 1 and 2 guards) and the claude-md step of `scripts/lint.sh` passes on the committed tree |
| T-nzt-04 | Information disclosure | Local paths or user names in the committed skill | low | mitigate | The Task 2 guard greps the file for home, temporary and scratch paths and the user name |
| T-nzt-05 | Repudiation | Wrong facts in the reasons | low | mitigate | Every time, run id and setting comes from the GET observations in Planning evidence; the reasons state only what those show |
| T-nzt-SC | Tampering | npm/pip/cargo installs | high | mitigate | No package-manager install and no new tool: the task uses the mise-pinned tools the repository already installs |
</threat_model>

<verification>
- Tasks 1 and 2 verify blocks pass in order; each gate prints 0 against its recorded HEAD value (11 and 6).
- On the committed tree: `mise x -- ./gradlew spotlessCheck --console=plain` passes and `mise x -- scripts/lint.sh`
  passes every step with none skipped or partial. No Kotlin or Gradle file changes, so neither a module `check`, the
  architecture suites nor Qodana apply (verify-touched-modules sections 2 and 3).
- Source audit: GOAL (item description) the governance rerun rule Task 1, the auto-merge push rule with PR #168 and
  PR #169 Task 2, both in section "Shipping a quick-task or docs branch"; the STATE.md `Last activity` correction is
  excluded by the coordinator's single-writer note and is reported to the coordinator below. REQ GH-07 (squash merges,
  head branches deleted after merge) Task 2. No CONTEXT.md or RESEARCH.md exists for this quick task. The orchestrator
  notes (verify the governance mechanism against `governance.yml`, keep the description, rule plus reason and date)
  are covered by Planning evidence and the Task 1 and 2 guards.
- Planner choices to report at approval: the rules sit at the end of the section behind a pointer in step 4, so the six
  numbered steps keep their numbers; the governance rule adds "ask the author when no run started after the label" and
  "never add the label yourself"; the push rule adds the recovery path through a new pull request that pull request #169
  took.
</verification>

<success_criteria>
- The orchestrating session that waits on auto-merge after a late `governance-approved` label checks the required
  checks and reruns the right governance run, knowing why a rerun of the failed run cannot pass.
- The session never pushes to a pull request with auto-merge enabled without turning it off and confirming the pull
  request is still open.
- Only the shipping section of the skill changes, and every gate passes on the committed tree.
</success_criteria>

<output>
Create `.planning/quick/261214-nzt-record-in-claude-skills-orchestrate-gsd-skill-md-section-shi/261214-nzt-SUMMARY.md`
when done, with the Verification list of the verify-touched-modules skill and the planner choices above.

For the batch coordinator: correct the `Last activity` line of `.planning/STATE.md` (line 33 at the batch base), which
ends with "unpublished"; UP-0035 was published as detekt issue #9992 and pull request #9993 on 2026-12-14
(`docs/upstream/0035-detekt-plugin-default-language-version.md`, front matter `upstream`).
</output>
