---
phase: quick-261222-qan
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - docs/upstream/0015-conflict-read-before-visibility.md
  - .planning/debug/resolved/up0015-standalone-repro.md
  - .planning/debug/knowledge-base.md
  - .planning/todos/completed/2026-11-28-find-a-minimal-reproduction-for-up-0015.md
  - .planning/notes/2026-12-20-full-work-plan-to-phase-4.md
files_deleted:
  - .planning/debug/up0015-standalone-repro.md
  - .planning/todos/pending/2026-11-28-find-a-minimal-reproduction-for-up-0015.md
autonomous: false
requirements: [UPS-01, UPS-03]

estimate:
  tokens: 115000
  raw_tokens: 230000
  tasks: 4
  confidence: high

must_haves:
  truths:
    - "The Minimal reproduction section of UP-0015 holds the connector-only program (the official io.axoniq:axonserver-connector-java alone, no Axon Framework, a neutral client name), the Gradle recipe of its classpath, the start of the server, the miss rates per container kind with one sentence on how the Testcontainers-style container differed, the knobs that open the window and those that do not, raw examples of the server TRACE log, the GetHead observation, a pointer to Root cause, the image version 2026.1.9 and the open questions (D-01, D-02, D-03, D-04)"
    - "The program taken from the record compiles and, run once against a fresh, uniquely named container of the catalog-pinned image, shows at least one rejected append whose read missed the winning events; the SUMMARY holds that output with the sha256 of the program, equal to the sha256 of the program in the record at the end (D-03, D-07)"
    - "The Root cause section owns the order that the server log and GetHead showed (reserve, reject, empty Source, commit) and what sets the length of the window, instead of an inference from client timing, and How to verify removal runs the program first and counts a run only when at least one append was rejected (D-04)"
    - "The issue draft is a plain user report in the layout of docs/templates/upstream-issue.md: self-contained, the same program as the record, how to get its classpath, no Analysis or Proposed fix part, at most one source pointer, no pointer into this repository, and the AI-assistance footer of the upstream-contribution skill as its last line; its target was checked on 2026-12-22 (D-02, D-05, D-06)"
    - "The search for an existing report, over GitHub issues, pull requests and discussions of the AxonIQ organisation and the Axoniq forum, ran before drafting and again right before the handover, with GET requests only, and both runs are recorded in the Prior reports section (D-05)"
    - "The draft went through the Codex fact pass and the Claude and Codex reader passes, which the executor runs, and the Opus fact pass, which the orchestrating session runs as an Agent call at the checkpoint of Task 3; every finding is fixed or answered in a table of the SUMMARY (D-07)"
    - "Nothing is published: the record stays open with an empty upstream list and no reported date, no request other than GET reaches GitHub or the forum, and no commit message of the branch carries a number sign followed by a digit (D-08)"
    - "The debug session is in .planning/debug/resolved/ with status resolved and a line that names the record, the knowledge base has its entry, the H2 todo is completed with an Outcome, and the work plan marks H2 done and its publication as a wait on the author's approval (D-09)"
    - "checkUpstreamRecords, spotlessCheck and every step of mise x -- scripts/lint.sh pass on the committed tree (D-10)"
  artifacts:
    - path: "docs/upstream/0015-conflict-read-before-visibility.md"
      provides: "The standalone reproduction, the observed root cause, the Prior reports and the reviewed issue draft"
      contains: "ReserveHandler"
    - path: ".planning/debug/resolved/up0015-standalone-repro.md"
      provides: "The archived debug session that found the reproduction"
      contains: "status: resolved"
    - path: ".planning/debug/knowledge-base.md"
      provides: "The knowledge-base entry of the session"
      contains: "## up0015-standalone-repro"
    - path: ".planning/todos/completed/2026-11-28-find-a-minimal-reproduction-for-up-0015.md"
      provides: "The completed H2 todo"
      contains: "## Outcome"
    - path: ".planning/notes/2026-12-20-full-work-plan-to-phase-4.md"
      provides: "Unit H2 marked done and its publication as a wait"
      contains: "done on 2026-12-22"
    - path: ".planning/quick/261222-qan-up-0015-docs-upstream-0015-conflict-read/261222-qan-SUMMARY.md"
      provides: "The re-run output, the review findings with their dispositions and the verification list"
      contains: "Program sha256:"
  key_links:
    - from: "docs/upstream/0015-conflict-read-before-visibility.md"
      to: "docs/upstream/0015-conflict-read-before-visibility.md"
      via: "the java block of the section Minimal reproduction equals the java block of the issue draft (diff of both extractions in Tasks 2 and 4)"
      pattern: "```java"
    - from: "docs/upstream/0015-conflict-read-before-visibility.md"
      to: "gradle/libs.versions.toml"
      via: "the re-run of Task 1 starts the image of the catalog entry image-axonserver, with its digest"
      pattern: "image-axonserver"
    - from: ".planning/quick/261222-qan-up-0015-docs-upstream-0015-conflict-read/261222-qan-SUMMARY.md"
      to: "docs/upstream/0015-conflict-read-before-visibility.md"
      via: "the Program sha256 line equals the sha256 of the program in the record at the end"
      pattern: "Program sha256: "
    - from: ".planning/notes/2026-12-20-full-work-plan-to-phase-4.md"
      to: "docs/upstream/0015-conflict-read-before-visibility.md"
      via: "the H2 row of the Waits table names the draft in UP-0015 and the author's approval"
      pattern: "H2 UP-0015 issue"
    - from: ".planning/debug/resolved/up0015-standalone-repro.md"
      to: "docs/upstream/0015-conflict-read-before-visibility.md"
      via: "a line of the Resolution names the record and quick task 261222-qan"
      pattern: "261222-qan"
---

<objective>
UP-0015 (`docs/upstream/0015-conflict-read-before-visibility.md`) records the standalone reproduction that the debug
session `.planning/debug/up0015-standalone-repro.md` found (work plan unit H2), states the root cause as the order the
server showed, and carries an upstream issue draft that has passed the independent reviews and waits for the author's
approval. Nothing is published. The decision IDs D-01 to D-10 below are the planning decisions of this plan; no
CONTEXT.md exists for a quick task.

The end state:

- The Minimal reproduction section holds the 143-line program on the official Java connector alone (transaction A
  appends 5,000 events, B one event 15 ms later with the same marker and criterion), the recipe that runs it, the miss
  rates per container kind, the knobs that open the window and those that do not, raw examples of the server TRACE
  log, the GetHead observation, the image version 2026.1.9 and the open questions (D-01 to D-03).
- The Root cause section owns the observed order and what sets the window, and How to verify removal runs the program
  first (D-04).
- The program compiles and was re-run once against the catalog-pinned image with at least one miss, output in the
  SUMMARY (D-03).
- The issue draft is a plain user report in the layout of `docs/templates/upstream-issue.md`, aimed at the right Axoniq
  place after a search for an existing report, and has been through the Codex fact pass, the Claude and Codex reader
  passes and the Opus fact pass, every finding fixed or answered and listed in the SUMMARY (D-05 to D-07).
- The debug session is archived, the H2 todo is completed, and the work plan records H2 as done and the publication as
  a wait on the author's approval (D-09).

The executor has no Agent tool, so it cannot run the Opus fact pass. The plan therefore stops at the checkpoint of
Task 3 once the draft has passed the three reviews the executor can run; the orchestrating session runs the Opus fact
pass and hands its findings to a continuation, which runs Task 4 (D-07).

Owners of the rules this plan touches (ADR-0029, Working Rule "Coupling and cohesion"):

- The record, its sections, front matter and lifecycle: ADR-0013 and `docs/templates/upstream-record.md`; checked by
  `checkUpstreamRecords`.
- The approval gate, the search first, plain issue texts and the reviews: ADR-0030; their steps live in the
  `upstream-contribution` and `independent-reviews` skills; the shape of the draft in `docs/templates/upstream-issue.md`.
- How a text for people reads: the `writing-for-readers` skill; how a finding counts and who confirms clarity: ADR-0044.
- The Codex model and effort: `review.models.codex` and `review.effort.codex` of `.planning/config.json` (ADR-0004).
- The debug session lifecycle and the knowledge base: GSD (the debug template and the archive step of the GSD debugger);
  the todo lifecycle: `gsd-tools todo complete`; the work plan: the author-approved note itself.
- The Axon Server image: the catalog entry `image-axonserver` of `gradle/libs.versions.toml`.
- The checks before a commit and a push: the `verify-before-commit` skill.

Purpose: the defect becomes reportable. A maintainer of Axon Server can run one program against a stock image and see
the miss, and the author can approve a reviewed text instead of a placeholder.
Output: at least four commits on the branch of the lane (the record in Task 1, the draft and its review fixes in
Task 2, the Opus findings and the close of H2 in Task 4), and the SUMMARY.
</objective>

<execution_context>
@.claude/gsd-core/workflows/execute-plan.md
@.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/debug/up0015-standalone-repro.md
@docs/upstream/0015-conflict-read-before-visibility.md
@docs/templates/upstream-record.md
@.claude/skills/verify-before-commit/SKILL.md
</context>

<planning_decisions>
1. **D-01 The program lives in the record.** It goes into the section Minimal reproduction, because the
   `upstream-contribution` skill (section Verification) keeps a plain reproduction of a root cause that can be isolated
   from the framework in the record, ADR-0013 makes Minimal reproduction a required section that holds the smallest
   code, and the record outlives the temporary files of the session. A file under the quick directory would be a
   second owner archived with planning artifacts, and a gist would be a publication that needs the author. The draft
   carries a byte-identical copy, because the publishable block stands on its own (ADR-0030, Self-contained); the gates
   of Tasks 2 and 4 compare the two copies, so they stay one program. The program is the session's copy with one
   change made before the run of record: the client name it passes to `AxonServerConnectionFactory.forClient` becomes
   the neutral `minimal-repro`, because the session's name is an internal record number that a maintainer cannot
   resolve and that the draft must not carry. The debug session keeps its copy as the history of the session.
