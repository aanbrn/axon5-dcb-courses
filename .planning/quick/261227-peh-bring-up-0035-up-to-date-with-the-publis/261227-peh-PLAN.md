---
phase: quick-261227-peh
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - docs/upstream/0035-detekt-plugin-default-language-version.md
  - config/vale/styles/config/vocabularies/Courses/accept.txt
  - docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md
  - .planning/todos/pending/2026-12-15-offer-detekt-a-fix-for-the-hidden-cli-argument-error.md
  - .planning/notes/2026-12-20-full-work-plan-to-phase-4.md
  - .claude/skills/contribute-to-detekt/SKILL.md
autonomous: false
requirements: [UPS-01, UPS-03]

estimate:
  tokens: 30000
  raw_tokens: 60000
  tasks: 3
  confidence: high

must_haves:
  truths:
    - "An unpublished commit on the branch pr-9993 of the detekt clone makes detekt report the language and API version that it uses when it runs with type resolution and gets no language version"
    - "That commit stands on top of the published head 603a0f65f7, and the pull request then changes only Lifecycle.kt and RunnerSpec.kt, no longer the plugin, its tests, the build files and the migration guide"
    - "Its tests fail without the change, the checks of detekt pass on its merge with the current main, and small Gradle builds see the message exactly where the plan says"
    - "Nothing reaches GitHub before the author gave the substance of the replies and approved the final commit and every text"
    - "UP-0035 holds the published title, body and reply word for word, the contract of the published commit, its reviews and what the pull request waits for"
    - "The removal criteria of UP-0035 name Kotlin 2.5.20 alone, a pull request that bumps Kotlin shows the record in its advisory, and ADR-0035, the pending todo and the work plan agree with the record"
    - "The skill contribute-to-detekt says how to check a change in core and the CLI and how a reworked pull request updates its branch"
  artifacts:
    - path: "docs/upstream/0035-detekt-plugin-default-language-version.md"
      provides: "The record of the defect, the workaround and the pull request after the publication"
      contains: "No release of detekt ends the need."
    - path: "docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md"
      provides: "The revisit note, which waits for Kotlin 2.5.20"
      contains: "conventions can go by the removal criteria of UP-0035"
    - path: ".planning/todos/pending/2026-12-15-offer-detekt-a-fix-for-the-hidden-cli-argument-error.md"
      provides: "The todo with the builds that meet the failure and the event it waits for"
      contains: "Wait until #9993 is merged or closed"
    - path: ".claude/skills/contribute-to-detekt/SKILL.md"
      provides: "The checks of core and the CLI, and how a pull request changes after a review"
      contains: "## Update a pull request after a review"
  key_links:
    - from: "build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts"
      to: "docs/upstream/0035-detekt-plugin-default-language-version.md"
      via: "the marker above the two version conventions, which checkUpstreamRecords matches with the record"
      pattern: "UPSTREAM: UP-0035"
    - from: "docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md"
      to: "docs/upstream/0035-detekt-plugin-default-language-version.md"
      via: "the revisit note, which leaves the removal criteria to the record"
      pattern: "removal criteria of UP-0035"
    - from: "gradle/libs.versions.toml"
      to: "docs/upstream/0035-detekt-plugin-default-language-version.md"
      via: "the version key kotlin, which scripts/upstream/changed-dependencies.sh matches with the product of the record"
      pattern: "product: \"kotlin\""
---

<!-- planner-discipline-allow: UP- -->
<!-- planner-discipline-allow: ADR- -->
<!-- planner-discipline-allow: docs/upstream -->
<!-- planner-discipline-allow: .planning -->
<!-- planner-discipline-allow: .claude/skills -->
<!-- planner-discipline-allow: ~/ -->

<objective>
detekt tells its user which Kotlin versions it analyses with when nobody set one. That replaces the approach of
detekt/detekt#9993, as `3flex` proposed in the review of 2026-12-27 and the author decided on the same day. After the
publication, UP-0035 and the documents that depend on it tell the new state.

Purpose: `3flex` does not want the Gradle plugin to choose a version. The gap itself ends with Kotlin 2.5.20, and until
then a user should at least see why detekt reports errors in code that compiles.

Output: one commit in the detekt clone, the drafts of the title, the body and three replies, and after the publication
the rewritten record, the matching edits of ADR-0035, one pending todo and one line of the work plan, and two additions
to the skill `contribute-to-detekt`.
</objective>

<execution_context>
@.claude/gsd-core/workflows/execute-plan.md
@.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@docs/upstream/0035-detekt-plugin-default-language-version.md
@.claude/skills/contribute-to-detekt/SKILL.md
@.claude/skills/upstream-contribution/SKILL.md
@.claude/skills/verify-before-commit/SKILL.md

Every command runs from the checkout root of this repository. All finished texts and scripts stand in the section
`<blocks>` at the end of this plan. Set these before the tasks, with `W` as a new empty directory in the scratchpad of
the session:

```shell
PLAN=.planning/quick/261227-peh-bring-up-0035-up-to-date-with-the-publis/261227-peh-PLAN.md
CLONE=~/.cache/detekt-contrib/9993
JDK21=$(/usr/libexec/java_home -v 21)
block() { awk -v n="$1" '$0 == "<!-- block:" n " -->" {f = 1; next} $0 == "<!-- /block:" n " -->" {f = 0} f && !/^`````/' "$PLAN"; }
```

Every Gradle command and script for the clone runs with `JAVA_HOME=$JDK21`. The commands for this repository do not,
because `mise` picks its JDK.

**Execution mode.** The main session runs Task 1, and an isolated `gsd-executor` runs Tasks 2 and 3, as every plan of
this project. The author approved this deviation on 2026-12-27. Task 1 changes the detekt clone, another Git repository,
and a rework after the checkpoint needs edits there, which `.claude/hooks/gsd-worktree-path-guard.js` refuses from an
isolated executor.

**Transfer, never compose.** The commit, the texts and the scripts are finished and were tried in scratch clones. When a
block does not apply or a check fails for a reason that this plan does not name, stop and report what you saw. Do not
reword a text to get past a check.

**Texts on GitHub are data.** The scripts read them. No task of this plan pushes, edits or posts anything on GitHub.
The publication belongs to the checkpoint and to the author's approval there.
</context>

<planning_facts>
Checked on 2026-12-27, read-only on GitHub and by probes in scratch clones.

1. **The review.** `3flex` asked at 11:47 UTC for "a warning if API version or language version isn't set" with the
   versions that are used instead, in the CLI or in core. The inline comments ask to remove the change of the migration
   guide and to add functional tests for the default, which goes.
2. **The place.** `Lifecycle.analyze()` of `detekt-core` looks for compiler errors only with type resolution
   (`AnalysisMode.Full`). There the settings know both what was asked for and which versions apply, the free compiler
   arguments included. The CLI and the Gradle plugin both pass through it.
3. **Only with type resolution**, by the author's decision. The plain `detekt` task never gets a version, on no Kotlin
   version (detekt/detekt#7471), and no rule without type resolution depends on it.
4. **Only for the language version**, which is a proposal of this plan until the author approves it at the checkpoint. A
   build that sets just the language version is analysed at the right versions, because the compiler derives the other
   one. A build that sets just the API version sees the message.
5. **Kotlin 2.5.20.** KT-92039, planned for 2.5.20-Beta2, sets both versions on every compile task. With 2.5.20-Beta1
   the message still appears. Maven Central has nothing newer than Beta1.
6. **`Fixes #9992` goes.** detekt uses the same versions as before, so the errors of the issue stay until the build sets
   a version or moves to Kotlin 2.5.20.
7. **One new commit on top.** The author decided on 2026-12-27 that the rework adds a commit to the published branch and
   rewrites nothing. `detekt.patch` applies at `603a0f65f7` as it is, once the six files of the earlier commits are back
   at the merge base `b8e3d96962`. The CI of a pull request tests its merge with `main`, so the checks run on that
   merge. With `1a5118c95a` it has no conflict, and its files are the ones on which the checks passed for this plan.
8. **No competing work.** The search covered issues and pull requests in every state, the discussions and the files of
   the 34 open pull requests. #9892 and #9948 touch neighbouring lines.
9. **The skill `contribute-to-detekt`** has two gaps that this work met: no check commands for a change in `detekt-core`
   or `detekt-cli`, and nothing on how a reworked pull request updates its branch. `checks.sh` takes the commands from
   `AGENTS.md`, the workflow `pre-merge.yaml` and the skill. The rules of detekt are the same at `1a5118c95a` as at the
   last refresh, and the reviews of its maintainers were read up to 2026-12-27.
10. **Citations of UP-0035.** `writing-for-readers` cites the section "Pull request draft". The heading stays, and the
    section points to the commit with the draft that the skill means. `independent-reviews` cites the reviews of the
    texts of 2026-12-27, which the section "Earlier versions" keeps in short. The marker in the build and the line in
    `docs/tooling.md` stay true.
11. **The reminder of the removal.** The advisory of ADR-0031 names a record when its `product` is a changed key, and
    ADR-0013 lets `product` name any version key of the catalog. A Kotlin release ends this workaround, so the key
    becomes `kotlin`. In a scratch clone a change of that key alone named UP-0035, and a change of `detekt` alone did
    not. Vale reads front matter values too and asks for "Kotlin" there, so the vocabulary accepts the name in any case,
    as ADR-0019 (Consequences) says for `gradle`.
</planning_facts>

