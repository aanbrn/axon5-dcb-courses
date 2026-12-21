---
phase: quick-261221-htq
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - .github/SECURITY.md
  - .planning/todos/pending/2026-12-20-drop-the-link-back-to-the-readme-from-github-security-md.md
  - .planning/todos/completed/2026-12-20-drop-the-link-back-to-the-readme-from-github-security-md.md
  - .planning/quick/261221-htq-drop-the-link-back-to-the-readme-from-github-security-md-tod/261221-htq-SUMMARY.md
files_deleted:
  - .planning/todos/pending/2026-12-20-drop-the-link-back-to-the-readme-from-github-security-md.md
autonomous: true
requirements: [GH-03]

estimate:
  tokens: 20000
  raw_tokens: 40000
  tasks: 2
  confidence: high

must_haves:
  truths:
    - "The opening paragraph of .github/SECURITY.md keeps every word of its description of the repository (a learning and showcase reference implementation of Dynamic Consistency Boundaries on Axon Framework 5, engineered to production standards, a teaching reference and not a product, with no releases, no published images or packages, no deployment that anyone else runs, and no authentication or authorisation in the first version) and no longer names the README in any form, neither as a link nor as plain text (D-A)"
    - "The paragraph is refilled to the 120-column fill of the file with Framework 5. on one line, and every other line of .github/SECURITY.md is byte-identical to 21dac406, the link to the private reporting form included, so the content that GH-03 requires stays (D-B, D-C)"
    - "README.md is byte-identical to 21dac406 and keeps its link to the policy at line 29, the one direction of the link that ADR-0029 keeps (D-C)"
    - "The todo is in .planning/todos/completed/ with status completed and an Outcome section, gone from .planning/todos/pending/, in the same commit as the policy edit (D-D)"
    - "Every live text that cites the security policy still reads true and is unchanged, and the SUMMARY records the check and the four ADR-0029 review questions for the whole policy"
    - "The link-cycles step finds no cycle, and the full mise x -- scripts/lint.sh and spotlessCheck pass on the item commit"
  artifacts:
    - path: ".github/SECURITY.md"
      provides: "The security policy, opening with its description of the repository and no pointer back to the README"
      contains: "Framework 5. It is engineered to production standards, but it is a teaching reference and not a product: it has no"
    - path: ".planning/todos/completed/2026-12-20-drop-the-link-back-to-the-readme-from-github-security-md.md"
      provides: "The closed todo with its Outcome section"
      contains: "## Outcome"
    - path: ".planning/quick/261221-htq-drop-the-link-back-to-the-readme-from-github-security-md-tod/261221-htq-SUMMARY.md"
      provides: "The citer check, the ADR-0029 review and the verification of the item"
      contains: "## ADR-0029 review"
  key_links:
    - from: "README.md"
      to: ".github/SECURITY.md"
      via: "the Markdown link [security policy](.github/SECURITY.md) in the Vulnerabilities bullet of line 29; the README uses the policy as the owner of how to report, and the link stays unchanged"
      pattern: "\\[security policy\\]\\(\\.github/SECURITY\\.md\\)"
    - from: ".github/CONTRIBUTING.md"
      to: ".github/SECURITY.md"
      via: "the absolute blob/main link of the section Report a vulnerability, line 34, unchanged"
    - from: ".github/SECURITY.md"
      to: "docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md"
      via: "the absolute blob/main links to ADR-0045, ADR-0013 and ADR-0030 and to compose/infra.yaml, links to owners of what the policy uses, unchanged"
---

<objective>
Drop the link back to the README from the security policy (todo
`.planning/todos/pending/2026-12-20-drop-the-link-back-to-the-readme-from-github-security-md.md`, ADR-0029 audit T-30).
Line 4 of `.github/SECURITY.md` points to the README with "(see the README)" as an absolute link, and the README links to
the policy at its line 29. The README's link uses the policy: it sends a reporter to the owner of how to report. The
policy's link only mentions the README. That is a two-way link that breaks question 3 of ADR-0029, which keeps the link
that uses and drops the one that only mentions. The `link-cycles` step does not catch it, because it skips URLs with a
scheme, so the review question is the only check, and this plan's gate is the proof.