2. **D-02 The classpath recipe.** The record gives one `kotlin` block, a `build.gradle.kts` with `plugins { java }`,
   Maven Central, `implementation("io.axoniq:axonserver-connector-java:2026.1.2")` and a task `printClasspath` that
   writes the runtime classpath to `classpath.txt` in the project directory, next to an empty `settings.gradle.kts`;
   then `java -cp "$(cat classpath.txt)" MinimalRepro.java localhost:8124` on JDK 25. The planner ran this build with
   the repository's wrapper (`mise x -- ./gradlew -p <dir> printClasspath --no-daemon -q`): 23 jars in about 7 s, and
   the program of the debug session then compiled with `javac`. The draft states how to get the classpath: the
   coordinate, that its runtime classpath goes to `java -cp`, and either the same build file or one sentence of an
   equivalent way; which of the two is the executor's call after the reader passes.
3. **D-03 The server and the re-run.** The record documents a `docker run` of
   `docker.axoniq.io/axoniq/axonserver:2026.1.9-nonroot` with `AXONIQ_AXONSERVER_STANDALONE_DCB=true` and
   `AXONIQ_AXONSERVER_DEVMODE_ENABLED=true` on ports 8024 and 8124, the compose-style start under which the program
   missed in 8/10, 7/8 and 7/8 rounds, and names the catalog entry `image-axonserver` that pins its digest. The
   re-run of Task 1 uses the same settings on the digest-pinned image read from `gradle/libs.versions.toml`, with a
   unique container name, loopback ephemeral host ports (other lanes hold 8024 and 8124) and an EXIT trap that removes
   only that container. It runs once. When it shows no miss, one more run on a fresh container is allowed and both
   outputs go to the SUMMARY; a second run without a miss stops the task as blocked with both outputs. The record also
   says in one sentence how the warm Testcontainers-style container of the session differed: it was started as the
   `AxonServerContainer` of `axoniq-testcontainer` starts the server (its short Raft timeouts and cluster set-up) and
   had served earlier runs, while the compose-style container was fresh and used the default timeouts.
4. **D-04 Version, root cause and removal check.** `product-version` becomes `2026.1.9` and `updated` `2026-12-22`,
   because the defect is now shown on the catalog pin; the Symptom keeps the observation of 2026-11-28 on 2026.1.8.
   Each fact has one place (ADR-0029): Root cause owns the order that the server log and GetHead showed and what sets
   the length of the window, with one caveat (the server source is closed, so the claim that the commit stage advances
   the readable HEAD rests on stage names, timing and GetHead); Minimal reproduction keeps how to run the program, the
   results, the knobs and the raw log examples, and points to Root cause for what they show. How to verify removal
   runs the program on the new image first, then the in-project test as today, because the in-project test misses only
   on a fresh store and alone could pass on a server that still lags. A run counts only when its last line reports at
   least one rejected append (M of `N of M` above 0) and then needs N equal to 0; with M equal to 0, B never overlapped
   A, so change the delay of B (the fourth argument of the program) and run again.
5. **D-05 Target and search.** UP-0013 recorded on 2026-11-25 that Axon Server has no public issue tracker. Task 2
   checks that again with GET requests; unless it finds a public Axon Server repository with issues, the target stays
   the Axoniq forum, category Axon Server, as for UP-0013. The search for an existing report runs before drafting and
   again right before the handover (ADR-0030, Search first; `upstream-contribution`, Before drafting), GET only, paced
   below 30 requests a minute (below 10 a minute for the anonymous web search), over the issues, pull requests and
   discussions of the AxonIQ organisation and the forum. GitHub's API serves discussions only through GraphQL, which
   takes POST, so discussions are searched with GET in two steps: the `has_discussions` flag of every organisation
   repository through `gh api --method GET`, and GitHub's web search with `type=discussions` and an
   `Accept: application/json` header through `curl --get`, with a control query of the bare `repo:` qualifier that
   gives the total, so that a zero result is told apart from a broken search. The planner checked this on 2026-12-22:
   only `AxonIQ/AxonFramework` has discussions switched on, and the control query returned 0 discussions, while the
   same anonymous search returned results for another project. Both runs are recorded in Prior reports, which
   ADR-0013 allows on an open record and requires never empty. When a report of the same problem exists, stop and
   report its link before drafting: joining it changes the text, and that is the author's choice.
6. **D-06 The draft.** The layout of `docs/templates/upstream-issue.md`, because the forum has no issue form; the title
   on a `Title:` line and the text in a four-backtick `markdown` fence under `<!-- prettier-ignore -->`, as UP-0037
   does. It replaces the withheld draft wholly, its Analysis and Proposed fix parts included, whose content already
   sits in Root cause (ADR-0030, Plain issue texts). It reports what the program shows on 2026.1.9, with output lines
   of the Task 1 run, not the in-project counts. Where a user hits this names only the verified entry point: a client
   of the Java connector or of the DCB gRPC API that reads beyond the marker right after a rejection. Axon Framework's
   `ConflictDiagnosingEventStorageEngine` still does not diagnose on Axon Server (UP-0002, not fixed in 5.4.3), so the
   draft does not offer it as an entry point, and any sentence about an Axon Framework class needs a check in the 5.4.3
   source first. Likely place: at most one pointer and no fix design. When nothing documents whether a read after a
   rejection must see the winning events, Expected behavior may end in one clear question (`upstream-contribution`,
   Before drafting). The last line is the footer of `upstream-contribution`, the only AI line of the record.
7. **D-07 Reviews.** One round of the four passes of the `independent-reviews` skill, split by who can run them. The
   executor has Bash but no Agent tool, so in Task 2 it runs the Codex fact pass (`codex exec` on the model and effort
   of `review.models.codex` and `review.effort.codex`) and the cold reader passes of `claude -p --model opus` and
   Codex, and fixes or answers their findings. Task 3 is a `checkpoint:human-action` at which the orchestrating session
   runs the fact pass of the fresh agent as an Agent call with `model: "opus"` on the final draft, with the skill's
   brief. `checkpoint:human-verify` is ruled out by `workflow.human_verify_mode` end-of-phase and a decision has no
   options to choose, while a human-action checkpoint stops in auto mode too, so the pass cannot be skipped. A
   continuation runs Task 4 with the Opus findings. When `claude` is missing, `codex login status` fails, or the
   orchestrating session cannot dispatch an Agent on opus, stop and report: no substitute reviewer. Triage by ADR-0030
   (each finding fixed or answered with a reason) and ADR-0044 (by meaning; the reader-pass rules of
   `writing-for-readers`). The stopping rule, set now: a fix that changes a factual claim is checked again with a
   probe; a fix that changes the program changes both copies and repeats the reproduction run, which is Task 1's
   verify block without its last line (the allowlist of Task 1 does not know the later paths, and the allowlist of
   the running task covers the branch), and its output then replaces the earlier one in the SUMMARY; when the fix of a
   HIGH finding of the Opus pass rewrote a whole section of the draft, Task 4 stops at a checkpoint of Task 3's shape
   for one more Opus fact pass; a HIGH fix of Task 2 needs no extra round, because the Opus pass reads the draft after
   it; later minor findings are answered, with no new round. The findings go into a table of the SUMMARY with the
   columns Pass, Severity, Finding and Disposition, the pass names `Opus fact`, `Codex fact`, `Claude reader` and
   `Codex reader`, as UP-0037 names them.
8. **D-08 Nothing leaves the repository.** No push, no issue, comment, reaction or forum post, no `gh api` call other
   than `--method GET` (so no GraphQL either) and no `curl` other than a GET; the search queries carry public terms
   only, never a local path or a name of this repository; the record stays `status: "open"`, `upstream: []`,
   `reported: null`. No commit message carries a number sign followed by a digit, so a later push of the branch never
   creates a back-reference on an upstream issue. The Codex passes send the draft and repository files to OpenAI,
   which the author approved on 2026-12-10 (ADR-0030), and every Codex request carries the two sentences of the skill.
9. **D-09 Closing unit H2.** The debug session moves with `git mv` to `.planning/debug/resolved/`, its status becomes
   `resolved` and its Resolution gains one line that names the record and quick task 261222-qan. The knowledge base
   gets an entry in the format of its existing entry, as the archive step of the GSD debugger appends one, because its
   older entry still says that the draft waits for a reproduction. The todo is completed with `gsd-tools todo complete`
   and an Outcome. The work plan marks H2 done, as G7a and U3 are marked, and its Waits row becomes the author's
   approval of the draft, then Axoniq's answer. All of it happens in Task 4, after the last review, so H2 closes in
   one commit. `.planning/STATE.md` stays untouched.
10. **D-10 Execution.** Run every git command on its own; `git add` of a removed path stages its deletion (the GSD
    commit helper drops deletions, UP-0033). Save each `<automated>` block to a file and run it with `bash`. Give each
    container a unique name and remove only it; build the scratch classpath with `--no-daemon` and never run
    `./gradlew --stop`; leave temporary directories under `$TMPDIR` instead of removing them with `rm -rf`. No Kotlin or
    Gradle file of the repository changes, so Qodana does not run (`verify-before-commit`, section 3); none of the
    files is governed, so `spotlessApply` may fix a formatting difference. Every gate counts on the committed tree and
    its block exits 1 on the first failed check; the last line of each block exits non-zero when the branch, the debug
    commit 5dc3275a included, changes a path outside the paths of that task and the tasks before it. The plan has one
    checkpoint, so it is not autonomous; the checkpoint return of Task 3 carries what Task 4 needs and the executor's
    temporary files do not: the commits, the log path and verbatim output of the run of record, the program sha256 and
    the table of the findings of Task 2 with their dispositions.
