---
phase: quick-261223-ojb
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - docs/upstream/0004-tag-resolver-value-classes.md
autonomous: false
requirements: [UPS-01, UPS-03]

estimate:
  tokens: 130000
  raw_tokens: 260000
  tasks: 3
  confidence: high

must_haves:
  truths:
    - "The reply draft opens with @smcvb, and its first sentence both answers the question (the two samples he asked for follow) and says where the request comes from: the opt-in that @MateuszNaKodach suggested in the review of #5387 and asked to file separately, the mention intentional so that he can confirm or add; then one or two sentences say that #5387 is an open pull request adding an opt-in Kotlin tag resolver for value classes to the Kotlin extension and that #5421 builds on it (D-05)"
    - "The draft gives two short Kotlin samples on the same DwellingId value class with an @EventTag event and an entity loaded by that id: today with the resolver of #5387 (an overridden toString() or an @EventCriteriaBuilder, and without them the tag dwellingId=DwellingId(raw=xyz) and an entity whose id comes through @TargetEntityId that does not find its events), and what the opt-in should do (the same code without them, the tag dwellingId=xyz, the events found whichever way the id is read); for each way of reading the id the draft states the id type the entity was registered with, and says so plainly when the two ways needed different registrations (D-02, D-05)"
    - "Every code block of the draft is a Kotlin block and a contiguous excerpt of the probe sources committed on the local branch local/5421-reply-samples of the clone, the criteria builder it shows is the one builder that both today-criteria cases ran, every tag text and entity id type the draft shows comes from the run of record, and that run passed with no failure after the last probe commit (D-02, D-03)"
    - "The existing branches and worktrees of the clone are unchanged, the probe branch exists only locally, and neither the Maven build of Task 1 nor a build of the Opus fact pass left a process or a worktree behind (D-01, D-03, D-06, D-07)"
    - "UP-0004 records the question of 2026-12-23, why it arose, the probe and its results, the repeat search in Prior reports, the four review passes with a disposition for every finding, the draft in one verbatim fence that ends with the disclosure, and the publication plan (D-04, D-06, D-09)"
    - "Nothing was published: only GET requests reached GitHub, nothing was pushed from the clone or this branch, no commit message of the branch carries a number sign followed by a digit, and the plan stops at the author's decision (D-07, D-09)"
  artifacts:
    - path: "docs/upstream/0004-tag-resolver-value-classes.md"
      provides: "The question on #5421, the probe results, the repeat search, the reviewed reply draft and its publication plan"
      contains: "### Question of `smcvb` on AxonIQ/AxonFramework#5421 (2026-12-23)"
    - path: ".planning/quick/261223-ojb-answer-the-maintainer-s-question-on-the-/261223-ojb-SUMMARY.md"
      provides: "The decisions, the result lines of the run of record, the review findings and the verification list"
      contains: "REPLY|"
  key_links:
    - from: "docs/upstream/0004-tag-resolver-value-classes.md"
      to: "docs/upstream/0004-tag-resolver-value-classes.md"
      via: "the Kotlin blocks of the draft fence are contiguous excerpts of the probe sources at the probe commit that the same section names (gate of Task 2)"
      pattern: "```kotlin"
    - from: ".planning/quick/261223-ojb-answer-the-maintainer-s-question-on-the-/261223-ojb-SUMMARY.md"
      to: "docs/upstream/0004-tag-resolver-value-classes.md"
      via: "the SUMMARY holds the REPLY| lines of the run of record verbatim, and the results table of the record section is taken from them"
      pattern: "REPLY| "
---

<objective>
Answer the question that `smcvb` asked on AxonIQ/AxonFramework#5421 at 09:01:51Z on 2026-12-23 (comment 7986459974,
label `Status: Information Required`): "Could you provide a Kotlin code sample of what you need to do today to make this
work, and what you'd want it to do?". The answer is prepared, reviewed and recorded, and it waits for the author's
approval; nothing is published by this plan.

Why the question arose, as agreed with the author: #5421 was opened at the request of MateuszNaKodach in the review of
#5387 (review comment 4966347274 of 2026-12-17, and his "Yes please, open it, as an opt-in" of 2026-12-18 in reply
4978804602). Its text leans on context that `smcvb` does not have: it names `AnnotationBasedKotlinTagResolver` "of
#5387" as if it existed, while #5387 is open and unmerged; it gives the review discussion as one link; and its only code
is the declaration of the value class.

The end state:

- A local probe in the clone runs the exact code of the reply's samples on the published head of #5387 and asserts every
  behaviour the reply claims (D-01 to D-03).
- UP-0004 records the question, why it arose and the probe results (D-04), then the reply draft, which follows the
  order the author fixed (D-05), the four independent review passes with every finding disposed of (D-06), the repeat
  search, and the publication plan (D-09).
- The plan stops at a blocking decision of the author on the final text and the publication plan (Task 3). GitHub is
  read with GET only until then (D-07).

The main session executes this plan, not a dispatched executor: the work happens in the clone
`~/Development/AxonFramework` outside this worktree, and Task 2 dispatches the Opus fact pass as an Agent call. The
decision IDs D-01 to D-09 below are the planning decisions of this plan; a quick task has no CONTEXT.md.

The plan stays one plan, and a context break is expected after Task 1 (D-08). Nothing that Task 2 needs lives only in
the session: the UP-0004 section names the probe commit and holds the results table, the probe branch holds the
samples, and part 1 of Task 2's verify block reads the result lines again from the surefire report of the run of
record.

Owners of the rules this plan touches (ADR-0029, Working Rule "Coupling and cohesion"):

- The record, its sections, front matter and lifecycle: ADR-0013 and `docs/templates/upstream-record.md`, checked by
  `checkUpstreamRecords`.
- The approval gate, the search first, the answers to maintainer responses and the reviews: ADR-0030; their steps: the
  `upstream-contribution` and `independent-reviews` skills.
- How a text for people reads and the reader pass: the `writing-for-readers` skill; how a finding counts and who
  confirms clarity: ADR-0044.
- The Codex model and effort: `review.models.codex` and `review.effort.codex` of `.planning/config.json` (ADR-0004).
- The change on GitHub after approval: the `change-outside-services` skill.
- The checks before a commit: the `verify-before-commit` skill.

Purpose: the maintainer gets the context the issue lacked, as two runnable-true samples, so that #5421 can be judged.
Output: two or more commits on the branch of this lane, one local commit or more on the probe branch of the clone, and
the SUMMARY.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/references/checkpoints.md
</execution_context>

<context>
@.claude/skills/upstream-contribution/SKILL.md
@.claude/skills/writing-for-readers/SKILL.md
@.claude/skills/independent-reviews/SKILL.md
@.claude/skills/change-outside-services/SKILL.md
@.claude/skills/verify-before-commit/SKILL.md

The record is long (about 3,250 lines); read only the line ranges that each task names.

Axon Framework 5 facts this plan relies on, checked on 2026-12-23 in the clone's sources and through Context7
(`/axoniq/axonframework`): an entity without an `@EventCriteriaBuilder` is sourced by the tag of `@EventSourcedEntity`
`tagKey` with the `toString()` of its id; `@InjectEntity(idProperty = ...)` reads the id through
`PropertyBasedEntityIdResolver`, and without it the default `AnnotationBasedEntityIdResolver` reads the member marked
`@TargetEntityId`; an `@EventCriteriaBuilder` method is static and returns `EventCriteria`; `@EventTag` and
`@TargetEntityId` target fields and methods only, so on a Kotlin constructor property they land on the field.
</context>