Decisions that bind this plan (exact texts in the context block):

- D-A (what goes and what stays): the todo's Solution is "Keep the words, drop the link." The words are the description
  of the repository in the opening paragraph, and they all stay. The link is the parenthetical pointer to the README,
  and it goes whole, words and link markup together. A plain-text "(see the README)" would keep a two-way mention in
  plain text. The same audit counts that against question 3 (T-07: "a plain-text two-way link"), and its sibling todo
  T-29 for `.github/CONTRIBUTING.md` asks to "drop the README mention link". No fact a reporter needs is lost: the
  paragraph still says what the repository is and that it is not a product, and the README is the front page of the
  repository, so a reporter reaches it without a pointer. The todo names no other owner to point to.
- D-B (layout): the four lines of the opening paragraph (lines 3-6) are refilled to the 120-column fill of the rest of
  the file, with "Framework 5." kept on one line so that no line opens with "5.". The four new lines are in the
  context, 109, 114, 120 and 32 columns wide. Prettier keeps line breaks (`proseWrap: preserve`), and `spotlessCheck`
  passed on exactly this text in a scratch clone.
- D-C (nothing else changes): every other line of `.github/SECURITY.md` stays byte-identical to 21dac406, the link to
  the private reporting form included (Scorecard scores the policy on its links, `docs/tooling.md` lines 1025-1026).
  `README.md` stays byte-identical, and its link to the policy stays. `.github/CONTRIBUTING.md` lines 3-4 carry the
  same kind of back link, but they belong to todo T-29
  (`.planning/todos/pending/2026-12-20-make-github-contributing-md-cite-owners-instead-of-restating.md`) and stay as
  they are. If the citer check or the ADR-0029 review finds a "no" that needs a change outside the four lines of D-B,
  do not edit further and do not commit: stop and report the finding with a one-line proposal.
- D-D (closing and scope): the todo is closed through GSD with `todo complete` plus an Outcome section, in the same
  commit as the policy edit. It is staged with plain git, because the GSD commit helper can drop a deletion (UP-0033).
  The SUMMARY stays uncommitted for the batch coordinator. `.planning/STATE.md` is not edited, because the coordinator
  owns it.

Sibling items of batch 261221-htk: none edits `.github/SECURITY.md`, `README.md` or this todo, so `depends_on` is empty.
Sibling 261221-hto edits `docs/tooling.md` at its lines 31 and 649-653. Task 2 of this plan only reads the Security policy
and Contributing guide bullets of that page (lines 1020-1026 and 1038-1046). `.github/**` is a governed path
(`governance/governed-paths.txt` line 164): the policy is edited with the Edit tool only, the hooks of ADR-0015 may ask
the author, and the batch pull request needs the author's `governance-approved` label.

Purpose: the policy and the README link one way, from the user to the owner (ADR-0029, rule 3), and the policy keeps
every fact a reporter needs.

Output: the edited policy, the todo in `completed/` with an Outcome section, and the SUMMARY.
</objective>

<planner_contributions>
- API Coverage Decision Checkpoint (`workflow.api_coverage_gate` true): detected false. The detector
  (`.claude/gsd-core/bin/lib/api-coverage.cjs --json`) ran on this item's description and on this PLAN body. Both runs
  returned `{"detected":false}` with exit 1, a real negative. The item edits one Markdown page and one todo, and it
  integrates no external API or SDK. No coverage matrix.
- Assumption-Delta Architecture Checkpoint: not evaluated.
  `gsd-tools query assumption-delta scan 261221-htq --json` returned `{"skipped":true,"reason":"phase_unresolved"}`,
  because a quick-batch item has no ROADMAP phase section. Not raised.
- Schema Push Detection Gate: no ORM schema file is in scope. Skipped.
- Security (`workflow.security_enforcement` true, ASVS level 1, block on `high`): the threat model below has no open
  `high` threat.
