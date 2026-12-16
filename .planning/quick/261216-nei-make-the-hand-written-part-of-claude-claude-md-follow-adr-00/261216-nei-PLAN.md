---
phase: quick-261216-nei
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - .claude/CLAUDE.md
  - .planning/todos/completed/2026-12-14-make-the-hand-written-claude-md-follow-adr-0029.md
  - .planning/todos/completed/2026-12-14-make-adr-0010-follow-adr-0029.md
  - .planning/todos/pending/2026-12-14-make-the-codebase-map-follow-adr-0029.md
  - .planning/quick/261216-nei-make-the-hand-written-part-of-claude-claude-md-follow-adr-00/261216-nei-SUMMARY.md
files_deleted:
  - .planning/todos/pending/2026-12-14-make-the-hand-written-claude-md-follow-adr-0029.md
  - .planning/todos/pending/2026-12-14-make-adr-0010-follow-adr-0029.md
autonomous: true

estimate:
  tokens: 30000
  raw_tokens: 60000
  tasks: 3
  confidence: high

must_haves:
  truths:
    - "The Build Rules bullet on test fixtures in .claude/CLAUDE.md is one sentence: the rule a plan needs, `checkTestFixtures` as the check that fails the build, and a link to ADR-0010 with its amendment of 2026-12-05; the sentences on the main source set and the empty-main module are left to ADR-0010"
    - "The opening of Working Rules states the purpose of the section and links ADR-0032, which names the reconcile-knowledge skill as the owner of the routing; it no longer says where long procedures live, and the hand-written part names no skill and no docs page for the frequency rule, so the link-cycles step still reports no cycle"
    - "The bullet on governed paths keeps its title and every instruction to the agent word for word (file tools, literal manifest and refs, stop and report on a declined prompt, the orchestrator reads the governed diff) and leaves the hook mechanics (tool list, agent-worktree branch names, merge targets) to ADR-0015"
    - "The bullet on generated sections keeps its title, the rule that only generate-claude-md writes between the markers, where a rule goes instead, the regeneration command, the no-routing-line and placeholder rules, the claude-md step and the link to ADR-0028; it no longer lists the seven section names or gives ADR-0028's reason for the placeholder"
    - "The lint-before-push bullet cites ADR-0036, the opening of Agent Git Workflow cites GH-06 for the pull-request rule, and the list in Decision Precedence is introduced as Key Decisions and requirements, because its MapStruct bullet comes from .planning/REQUIREMENTS.md"
    - "Nothing else in .claude/CLAUDE.md changes: the planned-text guard, the claude-md step (generated sections equal the generator output) and the unchanged section headings and bullet titles that orchestrate-gsd, reconcile-knowledge, ADR-0004, ADR-0028, docs/tooling.md and the deny hook cite"
    - "Both todos are in .planning/todos/completed/ with an Outcome note and their pending copies are gone; the codebase-map todo gains a section naming the further copy in .planning/codebase/ARCHITECTURE.md"
    - "The SUMMARY holds the citation inventory (every rule of the hand-written part with its owner and action, the citations of the hand-written part in other artifacts, the copies left for other owners), the answers to the review question of ADR-0029 and the writing check"
  artifacts:
    - path: ".claude/CLAUDE.md"
      provides: "The hand-written part with each rule that another artifact owns reduced to the short sentence a session needs plus a citation of its owner"
      contains: "../docs/adr/0032-knowledge-reconciliation-before-a-phase-ships.md"
    - path: ".planning/todos/completed/2026-12-14-make-the-hand-written-claude-md-follow-adr-0029.md"
      provides: "The closed CLAUDE.md todo with its Outcome note"
      contains: "## Outcome"
    - path: ".planning/todos/completed/2026-12-14-make-adr-0010-follow-adr-0029.md"
      provides: "The closed ADR-0010 todo with its Outcome note"
      contains: "## Outcome"
    - path: ".planning/todos/pending/2026-12-14-make-the-codebase-map-follow-adr-0029.md"
      provides: "The further copy of the test-fixtures rule in the codebase map"
      contains: "## A further copy (2026-12-16)"
    - path: ".planning/quick/261216-nei-make-the-hand-written-part-of-claude-claude-md-follow-adr-00/261216-nei-SUMMARY.md"
      provides: "Citation inventory, ADR-0029 review question, writing check, notes for the orchestrator and the Verification list"
      contains: "## Citation inventory"
  key_links:
    - from: ".claude/CLAUDE.md"
      to: "docs/adr/0010-test-levels-as-jvm-test-suites.md"
      via: "the Markdown link at the end of the Build Rules bullet on test fixtures"
    - from: ".claude/CLAUDE.md"
      to: "docs/adr/0032-knowledge-reconciliation-before-a-phase-ships.md"
      via: "the Markdown link in the opening of Working Rules, a link into a record, so it adds no cycle"
    - from: ".claude/CLAUDE.md"
      to: "docs/adr/0028-generated-claude-md-sections.md"
      via: "the Markdown link at the end of the bullet Generated sections"
---

<objective>
Make the hand-written part of `.claude/CLAUDE.md` follow ADR-0029 (todo
`.planning/todos/pending/2026-12-14-make-the-hand-written-claude-md-follow-adr-0029.md` and the remaining Rule 2 item of
`.planning/todos/pending/2026-12-14-make-adr-0010-follow-adr-0029.md`). Every rule there that another artifact owns is
reduced to the short sentence a session needs plus a citation of its owner. Rules that the hand-written part owns stay
as they are. Only text outside the GSD markers changes.

The two todos name two restatements: the Build Rules bullet on test fixtures (ADR-0010) and the frequency rule in the
opening of Working Rules (the routing of the `reconcile-knowledge` skill, named by ADR-0032). A full read of the
hand-written part at planning time, with review question 2 of ADR-0029, found four more places of the same kind: the hook
mechanics in the bullet on governed paths (ADR-0015), the section list and the placeholder reason in the bullet on
generated sections (ADR-0028), the uncited lint-before-push rule (ADR-0036) and the uncited pull-request rule at the top
of Agent Git Workflow (GH-06). The list in Decision Precedence also names its owners too narrowly. No other todo covers
these places, so this task fixes them together with the two named ones.

Purpose: a session reads each rule once, in short form, and finds its owner through the citation, so a rule changes in
one place (ADR-0029, rule 2).

Output: three commits (two on `.claude/CLAUDE.md`, one closing both todos and noting a further copy in the codebase-map
todo) and the SUMMARY with the citation inventory, the review question, the writing check, the notes for the
orchestrator and the Verification list.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/STATE.md
@.claude/CLAUDE.md
@docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md
@.claude/skills/verify-touched-modules/SKILL.md
@.claude/skills/writing-for-readers/SKILL.md
@.planning/todos/pending/2026-12-14-make-the-hand-written-claude-md-follow-adr-0029.md
@.planning/todos/pending/2026-12-14-make-adr-0010-follow-adr-0029.md