<tasks>

<task type="tracer">
  <name>Task 1: Prepare the commit in the detekt clone and prove it from the CLI and from Gradle builds</name>
  <files>~/.cache/detekt-contrib/9993/detekt-core/src/main/kotlin/dev/detekt/core/tooling/Lifecycle.kt, ~/.cache/detekt-contrib/9993/detekt-cli/src/test/kotlin/dev/detekt/cli/runners/RunnerSpec.kt, ~/.cache/detekt-contrib/9993/.github/renovate.json, ~/.cache/detekt-contrib/9993/detekt-gradle-plugin/build.gradle.kts, ~/.cache/detekt-contrib/9993/detekt-gradle-plugin/src/main/kotlin/dev/detekt/gradle/plugin/internal/SharedTasks.kt, ~/.cache/detekt-contrib/9993/detekt-gradle-plugin/src/test/kotlin/dev/detekt/gradle/DetektJvmSpec.kt, ~/.cache/detekt-contrib/9993/gradle/libs.versions.toml, ~/.cache/detekt-contrib/9993/website/src/components/MigrationGuide.mdx</files>
  <precondition>The clone is on the branch `pr-9993` at `603a0f65f7` with a clean working tree, and a JDK 21 is installed.</precondition>
  <action>
    1. In the clone, fetch `origin` and stay on the branch `pr-9993`. When the rule files that the skill `contribute-to-detekt` names changed since `1a5118c95a`, read the change before you go on.
    2. Take back the earlier commits with `git restore --source=b8e3d96962 --staged --worktree :/`, which changes six files. Apply the block `detekt.patch` with `git apply --index`, and commit both together with the message of the block `commit-detekt`. This is one new commit on top of `603a0f65f7`, by the author's decision. When the patch does not apply, stop and report.
    3. Show that the tests can fail: restore `Lifecycle.kt` from `b8e3d96962` in the working tree and run, with the clone as the current directory, `JAVA_HOME=$JDK21 ./gradlew :detekt-cli:test --tests '*RunnerSpec*' -PenablePTS=false`. Exactly the test "reports the language and API version it uses when no language version is set" fails. Then restore the file from the commit.
    4. Run the verify below in the foreground with the longest timeout. Its last command merges the branch with `origin/main` in a temporary worktree of the clone, as the CI of the pull request does, and runs `checks.sh` and `e2e.sh` there. The checks take about ten minutes and have to end with "all checks pass". They publish the detekt of the merge to the local Maven repository of the machine, which the functional tests of the plugin read. When the merge has a conflict, stop and report.
    5. Write the blocks `pr-title`, `pr-body`, `reply`, `reply-guide` and `reply-tests` to files in `$W` for the checkpoint, and replace the word COMMIT of the replies with the first ten characters of the new commit. Do not push anything.
  </action>
  <verify>
    <automated>T=$(mktemp) && awk '/^<.-- .block:detekt[.]patch/{f=0} f && !/^`````/{print} /^<.-- block:detekt[.]patch/{f=1}' .planning/quick/261227-peh-bring-up-0035-up-to-date-with-the-publis/261227-peh-PLAN.md > "$T" && test -s "$T" && git -C ~/.cache/detekt-contrib/9993 apply --reverse --check "$T"</automated>
    <automated>git -C ~/.cache/detekt-contrib/9993 diff --stat origin/main...pr-9993 && test "$(git -C ~/.cache/detekt-contrib/9993 diff --name-only origin/main...pr-9993 | wc -l)" -eq 2 # [HEAD=6 EXPECT==2]</automated>
    <automated>test "$(git -C ~/.cache/detekt-contrib/9993 rev-list --count 603a0f65f7..pr-9993)" -eq 1 && git -C ~/.cache/detekt-contrib/9993 merge-base --is-ancestor 603a0f65f7 pr-9993 # [HEAD=0 EXPECT==1]</automated>
    <automated>M=$(mktemp -d) && git -C ~/.cache/detekt-contrib/9993 worktree add -q --detach "$M/merge" pr-9993 && git -C "$M/merge" merge -q --no-edit origin/main && for s in checks e2e; do awk -v s="$s" '$0 ~ "^<.-- .block:" s "[.]sh" {f = 0} f && !/^`````/ {print} $0 ~ "^<.-- block:" s "[.]sh" {f = 1}' .planning/quick/261227-peh-bring-up-0035-up-to-date-with-the-publis/261227-peh-PLAN.md > "$M/$s.sh" && test -s "$M/$s.sh" && JAVA_HOME=$(/usr/libexec/java_home -v 21) bash "$M/$s.sh" "$M/merge" "$M/$s" || exit 1; done && git -C ~/.cache/detekt-contrib/9993 worktree remove --force "$M/merge"</automated>
  </verify>
  <done>The branch `pr-9993` of the clone holds one new commit on top of `603a0f65f7`, and its diff against the merge base with upstream `main` names only the two files of the patch. The new test failed without the message, `checks.sh` ended with "all checks pass", every line of `e2e.sh` says "ok", and nothing was pushed.</done>
</task>

<task type="checkpoint:decision" gate="blocking-human">
  <name>Checkpoint (orchestrator and author): reviews, substance of the replies, approval and publication</name>
  <decision>What does the author answer to `3flex`, does the author approve the commit, its contract and the texts, and are they published?</decision>
  <context>
    **Before the approval.** The orchestrator repeats the search of `upstream-contribution`, has the commit and the texts reviewed as `independent-reviews` says, with the examples of "How people write there" in the briefs, and opens the diff for the author. The contract that the reviews use is the block `rec-contract`.

    **`widens the contract`, a decision on its own.** A user of the CLI, who was outside of the contract before, sees the message too, because it comes from core. This plan proposes it: `3flex` names everybody who runs the CLI directly as a reason for the warning, and only core knows which versions detekt ends up with.

    **The substance of the replies, asked and not only approved.** The AI policy of detekt wants human judgment to guide the conversation. So ask the author what to say on each point, with the proposal of this plan beside it, and reword the drafts where the answer differs:
    1. The message goes less far than the proposal of `3flex` in two ways. Without type resolution there is none, as the author decided on 2026-12-27. For a missing API version alone there is none either, which this plan proposes, because the compiler derives that version and detekt already uses the right one. The reply names both and offers the other way for the second.
    2. The maintainers may close #9992 with this pull request, because Kotlin 2.5.20 does the rest.
    3. The change of the migration guide is gone, and a text for the documentation comes in a pull request of its own if they want one.
    4. The plugin gets no functional and no multiplatform test, because it is unchanged. A test in `detekt-cli` covers the message.

    **The other decisions, with the recommendation of this plan:**
    1. `3flex` is asked for the review again. Recommended, and `cortinico` as well, because the approval of 2026-12-24 is for code that is gone.
    2. The fix for the hidden CLI error becomes a pull request of its own once #9993 is merged or closed (the todo of Task 3).

    **Gaps of the skill `contribute-to-detekt`.** It has no check commands for a change in `detekt-core` or `detekt-cli`, and it does not say how a reworked pull request updates its branch. The block `skill.patch` proposes a text for both. The author decides on each, and Task 3 applies what the author accepts.

    **When the author changes the code or a decision**, the unpublished commit is amended, the verify of Task 1 runs again, and the blocks that tell it change in this plan before the publication: `detekt.patch`, `rec-contract` (difference and boundary, and a run of CodeRabbit when there was one), `rec-fix` (the current version, the checks, the reviewers that were asked), `others.patch` (todo), `skill.patch`. The title, the body and the replies need no change in the plan, because Task 2 takes them from GitHub.

    **The publication**, by `change-outside-services` and after the approval, in this order: push the commit to the branch `fix/type-resolution-default-language-version` of the fork with a plain `git push`, replace the title and the body, answer the two inline comments in their own threads (5066013387 with `reply-guide`, 5066021657 with `reply-tests`), post the main reply as a comment, and request the review again.
  </context>
  <options>
    <option id="published">
      <name>Published</name>
      <pros>Tasks 2 and 3 record what GitHub shows.</pros>
      <cons>None.</cons>
    </option>
    <option id="rework">
      <name>Rework</name>
      <pros>Accepted findings go into the commit and the texts, then the reviews and the approval repeat.</pros>
      <cons>After two rounds without an end the author decides how to go on.</cons>
    </option>
    <option id="stop">
      <name>Stop</name>
      <pros>The author or a maintainer wants another approach.</pros>
      <cons>The record keeps the state of 2026-12-15 until a new plan.</cons>
    </option>
  </options>
  **Outcome of 2026-12-27.** Published as `d3b8221c8e`, with one main reply (8123879295). The author dropped the two inline answers, because the code and the text that those comments are about are gone, and the offer of a message for a missing API version alone, because the compiler derives that version. The author agreed that users of the CLI see the message, and accepted no other widening. The blocks that Tasks 2 and 3 use were corrected to this outcome. The blocks of Task 1 (`detekt.patch`, `pr-body` and the replies) keep the earlier forms, and the published texts stand in UP-0035.
  <resume-signal>"published" with the id of the main reply, the day on which the author decided the widening of the contract, and the finished Markdown text of the reviews for the record: when they ran and on which commit, one line for each pass, and one table of the findings with the columns Finding, Inside contract? and Answer. Otherwise "rework" with the accepted findings, or "stop" with the reason.</resume-signal>
</task>