- Gates: the text part of the Task 1 gate was dry-run in bash and in zsh (the shell of the Bash tool) in a scratch clone
  at 21dac406. Unchanged, it failed with one message per missing change. On a simulated result it passed: the four
  lines of D-B, the todo closed with `todo complete` and an Outcome section, and one commit of exactly the three paths.
  Every mutation under the baselines was caught: a plain-text "(see the README)" kept in line 4, an uncommitted and a
  committed edit of README.md, the README link turned into plain text, a Vale term error in the policy, and a list
  marker that Prettier rewrites. On the simulated result, the seven targeted lint steps and `spotlessCheck` passed. The
  full lint run passed at 21dac406 in the main checkout: 15 steps, of which `shell-tests` took 316 seconds.
</planner_contributions>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/todos/pending/2026-12-20-drop-the-link-back-to-the-readme-from-github-security-md.md
@.github/SECURITY.md
@docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md
@.claude/skills/verify-before-commit/SKILL.md

Base commit of the plan: 21dac406 (`base_revision` of `.planning/quick-batches/261221-htk/BATCH.json`). Line numbers
below are those at 21dac406.

Places:

- `.github/SECURITY.md` lines 1-2: the heading `# Security policy` and a blank line, unchanged.
- `.github/SECURITY.md` lines 3-6: the opening paragraph, the only lines that change (D-B).
- `.github/SECURITY.md` line 20: the link to the private reporting form, unchanged (D-C).
- `README.md` line 29: the Vulnerabilities bullet with the link `[security policy](.github/SECURITY.md)`, unchanged.

The old lines 3-6:

```markdown
This repository is a learning and showcase reference implementation of Dynamic Consistency Boundaries on Axon Framework
5 (see the [README](https://github.com/aanbrn/axon5-dcb-courses/blob/main/README.md)). It is engineered to production
standards, but it is a teaching reference and not a product: it has no releases, no published images or packages and no
deployment that anyone else runs. The first version deliberately has no authentication or authorisation.
```

The new lines 3-6, which replace them word for word (D-A, D-B):

```markdown
This repository is a learning and showcase reference implementation of Dynamic Consistency Boundaries on Axon
Framework 5. It is engineered to production standards, but it is a teaching reference and not a product: it has no
releases, no published images or packages and no deployment that anyone else runs. The first version deliberately has no
authentication or authorisation.
```

Live texts that cite the security policy, with the planner's expected answers. The executor confirms each one on the
item commit in Task 2. Found with `git grep -n -i -e 'SECURITY\.md' -e 'security policy'` outside the records:

- `README.md:29`: "report them privately, as the security policy describes". True: the policy still describes it. This
  is the one direction of the link, and it stays.
- `.github/CONTRIBUTING.md:33-35`: report "privately, as the security policy describes, through GitHub private
  vulnerability reporting. The policy also says what a report should contain and what to expect." True, those
  sections are unchanged.
- `docs/tooling.md:1020-1026`, bullet Security policy: "so the policy keeps its link to the private reporting form".
  True, line 20 is unchanged.
- `docs/tooling.md:1038-1046`, bullet Contributing guide: "Its links are absolute `blob/main` URLs, as in the security
  policy". True: the policy keeps four such links, to `compose/infra.yaml`, ADR-0045, ADR-0013 and ADR-0030.
- `governance/governed-paths.txt:160-164`: the policy is governed "so that a pull request cannot change where
  vulnerability reports go without the governance-approved label". True.
- `.planning/REQUIREMENTS.md:184`, GH-03: SECURITY.md states supported versions, the private channel, the timelines,
  the scope ("non-production teaching reference, no authentication in v1") and a safe harbour. True: the new opening
  paragraph and the Scope section still state the scope.
- `.planning/STATE.md:130`, a decision of quick task 261202-ar2 ("absolute blob/main links like the security policy").
  True. `.planning/STATE.md:175` lists this todo at its pending path, which the coordinator refreshes.