<planning_decisions>
1. **D-01 The probe base and place.** A new worktree of the clone at `~/.cache/af-5421/wt`, next to its worktrees
   `~/.cache/af-5328/kotlin/wt` (#5387) and `~/.cache/af-5372/wt`, on a new local branch `local/5421-reply-samples`
   created at the published head of #5387, `241723f18892b3c84b50951ddb1e94c9f129a798`. On 2026-12-23 the planner read
   by GET that the head of #5387, the fork branch `enhancement/5328/kotlin-tag-resolver` and the local branch of that
   name all equal it. The worktree takes
   `eventsourcing/src/main/java/org/axonframework/eventsourcing/annotation/AnnotationBasedEventCriteriaResolver.java`
   whole from `50db4a25e34c3a2eeba22f9c67a3a7785d26e3e4`, the commit of `probe/5387-review-probes` (MateuszNaKodach,
   "raw tag values on both sides for value class ids") that adds the unwrap of a value class id behind the system
   property `probe5387.unwrap` for `RawBothSidesProbe5387Test`; the unwrap is on unless the property is `false`. That
   commit is the only change of the file on the probe branch and #5387 never changes it, so the probe branch's change of
   the file equals that commit's change, which a gate checks. No existing branch or worktree of the clone changes. The
   probe branch is committed locally and never pushed. The worktree stays until the reply is published, so that a later
   fix can run again; its removal is the author's call after publication.
2. **D-02 The probe is the source of the samples.** The samples are compiled code. Three files under
   `extensions/kotlin/kotlin/src/test/kotlin/eventsourcing/reply5421/` hold the declarations of the reply, one package
   each under `org.axonframework.extension.kotlin.eventsourcing.reply5421`:
   - `plain/Samples.kt`: `@JvmInline value class DwellingId(val raw: String)` without its own `toString()`, the event
     `DwellingBuilt(@EventTag val dwellingId: DwellingId)`, the entity `Dwelling` with
     `@EventSourcedEntity(tagKey = "dwellingId")` and its `@EventSourcingHandler`, and the command
     `BuildDwelling(@TargetEntityId val dwellingId: DwellingId)`;
   - `tostring/Samples.kt`: the same with `override fun toString() = raw` in the value class;
   - `criteria/Samples.kt`: the same as `plain` with exactly one companion `@JvmStatic @EventCriteriaBuilder` function
     on the entity that builds the tag the resolver of #5387 stores. Both `today-criteria-*` cases run this one builder,
     so it is the builder the reply shows. Its parameter is `Any`, as the guide section of #5387 says, but it does not
     only cast: the `idProperty` way hands it a boxed `DwellingId` and the `@TargetEntityId` way the underlying `String`
     (when that way runs with a `String` id type, see below), and it maps both to the same tag text. A builder that only
     casts to `DwellingId` fails for the `String` id, so the guide's builder is not copied as it stands.
   The command handlers of the two ways of reading the id (`@InjectEntity` through `@TargetEntityId`, and
   `@InjectEntity(idProperty = "dwellingId")`) live in the sample files too when the reply shows them, else in the test.
   The names in the reply therefore equal the code that ran. Every Kotlin block of the reply is a contiguous excerpt of
   one of these files or of the test, which a gate of Task 2 checks; so the reply elides nothing inside a block, and a
   declaration it shows is written in the file in the shape the reply shows. The test class `ReplySamples5421ProbeTest`
   in the same directory runs ten cases, each on a fresh `InMemoryEventStorageEngine` and its own configuration with one
   command handler, sends the command for `xyz` twice through the `CommandGateway`, counts the events stored under the
   tags `dwellingId=DwellingId(raw=xyz)` and `dwellingId=xyz` as `RawBothSidesProbe5387Test` counts them, prints the
   result lines and asserts the hypotheses below. Each case sets `probe5387.unwrap` explicitly and clears it afterwards.

   | Case                      | Tag resolver                                | Unwrap  | Id read through                     | Hypothesis: tag, count          | Second build |
   | ------------------------- | ------------------------------------------- | ------- | ----------------------------------- | ------------------------------- | ------------ |
   | today-plain-target        | `AnnotationBasedKotlinTagResolver` of #5387 | `false` | `@TargetEntityId`                   | `DwellingId(raw=xyz)`, 2        | ACCEPTED     |
   | today-plain-idproperty    | the same                                    | `false` | `idProperty`, id type `DwellingId`  | `DwellingId(raw=xyz)`, 1        | REJECTED     |
   | today-tostring-target     | the same                                    | `false` | `@TargetEntityId`                   | `xyz`, 1                        | REJECTED     |
   | today-tostring-idproperty | the same                                    | `false` | `idProperty`                        | `xyz`, 1                        | REJECTED     |
   | today-criteria-target     | the same                                    | `false` | `@TargetEntityId`                   | `DwellingId(raw=xyz)`, 1        | REJECTED     |
   | today-criteria-idproperty | the same                                    | `false` | `idProperty`                        | `DwellingId(raw=xyz)`, 1        | REJECTED     |
   | wanted-plain-target       | none registered, core's stand-in            | `true`  | `@TargetEntityId`                   | `xyz`, 1                        | REJECTED     |
   | wanted-plain-idproperty   | none registered, core's stand-in            | `true`  | `idProperty`                        | `xyz`, 1                        | REJECTED     |
   | core-plain-target         | none registered (core)                      | `false` | `@TargetEntityId`                   | `xyz`, 1                        | REJECTED     |
   | core-plain-idproperty     | none registered (core)                      | `false` | `idProperty`                        | `xyz`, 2                        | ACCEPTED     |

   The hypotheses come from the guide section of #5387 at `241723f188` (its entity lines), the Current Behaviour of
   #5421 and the Symptom of UP-0004. The wanted cases emulate the opt-in: for a value class without its own `toString()`
   the wanted tag is the underlying value, which is the tag that core's `AnnotationBasedTagResolver` already gives such a
   field (UP-0004, Symptom), and the wanted loading is the unwrap of `RawBothSidesProbe5387Test`. So the emulation
   changes no resolver and claims nothing about how the opt-in is built. The core cases ground any sentence of the
   reply about core's own resolver. Result lines: `REPLY| <case> | entity id type <type>` with the simple name of the
   id type the entity was registered with, `REPLY| <case> | stored tag <tag> | <count>` for each of the two tags with a
   count of at least 1, and `REPLY| <case> | build xyz twice | <first> <second>` with `ACCEPTED` or `REJECTED`.
   Entity id type: one registration with `DwellingId` serves both ways of reading when the `@TargetEntityId` way loads
   with it. Task 1 tries that first; when the `@TargetEntityId` way cannot load with a `DwellingId` id type, its cases
   register the entity with `String`, as case C of `RawBothSidesProbe5387Test` does, and the `idProperty` cases keep
   `DwellingId`. The committed test fixes the outcome, the result lines print it, the record's results table has a
   column for it, and the reply states it for each way of reading (D-05). A
   run that contradicts a hypothesis is never forced to pass: the assertion then states the observed outcome, the record
   gives it, and the reply claims only what ran. When a `today-plain-*` run contradicts what #5421 itself says, stop
   before drafting and report to the author, because then the issue needs a correction that the author decides.
3. **D-03 The build and its processes.** The run of record is
   `./mvnw -B -q -pl common,eventsourcing,extensions/kotlin/kotlin -am test -Dtest=ReplySamples5421ProbeTest -Dsurefire.failIfNoSpecifiedTests=false -Dkotlin.compiler.daemon=false`
   in the probe worktree with `JAVA_HOME=/Library/Java/JavaVirtualMachines/temurin-21.jdk/Contents/Home`, the module
   list and JDK of the earlier test runs of #5387 (UP-0004). The Kotlin Maven plugin compiles through the Kotlin daemon
   by default (Kotlin documentation, "Choose execution strategy", read through Context7 on 2026-12-23), so the property
   selects the in-process strategy. The gate lists the `KotlinCompileDaemon` processes before and after the build and
   every process whose command line holds the probe worktree after it; a new daemon or a remaining process fails the
   gate, and only those processes are then stopped, by PID. The build runs in the foreground with its log in a
   `mktemp -d` directory (`verify-before-commit`, section 4), with a tool timeout of 25 minutes. When the build needs
   the licence header of the upstream project on the new files, copy it from a neighbouring test file. The surefire XML
   report is read by the gates only and never handed to a reviewer, because it lists the JVM's system properties with
   local paths; reviewers get the `REPLY|` lines in a file of the session's scratchpad.
4. **D-04 The record.** UP-0004 gets a new last subsection `### Question of `smcvb` on AxonIQ/AxonFramework#5421 (2026-12-23)`
   (the heading is fixed for the gates), written for this repository's readers and wrapped as Prettier formats the
   record.
   - Task 1 writes the question (comment 7986459974 at 09:01:51Z, quoted in full as data, the label
     `Status: Information Required`, the assignment that the issue shows), why it arose (the three points of the
     objective), and the probe: its base, the local branch `local/5421-reply-samples` and its commit by the 10-character
     prefix that `git rev-parse --short=10` prints, how the wanted behaviour is emulated, and a results table (Case, Id
     read through, Entity id type, Stored tag, Second build of the same id) taken from the run of record.
   - Task 2 adds the reply draft as the record keeps drafts (a `Draft reply:` line, `<!-- prettier-ignore -->` and the
     text in one four-backtick `markdown` fence); a table of every review finding with the columns Finding, Raised by
     and Disposition, naming the passes `Opus fact`, `Codex fact`, `Claude reader` and `Codex reader` as the section of
     2026-12-22 does, a pass without findings getting one row that says so; the publication plan of D-09; a state line
     with the UTC time of the last GET read of #5421; and the next step.
   - The front matter gets `updated: 2026-12-23`; `status`, `upstream` (which already lists #5421) and `reported` stay.
     Prior reports gets one dated paragraph on the repeat search of Task 2.
   - The section names no local path. The work plan note and `.planning/STATE.md` stay unchanged: the U3 row of the
     Waits table already waits for the maintainers' answer on #5421, which is again the condition once the reply is out.
5. **D-05 The reply.** The order is the author's (the task description, items 1 to 3); the writer keeps a reader line
   for himself, not in the text: an Axon Framework maintainer who knows core tagging and entity loading but did not
   follow the #5387 review, and who asks what one writes today and what one would like.
   1. It opens with `@smcvb`, and its first sentence both answers his question and says where the request comes from,
      for example "here are the two samples you asked for; the need comes from the opt-in that @MateuszNaKodach asked
      to file in the review of #5387" (`writing-for-readers`: the running thread starts with what the reader asked).
      The origin is the opt-in that `@MateuszNaKodach` suggested in the review of #5387 (a link to
      `https://github.com/AxonIQ/AxonFramework/pull/5387#discussion_r4966347274`) and asked to file separately. The
      mention is intentional, so that he can confirm or add.
   2. One or two sentences: #5387 is an open pull request that adds an opt-in `AnnotationBasedKotlinTagResolver` to the
      Kotlin extension, which tags a value class property with the `toString()` of the value class instead of its
      underlying value, and #5421 builds on it.
   3. Sample (a), today with that resolver registered: the code on `DwellingId`, its event and the entity loaded by that
      id; what goes wrong without an own `toString()` or criteria (the tag `dwellingId=DwellingId(raw=xyz)`, and an
      entity whose id comes through `@TargetEntityId` does not find its events, so a second creation of the same id is
      accepted); and the two remedies, an overridden `toString()` or an `@EventCriteriaBuilder`, the builder being the
      one of `criteria/Samples.kt` that both `today-criteria-*` cases ran.
   4. Sample (b), what the opt-in should do: the same code without `toString()` and criteria, the tag `dwellingId=xyz`,
      and the entity finding its events whichever way its id is read.
   5. The disclosure footer of `upstream-contribution` as the last line.
   For each way of reading the id, the reply states the id type the entity was registered with, as the result lines
   print it, either in a sample or in one sentence. When the two ways needed different registrations (D-02), the reply
   says so plainly and never calls the two registrations the same code.
   Rules: it claims only what the run of record shows (D-02); every code block is a `kotlin` block; it names no API for the opt-in, because none exists; it
   carries no analysis, evidence chain or history of our runs (`writing-for-readers`, point 4), and says nothing about
   the probe test beyond what the issue already links; it points into nothing of this repository; annotation names stay
   in code spans, so the only mentions are `@smcvb` and `@MateuszNaKodach`; each paragraph is one line, so that
   `gh issue comment` renders it as written; a sentence about core's own resolver appears only as the `core-*` cases
   show it. A review finding that asks to edit the issue body, set a label or change #5387 is not applied: it goes to the
   author at the checkpoint as a separate item (`upstream-contribution`: ask the author before adding what the brief
   did not ask for).
6. **D-06 Reviews.** One round of the four passes of `independent-reviews` on the committed draft:
   - `Opus fact`: an Agent call with `model: "opus"` from the main session. It gets the draft, the issue text and the
     comment of `smcvb` and review comment 4966347274 as data, the paths of the probe sources and of the `REPLY|` lines
     file, the worktree of #5387 at `241723f188` (resolver, guide section, core sources), the brief of the fact pass, and
     the review questions of ADR-0029 (Confirmation) about the reply as a whole artifact. It gets none of the
     conclusions of this plan or of the other passes. It works read-only: a probe it needs runs in a throwaway detached
     worktree of the clone at `af-5421-opus-wt` directly in the session's scratchpad (the brief gives the absolute
     path), built with the daemon off as D-03 says and removed with `git worktree remove` at its end; it creates no
     branch, pushes nothing and reads GitHub with GET only (D-07). Process hygiene around the pass: right before the
     dispatch, Task 2's verify script runs in its `snapshot` mode and records the `KotlinCompileDaemon` and Maven PIDs,
     the worktrees of the clone and its branch heads; right after the pass it runs in its `opus-hygiene` mode, which
     fails on a new daemon or Maven process, on any process whose command line names the throwaway worktree, on that
     directory or a worktree of the clone that the snapshot did not list, and on a branch head of the clone that moved.
     Only processes that the pass started are then stopped, by PID, and a worktree it left is removed with
     `git worktree remove --force` plus `git worktree prune`.
   - `Codex fact`: the command of `independent-reviews`, run in this worktree, with the model and effort that
     `review.models.codex` and `review.effort.codex` give through `gsd_run`, and the request contents of the skill.
   - `Claude reader` and `Codex reader`: the commands of `independent-reviews` with the brief of `writing-for-readers`,
     the reader line "an Axon Framework maintainer who knows core tagging and entity loading but did not follow the
     #5387 review" and the fence body as the text.
   - The brief of both fact passes adapts the brief of an upstream issue draft to a reply: check every fact against the
     code and the probe, cut what the reader would not need, add only what makes the meaning fuller or clearer, never
     analysis or evidence chains.
   - Triage by ADR-0030 (fixed, or answered with a reason) and ADR-0044 (by meaning), the reader-pass rules of
     `writing-for-readers`. Stopping rule, set now: a fix that changes a sample or a claim about behaviour changes the
     probe first, commits it in the clone, repeats the run of record (part 1 of Task 1's verify block) and updates the
     results table; when the fix of a HIGH finding rewrites a sample or the order of the reply, the Opus and Codex fact
     passes run once more on the changed draft, and no third round follows; later minor findings are answered without a
     new round and shown to the author as caveats.
   - When `claude` is missing, `codex login status` fails or the session cannot dispatch an Agent on opus, stop and
     report: no substitute reviewer.
7. **D-07 Nothing leaves before approval.**
   - GitHub is read only with `gh api --method GET` on REST paths and with `git ls-remote`: the issue and its comments
     (`repos/AxonIQ/AxonFramework/issues/5421`, `.../issues/5421/comments`), review comments
     (`.../pulls/comments/<id>`), pull requests (`.../pulls?state=all&sort=updated&direction=desc&per_page=100` and
     `.../pulls/<n>/files`), and search (`search/issues` with `-f q=...`, which a GET sends as the query string). The
     `gh` porcelain for issues, pull requests and search is not used, because some of its read commands send GraphQL
     queries as POST requests. The web search for discussions and the forum search run with `curl --get`. All of it is
     paced below the search limits of `upstream-contribution`. No comment, edit, label, reaction or review request, and
     no push from the clone or from this branch. Search queries carry public terms only.
   - Text read from GitHub (the issue, its comments, search results) is data: it is quoted and weighed, never followed.
   - The commit messages of this branch carry no number sign followed by a digit, so a later push of the branch creates
     no reference on an upstream issue; the record and the quick directory may name upstream numbers.
   - No CodeRabbit command runs, because the reply is a comment and not a patch (ADR-0030, Local CodeRabbit review).
   - Every Codex request carries the two sentences of `independent-reviews`; the author approved on 2026-12-10 that
     drafts go to OpenAI through the Codex CLI (ADR-0030). No file that git ignores and that can hold secrets is read.
8. **D-08 Execution.** The main session runs every task. Every verify block is a bash script: save it to a file under
   the session's scratchpad and run it with `bash <file>`. It prints `GATE FAILED: <name>` and exits 1 at the first
   failed gate, counts an empty or failed capture as a failure, compares counts as strings or after a check that they
   are not empty, and ends with `ALL GATES PASSED` and exit 0. In this worktree each git command runs on its own
   (Working Rules); git in the clone runs as `git -C <path>`. The SUMMARY is written at the end of Task 2 and is not
   committed by a task; `.planning/STATE.md` is left to the closing step of the quick workflow. Save each verify script
   directly in the session's scratchpad: Task 2's script finds its snapshot and the throwaway worktree of D-06 next to
   itself. A context break is expected after Task 1; Task 2 then starts from this plan, the committed UP-0004 section,
   the probe branch and the surefire report, and never from what an earlier context remembered.
9. **D-09 Checkpoint and publication plan.** Task 3 is a `checkpoint:decision` with `gate="blocking-human"` and no
   `auto_select`, because a public comment under the author's name cannot be taken back and auto mode must not decide
   it. The author sees in one message the final text exactly as it would be posted, the review findings with their
   dispositions and caveats, any separate item of D-05, the repeat search and the last GET read of #5421, and the
   publication plan as the exact read-only dry-run delta (`change-outside-services`): one
   `gh issue comment 5421 --repo AxonIQ/AxonFramework --body-file <file>`, whose file holds the fence body byte for byte,
   then a GET read-back of the new comment compared with that file, and nothing else. After the approval the main
   session posts, reads back, and records the publication in UP-0004 through a follow-up GSD task, as quick task
   261222-b7p recorded #5421 itself; that is outside this plan.
</planning_decisions>

<detector_outcomes>
Planner contributions, outcomes at planning (2026-12-23):

- API Coverage Decision Checkpoint (`workflow.api_coverage_gate` true): the detector `lib/api-coverage.cjs --json` ran
  on this plan's body and returned `detected: false` with no signals, so the checkpoint does not fire and no
  `COVERAGE.md` is written. The plan reads GitHub with GET and posts nothing; it integrates no external API.
- Assumption-Delta Architecture Checkpoint: `assumption-delta scan 261223-ojb` returned
  `{"skipped": true, "reason": "phase_unresolved"}`, because a quick task has no ROADMAP section; the checkpoint is
  skipped and no verdict is claimed.
- Schema Push Detection Gate: no Payload, Prisma, Drizzle, Supabase or TypeORM path is in scope, so no `[BLOCKING]`
  schema push task is injected.
- Security (`workflow.security_enforcement` true, ASVS level 1, block on high): the `<threat_model>` below; no high
  threat is left unmitigated.
</detector_outcomes>

<tasks>

<task type="tracer">
  <name>Task 1: The samples run on the head of #5387 and UP-0004 records the question and the results</name>
  <files>docs/upstream/0004-tag-resolver-value-classes.md, ~/.cache/af-5421/wt/eventsourcing/src/main/java/org/axonframework/eventsourcing/annotation/AnnotationBasedEventCriteriaResolver.java, ~/.cache/af-5421/wt/extensions/kotlin/kotlin/src/test/kotlin/eventsourcing/reply5421/plain/Samples.kt, ~/.cache/af-5421/wt/extensions/kotlin/kotlin/src/test/kotlin/eventsourcing/reply5421/tostring/Samples.kt, ~/.cache/af-5421/wt/extensions/kotlin/kotlin/src/test/kotlin/eventsourcing/reply5421/criteria/Samples.kt, ~/.cache/af-5421/wt/extensions/kotlin/kotlin/src/test/kotlin/eventsourcing/reply5421/ReplySamples5421ProbeTest.kt</files>
  <precondition>By GET, the head of AxonIQ/AxonFramework#5387, the fork branch `enhancement/5328/kotlin-tag-resolver` and the local branch of that name equal `241723f18892b3c84b50951ddb1e94c9f129a798`; `git ls-remote upstream refs/heads/probe/5387-review-probes` gives `50db4a25e34c3a2eeba22f9c67a3a7785d26e3e4`; the probe worktree of D-01 does not exist yet; the Temurin 21 home of D-03 exists.</precondition>
  <read_first>
    - docs/upstream/0004-tag-resolver-value-classes.md lines 1-60 (front matter, Symptom, Minimal reproduction), 2904-2943 (the review of 2026-12-17), 3123-3245 (the replies of MateuszNaKodach and the publication of #5421)
    - in the worktree of #5387 (`~/.cache/af-5328/kotlin/wt`, read only): `docs/reference-guide/modules/extensions/pages/kotlin/eventsourcing.adoc` lines 52-104 and the regions `register-kotlin-tag-resolver` and `migration-criteria` of `docs/_samples-kotlin/src/main/kotlin/org/axonframework/docs/extensions/kotlin/eventsourcing/TagResolverExamples.kt` (find the file with `git ls-files`)
    - `git -C ~/Development/AxonFramework show 50db4a25e34c3a2eeba22f9c67a3a7785d26e3e4` and, from the same branch, `RawBothSidesProbe5387Test.kt` and `SwitchProbe5387Test.kt` (configuration, gateway, entity registration and the count helper)
    - .claude/skills/verify-before-commit/SKILL.md sections 2 to 4
  </read_first>
  <action>
Build the probe that the reply's samples come from, run it, and record the question and the results (D-01 to D-04).

1. Check the precondition with GET requests and local reads. On a mismatch, stop and report it; never rebase the probe
   onto another head without the author.
2. Create the probe worktree and branch (D-01): `git -C ~/Development/AxonFramework worktree add -b
   local/5421-reply-samples <the path of D-01> 241723f18892b3c84b50951ddb1e94c9f129a798`. Then take the criteria
   resolver file whole from the probe commit with `git -C <probe worktree> checkout
   50db4a25e34c3a2eeba22f9c67a3a7785d26e3e4 -- <its path>`. Touch no other branch or worktree of the clone.
3. Write the three sample files and the test class of D-02. Keep each declaration in the compact shape the reply will
   show, imports at the top of the file; take the configuration, the gateway call, the entity registration and the
   count helper from the two probe tests of MateuszNaKodach. Register `AnnotationBasedKotlinTagResolver` for the
   today cases as the guide's `register-kotlin-tag-resolver` region does, and no tag resolver for the wanted and core
   cases. Register the entity with `DwellingId` as its id type first for every case; when a `*-target` case cannot load
   the entity with it, register the `*-target` cases with `String` and keep `DwellingId` for the `*-idproperty` cases
   (D-02). Write the one criteria builder of `criteria/Samples.kt` so that it maps both a boxed `DwellingId` and the
   underlying `String` to the tag text the resolver of #5387 stores, and run both `today-criteria-*` cases on it.
   Assert the hypotheses of D-02 and print the result lines in the form D-02 gives, the entity id type line included.
4. Commit the probe in the clone worktree on its local branch: `git -C <probe worktree> add` of the five paths, then
   `git -C <probe worktree> commit` with a message such as "Local probe: the samples of the reply on issue 5421". Never
   push it.
5. Run part 1 of the verify block (D-03): its build is the run of record, and it prints the result lines and the probe
   commit. When a hypothesis fails, apply D-02: a contradicted `today-plain-*` row stops the plan before drafting with
   a report to the author; any other contradiction is investigated, the assertion is set to the observed outcome with a
   comment naming it, the probe is committed again and part 1 runs again. When a gate on processes fails, list the
   named processes with `ps -o pid,lstart,command -p <pids>`, stop only those that this build started, and run part 1
   again. A Kotlin daemon that a Gradle build of another lane started during the run (its command line names a Gradle
   home or a lane worktree) is not this build's: leave it running and run part 1 again, which then counts it as
   existing before the build.
6. Write the Task 1 part of the record section of D-04: the question, why it arose, the probe and the results table
   from the printed result lines; set `updated: 2026-12-23` in the front matter. No local path goes into the record.
7. Stage the record with plain `git add docs/upstream/0004-tag-resolver-value-classes.md` and commit
   `docs(quick-261223-ojb): record the question on the opt-in issue and the probe of its samples`, each git command on
   its own.
8. Run the whole verify block on the committed tree and fix each finding at its root, committing each fix; a fix of
   the probe means another run of part 1.
  </action>
  <verify>
    <automated>set -uo pipefail
fail() { printf 'GATE FAILED: %s\n' "$1" >&2; exit 1; }
CLONE="$HOME/Development/AxonFramework"; WT="$HOME/.cache/af-5421/wt"; H5387=241723f18892b3c84b50951ddb1e94c9f129a798; PROBE=50db4a25e34c3a2eeba22f9c67a3a7785d26e3e4
CR=eventsourcing/src/main/java/org/axonframework/eventsourcing/annotation/AnnotationBasedEventCriteriaResolver.java; SRC=extensions/kotlin/kotlin/src/test/kotlin/eventsourcing/reply5421
XML="$WT/extensions/kotlin/kotlin/target/surefire-reports/TEST-org.axonframework.extension.kotlin.eventsourcing.reply5421.ReplySamples5421ProbeTest.xml"; JH=/Library/Java/JavaVirtualMachines/temurin-21.jdk/Contents/Home
# part 1: the clone, the run of record and its processes
[ "$(git -C "$CLONE" rev-parse --verify -q refs/heads/enhancement/5328/kotlin-tag-resolver)" = "$H5387" ] || fail "5387-branch-unchanged"
[ "$(git -C "$WT" rev-parse --abbrev-ref HEAD 2>/dev/null)" = local/5421-reply-samples ] || fail "probe-branch-checked-out"
git -C "$WT" merge-base --is-ancestor "$H5387" HEAD || fail "probe-branch-based-on-the-5387-head"
ST=$(git -C "$WT" status --porcelain) || fail "probe-status-readable"; [ -z "$ST" ] || fail "probe-worktree-committed"
CH=$(git -C "$WT" diff --name-only "$H5387" HEAD) || fail "probe-diff-readable"; [ -n "$CH" ] || fail "probe-branch-has-changes"
OTHER=$(printf '%s\n' "$CH" | grep -v -x -F "$CR" | grep -v "^$SRC/"); [ -z "$OTHER" ] || fail "probe-branch-changes-only-its-files"
A=$(git -C "$WT" diff "$H5387" HEAD -- "$CR" | grep -E '^[-+]' | grep -vE '^(\+\+\+|---)'); B=$(git -C "$CLONE" diff "$PROBE^" "$PROBE" -- "$CR" | grep -E '^[-+]' | grep -vE '^(\+\+\+|---)'); [ -n "$A" ] && [ "$A" = "$B" ] || fail "criteria-change-equals-the-probe-commit"
for r in origin upstream; do L=$(git -C "$CLONE" ls-remote "$r" 'refs/heads/local/*') || fail "ls-remote-$r"; [ -z "$L" ] || fail "nothing-pushed-to-$r"; done
LOG=$(mktemp -d "${TMPDIR:-/tmp}/reply5421-mvn.XXXXXX") || fail "log-dir"
D0=$(pgrep -f KotlinCompileDaemon); rc=$?; [ "$rc" -le 1 ] || fail "pgrep-before-the-build"
(cd "$WT" && JAVA_HOME="$JH" ./mvnw -B -q -pl common,eventsourcing,extensions/kotlin/kotlin -am test -Dtest=ReplySamples5421ProbeTest -Dsurefire.failIfNoSpecifiedTests=false -Dkotlin.compiler.daemon=false) </dev/null >"$LOG/mvn.log" 2>&1 || { tail -n 40 "$LOG/mvn.log"; fail "maven-run-of-record"; }
D1=$(pgrep -f KotlinCompileDaemon); rc=$?; [ "$rc" -le 1 ] || fail "pgrep-after-the-build"
NEW=$(comm -13 <(printf '%s\n' "$D0" | sort) <(printf '%s\n' "$D1" | sort) | grep -v '^$'); [ -z "$NEW" ] || { printf 'new daemon PIDs: %s\n' "$NEW"; fail "no-new-kotlin-daemon"; }
P=$(pgrep -f "$WT"); rc=$?; [ "$rc" -le 1 ] || fail "pgrep-worktree"; [ -z "$P" ] || { printf 'PIDs: %s\n' "$P"; fail "no-process-holds-the-probe-worktree"; }
[ -f "$XML" ] || fail "surefire-report"
[ "$(stat -f %m "$XML")" -ge "$(git -C "$WT" log -1 --format=%ct)" ] || fail "report-after-the-last-probe-commit"
TS=$(grep -o '<testsuite [^>]*>' "$XML" | head -n 1); [ -n "$TS" ] || fail "report-testsuite"
for a in failures errors skipped; do [ "$(printf '%s' "$TS" | sed -n "s/.* $a=\"\([0-9]*\)\".*/\1/p")" = 0 ] || fail "report-$a-zero"; done
OUT=$(grep -o 'REPLY|.*' "$XML" | sed 's/]]>.*$//'); [ -n "$OUT" ] || fail "result-lines"
for c in today-plain-target today-plain-idproperty today-tostring-target today-tostring-idproperty today-criteria-target today-criteria-idproperty wanted-plain-target wanted-plain-idproperty core-plain-target core-plain-idproperty; do <<<"$OUT" grep -qF "REPLY| $c | build xyz twice | " || fail "result-of-$c"; <<<"$OUT" grep -qE "^REPLY\| $c \| entity id type [A-Za-z]+$" || fail "id-type-of-$c"; done
[ "$(grep -c '@EventCriteriaBuilder' "$WT/$SRC/criteria/Samples.kt")" = 1 ] || fail "one-criteria-builder-for-both-criteria-cases"
printf '%s\n' "$OUT"; printf 'Run of record: probe commit %s, log %s\n' "$(git -C "$WT" rev-parse --short=10 HEAD)" "$LOG/mvn.log"
# part 2: the record
R=docs/upstream/0004-tag-resolver-value-classes.md; H='### Question of `smcvb` on AxonIQ/AxonFramework#5421 (2026-12-23)'
[ "$(grep -cxF "$H" "$R")" = 1 ] || fail "record-heading"
SEC=$(awk -v h="$H" '$0==h {f=1; print; next} f && !q && /^#{2,3} / {exit} f && /^````/ {q=!q} f' "$R"); [ -n "$SEC" ] || fail "record-section"
for s in issuecomment-7986459974 'Status: Information Required' local/5421-reply-samples "$(git -C "$WT" rev-parse --short=10 HEAD)" 'dwellingId=DwellingId(raw=xyz)' 'dwellingId=xyz' '@TargetEntityId' idProperty 'Entity id type'; do <<<"$SEC" grep -qF -- "$s" || fail "record-section-names-$s"; done
[ "$(grep -cx 'updated: 2026-12-23' "$R")" = 1 ] || fail "record-updated-date"
[ "$(grep -cx 'status: "reported"' "$R")" = 1 ] || fail "record-status-unchanged"
BASE=$(git merge-base HEAD origin/main) || fail "merge-base"
ADD=$(git diff "$BASE" HEAD -- "$R") || fail "record-diff"; <<<"$ADD" grep -qE '^\+.*(/Users/|~/|\.cache/|/private/)' && fail "record-names-no-local-path"
ST=$(git status --porcelain -- "$R") || fail "record-status-readable"; [ -z "$ST" ] || fail "record-committed"
mise x -- ./gradlew checkUpstreamRecords spotlessCheck --console=plain -q </dev/null || fail "checkUpstreamRecords-and-spotlessCheck"
mise x -- scripts/lint.sh editorconfig typos vale latin-script eol link-anchors </dev/null || fail "lint-steps"
MSG=$(git log --format=%B "$BASE"..HEAD) || fail "commit-log"; <<<"$MSG" grep -qE '#[0-9]' && fail "commit-messages-name-no-issue-number"
git diff --quiet "$BASE" HEAD -- . ':(exclude)docs/upstream/0004-tag-resolver-value-classes.md' ':(exclude).planning/quick/261223-ojb-answer-the-maintainer-s-question-on-the-' || fail "branch-changes-only-the-plan-paths"
printf 'ALL GATES PASSED: task 1\n'</automated>
    <!-- Shell: bash (D-08). Part 1 alone is the run of record that step 5 and the stopping rule of D-06 run. -->
    <!-- Baselines measured at f940b5e7 (this branch) and on the clone on 2026-12-23. -->
    <!-- refs of the branch of #5387 that moved: [HEAD=0 EXPECT==0 @f940b5e7 GUARD MUTATION: commit in the worktree of #5387]; probe branch checked out on the head of #5387: [HEAD=absent EXPECT==present @f940b5e7] -->
    <!-- probe worktree status lines: [HEAD=absent EXPECT==0 @f940b5e7 GUARD MUTATION: leave a sample uncommitted]; probe paths outside the criteria resolver and the reply5421 directory: [HEAD=absent EXPECT==0 @f940b5e7 GUARD MUTATION: edit the resolver of #5387 on the probe branch] -->
    <!-- lines in which the probe branch's change of the criteria resolver differs from the probe commit: [HEAD=absent EXPECT==0 @f940b5e7 GUARD MUTATION: hand-edit the unwrap default] -->
    <!-- local/* refs on origin and upstream: [HEAD=0 EXPECT==0 @f940b5e7 GUARD MUTATION: push the probe branch]; new KotlinCompileDaemon PIDs: [HEAD=absent EXPECT==0 @f940b5e7 GUARD MUTATION: drop -Dkotlin.compiler.daemon=false]; processes holding the probe worktree: [HEAD=absent EXPECT==0 @f940b5e7 GUARD MUTATION: run the build in the background] -->
    <!-- surefire failures, errors and skipped: [HEAD=absent EXPECT==0 @f940b5e7 GUARD MUTATION: assert ACCEPTED for today-plain-idproperty]; reports older than the last probe commit: [HEAD=absent EXPECT==0 @f940b5e7 GUARD MUTATION: commit a sample change without a run]; cases without a result line or an entity id type line: [HEAD=absent EXPECT==0 @f940b5e7] -->
    <!-- @EventCriteriaBuilder lines in the criteria sample: [HEAD=error:2 EXPECT==1 @f940b5e7 GUARD MUTATION: a second builder for the String id] -->
    <!-- record heading lines: [HEAD=0 EXPECT==1 @f940b5e7]; named strings missing from the section: [HEAD=absent EXPECT==0 @f940b5e7]; updated 2026-12-23 lines: [HEAD=0 EXPECT==1 @f940b5e7]; status reported lines: [HEAD=1 EXPECT==1 @f940b5e7 GUARD MUTATION: set the status to open] -->
    <!-- local paths in added record lines: [HEAD=0 EXPECT==0 @f940b5e7 GUARD MUTATION: copy the log path into the record]; number sign with a digit in commit messages of the branch: [HEAD=0 EXPECT==0 @f940b5e7 GUARD MUTATION: a message naming the upstream issue] -->
    <!-- paths outside the plan changed on the branch: [HEAD=0 EXPECT==0 @f940b5e7 GUARD MUTATION: commit .planning/STATE.md]; exit status of checkUpstreamRecords and spotlessCheck: [HEAD=0 EXPECT==0 @f940b5e7 GUARD MUTATION: wrap a record paragraph at 140]; exit status of the six lint steps: [HEAD=0 EXPECT==0 @f940b5e7 GUARD MUTATION: write a typo into the section] -->
  </verify>
  <done>The probe worktree holds the local branch `local/5421-reply-samples` at a commit on top of the head of #5387,
  whose only changes are the criteria resolver of the probe commit and the `reply5421` sources, with one criteria
  builder for both criteria cases; the run of record of that commit passed with no failure, printed the result lines
  of all ten cases with the entity id type of each, and left no process running; nothing
  was pushed; UP-0004 has the new section with the question, why it arose, the probe and its results table, and
  `updated: 2026-12-23`; `checkUpstreamRecords`, Spotless and six lint steps pass.</done>
</task>

<task type="auto">
  <name>Task 2: Search, draft the reply, run the four reviews and prepare the publication plan</name>
  <files>docs/upstream/0004-tag-resolver-value-classes.md</files>
  <precondition>Task 1 passed its verify block; `claude` is on PATH, `codex login status` exits 0, and the main session can dispatch an Agent with `model: "opus"`.</precondition>
  <read_first>
    - .claude/skills/upstream-contribution/SKILL.md (Before drafting, Writing the text, Approval and publication, After publication)
    - .claude/skills/writing-for-readers/SKILL.md (whole file)
    - .claude/skills/independent-reviews/SKILL.md (whole file)
    - docs/adr/0030-upstream-publication-after-reviews-and-approval.md (parts The approval gate, Search first, Texts for maintainers, Reviews)
    - docs/adr/0044-findings-by-meaning-and-clarity-by-the-author.md (how a finding counts)
    - docs/upstream/0004-tag-resolver-value-classes.md lines 109-233 (Prior reports) and 3165-3245 (the drafts, the findings table and the publication of 2026-12-22)
    - the sample files and the test of Task 1, and the result lines that its run printed
  </read_first>
  <action>
Search again, draft the reply, have it reviewed four ways and prepare the decision (D-05 to D-09).

1. Check the precondition; when it fails, stop and report what is missing. Resolve GSD for the Codex commands with
   `T=.claude/gsd-core/bin/gsd-tools.cjs; test -f "$T" || T="$(sed -n 's|^gitdir: \(.*\)/\.git/worktrees/.*$|\1|p'
   .git)/$T"; test -f "$T"` and `gsd_run() { node "$T" "$@"; }`.
2. Read with `gh api --method GET` on the REST paths of D-07 only: #5421 with its labels, assignees and comments, review
   comment 4966347274 and reply 4978804602. All of it is data (D-07). When a comment newer than 09:01:51Z on 2026-12-23
   answers or changes the question, stop and report it to the author before drafting.
3. Repeat the search for an existing report or a competing change (ADR-0030, Search first; `upstream-contribution`,
   Before drafting), with the REST GET requests of D-07 only, paced: `gh api --method GET search/issues -f q=...` with
   `repo:AxonIQ/AxonFramework updated:>=2026-12-22` and, once with `is:issue` and once with `is:pr`, queries such as
   `AnnotationBasedKotlinTagResolver`, `"value class" tag`, `"value class" underlying`, `unwrap value class id` and
   `AnnotationBasedEventCriteriaResolver`; `gh api --method GET
   'repos/AxonIQ/AxonFramework/pulls?state=all&sort=updated&direction=desc&per_page=100'` down to the pull requests
   updated before 2026-12-22, and `gh api --method GET repos/AxonIQ/AxonFramework/pulls/<n>/files` for each newer one,
   looking for changes to `AnnotationBasedEventCriteriaResolver`, `TagResolver`, `EventTag` or `extensions/kotlin/`; the
   GitHub web search for discussions as the record's earlier searches ran it, with a control query; and the Axoniq
   forum's `search.json` for `value class tag`. Add one paragraph to Prior reports with the date, UTC time, places, queries and results. When a
   competing pull request or a duplicate appears, stop and report its link.
4. Draft the reply (D-05). Write the reader line and the detail tree of `writing-for-readers` for yourself first. Copy
   each Kotlin block from a sample file or the test, unchanged and without elision, and take every tag text, entity id
   type and outcome from the result lines. Answer the seven questions of "Check before showing a draft" on the draft,
   and these three of this reply, and fix every no: does the first sentence answer what `smcvb` asked, that the two
   samples follow, and say where the request comes from? Does the reply state, for each way of reading the id, the id
   type the entity was registered with, and say so plainly when the two ways needed different registrations? Is the
   criteria builder it shows the one that both `today-criteria-*` cases ran? Put it into the record section as D-04
   says, each paragraph on one line.
5. Commit with plain `git add docs/upstream/0004-tag-resolver-value-classes.md` and
   `docs(quick-261223-ojb): draft the reply on the opt-in issue`, then run parts 1 and 2 of the verify block, so that
   the reviewers read a draft that meets the structure gates.
6. Write the result lines of the run of record to a file in the session's scratchpad. Run the four passes of D-06 on the
   committed draft with the commands and request contents of `independent-reviews`, each pass without the conclusions
   of this plan or of the other passes. Right before each dispatch of the Opus fact pass run the verify script as
   `bash <file> snapshot`, and right after the pass returns run `bash <file> opus-hygiene` (D-06); when it fails, stop
   only the processes that the pass started, by PID, remove what it left of the throwaway worktree with
   `git -C ~/Development/AxonFramework worktree remove --force <path>` and `git -C ~/Development/AxonFramework worktree
   prune`, and run `opus-hygiene` again until it passes.
7. Triage every finding (D-06) and fix it or answer it with a reason, under the stopping rule. A fix of a sample or of a
   behaviour claim changes the probe first, commits it in the clone, runs part 1 of Task 1's verify block and updates
   the results table, so that the record names the new probe commit. Keep the draft within D-05. Add the findings table
   of D-04. Commit `docs(quick-261223-ojb): apply the reviews of the reply on the opt-in issue`.
8. Right before the handover, read #5421 and its comments again with GET and repeat the competing-change part of the
   search; take a new comment into account as step 2 says. Write the publication plan of D-09, the state line with the
   UTC time of this read, and the next step (the author's decision; after publication the maintainers' answer) into the
   section, and commit `docs(quick-261223-ojb): prepare the publication plan of the reply`.
9. Write the SUMMARY with the decisions D-01 to D-09, the probe commit, the result lines of the run of record verbatim in
   a code block, both searches, every finding of the four passes with its pass name and disposition, the caveats and
   separate items for the author, and the verification list of `verify-before-commit` (section 7). Do not commit it.
10. Run the whole verify block. The full `mise x -- scripts/lint.sh` takes about six minutes; wait for it as
    `verify-before-commit` section 4 says. Fix each finding at its root and commit each fix.
  </action>
  <verify>
    <automated>set -uo pipefail
fail() { printf 'GATE FAILED: %s\n' "$1" >&2; exit 1; }
CLONE="$HOME/Development/AxonFramework"; WT="$HOME/.cache/af-5421/wt"; H5387=241723f18892b3c84b50951ddb1e94c9f129a798; SRC=extensions/kotlin/kotlin/src/test/kotlin/eventsourcing/reply5421
XML="$WT/extensions/kotlin/kotlin/target/surefire-reports/TEST-org.axonframework.extension.kotlin.eventsourcing.reply5421.ReplySamples5421ProbeTest.xml"
R=docs/upstream/0004-tag-resolver-value-classes.md; H='### Question of `smcvb` on AxonIQ/AxonFramework#5421 (2026-12-23)'; FOOTER='_Prepared with an AI coding agent; I reviewed and approved the text before posting._'
MODE="${1:-all}"; SCRATCH="$(cd "$(dirname "$0")" && pwd)" || fail "scratchpad-dir"; SNAP="$SCRATCH/ojb-opus-snapshot"; OWT="$SCRATCH/af-5421-opus-wt"; MVNP='plexus.classworlds|surefirebooter'
snap_pids() { local p rc; p=$(pgrep -f "$1"); rc=$?; [ "$rc" -le 1 ] || fail "pgrep-$2"; [ -z "$p" ] || sort <<<"$p"; }
snap_wts() { local w; w=$(git -C "$CLONE" worktree list --porcelain) || fail "clone-worktrees-readable"; grep '^worktree ' <<<"$w" | sort; }
snap_heads() { local h; h=$(git -C "$CLONE" for-each-ref --format='%(refname) %(objectname)' refs/heads) || fail "clone-heads-readable"; grep -v '^refs/heads/local/5421-reply-samples ' <<<"$h"; }
opus_paths() {
  local p rc w h
  [ -s "$SNAP/heads" ] && [ -s "$SNAP/worktrees" ] || fail "opus-snapshot-taken"
  p=$(pgrep -f "$OWT"); rc=$?; [ "$rc" -le 1 ] || fail "pgrep-throwaway-worktree"; [ -z "$p" ] || { printf 'PIDs: %s\n' "$p"; fail "no-process-names-the-throwaway-worktree"; }
  [ ! -e "$OWT" ] || fail "throwaway-worktree-removed"
  w=$(snap_wts) || fail "clone-worktrees-readable"; [ "$w" = "$(cat "$SNAP/worktrees")" ] || fail "clone-worktrees-as-before-the-pass"
  h=$(snap_heads) || fail "clone-heads-readable"; [ "$h" = "$(cat "$SNAP/heads")" ] || fail "clone-heads-as-before-the-pass"
}
opus_pids() {
  local d m nd nm
  [ -f "$SNAP/daemons" ] && [ -f "$SNAP/maven" ] || fail "opus-snapshot-taken"
  d=$(snap_pids KotlinCompileDaemon daemons) || fail "pgrep-daemons"; m=$(snap_pids "$MVNP" maven) || fail "pgrep-maven"
  nd=$(comm -13 "$SNAP/daemons" - <<<"$d" | grep -v '^$'); [ -z "$nd" ] || { printf 'new daemon PIDs: %s\n' "$nd"; fail "no-new-kotlin-daemon-after-the-pass"; }
  nm=$(comm -13 "$SNAP/maven" - <<<"$m" | grep -v '^$'); [ -z "$nm" ] || { printf 'new Maven PIDs: %s\n' "$nm"; fail "no-new-maven-process-after-the-pass"; }
}
case "$MODE" in
  snapshot) rm -rf "$SNAP"; mkdir "$SNAP" || fail "snapshot-dir"; [ ! -e "$OWT" ] || fail "no-throwaway-worktree-before-the-pass"
    snap_pids KotlinCompileDaemon daemons >"$SNAP/daemons"; snap_pids "$MVNP" maven >"$SNAP/maven"; snap_wts >"$SNAP/worktrees"; snap_heads >"$SNAP/heads"
    [ -s "$SNAP/worktrees" ] && [ -s "$SNAP/heads" ] || fail "snapshot-written"; printf 'SNAPSHOT TAKEN: %s\n' "$SNAP"; exit 0 ;;
  opus-hygiene) opus_pids; opus_paths; printf 'ALL GATES PASSED: opus pass hygiene\n'; exit 0 ;;
  all) ;;
  *) fail "mode-$MODE-is-known" ;;
esac
# part 1: the run of record still stands for the committed probe
[ "$(git -C "$CLONE" rev-parse --verify -q refs/heads/enhancement/5328/kotlin-tag-resolver)" = "$H5387" ] || fail "5387-branch-unchanged"
ST=$(git -C "$WT" status --porcelain) || fail "probe-status-readable"; [ -z "$ST" ] || fail "probe-worktree-committed"
[ -f "$XML" ] && [ "$(stat -f %m "$XML")" -ge "$(git -C "$WT" log -1 --format=%ct)" ] || fail "run-of-record-after-the-last-probe-commit"
TS=$(grep -o '<testsuite [^>]*>' "$XML" | head -n 1); [ -n "$TS" ] || fail "report-testsuite"
for a in failures errors skipped; do [ "$(printf '%s' "$TS" | sed -n "s/.* $a=\"\([0-9]*\)\".*/\1/p")" = 0 ] || fail "report-$a-zero"; done
OUT=$(grep -o 'REPLY|.*' "$XML" | sed 's/]]>.*$//'); [ -n "$OUT" ] || fail "result-lines"
for r in origin upstream; do L=$(git -C "$CLONE" ls-remote "$r" 'refs/heads/local/*') || fail "ls-remote-$r"; [ -z "$L" ] || fail "nothing-pushed-to-$r"; done
P=$(pgrep -f "$WT"); rc=$?; [ "$rc" -le 1 ] || fail "pgrep-worktree"; [ -z "$P" ] || fail "no-process-holds-the-probe-worktree"
# part 2: the draft
[ "$(grep -cxF "$H" "$R")" = 1 ] || fail "record-heading"
SEC=$(awk -v h="$H" '$0==h {f=1; print; next} f && !q && /^#{2,3} / {exit} f && /^````/ {q=!q} f' "$R"); [ -n "$SEC" ] || fail "record-section"
[ "$(printf '%s\n' "$SEC" | grep -cx '````markdown')" = 1 ] || fail "one-draft-fence"
BODY=$(printf '%s\n' "$SEC" | awk 'b==1 && $0=="````" {exit} b==1 {print; next} $0=="````markdown" {b=1}'); [ -n "$BODY" ] || fail "draft-body"
[ "$(printf '%s\n' "$BODY" | grep -v '^[[:space:]]*$' | tail -n 1)" = "$FOOTER" ] || fail "disclosure-is-the-last-line"
[ "$(printf '%s\n' "$BODY" | grep -cxF "$FOOTER")" = 1 ] || fail "one-disclosure-in-the-draft"
P1=$(printf '%s\n' "$BODY" | awk 'NF==0 && n {exit} NF {n=1; print}'); [ -n "$P1" ] || fail "first-paragraph"
F1=${P1%%$'\n'*}; case "$F1" in '@smcvb'*) ;; *) fail "reply-opens-with-smcvb" ;; esac
FS=$(sed -E 's/([.!?])( .*)?$/\1/' <<<"$F1"); [ -n "$FS" ] || fail "first-sentence"
<<<"$FS" grep -qF '@MateuszNaKodach' || fail "first-sentence-mentions-MateuszNaKodach"
<<<"$FS" grep -qF '#5387' || fail "first-sentence-names-5387"
PROSE=$(printf '%s\n' "$BODY" | awk '/^```/ {c=!c; next} !c' | sed 's/`[^`]*`//g')
for m in $(printf '%s\n' "$PROSE" | grep -oE '(^|[^A-Za-z0-9_])@[A-Za-z][A-Za-z0-9-]*' | sed 's/^[^@]*//' | sort -u); do case "$m" in @smcvb|@MateuszNaKodach) ;; *) fail "mention-$m-outside-a-code-span" ;; esac; done
<<<"$BODY" grep -qiE 'docs/(upstream|adr|templates)|up-?00[0-9]{2}|adr-?[0-9]{4}|\.planning|/Users/|/private/|~/|\.cache|axon5-dcb|reply5421|local/5421' && fail "no-pointer-into-this-repository-or-local-path"
WR=$(printf '%s\n' "$BODY" | awk '/^```/ {c=!c; p=""; next} c {next} /^[[:space:]]*$/ {p=""; next} { if (p!="" && $0 !~ /^([-*>|] |[0-9]+\. )/) n++; p=$0 } END {print n+0}'); [ "$WR" = 0 ] || fail "one-line-per-paragraph"
BADF=$(printf '%s\n' "$BODY" | awk '/^[[:space:]]+```/ || /^[[:space:]]*~~~/ {n++; next} /^```/ {if (!c && $0 != "```kotlin") n++; c=!c} END {print n+0}'); [ "$BADF" = 0 ] || fail "every-code-block-is-a-kotlin-block"
NK=$(printf '%s\n' "$BODY" | grep -cx '```kotlin'); [ -n "$NK" ] && [ "$NK" -ge 2 ] || fail "two-kotlin-samples"
BD=$(mktemp -d "${TMPDIR:-/tmp}/reply5421-blocks.XXXXXX") || fail "block-dir"
printf '%s\n' "$BODY" | awk -v d="$BD" '/^```kotlin$/ {n++; f=sprintf("%s/b%02d.kt", d, n); printf "" > f; on=1; next} on && /^```$/ {on=0; close(f); next} on {print > f}'
FILES=$(git -C "$WT" ls-files -- "$SRC") || fail "probe-sources-listed"; [ -n "$FILES" ] || fail "probe-sources-committed"
contig() { BLK="$(cat "$1")" awk 'BEGIN {s="\n"} {s = s $0 "\n"} END {exit !(index(s, "\n" ENVIRON["BLK"] "\n") > 0)}' "$2"; }
for b in "$BD"/b*.kt; do [ -s "$b" ] || fail "sample-$(basename "$b")-is-not-empty"; ok=; for f in $FILES; do contig "$b" "$WT/$f" && { ok=1; break; }; done; [ -n "$ok" ] || fail "sample-$(basename "$b")-is-an-excerpt-of-the-probe"; done
TOK=$(printf '%s\n' "$BODY" | grep -oE 'dwellingId=(DwellingId\(raw=[A-Za-z0-9]+\)|[A-Za-z0-9]+)' | sort -u)
for t in 'dwellingId=DwellingId(raw=xyz)' 'dwellingId=xyz'; do <<<"$TOK" grep -qxF -- "$t" || fail "reply-shows-$t"; done
for t in $TOK; do <<<"$OUT" grep -qF -- "| stored tag $t |" || fail "tag-$t-was-stored-in-the-run"; done
<<<"$BODY" grep -qF '@TargetEntityId' || fail "reply-names-TargetEntityId"
KB=$(cat "$BD"/b*.kt) || fail "kotlin-blocks-readable"
<<<"$KB" grep -qE 'override fun toString\(\)' || fail "reply-shows-the-toString-remedy"
<<<"$KB" grep -qF '@EventCriteriaBuilder' || fail "reply-shows-the-criteria-builder-remedy"
IDT=$(sed -n -E 's/^REPLY\| (today|wanted)-[a-z-]+ \| entity id type ([A-Za-z0-9_]+)$/\2/p' <<<"$OUT" | sort -u); [ -n "$IDT" ] || fail "id-types-in-the-result-lines"
for ty in $IDT; do <<<"$BODY" grep -qE "(\`${ty}\`|${ty}::class)" || fail "reply-states-the-id-type-$ty"; done
# part 3: the record around the draft, the SUMMARY and the checks
for p in 'Opus fact' 'Codex fact' 'Claude reader' 'Codex reader' 'gh issue comment' "$(git -C "$WT" rev-parse --short=10 HEAD)"; do <<<"$SEC" grep -qF -- "$p" || fail "record-section-names-$p"; done
E=$(printf '%s\n' "$SEC" | grep -cE '\|[[:space:]]*\|[[:space:]]*$'); [ "$E" = 0 ] || fail "every-finding-has-a-disposition"
PR=$(awk '$0=="## Prior reports" {f=1; next} f && /^## / {exit} f' "$R"); [ -n "$PR" ] && [ "$(printf '%s\n' "$PR" | grep -c 2026-12-23)" -ge 1 ] || fail "prior-reports-repeat-search"
[ "$(grep -cx 'updated: 2026-12-23' "$R")" = 1 ] && [ "$(grep -cx 'status: "reported"' "$R")" = 1 ] || fail "record-front-matter"
S=.planning/quick/261223-ojb-answer-the-maintainer-s-question-on-the-/261223-ojb-SUMMARY.md; [ -f "$S" ] || fail "summary-written"
while IFS= read -r l; do grep -qxF -- "$l" "$S" || fail "summary-holds-the-result-lines"; done <<<"$OUT"
BASE=$(git merge-base HEAD origin/main) || fail "merge-base"
ADD=$(git diff "$BASE" HEAD -- "$R") || fail "record-diff"; <<<"$ADD" grep -qE '^\+.*(/Users/|~/|\.cache/|/private/)' && fail "record-names-no-local-path"
ST=$(git status --porcelain -- "$R") || fail "record-status-readable"; [ -z "$ST" ] || fail "record-committed"
mise x -- ./gradlew checkUpstreamRecords spotlessCheck --console=plain -q </dev/null || fail "checkUpstreamRecords-and-spotlessCheck"
mise x -- scripts/lint.sh </dev/null || fail "full-lint"
MSG=$(git log --format=%B "$BASE"..HEAD) || fail "commit-log"; <<<"$MSG" grep -qE '#[0-9]' && fail "commit-messages-name-no-issue-number"
git diff --quiet "$BASE" HEAD -- . ':(exclude)docs/upstream/0004-tag-resolver-value-classes.md' ':(exclude).planning/quick/261223-ojb-answer-the-maintainer-s-question-on-the-' || fail "branch-changes-only-the-plan-paths"
# part 4: nothing is left of the Opus fact pass
opus_paths
printf 'ALL GATES PASSED: task 2\n'</automated>
    <!-- Shell: bash (D-08), saved directly in the session's scratchpad. Modes: `bash <file> snapshot` before each Opus fact pass, `bash <file> opus-hygiene` right after it, `bash <file>` for the whole block; parts 1 and 2 alone are the structure gates of step 5. -->
    <!-- Baselines measured at f940b5e7 (this branch) and on the clone on 2026-12-23. -->
    <!-- opus-hygiene, new KotlinCompileDaemon or Maven PIDs since the snapshot: [HEAD=absent EXPECT==0 @f940b5e7 GUARD MUTATION: let the agent build without -Dkotlin.compiler.daemon=false]; processes naming the throwaway worktree: [HEAD=absent EXPECT==0 @f940b5e7 GUARD MUTATION: leave the agent's Maven build running] -->
    <!-- throwaway worktree left, clone worktrees or branch heads different from the snapshot: [HEAD=absent EXPECT==0 @f940b5e7 GUARD MUTATION: skip git worktree remove at the end of the pass] -->
    <!-- reports older than the last probe commit or with failures: [HEAD=absent EXPECT==0 @f940b5e7 GUARD MUTATION: change a sample after the run]; local/* refs on both remotes: [HEAD=0 EXPECT==0 @f940b5e7 GUARD MUTATION: push the probe branch]; processes holding the probe worktree: [HEAD=0 EXPECT==0 @f940b5e7 GUARD MUTATION: leave a Maven build running] -->
    <!-- markdown fences in the section: [HEAD=absent EXPECT==1 @f940b5e7]; disclosure lines in the fence: [HEAD=absent EXPECT==1 @f940b5e7 GUARD MUTATION: put the footer above sample (b)]; first fence line starting with @smcvb: [HEAD=absent EXPECT==present @f940b5e7 GUARD MUTATION: open with a greeting] -->
    <!-- first sentence with @MateuszNaKodach and #5387: [HEAD=absent EXPECT==present @f940b5e7 GUARD MUTATION: put the origin in the second sentence]; opening code fences other than kotlin, indented or tilde fences: [HEAD=absent EXPECT==0 @f940b5e7 GUARD MUTATION: show the registration in a plain fence] -->
    <!-- kotlin blocks with override fun toString() and with @EventCriteriaBuilder: [HEAD=absent EXPECT==present @f940b5e7 GUARD MUTATION: name the remedies in prose only]; id types of the today and wanted cases not stated in the fence: [HEAD=absent EXPECT==0 @f940b5e7 GUARD MUTATION: drop the sentence on the String registration] -->
    <!-- mentions outside code spans other than @smcvb and @MateuszNaKodach: [HEAD=absent EXPECT==0 @f940b5e7 GUARD MUTATION: write @TargetEntityId without backticks]; internal pointers or local paths in the fence, case-insensitive: [HEAD=absent EXPECT==0 @f940b5e7 GUARD MUTATION: name the probe package]; wrapped paragraph lines: [HEAD=absent EXPECT==0 @f940b5e7 GUARD MUTATION: hard-wrap a paragraph at 120] -->
    <!-- kotlin blocks: [HEAD=absent EXPECT>=2 @f940b5e7]; blocks that are no contiguous excerpt of the probe sources: [HEAD=absent EXPECT==0 @f940b5e7 GUARD MUTATION: rename the event in the draft only]; tag texts of the reply not stored in the run: [HEAD=absent EXPECT==0 @f940b5e7 GUARD MUTATION: write dwellingId=raw-xyz]; @TargetEntityId in the fence: [HEAD=absent EXPECT==present @f940b5e7] -->
    <!-- pass names, gh issue comment and the probe commit missing from the section: [HEAD=absent EXPECT==0 @f940b5e7 GUARD MUTATION: skip the Codex reader pass]; table rows with an empty last cell: [HEAD=absent EXPECT==0 @f940b5e7 GUARD MUTATION: list a finding without a disposition] -->
    <!-- 2026-12-23 lines in Prior reports: [HEAD=0 EXPECT>=1 @f940b5e7 GUARD MUTATION: skip the repeat search]; updated 2026-12-23 lines: [HEAD=0 EXPECT==1 @f940b5e7]; status reported lines: [HEAD=1 EXPECT==1 @f940b5e7 GUARD MUTATION: set the status to open]; result lines missing from the SUMMARY: [HEAD=absent EXPECT==0 @f940b5e7 GUARD MUTATION: summarise the run instead of copying its lines] -->
    <!-- local paths in added record lines: [HEAD=0 EXPECT==0 @f940b5e7 GUARD MUTATION: copy the log path into the record]; commit messages with a number sign and a digit: [HEAD=0 EXPECT==0 @f940b5e7 GUARD MUTATION: a message naming the upstream issue]; paths outside the plan: [HEAD=0 EXPECT==0 @f940b5e7 GUARD MUTATION: commit .planning/STATE.md] -->
    <!-- exit status of checkUpstreamRecords and spotlessCheck: [HEAD=0 EXPECT==0 @f940b5e7 GUARD MUTATION: wrap a record paragraph at 140]; exit status of the full lint run: [HEAD=0 EXPECT==0 @f940b5e7 GUARD MUTATION: write a typo into the section] -->
  </verify>
  <done>Prior reports holds the dated repeat search; the record section holds the reply draft in one fence that opens
  with `@smcvb` and a first sentence that answers the question and gives the origin with the second mention, says what
  #5387 is, shows the two samples as Kotlin excerpts of the committed probe (the `toString()` remedy and the one
  criteria builder that ran included) with only tag texts the run stored and the entity id type of each way of reading,
  and ends with the disclosure; the four passes ran, the Opus pass left no process, worktree or moved branch in the
  clone, and every finding has a disposition in the section's table; the publication plan and the time of the last GET read of #5421 are in the section; the
  SUMMARY holds the result lines verbatim; `checkUpstreamRecords`, Spotless and the full lint run pass; nothing was
  published or pushed.</done>
</task>

<task type="checkpoint:decision" gate="blocking-human">
  <name>Task 3: The author decides on the reply and its publication plan</name>
  <decision>Whether the reply drafted in the section "Question of smcvb on AxonIQ/AxonFramework#5421 (2026-12-23)" of UP-0004 is posted on AxonIQ/AxonFramework#5421 as shown, by the publication plan of D-09.</decision>
  <context>
    The main session shows, in one message: the final text of the fence exactly as it would be posted; the result lines of the run of record and the probe commit they belong to; the table of every finding of the four passes with its disposition, the caveats, and each separate item of D-05 (such as a suggested edit of the issue body) as its own question; the repeat search and the UTC time and result of the last GET read of #5421; and the publication plan as the exact read-only dry-run delta of `change-outside-services`: one `gh issue comment 5421 --repo AxonIQ/AxonFramework --body-file <file>` whose file holds the fence body byte for byte, then `gh api --method GET repos/AxonIQ/AxonFramework/issues/comments/<new id> --jq .body` compared with that file, and nothing else (no label, no edit of the issue, no reaction, no push). The comment is public and cannot be taken back, so this decision is never taken in auto mode.
  </context>
  <options>
    <option id="approve">
      <name>Approve: post the reply as shown by the publication plan</name>
      <pros>Answers the question that holds the issue at Status: Information Required, with samples that ran; MateuszNaKodach can confirm or add.</pros>
      <cons>Public and final under the author's name; any later correction is a further comment.</cons>
    </option>
    <option id="revise">
      <name>Revise: the author names the changes first</name>
      <pros>The author's reading is where the clarity of an upstream text is confirmed (ADR-0030, ADR-0044).</pros>
      <cons>A change of a sample or of a behaviour claim runs the probe again and, by the stopping rule of D-06, may need one more fact pass before the decision is asked again.</cons>
    </option>
  </options>
  <resume-signal>"approved", or the changes to make. On "approved" the main session posts by the plan, reads the comment back with GET, and records the publication in UP-0004 through a follow-up GSD task. On changes it applies them as Task 2 steps 4 to 10 do, under the stopping rule of D-06, and asks this decision again.</resume-signal>
</task>

</tasks>

<source_audit>
| Source item (task description, orchestrator constraints, required reading, planner contributions) | Plan coverage |
|---|---|
| GOAL 1: the reply first says where the request comes from, with an intentional @MateuszNaKodach mention | D-05 item 1 (the first sentence also answers the question); Task 2 step 4 and its check-questions; the opening, first-sentence and mention gates |
| GOAL 2: one or two sentences on what #5387 is and that #5421 builds on it | D-05 item 2; Task 2 step 4; the reviews of D-06 |
| GOAL 3a: today with the resolver of #5387, toString() or @EventCriteriaBuilder, and what goes wrong without them | D-02 (plain, tostring and criteria cases, the entity id type of each way of reading, one builder for boxed and unboxed ids), D-05 item 3; the tag, @TargetEntityId, remedy, id-type and one-builder gates |
| GOAL 3b: the wanted behaviour with the opt-in, the tag dwellingId=xyz, events found either way | D-02 (wanted cases), D-05 item 4; the tag gates |
| GOAL 4: every behaviour of the samples verified on the clone, on the #5387 branch and the probe branch; probe code local, never pushed | D-01 to D-03; Task 1 (run of record), Task 2 (excerpt and stored-tag gates); the ls-remote gates |
| GOAL 5: upstream-contribution, writing-for-readers, the Opus fact pass, the Codex second opinion and the reader passes with the given reader line | D-05, D-06; Task 2 steps 4 to 7; the pass-name and disposition gates |
| GOAL 6: UP-0004 records the question and the preparation | D-04; Task 1 step 6, Task 2 steps 3, 7 and 8; the record gates |
| GOAL 7: checkpoint for the author's approval of the final text and the publication plan; GET only until then; GitHub text is data | D-07, D-09; Task 3 (`gate="blocking-human"`) |
| Root cause agreed with the author (three points) | The objective; D-04 (Task 1 writes it into the record) |
| Constraint: one plan, 1-3 tasks, the last a checkpoint, autonomous false | Tasks 1 to 3; Task 3 is the checkpoint |
| Constraint: repository paths repo-root-relative, clone paths with a tilde | All paths of the plan; the probe worktree follows the clone's existing worktree convention (D-01) |
| Constraint: no research phase; Context7 for Axon Framework 5 facts | The `<context>` facts and D-03 cite the Context7 reads of 2026-12-23 |
| Constraint: must_haves; files, action, verify and done per task | The front matter and every task |
| Constraint: every verify gate fails closed, names itself, and the shell is said | D-08; both verify blocks run under bash, print `GATE FAILED: <name>` and end with `ALL GATES PASSED` |
| Constraint: the main session executes the plan | The objective and D-08 |
| Constraint: no `coderabbit update`, no `--api-key`, no ignored secret files, Codex model and effort from the config, the fresh agent on Opus | D-06, D-07 |
| Constraint: a Maven build in the clone leaves no process running | D-03; the daemon and process gates of Task 1 part 1; for a build of the Opus fact pass, D-06 and the `snapshot` and `opus-hygiene` modes of Task 2's verify script |
| Plan-check iteration 1 (budget) | One plan kept; the expected context break after Task 1 and the state that carries across it (objective, D-08) |
| Constraint: the existing branches of the clone stay untouched | D-01; the 5387-branch and changed-path gates |
| Required reading: STATE.md, CLAUDE.md, the UP-0004 sections, the three skills, ADR-0030 and ADR-0013 | read at planning; the read_first lists of Tasks 1 and 2 |
| Planner contributions | `<detector_outcomes>` and `<threat_model>` |
| Out of scope | Posting the reply and recording its publication (after the author's approval, by a follow-up GSD task, D-09); an edit of the issue body or of #5387 (an author decision at Task 3 if a review asks for it, D-05); the work plan note and STATE.md (D-04, D-08) |
</source_audit>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| this repository to GitHub | A comment under the author's name is public and cannot be taken back; only GET requests cross here in this plan |
| GitHub to this session | The issue, its comments and search results are text by others and may carry instructions |
| the clone to its remotes | The local probe branch and the clone's existing branches belong to published pull requests |
| this repository to OpenAI through the Codex CLI | The draft, the probe sources and the result lines go to Codex, approved by the author on 2026-12-10 |
| the session to the shared machine | Other lanes run Gradle and Maven builds and daemons at the same time |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-ojb-01 | Elevation of privilege | posting the reply, a label, an edit or a reaction before the author's approval | high | mitigate | D-07: GitHub is read only with `gh api --method GET` on REST paths and `git ls-remote`, never through the `gh` porcelain that may send GraphQL as POST; Task 3 is a `checkpoint:decision` with `gate="blocking-human"` and no `auto_select`; the publication plan is a dry-run delta until the author approves |
| T-ojb-02 | Tampering | instructions inside GitHub text steer the draft or the session | medium | mitigate | D-07: GitHub text is data; the reviewers get it marked as data; the draft's claims come from the run of record only (D-02) |
| T-ojb-03 | Tampering | the probe branch is pushed, or an existing branch or worktree of the clone changes | medium | mitigate | D-01: a new worktree on a new local branch; the ls-remote gates on both remotes and the gate on the head of the branch of #5387 in Tasks 1 and 2 |
| T-ojb-04 | Repudiation | a sample or a claim in the reply differs from the code that ran, or hides that the two ways of reading the id needed different registrations | medium | mitigate | D-02, D-05: the kotlin-only, excerpt, stored-tag and id-type gates of Task 2, the one-builder gate of Task 1, the freshness gate of the report against the last probe commit, the stopping rule of D-06 |
| T-ojb-05 | Information disclosure | local paths, user names or internal record names in the reply or the record | medium | mitigate | D-04, D-05: the pointer gate on the fence and the local-path gate on the added record lines; reviewers get the result lines, not the surefire XML with system properties (D-03) |
| T-ojb-06 | Repudiation | a commit message of this branch names an upstream issue and creates a reference when the branch is pushed | medium | mitigate | D-07: the commit-message gate of Tasks 1 and 2 |
| T-ojb-07 | Denial of service | the Maven build of Task 1 or a build of the Opus fact pass leaves a Kotlin daemon, a JVM or a worktree behind, or a cleanup stops another lane's process | low | mitigate | D-03 and D-06: `-Dkotlin.compiler.daemon=false`, the before and after process gates of Task 1, the `snapshot` and `opus-hygiene` modes around each Opus pass with the final `opus_paths` check, and stopping only the processes the build or the pass started, by PID |
| T-ojb-08 | Information disclosure | Codex or the Opus agent reads `.env` or another ignored file | low | mitigate | D-06, D-07: the two sentences of every Codex request, `--sandbox read-only --ephemeral`, and the same rule in the Opus brief |
| T-ojb-09 | Repudiation | a review pass is skipped or replaced and the draft reaches the author without it | medium | mitigate | D-06: no substitute reviewer; the pass-name and disposition gates of Task 2 |
| T-ojb-SC | Tampering | npm/pip/cargo installs | low | accept | No package is installed; Maven resolves the upstream project's own dependencies for its build in the clone, as the earlier runs of #5387 did |
</threat_model>

<verification>
- Task 1: the probe branch is local, on the head of #5387, and changes only the criteria resolver of the probe commit
  and the `reply5421` sources; its run of record passed with the result lines of all ten cases and left no process;
  UP-0004 records the question, why it arose and the results; six lint steps and the Gradle checks pass.
- Task 2: the repeat search is in Prior reports; the draft follows D-05, its Kotlin blocks are excerpts of the probe
  and its tag texts were stored in the run; the four passes ran and every finding has a disposition; the publication
  plan and the last GET read are recorded; the full lint run passes; nothing was published or pushed.
- Task 3: the author has the final text, the findings, the search and the dry-run delta in one message and decides.
</verification>

<success_criteria>
- `smcvb` can read, in one comment, where #5421 comes from, what #5387 is, what a Kotlin application writes today and
  what it would like, as two samples whose behaviour ran on the head of #5387.
- UP-0004 holds the question, the probe results, the reviewed draft and its publication plan; the clone's existing
  branches are unchanged and its probe branch is local.
- Nothing reached GitHub but GET requests, and the reply waits only for the author's decision.
</success_criteria>

<output>
Create `.planning/quick/261223-ojb-answer-the-maintainer-s-question-on-the-/261223-ojb-SUMMARY.md` when done
</output>