</planning_decisions>

<detector_outcomes>
Planner contributions, outcomes at planning (2026-12-22):

- API Coverage Decision Checkpoint (`workflow.api_coverage_gate` true): the detector, run on this plan, returned
  `detected: true` on one surface signal, the phrase "its DCB API" in the reader brief of Task 2. Re-read against the
  scope, the task integrates no API: it edits Markdown records and planning notes, runs a scratch program against a
  local container and reads with GET. So `COVERAGE.md` of this directory holds the reasoned declaration (a reason of
  149 characters) instead of a matrix. `check api-coverage.verify-pre` resolves only directories under
  `.planning/phases/` and reports `phase_lookup_failed` for a quick directory, so it cannot check the declaration here.
- Assumption-Delta Architecture Checkpoint (`workflow.assumption_delta` true): `assumption-delta scan 261222-qan`
  returned `skipped: true` (`phase_unresolved`, a quick task has no ROADMAP section), so the checkpoint does not fire;
  the task changes no identity model.
- Schema Push Detection Gate (`workflow.schema_push_detection` true): no Payload, Prisma, Drizzle, Supabase or TypeORM
  path is in scope, so no `[BLOCKING]` schema push task is injected.
- Security (`workflow.security_enforcement` true, ASVS level 1, block on high): the `<threat_model>` below; no high
  threat is left unmitigated.
</detector_outcomes>

<tasks>

<task type="tracer">
  <name>Task 1: The program in the record runs against the pinned image and misses</name>
  <files>docs/upstream/0015-conflict-read-before-visibility.md</files>
  <precondition>Docker answers `docker version`, and the image of the catalog entry `image-axonserver` is in the local cache or can be pulled.</precondition>
  <read_first>
    - .planning/debug/up0015-standalone-repro.md: Evidence (lines 112-215), Eliminated (217-245) and Resolution with the program (247-451)
    - docs/upstream/0015-conflict-read-before-visibility.md (whole file, 180 lines)
    - docs/templates/upstream-record.md (the sections Minimal reproduction, Root cause and How to verify removal)
    - docs/upstream/0002-conflict-diagnosis-completion-exception.md lines 26-58 (a plain reproduction kept in a record)
  </read_first>
  <action>
Put the reproduction into the record and prove it end to end: record, extraction, classpath, compilation, a fresh
container of the pinned image and the miss (D-01 to D-04). Take every number, time and name from the debug session; add
no claim the session does not hold, and copy no local path, container name or log file name of the session.

1. Front matter: `product-version: "2026.1.9"` and `updated: "2026-12-22"`; keep `status`, `workaround`, `upstream` and
   `reported` (D-04).
2. Replace the section Minimal reproduction. Write it top level first (the detail tree of `writing-for-readers`):
   - An opening paragraph: the program shows the miss with the official Java connector alone, without Axon Framework
     or code of this repository; what one round does (read the criterion for a marker; A appends 5,000 events and, 15 ms
     later, B one event with the same marker and criterion; B is rejected; in B's rejection callback a read beyond the
     marker; the same read 10 ms later); what a miss looks like (0 events and the old marker, then all 5,000 events).
   - How to run it (D-02, D-03): the `docker run` command; the one `kotlin` block of `build.gradle.kts`, next to an
     empty `settings.gradle.kts`, with the task `printClasspath` that writes `classpath.txt`; the `java` command.
   - The program: one `java` block with the `minimal_program` of the session's Resolution, verbatim (143 lines) but for
     the client name that it passes to `AxonServerConnectionFactory.forClient`, which becomes `minimal-repro` (D-01).
     A later change of the program is a review fix of Task 2 or Task 4 and nothing else (D-07).
   - Results on Axon Server 2026.1.9 per container kind: the warm Testcontainers-style container and the fresh
     compose-style container (`AXONIQ_AXONSERVER_STANDALONE_DCB=true`), with the counts of the Resolution and Evidence,
     and one sentence on how the Testcontainers-style container differed (D-03; Evidence run a1 and the Eliminated
     entry on the Testcontainers start-up).
   - The knobs: what opens the window (the first append of a fresh store; a winning transaction of thousands of events;
     100 to 500 events only now and then), what places the read in it (B after A's reservation and before its commit,
     the 5, 15 and 30 ms delays, the read at once after the rejection, how far the 10 ms re-read reaches), and what has
     no effect (the list under `no effect` of the Resolution, and the 1 MB payload and 200 extra tags of Eliminated).
   - The server's own evidence, as raw examples (D-04): how TRACE logging was switched on (environment variables for
     the two package names, taken from the class list of the server jar, nothing decompiled), the two timed log
     examples of the session as the stage names and times it logged (the first append of a fresh store, a warm store
     with 5,000 events), and the GetHead observation (sent from the rejection callback, it returned the old HEAD equal
     to the marker in 14 of 14 rounds). Then one sentence that points to Root cause for the order these logs show and
     what sets the length of the window; do not restate the order here.
   - In this repository: the existing steps with `conflictReadDelays` and the integration test, shortened.
   - Open questions: the `open_questions` and `blind_spots` of the session (the Axon Framework 5.4.3 engine path not
     run; how often single-event windows miss with a native Linux Docker round trip; why the first standalone attempt
     on 2026.1.8 saw no miss; the closed server source). Delete the sentence saying that no reproduction exists outside
     the repository, and shorten the paragraph of the first attempt to what still informs a reader.
3. Rewrite the start of Root cause, the one owner of the order and the window (D-04): the observed order (the winner
   passes its condition check and its `ReserveHandler` reserves its sequences; Axon Server rejects the loser at once,
   closing the call with `ConsistencyConditionException`; the loser's Source is served and empty, because Source is
   capped by HEAD, as the comment in `dcb.proto` says; HEAD covers the winner only after its storage stages and
   `CommitHandler`; a Source or GetHead served in between sees the old HEAD), the length of the window and what sets it
   (the first append of a fresh store, the size of the winning transaction), and the caveat of D-04. Keep the paragraph
   on the client side with its two links and the paragraph on UP-0002.
4. How to verify removal (D-04): first run the program of Minimal reproduction on the new image, on a fresh container
   and on a warm one. A run counts only when its last line reports at least one rejected append (M above 0 in
   `N of M`), and then every rejected round must read A's events at once (N equal to 0); when M is 0, B never overlapped
   A, so change the delay of B (the fourth argument) and run again. Then the existing in-project steps and the removal
   of the workaround. Leave Symptom, Workaround, Removal criteria and the draft section as they are; Task 2 replaces
   the draft.
5. Stage the record with plain `git add` and commit `docs(quick-261222-qan): record the standalone reproduction of
   UP-0015`.
6. Run the verify block on the committed tree (about five minutes: the Gradle checks, the scratch build, the server
   start and ten rounds). Its run is the run of record (D-03): keep the log path, the program sha256 and the image it
   prints, because Task 2 quotes output lines in the draft, and the checkpoint return of Task 3 carries them to Task 4
   for the SUMMARY (D-10). Fix each finding at its root and commit each fix; a fix of the program means another run.
  </action>
  <verify>
    <automated>set -o pipefail; R=docs/upstream/0015-conflict-read-before-visibility.md; sec() { awk -v h="## $2" '!fence && $0==h {f=1; next} f && !fence && /^## / {exit} { if (!fence) { if (match($0, /^```+/)) fence=substr($0,1,RLENGTH) } else if ($0==fence) fence="" } f' "$1"; }; code() { awk -v lang="$1" 'b==1 && $0==ind "```" {b=2; next} b==1 { if (substr($0,1,length(ind))==ind) print substr($0,length(ind)+1); else print $0; next } b==0 && $0 ~ ("^ *```" lang "$") {ind=substr($0,1,index($0,"```")-1); b=1}'; }; ncode() { awk -v lang="$1" '$0 ~ ("^ *```" lang "$") {n++} END {print n+0}'; }; BASE=$(git merge-base HEAD origin/main) || exit 1; MR=$(sec "$R" 'Minimal reproduction'); RC=$(sec "$R" 'Root cause'); HV=$(sec "$R" 'How to verify removal'); D=$(mktemp -d "${TMPDIR:-/tmp}/qan-repro.XXXXXX") || exit 1; code java <<<"$MR" >"$D/MinimalRepro.java" && code kotlin <<<"$MR" >"$D/build.gradle.kts" && : >"$D/settings.gradle.kts" || exit 1; SHA=$(shasum -a 256 "$D/MinimalRepro.java" | cut -c1-64); NJ=$(ncode java <<<"$MR"); NK=$(ncode kotlin <<<"$MR"); FW=$(grep -c 'org\.axonframework' "$D/MinimalRepro.java"); CONN=$(grep -c '^import io\.axoniq\.axonserver\.connector\.' "$D/MinimalRepro.java"); RNUM=$(grep -ciE 'up.?00[0-9]{2}' "$D/MinimalRepro.java"); OLD=$(grep -c 'no reproduction outside this repository' "$R"); DF=$(git diff "$BASE" HEAD -- "$R") || exit 1; LOCAL=$(grep '^+' <<<"$DF" | grep -cE '/Users/|/private/|/home/|scratchpad'); ST=$(git status --porcelain -- "$R"); printf 'java blocks %s, kotlin blocks %s, framework imports %s, connector imports %s, record numbers in the program %s, old sentence %s, local paths %s\n' "$NJ" "$NK" "$FW" "$CONN" "$RNUM" "$OLD" "$LOCAL"; test "$NJ" = 1 && test "$NK" = 1 && test "$FW" = 0 && test "$CONN" -ge 1 && test "$RNUM" = 0 && test "$OLD" = 0 && test "$LOCAL" = 0 && test -z "$ST" && test "$(grep -cx 'product-version: "2026.1.9"' "$R")" = 1 && test "$(grep -cx 'updated: "2026-12-22"' "$R")" = 1 && test "$(grep -cx 'status: "open"' "$R")" = 1 && test "$(grep -c '2026\.1\.9' <<<"$MR")" -ge 1 && test "$(grep -c 'TRACE' <<<"$MR")" -ge 1 && test "$(grep -c 'GetHead' <<<"$MR")" -ge 1 && test "$(grep -c 'AxonServerContainer' <<<"$MR")" -ge 1 && test "$(grep -c 'Root cause' <<<"$MR")" -ge 1 && test "$(grep -ci 'open question' <<<"$MR")" -ge 1 && test "$(grep -c 'ReserveHandler' <<<"$RC")" -ge 1 && test "$(grep -c 'CommitHandler' <<<"$RC")" -ge 1 && test "$(grep -c 'MinimalRepro' <<<"$HV")" -ge 1 && mise x -- ./gradlew checkUpstreamRecords spotlessCheck --console=plain -q </dev/null && mise x -- scripts/lint.sh editorconfig typos vale latin-script eol </dev/null || exit 1