- `.github/CONTRIBUTING.md:3-4` points back to the README in the same way. It belongs to todo T-29 and stays (D-C).
- Records that quote the old line (this todo, `.planning/notes/2026-12-20-adr-0029-audit-decisions.md`, the planning
  history of quick tasks 261201-x8d and 261216-nel) keep their text (ADR-0029, rule 4).

Expected answers of the ADR-0029 review for the whole policy after the edit (the four questions of Confirmation):

1. Purpose in one sentence: it tells a person who found a vulnerability in this repository which versions are
   supported, how to report it privately, what to expect, what is in scope, where an upstream vulnerability goes and
   under which safe harbour, and it has one reason to change: how the repository handles vulnerability reports. Yes.
2. Every rule written only here: yes. The policy owns its reporting channel, its targets, its scope and its safe
   harbour. It cites ADR-0045 for what the dependency alerts leave out, and ADR-0013 and ADR-0030 for upstream records
   and their publication, with a one-clause gloss each. The audit of 2026-12-20 filed only T-30 for this file.
3. Every link points to the owner of something it uses: yes after the edit. The links point to the private reporting
   form and GitHub's guide, `compose/infra.yaml` for the loopback ports it states, ADR-0045, ADR-0013 and ADR-0030 for
   the rules it cites, and the policies and contacts of the upstream projects. None points back to an artifact that
   uses the policy, and no plain-text mention of the README is left.
4. The name states its one purpose: yes. `SECURITY.md` is the name that GitHub and Scorecard look for, and the heading
   is "Security policy".

The reader check of the writing-for-readers skill (pattern, point 2): the opening paragraph still tells a reporter first
what the repository is and that it is a teaching reference with no releases or deployment, so the reporter knows how far
the policy concerns them. A model gives findings only; the author alone decides whether the text is clear (ADR-0044).
</context>

<tasks>

<task type="tracer">
  <name>Task 1: Drop the pointer to the README from the opening paragraph and close the todo in one commit</name>
  <files>.github/SECURITY.md, .planning/todos/pending/2026-12-20-drop-the-link-back-to-the-readme-from-github-security-md.md, .planning/todos/completed/2026-12-20-drop-the-link-back-to-the-readme-from-github-security-md.md</files>
  <read_first>
    - .github/SECURITY.md, whole
    - README.md, lines 26-31, the section Feedback and contributing
    - docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md, sections The four rules, Choosing the direction
      of a link and Confirmation
    - .planning/todos/pending/2026-12-20-drop-the-link-back-to-the-readme-from-github-security-md.md, whole
    - .planning/todos/completed/2026-12-20-rename-the-verify-touched-modules-skill-to-verify-before-com.md, section
      Outcome, as the form
    - the context block of this plan: the old lines 3-6 and the new lines 3-6
  </read_first>
  <action>
Replace the opening paragraph of the policy as D-A and D-B decide, close the todo through GSD and commit the policy and
the todo move in one commit.

1. Per D-A and D-B, in `.github/SECURITY.md` replace lines 3-6 (the old lines of the context) with the new lines 3-6 of
   the context, word for word. Use the Edit tool, never a shell write, because `.github/**` is a governed path and the
   hooks of ADR-0015 must be able to ask. If the author declines the prompt, stop and report; never work around it. The
   pointer to the README goes whole: leave no plain-text mention of it. No other line of the policy changes, and
   `README.md` is not touched (D-C). Do not run Prettier with write.
2. Per D-D, close the todo through GSD. Resolve the tool first, because `.claude/gsd-core/` is untracked and a linked
   worktree lacks it: `T=.claude/gsd-core/bin/gsd-tools.cjs; test -f "$T" || T="$(sed -n 's|^gitdir: \(.*\)/\.git/worktrees/.*$|\1|p' .git)/$T"`.
   Then run `node "$T" todo complete 2026-12-20-drop-the-link-back-to-the-readme-from-github-security-md.md --cwd "$PWD"`.
   It writes the file to `.planning/todos/completed/` with `completed:` and `status: completed` in its front matter and
   removes the pending copy. If the completed file does not appear under the current checkout, or the pending copy is
   still there, stop and report: the verb used another planning root.