Facts gathered at planning time (HEAD 650839f6, 2026-12-16; line numbers are those of that commit).

- The hand-written part of `.claude/CLAUDE.md` is line 463-466 (the paragraph "No deviation from GSD", between the
  workflow end marker and the profile start marker) and lines 476-565 (Decision Precedence, Build Rules, Agent Git
  Workflow, Working Rules). Everything between GSD markers is generated (ADR-0028) and is never edited by hand; the
  `claude-md` lint step and the deny hook `scripts/governance/deny-claude-md-managed-edit.sh` enforce that. The hook
  lets an Edit outside the markers through.
- Owner audit of every rule of the hand-written part (the SUMMARY copies this table and confirms it):

  | Lines | Rule | Owner | Action |
  | ----- | ---- | ----- | ------ |
  | 463-466 | No deviation from GSD | here; `.claude/skills/orchestrate-gsd/SKILL.md:14` cites it | kept |
  | 478 | Decision Precedence: decisions and requirements win | here; ADR-0028 (line 63) records the form | list intro widened |
  | 480 | Buildpacks, not Jib or Dockerfiles | `.planning/PROJECT.md` Key Decisions (line 131), ADR-0008 | kept |
  | 481 | pnpm from `packageManager`, catalog via `:platform` | `.planning/PROJECT.md` Key Decisions (line 121) | kept |
  | 482 | No MapStruct, no kapt | `.planning/REQUIREMENTS.md` Out of Scope (line 266) | kept, intro now names requirements |
  | 483 | release-please; branch per phase, squash | `.planning/PROJECT.md` Key Decisions (lines 125-126) | kept |
  | 487 | Build Rules opening | here | kept |
  | 489-492 | Test fixtures | ADR-0010, amendment of 2026-12-05 (lines 108-110) | reduced |
  | 493-496 | Shell tests start scripts with `env -i` | here; `docs/tooling.md:384-409` copies it (sibling 261216-nee) | kept |
  | 500-501 | Every change goes through a pull request | GH-06 in `.planning/REQUIREMENTS.md` | citation added |
  | 503-505 | Branch names | here; `scripts/governance/check-pr.sh` enforces it | kept |
  | 506-507 | No force-push | here (GH-06 covers `main` only) | kept |
  | 508-514 | Finish the job yourself | here; orchestrate-gsd lines 161 and 174 cite the cleanup | kept |
  | 515-516 | Plain git commands in a worktree | here | kept |
  | 517-518 | No `git stash` | here | kept |
  | 519-522 | GSD executors run isolated | here; ADR-0004 line 377 cites it | kept |
  | 523-531 | Governed paths ask in the main checkout and at merge | ADR-0015 (the hooks); here (the agent instructions) | hook mechanics left to ADR-0015 |
  | 535-536 | Working Rules opening (the frequency rule) | `reconcile-knowledge` skill, section 5 (routes b and c), named owner by ADR-0032 line 14 | reduced |
  | 538-539 | Shipping | here; orchestrate-gsd lines 155 and 165 cite it | kept |
  | 540-543 | No half measures | here; orchestrate-gsd line 74 cites it | kept |
  | 544-546 | Simplest first | here | kept |
  | 547-549 | Acceptance criteria | here | kept |
  | 550-551 | Verify after every fix round | here; the checks are the `verify-touched-modules` skill's | kept |
  | 552-553 | Lint before every push | ADR-0036 (line 44: a developer runs the script before a push) | citation added |
  | 554-556 | Captured output | here | kept |
  | 557-563 | Generated sections | ADR-0028 (title, Context lines 11-16, sub-decision on the profile) | section list and reason left to ADR-0028 |
  | 564-565 | Coupling and cohesion | ADR-0029 | kept (already a pointer) |

- Why ADR-0032 and not the skill for the frequency rule: `.claude/skills/reconcile-knowledge/SKILL.md` line 70 links
  `.claude/CLAUDE.md` (a code span path), so a code span with the skill's name in `.claude/CLAUDE.md` closes a cycle.
  A planning dry run on a scratch clone confirmed it: with the skill name in a code span after the ADR-0032 link, the
  `link-cycles` step failed with "1 cycle(s)". Writing the skill name as plain text would only hide the same cycle from
  the check, which question 3 of the review question forbids. ADR-0032 is a record (its links out are reason citations),
  so a link to it adds no cycle, and its line 14 names the skill as the owner of the routing. For the same reason the
  hand-written part must not link `docs/tooling.md`, which links `.claude/CLAUDE.md` at lines 333-334 and others.
- Citations of the hand-written part in other artifacts, which must keep resolving (no heading or bullet title changes):
  `.claude/skills/orchestrate-gsd/SKILL.md` lines 14 ("No deviation from GSD"), 74 ("No half measures"), 155 and 165
  ("Working Rules"), 161 and 174 ("Agent Git Workflow"); `.claude/skills/reconcile-knowledge/SKILL.md:70`
  (`## Working Rules`); `docs/adr/0004-gsd-configuration.md:377` ("Agent Git Workflow");
  `docs/adr/0028-generated-claude-md-sections.md` lines 15-16 (Decision Precedence, Build Rules, Working Rules), 63
  (Decision Precedence), 78 and 123 (the bullet "Generated sections."); `docs/tooling.md:810` (`## Working Rules`);
  `scripts/governance/deny-claude-md-managed-edit.sh:312` ("for example in Working Rules");
  `docs/upstream/0034-gsd-claude-md-section-fingerprint.md:49`; `.planning/RETROSPECTIVE.md:138`.
- Copies of the reduced rules that stay in other artifacts: `.planning/codebase/CONVENTIONS.md:396-398` and
  `.planning/codebase/ARCHITECTURE.md:261` (test fixtures; the codebase-map todo, whose Problem names CONVENTIONS.md at
  its old lines 379-381 and does not name ARCHITECTURE.md:261), the generated Architecture section of `.claude/CLAUDE.md`
  (its source is ARCHITECTURE.md:261), `docs/tooling.md:384-409` and `docs/tooling.md:810-813` (sibling 261216-nee),
  `.claude/skills/reconcile-knowledge/SKILL.md:21` and lines 70-71 (sibling 261216-neg),
  `.claude/skills/verify-touched-modules/SKILL.md:78` (lint before a push, uncited; no pending todo covers it).
- Governed paths: none of the files of this plan is governed (`governance/governed-paths.txt` lists `.claude/settings.json`
  and `.planning/config.json`, not `.claude/CLAUDE.md` or the todos). `.claude/` is still watched by the edit hooks, so
  change every file with the Edit tool, never with a shell write.
- Siblings of the batch: no sibling changes a file of this plan. Sibling 261216-neg changes the `reconcile-knowledge`
  skill and may regenerate the Project Skills table of `.claude/CLAUDE.md` (lines 431-446), a hunk apart from this plan's
  (lines 478-565). Sibling 261216-nee may make `docs/tooling.md` cite the Build Rules for the shell-test rule, so the
  heading "Build Rules" and the shell-test bullet stay as they are. ADR-0044 plays no part here.