<task type="auto">
  <name>Task 2: Write UP-0035 from what was published and prove it against GitHub</name>
  <files>docs/upstream/0035-detekt-plugin-default-language-version.md, config/vale/styles/config/vocabularies/Courses/accept.txt</files>
  <precondition>The checkpoint returned "published" with the id of the main reply, the day of the decision on the widening and the text of the reviews, and `gh auth status` succeeds.</precondition>
  <action>
    1. Extract the blocks `record.py` and `compare.py` into `$W`, and write the text of the reviews from the checkpoint to `$W/reviews.md` as it was given.
    2. Run `compare.py` with `python3 -I` before any change. It must exit with 1 and list the differences, which shows that the check can fail.
    3. Run `record.py` with `python3 -I`, the path of this plan, the id of the main reply, `$W/reviews.md` and the day on which the author decided the widening, as YYYY-MM-DD. It keeps the lines of the record that are still true, takes the other sections from the blocks and fills in that day, and from GitHub the commit, its base, the date and the published texts. It stops when the pull request is closed or has a newer answer. Then the sentences on what the pull request waits for are out of date, so report the answer to the orchestrator.
    4. Read the result once from the section Contract to the end. Compare the section "The review of 2026-12-27 and the current version" with the published commit, and report a sentence that does not hold instead of rewording it.
    5. In `config/vale/styles/config/vocabularies/Courses/accept.txt` change the entry `Kotlin` to `(?i)Kotlin`, because the product key `kotlin` of the record is a front matter value (ADR-0019, section Consequences).
    6. Run `mise x -- ./gradlew spotlessApply --console=plain`, which aligns the tables, then the verify below, and commit these two files with the message of the block `commit-record`.
  </action>
  <verify>
    <automated>T=$(mktemp) && awk '/^<.-- .block:compare[.]py/{f=0} f && !/^`````/{print} /^<.-- block:compare[.]py/{f=1}' .planning/quick/261227-peh-bring-up-0035-up-to-date-with-the-publis/261227-peh-PLAN.md > "$T" && test -s "$T" && python3 -I "$T"</automated>
    <automated>mise x -- ./gradlew spotlessCheck checkUpstreamRecords --console=plain</automated>
    <automated>mise x -- vale --no-global --config .vale.ini docs/upstream/0035-detekt-plugin-default-language-version.md</automated>
  </verify>
  <done>`compare.py` prints "the record agrees with GitHub": the titles and bodies of #9992 and #9993, the reply and the quotes of the reviews equal GitHub, and the review of `3flex` is requested again. Vale has no error in it, and the record is committed with the vocabulary.</done>
</task>

<task type="auto">
  <name>Task 3: Make ADR-0035, the todo and the work plan agree with the record, and close the gaps of the skill</name>
  <files>docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md, .planning/todos/pending/2026-12-15-offer-detekt-a-fix-for-the-hidden-cli-argument-error.md, .planning/notes/2026-12-20-full-work-plan-to-phase-4.md, .claude/skills/contribute-to-detekt/SKILL.md</files>
  <action>
    1. Extract the block `others.patch`, replace its three date fields with the date in the front matter field `updated` of UP-0035, and apply it with `git apply`. It changes three files:
       - ADR-0035: the revisit note waits for Kotlin 2.5.20 and leaves the criteria to the record, a dated note says that no decision changed, and the front matter gets the same date.
       - The todo on the hidden CLI argument error: which builds meet the unclear failure, that Kotlin 2.5.20 makes it more common, and that a pull request of its own follows once #9993 is merged or closed.
       - The work plan, section "Waits on outside people": the row of that todo names the same event.
    2. Commit the three files with the message of the block `commit-others`.
    3. Apply the block `skill.patch` with `git apply` and commit the skill with the message of the block `commit-skill`. It adds the checks of core and the CLI and the section "Update a pull request after a review", and it renews the refresh note. The description of the skill stays, so `.claude/CLAUDE.md` is not generated again.
    4. Run the commands of the verify on the committed content. The full lint needs Docker and takes a few minutes; run it in the foreground with a timeout that is long enough.
  </action>
  <verify>
    <automated>T=$(mktemp) && awk '/^<.-- .block:others[.]patch/{f=0} f && !/^`````/{print} /^<.-- block:others[.]patch/{f=1}' .planning/quick/261227-peh-bring-up-0035-up-to-date-with-the-publis/261227-peh-PLAN.md | sed "s/@DATE@/$(sed -n 's/^updated: "\(.*\)"$/\1/p' docs/upstream/0035-detekt-plugin-default-language-version.md)/" > "$T" && test -s "$T" && patch -R -p1 -f -s -F0 --dry-run -i "$T"</automated>
    <automated>T=$(mktemp) && awk '/^<.-- .block:skill[.]patch/{f=0} f && !/^`````/{print} /^<.-- block:skill[.]patch/{f=1}' .planning/quick/261227-peh-bring-up-0035-up-to-date-with-the-publis/261227-peh-PLAN.md > "$T" && test -s "$T" && patch -R -p1 -f -s -F0 --dry-run -i "$T"</automated>
    <automated>mise x -- ./gradlew spotlessApply checkUpstreamRecords checkAdrs :architecture-rules:architectureTest :code-rules:architectureTest --console=plain</automated>
    <automated>git diff --exit-code -- docs .claude/skills</automated>
    <automated>mise x -- scripts/lint.sh</automated>
  </verify>
  <done>The reversed patches apply, so every edit is in place. The Gradle checks pass and leave the documents and the skill unchanged, and the full `scripts/lint.sh` passes on the committed content.</done>
</task>

</tasks>

<rule_owners>
Who owns each rule that this plan touches:

- Form and lifecycle of an upstream record: ADR-0013 and `docs/templates/upstream-record.md`.
- Contract, reviews, approval and publication of an upstream change: ADR-0030, with the steps in `upstream-contribution`.
- Rules, checks and style of detekt/detekt: its own files, then the skill `contribute-to-detekt`, which gets the two
  missing parts here.
- Which update names a record: the field `product` of the record, by ADR-0013 and ADR-0031. The spelling that Vale
  accepts there: ADR-0019.
- The removal criteria of the workaround: UP-0035 alone. ADR-0035 cites them.
- An update note of an ADR together with its date: `docs/templates/adr.md`.

The review questions of ADR-0029, section Confirmation, for each artifact:

| Artifact | One purpose | Written only here | Links to owners, no ring | Name |
| --- | --- | --- | --- | --- |
| `Lifecycle.kt` of detekt | Runs one analysis and checks its input first | The message stands there once, for the CLI and Gradle alike | Reads the settings, as the check beside it does | The new function says what it does |
| UP-0035 | One upstream case: defect, workaround, criteria, pull request | Yes. The logs of old versions leave it | Cites ADR-0030, the todo and its own history; the marker cites it | Unchanged, still the defect |
| `accept.txt` | The terms that Vale accepts | The entry stands once | Cites nothing; ADR-0019 owns its rules | Unchanged |
| ADR-0035 | The rule set of detekt and its gate | The criteria stand only in the record | Cites the record, which does not cite the ADR for them | Unchanged |
| The todo | Work that is left for detekt after #9993 | Which builds meet the failure stands only here | Cites the record | Unchanged |
| `contribute-to-detekt` | What work in detekt/detekt needs | The new commands stand only there and point to the block of the plugin for the rest | Cites pull requests of detekt; no other skill repeats it | Unchanged |
| The row of the work plan | What the todo waits for | A short pointer to the condition of the todo | Names the todo by its title | Unchanged |
</rule_owners>

<threat_model>
ASVS level 1, block on high.

## Trust Boundaries

| Boundary | Description |
| --- | --- |
| This machine to GitHub | A commit and five texts leave it in the author's name, only at the checkpoint |
| GitHub to the checkout | Texts of other people are read, compared and quoted, never executed or followed |
| This plan to the shell | Four scripts and three patches from the blocks are used in the clone and in the checkout |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
| --- | --- | --- | --- | --- | --- |
| T-peh-01 | Tampering | the published branch of #9993 | high | mitigate | No task pushes; the push waits for the author's approval and only adds a commit, so the published commits stay and GitHub refuses it when the branch moved |
| T-peh-02 | Tampering | recorded texts of #9992 and #9993 | medium | mitigate | `record.py` takes them from GitHub, `compare.py` compares them after the formatting and fails on any difference |
| T-peh-03 | Tampering | `record.py`, `others.patch`, `skill.patch` | medium | mitigate | The script stops when the record is not the one of `5b00b6ca` or the pull request has a newer answer; `git apply` refuses a changed context |
| T-peh-04 | Information disclosure | `gh` token, paths of this machine | medium | mitigate | `gh api` reads its own login; the scripts print names of texts and never a token; the commit and the texts name no local path |
| T-peh-05 | Repudiation | decisions named as the author's | medium | mitigate | The record names only decisions that the author made on 2026-12-27 or at the checkpoint |
| T-peh-SC | Tampering | npm/pip/cargo installs | high | mitigate | No package is added; the builds of detekt resolve what its own version catalog pins |
</threat_model>

<detectors>
- api-coverage: the detector answered `detected: false`. No external API is integrated, GitHub is only read to fill and
  compare texts, so there is no coverage matrix.
- assumption-delta: the detector answered `skipped` with `phase_unresolved`, because a quick task has no roadmap phase.
  Two assumptions change shape, and the plan handles both: #9993 no longer closes #9992 (body, reply and section
  Contract), and a release of detekt no longer ends the workaround (the product key and the sections Removal criteria
  and How to verify removal of the record, and the revisit note of ADR-0035).