3. Append, with the Edit tool, a section `## Outcome` at the end of the completed todo, in the form of the completed
   rename todo named in read_first. It starts "Done in quick task 261221-htq (<day>)." with `<day>` the output of
   `date +%F`. Then it says three things. The opening paragraph of the policy keeps its description of the repository
   and no longer points to the README, in neither link nor plain text. The README keeps its link to the policy, the
   direction ADR-0029 keeps. The plan and the summary are in
   `.planning/quick/261221-htq-drop-the-link-back-to-the-readme-from-github-security-md-tod/` (a code span). Do not run
   Prettier with write on `.planning/`.
4. Stage with plain git, one git command per call and no `&&` chain. First `git add -- .github/SECURITY.md`, then
   `git add -- .planning/todos/completed/2026-12-20-drop-the-link-back-to-the-readme-from-github-security-md.md`, then
   `git add -- .planning/todos/pending/2026-12-20-drop-the-link-back-to-the-readme-from-github-security-md.md`, which
   stages the deletion. Commit with the message
   `docs(quick-261221-htq): drop the link back to the README from the security policy` and the Co-Authored-By trailer
   of your attribution instructions. Do not use `gsd-tools query commit` here (UP-0033). Then run the verify command.
  </action>
  <verify>
    <!-- planner-discipline-allow: readme -->
    <automated>K=.github/SECURITY.md; F=2026-12-20-drop-the-link-back-to-the-readme-from-github-security-md.md; P=.planning/todos/pending/$F; C=.planning/todos/completed/$F; B=$(git show 21dac406:"$K") || { echo "no base policy"; false; } && E=$(printf '%s\n' "$B" | awk -v a='This repository is a learning and showcase reference implementation of Dynamic Consistency Boundaries on Axon' -v b='Framework 5. It is engineered to production standards, but it is a teaching reference and not a product: it has no' -v c='releases, no published images or packages and no deployment that anyone else runs. The first version deliberately has no' -v d='authentication or authorisation.' 'NR==3{print a; next} NR==4{print b; next} NR==5{print c; next} NR==6{print d; next} {print}') && m=0 && { test "$(cat "$K")" = "$E" || { echo "the policy is not the base with the planned opening paragraph:"; diff <(printf '%s\n' "$E") "$K"; m=1; }; } && { n=$(grep -c -i 'readme' "$K"); test "$n" = 0 || { echo "the policy names the README on ${n:-an unreadable number of} line(s)"; m=1; }; } && { git diff --quiet 21dac406 HEAD -- README.md || { echo "README.md differs from 21dac406"; m=1; }; } && { grep -q -F -- '[security policy](.github/SECURITY.md)' README.md || { echo "README.md lacks its link to the policy"; m=1; }; } && { test ! -e "$P" || { echo "todo still pending"; m=1; }; } && for l in 'title: Drop the link back to the README from .github/SECURITY.md' 'status: completed' '## Outcome'; do grep -q -x -F -- "$l" "$C" 2>/dev/null || { echo "completed todo lacks the line: $l"; m=1; }; done && { O=$(sed -n '/^## Outcome$/,$p' "$C" 2>/dev/null) || O=''; for l in '261221-htq' 'README'; do case "$O" in *"$l"*) ;; *) echo "Outcome lacks: $l"; m=1 ;; esac; done; } && { H=$(git show --name-only --no-renames --format= HEAD) || { echo "listing the HEAD commit failed"; m=1; }; } && { test "$(printf '%s\n' "$H" | LC_ALL=C sort | tr '\n' ' ')" = "$K $C $P " || { echo "HEAD commit is not the policy edit plus the todo move: $H"; m=1; }; } && { W=$(git status --porcelain -- .github .planning/todos README.md) || { echo "listing the work tree status failed"; m=1; }; } && { test -z "$W" || { echo "uncommitted changes under .github, .planning/todos or README.md: $W"; m=1; }; } && test "$m" = 0 && mise x -- scripts/lint.sh editorconfig reuse typos vale latin-script link-cycles eol</automated>
    Baselines, measured at 21dac406 on 2026-12-21 in a scratch clone, in gate order. The text part was dry-run in bash
    and zsh: unchanged at 21dac406 it failed with one message per missing change, and on the simulated result it passed.
    - the policy equal to 21dac406 with the four new lines at 3-6: [HEAD=0 EXPECT==1 GUARD MUTATION: a plain-text "(see the README)" kept in line 4; caught here and by the next line]
    - lines of the policy that name the README, case-insensitive: [HEAD=1 EXPECT==0]
    - README.md committed unchanged since 21dac406: [HEAD=1 EXPECT==1 GUARD MUTATION: a committed edit of README.md; caught]
    - the link `[security policy](.github/SECURITY.md)` in README.md: [HEAD=1 EXPECT==1 GUARD MUTATION: the link in README.md line 29 turned into plain text and committed; caught]
    - the pending todo: [HEAD=present EXPECT==absent]
    - the title, `status: completed` and `## Outcome` lines in the completed todo: [HEAD=absent EXPECT==present]
    - each of the literals 261221-htq and README inside the Outcome section: [HEAD=absent EXPECT>=1]
    - the paths of the HEAD commit equal to the policy, the completed todo and the pending todo: [HEAD=0 EXPECT==1]
    - uncommitted changes under .github, .planning/todos and README.md: [HEAD=0 EXPECT==0 GUARD MUTATION: an uncommitted edit of README.md; caught]
    - exit status of the seven lint steps, at 21dac406 in the main checkout and on the simulated result: [HEAD=0 EXPECT==0 GUARD MUTATION: "Docker Compose" lower-cased in the Scope section of the policy failed the vale step with Vale.Terms; caught]
  </verify>
  <done>Lines 3-6 of the policy are the four new lines of the context, so the description stays and the pointer to the
  README is gone in every form (D-A, D-B). Every other line of the policy, and all of README.md, is byte-identical to
  21dac406 (D-C). The todo is closed with an Outcome section in the same commit (D-D). The seven lint steps pass, and
  link-cycles reports no cycle.</done>