- Formatting: `.claude/` and `.planning/` are outside Spotless; wrap changed hand-written paragraphs by hand to at most
  120 columns, moving line breaks only. The paragraph of Decision Precedence (line 478) and its four bullets are long
  single lines by design: keep them on one line each. Never run Prettier with `--write` on `.planning/` or `.claude/`.
- Gates: the starting commit is the newest commit whose subject starts with neither `docs(261216-nei)` nor
  `fix(261216-nei)`, so every commit of this plan uses one of those prefixes. The planned-text guard compares, per file,
  the starting text with the planned old-to-new pairs applied against the new text, both with whitespace collapsed, so
  a rewrap passes and any other changed word fails. A planning dry run on two scratch repositories showed, in bash and
  in zsh: every guard fails at the starting commit, passes after the planned edits of its task and after a rewrap, and
  fails after one other changed word; the width gate reports an unwrapped bullet; the link check reports a misspelled
  ADR-0032 slug; the scope check reports a stray untracked file; and `link-cycles`, `typos`, `latin-script` and `eol`
  pass on the edited tree.
- Worktree git rule (`.claude/CLAUDE.md`, Agent Git Workflow): run each git command of an action in its own Bash call,
  without `&&` chains, redirects or `cd`. The automated gates are read-only and run as one command, as in batch 3.
- Todos close with plain git (`git mv`, `git add`, `git commit`), never through `gsd-tools commit`, because of UP-0033.
  Executors leave SUMMARY.md uncommitted.
</context>

<tasks>

<task type="tracer">
  <name>Task 1: Reduce the two rules the todos name to citations of ADR-0010 and ADR-0032</name>
  <files>.claude/CLAUDE.md</files>
  <read_first>
    - .claude/CLAUDE.md lines 446-565
    - docs/adr/0010-test-levels-as-jvm-test-suites.md lines 104-128
    - docs/adr/0032-knowledge-reconciliation-before-a-phase-ships.md lines 1-20
    - .claude/skills/reconcile-knowledge/SKILL.md lines 62-80
    - docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md, sections "The four rules", "Choosing the direction of a link" and "Confirmation"
  </read_first>
  <action>
One path goes the whole way first: one hand-written edit of `.claude/CLAUDE.md` through the planned-text guard, the
width and link checks, the `claude-md` step (generated sections unchanged) and the `link-cycles` step, before Task 2
reduces the other places. Use the Edit tool. Change no other word.