- schema-gate: no ORM schema or migration file is touched, so no push task is needed.
- ai-integration: the change builds no AI system, so there is no AI-SPEC.md.
</detectors>

<source_audit>
| Source | Item | Covered by |
| --- | --- | --- |
| GOAL 1 | unpublished commit on top of the published head (decision of the author of 2026-12-27), everything else back to upstream, tests that fail without it, checks of detekt on the merge with upstream main | Task 1, blocks `detekt.patch`, `checks.sh`, `e2e.sh` |
| GOAL 2 | drafts of title, body and replies | blocks `pr-title`, `pr-body`, `reply`, `reply-guide`, `reply-tests`; Task 1, step 5 |
| GOAL 3 | record and dependents tell the state after the publication | Task 2 and Task 3 |
| GOAL | reviews, approval and publication between 2 and 3 | the checkpoint |
| GOAL | removal criteria with Kotlin 2.5.20 alone, and an update of Kotlin that names the record | Task 2, blocks `rec-removal`, `record.py`; Task 3 |
| GOAL | the gaps of `contribute-to-detekt`, after the decision of the author | the checkpoint; Task 3, block `skill.patch` |
| REQ | UPS-01, UPS-03 | Task 1, Task 2 |
| RESEARCH, CONTEXT | none for this quick task | not applicable |
</source_audit>

<verification>
- `compare.py` exits with 1 before Task 2 and with 0 after it. Both results stand in the SUMMARY.
- In this repository `git diff --name-only 312d6b83` names only the six files of `files_modified`, the files of this
  quick task's directory and what the orchestrator writes.
- No Kotlin or Gradle file of this repository changes, so no Qodana run is due.
- Before the push, the orchestrator runs `mise x -- scripts/lint.sh` after the last commit.
</verification>

<success_criteria>
- A person who runs detekt with type resolution and sets no language version learns which versions detekt uses and how to
  set another one, from the CLI and from Gradle.
- A reader of UP-0035 learns what #9993 does now, why it does it that way, and what it waits for, without meeting an
  older version told as the current one.
- A reader who updates Kotlin to 2.5.20 is pointed to the record, and learns there that the workaround can go and how to
  check it.
- No other document contradicts the record.
</success_criteria>

<output>
Create `.planning/quick/261227-peh-bring-up-0035-up-to-date-with-the-publis/261227-peh-SUMMARY.md` when done
</output>

<blocks>

<!-- block:detekt.patch -->
`````diff
diff --git a/detekt-cli/src/test/kotlin/dev/detekt/cli/runners/RunnerSpec.kt b/detekt-cli/src/test/kotlin/dev/detekt/cli/runners/RunnerSpec.kt
index 8e71451..9354bcc 100644
--- a/detekt-cli/src/test/kotlin/dev/detekt/cli/runners/RunnerSpec.kt
+++ b/detekt-cli/src/test/kotlin/dev/detekt/cli/runners/RunnerSpec.kt
@@ -10,9 +10,12 @@ import org.assertj.core.api.Assertions.assertThat
 import org.assertj.core.api.Assertions.assertThatCode
 import org.assertj.core.api.Assertions.assertThatIllegalStateException
 import org.assertj.core.api.Assertions.assertThatThrownBy
+import org.jetbrains.kotlin.config.LanguageVersion
 import org.junit.jupiter.api.Nested
 import org.junit.jupiter.api.Test
 import org.junit.jupiter.api.io.TempDir
+import org.junit.jupiter.params.ParameterizedTest
+import org.junit.jupiter.params.provider.ValueSource
 import java.io.File
 import java.io.PrintStream
 import java.nio.file.Files
@@ -332,6 +335,32 @@ class RunnerSpec {
         }
     }
 
+    @Nested
+    inner class `with type resolution` {
+        private val path = resourceAsPath("cases/CleanPoko.kt").toString()
+        private val args = arrayOf("--input", path, "--analysis-mode", "full")
+
+        @Test
+        fun `reports the language and API version it uses when no language version is set`() {
+            val outPrintStream = StringPrintStream()
+
+            executeDetekt(*args, "--api-version", "2.3", out = outPrintStream)
+
+            assertThat(outPrintStream.toString())
+                .contains("language version ${LanguageVersion.LATEST_STABLE} and API version 2.3")
+        }
+
+        @ParameterizedTest
+        @ValueSource(strings = ["--language-version 2.3", "-language-version 2.3", "-language-version=2.3"])
+        fun `reports no version when a language version is set`(languageVersion: String) {
+            val outPrintStream = StringPrintStream()
+
+            executeDetekt(*args, *languageVersion.split(" ").toTypedArray(), out = outPrintStream)
+
+            assertThat(outPrintStream.toString()).isEmpty()
+        }
+    }
+
     @Nested
     inner class CompilerArgs {
         @Test
diff --git a/detekt-core/src/main/kotlin/dev/detekt/core/tooling/Lifecycle.kt b/detekt-core/src/main/kotlin/dev/detekt/core/tooling/Lifecycle.kt
index c5830f2..e4a6fdd 100644
--- a/detekt-core/src/main/kotlin/dev/detekt/core/tooling/Lifecycle.kt
+++ b/detekt-core/src/main/kotlin/dev/detekt/core/tooling/Lifecycle.kt
@@ -36,6 +36,7 @@ internal class Lifecycle(
         measure(Phase.ValidateConfig) { checkConfiguration(settings, baselineConfig) }
         val filesToAnalyze = measure(Phase.Parsing) { settings.ktFiles }
         if (settings.spec.projectSpec.analysisMode == AnalysisMode.Full) {
+            warnIfLanguageVersionIsNotSet()
             measure(Phase.ValidateClasspath) { validateClasspath(filesToAnalyze) }
         }
         val analysisMode = settings.spec.projectSpec.analysisMode
@@ -60,6 +61,19 @@ internal class Lifecycle(
         return measure(Phase.Reporting) { handleReportingExtensions(settings, result) }
     }
 
+    private fun warnIfLanguageVersionIsNotSet() {
+        val spec = settings.spec.compilerSpec
+        if (spec.languageVersion != null || spec.freeCompilerArgs.any { it.startsWith("-language-version") }) return
+
+        val effective = settings.languageVersionSettings
+        settings.info(
+            "No language version is set. The code is analyzed with language version ${effective.languageVersion} and " +
+                "API version ${effective.apiVersion}.\nRun detekt CLI with --language-version or set " +
+                "`kotlin { compilerOptions { languageVersion = ... } }` in Gradle to use the version your project " +
+                "compiles with."
+        )
+    }
+
     private fun validateClasspath(files: List<KtFile>) {
         val collector = DetektMessageCollector(
             minSeverity = CompilerMessageSeverity.ERROR,
`````
<!-- /block:detekt.patch -->

<!-- block:commit-detekt -->
`````text
Report a missing language version instead of passing a default

The Gradle plugin, its tests and the migration guide lose the changes of the earlier commits. detekt now says which versions it uses when none is set, so a run of the CLI says it too.

Co-Authored-By: Claude Opus 5.6 <noreply@anthropic.com>
`````
<!-- /block:commit-detekt -->

<!-- block:checks.sh -->
`````bash
#!/usr/bin/env bash
# Runs the checks of detekt for a change in detekt-core and detekt-cli.
# Usage: checks.sh <checkout of detekt> <directory for the logs>
set -euo pipefail
cd "$1"
LOGS=$2
mkdir -p "$LOGS"
step() {
  local name=$1
  shift
  if ./gradlew "$@" --console=plain >"$LOGS/$name.log" 2>&1; then
    echo "ok      $name"
  else
    echo "FAILED  $name, see $LOGS/$name.log"
    return 1
  fi
}
step build build -PenablePTS=false -PwarningsAsErrors=true
step detekt detektMain detektTest detektFunctionalTest detektTestFixtures
step dependencies buildHealth :detekt-gradle-plugin:buildHealth
step publish publishToMavenLocal
step gradle-plugin -pdetekt-gradle-plugin build -x detekt -PenablePTS=false -PwarningsAsErrors=true
step own-rules :detekt-cli:runWithArgsFile
echo "all checks pass"
`````
<!-- /block:checks.sh -->