</task>

<task type="auto">
  <name>Task 2: Check the citers, review the policy against ADR-0029, write the SUMMARY and run the full verification</name>
  <files>.planning/quick/261221-htq-drop-the-link-back-to-the-readme-from-github-security-md-tod/261221-htq-SUMMARY.md</files>
  <read_first>
    - .github/SECURITY.md and the completed todo, as committed by Task 1
    - README.md, lines 26-31
    - .github/CONTRIBUTING.md, lines 1-6 and 31-35
    - docs/tooling.md, lines 1020-1046 (the bullets Security policy and Contributing guide)
    - .planning/REQUIREMENTS.md, line 184 (GH-03)
    - docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md, section Confirmation (the four questions)
    - .claude/skills/verify-before-commit/SKILL.md, section 2 (the checks for every change and for a file outside every
      module), section 4 (waiting for a long gate) and section 7 (what to report)
    - the context block of this plan: the citers with their expected answers, the expected ADR-0029 answers and the
      reader check
  </read_first>
  <action>
Confirm that every live citer of the security policy still reads true, review the whole policy against ADR-0029, write
the SUMMARY and prove the item commit with every check that covers it.

1. Per D-C, re-run the citer search of the context:
   `git grep -n -i -e 'SECURITY\.md' -e 'security policy' -- ':!.github/SECURITY.md'`.
   For each hit in a live text, read it against the committed policy and record it in the SUMMARY with its answer:
   true as written, or a "no" with the reason. The context holds the expected answers: all true, none edited. List the
   hits in records (ADRs, upstream records and the planning history) as records. If a citer reads false, do not edit
   it: stop and report it with a one-line proposal (D-C).