1. Build Rules, the bullet on test fixtures (lines 489-492, four lines that end with the ADR-0010 link). Replace the
   whole bullet with these two lines, which keep the sentence a plan needs, the check and the owner (todo fix: "reduce
   the Build Rules bullet to a pointer to ADR-0010 and checkTestFixtures"):
   line 1: "- Java Test Fixtures hold only test helpers that tests of other modules consume, and `checkTestFixtures` fails the"
   line 2: "  build otherwise ([ADR-0010](../docs/adr/0010-test-levels-as-jvm-test-suites.md), amendment of 2026-12-05)."
   The second and third sentences of the old bullet are ADR-0010's text (lines 108-110) and go. The shell-test bullet
   below it stays as it is.
2. Working Rules, the opening paragraph (lines 535-536, starting "Short rules for every session."). Replace both lines
   with:
   line 1: "Short rules that nearly every session needs. The routing of the knowledge reconciliation decides which rules belong"
   line 2: "here ([ADR-0032](../docs/adr/0032-knowledge-reconciliation-before-a-phase-ships.md))."
   Cite ADR-0032 by this link only. Do not name the skill in a code span and do not link `docs/tooling.md`: both close a
   cycle with `.claude/CLAUDE.md` (see the planning facts), and a plain-text skill name would hide that cycle from the
   check instead of removing it.
3. Commit with plain git, each command in its own Bash call: `git add .claude/CLAUDE.md`, then
   `git commit -m "docs(261216-nei): cite ADR-0010 and ADR-0032 instead of restating their rules in CLAUDE.md"` with a
   body that names the two reduced rules and the trailer "Co-Authored-By: Claude Opus 5.5 <noreply@anthropic.com>".
  </action>
  <verify>
    <automated>export LC_ALL=C; nei_norm() { perl -0777 -pe 's/\s+/ /g; s/^ //; s/ $//'; }; nei_sub() { P=$1 perl -0777 -pe 'for my $l (split /\n/, $ENV{P}) { my ($o, $n) = split /\t/, $l, 2; $n = "" unless defined $n; s/\Q$o\E/$n/g or die "guard: planned old text not found: $o\n"; }'; }; nei_guard() { O=$(git show "$BASE:$1") || return 1; test "$(printf '%s\n' "$O" | nei_norm | nei_sub "$3")" = "$(nei_norm < "$2")" || { echo "guard: $2 differs from $1 at the starting commit beyond its planned edits"; return 1; }; }; nei_width() { D=$(git diff -U0 -M "$BASE" -- "$@") || return 1; printf '%s\n' "$D" | awk '/^[+]/ && !/^[+][+][+] / && !/^[+]The sections between the GSD markers above / && length > 121 { print "line over 120 columns: " substr($0, 2); bad = 1 } END { exit bad }'; }; nei_links() { perl -ne 'while (/\]\((\.\.\/[^)#\s]+)/g) { unless (-e ".claude/$1") { print "missing link target: $1\n"; $bad = 1 } } END { exit($bad ? 1 : 0) }' .claude/CLAUDE.md; }; BASE=$(git log --format=%H -E --invert-grep --grep='^docs\(261216-nei\)' --grep='^fix\(261216-nei\)' -n 1) && test -n "$BASE" && NEI_T1=$'- Java Test Fixtures hold only test helpers that tests of other modules consume. Code that any `main` source set needs lives in `main` and is consumed with a plain project dependency, and a module whose only code is test fixtures is a design error. `checkTestFixtures` fails the build otherwise ([ADR-0010](../docs/adr/0010-test-levels-as-jvm-test-suites.md)).\t- Java Test Fixtures hold only test helpers that tests of other modules consume, and `checkTestFixtures` fails the build otherwise ([ADR-0010](../docs/adr/0010-test-levels-as-jvm-test-suites.md), amendment of 2026-12-05).\nShort rules for every session. Long procedures for rare situations live in the project skills, which Claude Code loads by their descriptions.\tShort rules that nearly every session needs. The routing of the knowledge reconciliation decides which rules belong here ([ADR-0032](../docs/adr/0032-knowledge-reconciliation-before-a-phase-ships.md)).' && nei_guard .claude/CLAUDE.md .claude/CLAUDE.md "$NEI_T1" && nei_width .claude/CLAUDE.md && nei_links && mise x -- scripts/lint.sh claude-md link-cycles typos latin-script eol</automated>
    <!-- planned-text guard, as the exit status [HEAD=1 EXPECT==0 @650839f6]; dry run in bash and zsh: fails at the starting commit, passes after the two edits and after a rewrap, fails after one other changed word -->
    <!-- added lines over 120 columns [HEAD=0 EXPECT==0 @650839f6 GUARD MUTATION: an unwrapped bullet is reported, dry run] -->
    <!-- missing link targets of .claude/CLAUDE.md [HEAD=0 EXPECT==0 @650839f6 GUARD MUTATION: a misspelled ADR-0032 slug is reported, dry run] -->
    <!-- lint steps claude-md, link-cycles, typos, latin-script, eol, as the exit status [HEAD=0 EXPECT==0 @650839f6 GUARD MUTATION: the skill name in a code span makes link-cycles report 1 cycle, dry run on a scratch clone] -->
  </verify>
  <done>The test-fixtures bullet is one sentence with `checkTestFixtures` and the ADR-0010 link; the Working Rules opening
  states the section's purpose and links ADR-0032; the guard, the width and link checks and the five lint steps pass;
  one `docs(261216-nei)` commit holds the change.</done>
</task>

<task type="auto">
  <name>Task 2: Leave the hook mechanics, the section list and the lint and pull-request rules to their owners</name>
  <files>.claude/CLAUDE.md</files>
  <read_first>
    - .claude/CLAUDE.md lines 474-565
    - docs/adr/0015-governance-hooks-for-worktrees-and-merges.md lines 68-120 and 170-185
    - docs/adr/0028-generated-claude-md-sections.md lines 9-20 and 56-125
    - docs/adr/0036-one-lint-script-for-local-and-ci-runs.md lines 36-52
    - .planning/REQUIREMENTS.md line 193 (GH-06) and line 266 (Mapping generators)
  </read_first>
  <action>
Reduce the four further places the planning audit found (ADR-0029, rule 2) and widen one list intro. Use the Edit tool,
change no other word, keep every heading and every bold bullet title, and wrap changed lines by hand to at most 120
columns.

1. Decision Precedence (line 478, one long line; keep it on one line). Replace "Key Decisions that the generated sections
   do not state:" with "Key Decisions and requirements that the generated sections do not state:". Reason: the bullet
   "No MapStruct or other mapping generators; no kapt." comes from the Out of Scope table of `.planning/REQUIREMENTS.md`
   (line 266), not from the Key Decisions of `.planning/PROJECT.md`, so the intro named the wrong owner for it.
2. Agent Git Workflow, opening (line 501). Replace "`main` ruleset, so every change" with "`main` ruleset (GH-06), so
   every change". GH-06 owns "changes only via PR". Plain-text ID, no link.
3. The bullet "Governed paths ask in the main checkout and at merge." (lines 523-531). Replace the whole bullet with
   these six lines. They keep the title, the plain citation (ADR-0015) and the agent's instructions word for word, and
   leave the tool list, the branch names of an agent worktree and the merge targets to ADR-0015:
   line 1: "- **Governed paths ask in the main checkout and at merge.** Two hooks in `.claude/settings.json` (ADR-0015) ask the"
   line 2: "  author before a file-tool edit of a governed path anywhere but in an agent worktree (`.claude/worktrees/agent-<id>`),"
   line 3: "  and once before the `git merge` or `worktree.cleanup-wave` that brings governed files out of one. Change governed"
   line 4: "  files with the file tools, not with shell writes, pass the manifest and refs as literal values so the merge hook can"
   line 5: "  resolve them, and when the author declines a prompt, stop and report instead of working around it. The orchestrator"
   line 6: "  reads the governed diff of the branch (`git diff HEAD...<branch>`) before the author confirms the merge prompt."
4. The bullet "Lint before every push." (lines 552-553). Replace "after committing, and" with "after committing
   (ADR-0036), and", and rewrap to these two lines:
   line 1: "- **Lint before every push.** Run `mise x -- scripts/lint.sh` after committing (ADR-0036), and `scripts/qodana.sh`"
   line 2: "  when Kotlin changed, because the hook sees only staged files."
5. The bullet "Generated sections." (lines 557-563). Three word changes, nothing else:
   - replace "Project, Technology Stack, Conventions, Architecture, Project Skills, GSD Workflow Enforcement and
     Developer Profile sit between" with "Only `generate-claude-md` writes the text between" (the two marker code spans
     that follow stay as they are);
   - replace "markers and are written only by `generate-claude-md`." with "markers.";
   - delete ", because a generated profile describes a person" (keep the period after "placeholder").
   Then rewrap the bullet to six lines, breaking after "-start ... -->` and", after "into the source of its section",
   after "`SKILL.md`), then", after "no routing line, and" and after "edit hook enforce this", so the last line is the
   ADR-0028 link alone. Keep "(`.planning/PROJECT.md`, `.planning/codebase/*.md`, the `description` of a skill's
   `SKILL.md`)", the regeneration command, "A skill gets no routing line", "Developer Profile stays GSD's placeholder",
   the sentence on the `claude-md` lint step and the edit hook, and the link.