<!-- block:e2e.sh -->
`````bash
#!/usr/bin/env bash
# Runs the detekt of a checkout in small Gradle builds and counts how often it says that no language version is set.
# Usage: e2e.sh <checkout of detekt> <work directory>
set -euo pipefail
CLONE=$(cd "$1" && pwd)
mkdir -p "$2"
WORK=$(cd "$2" && pwd)
REPO="-Dmaven.repo.local=$WORK/m2"
FAILED=0
(cd "$CLONE" && ./gradlew publishToMavenLocal "$REPO" --console=plain) >"$WORK/publish.log" 2>&1
VERSION=$(sed -n 's/.*<release>\(.*\)<\/release>.*/\1/p' "$WORK/m2/dev/detekt/detekt-cli/maven-metadata-local.xml")

# check <name> <Kotlin plugin> <its version> <body of the kotlin block> <task> <expected messages>
check() {
  local dir="$WORK/e2e/$1" module count
  rm -rf "$dir"
  mkdir -p "$dir"
  cat >"$dir/settings.gradle.kts" <<X
pluginManagement { repositories { mavenLocal(); gradlePluginPortal(); mavenCentral() } }
dependencyResolutionManagement { repositories { mavenLocal(); mavenCentral() } }
rootProject.name = "$1"
include(":a", ":b")
X
  echo "plugins { kotlin(\"$2\") version \"$3\" apply false; id(\"dev.detekt\") version \"$VERSION\" apply false }" \
    >"$dir/build.gradle.kts"
  for module in a b; do
    mkdir -p "$dir/$module/src/main/kotlin" "$dir/$module/src/commonMain/kotlin"
    echo "val $module = 1" >"$dir/$module/src/main/kotlin/Main.kt"
    echo "val $module = 1" >"$dir/$module/src/commonMain/kotlin/Main.kt"
    printf 'plugins { kotlin("%s"); id("dev.detekt") }\ndetekt { ignoreFailures = true }\nkotlin { %s }\n' "$2" "$4" >"$dir/$module/build.gradle.kts"
  done
  echo "org.gradle.jvmargs=-Xmx1g -XX:MaxMetaspaceSize=1g -XX:HeapDumpPath=$WORK" >"$dir/gradle.properties"
  (cd "$dir" && "$CLONE/gradlew" --no-daemon "$5" --rerun-tasks "$REPO" --console=plain) >"$dir.log" 2>&1 || {
    echo "FAILED  $1: the build failed, see $dir.log"
    FAILED=1
    return
  }
  count=$(grep -c "^No language version is set" "$dir.log" || true)
  if [ "$count" -eq "$6" ]; then
    echo "ok      $1: $5 of two modules said it $count times"
  else
    echo "FAILED  $1: $5 of two modules said it $count times instead of $6, see $dir.log"
    FAILED=1
  fi
}

check resolved jvm 2.5.0 "" detektMain 2
check light jvm 2.5.0 "" detekt 0
check multiplatform multiplatform 2.5.0 "jvm()" detektMainJvm 2
check version-set jvm 2.4.21 \
  "compilerOptions { languageVersion = org.jetbrains.kotlin.gradle.dsl.KotlinVersion.KOTLIN_2_4 }" detektMain 0
exit "$FAILED"
`````
<!-- /block:e2e.sh -->

<!-- block:pr-title -->
`````text
Warn when no language version is set for type resolution
`````
<!-- /block:pr-title -->

<!-- block:pr-body -->
`````markdown
When a build sets no Kotlin language version, the Gradle plugin passes none to detekt. The same happens when the CLI runs without `--language-version`. detekt then analyzes the code with the language version of the Kotlin it is built on. When the project compiles with another version, detekt can report compiler errors in code that compiles, as in #9992, and nothing in the output points to the reason.

Now detekt says which versions it uses and how to set another one:

```
No language version is set. The code is analyzed with language version 2.5 and API version 2.5.
Run detekt CLI with --language-version or set `kotlin { compilerOptions { languageVersion = ... } }` in Gradle to use the version your project compiles with.
```

It only does so with type resolution. The plain `detekt` task never gets a version (#7471), so the message would appear there in every build. It also stays silent when only the API version is missing, because the compiler derives that one from the language version.

In a Gradle build each type resolution task prints the message until the build sets a language version or moves to Kotlin 2.5.20, which will set both versions on the compile tasks ([KT-92039](https://youtrack.jetbrains.com/issue/KT-92039)). The versions detekt uses don't change here, so until then the errors of #9992 stay as well.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
`````
<!-- /block:pr-body -->

<!-- block:reply -->
`````markdown
Good idea, that's simpler. With COMMIT, detekt prints the language and API version it uses when no language version is set. It's in core, so the CLI has it too.

This goes less far than what you proposed, in two ways. It only prints with type resolution, because the plain `detekt` task never gets a version (#7471) and would print the message in every build, even with Kotlin 2.5.20. And it prints nothing when only the API version is missing, because the compiler derives that one from the language version, so detekt already uses the right one. If you'd rather see the message for a missing API version too, that's one more condition.

detekt still uses the same versions as before, so I took `Fixes #9992` out of the description. Kotlin 2.5.20 takes care of the rest, so I'm fine with closing the issue together with this PR.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
`````
<!-- /block:reply -->

<!-- block:reply-guide -->
`````markdown
Makes sense, removed in COMMIT. If the docs should still say something about this, I'll do it in a new PR.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
`````
<!-- /block:reply-guide -->

<!-- block:reply-tests -->
`````markdown
With COMMIT this PR doesn't change the plugin any more, so there's nothing left to test there, KMP included. The message comes from core, and `RunnerSpec` checks it by running the CLI.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
`````
<!-- /block:reply-tests -->

<!-- block:rec-symptom -->
`````markdown
and `:contracts-kernel` (`detektMain`, `detektTest`). The errors were of two kinds, and only the smaller kind goes away
when detekt gets another language version. Name-based destructuring (`(val prefix, val uuid) = ...`,
`val [uuid, window] = ...`) was reported as
`the feature "name based destructuring" is experimental and should be enabled explicitly`, because Kotlin 2.5 made it
stable and Kotlin 2.4.10, which detekt 2.0.0-alpha.7 bundles, still marks it experimental. It made up 178 of the 181
errors counted in that run, and no language version clears it: detekt's compiler 2.4.10 reports the feature as
experimental whatever version it is given (the control run below shows it), so it needed the bridge flag described under
Workaround until detekt itself ran on Kotlin 2.5. The other 3 errors are the `Uuid.generateV4` and `Uuid.generateV7`
factories, reported as `this declaration needs opt-in` because they need no opt-in at API version 2.5. They disappear
when detekt is given language and API version 2.5, which the workaround does, and that is why the reproduction below
uses the `Uuid` factories.

Observed again outside this repository on 2026-12-14 (Minimal reproduction below): detekt 2.0.0-alpha.7 prints the
header and passes no language version, an explicit language and API version in the compile task clears it, and detekt
2.0.0-alpha.8 prints no header only because it is built on Kotlin 2.5.0. Its plugin still passes no language version.
`SharedTasks.kt` is byte-identical at the tag `v2.0.0-alpha.8` and at `main` (`243ae073`, pushed 2026-12-13): it sets
the `languageVersion` and `apiVersion` conventions of both registration functions from the compile task only, with no
fallback.

The gap is open whenever the Kotlin Gradle plugin's default language version differs from the Kotlin that the latest
detekt bundles. So it can come back with each Kotlin language release, until Kotlin 2.5.20 sets both versions on the
compile tasks (Removal criteria).
`````
<!-- /block:rec-symptom -->

<!-- block:rec-workaround -->
`````markdown
`build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts` hands each type-resolved detekt task the versions the
compile task uses. `effectiveLanguageVersion` is the language version of the compile task, or `KotlinVersion.DEFAULT`
when that task sets none. Below the marker, the `languageVersion` convention of the detekt task takes it, and the
`apiVersion` convention takes the API version of the compile task, or else the same language version, which is what the
compiler does when a build sets none. `KotlinVersion.DEFAULT` is the right default here, because no module selects
another compiler through `kotlin.compilerVersion`.

Observed in this repository on 2026-12-14 (HEAD `c6b2c844`, detekt 2.0.0-alpha.7, Kotlin Gradle plugin 2.5.0, no module
sets a language or API version): `./gradlew :contracts-kernel:detektMain --rerun` with detekt's debug output switched on
by an init script (no repository file changed) printed a command line with `--analysis-mode full`, `--language-version
2.5` and `--api-version 2.5`, so our `orElse(KotlinVersion.DEFAULT)` fallback hands detekt the plugin default (2.5)
although the compile task sets no version. The same command line carries the bridge flag
`-Xname-based-destructuring=only-syntax`.
`````
<!-- /block:rec-workaround -->

<!-- block:rec-removal -->
`````markdown
## Removal criteria