mise x -- ./gradlew -p "$D" printClasspath --no-daemon -q --console=plain </dev/null && test -s "$D/classpath.txt" && mise x -- javac -cp "$(cat "$D/classpath.txt")" -d "$D/classes" "$D/MinimalRepro.java" </dev/null && printf 'compiled %s\n' "$D/MinimalRepro.java" || exit 1
IMG=$(sed -n 's/^image-axonserver = "\(.*\)"$/\1/p' gradle/libs.versions.toml); test -n "$IMG" || exit 1; CN="up0015-qan-$(date +%s)-$$"; trap 'docker rm -f "$CN" >/dev/null 2>&1' EXIT; docker run -d --name "$CN" -p 127.0.0.1::8024 -p 127.0.0.1::8124 -e AXONIQ_AXONSERVER_STANDALONE_DCB=true -e AXONIQ_AXONSERVER_DEVMODE_ENABLED=true "$IMG" >/dev/null || exit 1; HP=$(docker port "$CN" 8024/tcp | head -n 1 | sed 's/.*://'); GP=$(docker port "$CN" 8124/tcp | head -n 1 | sed 's/.*://'); test -n "$HP" && test -n "$GP" || exit 1; UP=; for _ in $(seq 1 240); do C=$(curl -fsS "http://127.0.0.1:$HP/v1/public/context" 2>/dev/null || true); case "$C" in *'"default"'*) UP=1; break ;; esac; sleep 0.5; done; test -n "$UP" || exit 1
mise x -- java -cp "$(cat "$D/classpath.txt")" "$D/MinimalRepro.java" "127.0.0.1:$GP" </dev/null >"$D/run.log" 2>&1 || { tail -n 20 "$D/run.log"; exit 1; }; grep -v 'SLF4J' "$D/run.log"; LAST=$(grep -E '^[0-9]+ of [0-9]+ ' "$D/run.log" | tail -n 1); MISSED=${LAST%% *}; printf 'Program sha256: %s\nImage: %s\nLog: %s\n' "$SHA" "$IMG" "$D/run.log"; test -n "$MISSED" && test "$MISSED" -ge 1 || exit 1
git diff --quiet origin/main...HEAD -- . ':(exclude).planning/quick/261222-qan-up-0015-docs-upstream-0015-conflict-read' ':(exclude)docs/upstream/0015-conflict-read-before-visibility.md' ':(exclude).planning/debug/up0015-standalone-repro.md'</automated>
    <!-- java blocks in Minimal reproduction: [HEAD=0 EXPECT==1 @5dc3275a]; kotlin blocks: [HEAD=0 EXPECT==1 @5dc3275a GUARD MUTATION: give the build file a kts tag, so the extraction finds none] -->
    <!-- org.axonframework in the program: [HEAD=absent EXPECT==0 GUARD MUTATION: paste the harness that uses Axon Framework]; connector imports: [HEAD=absent EXPECT>=1]; record numbers in the program, case-insensitive: [HEAD=absent EXPECT==0 GUARD MUTATION: keep the session's client name, which the session copy carries once] -->
    <!-- Testcontainers and the pointer to Root cause in Minimal reproduction: [HEAD=0 EXPECT>=1 @5dc3275a] -->
    <!-- the sentence that no outside reproduction exists: [HEAD=1 EXPECT==0 @5dc3275a]; local paths in added lines of the record: [HEAD=0 EXPECT==0 GUARD MUTATION: copy a log path of the session into the record]; lines of uncommitted changes of the record: [HEAD=0 EXPECT==0 GUARD MUTATION: leave an edit uncommitted] -->
    <!-- product-version 2026.1.9: [HEAD=0 EXPECT==1 @5dc3275a]; updated 2026-12-22: [HEAD=0 EXPECT==1 @5dc3275a]; status open: [HEAD=1 EXPECT==1 GUARD MUTATION: set status reported] -->
    <!-- each of 2026.1.9, TRACE, GetHead and open question in Minimal reproduction: [HEAD=0 EXPECT>=1 @5dc3275a]; each of ReserveHandler and CommitHandler in Root cause: [HEAD=0 EXPECT>=1 @5dc3275a]; MinimalRepro in How to verify removal: [HEAD=0 EXPECT>=1 @5dc3275a] -->
    <!-- exit status of checkUpstreamRecords, spotlessCheck and the five lint steps: [HEAD=0 EXPECT==0 @5dc3275a GUARD MUTATION: an unknown word outside a code span, so Vale fails] -->
    <!-- scratch classpath and javac: [HEAD=absent EXPECT==0 GUARD MUTATION: a typo in an import of the program, so javac fails]; missed rounds of the run: [HEAD=absent EXPECT>=1 GUARD MUTATION: run with eventsInA 1 and a warm store, where rounds rarely miss] -->
    <!-- allowlist, exit status of the last line: [HEAD=0 EXPECT==0 @5dc3275a GUARD MUTATION: commit a change to .planning/STATE.md on the branch]; a failed gate, check, build, start or run exits 1 through the first four lines -->
  </verify>
  <done>The record's Minimal reproduction holds the program with a neutral client name, its recipe, the results per
  container kind with the sentence on the Testcontainers-style container, the knobs, the raw TRACE examples, GetHead,
  a pointer to Root cause and the open questions on 2026.1.9; Root cause owns the observed order and what sets the
  window; How to verify removal runs the program first and counts only runs with a rejected append; the record passes `checkUpstreamRecords`, Spotless and five lint steps; the program from the
  record compiled and, against a fresh container of the pinned image, missed in at least one rejected round, and the
  log path, sha256 and image are noted for the SUMMARY.</done>
</task>

<task type="auto">
  <name>Task 2: Search, target, the plain issue draft and the reviews the executor can run</name>
  <files>docs/upstream/0015-conflict-read-before-visibility.md</files>
  <precondition>Task 1 is committed and its run showed at least one miss; `claude` is on PATH and `codex login status` exits 0.</precondition>
  <read_first>
    - .claude/skills/upstream-contribution/SKILL.md (sections Start here, Before drafting, Writing the text)
    - .claude/skills/writing-for-readers/SKILL.md (whole file)
    - .claude/skills/independent-reviews/SKILL.md (whole file)
    - docs/templates/upstream-issue.md (whole file)
    - docs/adr/0030-upstream-publication-after-reviews-and-approval.md (parts The approval gate, Search first, Texts for maintainers, Reviews)
    - docs/adr/0044-findings-by-meaning-and-clarity-by-the-author.md (how a finding counts)
    - docs/upstream/0037-axoniq-testcontainer-compile-scope.md lines 86-170 (Prior reports and a fenced draft)
    - docs/upstream/0013-axon-server-dcb-context-flag.md lines 68-92 (the forum as the target for Axon Server)
  </read_first>
  <action>
Search, choose the target, write the draft as a user would, and run the three reviews that need no Agent tool
(D-05, D-06, D-07).

1. Check the precondition; if it fails, stop and report what is missing, never substitute a reviewer (D-07). Resolve
   GSD with `T=.claude/gsd-core/bin/gsd-tools.cjs; test -f "$T" || T="$(sed -n
   's|^gitdir: \(.*\)/\.git/worktrees/.*$|\1|p' .git)/$T"; test -f "$T"` and `gsd_run() { node "$T" "$@"; }`, as the
   Codex commands of the skill read the model and the effort with `gsd_run`.
2. Search before drafting (D-05), GET only. In GitHub, through `gh search issues` and `gh search prs` with
   `--owner AxonIQ`, run queries such as `ConsistencyConditionException`, `"consistency marker"`,
   `DCB append rejected`, `conflicting event`, `AppendEventsTransactionRejectedException` and `GetHead`. For GitHub
   discussions, read `has_discussions` of every AxonIQ repository with `gh api --method GET` on the organisation's
   repositories, then for each query run `curl -fsS --get https://github.com/search --data-urlencode "q=org:AxonIQ
   <query>" --data-urlencode type=discussions -H 'Accept: application/json'` and read `result_count` and the results
   under `.payload.blackbirdSearchRoute`, plus the control query of the bare `repo:` qualifier of each repository
   with discussions. On the forum, `curl -fsS --get --data-urlencode "q=<query>" https://discuss.axoniq.io/search.json`
   with the queries that fit a forum. Check the tracker with `gh api --method GET` on the repositories of the AxonIQ
   organisation whose name holds `server`, reading `has_issues` and `archived`, and read the categories of the forum.
   Keep below 30 requests a minute, and below 10 a minute for the web search. When a report of the same problem
   exists, stop and report its link (D-05).
3. Add the section `## Prior reports` after How to verify removal: the date and UTC time, where the search ran
   (issues, pull requests, discussions with the control counts, the forum), each query and the result, with a link to
   each related report and how it differs, and the tracker check. Task 4 adds the repeat.
4. Replace the whole section Upstream issue draft (D-06): a `Target:` paragraph with the target, the reason and the
   date of the tracker check; one status paragraph (not published, drafted on 2026-12-22, waits for the reviews and
   then the author's approval, ADR-0030); a `Title:` line; `<!-- prettier-ignore -->` and the text in a four-backtick
   `markdown` fence. Before the first sentence, write the reader line and the detail tree of `writing-for-readers` for
   yourself, not into the text. The text follows `docs/templates/upstream-issue.md`: Where a user hits this,
   Environment and versions (Axon Server 2026.1.9 and the image, `axonserver-connector-java` 2026.1.2, Temurin 25, macOS
   with colima), Steps to reproduce (the server start; how to get the classpath, as D-02 says; the program, the same
   `java` block as Minimal reproduction, byte for byte; the run command), Expected behavior, Actual behavior (a few
   output lines of the Task 1 run, verbatim, and the count of its last line), Likely place if it helps (at most one
   pointer, no fix design), and the footer `_Prepared with an AI coding agent; I reviewed and approved the text before
   posting._` as its last line. Nothing in the text points at this repository, its records, ADRs or planning files.
   Answer the seven questions of `writing-for-readers` (Check before showing a draft) on the draft and fix every no.
5. Stage the record with plain `git add` and commit `docs(quick-261222-qan): draft the Axon Server issue of UP-0015`.
   Run the verify block once on this commit, so the reviewers read a draft that meets the structure gates.
6. Run three passes of the `independent-reviews` skill on the committed draft, with its commands and request contents:
   - Codex fact: `codex exec` read-only in the checkout root with the draft, the instruction to verify every claim
     against the code and the record with `path:line` and a HIGH, MEDIUM or LOW rating, the brief of the fact pass on
     an upstream issue draft, the review questions of ADR-0029 (Confirmation) with the absolute path of
     `docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md` in this checkout, and the two sentences every
     Codex request carries.
   - Claude reader and Codex reader: the brief of `writing-for-readers`, the reader a maintainer of Axon Server at
     Axoniq who knows its DCB API and has not seen this problem, the text the body of the fence.
7. Triage every finding by ADR-0030 and ADR-0044 and fix it or answer it with a reason, under the stopping rule of
   D-07. A fix of the program changes both copies in one edit and repeats the reproduction run of D-07 on the new
   commit. Keep the draft within D-06 and the gates below. Commit the fixes with plain `git add`, each git command on
   its own: `docs(quick-261222-qan): apply the Codex and reader reviews of the UP-0015 draft`.
8. Run the verify block on the committed tree. Fix each finding at its root and commit each fix. Keep for the
   checkpoint return of Task 3 the table of the findings of this task (Pass, Severity, Finding, Disposition) and the
   output of every reproduction run.
  </action>
  <verify>
    <automated>set -o pipefail; R=docs/upstream/0015-conflict-read-before-visibility.md; FOOTER='_Prepared with an AI coding agent; I reviewed and approved the text before posting._'; sec() { awk -v h="## $2" '!fence && $0==h {f=1; next} f && !fence && /^## / {exit} { if (!fence) { if (match($0, /^```+/)) fence=substr($0,1,RLENGTH) } else if ($0==fence) fence="" } f' "$1"; }; code() { awk -v lang="$1" 'b==1 && $0==ind "```" {b=2; next} b==1 { if (substr($0,1,length(ind))==ind) print substr($0,length(ind)+1); else print $0; next } b==0 && $0 ~ ("^ *```" lang "$") {ind=substr($0,1,index($0,"```")-1); b=1}'; }; ncode() { awk -v lang="$1" '$0 ~ ("^ *```" lang "$") {n++} END {print n+0}'; }; fbody() { awk 'b==1 && /^````$/ {b=2; next} b==1 {print; next} b==0 && /^````markdown$/ {b=1}'; }; BASE=$(git merge-base HEAD origin/main) || exit 1; MR=$(sec "$R" 'Minimal reproduction'); DR=$(sec "$R" 'Upstream issue draft'); PR=$(sec "$R" 'Prior reports'); F=$(fbody <<<"$DR"); NF=$(grep -c '^````markdown$' <<<"$DR"); FJ=$(ncode java <<<"$F"); HEADS=$(grep -cE '^#{1,4} (Where a user hits this|Environment and versions|Steps to reproduce|Expected behaviou?r|Actual behaviou?r)$' <<<"$F"); OLDH=$(grep -cE '^#{2,4} (Analysis|Proposed fix)$' <<<"$DR"); BLOB=$(grep -o 'github\.com/AxonIQ/[^ )]*/blob/' <<<"$DR" | wc -l | tr -d ' '); INT=$(grep -ciE 'docs/|up.?00[0-9]{2}|adr-[0-9]|\.planning|decisioncapture|aanbrn|axon5-dcb-courses' <<<"$F"); CPC=$(grep -c 'io\.axoniq:axonserver-connector-java:' <<<"$F"); CPP=$(grep -ci 'classpath' <<<"$F"); FOOT=$(grep -cxF "$FOOTER" <<<"$F"); LASTF=$(grep -v '^[[:space:]]*$' <<<"$F" | tail -n 1); AI=$(grep -c 'AI coding agent' "$R"); PH=$(grep -c 'Placeholder' "$R"); DATED=$(grep -c '2026-12-22' <<<"$DR"); PRD=$(grep -c '2026-12-22' <<<"$PR"); PRF=$(grep -c 'discuss\.axoniq\.io' <<<"$PR"); PRDI=$(grep -ci 'discussion' <<<"$PR"); DF=$(git diff "$BASE" HEAD -- "$R") || exit 1; LOCAL=$(grep '^+' <<<"$DF" | grep -cE '/Users/|/private/|/home/|scratchpad'); MSG=$(git log --format=%B "$BASE"..HEAD) || exit 1; HASH=$(grep -cE '#[0-9]' <<<"$MSG"); ST=$(git status --porcelain -- "$R"); printf 'fences %s, java blocks %s, headings %s, old parts %s, source links %s, internal %s, connector %s, classpath %s, footer %s, AI lines %s, placeholder %s, draft dates %s, search dates %s, forum %s, discussions %s, local %s, commit numbers %s\n' "$NF" "$FJ" "$HEADS" "$OLDH" "$BLOB" "$INT" "$CPC" "$CPP" "$FOOT" "$AI" "$PH" "$DATED" "$PRD" "$PRF" "$PRDI" "$LOCAL" "$HASH"; test "$NF" = 1 && test "$FJ" = 1 && diff <(code java <<<"$MR") <(code java <<<"$F") >/dev/null && test "$HEADS" -ge 5 && test "$OLDH" = 0 && test "$BLOB" -le 1 && test "$INT" = 0 && test "$CPC" -ge 1 && test "$CPP" -ge 1 && test "$FOOT" = 1 && test "$LASTF" = "$FOOTER" && test "$AI" = 1 && test "$PH" = 0 && test "$DATED" -ge 1 && test "$PRD" -ge 1 && test "$PRF" -ge 1 && test "$PRDI" -ge 1 && test "$LOCAL" = 0 && test "$HASH" = 0 && test -z "$ST" && test "$(grep -cx 'status: "open"' "$R")" = 1 && test "$(grep -cx 'reported: null' "$R")" = 1 && test "$(grep -cx 'upstream: \[\]' "$R")" = 1 || exit 1
mise x -- ./gradlew checkUpstreamRecords spotlessCheck --console=plain -q </dev/null && mise x -- scripts/lint.sh editorconfig typos vale latin-script eol </dev/null || exit 1
git diff --quiet origin/main...HEAD -- . ':(exclude).planning/quick/261222-qan-up-0015-docs-upstream-0015-conflict-read' ':(exclude)docs/upstream/0015-conflict-read-before-visibility.md' ':(exclude).planning/debug/up0015-standalone-repro.md'</automated>
    <!-- markdown fences in the draft section: [HEAD=0 EXPECT==1 @5dc3275a]; java blocks in the fence: [HEAD=0 EXPECT==1 @5dc3275a]; exit status of the diff of the draft's program against the record's: [HEAD=absent EXPECT==0 GUARD MUTATION: change one line of the program in the draft only] -->
    <!-- template headings in the fence: [HEAD=0 EXPECT>=5 @5dc3275a]; Analysis and Proposed fix headings in the draft section: [HEAD=2 EXPECT==0 @5dc3275a]; source permalinks in the draft section: [HEAD=2 EXPECT<=1 @5dc3275a] -->
    <!-- internal pointers in the fence, case-insensitive, record numbers written with or without a hyphen: [HEAD=0 EXPECT==0 GUARD MUTATION: cite the record, an ADR or the session's client name in the text]; the connector coordinate and the word classpath in the fence: [HEAD=0 EXPECT>=1 @5dc3275a]; the footer in the fence: [HEAD=0 EXPECT==1 @5dc3275a]; exit status of the comparison of the last line with the footer: [HEAD=absent EXPECT==0 GUARD MUTATION: put the footer above Likely place]; AI lines in the record: [HEAD=1 EXPECT==1 GUARD MUTATION: keep the old footer of the withheld draft next to the new one]; placeholder: [HEAD=1 EXPECT==0 @5dc3275a] -->
    <!-- 2026-12-22 in the draft section: [HEAD=0 EXPECT>=1 @5dc3275a]; in Prior reports: [HEAD=absent EXPECT>=1 @5dc3275a]; the forum in Prior reports: [HEAD=absent EXPECT>=1 @5dc3275a]; discussions in Prior reports: [HEAD=absent EXPECT>=1 @5dc3275a] -->
    <!-- local paths in added lines: [HEAD=0 EXPECT==0 GUARD MUTATION: a temporary log path copied into the draft]; number sign with a digit in the branch's commit messages: [HEAD=0 EXPECT==0 @5dc3275a GUARD MUTATION: a commit message citing an upstream issue number]; lines of uncommitted changes: [HEAD=0 EXPECT==0 GUARD MUTATION: leave a review fix unstaged]; each of status open, reported null and upstream empty: [HEAD=1 EXPECT==1 GUARD MUTATION: set status reported with a link] -->
    <!-- exit status of checkUpstreamRecords, spotlessCheck and the five lint steps: [HEAD=0 EXPECT==0 GUARD MUTATION: a Prior reports heading with no content, so checkUpstreamRecords fails]; allowlist, exit status of the last line: [HEAD=0 EXPECT==0 @5dc3275a GUARD MUTATION: archive the debug session in this task] -->
  </verify>
  <done>Prior reports records the search of 2026-12-22 over issues, pull requests, discussions and the forum, and the
  tracker check; the draft is a plain user report in the template's layout, in one fence, with the record's program
  byte for byte, how to get its classpath, no internal pointer, at most one source link and the footer last; the
  Codex fact pass and the Claude and Codex reader passes ran on it and every finding is fixed or answered; the record
  stays open and unpublished; Spotless, `checkUpstreamRecords` and five lint steps pass.</done>
</task>

<task type="checkpoint:human-action" gate="blocking">
  <name>Task 3: The orchestrating session runs the Opus fact pass on the final draft</name>
  <action>Run the fact pass of the fresh agent of the `independent-reviews` skill on the draft as Task 2 left it, as an Agent call with `model: "opus"`; the executor has no Agent tool, so the orchestrating session runs it (D-07).</action>
  <instructions>
    The executor committed the draft, ran the Codex fact pass and the Claude and Codex reader passes and applied their findings (Task 2), then returned here. Its checkpoint return names the commit of the draft, the log path and the verbatim output of every reproduction run with the program sha256 and the image, and the table of the findings of Task 2 with their dispositions (D-10).
    The orchestrating session dispatches one Agent call with `model: "opus"`, read-only, on the executor's worktree at that commit, with the brief of the fact pass on an upstream issue draft from the `independent-reviews` skill: the draft (section Upstream issue draft of `docs/upstream/0015-conflict-read-before-visibility.md`), the record to read whole as the source of the facts, the log of the run of record, and the review questions of ADR-0029 (Confirmation) about the record. The agent verifies its findings with probes and gets none of the conclusions of this plan or the findings of Task 2.
    When the session cannot dispatch an Agent on opus, the plan stops here and reports it: no substitute reviewer.
  </instructions>
  <verification>Task 4 checks that its resume carries the Opus findings, or the agent's statement that it found none, for the commit that the checkpoint return names, and that HEAD is that commit.</verification>
  <resume-signal>A continuation resumes at Task 4 with the Opus findings verbatim and the checkpoint return of Task 3 embedded.</resume-signal>
</task>

<task type="auto">
  <name>Task 4: Apply the Opus findings, repeat the search and close unit H2</name>
  <files>docs/upstream/0015-conflict-read-before-visibility.md, .planning/debug/up0015-standalone-repro.md, .planning/debug/resolved/up0015-standalone-repro.md, .planning/debug/knowledge-base.md, .planning/todos/pending/2026-11-28-find-a-minimal-reproduction-for-up-0015.md, .planning/todos/completed/2026-11-28-find-a-minimal-reproduction-for-up-0015.md, .planning/notes/2026-12-20-full-work-plan-to-phase-4.md</files>
  <precondition>The resume carries the Opus findings, or the agent's statement that it found none, for the draft commit that the embedded checkpoint return of Task 3 names, and HEAD is that commit.</precondition>
  <read_first>
    - .claude/skills/independent-reviews/SKILL.md (section Fact pass)
    - docs/adr/0030-upstream-publication-after-reviews-and-approval.md part Reviews
    - docs/adr/0044-findings-by-meaning-and-clarity-by-the-author.md (how a finding counts)
    - .planning/debug/knowledge-base.md (whole file, its first entry is the format)
    - .planning/notes/2026-12-20-full-work-plan-to-phase-4.md lines 462-470 and 562-570 (units marked done), 516-518 (H2) and 577-593 (Waits)
    - .planning/todos/completed/2026-12-20-write-the-claude-md-section-map-and-marker-grammar-in-one-so.md (an Outcome)
  </read_first>
  <action>
Apply the last review, repeat the search and close unit H2 (D-05, D-07, D-09).

1. Check the precondition; if it fails, stop and report what is missing, never substitute a reviewer (D-07). Resolve
   GSD as Task 2, step 1, does.
2. Triage every Opus finding by ADR-0030 and ADR-0044 and fix it or answer it with a reason, under the stopping rule of
   D-07. A fix of the program changes both copies in one edit and repeats the reproduction run of D-07 (Task 1's verify
   block without its last line) on the new commit. When the fix of a HIGH finding rewrote a whole section of the
   draft, commit, then stop and return at a checkpoint of Task 3's shape that names the new commit, so the
   orchestrating session runs one more Opus fact pass. Keep the draft within D-06 and the gates of Task 2.
3. Repeat the search of Task 2, step 2, right before the handover (ADR-0030, Search first), over issues, pull
   requests, discussions and the forum, and record it in Prior reports as a second dated entry with its queries and
   result. Update the status paragraph of the draft: reviewed on 2026-12-22 by the four passes, waits for the author's
   approval (ADR-0030); nothing published.
4. Archive the session (D-09): `git mv .planning/debug/up0015-standalone-repro.md
   .planning/debug/resolved/up0015-standalone-repro.md`; in the moved file set `status: resolved` (its `updated`
   already reads 2026-12-22), change the `next_action` line of Current Focus to name the hand-over done, and add to the
   Resolution the line `recorded:` naming `docs/upstream/0015-conflict-read-before-visibility.md` and quick task
   261222-qan. Append to `.planning/debug/knowledge-base.md`, in the format of its first entry, the entry
   `## up0015-standalone-repro — ` followed by a one-line description, with the date, the error patterns, the root
   cause of the Resolution (its AND-gate joined), the fix (none in code; the re-read workaround of the earlier entry
   stays; recorded in UP-0015), the files changed (the record), why not caught (the server's ordering is closed source,
   and the first standalone attempt read too late) and the recurrence guard (the program in How to verify removal of
   UP-0015 and the late-visibility tests that the earlier entry names), closed by `---`.
5. Close the todo: run `node "$T" todo complete 2026-11-28-find-a-minimal-reproduction-for-up-0015.md`, then append
   with the Edit tool, after its last line, a blank line, `## Outcome`, a blank line and one paragraph wrapped at 120
   columns: done on 2026-12-22 by the debug session `.planning/debug/resolved/up0015-standalone-repro.md` and quick
   task 261222-qan on the branch `gsd/phase-4-up0015-reproduction`; the program on the official Java connector alone
   and the server's order are recorded in UP-0015 with the reviewed issue draft, which waits for the author's approval.
6. In the work plan (D-09): after the bold title of H2 add `— done on 2026-12-22:` with the session, the record and this
   quick task, keeping the rest of the paragraph; change the second cell of the row `H2 UP-0015 issue` of Waits to the
   author's approval of the draft in UP-0015, then, after publication, Axoniq's answer.
7. Stage the record, the old and the new session path, the knowledge base, both todo paths and the work plan with
   plain `git add`, each git command on its own, never `.planning/STATE.md`, and commit
   `docs(quick-261222-qan): apply the Opus review of the UP-0015 draft and close unit H2`.
8. Write the SUMMARY (do not commit it): the decisions D-01 to D-10; the target and both searches; the table of every
   finding of the four passes (Pass, Severity, Finding, Disposition), the rows of Task 2 taken from the checkpoint
   return, with the pass names of D-07; the run of the final program, verbatim, under the lines
   `Program sha256: <hex>` and `Reproduction result: <N> of <M> ...` copied from its output (from the checkpoint
   return, or from the repeated run when this task changed the program); and the verification list of
   `verify-before-commit` (section 7) with each command, result and commit.
9. Run the verify block on the committed tree. The full `mise x -- scripts/lint.sh` takes about six minutes; wait for
   it as `verify-before-commit` says. Fix each finding at its root and commit each fix.
  </action>
  <verify>
    <automated>set -o pipefail; R=docs/upstream/0015-conflict-read-before-visibility.md; S=.planning/quick/261222-qan-up-0015-docs-upstream-0015-conflict-read/261222-qan-SUMMARY.md; W=.planning/notes/2026-12-20-full-work-plan-to-phase-4.md; DS=.planning/debug/resolved/up0015-standalone-repro.md; KB=.planning/debug/knowledge-base.md; TD=2026-11-28-find-a-minimal-reproduction-for-up-0015.md; FOOTER='_Prepared with an AI coding agent; I reviewed and approved the text before posting._'; sec() { awk -v h="## $2" '!fence && $0==h {f=1; next} f && !fence && /^## / {exit} { if (!fence) { if (match($0, /^```+/)) fence=substr($0,1,RLENGTH) } else if ($0==fence) fence="" } f' "$1"; }; code() { awk -v lang="$1" 'b==1 && $0==ind "```" {b=2; next} b==1 { if (substr($0,1,length(ind))==ind) print substr($0,length(ind)+1); else print $0; next } b==0 && $0 ~ ("^ *```" lang "$") {ind=substr($0,1,index($0,"```")-1); b=1}'; }; ncode() { awk -v lang="$1" '$0 ~ ("^ *```" lang "$") {n++} END {print n+0}'; }; fbody() { awk 'b==1 && /^````$/ {b=2; next} b==1 {print; next} b==0 && /^````markdown$/ {b=1}'; }; BASE=$(git merge-base HEAD origin/main) || exit 1; MR=$(sec "$R" 'Minimal reproduction'); DR=$(sec "$R" 'Upstream issue draft'); PR=$(sec "$R" 'Prior reports'); F=$(fbody <<<"$DR"); SHA=$(code java <<<"$MR" | shasum -a 256 | cut -c1-64); H2=$(awk '/^\*\*H2\. /{f=1} f && /^$/ {exit} f' "$W"); NSHA=$(grep -cF "Program sha256: $SHA" "$S"); NRES=$(grep -cE '^Reproduction result: [1-9][0-9]* of [1-9][0-9]*' "$S"); EMPTY=$(grep -cE '\|[[:space:]]*\|[[:space:]]*$' "$S"); PRD=$(grep -c '2026-12-22' <<<"$PR"); PRDI=$(grep -ci 'discussion' <<<"$PR"); MSG=$(git log --format=%B "$BASE"..HEAD) || exit 1; HASH=$(grep -cE '#[0-9]' <<<"$MSG"); DF=$(git diff "$BASE" HEAD -- "$R") || exit 1; LOCAL=$(grep '^+' <<<"$DF" | grep -cE '/Users/|/private/|/home/|scratchpad'); ST=$(git status --porcelain -- "$R" "$W" "$DS" "$KB" .planning/debug/up0015-standalone-repro.md ".planning/todos/completed/$TD" ".planning/todos/pending/$TD"); printf 'program %s in summary %s, result lines %s, empty dispositions %s, search dates %s, discussions %s, commit numbers %s, local %s\n' "$SHA" "$NSHA" "$NRES" "$EMPTY" "$PRD" "$PRDI" "$HASH" "$LOCAL"; test -f "$S" && test "$NSHA" -ge 1 && test "$NRES" -ge 1 && test "$EMPTY" = 0 && for P in 'Opus fact' 'Codex fact' 'Claude reader' 'Codex reader'; do test "$(grep -cF "$P" "$S")" -ge 1 || exit 1; done && test "$PRD" -ge 2 && test "$PRDI" -ge 2 && test "$HASH" = 0 && test "$LOCAL" = 0 && test -z "$ST" && test "$(grep -c '^````markdown$' <<<"$DR")" = 1 && test "$(ncode java <<<"$F")" = 1 && diff <(code java <<<"$MR") <(code java <<<"$F") >/dev/null && test "$(grep -cE '^#{1,4} (Where a user hits this|Environment and versions|Steps to reproduce|Expected behaviou?r|Actual behaviou?r)$' <<<"$F")" -ge 5 && test "$(grep -ciE 'docs/|up.?00[0-9]{2}|adr-[0-9]|\.planning|decisioncapture|aanbrn|axon5-dcb-courses' <<<"$F")" = 0 && test "$(grep -c 'axonserver-connector-java' <<<"$F")" -ge 1 && test "$(grep -ci 'classpath' <<<"$F")" -ge 1 && test "$(grep -v '^[[:space:]]*$' <<<"$F" | tail -n 1)" = "$FOOTER" && test "$(grep -c 'AI coding agent' "$R")" = 1 && test "$(grep -o 'github\.com/AxonIQ/[^ )]*/blob/' <<<"$DR" | wc -l | tr -d ' ')" -le 1 && test "$(grep -cx 'status: "open"' "$R")" = 1 && test "$(grep -cx 'reported: null' "$R")" = 1 && test "$(grep -cx 'upstream: \[\]' "$R")" = 1 || exit 1
test -f "$DS" && test ! -e .planning/debug/up0015-standalone-repro.md && test "$(grep -cx 'status: resolved' "$DS")" = 1 && test "$(grep -c '261222-qan' "$DS")" -ge 1 && test "$(grep -c '^## up0015-standalone-repro — ' "$KB")" = 1 && test -f ".planning/todos/completed/$TD" && test ! -e ".planning/todos/pending/$TD" && test "$(grep -c '^## Outcome$' ".planning/todos/completed/$TD")" -ge 1 && test "$(grep -c 'done on 2026-12-22' <<<"$H2")" -ge 1 && test "$(grep -cE '^\| H2 UP-0015 issue \|.*approv' "$W")" = 1 && mise x -- ./gradlew checkUpstreamRecords spotlessCheck --console=plain -q </dev/null && mise x -- scripts/lint.sh </dev/null || exit 1
git diff --quiet origin/main...HEAD -- . ':(exclude).planning/quick/261222-qan-up-0015-docs-upstream-0015-conflict-read' ':(exclude)docs/upstream/0015-conflict-read-before-visibility.md' ':(exclude).planning/debug/up0015-standalone-repro.md' ':(exclude).planning/debug/resolved/up0015-standalone-repro.md' ':(exclude).planning/debug/knowledge-base.md' ':(exclude).planning/todos/pending/2026-11-28-find-a-minimal-reproduction-for-up-0015.md' ':(exclude).planning/todos/completed/2026-11-28-find-a-minimal-reproduction-for-up-0015.md' ':(exclude).planning/notes/2026-12-20-full-work-plan-to-phase-4.md'</automated>
    <!-- the sha256 of the record's final program in the SUMMARY: [HEAD=absent EXPECT>=1 GUARD MUTATION: a review fix changes the program and the run is not repeated]; a result line with at least one miss: [HEAD=absent EXPECT>=1 GUARD MUTATION: copy a run without a miss] -->
    <!-- table rows with an empty last cell: [HEAD=absent EXPECT==0 GUARD MUTATION: list a finding without a disposition]; each of the four pass names: [HEAD=absent EXPECT>=1 GUARD MUTATION: skip the Codex reader pass] -->
    <!-- 2026-12-22 in Prior reports: [HEAD=absent EXPECT>=2 GUARD MUTATION: skip the repeat search]; lines naming discussions in Prior reports: [HEAD=absent EXPECT>=2 GUARD MUTATION: repeat the search without discussions]; commit numbers: [HEAD=0 EXPECT==0 @5dc3275a GUARD MUTATION: a commit message citing an upstream issue number]; local paths: [HEAD=0 EXPECT==0 GUARD MUTATION: a review fix copies a temporary path into the record]; lines of uncommitted changes: [HEAD=0 EXPECT==0 GUARD MUTATION: leave the work plan unstaged] -->
    <!-- exit status of the repeated gates of Task 2 after the fixes (one fence, one java block equal to the record's, the five headings, no internal pointer, the classpath, the footer last, one AI line, at most one source link, status open with reported null and upstream empty): [HEAD=absent EXPECT==0 GUARD MUTATION: a review fix adds an analysis link or a pointer to the record] -->
    <!-- resolved session: [HEAD=absent EXPECT==present]; old session path: [HEAD=present EXPECT==absent]; status resolved: [HEAD=0 EXPECT==1]; the quick task in the session: [HEAD=0 EXPECT>=1]; knowledge-base entry: [HEAD=0 EXPECT==1 @5dc3275a GUARD MUTATION: append the entry twice] -->
    <!-- completed todo: [HEAD=absent EXPECT==present]; pending todo: [HEAD=present EXPECT==absent]; its Outcome: [HEAD=absent EXPECT>=1]; done on 2026-12-22 in the H2 paragraph: [HEAD=0 EXPECT>=1 @5dc3275a]; the Waits row names the approval: [HEAD=0 EXPECT==1 @5dc3275a] -->
    <!-- exit status of checkUpstreamRecords, spotlessCheck and the full lint run: [HEAD=0 EXPECT==0 GUARD MUTATION: a review fix leaves a Vale finding in the prose of the record]; allowlist, exit status of the last line: [HEAD=0 EXPECT==0 @5dc3275a GUARD MUTATION: commit a change to .planning/STATE.md on the branch] -->
  </verify>
  <done>The four review passes ran, every finding is fixed or answered in the SUMMARY table, and the draft still meets
  every gate of Task 2; Prior reports holds the repeat search with discussions; the SUMMARY carries the run of the final
  program with its sha256 and at least one miss; the session is archived as resolved with its knowledge-base entry, the
  H2 todo is completed with its Outcome and the work plan marks H2 done with its publication waiting for the author's
  approval; `checkUpstreamRecords`, Spotless and the full lint run pass; nothing
  was published.</done>
</task>

</tasks>

<source_audit>
| Source item (task description, orchestrator context, required reading, planner contributions) | Plan coverage |
|---|---|
| GOAL: Minimal reproduction holds the 143-line connector-only program, A with 5,000 events and B one event 15 ms later, the miss rates per container kind | D-01 to D-03; Task 1 step 2; the java, kotlin, import, record-number and Testcontainers gates |
| GOAL: the knobs that open the window and those that do not | Task 1 step 2 (knobs) |
| GOAL: the server TRACE evidence (reserve, reject, empty Source, commit) and the GetHead observation | D-04; Task 1 step 2 (raw examples, GetHead, the pointer) and step 3 (the order in Root cause); the TRACE, GetHead and pointer gates |
| GOAL: the image version it ran on (2026.1.9) and the open questions | D-04; Task 1 steps 1-2; the version and open-question gates |
| GOAL: Root cause updated from inference to the observed order | D-04; Task 1 step 3; the ReserveHandler and CommitHandler gates |
| GOAL: the draft follows the template, ADR-0030, `upstream-contribution` and `writing-for-readers` | D-06; Task 2 step 4; the fence, heading, old-part, link, pointer, classpath and footer gates |
| GOAL: a plain user report with what was run, happened, expected, steps with the reproduction, at most one pointer, the AI footer | D-02, D-06; Task 2 step 4; the equality gate of the two programs |
| GOAL: the right Axoniq project for Axon Server, after a search for an existing report | D-05; Task 2 steps 2-3; Task 4 step 3; the Prior reports gates, discussions included |
| GOAL: the independent reviews (Opus fact, Codex, Claude and Codex reader), every finding fixed or answered and listed in the SUMMARY | D-07; Task 2 steps 6-7 (Codex fact, both readers); Task 3 (the Opus fact pass by the orchestrating session); Task 4 steps 2 and 8; the pass-name and empty-disposition gates |
| GOAL: the debug session moved to `.planning/debug/resolved/` with its resolution | D-09; Task 4 step 4; the session gates |
| GOAL: the work plan records H2 done and the publication as a wait on the author's approval | D-09; Task 4 step 6; the H2 and Waits gates |
| Proof: `./gradlew checkUpstreamRecords` passes | Every verify block |
| Proof: `mise x -- scripts/lint.sh` passes every step | Task 4 verify (full run); Tasks 1 and 2 run five steps |
| Proof: the reproduction in the record compiles and was re-run once on the pinned image with at least one miss, output in the SUMMARY | D-03; Task 1 verify (extraction, classpath, javac, run); Task 4 sha256 and result gates |
| No publication, no push to any upstream | D-08; the status, reported and upstream gates; the commit-message gate |
| Orchestrator: reviews by the executor through the skill's commands; Codex installed and signed in, else stop | D-07; Task 2 precondition and step 1 |
| Plan check round 1, blocker: the executor has no Agent tool for the Opus fact pass | D-07; the `checkpoint:human-action` of Task 3, its return carrying what Task 4 needs (D-10), and the continuation Task 4 |
| Plan check round 1, warnings: a removal run needs a rejected append; the re-run after Task 2 passes; a neutral client name and a case-insensitive pointer gate; discussions in both searches; Root cause owns the order | D-04 and Task 1 step 4; D-07 (the reproduction run without the allowlist line); D-01, Task 1 step 2 and the record-number gates; D-05, Task 2 step 2 and Task 4 step 3; D-04, Task 1 steps 2-3 and the pointer gate |
| Plan check round 1, info: the draft says how to get the classpath; the record says how the Testcontainers-style container differed | D-02, Task 2 step 4 and the classpath gates; D-03, Task 1 step 2 and the Testcontainers gate |
| Orchestrator: the author alone approves; GET requests only for the search | D-05, D-08 |
| Orchestrator: re-run once on the pinned image, unique container removed afterwards; other lanes use Docker and Gradle; never `--stop` | D-03, D-10; the trap and `--no-daemon` in Task 1 verify |
| Orchestrator: where the reproduction code lives, surviving the scratchpad | D-01 (in the record, with a byte-identical copy in the draft) |
| Orchestrator: one plan, at most three tasks; sonnet executor in a harness worktree; STATE.md left to the orchestrator | Three work tasks (Task 1 a tracer) and the checkpoint of Task 3 that the blocker of plan check round 1 asked for; D-09, D-10; the allowlists exclude STATE.md |
| Orchestrator: every verify block exits non-zero on a failed gate; allowlists hold for the whole branch with the debug commit | Every gate line ends in an `exit 1` on failure; each last line excludes `.planning/debug/up0015-standalone-repro.md` |
| Orchestrator: run saved verify files with `bash` or `zsh -f`; no ad-hoc `rm -rf` | D-10 (the planner ran the extractors under both shells) |
| Required reading: work plan unit H2 and its Waits table | Task 4 step 6 |
| Required reading: the reproduction sources and harness of the session | D-01: the program comes from the session's Resolution, which embeds it; the harness stays with the session's history |
| Planner addition: the H2 todo completed with an Outcome | D-09; Task 4 step 5 (the todo of unit H2) |
| Planner addition: the knowledge-base entry and the program in How to verify removal | D-09 (the older entry says the draft waits for a reproduction); D-04 (the in-project test alone can pass on a lagging server) |
| REQ UPS-01, UPS-03 | UPS-01: the record's Minimal reproduction, Root cause and Prior reports; UPS-03: the reviewed draft that waits for approval |
| Planner contributions | `<detector_outcomes>` |
| Out of scope | Publication of the draft and the forum entry (the author's step after approval, ADR-0030); running the program through Axon Framework 5.4.3 (an open question of the record) |
</source_audit>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| repository to upstream (GitHub, the Axoniq forum) | A text that leaves under the author's name cannot be taken back; only GET requests cross here in this plan |
| repository to OpenAI through the Codex CLI | The draft and repository files go to Codex for review, approved by the author on 2026-12-10 |
| executor to the shared Docker and Gradle of the machine | Other lanes run containers and daemons at the same time |
| session evidence to the record | Numbers and names from the session's logs become durable facts in a record people read |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-qan-01 | Elevation of privilege | publication without the author's approval (an issue, comment, forum post or push) | high | mitigate | D-08: GET-only requests; no push, issue, comment or post; the gates on `status: "open"`, `reported: null` and `upstream: []` in Tasks 2 and 4 |
| T-qan-02 | Information disclosure | local paths, user names, container names or internal record numbers copied from the session into the record or the draft | medium | mitigate | Task 1 intro and step 2; the local-path gate on the added lines of the record in every task; the record-number gate on the program and the case-insensitive pointer gate on the draft |
| T-qan-03 | Tampering | the draft's program drifts from the one that ran | medium | mitigate | D-01, D-07: the equality gate of the two copies in Tasks 2 and 4, and the sha256 of the final program in the SUMMARY |
| T-qan-04 | Repudiation | a commit message that names an upstream issue creates a back-reference when the branch is pushed | medium | mitigate | D-08: the commit-message gate on a number sign followed by a digit in Tasks 2 and 4 |
| T-qan-05 | Information disclosure | Codex reads `.env` or another ignored file | low | mitigate | D-08: the two sentences of every Codex request; `--sandbox read-only --ephemeral` |
| T-qan-06 | Denial of service | the re-run stops or clashes with another lane's container or daemon | low | mitigate | D-03, D-10: a unique container name, loopback ephemeral ports, an EXIT trap that removes only it, `--no-daemon`, never `--stop` |
| T-qan-07 | Spoofing | the reproduction runs on an image other than the pinned one | low | mitigate | D-03: the image with its digest is read from `gradle/libs.versions.toml` |
| T-qan-08 | Tampering | a review fix adds an unverified claim to the draft | low | mitigate | D-07: a fix that changes a factual claim is checked again with a probe; the gates of Task 2 run again in Task 4 |
| T-qan-09 | Repudiation | the Opus fact pass is skipped or replaced, and the draft reaches the author without it | medium | mitigate | D-07: Task 3 is a `checkpoint:human-action`, which auto mode does not pass; Task 4 starts only with the Opus findings for the named commit; the SUMMARY gate requires the `Opus fact` pass name |
| T-qan-SC | Tampering | npm/pip/cargo installs | low | accept | No package is installed into the repository; the scratch build resolves `io.axoniq:axonserver-connector-java:2026.1.2`, the connector that the project's `axon-server-connector` already pulls, outside the repository |
</threat_model>

<verification>
- Task 1: the record holds the program with a neutral client name, its recipe, the results, the knobs, the raw TRACE
  examples, GetHead, a pointer to Root cause, 2026.1.9 and the open questions; Root cause owns the order and the
  window; How to verify removal runs the program and counts only runs with a rejected append; the program from the
  record compiled and missed at least once against a fresh container of the pinned image.
- Task 2: Prior reports holds the dated search over issues, pull requests, discussions and the forum, and the tracker
  check; the draft is one fenced plain report in the template's layout with the record's program, how to get its
  classpath, the footer last and no internal pointer; the Codex fact pass and both reader passes ran; the record stays
  unpublished.
- Task 3: the orchestrating session ran the Opus fact pass on the commit that the checkpoint return names.
- Task 4: every finding of the four passes has a disposition in the SUMMARY; Prior reports holds the repeat; the
  SUMMARY holds the run of the final program; the session, the knowledge base, the todo and the work plan are closed;
  the full lint run passes; the branch changes no path outside the plan's list.
</verification>

<success_criteria>
- A maintainer can run the program of UP-0015 against a stock Axon Server 2026.1.9 and see a read right after a
  rejection miss the events that caused it; the run of 2026-12-22 showed at least one miss.
- The record states the order that the server itself showed, and the issue draft is a reviewed, self-contained user
  report that waits only for the author's approval.
- `checkUpstreamRecords`, `spotlessCheck` and every step of `mise x -- scripts/lint.sh` pass; nothing was published,
  and `.planning/STATE.md` is unchanged on the branch.
</success_criteria>

<output>
Create `.planning/quick/261222-qan-up-0015-docs-upstream-0015-conflict-read/261222-qan-SUMMARY.md` when done
</output>