2. Ask the four questions of ADR-0029, Confirmation, about the whole policy, not only about the changed paragraph.
   Record the purpose sentence and each answer with its reason. The context holds the expected answers: all yes. A
   "no" outside lines 3-6 is reported, not fixed (D-C). Then record the reader check of the context for the opening
   paragraph as a finding or as none. It is not a verdict on clarity, which the author alone gives.
3. Write the SUMMARY with `status: complete` in its front matter and the sections of the output block. In Notes for
   the orchestrator, say five things. First, `.planning/STATE.md` line 175 still lists this todo at its pending path,
   for the coordinator to refresh. Second, `.github/SECURITY.md` is a governed path, so the batch pull request needs
   the author's `governance-approved` label. Third, how D-A reads the todo's "Keep the words, drop the link", with its
   reason (T-07 and T-29 of the same audit). Fourth, `.github/CONTRIBUTING.md` lines 3-4 carry the same kind of back
   link, which todo T-29 owns, and the D-A form fits it. Fifth, no `.claude/` source changed, so `.claude/CLAUDE.md`
   needs no regeneration. Leave the SUMMARY uncommitted: the batch coordinator commits it.
4. Run the verify command and record each command, its result and the commit it ran on in the section Verification. The
   full lint run takes about six minutes, of which `shell-tests` took 316 seconds at the base, so give the call a tool
   timeout that covers it, as section 4 of verify-before-commit says. No Kotlin or Gradle file changed, so Qodana and
   the architecture suites do not run. Report a step of `scripts/lint.sh` that a local fallback skips or runs partly
   (zizmor without a token) with the notice it printed. Fix a failing check at its root, with no suppression, baseline
   or skipped step. If the fix would change a file of the item commit, stop and report instead (D-C).
  </action>
  <verify>
    <automated>S=.planning/quick/261221-htq-drop-the-link-back-to-the-readme-from-github-security-md-tod/261221-htq-SUMMARY.md; K=.github/SECURITY.md; F=2026-12-20-drop-the-link-back-to-the-readme-from-github-security-md.md; P=.planning/todos/pending/$F; C=.planning/todos/completed/$F; m=0; for s in '## Citers of the security policy' '## ADR-0029 review' '## Notes for the orchestrator' '## Verification'; do grep -q -x -F -- "$s" "$S" 2>/dev/null || { echo "SUMMARY lacks section: $s"; m=1; }; done; grep -q -x 'status: complete' "$S" 2>/dev/null || { echo "SUMMARY lacks status: complete"; m=1; }; H=$(git show --name-only --no-renames --format= HEAD) || { echo "listing the HEAD commit failed"; m=1; }; test "$(printf '%s\n' "$H" | LC_ALL=C sort | tr '\n' ' ')" = "$K $C $P " || { echo "HEAD is not the item commit: $H"; m=1; }; W=$(git status --porcelain --untracked-files=no) || { echo "listing the work tree status failed"; m=1; }; test -z "$W" || { echo "uncommitted changes to tracked files: $W"; m=1; }; test "$m" = 0 && mise x -- ./gradlew spotlessCheck --console=plain && mise x -- scripts/lint.sh</automated>
    Baselines, measured at 21dac406 on 2026-12-21 (no SUMMARY exists there).
    - SUMMARY sections missing: [HEAD=4 EXPECT==0]; the `status: complete` line: [HEAD=absent EXPECT==present]
    - the paths of the HEAD commit equal to the policy and the two todo paths: [HEAD=0 EXPECT==1 GUARD MUTATION: the SUMMARY committed on top; caught]
    - changes to tracked files in the work tree: [HEAD=0 EXPECT==0 GUARD MUTATION: an edit of .planning/STATE.md; caught]
    - exit status of spotlessCheck, which formats `.github/SECURITY.md` through Prettier and passed on the simulated result: [HEAD=0 EXPECT==0 GUARD MUTATION: a list item of the policy with an asterisk marker failed spotlessPrettierCheck; caught]
    - exit status of the full lint run, 15 steps passed at 21dac406 in the main checkout: [HEAD=0 EXPECT==0 GUARD MUTATION: "Docker Compose" lower-cased in the policy failed its vale step; caught]
  </verify>
  <done>The SUMMARY records every live citer of the policy with its answer, the four ADR-0029 answers for the whole
  policy, the reader check, the notes for the orchestrator and the Verification list. The item commit is the only
  change to tracked files, and spotlessCheck and the full `scripts/lint.sh` pass on it.</done>