6. Commit with plain git, each command in its own Bash call: `git add .claude/CLAUDE.md`, then
   `git commit -m "docs(261216-nei): leave the hook, section and lint rules of CLAUDE.md to their owners"` with a body
   that names the five changes and the Co-Authored-By trailer of Task 1.
  </action>
  <verify>
    <automated>export LC_ALL=C; nei_norm() { perl -0777 -pe 's/\s+/ /g; s/^ //; s/ $//'; }; nei_sub() { P=$1 perl -0777 -pe 'for my $l (split /\n/, $ENV{P}) { my ($o, $n) = split /\t/, $l, 2; $n = "" unless defined $n; s/\Q$o\E/$n/g or die "guard: planned old text not found: $o\n"; }'; }; nei_guard() { O=$(git show "$BASE:$1") || return 1; test "$(printf '%s\n' "$O" | nei_norm | nei_sub "$3")" = "$(nei_norm < "$2")" || { echo "guard: $2 differs from $1 at the starting commit beyond its planned edits"; return 1; }; }; nei_width() { D=$(git diff -U0 -M "$BASE" -- "$@") || return 1; printf '%s\n' "$D" | awk '/^[+]/ && !/^[+][+][+] / && !/^[+]The sections between the GSD markers above / && length > 121 { print "line over 120 columns: " substr($0, 2); bad = 1 } END { exit bad }'; }; nei_links() { perl -ne 'while (/\]\((\.\.\/[^)#\s]+)/g) { unless (-e ".claude/$1") { print "missing link target: $1\n"; $bad = 1 } } END { exit($bad ? 1 : 0) }' .claude/CLAUDE.md; }; BASE=$(git log --format=%H -E --invert-grep --grep='^docs\(261216-nei\)' --grep='^fix\(261216-nei\)' -n 1) && test -n "$BASE" && NEI_T1=$'- Java Test Fixtures hold only test helpers that tests of other modules consume. Code that any `main` source set needs lives in `main` and is consumed with a plain project dependency, and a module whose only code is test fixtures is a design error. `checkTestFixtures` fails the build otherwise ([ADR-0010](../docs/adr/0010-test-levels-as-jvm-test-suites.md)).\t- Java Test Fixtures hold only test helpers that tests of other modules consume, and `checkTestFixtures` fails the build otherwise ([ADR-0010](../docs/adr/0010-test-levels-as-jvm-test-suites.md), amendment of 2026-12-05).\nShort rules for every session. Long procedures for rare situations live in the project skills, which Claude Code loads by their descriptions.\tShort rules that nearly every session needs. The routing of the knowledge reconciliation decides which rules belong here ([ADR-0032](../docs/adr/0032-knowledge-reconciliation-before-a-phase-ships.md)).' && NEI_T2=$'`main` ruleset, so every change, however small, goes through a pull request.\t`main` ruleset (GH-06), so every change, however small, goes through a pull request.\nKey Decisions that the generated sections do not state:\tKey Decisions and requirements that the generated sections do not state:\nTwo hooks in `.claude/settings.json` (ADR-0015) ask the author before an Edit, Write, MultiEdit or NotebookEdit of a governed path in the main checkout and in any worktree that is not an agent worktree (`.claude/worktrees/agent-<id>` on branch `agent-<id>` or `worktree-agent-<id>`). Inside an agent worktree the edit hook does not ask; the merge hook asks once, listing the governed files, before a Bash command whose `git merge` or `worktree.cleanup-wave` brings them into the main checkout or another worktree.\tTwo hooks in `.claude/settings.json` (ADR-0015) ask the author before a file-tool edit of a governed path anywhere but in an agent worktree (`.claude/worktrees/agent-<id>`), and once before the `git merge` or `worktree.cleanup-wave` that brings governed files out of one.\nRun `mise x -- scripts/lint.sh` after committing, and\tRun `mise x -- scripts/lint.sh` after committing (ADR-0036), and\nProject, Technology Stack, Conventions, Architecture, Project Skills, GSD Workflow Enforcement and Developer Profile sit between\tOnly `generate-claude-md` writes the text between\nmarkers and are written only by `generate-claude-md`.\tmarkers.\nDeveloper Profile stays GSD\'s placeholder, because a generated profile describes a person.\tDeveloper Profile stays GSD\'s placeholder.' && nei_guard .claude/CLAUDE.md .claude/CLAUDE.md "$NEI_T1"$'\n'"$NEI_T2" && nei_width .claude/CLAUDE.md && nei_links && mise x -- scripts/lint.sh claude-md link-cycles typos latin-script eol</automated>
    <!-- planned-text guard over Tasks 1 and 2, as the exit status [HEAD=1 EXPECT==0 @650839f6]; dry run in bash and zsh: fails on the tree after Task 1 alone, passes after both tasks and after a rewrap, fails after one other changed word -->
    <!-- added lines over 120 columns, the one-line Decision Precedence paragraph exempt by its first words [HEAD=0 EXPECT==0 @650839f6 GUARD MUTATION: the governed-paths bullet with its first two lines joined is reported, dry run] -->
    <!-- missing link targets [HEAD=0 EXPECT==0 @650839f6 GUARD MUTATION: a misspelled ADR-0032 slug is reported, dry run] -->
    <!-- lint steps, as the exit status [HEAD=0 EXPECT==0 @650839f6 GUARD MUTATION: the skill name in a code span makes link-cycles report 1 cycle, dry run on a scratch clone] -->
  </verify>
  <done>Decision Precedence introduces its list as Key Decisions and requirements; Agent Git Workflow cites GH-06; the
  bullet on governed paths keeps its title and the agent's instructions and leaves the hook mechanics to ADR-0015; the
  lint bullet cites ADR-0036; the bullet on generated sections drops the section list and the profile reason; the guard
  over both tasks, the width and link checks and the five lint steps pass; one `docs(261216-nei)` commit holds it.</done>
</task>

<task type="auto">
  <name>Task 3: Close both todos, note the further copy in the codebase map, and write the citation inventory</name>
  <files>.planning/todos/completed/2026-12-14-make-the-hand-written-claude-md-follow-adr-0029.md, .planning/todos/completed/2026-12-14-make-adr-0010-follow-adr-0029.md, .planning/todos/pending/2026-12-14-make-the-codebase-map-follow-adr-0029.md, .planning/quick/261216-nei-make-the-hand-written-part-of-claude-claude-md-follow-adr-00/261216-nei-SUMMARY.md</files>
  <read_first>
    - .planning/todos/pending/2026-12-14-make-the-hand-written-claude-md-follow-adr-0029.md
    - .planning/todos/pending/2026-12-14-make-adr-0010-follow-adr-0029.md
    - .planning/todos/pending/2026-12-14-make-the-codebase-map-follow-adr-0029.md
    - .planning/todos/completed/2026-12-14-make-adr-0004-follow-adr-0029.md, section "## Outcome" (the model)
    - .planning/quick/261216-anp-make-adr-0004-follow-adr-0029-todo-planning-todos-pending-20/261216-anp-SUMMARY.md (the model of a SUMMARY with a citation inventory and the review question)
  </read_first>
  <action>
1. Re-check the citations of the hand-written part. Run
   `git grep -n -e 'Build Rule' -e 'Working Rule' -e 'Decision Precedence' -e 'Agent Git Workflow' -e 'Generated sections' -e 'Governed paths ask' -e 'No deviation from GSD' -e 'No half measures' -- ':!.planning/quick' ':!.planning/phases' ':!.planning/quick-batches'`
   and confirm that every heading or bullet title these hits name occurs exactly once in `.claude/CLAUDE.md`
   (`grep -c -F`). Compare the hits with the list in the planning facts. A hit outside that list that cites a sentence
   this plan removed is a stop: report it and do not go on.
2. Confirm the line numbers of the further copy before writing them: `grep -n 'Test fixtures hold only test helpers' .planning/codebase/ARCHITECTURE.md`
   must print line 261, and `grep -n 'Java Test Fixtures hold only test helpers' .planning/codebase/CONVENTIONS.md` must
   print line 396 (the paragraph runs to line 398). When either differs, stop and report.
3. Move the two closed todos with plain git, each in its own Bash call:
   `git mv .planning/todos/pending/2026-12-14-make-the-hand-written-claude-md-follow-adr-0029.md .planning/todos/completed/2026-12-14-make-the-hand-written-claude-md-follow-adr-0029.md`
   and
   `git mv .planning/todos/pending/2026-12-14-make-adr-0010-follow-adr-0029.md .planning/todos/completed/2026-12-14-make-adr-0010-follow-adr-0029.md`.