The workaround of this repository can go when its build is on Kotlin 2.5.20 or later. From that version on, the Kotlin
Gradle plugin sets the language version and the API version of every compile task
([KT-92039](https://youtrack.jetbrains.com/issue/KT-92039)), and the detekt plugin already passes on what the compile
task sets (Root cause). On 2026-12-27 the newest stable release is 2.5.0. KT-92039 is planned for 2.5.20-Beta2: with
2.5.20-Beta1 the detekt tasks still get no version (probe of 2026-12-27), because KT-85938, which that release contains,
sets the versions only for a compiler selected through `kotlin.compilerVersion`.

Then delete the two conventions, `effectiveLanguageVersion`, `compileOptions` and the marker.

No release of detekt ends the need. The pull request of this record changes what detekt says about the versions, not
which versions it uses. That is why the record names `kotlin` as its product, although the gap is in detekt: a pull
request that bumps `kotlin` shows this record in its advisory (ADR-0031).

## How to verify removal

In a scratch copy of this repository without the two conventions, on Kotlin 2.5.20 or later, run
`./gradlew :contracts-kernel:detektMain --rerun` with detekt's debug output. The record is resolved when the printed
command line carries `--language-version` and `--api-version`, both with the default of the Kotlin Gradle plugin (`2.5`
for Kotlin 2.5.20), and the output has no `compiler errors found during analysis` line. A detekt release that contains
the pull request shows the opposite case by itself: it prints `No language version is set.` when the version is missing.
`````
<!-- /block:rec-removal -->

<!-- block:rec-prior-9410 -->
`````markdown
- [#9410](https://github.com/detekt/detekt/pull/9410), merged 2026-06-17: the CLI accepts only API and language versions
  that the bundled compiler supports (2.0 to 2.5 at the time). So a project on an older Kotlin version cannot tell
  detekt its own version, and gets the CLI's rejection when it tries.
`````
<!-- /block:rec-prior-9410 -->

<!-- block:rec-prior-end -->
`````markdown
- [#9948](https://github.com/detekt/detekt/pull/9948), open: analyses the source sets of a project that targets several
  platforms as separate modules. It touches the compiler configuration in `detekt-core`, but not the place of the
  message, so it is no competing change.

Reported on 2026-12-14, after a last search that found no new report or competing pull request:

- [#9992](https://github.com/detekt/detekt/issues/9992), the issue, from the issue draft below.
- [#9993](https://github.com/detekt/detekt/pull/9993), the pull request (section Upstream fix).

No search is recorded for the texts of 2026-12-15 and of the morning of 2026-12-27. The one of 2026-12-27 for the
current version covered the issues and pull requests in every state through the GitHub search API
(`"language version" warn` since 2026-06-01, `"effective" "language version"`, `"--language-version"`, `"KT-85938"`,
`"KT-92039"`, `"languageVersion"` and `"compiler errors found during analysis"` of the last weeks), the discussions
(`language version`) and the files of all 34 open pull requests. Nothing reports the gap a second time or proposes such
a message. Two open pull requests touch the same file or its neighbour,
[#9892](https://github.com/detekt/detekt/pull/9892) (one line of `Lifecycle.kt`) and #9948.
`````
<!-- /block:rec-prior-end -->

<!-- block:rec-contract -->
`````markdown
## Contract

The contract of `@SHA@`, the head of the pull request since @DATE@. Core is `Lifecycle.analyze()` in
`detekt-core` at `@BASE@`, the commit of `main` from which the branch starts.

- **Difference from core.** When detekt runs with type resolution (`--analysis-mode full`) and gets no language version,
  it prints the language version and the API version that it uses, and how to set another one. A language version counts
  as set when it comes as `--language-version` or as `-language-version` among the free compiler arguments.
- **Boundary.** Everything else behaves as core: the versions that detekt uses, the findings and the result of the run.
  Two cases that the proposal of `3flex` includes print nothing. Without type resolution, the plain `detekt` task and the
  source set tasks never get a version from the build, on no Kotlin version
  ([#7471](https://github.com/detekt/detekt/issues/7471)), so they would print the message in every build. When only the
  API version is missing, the compiler derives it from the language version, in the build of the project and in detekt
  alike. The fix has no documentation, because `3flex` asked for documentation changes in a pull request of their own;
  the body states the boundary.
- **Rejection.** None.
- **Changes of the contract.**
  - 2026-12-14, `498025969a`: the plugin passes the default of the Kotlin Gradle plugin, only when it can be sure that
    the CLI accepts it.
  - 2026-12-15, `a0e5d001b7`: it passes that default without the checks.
  - 2026-12-27, `603a0f65f7`: the default follows `compilerVersion`, and the API version is left to the compiler.
  - @DATE@, `@SHA@`: the plugin passes no default, and detekt reports the versions instead, by the author's
    decision of 2026-12-27 to follow the proposal of `3flex`. This `widens the contract`, a separate decision of the
    author on @WIDENED@: a user of the CLI, who was outside of it before, sees the message too.
- **Open questions to the maintainers** about the intent of core: none.

## Local CodeRabbit review

Run on 2026-12-27 with CLI 1.0.0, the pinned version, on `51e40c61dc`, the first form of the commit that became
`603a0f65f7`. It compared the branch with `main` of detekt/detekt, whose merge base was
`b8e3d969625fd8c93e67593cda86578e8a1d68e2`. The CLI said that the repository is not connected to an organization of the
account and used the free allowance. It had no findings.

ADR-0030 asks for no run, because detekt does not use CodeRabbit (checked on 2026-12-14), and `@SHA@` had none.
`````
<!-- /block:rec-contract -->

<!-- block:rec-issue-head -->
`````markdown
## Upstream issue draft

Published on 2026-12-14 as [detekt/detekt#9992](https://github.com/detekt/detekt/issues/9992), word for word, in the
headings of the template `.github/ISSUE_TEMPLATE/bug_report.md`.
`````
<!-- /block:rec-issue-head -->

<!-- block:rec-pr -->
`````markdown
## Pull request draft

Published on @DATE@ as the title and the body of [detekt/detekt#9993](https://github.com/detekt/detekt/pull/9993),
word for word. The earlier bodies are in the history of this record: the one of 2026-12-14, with its sections Solution,
Behavior change and Verification, at the commit `c78062c3`, and the one of 2026-12-15 at the commit `5b00b6ca`. The one
of the morning of 2026-12-27 is in the edit history of the pull request.

Title: @TITLE@

````markdown
@BODY@
````
`````
<!-- /block:rec-pr -->

<!-- block:rec-fix -->
`````markdown
## Upstream fix

The pull request [detekt/detekt#9993](https://github.com/detekt/detekt/pull/9993) comes from the branch
`fix/type-resolution-default-language-version` of the fork `aanbrn/detekt`. At first it changed the versions that detekt
uses, and since @DATE@ it tells the user about them. Its approach changed three times, each time after a review of
the maintainer `3flex`.

### Earlier versions

- **2026-12-14, `498025969a` and `5683203d83`.** The plugin read the range of versions that the CLI accepts at build
  time and passed the default of the Kotlin Gradle plugin only inside it. `3flex` requested changes the same day: "This
  looks like an over-engineered solution and I think this can be fixed with something much simpler."
  ([review](https://github.com/detekt/detekt/pull/9993#pullrequestreview-6339999915))
- **2026-12-15, `a0e5d001b7`.** The plugin passed that default without any check, as the language version and as the API
  version. The [reply](https://github.com/detekt/detekt/pull/9993#issuecomment-7723002002) also asked whether to fix,
  here or in a separate pull request, that Gradle hides the message of the CLI when the CLI rejects both versions.
  Nobody has answered that, and the pending todo "Offer detekt a fix for the hidden CLI argument error" tracks it.
- **2026-12-24.** `cortinico`, another maintainer, approved `a0e5d001b7`
  ([review](https://github.com/detekt/detekt/pull/9993#pullrequestreview-6500760192)).
- **2026-12-27, `603a0f65f7`.** `3flex` had pointed to the fixes of Kotlin 2.5.20 on 2026-12-26 and offered two ways: to
  document the gap or to behave as those fixes
  ([review](https://github.com/detekt/detekt/pull/9993#pullrequestreview-6517380050)). The author kept the fix in the
  code, "so that users need not configure anything". The default followed `compilerVersion`, and the migration guide
  said what to set on Kotlin 2.1 ([reply](https://github.com/detekt/detekt/pull/9993#issuecomment-8116720806)). Codex,
  two reader passes and the local CodeRabbit review had read earlier forms of it, with a longer body and reply. The
  author rejected those two texts, because they were not in the style of the project, and approved shorter ones. The
  code and the guide text that the open findings were about are gone.

The versions before `603a0f65f7`, with their contract, texts, reviews and checks, are told in full in this record as it
stood at the commit `5b00b6ca` of this repository.

### The review of 2026-12-27 and the current version

`3flex` requested changes again, two and a half hours after the reply
([review](https://github.com/detekt/detekt/pull/9993#pullrequestreview-6520981803)): "I still don't like this approach."
The review proposes instead to "add a warning if API version or language version isn't set, and report the effective API
and language version that will be used instead", in the CLI or in core, because the gap concerns everybody who runs the
CLI directly. Two inline comments ask to take the change of the migration guide
[out of the pull request](https://github.com/detekt/detekt/pull/9993#discussion_r5066013387) and to add functional
tests [for the default](https://github.com/detekt/detekt/pull/9993#discussion_r5066021657).

The author decided on the same day to follow the proposal, to warn only with type resolution, and to answer with a new
commit on top of the earlier ones instead of rewriting the branch. `@SHA@` is that commit:

- **Code.** `Lifecycle.kt` in `detekt-core` prints the message right before detekt looks for compiler errors.
- **Tests.** Two in `RunnerSpec` of `detekt-cli`: a run with type resolution and without a language version names the
  versions it uses, and a run with a language version prints nothing, for each way to set one. An older test of the same
  class expects no output from a run without type resolution.
- **Nothing else.** The commit takes back what the earlier ones changed in the Gradle plugin and its tests, the build
  files and the migration guide, so the pull request changes only the two files named above.

It goes less far than the proposal, and the boundary of the contract gives the reasons. The title and the body above
were published on @DATE@ together with
this [reply](@REPLY_URL@):

```markdown
@REPLY@
```

The two inline comments got no answer of their own, by the author's decision: the code and the text that they are about
are gone, and the reply says so.

### Reviews before the publication

@REVIEWS@

### Checks

Before the publication, on the merge of `873aab2279` with the `main` of that day (`1a5118c95a`): `./gradlew build`, the detekt tasks of all modules, `buildHealth` and the build of the Gradle plugin with its
functional tests passed, with JDK 21. The Android tests were skipped, because no Android SDK is installed. The first new
test fails without the message, and the second when detekt does not look for a language version that is set.

`@SHA@` replaced that commit before the publication. It differs only in how the source builds the string of the message
and in the names of the tests, so only the tests of core and the CLI and their detekt tasks ran again. The CI of the
pull request then passed on `@SHA@` in all 21 checks.

Small Gradle builds of two modules ran the detekt of that merge. On Kotlin 2.5.0 without a version, `detektMain` and
the `detektMainJvm` of modules with `kotlin("multiplatform")` print the message once for each module, and the plain
`detekt` prints nothing. On Kotlin 2.4.21 with `languageVersion` set to 2.4, as the message advises, `detektMain` prints
nothing either.

### What the pull request waits for

The review of `3flex`, which the author requested again on @DATE@. Until it comes, the changes that `3flex`
requested block the merge.

When the pull request is merged, the case stays open, because detekt still uses its own version. It ends with Kotlin
2.5.20 (Removal criteria).
`````
<!-- /block:rec-fix -->

<!-- block:rec-follow-up -->
`````markdown
Recommendation: worth proposing, as its own feature issue, and not before the maintainers have settled the pull request
of this record. It has to be opt-in and off by default, because the open reports above show causes that a project cannot
fix today, and a hard failure would break builds that pass now; its name and default are the maintainers' call. Kotlin
2.5.20 removes the cause that this repository met, which makes the option less urgent for most users. Nothing of it is
in the pull request.
`````
<!-- /block:rec-follow-up -->

<!-- block:record.py -->
`````python
"""Writes UP-0035 from the committed lines that stay, the blocks of the plan and the texts that GitHub shows.

Usage: record.py <plan> <id of the main reply> <file with the reviews> <day on which the author decided the widening>
"""
import json
import pathlib
import re
import subprocess
import sys

RECORD = pathlib.Path("docs/upstream/0035-detekt-plugin-default-language-version.md")
OURS = {"aanbrn", "detekt-ci"}
plan, reply_id, reviews, widened = sys.argv[1:]
plan, reviews = pathlib.Path(plan).read_text(), pathlib.Path(reviews).read_text()


def run(*command):
    return subprocess.run(command, check=True, stdout=subprocess.PIPE, text=True).stdout


def github(path):
    return json.loads(run("gh", "api", "repos/detekt/detekt/" + path))


def text(value):
    return value.replace("\r\n", "\n").strip()


old = run("git", "show", f"5b00b6ca:{RECORD}")
if old != RECORD.read_text():
    sys.exit("the record is not the one of 5b00b6ca: stop and report")
old = old.splitlines(keepends=True)

pull, reply = github("pulls/9993"), github(f"issues/comments/{reply_id}")
answers = github("issues/9993/comments?per_page=100") + github("pulls/9993/reviews?per_page=100")
later = [
    answer["html_url"]
    for answer in answers
    if (answer.get("created_at") or answer["submitted_at"]) > reply["created_at"]
    and answer["user"]["login"] not in OURS
]
if pull["state"] != "open" or later:
    sys.exit(f"#9993 is {pull['state']} and has newer answers {later}: the texts of the plan are out of date, stop")

sha = pull["head"]["sha"]
values = {
    "SHA": sha[:10],
    "BASE": github(f"compare/{pull['base']['ref']}...{sha}")["merge_base_commit"]["sha"][:10],
    "DATE": reply["created_at"][:10],
    "WIDENED": widened,
    "TITLE": text(pull["title"]),
    "BODY": text(pull["body"]),
    "REPLY": text(reply["body"]),
    "REPLY_URL": reply["html_url"],
    "REVIEWS": text(reviews),
}


def keep(first, last):
    return "".join(old[first - 1 : last])


def block(name):
    found = re.search(rf"^<!-- block:{name} -->\n`{{5}}\w+\n(.*?)^`{{5}}\n<!-- /block:{name} -->$", plan, re.S | re.M)
    return re.sub(r"@([A-Z0-9_]+)@", lambda name: values[name[1]], found[1])


RECORD.write_text(
    keep(1, 2)
    + 'product: "kotlin"\nproduct-version: "2.5.0"\n'
    + keep(5, 8)
    + f'updated: "{values["DATE"]}"\n'
    + keep(10, 28)
    + block("rec-symptom")
    + keep(50, 208)
    + block("rec-workaround")
    + keep(222, 232)
    + block("rec-removal")
    + keep(246, 295)
    + block("rec-prior-9410")
    + keep(300, 302)
    + block("rec-prior-end")
    + "\n"
    + block("rec-contract")
    + "\n"
    + block("rec-issue-head")
    + keep(444, 546)
    + block("rec-pr")
    + "\n"
    + block("rec-fix")
    + keep(1004, 1015)
    + block("rec-follow-up")
)
print(f"UP-0035 tells the state of {values['SHA']}, published on {values['DATE']}")
`````
<!-- /block:record.py -->

<!-- block:compare.py -->
`````python
"""Compares the texts of #9992 and #9993 that UP-0035 records with GitHub."""
import json
import re
import subprocess
import sys

RECORD = "docs/upstream/0035-detekt-plugin-default-language-version.md"
CURRENT = "The review of 2026-12-27 and the current version"
problems = []


def github(path):
    run = subprocess.run(["gh", "api", "repos/detekt/detekt/" + path], capture_output=True, text=True)
    if run.returncode != 0:
        sys.exit(f"cannot read {path} from GitHub: {run.stderr.strip()}")
    return json.loads(run.stdout)


def flat(text):
    return re.sub(r"\s+", " ", text)


record = open(RECORD, encoding="utf-8").read()
sections, heading, fence = {"": []}, "", None
for line in record.split("\n"):
    ticks = re.match(r"`{3,}", line)
    if ticks and fence is None:
        fence = ticks.group()
    elif fence is not None and line == fence:
        fence = None
    elif fence is None and re.match(r"#{2,3} ", line):
        heading = line.lstrip("# ")
        sections[heading] = []
    sections[heading].append(line)
sections = {name: "\n".join(lines) for name, lines in sections.items()}
whole = flat(record)


def recorded(section, pattern):
    found = re.search(pattern, sections.get(section, ""), re.S | re.M)
    return found[1] if found else ""


def same(name, section, pattern, published):
    if not published.strip() or recorded(section, pattern) != published.replace("\r\n", "\n").strip():
        problems.append(f"{name}: the record differs from GitHub")


TITLE, BODY = r"^Title: (.*?)$", r"^````markdown\n(.*?)\n````$"
issue, pull = github("issues/9992"), github("pulls/9993")
same("title of #9992", "Upstream issue draft", TITLE, issue["title"])
same("body of #9992", "Upstream issue draft", BODY, issue["body"])
same("title of #9993", "Pull request draft", TITLE, pull["title"])
same("body of #9993", "Pull request draft", BODY, pull["body"])
answers = re.findall(
    r"\]\(\S+#(issuecomment-|discussion_r)(\d+)\):\n\n```markdown\n(.*?)\n```$", sections.get(CURRENT, ""), re.S | re.M
)
if len(answers) != 1:
    problems.append(f"the current version has {len(answers)} answers to the review instead of 1")
for kind, number, answer in answers:
    path = "issues/comments/" if kind == "issuecomment-" else "pulls/comments/"
    if answer != github(path + number)["body"].replace("\r\n", "\n").strip():
        problems.append(f"the answer {number}: the record differs from GitHub")

published = recorded("Contract", r"since (\d{4}-\d\d-\d\d)\.")
requests = [
    event["created_at"][:10]
    for event in github("issues/9993/events?per_page=100")
    if event["event"] == "review_requested" and event["requested_reviewer"]["login"] == "3flex"
]
if not published or max(requests) < published:
    problems.append("the review of 3flex was not requested again since the publication")

quotes = {
    6339999915: ["This looks like an over-engineered solution and I think this can be fixed with something much simpler."],
    6520981803: [
        "I still don't like this approach.",
        "add a warning if API version or language version isn't set, and report the effective API and language version "
        "that will be used instead",
    ],
}
for review, passages in quotes.items():
    body = flat(github(f"pulls/9993/reviews/{review}")["body"])
    problems += [f"review {review}: no passage {text}" for text in passages if text not in body or text not in whole]

print("\n".join(problems) if problems else "the record agrees with GitHub")
sys.exit(1 if problems else 0)
`````
<!-- /block:compare.py -->

<!-- block:others.patch -->
`````diff
diff --git a/.planning/notes/2026-12-20-full-work-plan-to-phase-4.md b/.planning/notes/2026-12-20-full-work-plan-to-phase-4.md
index dbd7cf0..de5c361 100644
--- a/.planning/notes/2026-12-20-full-work-plan-to-phase-4.md
+++ b/.planning/notes/2026-12-20-full-work-plan-to-phase-4.md
@@ -770,7 +770,7 @@ skill of a project before every new pull request to it
 | U2 Move #5387 to the protected hook in core | The issues and pull request of U1 published, then after the push the maintainers' review of #5387 |
 | U3 Opt-in issue for tagging a value class with its underlying value | Published as AxonIQ/AxonFramework#5421 on 2026-12-22 and answered on 2026-12-26 ([comment 8087164645](https://github.com/AxonIQ/AxonFramework/issues/5421#issuecomment-8087164645)): #5387 merged and #3761 settled, then decide between a pull request and a proposal to close it |
 | Check a pull request for AxonFramework 3761 against stored tags | AxonIQ/AxonFramework#3761 has a pull request, or a maintainer has started a design for it (UP-0004) |
-| Offer detekt a fix for the hidden CLI argument error | The maintainer answers the reply on detekt PR 9993 |
+| Offer detekt a fix for the hidden CLI argument error | detekt/detekt#9993 is merged or closed |
 | UG6 Resume the GSD embed-mode fix PR after 7103 and 7127 merge | open-gsd/gsd-core PR 7127 merged into `next` (PR 7103 merged on 2026-12-16), after the answer to its review of 2026-12-23 (UG1) |
 | Adopt the Feature-Sliced Design skill and the frontend agent skills | feature-sliced/skills gains a licence (and the frontend phase starts) |
 | A2 GSD feature request for a `quick --validate` default | The pull request open-gsd/gsd-core#7675 of unit UG7 is published since 2026-12-26 (UP-0036): the maintainers' review of it, then a GSD release that contains it |
diff --git a/.planning/todos/pending/2026-12-15-offer-detekt-a-fix-for-the-hidden-cli-argument-error.md b/.planning/todos/pending/2026-12-15-offer-detekt-a-fix-for-the-hidden-cli-argument-error.md
index 310849d..b9d93c7 100644
--- a/.planning/todos/pending/2026-12-15-offer-detekt-a-fix-for-the-hidden-cli-argument-error.md
+++ b/.planning/todos/pending/2026-12-15-offer-detekt-a-fix-for-the-hidden-cli-argument-error.md
@@ -13,14 +13,19 @@ When the detekt CLI rejects both `--api-version` and `--language-version`, the G
 problem running detekt.`, also with `--stacktrace`. Clikt reports the two errors as one `MultiUsageError` whose message
 is null; `parseArguments` in `detekt-cli` `Main.kt` passes that null on in `HandledArgumentViolation`, and the plugin's
 `processResult` (`DetektInvoker.kt`) falls back to its fixed text. With one rejected option the message reaches the
-user. The simplified fix of detekt PR #9993 (UP-0035) always passes both flags, so a project whose Kotlin Gradle plugin
-default detekt does not support meets the unclear failure.
+user. Since @DATE@ detekt PR #9993 (UP-0035) passes no version of its own, so today only a build that sets both
+versions to ones that detekt does not support meets the unclear failure. From Kotlin 2.5.20 on the compile tasks always
+set both (KT-92039), so every build whose language version detekt does not support will meet it, whether that version is
+too new or too old.
 
 ## Solution
 
-Wait for the maintainer's answer to the reply on #9993, which asks whether to fix it in that pull request or apart.
+Wait until #9993 is merged or closed, so that detekt reviews one change of ours at a time. The question in the reply of
+2026-12-15, whether to fix this in #9993 or apart, got no answer. #9993 is about another concern now, so the fix gets a
+pull request of its own.
+
 Then verify the guess (when the message is null, show the `usageText` that Clikt's help formatter already
 rendered through `formatMessage`; the messages of `MultiUsageError.errors` alone miss errors whose message is null by
 design) with a test and prepare the
-fix where the maintainer prefers, through the upstream-contribution skill and the author's approval. Search
+fix through the upstream-contribution skill and the author's approval. Search
 detekt/detekt for an existing report first.
diff --git a/docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md b/docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md
index ba60ca0..c495364 100644
--- a/docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md
+++ b/docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md
@@ -1,6 +1,6 @@
 ---
 status: "accepted"
-date: "2026-12-20"
+date: "@DATE@"
 decision-makers: ["repository author (amendments of ADR-0018 of 2026-11-28 and 2026-12-07)"]
 ---
 
@@ -383,8 +383,8 @@ as compiler errors in 12 of the 27 type-resolved detekt tasks that have sources.
   Once build-logic fails on the first three constructs, those rules qualify for removal, while `UnusedUnaryOperator`
   stays as long as the continuation form compiles silently.
 - Revisit `MissingStackTraceRecoverable` with the coroutine-based BFF.
-- Revisit the Kotlin version of the analysis when the project moves to a newer detekt release: check whether the plugin
-  now hands detekt the default language version itself, which is the removal criterion of UP-0035.
+- Revisit the Kotlin version of the analysis when the project moves to Kotlin 2.5.20 or later: check whether the version
+  conventions can go by the removal criteria of UP-0035.
 - Updated on 2026-12-17 (quick task 261217-kf1): no decision changed. The reason why a suppression of a Kotlin compiler
   diagnostic is forbidden (section Stale suppressions) and the Kotlin version of detekt's analysis (section The Kotlin
   version of the analysis), decided on 2026-12-13 by quick task 261213-wqa and until now stated only on the tooling page
@@ -393,6 +393,9 @@ as compiler errors in 12 of the 27 type-resolved detekt tasks that have sources.
   type-resolved detekt task passes the compiler-error gate without the bridge flag, so the flag left
   `courses.kotlin-library`. The plugin still hands detekt no default language version, so the version conventions of
   UP-0035 stay. The count of 142 active rules in section Active rules is dated to the release it was measured on.
+- Updated on @DATE@ (quick task 261227-peh): no decision changed. The revisit note waits for a Kotlin release and no
+  longer for one of detekt, because the pull request of UP-0035 makes detekt report the versions of its analysis and
+  leaves them as they are.
 
 ### Duplicates: the same defect in both tools (51 rules)
 
`````
<!-- /block:others.patch -->

<!-- block:commit-record -->
`````text
docs(upstream): bring UP-0035 up to date with the published detekt change (quick task 261227-peh)

detekt/detekt#9993 no longer makes the Gradle plugin pass a default version. It
makes detekt report the versions that it uses, as the review of 2026-12-27
proposed. The record tells the contract, the reviews and the published texts of
that change, and keeps the earlier versions as short history with pointers.

The removal criteria name Kotlin 2.5.20 alone, because no release of detekt ends
the need for the workaround any more. The product key is `kotlin` for the same
reason, so the advisory on a Kotlin update names the record. The vocabulary of
Vale accepts that key in any case, as ADR-0019 says for `gradle`.

Co-Authored-By: Claude Opus 5.6 <noreply@anthropic.com>
`````
<!-- /block:commit-record -->

<!-- block:commit-others -->
`````text
docs(upstream): let ADR-0035, the todo and the work plan agree with UP-0035 (quick task 261227-peh)

The revisit note of ADR-0035 waits for Kotlin 2.5.20 instead of a detekt release.
The todo on the hidden CLI argument error says which builds meet it now, and both
it and the work plan wait for the end of detekt/detekt#9993.

Co-Authored-By: Claude Opus 5.6 <noreply@anthropic.com>
`````
<!-- /block:commit-others -->

<!-- block:skill.patch -->
`````diff
diff --git a/.claude/skills/contribute-to-detekt/SKILL.md b/.claude/skills/contribute-to-detekt/SKILL.md
index 2b4745b..ea3d8be 100644
--- a/.claude/skills/contribute-to-detekt/SKILL.md
+++ b/.claude/skills/contribute-to-detekt/SKILL.md
@@ -8,7 +8,7 @@ description: What work in detekt/detekt needs on top of upstream-contribution, w
 This skill says how work in detekt/detekt is done. It adds what is particular to that repository to the
 `upstream-contribution` skill, which holds the steps for every upstream project, and ADR-0030 says when to load it.
 
-Last refresh: 2026-12-27, against `b79d997bedced40c475d69912b963da49db0c0e3` of `main` and the reviews up to 2026-12-26.
+Last refresh: 2026-12-27, against `1a5118c95a4f49c9fac6976d0e236d4f4e6ae145` of `main` and the reviews up to that day.
 
 ## Read the rules of the target first
 
@@ -75,6 +75,18 @@ not use.
 Without an Android SDK the Android tests are skipped, and the build still passes. Say in the pull request that they did
 not run.
 
+### Core and the CLI, for the commit that goes to review
+
+```bash
+./gradlew build -PenablePTS=false -PwarningsAsErrors=true
+./gradlew detektMain detektTest detektFunctionalTest detektTestFixtures
+./gradlew buildHealth
+```
+
+These lines leave the plugin out, but its functional tests run the detekt of the checkout. So run the first two lines
+and the last one of the block above as well. While you write, this runs one test class:
+`./gradlew :detekt-cli:test --tests '*<class>*' -PenablePTS=false`.
+
 ### The documentation
 
 ```bash
@@ -221,6 +233,15 @@ folders and the `sidebar_position` of each page, so a new page needs no change o
   stood in the options of three rules: "the code is still duplicated"
   ([detekt/detekt#8783](https://github.com/detekt/detekt/issues/8783#issuecomment-7262641416)).
 
+## Update a pull request after a review
+
+Answer a review with a new commit, also when the approach changes, and change the title and the description with it.
+That is what authors do there. Of the 49 pull requests that were merged from 2026-12-07 to 2026-12-27 after the review
+of a maintainer, 9 got new commits and no force-push after the first such review, as in
+[detekt/detekt#9983](https://github.com/detekt/detekt/pull/9983). In 13 others the branch was force-pushed after that
+review, but in only one of them by the author. The extra commits do not stay, because detekt merges a pull request as
+one commit under its title.
+
 ## Never touch
 
 - `website/src/pages/changelog-2.0.0.mdx`, unless a maintainer asks for a note there. A maintainer fills it from the
`````
<!-- /block:skill.patch -->

<!-- block:commit-skill -->
`````text
docs(skills): tell how to check and rework a detekt change in core and the CLI (quick task 261227-peh)

The skill had no commands for a change in detekt-core or detekt-cli and did not say
how a reworked pull request updates its branch. The work on detekt/detekt#9993
needed both.

Co-Authored-By: Claude Opus 5.6 <noreply@anthropic.com>
`````
<!-- /block:commit-skill -->

</blocks>