</task>

</tasks>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| Reporter to the security policy | A person who found a vulnerability reads the policy to learn where and how to report it; a lost or changed line would send a report to the wrong place |
| Pull request to a governed path | `.github/**` is governed (ADR-0015, ADR-0041), so a change to the policy needs the author's `governance-approved` label |
| Policy to OpenSSF Scorecard | Scorecard scores the policy on its links, its free text and its words about vulnerabilities and disclosure |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-261221-htq-01 | Tampering | the reporting channel, targets, scope and safe harbour of `.github/SECURITY.md` | medium | mitigate | The Task 1 gate compares the whole policy with 21dac406 plus the four planned lines, so any other changed line, the link to the private reporting form included, fails the gate |
| T-261221-htq-02 | Elevation of privilege | the governed path `.github/**` | low | mitigate | The policy is edited with the Edit tool only, so the hooks of ADR-0015 can ask; a declined prompt stops the task; the batch pull request needs the `governance-approved` label, which the SUMMARY names for the coordinator |
| T-261221-htq-03 | Repudiation | readers of the texts that cite the policy | low | mitigate | Task 2 checks every live citer against the committed policy and records each answer in the SUMMARY; the Outcome section names what changed |
| T-261221-htq-04 | Denial of service | the Scorecard Security-Policy score | low | mitigate | The exact-file gate keeps the link to the private reporting form and every disclosure and vulnerability sentence; only one link to the README goes, and the policy keeps its other links |
| T-261221-htq-05 | Information disclosure | repository text | low | accept | The edit removes one pointer and adds no fact, path, account or secret |
| T-261221-htq-SC | Tampering | npm/pip/cargo installs | low | accept | No package is installed; the lint tools come from the pinned `mise.lock` |
</threat_model>

<verification>
- The Task 1 gate passes on the item commit, and the Task 2 gate passes on the same commit with only the SUMMARY
  untracked.
- `mise x -- ./gradlew spotlessCheck --console=plain` ends `BUILD SUCCESSFUL`, and `mise x -- scripts/lint.sh` passes
  with every step. A step that a local fallback skips or runs partly is reported in the SUMMARY with the notice it
  printed.
- No Kotlin or Gradle file changes, so Qodana and the architecture suites do not run.
</verification>

<success_criteria>
- The security policy no longer points back to the README, in neither link nor plain text, and its opening paragraph
  keeps every word of its description of the repository (ADR-0029, rule 3).
- The README keeps its link to the policy, the one direction of the link.
- Every fact a reporter needs stays in the policy, and the content GH-03 requires is unchanged.
- Every live text that cites the policy reads true, checked and recorded in the SUMMARY.
- The todo is closed with an Outcome section in the item commit, only the declared files changed, and every gate
  passes.
</success_criteria>

<output>
Create `.planning/quick/261221-htq-drop-the-link-back-to-the-readme-from-github-security-md-tod/261221-htq-SUMMARY.md`
with `status: complete` in its front matter and these sections:

- `## Citers of the security policy`: each live citer with its answer, and the records listed as records.
- `## ADR-0029 review`: the purpose sentence, questions 1 to 4 for the whole policy with their findings, and the reader
  check of the opening paragraph.
- `## Notes for the orchestrator`: the STATE.md line that lists this todo, the `governance-approved` label, the reading
  of "Keep the words, drop the link", the back link of `.github/CONTRIBUTING.md` that T-29 owns, and no regeneration of
  `.claude/CLAUDE.md`.
- `## Verification`: each command with its result and commit.
</output>
