---
phase: quick-261226-ump
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - .claude/skills/contribute-to-gsd-core/SKILL.md
  - ~/.cache/gsd-7206/wt/tests/claude-md.test.cjs
  - ~/.cache/gsd-7206/wt/tests/map-codebase-instruction-refresh.test.cjs
  - ~/.cache/gsd-7206/wt/src/profile-output.cts
  - ~/.cache/gsd-7206/wt/src/shell-command-projection.cts
  - ~/.cache/gsd-7206/wt/docs/CONFIGURATION.md
  - ~/.cache/gsd-7206/wt/docs/features/configurable-claudemd-path.md
  - ~/.cache/gsd-7206/wt/docs/FEATURES.md
  - ~/.cache/gsd-7206/wt/.changeset/7206-claude-md-section-fingerprint.md
  - docs/upstream/0034-gsd-claude-md-section-fingerprint.md
  - .planning/notes/2026-12-20-full-work-plan-to-phase-4.md
autonomous: true
requirements: [UPS-01, UPS-03]

estimate:
  tokens: 70000
  raw_tokens: 140000
  tasks: 3
  confidence: high

must_haves:
  truths:
    - "`generate-claude-md` writes into the start marker of every managed section with one start and one end marker the fingerprint of the text that stands on disk between them"
    - "`--auto` regenerates a section whose text matches its fingerprint, also after its source or the assembly mode changed, and a second run changes no byte of it"
    - "`--auto` keeps a section whose text differs from its fingerprint byte for byte and names it as manually edited, a blank line added or removed included, unless it holds exactly the text GSD would write now"
    - "A section without a recognized fingerprint is judged as on `next`; an unedited one gets its fingerprint, and a skipped one gets none"
    - "Skipped and untouched sections and the text outside the markers stay byte for byte, beside a large regenerated section, in a file over 2 MiB and in a file with CRLF line endings"
    - "A run without `--auto` regenerates every section, as on `next`"
    - "When two branches regenerate the same section, `git merge` reports a conflict on its start marker alone; with either marker line kept, `--auto` lists nothing and writes the right fingerprint"
    - "The test commit fails 22 of the 93 tests of `tests/claude-md.test.cjs` and the code commit fails none; the one new test that passes on the base is marked `(control)`"
    - "The documentation, the changeset and the generated files describe the change, and `npm run lint:ci`, the changeset lint and the documentation lint pass on the last commit (the last two with a temporary number)"
    - "The full suite passed in the container on the last commit, in two halves"
    - "`contribute-to-gsd-core` names the newest `next` in its last-refresh note and holds what the reviews since the last refresh add"
    - "Every combination of fingerprint, source, text, file size, line endings and flag, and the merge of two branches, ran on the last commit against a build of its base, without a violation"
    - "UP-0034 holds the contract with its exception, the published comment that asks the maintainer for that exception, the answer as a gate of the publication, what changes when it is declined, the checks, the marked place for the reviews and the draft of the pull request in the enhancement template"
    - "This plan pushed, commented and edited nothing on GitHub; the comment of 2026-12-26 on #7206 was published before it ran"
  artifacts:
    - path: "~/.cache/gsd-7206/wt/src/profile-output.cts"
      provides: "readSection, sectionFingerprint and stampSection, and the decision of --auto"
      contains: "function sectionFingerprint("
    - path: "~/.cache/gsd-7206/wt/tests/claude-md.test.cjs"
      provides: "Every promise through the CLI, and two property tests"
      contains: "#7206: the start marker records a fingerprint of the section"
    - path: "~/.cache/gsd-7206/wt/.changeset/7206-claude-md-section-fingerprint.md"
      provides: "The changeset of the enhancement"
      contains: "pr: 0"
    - path: ".claude/skills/contribute-to-gsd-core/SKILL.md"
      provides: "The refreshed skill of the target"
      contains: "pullrequestreview-6513307949"
    - path: "docs/upstream/0034-gsd-claude-md-section-fingerprint.md"
      provides: "Contract, checks, the gate, the place for the reviews and the draft of the pull request"
      contains: "## Contract"
  key_links:
    - from: "~/.cache/gsd-7206/wt/src/profile-output.cts"
      to: "~/.cache/gsd-7206/wt/src/shell-command-projection.cts"
      via: "normalizeContent on each generated section, then platformWriteSync with verbatim: true, so the hashed text is the text on disk"
      pattern: "allowSpecialTarget: Boolean\\(options.output\\), verbatim: true"
    - from: "~/.cache/gsd-7206/wt/docs/features/configurable-claudemd-path.md"
      to: "~/.cache/gsd-7206/wt/docs/FEATURES.md"
      via: "npm run regen:derived"
      pattern: "REQ-CMDPATH-06"
---

<!-- planner-discipline-allow: /Users/ -->
<!-- planner-discipline-allow: ~/ -->
<!-- planner-discipline-allow: UP- -->
<!-- planner-discipline-allow: ADR- -->
<!-- planner-discipline-allow: github.com/ -->
<!-- planner-discipline-allow: gsd-core# -->
<!-- planner-discipline-allow: .planning -->
<!-- planner-discipline-allow: docs/upstream -->

<objective>
Let `generate-claude-md --auto` of GSD tell a section that GSD wrote from one that a person edited, by a fingerprint in
the start marker of each section, as the maintainer approved on open-gsd/gsd-core#7206. Bring the change to the point
where only the reviews, the maintainer's answer on one exception, the author's approval and the push are missing.

Purpose: today a section whose source changed looks the same as an edited one. `--auto` reports it as manually edited
and leaves its old text in place.

Output: the refreshed skill `contribute-to-gsd-core`, three commits on the branch `enhance/7206-section-fingerprint` of
a clone outside this repository, and UP-0034 with the contract and the draft of the pull request.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.claude/skills/contribute-to-gsd-core/SKILL.md
@.claude/skills/upstream-contribution/SKILL.md
@docs/upstream/0034-gsd-claude-md-section-fingerprint.md
</context>

<ground_rules>
**Names used below.** L is the checkout of this repository in which the plan runs, and every `<automated>` command
starts there. U is `/Users/afanasyev/.cache/gsd-7206/wt`, the worktree of the clone of open-gsd/gsd-core, clean at
`37980e4569c08d4f08e54a3e6187c053ea326340` with its `node_modules`. W is `/Users/afanasyev/.cache/gsd-7206/work`, a
directory for logs and extracted blocks; create it. PLAN is this file.

**Execution mode.** The orchestrating session runs this plan in L and edits U itself, one task after the other, as in
the quick task 261226-ise. When a write to U is refused, stop and report. Never work around it.

**Stop and report, never cut scope.** The design was carried out once in a throwaway clone during the planning, and the
same patches gave the numbers that the tasks name. When a patch does not apply, a number differs, a gate fails for a
reason that this plan does not name, or the work does not fit into your context, stop at the last commit and report what
you saw. Do not redesign, do not leave a step out, do not weaken a test, and do not call a partial result done.

**Nothing leaves this machine.** No `git push`, no `gh pr create`, `gh issue comment`, `gh pr comment`, `gh pr edit` or
any other write to GitHub. `git fetch` and GET requests are fine. The independent reviews (fact pass, Codex, reader
pass, CodeRabbit), the maintainer's answer to the comment that is already on #7206, the author's approval and the
publication follow this plan and are no part of it.

**Whose rules apply.** In U the rules of open-gsd/gsd-core win (ADR-0030, part Pull requests), so U gets no rule, record
ID or decision ID of this repository in code, comments, commits or documentation, no edit of `CHANGELOG.md` and no new
ADR file. In L the rules of this repository apply. Run each git command on its own there, without loops, chains or
redirects. Never use `git stash`.

**The exact texts** stand once, in `<blocks>`, each between two marker comments and inside a fence of five backticks.
Extract one with this function, and never retype it:

```bash
block() { awk -v n="$1" '$0 == "<!-- block:" n " -->" {f = 1; next} $0 == "<!-- /block:" n " -->" {f = 0} f && !/^`````/' "$PLAN"; }
```
</ground_rules>

<design>
The contract is the block `up0034-contract`. This part answers the design questions of the task, each with what the
planning saw when it ran the base and the changed build through the CLI.

**The mechanism.** A fingerprint is only worth something when it describes the text that is really on disk. Today
`generate-claude-md` assembles the file, and the write then changes blank lines in it, sometimes in the whole file. So
the change moves that step: each section that GSD writes is normalized on its own and put into the file, the fingerprint
is taken by reading the section back from the assembled file, and the file is written as it is, with the existing
`verbatim` option. From this follow both promises, the true fingerprint and the untouched rest of the file.

**The questions and their answers.**

- _Which bytes are hashed?_ The text between the markers with CRLF as LF, trimmed, with runs of empty lines as one, as
  the approved issue says. `sha256:` and 16 hexadecimal digits stand at the end of the start marker.
- _Can the comparison of #7040 stay?_ Yes, its body is untouched, and it is asked only about a section without a
  fingerprint. It gets one more text to compare with: the section as it is normalized on its own, which differs from the
  prediction when a source holds an unclosed code fence.
- _What does `current` mean?_ The section holds the text GSD would write now. It stays, and only its marker is
  written. With a fingerprint the rule of the fingerprint decides that, so a blank line more or less counts. Without one
  the comparison of #7040 decides, which ignores some blank lines.
- _What does a merge do?_ When two branches regenerate the same section, both record a new hash, so `git merge`
  reports a conflict on the marker line. On the base the same merge is clean when the changed lines of the text do not
  overlap. A person keeps one of the two marker lines, and neither fits the merged text. When an older release
  regenerated the section in one branch, the marker line conflicts as well, because that release removes the
  fingerprint. The merge is silent only when the common base had no fingerprint yet: one branch adds it, an older
  release regenerates the section in the other one, and the marker keeps a hash that does not fit.
- _A section that differs from its fingerprint but holds exactly the text GSD would write now?_ It is not listed, and
  its fingerprint is corrected. That is the state after such a merge: with either line kept, one run of `--auto` changed
  only the marker, and the next change of the source came through. Without this exception the section stays listed as
  edited, and only a run without `--auto` helps, which overwrites the sections that a person did edit. The exception
  goes beyond the approved text, which says "differs: keep and list". The session recommended it, the author accepted
  that on 2026-12-26, and the comment on #7206 asks the maintainer for it. The answer is a gate of the publication, and
  the block `up0034-pr` says what changes when it is declined; the planning ran that variant too.
- _A merged text that differs from it by a blank line only?_ `--auto` lists the section, by the approved rule. It
  takes two branches that each turn one of two neighbouring blocks into another kind, for example a list and the heading
  after it into two tables. In 158 random merges of changed bullets and headings the merged text was always the
  generated one.
- _A section that another writer re-spaced?_ Listed too. Prettier adds a blank line to the workflow section, and the
  base lists that section after it as well. `generate-claude-profile` and v1.26.0 left no section that was listed.
- _A reverted edit?_ The text matches again, so the section is unedited again.
- _The first `--auto` after the upgrade?_ In 90 random files it skipped the same sections as the base and changed no
  text; the others got their fingerprint, the skipped ones none. The next `--auto` regenerates a section whose blank
  lines differ from the spacing of today, as an earlier write into a changed file can leave them. That changed blank
  lines in 28 of the 90 files, once, and nothing after that. It follows from the approved text: a section that matches
  its fingerprint is only left alone when it holds the text GSD would write now.
- _An older release on a file with fingerprints?_ It finds the markers. It drops the attribute from a section that it
  replaces, and keeps it on one that it skips. When a source holds an unclosed code fence, it can report an unedited
  section as edited (23 of 90 random files with such fences, none of 50 without). It loses no text.
- _Link mode, a created file, an appended section, a target that is no Markdown, `/dev/stdout`?_ All go through the
  same two functions. The profile section has no source, is outside `--auto` and gets no fingerprint.
- _CRLF?_ On the base a run turns a CRLF file into LF. "Byte for byte" rules that out, so a file whose lines all end
  in CRLF is worked on as LF and written back as CRLF.
- _A forged fingerprint?_ Someone who edits the text and records its new hash loses the edit. The fingerprint finds
  accidental edits and is no protection.

**All combinations.** The block `probe.cjs` runs both builds in 240 combinations: fingerprint absent, matching,
different, malformed or doubled; source same or changed; text untouched, edited or without a blank line that the write
added; file below and above 2 MiB; LF and CRLF; with and without `--auto`. It also makes the merge above and resolves it
both ways. It checks the promises of the contract and found no violation on the commits of this plan; on the variant
without the exception it found the expected ones. Task 3 repeats it on the final commits.

**What a user sees who does nothing.** The start markers of an existing file change on its next write. Runs stop
changing blank lines and line endings outside what they regenerate. A section that `--auto` skips today stays without a
fingerprint until a run without `--auto` regenerates it. The second `--auto` can change blank lines in the sections of
such a file, once. A team meets the merge conflict described above.

**Left out, on purpose.** Keeping an edited section without `--auto` is a proposal of its own, by the ruling of
2026-12-15. `CONTEXT.md`, `docs/CLI-TOOLS.md` and the translations hold no sentence that the change makes wrong.
</design>

<planning_gates>
Outcomes of the planner detectors on 2026-12-26:

- API Coverage: `api-coverage.cjs --json` on this plan returned `detected: false`. No API is integrated: the change adds an attribute to a generated file, and GitHub is only read. No `COVERAGE.md` is needed.
- Assumption-Delta: `assumption-delta scan 261226-ump --json` returned `skipped: true` (`phase_unresolved`, a quick task has no phase in the roadmap). No singular-to-plural, required-to-optional or derived-to-chosen shift occurs: the fingerprint is an addition with the comparison of today as its fallback.
- Schema Push: no Payload, Prisma, Drizzle, Supabase or TypeORM file is in scope, so no schema push task is needed.
- Security: `<threat_model>` below, ASVS level 1, blocking on high.
- Package installs: none new. `npm ci` in the container installs the committed lock file, so the package-legitimacy gate
  has nothing to audit.
- Governed paths and hot files: the task touches none of `.claude/CLAUDE.md`, the ADRs, `ci.yml`, `scripts/doctor.sh`
  and `governance/governed-paths.txt`. The `description` of the skill stays, so `.claude/CLAUDE.md` needs no
  regeneration.
</planning_gates>

<tasks>

<task type="auto">
  <name>Task 1: Refresh the skill contribute-to-gsd-core against the newest next and the latest reviews</name>
  <files>.claude/skills/contribute-to-gsd-core/SKILL.md</files>
  <precondition>The pull request of the branch `gsd/phase-4-gsd-quick-validate`, the other lane that changes this skill, has merged: `gh pr list --head gsd/phase-4-gsd-quick-validate --state merged --json number,mergeCommit` lists it, and after `git fetch origin` in L `git merge-base --is-ancestor` finds its merge commit in `origin/main`.</precondition>
  <action>
    This task comes before the tracer, because the skill says how the work in U is done. Step 1 only reads and needs no precondition. When the precondition does not hold after it, do Tasks 2 and 3 completely, because nothing in them depends on the edit of the file, and check it again. When that pull request still has not merged when all the rest is done, stop and report that Task 1 is open from step 2 on. Do not edit the old version of the skill, and do not call the plan done.
    1. Create W. In U run `git fetch origin +next:refs/remotes/origin/next` and write the full hash of `origin/next` to the file `skill-next` in W, which belongs to this task alone. The planning read the rule files of the target up to fa024238b and the reviews of trek-e up to 2026-12-26, 15:50 UTC. One change concerns the skill: `npm run lint:ci` now ends with `npm run lint:installs`, which installs every runtime and needs `npm run build:lib` first (`CONTRIBUTING.md`, "Naming a command"), so correct what the section "Lint, for every change" says about its time and add that build. The rules on `gsd_run` calls in shipped workflows, new since #7727, need no sentence there, because `npm run lint:ci` reports each finding with its fix. Read what came after: `git log -p fa024238b..origin/next` for the rule files that the skill names, and his later reviews with GET requests. Follow a changed rule in this plan too, and stop when it contradicts the plan.
    2. In L merge `origin/main` into the branch. The branch holds the directory of this quick task and, when Task 3 came first, UP-0034 and one heading of the work plan. The other lane changed other lines, so no conflict is expected; one is a reason to stop.
    3. In the skill set the line `Last refresh` to the day, the hash of the file `skill-next` in W and the day of the latest review that you read. In the section "Lint, for every change" replace the bullet on `tests/fixtures/compact-content-benchmark-baseline.json` with the block `skill-benchmark`. In the section "The full test suite, for the commit that goes to review" insert the block `skill-halves` as a paragraph of its own after the paragraph that starts with "It takes about half an hour." Correct every other sentence that step 1 made wrong.
    4. Run the verify commands and commit the file with the block `commit-skill`.
  </action>
  <verify>
    <automated>test "$(grep -c 'pullrequestreview-6513307949' .claude/skills/contribute-to-gsd-core/SKILL.md)" -eq 1 && grep -q "against .$(cat /Users/afanasyev/.cache/gsd-7206/work/skill-next)" .claude/skills/contribute-to-gsd-core/SKILL.md</automated>
    <!-- grep -c 'pullrequestreview-6513307949' .claude/skills/contribute-to-gsd-core/SKILL.md  [HEAD=0 EXPECT==1]; no hash after 215c72acd stands in the skill at HEAD -->
    <automated>mise x -- scripts/lint.sh --skip shell-tests-and-isolation</automated>
  </verify>
  <done>The skill names the `next` that step 1 read, says that the benchmark check has to be read and not only run, and says how the suite runs in two halves. It is committed on the branch of L on top of the merged `origin/main`.</done>
</task>

<task type="tracer">
  <name>Task 2: Record the fingerprint and let --auto read it, from the CLI to the file on disk, tests first, then the documentation</name>
  <files>~/.cache/gsd-7206/wt/tests/claude-md.test.cjs, ~/.cache/gsd-7206/wt/tests/map-codebase-instruction-refresh.test.cjs, ~/.cache/gsd-7206/wt/src/profile-output.cts, ~/.cache/gsd-7206/wt/src/shell-command-projection.cts, ~/.cache/gsd-7206/wt/docs/CONFIGURATION.md, ~/.cache/gsd-7206/wt/docs/features/configurable-claudemd-path.md, ~/.cache/gsd-7206/wt/docs/FEATURES.md, ~/.cache/gsd-7206/wt/.changeset/7206-claude-md-section-fingerprint.md</files>
  <precondition>U is clean, on its branch `enhance/7206-section-fingerprint` and at 37980e456.</precondition>
  <reversibility rating="costly">The way the hash is taken stands in the files of users once it is released; another way would report their sections as edited until a run without `--auto`. The approved issue settled it, and one test pins a literal value.</reversibility>
  <behavior>
    - A created file has the fingerprint of the text on disk in all six start markers, and none in the profile marker.
    - `--auto` regenerates an unedited section after its source changed and after a switch to link mode, and a second run changes nothing.
    - `--auto` keeps an edited section, the marker included, and names it; also when its text is one that GSD once wrote.
    - Line endings, runs of empty lines and white space at both ends of a section are no edit.
    - A wrong fingerprint on exactly the text GSD would write now, the state after a resolved merge conflict, is no edit and is corrected.
    - A blank line that the write added and a person removed is an edit in a section with a fingerprint, also when the source did not change.
    - A run without `--auto` regenerates an edited section and records its new fingerprint.
    - `--auto` on a file from an earlier version skips what it skips today, adds fingerprints to the other sections and changes no other byte.
    - A fingerprint with a digit too few, capital letters, another name or text after it counts as none.
    - Regenerating 410 headings, or a section in a file over 2 MiB, leaves every other byte alone, with and without `--auto`.
    - A CRLF file stays a CRLF file.
    - Property: over random sources that change, `--auto` skips exactly the edited section, and a second run changes nothing.
    - Property: whatever marker text the sources hold, a section has a fingerprint only when the file holds exactly its start marker and then its end marker.
  </behavior>
  <action>
    1. In U run `git fetch origin +next:refs/remotes/origin/next`. The patches are made for fa024238b, the newest `next` of 2026-12-27, which holds v1.26.0 and #7727. When `git diff --quiet fa024238b origin/next --` with the seven existing files of this task exits with 0, fast-forward the branch to `origin/next`, so that every run below is a run of the final commits. Otherwise fast-forward it to fa024238b, and step 5 moves it on. Run `npm ci`, because the lock file changed after 37980e456.
    2. Extract the block `tests.patch` into W and apply it in U with `git apply --unidiff-zero`. Commit both files with the block `commit-tests`. A separate failing commit first is the practice of the target (`docs/contributor-standards.md`, "TDD discipline"). Run `npm run build:lib`. Write to `red.txt` in W first the subject of the commit (`git log -1 --format=%s`) and then the output of `node --test --test-reporter=tap tests/claude-md.test.cjs` with standard input from `/dev/null`. Expected: 93 tests, 22 of them fail, and the one whose name starts with `(control)` passes. `tests/map-codebase-instruction-refresh.test.cjs` passes with 19 of 19.
    3. Extract the block `code.patch` into W, apply it the same way and read the diff once against `<design>`. Commit both source files with the block `commit-code`. Run `npm run build:lib` and write `green.txt` in the same way. Expected: 93 tests, none fails.
    4. Extract and apply the block `docs.patch`. Run `npm run regen:derived`; it changes nothing beyond the patch, which already holds the generated `docs/FEATURES.md`. `git status` lists the four files of the patch. Commit them with the block `commit-docs`.
    5. Only when step 1 stopped at fa024238b: rebase the branch onto `origin/next`. In a conflict in the generated `docs/FEATURES.md` take the side of `next` and go on; a conflict in any other file is a reason to stop and report. Run `npm ci` when the lock file changed, then `npm run regen:derived`, and fold what changed into the documentation commit, which nobody has seen yet. Then repeat the two runs on the new test commit and the new code commit into `red-next.txt` and `green-next.txt`. 22 tests fail on the first and none on the second; the number of tests can grow with `next`, and the new number then replaces 93 in UP-0034.
  </action>
  <verify>
    <automated>cd /Users/afanasyev/.cache/gsd-7206/work && grep -xF "$(git -C ../wt log -1 --format=%s HEAD~2)" red.txt && grep -x '# tests 93' red.txt && grep -x '# fail 22' red.txt && grep -xF "$(git -C ../wt log -1 --format=%s HEAD~1)" green.txt && grep -x '# tests 93' green.txt && grep -x '# fail 0' green.txt</automated>
    <!-- red.txt and green.txt do not exist before this task -->
    <automated>cd /Users/afanasyev/.cache/gsd-7206/wt && npm run build:lib && node --test tests/claude-md.test.cjs tests/claude-md-path.test.cjs tests/profile-output.test.cjs tests/map-codebase-instruction-refresh.test.cjs < /dev/null</automated>
    <automated>cd /Users/afanasyev/.cache/gsd-7206/wt && test -z "$(git status --porcelain)" && test "$(git rev-list --count origin/next..HEAD)" -eq 3</automated>
    <!-- git rev-list --count origin/next..HEAD in U  [HEAD=0 EXPECT==3] -->
  </verify>
  <done>Three commits stand on `next` as fetched in step 1. The test commit fails 22 of 93 tests, the code commit none, and every row of the behavior list holds through the CLI.</done>
</task>

<task type="auto">
  <name>Task 3: Pass every check of the target, and write the contract and the pull request draft into UP-0034</name>
  <files>docs/upstream/0034-gsd-claude-md-section-fingerprint.md, .planning/notes/2026-12-20-full-work-plan-to-phase-4.md</files>
  <precondition>`docker info` answers, and U is clean with the three commits of Task 2.</precondition>
  <action>
    1. **The suite.** Extract the block `suite.sh` into W. Start it twice in the background mode of the shell tool, as `bash suite.sh 1/2 0-4` with its output in `suite-1.result` and as `bash suite.sh 2/2 5-9` with its output in `suite-2.result`, both in W. The container clones the last commit, so nothing that runs in U disturbs it, but the commits of U must not change from now on. In the last task of this kind the tests of each half ran for 18 to 20 minutes, after the installation.
    2. **The lints**, at the same time. In U run `npm run lint:ci`, which has to exit with 0 and took two to three minutes in the planning, and `node scripts/benchmark-compact-content.cjs --check`, which has to print "up to date"; its exit status says nothing. The changeset lint and the documentation lint refuse `pr: 0`, and the number exists only once the pull request is open. So write 7206 into the changeset for a moment, run both with `GITHUB_BASE_REF=next` as the skill says, see both pass, and restore the file with `git checkout`.
    3. **The combinations and the merge**, also at the same time. Extract the block `probe.cjs` into W. Build the base next to it: clone the common git directory of U into `base` in W, check out the merge base of `HEAD` and `origin/next`, and run `npm ci` and `npm run build:lib`. U still holds the build of its last commit from Task 2. Write to `probe.result` in W first the line `head` with the full hash of the last commit of U, and then the output of `node probe.cjs` with the `gsd-core/bin/gsd-tools.cjs` of the base and that of U as its two arguments. It took three to four minutes in the planning. Its last line has to be `violations 0`.
    4. **The overlap.** In U run `git fetch origin refs/pull/7127/head` and `git merge-tree --write-tree --name-only HEAD FETCH_HEAD`. The planning saw conflicts in `docs/CONFIGURATION.md`, `docs/FEATURES.md`, `docs/features/configurable-claudemd-path.md` and `src/profile-output.cts`. Write what you see into the block's paragraph on the overlap when it differs. When #7127 has merged, Task 2 already met it: then drop the paragraph and the point of the draft on it.
    5. **UP-0034.** Set `updated` to the day. Insert the block `up0034-contract` right before the heading "Upstream issue draft". Append the blocks `up0034-comment` and `up0034-pr`, in this order, at the end of the file. When the maintainer has answered by then, record the answer after the comment, and take the step of "What is left" that it asks for before the checks run. The status stays `reported`. Fill these names in angle brackets: `DAY` is the day in the form 2026-12-27; `BASE` is the merge base with `next` in full; `TEST_COMMIT`, `CODE_COMMIT` and `DOCS_COMMIT` are the three commits with ten characters; `HEAD_7127` is the head of #7127 with ten characters; and after step 7 `SUITE` is "N tests, N passed, 0 failed, N skipped" and `SUITE_SHORT` is "N tests passed, none failed, N were skipped", the sums of both halves. `ANSWER` stays: it waits for the maintainer.
    6. **The work plan.** Replace the heading line of unit UG2 with the block `note-ug2`, with its `DAY` filled. Its row "The keep-on-mismatch proposal" in the waits stays, and so does the pending todo, which closes when the pull request is published.
    7. **The result of the suite.** Wait for both background commands with the report of the shell tool. Each result has to say `exit 0` and `fail 0`. When only tests of `tests/stall-leftovers.test.cjs` fail, which is unstable on busy processors (UP-0036), run that half again alone. For another failing test run its file alone in the same container setup at the last commit and at the merge base, and then repeat its half once. When it fails again, stop and report.
    8. Run `mise x -- ./gradlew spotlessApply`; it pads the tables of the record. Then run the verify commands and commit both files with the block `commit-records`. The hook may format again; commit what it leaves.
  </action>
  <verify>
    <automated>test "$(grep -c '^## Contract$' docs/upstream/0034-gsd-claude-md-section-fingerprint.md)" -eq 1 && ! grep -nE '<(DAY|BASE|TEST_COMMIT|CODE_COMMIT|DOCS_COMMIT|HEAD_7127|SUITE|SUITE_SHORT)>' docs/upstream/0034-gsd-claude-md-section-fingerprint.md .planning/notes/2026-12-20-full-work-plan-to-phase-4.md</automated>
    <!-- grep -c '^## Contract$' docs/upstream/0034-gsd-claude-md-section-fingerprint.md  [HEAD=0 EXPECT==1] -->
    <automated>for i in 1 2; do grep -x 'exit 0' /Users/afanasyev/.cache/gsd-7206/work/suite-$i.result && grep -x 'fail 0' /Users/afanasyev/.cache/gsd-7206/work/suite-$i.result && grep -x "head $(git -C /Users/afanasyev/.cache/gsd-7206/wt rev-parse HEAD) shard $i/2" /Users/afanasyev/.cache/gsd-7206/work/suite-$i.result || exit 1; done</automated>
    <automated>cd /Users/afanasyev/.cache/gsd-7206/work && grep -x "head $(git -C /Users/afanasyev/.cache/gsd-7206/wt rev-parse HEAD)" probe.result && grep -x 'combinations 240' probe.result && grep -x 'merges 3' probe.result && grep -x 'violations 0' probe.result</automated>
    <!-- suite-1.result, suite-2.result and probe.result do not exist before this task -->
    <automated>mise x -- scripts/lint.sh --skip shell-tests-and-isolation</automated>
    <automated>mise x -- ./gradlew spotlessCheck checkUpstreamRecords --console=plain</automated>
  </verify>
  <done>Every lint, the probe and both halves of the suite passed on the last commit of U. UP-0034 holds the contract, the checks with their numbers, the gate, the place for the reviews and the draft of the pull request, unit UG2 says what comes next, and both are committed on the branch of L.</done>
</task>

</tasks>

<rule_owners>
Who owns each rule that this plan touches:

- The fingerprint, when it is written and what it decides: `src/profile-output.cts` of the target. For users: the row
  `claude_md_path` of its `docs/CONFIGURATION.md`.
- The spacing of Markdown: `normalizeContent` in `src/shell-command-projection.cts` of the target.
- Publication, contract and rules in an upstream project: ADR-0030. The steps: the skill `upstream-contribution`. The
  target: the skill `contribute-to-gsd-core`.
- Form of a record: ADR-0013. Texts for readers: the skill `writing-for-readers`. Triage of findings on texts: ADR-0044.
- Where the hand text of this repository stands in `.claude/CLAUDE.md`: ADR-0028. The change does not touch it.

The review questions of ADR-0029, section Confirmation, for each artifact:

| Artifact | One purpose | Written only here | Links to owners, no ring | Name |
| --- | --- | --- | --- | --- |
| `readSection` | Finds a section that can have a fingerprint | The rule which marker pair a fingerprint needs stands only here, for writing and for reading one. `updateSection` and `classifyAutoSection` find their markers in their own way, as before | Uses nothing | Says what it returns |
| `sectionFingerprint` | Hashes a section text | Yes; writing and checking both call it | Uses nothing | Says what it returns |
| `stampSection` | Writes the attribute into the marker | Yes | Uses the two above | Says what it does |
| `sectionBody` | Says which body a section gets, link or text | Yes; `buildSectionContent` and `--auto` both call it, where the base wrote the rule twice | Uses the configuration | Says what it returns |
| `classifyByFingerprint` | Judges a section with a fingerprint | Yes; it reads the attribute that `stampSection` writes, right after it | Uses `sectionFingerprint` | Says what it does |
| `classifyAutoSection` | Judges a section without a fingerprint | Unchanged | Uses the write's normalizer, as before | Unchanged |
| `tests/claude-md.test.cjs` | Tests the generated file | The digest is taken from the file on disk, not from the generator | None | Unchanged |
| The row `claude_md_path` | Explains the file and `--auto` to users | Yes; REQ-CMDPATH-06 names the promise in one sentence | To the issue | Unchanged |
| `contribute-to-gsd-core` | What work in gsd-core needs | The additions cite the review or the record that owns them | To the target and UP-0036 | Unchanged |
| UP-0034 | One upstream case | Yes; the work plan cites it | To the target only | Unchanged |
| Unit UG2 of the work plan | The state of one unit | The contract and the draft stay in UP-0034 | To UP-0034 | Unchanged |
</rule_owners>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| `CLAUDE.md` and the source documents to the parser | people, agents and tools write both, and either can hold marker text |
| the generator to a file with a person's text | a wrong decision overwrites that text |
| this machine to GitHub | commits, records and texts could leave before the author approves them |
| local cache to committed records | private paths could enter a public file |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-ump-01 | Tampering | `--auto` in `src/profile-output.cts` | high | mitigate | A section that differs from its fingerprint is kept byte for byte, and a skipped one never gets a fingerprint; tests and a property over random sources |
| T-ump-02 | Tampering | the write of the whole file | high | mitigate | Only regenerated sections are normalized, and the file is written verbatim; tests compare every other byte beside 410 headings, above 2 MiB and with CRLF |
| T-ump-03 | Spoofing | marker text in a source or in hand text | medium | mitigate | `readSection` accepts exactly one start marker followed by one end marker; every other section behaves as today; property test over random marker text |
| T-ump-04 | Spoofing | a forged fingerprint | low | accept | Whoever can write the marker can write the text; the contract says that the fingerprint finds accidental edits only |
| T-ump-05 | Denial of service | parsing a large file | low | mitigate | The reader works with `indexOf` and `split`, and each regular expression is linear; the test above 2 MiB runs in about a second |
| T-ump-06 | Information disclosure | push, pull request or comment before the approval | high | mitigate | No write to GitHub in any task; the ground rules forbid it, and the steps in UP-0034 wait for the author and for the maintainer's answer |
| T-ump-07 | Information disclosure | UP-0034 | low | mitigate | The blocks hold no local path of the cache |
| T-ump-08 | Tampering | the patches at another base | medium | mitigate | They are applied where their files are as in fa024238b, and moved by a rebase; expected file lists and test counts stop a silent misapplication |
| T-ump-SC | Tampering | npm installs | high | mitigate | No new package; `npm ci` in the container installs the committed lock file, and no `package.json` or lock file changes |
</threat_model>

<verification>
- The verify commands of the three tasks pass, those of Task 3 on the last commit of L.
- In U, `git log --format=%s origin/next..HEAD` prints the documentation, the code and the test commit, and
  `git diff --name-only origin/next...HEAD` lists the eight files of the change and nothing else.
- `git ls-remote fork 'refs/heads/enhance/7206*'` in U prints nothing: the branch exists only locally.
- `git diff --name-only origin/main...HEAD` in L lists the skill, UP-0034, the work plan and the directory of this
  quick task.
- The SUMMARY holds: the hash of `next`, the three commits of U, the counts of the RED and the GREEN run, the results
  of the lints and the probe and the sums of the suite, the places in UP-0034 that wait for the reviews, the maintainer
  and the author, and every sentence that differs from the blocks of this plan with the reason.
</verification>

<success_criteria>
- After a source changed, a person who runs `--auto` gets the new text in every section that nobody edited, keeps the
  others, and can trust the list of edited sections.
- The orchestrating session can start the reviews from UP-0034 alone and knows what to do for either answer on #7206.
  After the answer and the author's approval it only has to push, open the pull request and write its number into the
  changeset.
- An agent that starts the next change for gsd-core meets the refreshed skill.
</success_criteria>

<blocks>
Each block is extracted with `block <name>` from `<ground_rules>`. The patches have no context lines, so they apply only
where their files are as in fa024238b, and with `--unidiff-zero`.

**skill-benchmark** (Task 1, step 3)

<!-- block:skill-benchmark -->
`````markdown
- `tests/fixtures/compact-content-benchmark-baseline.json`, which `npm run lint:ci` does not check either:
  `node scripts/benchmark-compact-content.cjs --check`, and `--write` when it reports a drift. The check "exits 0 even
  when the file is out of date, so read the output"
  ([open-gsd/gsd-core#5635](https://github.com/open-gsd/gsd-core/pull/5635#pullrequestreview-6513307949)).
`````
<!-- /block:skill-benchmark -->

**skill-halves** (Task 1, step 3)

<!-- block:skill-halves -->
`````markdown
Two halves side by side took about half the time on 2026-12-26: `npm test -- --shard 1/2` in one container and
`npm test -- --shard 2/2` in another, each with its own half of the processors (`--cpuset-cpus`). When a test of
`tests/stall-leftovers.test.cjs` fails that way, run its half again alone, because that test is unstable on busy
processors (UP-0036, 2026-12-26).
`````
<!-- /block:skill-halves -->

**commit-skill** (Task 1, step 4)

<!-- block:commit-skill -->
`````text
docs(skills): refresh the skill for gsd-core against the newest next

Co-Authored-By: Claude Opus 5.6 <noreply@anthropic.com>
`````
<!-- /block:commit-skill -->

**tests.patch** (Task 2, step 1)

<!-- block:tests.patch -->
`````diff
diff --git a/tests/claude-md.test.cjs b/tests/claude-md.test.cjs
--- a/tests/claude-md.test.cjs
+++ b/tests/claude-md.test.cjs
@@ -17,0 +18 @@ const assert = require('node:assert/strict');
+const crypto = require('crypto');
@@ -410 +411 @@ describe('generate-claude-md --auto keeps only sections edited by hand (#7040)',
-  function generate(dir, flags = '') {
+  function generateStamped(dir, flags = '') {
@@ -415,0 +417,11 @@ describe('generate-claude-md --auto keeps only sections edited by hand (#7040)',
+  const withoutFingerprints = (content) => content.replace(/ sha256:[0-9a-f]{16} -->/g, ' -->');
+
+  // The #7040 and #7219 tests pin how --auto compares a section without a fingerprint, so the
+  // file loses the fingerprints of #7206 after every run, as if an earlier version wrote it.
+  function generate(dir, flags = '') {
+    const result = generateStamped(dir, flags);
+    const file = result.claude_md_path;
+    fs.writeFileSync(file, withoutFingerprints(fs.readFileSync(file, 'utf-8')));
+    return result;
+  }
+
@@ -467 +479 @@ describe('generate-claude-md --auto keeps only sections edited by hand (#7040)',
-  function plainRunOfCopy(dir) {
+  function plainRunOfCopy(dir, run = generate) {
@@ -471 +483 @@ describe('generate-claude-md --auto keeps only sections edited by hand (#7040)',
-      const result = generate(copy);
+      const result = run(copy);
@@ -833,0 +846,191 @@ describe('generate-claude-md --auto keeps only sections edited by hand (#7040)',
+  describe('#7206: the start marker records a fingerprint of the section', () => {
+    const SECTIONS = ['project', 'stack', 'conventions', 'architecture', 'skills', 'workflow'];
+    const startTag = (content, name) => content.match(new RegExp(`<!-- GSD:${name}-start.*?-->`))[0];
+    const setAttribute = (dir, name, attribute) => fs.writeFileSync(claudePath(dir), readClaude(dir)
+      .replace(startTag(readClaude(dir), name), (tag) => withoutFingerprints(tag).replace(' -->', `${attribute} -->`)));
+    const NEWER_STACK = `${ISSUE_STACK}\n## Tests\n- JUnit 6\n`;
+
+    // The digest is taken here from the text on disk, not from the generator (fixture provenance, #2371).
+    function digest(content, name) {
+      const text = sectionBody(content, name).replace(/\r\n/g, '\n').trim().replace(/\n\n\n+/g, '\n\n');
+      return crypto.createHash('sha256').update(text).digest('hex').slice(0, 16);
+    }
+    function assertStamped(content, names = SECTIONS) {
+      for (const name of names) {
+        assert.ok(startTag(content, name).endsWith(` sha256:${digest(content, name)} -->`), `${startTag(content, name)}, text ${digest(content, name)}`);
+      }
+    }
+
+    test('a created file holds the fingerprint of each managed section', () => {
+      generateStamped(tmpDir);
+      const content = readClaude(tmpDir);
+      assertStamped(content);
+      // Pinned: another way to take the fingerprint would report the sections of every existing file as edited.
+      assert.strictEqual(startTag(content, 'stack'), '<!-- GSD:stack-start source:STACK.md sha256:18809012190f401f -->');
+      assert.ok(content.includes('<!-- GSD:profile-start -->'));
+    });
+
+    test('--auto regenerates an unedited section whose source changed', () => {
+      writeSources(tmpDir);
+      generateStamped(tmpDir);
+      writePlanning(tmpDir, 'codebase/STACK.md', NEWER_STACK);
+      const expected = plainRunOfCopy(tmpDir, generateStamped).content;
+      assert.deepStrictEqual(generateStamped(tmpDir, '--auto').sections_skipped, []);
+      const content = readClaude(tmpDir);
+      assert.ok(content.includes('- JUnit 6'));
+      assert.strictEqual(content, expected);
+      assertStamped(content);
+      assert.deepStrictEqual(generateStamped(tmpDir, '--auto').sections_skipped, []);
+      assert.strictEqual(readClaude(tmpDir), content);
+    });
+
+    for (const [label, change] of [
+      ['line endings', (body) => body.replace(/\n/g, '\r\n')],
+      ['runs of empty lines', (body) => body.replace(/\n\n/g, '\n\n\n\n')],
+      ['white space at the start and end', (body) => `  \n${body}\n \n`],
+    ]) {
+      test(`${label} do not count as an edit`, () => {
+        writeSources(tmpDir);
+        generateStamped(tmpDir);
+        editSection(tmpDir, 'stack', change);
+        writePlanning(tmpDir, 'codebase/STACK.md', NEWER_STACK);
+        assert.deepStrictEqual(generateStamped(tmpDir, '--auto').sections_skipped, []);
+        assert.ok(readClaude(tmpDir).includes('- JUnit 6'));
+      });
+    }
+
+    test('--auto applies a switch to link mode to an unedited section', () => {
+      writeSources(tmpDir);
+      generateStamped(tmpDir);
+      useLinkMode(tmpDir);
+      assert.deepStrictEqual(generateStamped(tmpDir, '--auto').sections_skipped, []);
+      assert.ok(!sectionBody(readClaude(tmpDir), 'stack').includes('- Kotlin 2.4'));
+      assertStamped(readClaude(tmpDir));
+    });
+
+    test('(control) --auto keeps and names an edited section whose source changed', () => {
+      writeSources(tmpDir);
+      generateStamped(tmpDir);
+      editSection(tmpDir, 'stack', (body) => body.replace('- Kotlin 2.4\n', '- Kotlin 2.4\n- hand edit 7206\n'));
+      writePlanning(tmpDir, 'codebase/STACK.md', NEWER_STACK);
+      const edited = readClaude(tmpDir);
+      const auto = generateStamped(tmpDir, '--auto');
+      assert.deepStrictEqual(auto.sections_skipped, ['stack']);
+      assert.ok(auto.message.includes('Skipped (manually edited): stack.'), auto.message);
+      assert.strictEqual(readClaude(tmpDir), edited);
+    });
+
+    test('--auto keeps an edited section even when its text is one that GSD once wrote', () => {
+      generateStamped(tmpDir);
+      const fallback = sectionBody(readClaude(tmpDir), 'stack');
+      writePlanning(tmpDir, 'codebase/STACK.md', ISSUE_STACK);
+      generateStamped(tmpDir);
+      editSection(tmpDir, 'stack', () => fallback);
+      const edited = readClaude(tmpDir);
+      assert.deepStrictEqual(generateStamped(tmpDir, '--auto').sections_skipped, ['stack']);
+      assert.strictEqual(readClaude(tmpDir), edited);
+    });
+
+    test('a wrong fingerprint on the text GSD would write now is no hand edit', () => {
+      // Two branches that both regenerated the section conflict on this line, and the merged text gets one of the two.
+      writeSources(tmpDir);
+      generateStamped(tmpDir);
+      const content = readClaude(tmpDir);
+      setAttribute(tmpDir, 'stack', ' sha256:0123456789abcdef');
+      assert.notStrictEqual(readClaude(tmpDir), content);
+      assert.deepStrictEqual(generateStamped(tmpDir, '--auto').sections_skipped, []);
+      assert.strictEqual(readClaude(tmpDir), content);
+    });
+
+    test('a blank line that the write added and a person removed counts as an edit', () => {
+      writeSources(tmpDir);
+      generateStamped(tmpDir);
+      editSection(tmpDir, 'stack', (body) => body.replace('\n\n- Kotlin 2.4\n', '\n- Kotlin 2.4\n'));
+      const edited = readClaude(tmpDir);
+      assert.deepStrictEqual(generateStamped(tmpDir, '--auto').sections_skipped, ['stack']);
+      assert.strictEqual(readClaude(tmpDir), edited);
+    });
+
+    test('a run without --auto regenerates an edited section and records its fingerprint', () => {
+      writeSources(tmpDir);
+      generateStamped(tmpDir);
+      const content = readClaude(tmpDir);
+      editSection(tmpDir, 'stack', (body) => body.replace('- Kotlin 2.4\n', '- Kotlin 2.4\n- hand edit 7206\n'));
+      assert.deepStrictEqual(generateStamped(tmpDir).sections_skipped, []);
+      assert.strictEqual(readClaude(tmpDir), content);
+      assertStamped(content);
+    });
+
+    test('--auto adds the fingerprint to the unedited sections of a file from an earlier version', () => {
+      writeSources(tmpDir);
+      generate(tmpDir);
+      editSection(tmpDir, 'conventions', (body) => body.replace('- camelCase', '- hand edit 7206\n- camelCase'));
+      writePlanning(tmpDir, 'codebase/STACK.md', NEWER_STACK);
+      const earlier = readClaude(tmpDir);
+      for (let run = 0; run < 2; run++) {
+        assert.deepStrictEqual(generateStamped(tmpDir, '--auto').sections_skipped, ['stack', 'conventions']);
+        const content = readClaude(tmpDir);
+        assert.strictEqual(withoutFingerprints(content), earlier);
+        assertStamped(content, ['project', 'architecture', 'skills', 'workflow']);
+        for (const name of ['stack', 'conventions']) assert.ok(!startTag(content, name).includes('sha256'));
+      }
+    });
+
+    for (const [label, attribute] of [
+      ['a digit too few', (hash) => ` sha256:${hash.slice(1)}`],
+      ['capital letters', (hash) => ` sha256:${hash.toUpperCase()}`],
+      ['another name', (hash) => ` sha512:${hash}`],
+      ['text after it', (hash) => ` sha256:${hash} note`],
+    ]) {
+      test(`a fingerprint with ${label} counts as none`, () => {
+        writeSources(tmpDir);
+        generateStamped(tmpDir);
+        const content = readClaude(tmpDir);
+        setAttribute(tmpDir, 'stack', attribute(digest(content, 'stack')));
+        const marked = readClaude(tmpDir);
+        writePlanning(tmpDir, 'codebase/STACK.md', NEWER_STACK);
+        assert.deepStrictEqual(generateStamped(tmpDir, '--auto').sections_skipped, ['stack']);
+        assert.strictEqual(readClaude(tmpDir), marked);
+        writePlanning(tmpDir, 'codebase/STACK.md', ISSUE_STACK);
+        assert.deepStrictEqual(generateStamped(tmpDir, '--auto').sections_skipped, []);
+        assert.strictEqual(readClaude(tmpDir), content);
+        assertStamped(content);
+      });
+    }
+
+    for (const flags of ['', '--auto']) {
+      for (const [label, areas, padding] of [
+        ['a section of 410 headings', 410, ''],
+        ['a file above 2 MiB', 1, 'Hand-written line.  \n'.repeat(120000)],
+      ]) {
+        test(`regenerating ${label} leaves every other byte alone${flags && ` with ${flags}`}`, () => {
+          writeSources(tmpDir);
+          generateStamped(tmpDir);
+          const above = `# Team notes\n- written by hand\n## More\ntext  \n\n\n\n${padding}`;
+          const below = '\n## Tail\ntext\n- item\nlast line without a line feed';
+          fs.writeFileSync(claudePath(tmpDir), above + readClaude(tmpDir) + below);
+          // Under --auto the edited section is kept as well, with the spacing its author gave it.
+          if (flags) editSection(tmpDir, 'conventions', (body) => body.replace('## Naming\n\n', '## Naming\n- hand edit 7206\n'));
+          const before = readClaude(tmpDir);
+          writePlanning(tmpDir, 'codebase/STACK.md', `# Stack\n${Array.from({ length: areas }, (_, i) => `## Area ${i}\n- item ${i}\n`).join('')}`);
+          assert.deepStrictEqual(generateStamped(tmpDir, flags).sections_skipped, flags ? ['conventions'] : []);
+          const after = readClaude(tmpDir);
+          assert.ok(after.includes('## Area 0\n\n- item 0\n'));
+          const stack = (content) => content.slice(content.indexOf('<!-- GSD:stack-start'), content.indexOf('<!-- GSD:stack-end'));
+          assert.ok(after === before.replace(stack(before), () => stack(after)), 'text outside the regenerated section changed');
+        });
+      }
+    }
+
+    test('a file with CRLF line endings keeps them when a section is regenerated', () => {
+      writeSources(tmpDir);
+      generateStamped(tmpDir);
+      writePlanning(tmpDir, 'codebase/STACK.md', NEWER_STACK);
+      const expected = plainRunOfCopy(tmpDir, generateStamped).content.replace(/\n/g, '\r\n');
+      fs.writeFileSync(claudePath(tmpDir), readClaude(tmpDir).replace(/\n/g, '\r\n'));
+      assert.deepStrictEqual(generateStamped(tmpDir, '--auto').sections_skipped, []);
+      assert.strictEqual(readClaude(tmpDir), expected);
+      assertStamped(expected);
+    });
+  });
+
@@ -879,0 +1083,41 @@ describe('generate-claude-md --auto keeps only sections edited by hand (#7040)',
+    test('#7206: after the sources change, --auto skips exactly the edited section and a second run changes nothing', () => {
+      fc.assert(fc.property(project, project, fc.constantFrom(null, 'project', 'stack', 'conventions', 'architecture', 'skills', 'workflow'), (first, second, name) => {
+        const dir = createTempProject();
+        try {
+          setUp(dir, first);
+          generateStamped(dir);
+          if (name) editSection(dir, name, (body) => `${body.trimEnd()}\n- hand edit 7206\n`);
+          const kept = name && sectionBody(readClaude(dir), name);
+          setUp(dir, second);
+          assert.deepStrictEqual(generateStamped(dir, '--auto').sections_skipped, name ? [name] : []);
+          const content = readClaude(dir);
+          if (name) assert.strictEqual(sectionBody(content, name), kept);
+          generateStamped(dir, '--auto');
+          assert.strictEqual(readClaude(dir), content);
+        } finally {
+          cleanup(dir);
+        }
+      }), RUNS);
+    });
+
+    test('#7206: whatever marker text a source holds, only one start marker followed by one end marker has a fingerprint', () => {
+      const part = fc.constantFrom('<!-- GSD:stack-start', '<!-- GSD:stack-end -->', '<!-- GSD:conventions-start x', '<!-- GSD:conventions-end -->', ' -->', ' sha256:0123456789abcdef', 'text', '\n- ');
+      const source = fc.array(part, { maxLength: 8 }).map((parts) => `# Document\n- ${parts.join('')}\n`);
+      fc.assert(fc.property(source, source, (stack, conventions) => {
+        const dir = createTempProject();
+        try {
+          writePlanning(dir, 'codebase/STACK.md', stack);
+          writePlanning(dir, 'codebase/CONVENTIONS.md', conventions);
+          generateStamped(dir);
+          const content = readClaude(dir);
+          for (const name of ['stack', 'conventions']) {
+            const markers = [...content.matchAll(new RegExp(`<!-- GSD:${name}-(start|end -->)`, 'g'))].map((m) => m[1]);
+            const written = content.match(new RegExp(`<!-- GSD:${name}-start source:\\S+( sha256:[0-9a-f]{16})? -->`));
+            assert.strictEqual(written[1] !== undefined, markers.join() === 'start,end -->', content);
+          }
+        } finally {
+          cleanup(dir);
+        }
+      }), RUNS);
+    });
+
diff --git a/tests/map-codebase-instruction-refresh.test.cjs b/tests/map-codebase-instruction-refresh.test.cjs
--- a/tests/map-codebase-instruction-refresh.test.cjs
+++ b/tests/map-codebase-instruction-refresh.test.cjs
@@ -199 +199 @@ describe('#7107: map-codebase fills the instruction file', () => {
-        text,
+        text.replace(/ sha256:[0-9a-f]{16} -->/g, ' -->'), // that version recorded no fingerprint (#7206)
`````
<!-- /block:tests.patch -->

**commit-tests** (Task 2, step 2)

<!-- block:commit-tests -->
`````text
test(#7206): --auto tells the sections GSD wrote from edited ones by a fingerprint

Co-Authored-By: Claude Opus 5.6 <noreply@anthropic.com>
`````
<!-- /block:commit-tests -->

**code.patch** (Task 2, step 3)

<!-- block:code.patch -->
`````diff
diff --git a/src/profile-output.cts b/src/profile-output.cts
--- a/src/profile-output.cts
+++ b/src/profile-output.cts
@@ -15,0 +16 @@
+import crypto from 'node:crypto';
@@ -320,0 +322 @@ function buildClaudeMdProfilePlaceholder(runtime: unknown): string {
+    '',
@@ -381,6 +383,53 @@ function updateSection(fileContent: string, sectionName: string, newContent: str
- * What `--auto` does with a managed section (#7040): `edited` keeps a hand edit, `replace`
- * writes the body generated now, `current` leaves a section that already holds that body,
- * byte for byte as the write persists it under the marker written now, so the undone
- * re-spacing cannot widen the write's scope. A section is unedited when it matches one of
- * `references` (the body generated now, then the fallback body written while the source
- * was missing), after trimming and collapsing 3+ newlines, either as written or in its
+ * The start marker and the text of a section, or null unless `content` holds exactly one start
+ * marker of it followed by exactly one end marker: only such a section has a fingerprint (#7206).
+ */
+function readSection(content: string, sectionName: string): { startTag: string; text: string } | null {
+  const startMarker = `<!-- GSD:${sectionName}-start`;
+  const endMarker = `<!-- GSD:${sectionName}-end -->`;
+  if (content.split(startMarker).length !== 2 || content.split(endMarker).length !== 2) return null;
+  const start = content.indexOf(startMarker);
+  const textStart = content.indexOf('-->', start) + 3;
+  const textEnd = content.indexOf(endMarker);
+  if (textStart < start || textStart > textEnd) return null;
+  return { startTag: content.slice(start, textStart), text: content.slice(textStart, textEnd) };
+}
+
+/**
+ * The fingerprint of a section text (#7206). Line endings, runs of empty lines and white space at
+ * the start and end do not count. Another rule here would make every recorded fingerprint wrong.
+ */
+function sectionFingerprint(text: string): string {
+  const counted = text.replace(/\r\n/g, '\n').trim().replace(/\n{3,}/g, '\n\n');
+  return crypto.createHash('sha256').update(counted).digest('hex').slice(0, 16);
+}
+
+/** Records the source of a section and the fingerprint of the text it holds in its start marker (#7206). */
+function stampSection(content: string, sectionName: string, sourceFile: string): string {
+  const section = readSection(content, sectionName);
+  if (section === null) return content;
+  return content.replace(section.startTag, () => `<!-- GSD:${sectionName}-start source:${sourceFile} sha256:${sectionFingerprint(section.text)} -->`);
+}
+
+/**
+ * What `--auto` does with a section that has a fingerprint (#7206), or null when it has none.
+ * `current` leaves a section whose text has the fingerprint of the text written now; it only gets
+ * its marker.
+ */
+function classifyByFingerprint(
+  onDisk: ReturnType<typeof readSection>,
+  written: ReturnType<typeof readSection>,
+): 'edited' | 'replace' | 'current' | null {
+  const recorded = onDisk && / sha256:([0-9a-f]{16}) -->$/.exec(onDisk.startTag);
+  if (!recorded) return null;
+  const held = sectionFingerprint(onDisk.text);
+  if (written && held === sectionFingerprint(written.text)) return 'current';
+  return held === recorded[1] ? 'replace' : 'edited';
+}
+
+/**
+ * What `--auto` does with a managed section that has no fingerprint (#7040): `edited` keeps a
+ * hand edit, `replace` writes the body generated now, `current` leaves a section that already
+ * holds that body, byte for byte as the write persists it under the marker written now. The write
+ * here is the one of the versions before the fingerprint (#7206), which normalized the whole
+ * document. A section is unedited when it matches one of `references` (the body generated now, then
+ * the other bodies GSD wrote), after trimming and collapsing 3+ newlines, either as written or in its
@@ -392 +441 @@ function updateSection(fileContent: string, sectionName: string, newContent: str
- * on disk is re-spaced too, as the write will do, so a change only to blank lines counts
+ * on disk is re-spaced too, as that write did, so a change only to blank lines counts
@@ -1346 +1395 @@ function cmdGenerateClaudeMd(ctx: ProjectContext, options: CmdGenerateClaudeMdOp
-  // Return the assembled content for a section, respecting link vs embed mode.
+  // Return the body for a section, respecting link vs embed mode.
@@ -1349 +1398 @@ function cmdGenerateClaudeMd(ctx: ProjectContext, options: CmdGenerateClaudeMdOp
-  function buildSectionContent(name: string, gen: SectionResult, heading: string): string {
+  function sectionBody(name: string, gen: SectionResult, heading: string): string {
@@ -1351,4 +1400,7 @@ function cmdGenerateClaudeMd(ctx: ProjectContext, options: CmdGenerateClaudeMdOp
-    if (effectiveMode === 'link' && gen.linkPath && !gen.hasFallback) {
-      return buildSection(name, gen.source, `${heading}\n\n@${gen.linkPath}`);
-    }
-    return buildSection(name, gen.source, `${heading}\n\n${gen.content}`);
+    return `${heading}\n\n${effectiveMode === 'link' && gen.linkPath && !gen.hasFallback ? `@${gen.linkPath}` : gen.content}`;
+  }
+
+  // Each section is normalized on its own and the file is written verbatim (#7206): the rest of the
+  // file stays byte for byte, and a fingerprint describes the text that lands on disk.
+  function buildSectionContent(name: string, gen: SectionResult, heading: string): string {
+    return normalizeContent(outputPath as string, buildSection(name, gen.source, sectionBody(name, gen, heading))).content.trimEnd();
@@ -1370 +1421,0 @@ function cmdGenerateClaudeMd(ctx: ProjectContext, options: CmdGenerateClaudeMdOp
-    sections.push('');
@@ -1372,0 +1424 @@ function cmdGenerateClaudeMd(ctx: ProjectContext, options: CmdGenerateClaudeMdOp
+    for (const name of MANAGED_SECTIONS) existingContent = stampSection(existingContent, name, generated[name].source);
@@ -1375 +1427 @@ function cmdGenerateClaudeMd(ctx: ProjectContext, options: CmdGenerateClaudeMdOp
-    platformWriteSync(outputPath, existingContent, { allowSpecialTarget: Boolean(options.output) });
+    platformWriteSync(outputPath, existingContent, { allowSpecialTarget: Boolean(options.output), verbatim: true });
@@ -1397 +1449,3 @@ function cmdGenerateClaudeMd(ctx: ProjectContext, options: CmdGenerateClaudeMdOp
-    let fileContent = existingContent;
+    // A file with CRLF line endings, such as a git checkout with core.autocrlf, keeps them (#7206).
+    const crlf = existingContent.includes('\r\n') && !/(?<!\r)\n/.test(existingContent);
+    let fileContent = crlf ? existingContent.replace(/\r\n/g, '\n') : existingContent;
@@ -1399 +1453 @@ function cmdGenerateClaudeMd(ctx: ProjectContext, options: CmdGenerateClaudeMdOp
-    // The prior the write below normalizes against, read by the same rule (#7040).
+    // The prior against which a version before the fingerprint normalized this file (#7040).
@@ -1410,4 +1464 @@ function cmdGenerateClaudeMd(ctx: ProjectContext, options: CmdGenerateClaudeMdOp
-          const effectiveMode = blockModes[name] || globalAssemblyMode;
-          const expectedBody = (effectiveMode === 'link' && gen.linkPath && !gen.hasFallback)
-            ? `${heading}\n\n@${gen.linkPath}`
-            : `${heading}\n\n${gen.content}`;
+          const expectedBody = sectionBody(name, gen, heading);
@@ -1423 +1474,4 @@ function cmdGenerateClaudeMd(ctx: ProjectContext, options: CmdGenerateClaudeMdOp
-          const disposition = classifyAutoSection(
+          // #7206: the body as it is written now, where the text around it has no influence on its spacing.
+          const written = readSection(fullSection, name);
+          if (written) references.push(written.text);
+          const disposition = classifyByFingerprint(readSection(fileContent, name), written) ?? classifyAutoSection(
@@ -1447,0 +1502,4 @@ function cmdGenerateClaudeMd(ctx: ProjectContext, options: CmdGenerateClaudeMdOp
+    for (const name of MANAGED_SECTIONS) {
+      if (!sectionsSkipped.includes(name)) fileContent = stampSection(fileContent, name, generated[name].source);
+    }
+    if (crlf) fileContent = fileContent.replace(/\n/g, '\r\n');
@@ -1449 +1507 @@ function cmdGenerateClaudeMd(ctx: ProjectContext, options: CmdGenerateClaudeMdOp
-    platformWriteSync(outputPath, fileContent, { allowSpecialTarget: Boolean(options.output) });
+    platformWriteSync(outputPath, fileContent, { allowSpecialTarget: Boolean(options.output), verbatim: true });
diff --git a/src/shell-command-projection.cts b/src/shell-command-projection.cts
--- a/src/shell-command-projection.cts
+++ b/src/shell-command-projection.cts
@@ -1667,2 +1667,2 @@ function readPriorMarkdown(filePath: string, encoding: BufferEncoding): string |
- * readPriorMarkdown, and undefined otherwise. A caller that predicts what the write will
- * persist (generate-claude-md --auto, #7040) takes it from here, so the two agree.
+ * readPriorMarkdown, and undefined otherwise. A caller that predicts what such a write
+ * persists (generate-claude-md --auto, #7040) takes it from here, so the two agree.
`````
<!-- /block:code.patch -->

**commit-code** (Task 2, step 3)

<!-- block:commit-code -->
`````text
enhance(#7206): record a fingerprint of each managed section in its start marker

generate-claude-md --auto regenerates a section whose text still matches its
fingerprint, also after the source changed, and keeps one whose text differs.
A section without a fingerprint is compared as before.

Each section is normalized on its own and the file is written verbatim, so the
fingerprint describes the text on disk and the rest of the file stays as it is.

Co-Authored-By: Claude Opus 5.6 <noreply@anthropic.com>
`````
<!-- /block:commit-code -->

**docs.patch** (Task 2, step 4)

<!-- block:docs.patch -->
`````diff
diff --git a/.changeset/7206-claude-md-section-fingerprint.md b/.changeset/7206-claude-md-section-fingerprint.md
new file mode 100644
--- /dev/null
+++ b/.changeset/7206-claude-md-section-fingerprint.md
@@ -0,0 +1,5 @@
+---
+type: Changed
+pr: 0
+---
+**`generate-claude-md --auto` now updates a section you did not edit after its source changed** — before, it kept every section whose source had changed and reported it as manually edited. Each managed section now has a fingerprint of its text in its start marker (`<!-- GSD:stack-start source:codebase/STACK.md sha256:3f2a9c1d4e5b6a70 -->`), so `--auto` replaces what GSD wrote and keeps what you changed. The start markers of an existing file change on its next write; a section that `--auto` skips today gets its fingerprint only when a run without `--auto` regenerates it. When two branches have regenerated the same section, git reports a conflict on its start marker: keep either marker line, then run `--auto`. A run also no longer changes blank lines or line endings outside the sections it regenerates. (#7206)
diff --git a/docs/CONFIGURATION.md b/docs/CONFIGURATION.md
--- a/docs/CONFIGURATION.md
+++ b/docs/CONFIGURATION.md
@@ -216 +216 @@ Under `GSD_PROJECT`, `validate health` checks and repairs the project's `.planni
-| `claude_md_path` | string | any file path | `./.claude/CLAUDE.md` | Custom output path for the generated CLAUDE.md file. Useful for monorepos or projects that need CLAUDE.md in a non-root location. Defaults to `./.claude/CLAUDE.md` — a valid project-scoped memory location that keeps GSD-generated content from polluting a hand-crafted repo-root `CLAUDE.md` ([#1098](https://github.com/open-gsd/gsd-core/issues/1098)). An existing file without GSD markers is never overwritten unless `--force` is passed. With `--auto`, `generate-claude-md` keeps a managed section, and lists it in `sections_skipped` as manually edited, when its text matches neither the text the generator would write for it now nor the fallback text it writes while the section's source document is missing or yields nothing. That text is taken as the write would persist it (the write adds blank lines around headings, fences and list ends and collapses runs of blank lines), and differences only in line endings, in runs of empty lines or in white space at the start and end of the section do not count; any other change made by hand, an added blank line included, keeps the section. A blank line the write itself added and a person removed counts as unedited, and the file keeps it removed. A section that already holds the text the generator would write, as the write persists it, is left as it is, so the text around it keeps its spacing; every other managed section is regenerated, and a run without `--auto` regenerates every managed section. The write re-spaces blank lines across the whole document, hand-written text outside the markers included, when the file is over 2 MiB, and it can do so when the sections it regenerates change more than 400 lines, as on any run of `generate-claude-md`; in a file over 2 MiB a change only to blank lines therefore counts as unedited. The comparison predicts a write of the section into the file as it is now, so a section whose spacing an earlier write left differently, or a large section whose rewrite would change more than 400 lines, can be reported as manually edited although nobody edited it; its text is not replaced, and a run without `--auto` regenerates it. Default changed from `./CLAUDE.md` in v1.5. Added in v1.36 |
+| `claude_md_path` | string | any file path | `./.claude/CLAUDE.md` | Custom output path for the generated CLAUDE.md file. Useful for monorepos or projects that need CLAUDE.md in a non-root location. Defaults to `./.claude/CLAUDE.md` — a valid project-scoped memory location that keeps GSD-generated content from polluting a hand-crafted repo-root `CLAUDE.md` ([#1098](https://github.com/open-gsd/gsd-core/issues/1098)). An existing file without GSD markers is never overwritten unless `--force` is passed. Each write of `generate-claude-md` records a fingerprint of the text of every managed section in its start marker, for example `<!-- GSD:stack-start source:codebase/STACK.md sha256:3f2a9c1d4e5b6a70 -->` ([#7206](https://github.com/open-gsd/gsd-core/issues/7206)). With `--auto`, a section whose text still matches its fingerprint is regenerated, also after its source changed, and a section whose text differs is kept and listed in `sections_skipped` as manually edited, unless it holds exactly the text the generator would write now. Differences only in line endings, in runs of empty lines or in white space at the start and end of the section do not count; any other change, a blank line added or removed included, does. A run without `--auto` regenerates every managed section. Everything a run does not regenerate, the text outside the markers included, stays byte for byte. When two branches have regenerated the same section, `git merge` reports a conflict on its start marker: keep either marker line, then run `--auto`, which corrects the fingerprint. Keep your own text outside the markers or in the source document. A section without a fingerprint, such as one that an earlier version wrote, is kept with `--auto` when its text matches neither the text the generator would write for it now nor the fallback text it writes while the section's source document is missing or yields nothing, so it is also kept when its source changed, and gets a fingerprint only when a run without `--auto` regenerates it. Otherwise it gets its fingerprint and keeps its text, and the next run can change its blank lines. This comparison predicts how the earlier versions spaced the text, so a section whose spacing an earlier write left differently, or a large section whose rewrite would change more than 400 lines, can be reported as manually edited although nobody edited it; a blank line that the write added and a person removed, and in a file over 2 MiB any change only to blank lines, counts as unedited. A section whose markers are not exactly one start marker followed by one end marker gets no fingerprint. Default changed from `./CLAUDE.md` in v1.5. Added in v1.36 |
diff --git a/docs/FEATURES.md b/docs/FEATURES.md
--- a/docs/FEATURES.md
+++ b/docs/FEATURES.md
@@ -3034,0 +3035 @@ With `features.global_learnings: true`, phase completion runs the extraction for
+- REQ-CMDPATH-06: `generate-claude-md` records a fingerprint of each managed section in its start marker; `--auto` regenerates a section whose text still matches it, also after the source changed, keeps a section whose text differs and lists it as manually edited, and leaves the rest of the file byte for byte
diff --git a/docs/features/configurable-claudemd-path.md b/docs/features/configurable-claudemd-path.md
--- a/docs/features/configurable-claudemd-path.md
+++ b/docs/features/configurable-claudemd-path.md
@@ -14,0 +15 @@ group: v1.36.0 Features
+- REQ-CMDPATH-06: `generate-claude-md` records a fingerprint of each managed section in its start marker; `--auto` regenerates a section whose text still matches it, also after the source changed, keeps a section whose text differs and lists it as manually edited, and leaves the rest of the file byte for byte
`````
<!-- /block:docs.patch -->

**commit-docs** (Task 2, step 4)

<!-- block:commit-docs -->
`````text
docs(#7206): document the fingerprint of the managed sections

Co-Authored-By: Claude Opus 5.6 <noreply@anthropic.com>
`````
<!-- /block:commit-docs -->

**suite.sh** (Task 3, step 1)

<!-- block:suite.sh -->
`````bash
#!/usr/bin/env bash
# usage: suite.sh <1/2|2/2> <processors>, one half of the full suite on the last commit of U
cd /Users/afanasyev/.cache/gsd-7206/wt || exit 1
WORK=/Users/afanasyev/.cache/gsd-7206/work
BASE=$(git merge-base HEAD origin/next)
LOG="$WORK/suite-${1%%/*}.log"
echo "head $(git rev-parse HEAD) shard $1"
docker run --rm --cpuset-cpus "$2" -v "$(git rev-parse --path-format=absolute --git-common-dir):/src.git:ro" \
  -e GSD_EMITTED_BASE="$BASE" node:24 bash -c '
    apt-get -qq update >/dev/null && apt-get -qq install -y jq >/dev/null 2>&1 &&
    git config --global --add safe.directory "*" && git clone -q /src.git /work && cd /work &&
    git checkout -q "$1" && npm ci && npm test -- --shard "$2"
  ' bash "$(git rev-parse HEAD)" "$1" >"$LOG" 2>&1
echo "exit $?"
awk '/^# (tests|pass|fail|skipped) / {sum[$2] += $3} END {for (name in sum) print name, sum[name]}' "$LOG"
grep -nE '^ *not ok ' "$LOG" | head -20
`````
<!-- /block:suite.sh -->

**probe.cjs** (Task 3, step 3)

<!-- block:probe.cjs -->
`````js
// usage: node probe.cjs <gsd-tools.cjs of the base build> <gsd-tools.cjs of the changed build>
const fs = require('fs'), path = require('path'), os = require('os'), crypto = require('crypto'), { spawnSync } = require('child_process');
const [BASE, NEXT] = process.argv.slice(2).map((tool) => path.resolve(tool));
const root = fs.mkdtempSync(path.join(os.tmpdir(), 'probe-7206-'));
let projects = 0, violations = 0;
const expect = (ok, what) => { if (!ok) { violations++; console.log('VIOLATION', what); } };
function project(sources) {
  const dir = path.join(root, String(++projects)), file = path.join(dir, '.claude/CLAUDE.md');
  fs.mkdirSync(path.join(dir, '.planning/codebase'), { recursive: true });
  const env = { PATH: process.env.PATH, HOME: dir, TMPDIR: dir, GIT_CONFIG_NOSYSTEM: '1', GIT_CONFIG_GLOBAL: '/dev/null' };
  const exec = (command, args) => spawnSync(command, args, { cwd: dir, env, encoding: 'utf8' });
  const write = (name, text) => fs.writeFileSync(path.join(dir, '.planning/codebase', name), text);
  for (const [name, text] of Object.entries(sources)) write(name, text);
  return {
    write, read: () => fs.readFileSync(file, 'utf8'), set: (text) => fs.writeFileSync(file, text),
    run: (tool, ...flags) => JSON.parse(exec(process.execPath, [tool, 'generate-claude-md', ...flags]).stdout).sections_skipped.join('+'),
    git: (...args) => exec('git', ['-c', 'user.name=probe', '-c', 'user.email=probe@localhost', ...args]).status,
  };
}
const section = (text, name) => new RegExp(`(<!-- GSD:${name}-start[^\\n]*?-->)([^]*?)<!-- GSD:${name}-end -->`).exec(text);
const hash = (text) => crypto.createHash('sha256').update(text.replace(/\r\n/g, '\n').trim().replace(/\n{3,}/g, '\n\n')).digest('hex').slice(0, 16);
const outside = (text) => text.replace(/<!-- GSD:stack-start[^]*?<!-- GSD:stack-end -->/, '').replace(/ sha256:[0-9a-f]{16} -->/g, ' -->');

// 1. Every combination of fingerprint, source, text, file size, line endings and flag. The re-spaced
// text lacks a blank line that the write added. Without a fingerprint that is no edit, as on the base:
// the first --auto keeps the text and adds the fingerprint, and the second writes the blank line back.
const STACK = '# Technology Stack\n\n## Languages\n- Kotlin 2.4\n- Gradle 9.9\n## Build\n- one\n';
const HAND = '# Team notes\n- by hand\ntext right after\n\n\n\nmore\n\n', TAIL = '\n## Tail\ntext  \n- a\nb\n';
const BIG = `${'Hand-written note line kept above the managed sections.\n'.repeat(40000)}\n`;
let combinations = 0;
for (const print of ['absent', 'matching', 'different', 'malformed', 'doubled'])
for (const changed of [false, true]) for (const body of ['untouched', 'edited', 're-spaced']) for (const big of [false, true]) for (const crlf of [false, true]) for (const flag of ['--auto', '']) {
  combinations++;
  const what = JSON.stringify({ print, changed, body, big, crlf, flag }), flags = flag ? [flag] : [], seen = {};
  for (const [build, tool] of [['base', BASE], ['next', NEXT]]) {
    const p = project({ 'STACK.md': STACK, 'CONVENTIONS.md': '# Conventions\n## Naming\n- camelCase\n' });
    p.run(NEXT);
    let text = p.read();
    if (body === 'edited') text = text.replace('- Kotlin 2.4', '- Kotlin 2.4\n- hand edit');
    if (body === 're-spaced') text = text.replace('## Languages\n\n', '## Languages\n');
    if (print === 'absent') text = text.replace(/ sha256:[0-9a-f]{16} -->/g, ' -->');
    const [, tag, held] = section(text, 'stack');
    const own = ` sha256:${hash(held)}`, wrong = ' sha256:0123456789abcdef';
    const attribute = { absent: '', matching: own, different: wrong, malformed: ' sha256:XYZ', doubled: wrong + own }[print];
    text = HAND + (big ? BIG : '') + text.replace(tag, `<!-- GSD:stack-start source:codebase/STACK.md${attribute} -->`) + TAIL;
    if (crlf) text = text.replace(/\n/g, '\r\n');
    p.set(text);
    if (changed) p.write('STACK.md', `${STACK}- later\n`);
    const skipped = p.run(tool, ...flags), after = p.read();
    p.run(tool, ...flags);
    const again = p.read();
    if (build === 'next' && again !== after) p.run(tool, ...flags);
    seen[build] = { text, skipped, after, again, last: p.read() };
  }
  const { text, skipped, after, again, last } = seen.next, [before, now] = [section(text, 'stack'), section(after, 'stack')];
  const recognized = print !== 'absent' && print !== 'malformed';
  const kept = flag && (recognized ? print === 'different' && (body !== 'untouched' || changed) : body === 'edited' || changed);
  expect(skipped === (kept ? 'stack' : ''), `skipped "${skipped}" ${what}`);
  if (!recognized) expect(skipped === seen.base.skipped, `the base skipped "${seen.base.skipped}" ${what}`);
  expect(kept ? now[0] === before[0] : now[1].endsWith(` sha256:${hash(now[2])} -->`), `marker or kept text ${what}`);
  expect(kept || (now[2].includes('- later') === changed && !now[2].includes('hand edit')), `regenerated text ${what}`);
  expect(outside(after) === outside(text), `text outside the section ${what}`);
  const later = print === 'absent' && body === 're-spaced' && !changed && flag;
  expect((again !== after) === Boolean(later) && last === again, `second or third run ${what}`);
  if (later) expect(section(again, 'stack')[2].includes('## Languages\n\n') || section(again, 'stack')[2].includes('## Languages\r\n\r\n'), `blank line ${what}`);
}
console.log(`combinations ${combinations}`);

// 2. Two branches regenerate the same section from different changes of its source, and git merges them.
const SOURCE = '# Technology Stack\n\n## Languages\n\n- Kotlin 2.4\n\n## Runtime\n\n- JDK 25\n\n## Build\n\n- Gradle 9.9\n';
const CONFLICT = /<<<<<<< [^\n]*\n([^]*?)=======\n([^]*?)>>>>>>> [^\n]*\n/g;
function merged(tool) {
  const p = project({ 'STACK.md': SOURCE });
  const commit = (line, more) => { p.write('STACK.md', SOURCE.replace(line, line + more)); p.run(tool); p.git('add', '-A'); p.git('commit', '-qm', 'x'); };
  p.git('init', '-qb', 'main'); commit('- JDK 25\n', '');
  p.git('checkout', '-qb', 'other'); commit('- Kotlin 2.4\n', '- Bash\n');
  p.git('checkout', '-q', 'main'); commit('- Gradle 9.9\n', '- mise\n');
  return { p, status: p.git('merge', '-q', '--no-edit', 'other') };
}
expect(merged(BASE).status === 0, 'the merge is not clean on the base');
for (const side of [1, 2]) {
  const { p, status } = merged(NEXT), conflicts = [...p.read().matchAll(CONFLICT)];
  expect(status === 1 && conflicts.length === 1 && [1, 2].every((n) => /^<!-- GSD:stack-start [^\n]*\n$/.test(conflicts[0][n])), 'the conflict is not the marker line alone');
  p.set(p.read().replace(CONFLICT, (...match) => match[side]));
  const resolved = p.read();
  expect(p.run(NEXT, '--auto') === '', `side ${side}: a section is listed`);
  const after = p.read(), stack = section(after, 'stack');
  expect(stack[2].includes('- Bash') && stack[2].includes('- mise') && stack[1].endsWith(` sha256:${hash(stack[2])} -->`), `side ${side}: text or fingerprint`);
  expect(outside(after) === outside(resolved) && stack[2] === section(resolved, 'stack')[2], `side ${side}: more than the marker changed`);
}
console.log('merges 3');
fs.rmSync(root, { recursive: true, force: true });
console.log(`violations ${violations}`);
process.exit(violations ? 1 : 0);
`````
<!-- /block:probe.cjs -->

**up0034-contract** (Task 3, step 5)

<!-- block:up0034-contract -->
`````markdown
The search ran again on 2026-12-26 before the code was written, with GET requests on `open-gsd/gsd-core`, issues and
pull requests in every state: `7206` found four that hold the number, and `fingerprint section` in titles found only
#7206. None is another request for the fingerprint, and there is no pull request for #7206.

## Contract

The contract of the change for open-gsd/gsd-core#7206, prepared by the session on <DAY>. The author confirms it together
with the pull request. Core is the behaviour of `next` at `<BASE>`, which holds the fixes of #7040, #7107, #7119, #7129
and #7219.

- Promise: `generate-claude-md --auto` regenerates a managed section that GSD wrote, also after its source changed,
  and keeps one that somebody edited since.
- Differences from core:
  - The start marker of a managed section ends with ` sha256:` and 16 hexadecimal digits: the start of the SHA-256 of
    the text between the markers, with CRLF as LF, trimmed, and with runs of empty lines as one.
  - Under `--auto`, a section whose text matches its fingerprint is regenerated. One whose text differs is kept,
    marker included, and listed in `sections_skipped`.
  - A section that core judges unedited and that has no fingerprint gets one. A skipped section never gets one.
  - Every run changes only what it regenerates. Core can change blank lines in the whole file, and it turns CRLF into
    LF.
- Boundary: everything else behaves as core. A section without a fingerprint in exactly that form is compared as
  today. A section gets a fingerprint only when the file holds one start marker of it and then one end marker. A run
  without `--auto` regenerates every section, and the profile section has no fingerprint. The row `claude_md_path` of
  `docs/CONFIGURATION.md` says so, with commit `<DOCS_COMMIT>`.
- Rejections: none. A mismatch is reported the way core reports an edit.
- Exception, beyond the approved text. The issue says that a section is kept and listed when its text differs from its
  fingerprint. When the section holds exactly the text GSD would write now, the change does not list it and corrects its
  fingerprint instead. What does not count for a fingerprint (line endings, runs of empty lines, white space at both
  ends) does not count here either; every other blank line does. The session recommended the exception, the author
  accepted that on 2026-12-26, and the comment of that day asks the maintainer for it. A merge needs it, as the next
  point shows.
- Limit in merges: when two branches regenerate the same section, both change its fingerprint, and `git merge` reports
  a conflict on the start marker. In core the same merge is clean when the changed lines of the text do not overlap. The
  person who resolves it keeps either marker line, which fits the text of one branch and not the merged text, and then
  runs `--auto`, which corrects the fingerprint. The source documents have to be merged too. When they are not, for
  example because `.planning/` is ignored, `--auto` lists the section, as core does. It also lists it when the merged
  text differs from the generated one, even by a blank line only.
- Other limits: a section that core already skips stays without a fingerprint until a run without `--auto`; with a
  fingerprint, a blank line that a person or a formatter added or removed counts as an edit, where core ignores some of
  them; on a file of an earlier version the first `--auto` adds fingerprints and keeps the text, and the next one can
  change blank lines, because it writes the sections with the spacing of today; and in a team that mixes releases an
  older one, v1.26.0 of 2026-12-26 included, drops fingerprints, and can report an unedited section as edited when a
  source holds an unclosed code fence. It loses no text. The issue names these limits, except the one of the unclosed
  code fence.
- The fingerprint finds accidental edits. It does not protect against somebody who edits the text and writes the
  matching hash into the marker.
- Out of scope, by the ruling of 2026-12-15: keeping an edited section on a run without `--auto`.
- Open with the maintainer: the exception. The comment of 2026-12-26 on #7206 asks for it and names the merge
  conflict, which the issue does not mention. The pull request waits for the answer.

`````
<!-- /block:up0034-contract -->

**up0034-comment** (Task 3, step 5)

<!-- block:up0034-comment -->
`````markdown

### Comment on open-gsd/gsd-core#7206 about the exception (2026-12-26)

The fingerprint causes a merge conflict that the issue does not mention, and the change for #7206 needs one exception to
the approved rule because of it. `CONTRIBUTING.md` of the target asks for a comment on the issue and a new approval when
the scope changes. So the author published
[comment 8104848585](https://github.com/open-gsd/gsd-core/issues/7206#issuecomment-8104848585) at 22:26:56Z on
2026-12-26.

- It tells what happens: two branches change different bullets of a source document, each runs `generate-claude-md`,
  and git reports a conflict on the start marker, where it can merge the two files today.
- It says why that needs an answer: the marker that is kept holds the hash of one branch, so under the approved rule
  `--auto` would list the merged section as edited and skip it until a run without `--auto`.
- It asks for the exception: when a section already holds exactly the text that GSD would write now, `--auto` leaves
  the text alone, updates the start marker and does not list the section.
- It offers the approved rule without the exception as the other answer. The merge conflict stays in both cases.

Right before the publication the issue was open with 2 comments, and the search of the pull requests for `7206` showed
no competing one. There is no answer yet. The record stays `reported`.
`````
<!-- /block:up0034-comment -->

**up0034-pr** (Task 3, step 5)

<!-- block:up0034-pr -->
`````markdown

### Pull request for open-gsd/gsd-core#7206 (prepared on <DAY>)

The change stands on the branch `enhance/7206-section-fingerprint` of a local clone, on `next` at `<BASE>`. Nothing is
pushed.

| Commit          | Content                                                                          |
| --------------- | -------------------------------------------------------------------------------- |
| `<TEST_COMMIT>` | The tests, which fail without the change                                         |
| `<CODE_COMMIT>` | The fingerprint, the decision of `--auto` and the write that changes only its own |
| `<DOCS_COMMIT>` | The documentation and the changeset                                              |

The design in short:

- **The hash describes what is on disk.** The write used to change blank lines after the file was assembled. Now each
  section that GSD writes is normalized on its own, its hash is taken from the assembled file, and the file is written
  with the existing `verbatim: true`. #7521 writes `ROADMAP.md` in the same way.
- **The comparison of #7040 stays for sections without a fingerprint.** Its tests still cover it: their helper takes
  the fingerprints out of the file after every run, as if an earlier version wrote it.
- **One function finds the section of a fingerprint, for writing and for reading it.** So marker text in a source, a
  missing end marker or a second copy of a section never gets a fingerprint, and such a section behaves as before.

The overlap with our own [#7127](https://github.com/open-gsd/gsd-core/pull/7127), read at `<HEAD_7127>`: a trial merge
conflicts in `src/profile-output.cts`, `docs/CONFIGURATION.md`, `docs/features/configurable-claudemd-path.md` and the
generated `docs/FEATURES.md`. Whichever pull request merges second keeps both changes in the code, gives its requirement
the number REQ-CMDPATH-07, and edits one helper of the #7037 tests: `writeRootRelativeLinkFile` puts the import of an
earlier version into a new file, so it has to take the fingerprints out.

The checks on `<DOCS_COMMIT>`:

- Without the change 22 of the 93 tests of `tests/claude-md.test.cjs` fail, and none with it. The one new test that
  also passes without it is marked `(control)`.
- 240 combinations through the CLI, on the last commit and on its base: fingerprint absent, matching, different,
  malformed or doubled; source same or changed; text untouched, edited or without a blank line that the write added;
  file below and above 2 MiB; LF and CRLF; with and without `--auto`. Without a recognized fingerprint both skip the
  same sections. After the change the text outside the markers never changes, and a second run leaves the file as it is,
  except that it puts a missing blank line back into a section that got its fingerprint on the first run.
- Two branches that regenerate the same section from different lines of its source: on the base the merge is clean.
  After the change it conflicts on the start marker alone, and with either line kept `--auto` lists nothing and changes
  only the fingerprint, to the right one.
- `npm run lint:ci`: passed.
- The changeset lint and the documentation lint pass with a temporary number in the changeset. The committed file has
  `pr: 0`, which both refuse until the pull request has a number.
- The full suite in a `node:24` container with `jq`, `GSD_EMITTED_BASE` at the base above, in two halves: <SUITE>.

The reviews before publication, filled in by the orchestrating session:

- Review rounds of a fresh agent, code and text: not run yet.
- Codex second opinion: not run yet.
- Reader passes of the pull request body: not run yet.
- Local CodeRabbit review: not run yet; its result gets the section "Local CodeRabbit review" after the contract.

The draft of the body, in the enhancement template of the target. Two things in it wait for the maintainer's answer on
the exception: `<ANSWER>` becomes the link to that answer, and three boxes stay empty until it is there, the two under
"Scope confirmation" and "Changes are scoped to the approved enhancement" in the checklist.

Title: enhance(#7206): generate-claude-md --auto updates sections that nobody edited

````markdown
## Enhancement PR

---

## Linked Issue

Closes #7206

---

## What this enhancement improves

`gsd-tools generate-claude-md --auto`, which should update the sections of `CLAUDE.md` that GSD wrote and keep the ones that a person edited.

## Before / After

**Before:** GSD kept no record of what it had written. When `.planning/codebase/STACK.md` changed, `--auto` reported the stack section as manually edited and left its old text in place, although nobody had edited it.

**After:** GSD records a fingerprint, a short hash of the section's text, in the start marker:

```text
<!-- GSD:stack-start source:codebase/STACK.md sha256:3f2a9c1d4e5b6a70 -->
```

| Under `--auto`, a section                | Result                                                          |
| ---------------------------------------- | --------------------------------------------------------------- |
| whose text matches its fingerprint       | is regenerated, also after its source changed                   |
| whose text differs from its fingerprint  | is kept and listed in `sections_skipped`                        |
| without a fingerprint                    | is compared as before, and gets a fingerprint if it is unedited |

A run without `--auto` still regenerates every section.

A run now also leaves everything that it does not regenerate exactly as it was. Before, a large regenerated section or a file over 2 MiB could make it change blank lines in hand-written text, and it turned CRLF line endings into LF.

## How it was implemented

A fingerprint is only useful when it describes the text on disk, and the write used to change blank lines after the file was assembled. So `src/profile-output.cts` now normalizes each section on its own, takes the fingerprint from the assembled file, and writes that file with the existing `verbatim` option of `platformWriteSync`, as `phase remove` does since #7521. The comparison from #7040 still decides for sections without a fingerprint.

The change follows "TDD discipline" in `docs/contributor-standards.md`: the first commit holds the failing tests. I found no ADR on the markers of the instruction file.

Two things to know for the review, a behavior and an open pull request:

- **One case goes beyond the text of the issue, as agreed in <ANSWER>.** A section whose text differs from its fingerprint is not listed when it holds exactly what GSD would write now; its fingerprint is corrected instead. A merge needs this. When two branches have regenerated the same section, `git merge` reports a conflict on its start marker, and neither of the two marker lines fits the merged text. With this rule the person keeps either line and runs `--auto`.
- **My pull request #7127 is open and changes some of the same lines.** Whichever of the two merges second needs a rebase.

## Testing

### How I verified the enhancement works

`tests/claude-md.test.cjs` runs the command and compares the file on disk:

- **The decision:** matching, different, missing and malformed fingerprints, with changed sources, in embed and link mode.
- **The rest of the file:** byte for byte the same beside a section of 410 headings, in a file over 2 MiB and with CRLF line endings.
- **Two property tests:** over random sources, `--auto` skips exactly the edited section and a second run changes nothing; and marker text inside a source never leads to a fingerprint for a broken pair of markers.

The full suite passes in a `node:24` container: <SUITE_SHORT>.

### Platforms tested

- [x] macOS (the test files above)
- [ ] Windows (including backslash path handling)
- [x] Linux
- [ ] N/A (not platform-specific)

### Runtimes tested

- [ ] Claude Code
- [ ] Antigravity
- [ ] OpenCode
- [ ] Other: ___
- [x] N/A (not runtime-specific)

---

## Scope confirmation

- [ ] The implementation matches the scope approved in the linked issue — no additions or removals
- [ ] If scope changed during implementation, I updated the issue and got re-approval before continuing

---

## Documentation

- [x] Updated the relevant file(s) under `docs/` to reflect this change
- [x] All `docs/` content added in this PR is written in English

## Checklist

- [x] Issue linked above with `Closes #NNN`
- [x] Linked issue has the `approved-enhancement` label
- [ ] Changes are scoped to the approved enhancement — nothing extra included
- [x] All existing tests pass (`npm test`)
- [x] New or updated tests cover the enhanced behavior
- [x] `.changeset/` fragment added
- [x] No unnecessary dependencies added

## Breaking changes

None for the options and the JSON fields. For existing files:

- The start markers get the new attribute on the next write. Tools that find a marker by its beginning, `<!-- GSD:<name>-start`, still work, older releases of GSD included.
- A section that `--auto` skips today gets its fingerprint only when a run without `--auto` regenerates it.
- The first `--auto` on an existing file only adds fingerprints to the sections that nobody edited. The next one can change blank lines in them once, because it writes them with today's spacing.
- When two branches have regenerated the same section, `git merge` now reports a conflict on its start marker, because both recorded a new fingerprint. Before, that merge was clean when the changed lines of the text did not overlap. To resolve it, keep either marker line, then run `--auto`, which corrects the fingerprint.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
````

What is left, in this order:

1. The reviews above, with their fixes.
2. The gate: the pull request waits for the maintainer's answer to the comment of 2026-12-26 on #7206.
3. The answer. When the maintainer accepts the exception, `<ANSWER>` gets the link, and all three boxes are ticked.
   When the maintainer prefers the approved rule, the list below applies. Any other answer goes to the author first.
4. Right before the texts go to the author, the orchestrating session repeats the search for prior reports and for
   competing open and draft pull requests, as `upstream-contribution` asks, and records it in "Prior reports". It
   repeats the trial merge and fetches `next` again. When `next` has moved, it rebases and repeats the checks on the new
   last commit.
5. The author decides on the diff, the contract, the title and the body.
6. After the approval: push the branch to the fork, open the pull request against `next` with the title and the body
   above, write its number into the changeset in a commit of its own, push that commit, and read the pull request back.
7. Once the maintainer has settled the fingerprint, the proposal to keep an edited section without `--auto` follows.

When the maintainer declines the exception, these places change, and nothing else. The planning ran this variant on
2026-12-27: every test of the four test files on this command passed.

- Code, in `classifyByFingerprint` of `src/profile-output.cts`: the last two lines become
  `if (held !== recorded[1]) return 'edited';` and
  `return written && held === sectionFingerprint(written.text) ? 'current' : 'replace';`.
- Tests, in `tests/claude-md.test.cjs`: "a wrong fingerprint on the text GSD would write now is no hand edit" becomes
  "is kept and listed", and expects `['stack']` in `sections_skipped` and the file unchanged. No other test changes.
- Documentation, in the row `claude_md_path`: the clause "unless it holds exactly the text the generator would write
  now" goes, and the way out of the merge conflict becomes "keep either marker line, then run without `--auto`, which
  regenerates every section". The changeset gets the same way out.
- Texts: the contract loses the exception, and its point on merges and the point under "Breaking changes" of the body
  name the same way out. The body loses the point "One case goes beyond the text of the issue". The first box under
  "Scope confirmation" and the box in the checklist are ticked. The second box under "Scope confirmation" stays empty,
  because the scope then did not change.
- Then the checks above run again on the new commits. The script for the 240 combinations and the merge is the block
  `probe.cjs` of the plan of quick task 261226-ump, under `.planning/quick/` of this repository. It expects the
  exception, so it then reports exactly 12 violations: eight for an untouched section with a different fingerprint under
  `--auto`, and four for the merge.
`````
<!-- /block:up0034-pr -->

**note-ug2** (Task 3, step 6)

<!-- block:note-ug2 -->
`````markdown
**UG2. Quick: Implement the section fingerprint of open-gsd/gsd-core#7206** — prepared on <DAY>: quick task 261226-ump
made the change on a branch of the local clone, and UP-0034 holds its contract and the draft of the pull request. The
reviews, the maintainer's answer on one exception, the author's approval and the push come next
`````
<!-- /block:note-ug2 -->

**commit-records** (Task 3, step 8)

<!-- block:commit-records -->
`````text
docs(upstream): record the prepared pull request for the section fingerprint

Co-Authored-By: Claude Opus 5.6 <noreply@anthropic.com>
`````
<!-- /block:commit-records -->
</blocks>

<output>
Create `.planning/quick/261226-ump-record-a-fingerprint-of-each-managed-cla/261226-ump-SUMMARY.md` when done, with the
evidence that `<verification>` lists. Do not commit it.
</output>