4. With the Edit tool, append to the end of the completed CLAUDE.md todo a blank line, the heading "## Outcome", a blank
   line and this paragraph, wrapped by hand at 120 columns (the guard compares words, not line breaks):
   "2026-12-16, quick task 261216-nei: each rule of the hand-written part of `.claude/CLAUDE.md` that another artifact
   owns is now the short sentence a session needs plus a citation of its owner. The Build Rules bullet on test fixtures
   keeps one sentence with `checkTestFixtures` and links ADR-0010, amendment of 2026-12-05. The opening of Working Rules
   no longer restates the frequency rule and links ADR-0032, which names the `reconcile-knowledge` skill as the owner of
   the routing. The planning audit of the task found four more places in the same part and fixed them the same way: the
   hook mechanics in the bullet on governed paths now stay in ADR-0015, the list of sections and the reason for the
   placeholder profile in the bullet on generated sections stay in ADR-0028, the lint-before-push rule cites ADR-0036,
   and the pull-request rule at the top of Agent Git Workflow cites GH-06. The list in Decision Precedence now names
   requirements too, because its MapStruct bullet comes from `.planning/REQUIREMENTS.md`. The SUMMARY of the quick task
   lists every rule of the hand-written part with its owner."
5. With the Edit tool, append to the end of the completed ADR-0010 todo a blank line, "## Outcome", a blank line and:
   "2026-12-16, quick task 261216-nei did the Rule 2 item: the Build Rules bullet of `.claude/CLAUDE.md` on test fixtures
   is now one sentence, the rule a plan needs, with `checkTestFixtures` and a link to ADR-0010, amendment of 2026-12-05.
   ADR-0010 did not change. The copies in `.planning/codebase/CONVENTIONS.md` and `.planning/codebase/ARCHITECTURE.md`
   stay with the codebase-map todo. Quick task 261216-anq did the Rule 1 item, so the todo is closed."
6. With the Edit tool, append to the end of `.planning/todos/pending/2026-12-14-make-the-codebase-map-follow-adr-0029.md`
   a blank line, the heading "## A further copy (2026-12-16)", a blank line and:
   "Quick task 261216-nei found the test-fixtures rule of ADR-0010 restated in `.planning/codebase/ARCHITECTURE.md` too,
   in the bullet that starts "Test fixtures hold only test helpers (ADR-0010)." (line 261 on 2026-12-16). The copy in
   `.planning/codebase/CONVENTIONS.md` named above is at lines 396-398 now. The Build Rules of `.claude/CLAUDE.md` cite
   ADR-0010 and `checkTestFixtures` in one sentence, so this todo decides the side of the codebase map only."
   No other line of the three todos changes.
7. Commit with plain git, each command in its own Bash call: `git add .planning/todos`, then
   `git commit -m "docs(261216-nei): close the CLAUDE.md and ADR-0010 todos with their outcome"` with a body that names
   the two closed todos and the note in the codebase-map todo, and the Co-Authored-By trailer of Task 1. Then check with
   `git show --stat HEAD` that the commit holds the two renames and the codebase-map todo and nothing else.
8. Write `.planning/quick/261216-nei-make-the-hand-written-part-of-claude-claude-md-follow-adr-00/261216-nei-SUMMARY.md`
   from the GSD summary template, front matter `status: complete`, and leave it uncommitted. Besides the template's
   sections it has these second-level headings, each exactly once and written exactly like this: "## Citation
   inventory", "## ADR-0029 review question", "## Writing check", "## Notes for the orchestrator" and
   "## Verification". Under "## Citation inventory" put three third-level headings, "### Rules of the hand-written part
   and their owners" (the owner table of the planning facts, each row confirmed against the file and the owner, with the
   new line numbers), "### Citations of the hand-written part in other artifacts" (each hit of step 1 with the heading
   or title it names and the result of the count) and "### Copies left for other owners" (each copy of the planning
   facts with its owner: the codebase-map todo, sibling 261216-nee, sibling 261216-neg, and
   `.claude/skills/verify-touched-modules/SKILL.md:78` marked "No pending todo covers it. Flag for the orchestrator.").
   Under "## ADR-0029 review question" answer the three questions for the hand-written part as it is after the change:
   (1) one purpose, the short rules that every session of an agent in this repository needs, each with its owner, and
   one reason to change, a change of such a rule; (2) every rule is written only here or is the short form plus a
   citation of its owner, and the copies that other artifacts still hold are listed with their owners; (3) every link
   out (ADR-0010, ADR-0028, ADR-0029, ADR-0032, `.planning/PROJECT.md`, `.planning/REQUIREMENTS.md`, the
   `verify-touched-modules` skill) points to the owner of something the part uses, none points back, and the
   `link-cycles` step reports no cycle. Name any "no" as a finding with its owner. Under "## Writing check" apply the
   check of the `writing-for-readers` skill to the changed sentences of `.claude/CLAUDE.md` and the three appended
   notes, read as an agent at the start of a session and as a contributor who opens the todo, and record each answer;
   end with "The author alone confirms that the text is clear." Under "## Notes for the orchestrator" record that no
   file of this plan is governed, that sibling 261216-neg may regenerate the Project Skills table of `.claude/CLAUDE.md`
   in a separate hunk, so the `claude-md` step must pass on the merged tree, and the verify-touched-modules flag.
   Under "## Verification" list every command verbatim with its result and the commit it ran on.
  </action>
  <verify>
    <automated>export LC_ALL=C; nei_norm() { perl -0777 -pe 's/\s+/ /g; s/^ //; s/ $//'; }; nei_sub() { P=$1 perl -0777 -pe 'for my $l (split /\n/, $ENV{P}) { my ($o, $n) = split /\t/, $l, 2; $n = "" unless defined $n; s/\Q$o\E/$n/g or die "guard: planned old text not found: $o\n"; }'; }; nei_guard() { O=$(git show "$BASE:$1") || return 1; test "$(printf '%s\n' "$O" | nei_norm | nei_sub "$3")" = "$(nei_norm < "$2")" || { echo "guard: $2 differs from $1 at the starting commit beyond its planned edits"; return 1; }; }; nei_width() { D=$(git diff -U0 -M "$BASE" -- "$@") || return 1; printf '%s\n' "$D" | awk '/^[+]/ && !/^[+][+][+] / && !/^[+]The sections between the GSD markers above / && length > 121 { print "line over 120 columns: " substr($0, 2); bad = 1 } END { exit bad }'; }; nei_links() { perl -ne 'while (/\]\((\.\.\/[^)#\s]+)/g) { unless (-e ".claude/$1") { print "missing link target: $1\n"; $bad = 1 } } END { exit($bad ? 1 : 0) }' .claude/CLAUDE.md; }; BASE=$(git log --format=%H -E --invert-grep --grep='^docs\(261216-nei\)' --grep='^fix\(261216-nei\)' -n 1) && test -n "$BASE" && NEI_T1=$'- Java Test Fixtures hold only test helpers that tests of other modules consume. Code that any `main` source set needs lives in `main` and is consumed with a plain project dependency, and a module whose only code is test fixtures is a design error. `checkTestFixtures` fails the build otherwise ([ADR-0010](../docs/adr/0010-test-levels-as-jvm-test-suites.md)).\t- Java Test Fixtures hold only test helpers that tests of other modules consume, and `checkTestFixtures` fails the build otherwise ([ADR-0010](../docs/adr/0010-test-levels-as-jvm-test-suites.md), amendment of 2026-12-05).\nShort rules for every session. Long procedures for rare situations live in the project skills, which Claude Code loads by their descriptions.\tShort rules that nearly every session needs. The routing of the knowledge reconciliation decides which rules belong here ([ADR-0032](../docs/adr/0032-knowledge-reconciliation-before-a-phase-ships.md)).' && NEI_T2=$'`main` ruleset, so every change, however small, goes through a pull request.\t`main` ruleset (GH-06), so every change, however small, goes through a pull request.\nKey Decisions that the generated sections do not state:\tKey Decisions and requirements that the generated sections do not state:\nTwo hooks in `.claude/settings.json` (ADR-0015) ask the author before an Edit, Write, MultiEdit or NotebookEdit of a governed path in the main checkout and in any worktree that is not an agent worktree (`.claude/worktrees/agent-<id>` on branch `agent-<id>` or `worktree-agent-<id>`). Inside an agent worktree the edit hook does not ask; the merge hook asks once, listing the governed files, before a Bash command whose `git merge` or `worktree.cleanup-wave` brings them into the main checkout or another worktree.\tTwo hooks in `.claude/settings.json` (ADR-0015) ask the author before a file-tool edit of a governed path anywhere but in an agent worktree (`.claude/worktrees/agent-<id>`), and once before the `git merge` or `worktree.cleanup-wave` that brings governed files out of one.\nRun `mise x -- scripts/lint.sh` after committing, and\tRun `mise x -- scripts/lint.sh` after committing (ADR-0036), and\nProject, Technology Stack, Conventions, Architecture, Project Skills, GSD Workflow Enforcement and Developer Profile sit between\tOnly `generate-claude-md` writes the text between\nmarkers and are written only by `generate-claude-md`.\tmarkers.\nDeveloper Profile stays GSD\'s placeholder, because a generated profile describes a person.\tDeveloper Profile stays GSD\'s placeholder.' && NEI_TC=$'keeping the sentence a plan needs. Review the change with the review question of ADR-0029.\tkeeping the sentence a plan needs. Review the change with the review question of ADR-0029. ## Outcome 2026-12-16, quick task 261216-nei: each rule of the hand-written part of `.claude/CLAUDE.md` that another artifact owns is now the short sentence a session needs plus a citation of its owner. The Build Rules bullet on test fixtures keeps one sentence with `checkTestFixtures` and links ADR-0010, amendment of 2026-12-05. The opening of Working Rules no longer restates the frequency rule and links ADR-0032, which names the `reconcile-knowledge` skill as the owner of the routing. The planning audit of the task found four more places in the same part and fixed them the same way: the hook mechanics in the bullet on governed paths now stay in ADR-0015, the list of sections and the reason for the placeholder profile in the bullet on generated sections stay in ADR-0028, the lint-before-push rule cites ADR-0036, and the pull-request rule at the top of Agent Git Workflow cites GH-06. The list in Decision Precedence now names requirements too, because its MapStruct bullet comes from `.planning/REQUIREMENTS.md`. The SUMMARY of the quick task lists every rule of the hand-written part with its owner.' && NEI_T10=$'Only the Rule 2 item on the Build Rules of `.claude/CLAUDE.md` remains open.\tOnly the Rule 2 item on the Build Rules of `.claude/CLAUDE.md` remains open. ## Outcome 2026-12-16, quick task 261216-nei did the Rule 2 item: the Build Rules bullet of `.claude/CLAUDE.md` on test fixtures is now one sentence, the rule a plan needs, with `checkTestFixtures` and a link to ADR-0010, amendment of 2026-12-05. ADR-0010 did not change. The copies in `.planning/codebase/CONVENTIONS.md` and `.planning/codebase/ARCHITECTURE.md` stay with the codebase-map todo. Quick task 261216-anq did the Rule 1 item, so the todo is closed.' && NEI_TM=$'that names its owner). Review the change with the review question of ADR-0029.\tthat names its owner). Review the change with the review question of ADR-0029. ## A further copy (2026-12-16) Quick task 261216-nei found the test-fixtures rule of ADR-0010 restated in `.planning/codebase/ARCHITECTURE.md` too, in the bullet that starts "Test fixtures hold only test helpers (ADR-0010)." (line 261 on 2026-12-16). The copy in `.planning/codebase/CONVENTIONS.md` named above is at lines 396-398 now. The Build Rules of `.claude/CLAUDE.md` cite ADR-0010 and `checkTestFixtures` in one sentence, so this todo decides the side of the codebase map only.' && P=.planning/todos/pending && C=.planning/todos/completed && Q=.planning/quick/261216-nei-make-the-hand-written-part-of-claude-claude-md-follow-adr-00 && nei_guard .claude/CLAUDE.md .claude/CLAUDE.md "$NEI_T1"$'\n'"$NEI_T2" && nei_guard $P/2026-12-14-make-the-hand-written-claude-md-follow-adr-0029.md $C/2026-12-14-make-the-hand-written-claude-md-follow-adr-0029.md "$NEI_TC" && nei_guard $P/2026-12-14-make-adr-0010-follow-adr-0029.md $C/2026-12-14-make-adr-0010-follow-adr-0029.md "$NEI_T10" && nei_guard $P/2026-12-14-make-the-codebase-map-follow-adr-0029.md $P/2026-12-14-make-the-codebase-map-follow-adr-0029.md "$NEI_TM" && nei_width .claude/CLAUDE.md $P/2026-12-14-make-the-hand-written-claude-md-follow-adr-0029.md $C/2026-12-14-make-the-hand-written-claude-md-follow-adr-0029.md $P/2026-12-14-make-adr-0010-follow-adr-0029.md $C/2026-12-14-make-adr-0010-follow-adr-0029.md $P/2026-12-14-make-the-codebase-map-follow-adr-0029.md && nei_links && test ! -e $P/2026-12-14-make-the-hand-written-claude-md-follow-adr-0029.md && test ! -e $P/2026-12-14-make-adr-0010-follow-adr-0029.md && W=$(mktemp -d) && printf '%s\n' .claude/CLAUDE.md $P/2026-12-14-make-the-hand-written-claude-md-follow-adr-0029.md $C/2026-12-14-make-the-hand-written-claude-md-follow-adr-0029.md $P/2026-12-14-make-adr-0010-follow-adr-0029.md $C/2026-12-14-make-adr-0010-follow-adr-0029.md $P/2026-12-14-make-the-codebase-map-follow-adr-0029.md $Q/261216-nei-SUMMARY.md > "$W/ok" && CH=$(git diff --name-only "$BASE") && UT=$(git ls-files --others --exclude-standard) && printf '%s\n%s\n' "$CH" "$UT" | awk 'NR == FNR { ok[$0] = 1; next } $0 != "" && !($0 in ok) { print "changed outside the plan: " $0; bad = 1 } END { exit bad }' "$W/ok" - && LG=$(git log --format=%H -E --grep='^docs\(261216-nei\)' --grep='^fix\(261216-nei\)' "$BASE"..HEAD) && { test "$(printf '%s\n' "$LG" | sed '/^$/d' | wc -l | tr -d ' ')" -ge 3 || { echo 'gate: fewer than 3 commits of this plan'; false; }; } && mise x -- ./gradlew spotlessCheck --console=plain && mise x -- scripts/lint.sh</automated>
    <!-- planned-text guards over CLAUDE.md and the three todos, as the exit status [HEAD=1 EXPECT==0 @650839f6]; dry run on a scratch repository with three docs(261216-nei) commits, in bash and zsh -->
    <!-- added lines over 120 columns, renames detected so the old long line of the ADR-0010 todo is not counted [HEAD=0 EXPECT==0 @650839f6 GUARD MUTATION: the Outcome note of the ADR-0010 todo on one line is reported, dry run] -->
    <!-- pending copies of the two closed todos [HEAD=2 EXPECT==0 @650839f6] -->
    <!-- files changed or untracked outside files_modified [HEAD=0 EXPECT==0 @650839f6 GUARD MUTATION: a stray untracked file is reported, dry run] -->
    <!-- commits of this plan since the starting commit [HEAD=0 EXPECT>=3 @650839f6] -->
    <!-- spotlessCheck and the full lint, as the exit status [HEAD=0 EXPECT==0 @650839f6 GUARD MUTATION: the skill name in a code span makes the link-cycles step of the full lint report 1 cycle, dry run]; no Kotlin or Gradle file changes, so no Qodana run -->
    After writing the SUMMARY, check it: each of the lines "## Citation inventory", "### Rules of the hand-written part
    and their owners", "### Citations of the hand-written part in other artifacts", "### Copies left for other owners",
    "## ADR-0029 review question", "## Writing check", "## Notes for the orchestrator" and "## Verification" occurs
    exactly once (`grep -c -x -F` per line, EXPECT==1), its front matter holds `status: complete`, and its owner table has
    one row for each of the 27 rules of the planning facts.
  </verify>
  <done>Both todos sit in `.planning/todos/completed/` with their Outcome notes and their pending copies are gone; the
  codebase-map todo names the copy in ARCHITECTURE.md; one `docs(261216-nei)` commit holds the three todo files; the
  guards, the width, link, scope and commit-count checks, `spotlessCheck` and the full lint pass; the uncommitted SUMMARY
  holds the citation inventory, the review question, the writing check, the notes and the Verification list.</done>
</task>

</tasks>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| repository text to agent sessions | `.claude/CLAUDE.md` is loaded into every Claude Code session as instructions, so a lost instruction changes what every agent does |
| hand-written part to generated sections | The text between GSD markers belongs to the generator (ADR-0028); a hand edit there drifts from its source |
| citation to owner | A session follows a citation to the record that owns a rule; a wrong or missing target sends it nowhere |
| executor worktree to excluded paths | The task may not edit the generated sections, the codebase map, STATE.md, ADRs or another sibling's files |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-261216-nei-01 | Tampering | the agent instructions of the bullet on governed paths | medium | mitigate | The new bullet keeps the instructions word for word (file tools, literal manifest and refs, stop and report on a declined prompt, the orchestrator reads the governed diff); the planned-text guard fails on any other changed word; the hooks of ADR-0015 and `.claude/settings.json` do not change |
| T-261216-nei-02 | Tampering | generated sections of `.claude/CLAUDE.md` | low | mitigate | The `claude-md` lint step compares every generated section with the generator's output in Tasks 1-3, the deny hook refuses a file-tool edit inside the markers, and the guard covers the whole file |
| T-261216-nei-03 | Spoofing | citations to owners | low | mitigate | `nei_links` checks that every relative link of `.claude/CLAUDE.md` resolves; `link-cycles` proves the new ADR-0032 link adds no cycle; the plan forbids a skill-name or `docs/tooling.md` citation that would close one |
| T-261216-nei-04 | Repudiation | closed todos | low | mitigate | Each closed todo gets an Outcome note naming the task and what changed, the guards pin the notes, and the SUMMARY lists every rule with its owner and every copy left with its owner |
| T-261216-nei-05 | Elevation of privilege | excluded paths | low | mitigate | `files_modified` names only the planned files; Task 3's scope check fails on any changed or untracked file outside them |
| T-261216-nei-06 | Information disclosure | SUMMARY and todos | low | accept | They hold file paths, ADR and requirement IDs and gate results only; gitleaks runs in the pre-commit hook and the latin-script and typos steps in the lint |
| T-261216-nei-SC | Tampering | package installs | low | accept | No package is installed: Spotless and the lint tools run at the versions pinned in the catalog and `mise.toml` |
</threat_model>

<verification>
- Task gates: each task's automated verify passes on its commit; Task 3's on the final commit with the SUMMARY written.
- Content: the test-fixtures bullet and the Working Rules opening cite ADR-0010 and ADR-0032 instead of restating their
  rules; the bullets on governed paths and generated sections leave the mechanics and the reasons to ADR-0015 and
  ADR-0028; the lint bullet cites ADR-0036; Agent Git Workflow cites GH-06; Decision Precedence names requirements; the
  guards show that nothing else changed.
- Gates on the committed tree, per `verify-touched-modules`: `mise x -- ./gradlew spotlessCheck --console=plain` ends
  `BUILD SUCCESSFUL`; `mise x -- scripts/lint.sh` passes every step, the `claude-md` and `link-cycles` steps included.
  No Kotlin, Gradle, ADR or module file changes, so no module check, architecture suite, `checkAdrs` or Qodana run.
- Scope: only the files of `files_modified` change; the generated sections, `.planning/codebase/`, STATE.md, every ADR
  and every file of a sibling item are untouched.
</verification>

<success_criteria>
- A session that reads the hand-written part of `.claude/CLAUDE.md` gets each rule that another artifact owns as one
  short sentence and finds the owner through its citation; the rules the part owns read as before.
- The two todos are closed with their outcomes, and the further copy of the test-fixtures rule in the codebase map is
  recorded in the todo that owns it.
- The review question of ADR-0029 answers yes for the hand-written part, and every gate passes on the committed tree.
</success_criteria>

<output>
Create `.planning/quick/261216-nei-make-the-hand-written-part-of-claude-claude-md-follow-adr-00/261216-nei-SUMMARY.md` when done
</output>
