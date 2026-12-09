---
phase: quick-261209-sfx
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - docs/upstream/0020-record-component-tag-resolved-twice.md
  - /Users/afanasyev/.cache/af-5372/wt/common/src/main/java/org/axonframework/common/ReflectionUtils.java
  - /Users/afanasyev/.cache/af-5372/wt/common/src/test/java/org/axonframework/common/ReflectionUtilsTest.java
  - /Users/afanasyev/.cache/af-5372/wt/eventsourcing/src/main/java/org/axonframework/eventsourcing/eventstore/AnnotationBasedTagResolver.java
  - /Users/afanasyev/.cache/af-5372/wt/eventsourcing/src/test/java/org/axonframework/eventsourcing/eventstore/AnnotationBasedTagResolverTest.java
  - /Users/afanasyev/.cache/af-5372/review/REVIEW-BRIEF.md
  - /Users/afanasyev/.cache/af-5372/review/pr-body.md
autonomous: true
requirements: [UPS-01, UPS-03]

estimate:
  tokens: 200000
  raw_tokens: 200000
  tasks: 3
  confidence: low

must_haves:
  truths:
    - "A new local branch enhancement/5372/resolve-record-component-once of the AxonFramework clone, checked out in the new worktree /Users/afanasyev/.cache/af-5372/wt, holds exactly two [#5372] commits on the freshly fetched upstream main: the first changes only ReflectionUtils and ReflectionUtilsTest, the second only AnnotationBasedTagResolver and AnnotationBasedTagResolverTest; each commit passes its own JDK 21 build; nothing is pushed, the fork has no such branch, and the clone's main working tree, its other branches and its other worktrees are unchanged"
    - "Red then green (orchestrator decision): with the new tests applied to the base and the main code unchanged, recordFieldIsKeptWhenItsAccessorDoesNotMatchTheFilter, shouldEvaluateTaggedRecordComponentOnce and shouldResolveTagOnlyFromAccessorWhenComponentAndExplicitAccessorAreAnnotated fail and shouldResolveTagFromFieldWhenExplicitAccessorIsNotAnnotated passes; on the branch head all of them pass"
    - "collectMatchingMethodsAndFields applies its filter before it drops a record field, so a field is dropped only when a matching accessor is in the result (research Option A, orchestrator decision); collectMethodsAndFields returns the same members as before; @EventTag and @EventTags keep their targets"
    - "AnnotationBasedTagResolver finds its tagged members through ReflectionUtils.collectMatchingMethodsAndFields: a plain tagged record component is read once, a component whose explicit accessor has no @EventTag still yields the field value as its tag, and a component whose explicit accessor also carries @EventTag yields only the accessor's tags; assertValidTagMethod still runs for every tagged method"
    - "On the final head, synced to the last fetched upstream main: common, eventsourcing, modelling and test pass verify on Temurin 21, the two changed test classes pass on Temurin 25, javadoc builds without a warning for the changed classes, every changed executable line is covered by the changed test classes, the IntelliJ formatter with axon_code_style.xml reformats no added line, Qodana JVM Community with the committed IDE profile (scope proven by a planted probe) reports 0 problems in diff mode, and the last local CodeRabbit run (CLI 0.9.7 before every run) on that head leaves no finding unresolved; every local finding is fixed in its introducing commit or put to the author, never declined by the executor"
    - "UP-0020 records the maintainer invitation of 2026-12-09, the GET-only search run right before drafting, a Local CodeRabbit review section with every run, the prepared fix (design, behaviour changes, Option B fallback, branch, commits, gates) and a verbatim pull request body draft that starts with Resolves #5372, names the behaviour changes (both-tagged record, hasEntityMembers) and ends with the ADR-0013 footer; everything already in the record stays unchanged apart from updated; checkUpstreamRecords, spotlessCheck, editorconfig-checker, typos and Vale pass"
    - "REVIEW-BRIEF.md and pr-body.md under /Users/afanasyev/.cache/af-5372/review let the orchestrator dispatch the independent fresh-agent review of the diff and the body without any of our reasoning, results or records"
  artifacts:
    - path: /Users/afanasyev/.cache/af-5372/wt/common/src/main/java/org/axonframework/common/ReflectionUtils.java
      provides: "Filter-aware record field deduplication in collectMatchingMethodsAndFields"
      contains: "collectMatchingMethodsAndFields"
    - path: /Users/afanasyev/.cache/af-5372/wt/eventsourcing/src/main/java/org/axonframework/eventsourcing/eventstore/AnnotationBasedTagResolver.java
      provides: "Tagged member discovery through the shared helper"
      contains: "collectMatchingMethodsAndFields"
    - path: /Users/afanasyev/.cache/af-5372/wt/eventsourcing/src/test/java/org/axonframework/eventsourcing/eventstore/AnnotationBasedTagResolverTest.java
      provides: "The three record tests: evaluated once, explicit unannotated accessor, both annotated"
      contains: "shouldEvaluateTaggedRecordComponentOnce"
    - path: /Users/afanasyev/.cache/af-5372/wt/common/src/test/java/org/axonframework/common/ReflectionUtilsTest.java
      provides: "The helper test for a record field whose accessor does not match"
      contains: "recordFieldIsKeptWhenItsAccessorDoesNotMatchTheFilter"
    - path: docs/upstream/0020-record-component-tag-resolved-twice.md
      provides: "Record of the invitation, search, CodeRabbit runs, prepared fix and PR body draft"
      contains: "### Pull request draft for AxonIQ/AxonFramework#5372 ("
    - path: /Users/afanasyev/.cache/af-5372/review/REVIEW-BRIEF.md
      provides: "Self-contained brief for the orchestrator's fresh reviewers"
      contains: "https://github.com/AxonIQ/AxonFramework/issues/5372"
  key_links:
    - from: /Users/afanasyev/.cache/af-5372/wt/eventsourcing/src/main/java/org/axonframework/eventsourcing/eventstore/AnnotationBasedTagResolver.java
      to: /Users/afanasyev/.cache/af-5372/wt/common/src/main/java/org/axonframework/common/ReflectionUtils.java
      via: "taggedMembersOf calls ReflectionUtils.collectMatchingMethodsAndFields with a predicate built from the @EventTag keys of a member"
      pattern: "collectMatchingMethodsAndFields"
    - from: /Users/afanasyev/.cache/af-5372/wt/common/src/main/java/org/axonframework/common/ReflectionUtils.java
      to: /Users/afanasyev/.cache/af-5372/wt/modelling/src/main/java/org/axonframework/modelling/entity/annotation/AnnotatedEntityMetamodel.java
      via: "hasEntityMembers is the helper's other filtered caller; the modelling module runs in the JDK 21 verify"
      pattern: "hasEntityMembers"
    - from: docs/upstream/0020-record-component-tag-resolved-twice.md
      to: /Users/afanasyev/.cache/af-5372/evidence
      via: "the record cites the base and head SHAs, the commit SHAs and the gate results of the evidence logs"
      pattern: "### Fix pull request for AxonIQ/AxonFramework#5372 ("
---

<!-- planner-discipline-allow: a[a]nbrn -->
<!-- planner-discipline-allow: axon5-dcb -->
<!-- planner-discipline-allow: UP- -->
<!-- planner-discipline-allow: ADR- -->
<!-- planner-discipline-allow: docs/upstream -->
<!-- planner-discipline-allow: .planning -->
<!-- planner-discipline-allow: 261209 -->
<!-- planner-discipline-allow: /Users/ -->
<!-- planner-discipline-allow: .cache/ -->
<!-- planner-discipline-allow: T-sfx -->
<!-- planner-discipline-allow: Option -->
<!-- planner-discipline-allow: evidence/ -->
<!-- planner-discipline-allow: BUILD SUCCESS -->
<!-- planner-discipline-allow: BUILD FAILURE -->
<!-- planner-discipline-allow: problem detected -->
<!-- planner-discipline-allow: ADDED_LINES_REFORMATTED -->
<!-- planner-discipline-allow: UNCOVERED -->
<!-- planner-discipline-allow: exit 0 -->
<!-- planner-discipline-allow: @ -->
<!-- planner-discipline-allow: read-only -->
<!-- plan-criteria-allow: R4 - every git output in the verify commands is captured into a variable and checked before any pipe; the flagged pipes belong to later diff and printf stages -->

<objective>
Prepare, and do not publish, the upstream fix pull request for AxonIQ/AxonFramework#5372 (UP-0020): the maintainer
asked on 2026-12-09 to see a pull request that uses `ReflectionUtils#collectMatchingMethodsAndFields` and keeps the
case of the author's comment of 2026-12-07 (explicit accessor without `@EventTag`, the tag sits only on the field)
tagged. ADR-0013 (amendment of 2026-12-08, "Answer to an approach suggestion") makes the prepared pull request the
answer, so no comment is drafted.

Purpose: a small, parity-focused fix that removes the double evaluation of a tagged record component, keeps the
promised case, names its behaviour changes (ADR-0013 "Scope of a fix") and passes every upstream gate before the
author sees it (UPS-03), with the case traceable in the record (UPS-01).

Output: two local commits in a new worktree of the clone (never pushed), an evidence directory with every gate log,
the review brief and a copy of the body under `/Users/afanasyev/.cache/af-5372/review`, and an updated UP-0020 record
with the search, the CodeRabbit runs, the prepared fix and the body draft.

Orchestrator decisions honoured (do not revisit): research Option A (filter-aware dedup in the helper plus the resolver
switching to it; Option B stays the documented fallback); branch `enhancement/5372/resolve-record-component-once`
from upstream `main`, commit subjects `[#5372] ...` with the trailer `Co-Authored-By: Claude Opus 5.5
<noreply@anthropic.com>`; red then green, tracer tests first.

Split of ADR-0013 steps: steps 1 to 4 and the local CodeRabbit loop run here. The independent fresh-agent review of
the diff and the body (steps 5 and 6) needs a fresh agent per round, which only the orchestrator can dispatch (an
executor has no agent tool), so Task 3 prepares the brief the orchestrator hands those agents. Step 7 (push, pull
request) waits for the author's approval and is out of scope. The executor stops after drafting and reports.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/STATE.md
@.claude/CLAUDE.md
@.planning/quick/261209-sfx-prepare-the-upstream-fix-pull-request-fo/261209-sfx-RESEARCH.md
@docs/upstream/0020-record-component-tag-resolved-twice.md
@docs/adr/0013-upstream-records-and-workaround-markers.md
@docs/templates/upstream-record.md

Read only the parts named:
- `docs/upstream/0001-decision-capture-extension-point.md` lines 97-160 (a Prior reports search and a Local CodeRabbit
  review section written the way this record needs them) and 251-330 (a pull request body draft section: notes,
  four-backtick markdown block, footer).
- `docs/tooling.md` section "Upstream pull request review" (CodeRabbit version check, restore, review command).
- Memory notes (absolute, outside the repository) under
  `/Users/afanasyev/.claude/projects/-Users-afanasyev-Development-axon5-dcb-courses/memory/`:
  `local-coderabbit-findings-predict-public.md`, `qodana-recommended-skips-tests.md`,
  `upstream-pr-human-reviewable-size.md`, `size-budget-is-a-proxy.md`, `upstream-post-checklist.md`,
  `decide-implementation-details-myself.md`, `token-budget-awareness.md`.
- In the new worktree: the upstream `CLAUDE.md` (test and Javadoc conventions) and
  `.claude/rules/javadoc-no-spec-references.md`.

Fixed names used by every task:
- Clone `C` = `/Users/afanasyev/Development/AxonFramework`, remotes `origin` (the author's fork) and `upstream`
  (AxonIQ). Its main working tree is on `enhancement/5328/tag-resolver-property-access-strategy` and it has ten other
  worktrees (af-5326, af-5328, af-5350, af-qodana): never edit, check out, build in or delete any of them.
- Own directories under `R` = `/Users/afanasyev/.cache/af-5372`: `W` = `R/wt` (the branch), `Q` = `R/qodana-wt`
  (detached, Qodana only), `E` = `R/evidence`, `R/idea` (formatter IDE config), `R/qodana/cache`,
  `R/qodana/results`, `R/scripts` (helper scripts), `R/review` (brief and body copy for the reviewers).
- Branch `BR` = `enhancement/5372/resolve-record-component-once`. Planning-time facts: `upstream/main` was
  `0640e63a643778973e00108e7d91ba65c35de070`; the refs checksum (all `refs/heads` except `BR`, computed as in the
  verify) was `421e1757166f55a19d058a55745c00ef0f274180`; the worktree checksum (worktree and HEAD lines, `/af-5372/`
  excluded) was `ceefdd08486acd22932a4a6b19a98934c0423c39`; `AnnotationBasedTagResolverTest` ran 29 tests and
  `ReflectionUtilsTest` 60 on that base.
- Paths inside `W`: `RU` = `common/src/main/java/org/axonframework/common/ReflectionUtils.java`, `RT` =
  `common/src/test/java/org/axonframework/common/ReflectionUtilsTest.java`, `AR` =
  `eventsourcing/src/main/java/org/axonframework/eventsourcing/eventstore/AnnotationBasedTagResolver.java`, `AT` =
  `eventsourcing/src/test/java/org/axonframework/eventsourcing/eventstore/AnnotationBasedTagResolverTest.java`.
- JDKs: `J21` = `/Library/Java/JavaVirtualMachines/temurin-21.jdk/Contents/Home`, `J25` =
  `/Library/Java/JavaVirtualMachines/temurin-25.jdk/Contents/Home`, passed as `JAVA_HOME=` to `./mvnw -B -V`.
- Maven rules: one build at a time (never two at once, also not across worktrees), never the `install` goal, always
  `-pl ... -am` so Axon modules come from the reactor; add `-o` and rerun without it only when a dependency is missing
  locally. A build that can outlast the shell tool's timeout runs with `run_in_background`, and its completion report is
  the wait (verify-touched-modules section 4); never poll with a sleep loop.
- Evidence logs: first line `HEAD=<sha of the commit the run saw>`, second `UPSTREAM=<sha of upstream/main>`, then the
  command, the output, and as last line `exit <status>` unless the step says otherwise. Read logs with `grep` and
  `tail`, never whole.
- Commit style (upstream): subject `[#5372] <imperative summary>` of at most 72 columns, blank line, body wrapped at 72
  columns that says why, last line `Co-Authored-By: Claude Opus 5.5 <noreply@anthropic.com>`. The branch is local and
  unpublished, so a fix is folded into the commit that introduced the code (`git commit --fixup=<sha>` then
  `git rebase --autosquash <base>`, which needs no interactive flag on git 2.54), never as an extra commit.
- Per-commit build: for each commit, `E/commit-<full sha>.log` holds the header lines (`HEAD=<that sha>`,
  `UPSTREAM=`), the command and the output of
  `JAVA_HOME=J21 ./mvnw -B -V -o -pl common,eventsourcing -am verify -Dtest='ReflectionUtilsTest,AnnotationBasedTagResolverTest' -Dsurefire.failIfNoSpecifiedTests=false`
  run on exactly that commit's tree, ending with `exit <status>`. A script `R/scripts/commit-build.sh` writes that log
  for the commit checked out in `W` and exits with the build's status, so
  `git -C W rebase --exec R/scripts/commit-build.sh <base>` produces one log per commit after any fold or sync and
  stops at a commit whose build fails. A commit counts only with its own log that ends in `exit 0`; a log of a
  replaced commit is stale and ignored.
- Size guidance (a proxy, not a gate): about 10 changed main lines in `common`, a net reduction in the resolver, 4 new
  tests, a body of about 250-350 words. Clarity decides; never cut a meaningful test for a number, and ask before
  adding behaviour the brief does not name.

Design (research Option A, verified at planning against upstream main):
- `collectMatchingMethodsAndFields(Class<?>, Predicate<Member>)` builds the method list from `methodsOf(type)` and
  then drops record fields against that whole list before it applies `filter`. The fix filters the methods first,
  filters the fields, and drops a record field only against the filtered methods; the order of the result (fields,
  then methods) and the `type.isRecord()` guard stay. With the accept-all filter of `collectMethodsAndFields` every
  method matches, so its result does not change. Update the Javadoc of `deduplicateRecordFields`,
  `collectMatchingMethodsAndFields` and `collectMethodsAndFields`: a record field is left out only when its accessor
  also matches the filter, so a component is returned once and a component whose accessor does not match keeps its
  field. Leave the existing `@param` and `@return` lines as they are.
- `AnnotationBasedTagResolver.taggedMembersOf` replaces its two loops over the payload type's fields and methods with
  one call of `ReflectionUtils.collectMatchingMethodsAndFields(payloadType, <member has at least one @EventTag key>)`,
  mapping each member to a `TaggedMember` named through `getMemberIdentifierName` (field name for a field, `get`
  stripped for a getter) and calling `assertValidTagMethod` for each `Method`, at cache-compute time as today. Turn
  `taggedMemberOf` into a key lookup over a `Member` (cast to `AnnotatedElement`; `Field` and `Method` are both) that
  keeps the exact `AnnotationUtils.findAllAnnotationAttributes` semantics (repeated, container and meta-annotated
  `@EventTag`), used by the predicate and by the mapping. Do not use `AnnotationUtils.isAnnotatedWith`, which misses
  meta-annotations. Remove imports that become unused. Add one paragraph to the class Javadoc: a tagged record
  component is resolved once, from its accessor when the accessor carries the tag, otherwise from its field.
- Do not touch `@EventTag`, `@EventTags`, `AnnotatedEntityMetamodel`, the reference guide or the Kotlin extension. If
  the fix turns out to need any file beyond `RU`, `RT`, `AR` and `AT`, stop and report (stop condition).
- Outcome after the fix (from the issue's reproducer): `CourseCreated` same tag, one member; `ExplicitAccessor` (and the
  upper-casing accessor of the author's comment) `c-1` from the field, as on main; `AccessorOnly` same; `UpperCased`
  (component and explicit accessor both tagged) `{C-1}` instead of `{c-1, C-1}`, the one changed tag set; a record whose
  component and explicit accessor carry different keys keeps only the accessor's keys; the helper's other filtered
  caller, `AnnotatedEntityMetamodel.hasEntityMembers`, now also counts an `@EntityMember` record component whose
  explicit accessor is not annotated (`initializeChildren` uses `collectMethodsAndFields`, so it does not change).

New tests (names fixed, the verify greps them):
- `ReflectionUtilsTest.CollectAnnotatedMethodsAndFieldsTest.recordFieldIsKeptWhenItsAccessorDoesNotMatchTheFilter`:
  a record whose field matches the filter and whose accessor does not (for example the existing `Bar` with the filter
  `Field.class::isInstance`) yields exactly that field. Red on main (empty). AssertJ and the naming of that nested
  class, as its three existing tests.
- In `AnnotationBasedTagResolverTest.RecordTests`, with record fixtures declared there, `// given`, `// when`,
  `// then`, the file's `anEventMessage` helper and the file's `assertEquals(Set.of(...), result)` style (parity with
  the file; AssertJ is used where the file already uses it, which it does not):
  - `shouldEvaluateTaggedRecordComponentOnce`: a plain record `(@EventTag <V> courseId)` whose component value counts
    its `toString()` calls; one `resolve` yields exactly `courseId=c-1` and one call. Red on main (two calls).
  - `shouldResolveTagFromFieldWhenExplicitAccessorIsNotAnnotated`: `(@EventTag String courseId)` with an explicit
    accessor without `@EventTag` that upper-cases; tags are exactly `courseId=c-1`. Green on main; it guards the
    promised case against a naive use of the helper.
  - `shouldResolveTagOnlyFromAccessorWhenComponentAndExplicitAccessorAreAnnotated`: `(@EventTag String courseId)` with
    an `@EventTag` explicit accessor that upper-cases; tags are exactly `courseId=C-1`. Red on main (`c-1` and `C-1`).
  Fixture accessors do not call each other. No test for mixed keys or Kotlin `@JvmRecord` (research: out of scope).
</context>

<tasks>

<task type="tracer">
  <name>Task 1: Branch on fresh upstream main, tests red on the base, then the helper and resolver fix green (ADR-0013 steps 1-2)</name>
  <files>/Users/afanasyev/.cache/af-5372/wt/common/src/main/java/org/axonframework/common/ReflectionUtils.java, /Users/afanasyev/.cache/af-5372/wt/common/src/test/java/org/axonframework/common/ReflectionUtilsTest.java, /Users/afanasyev/.cache/af-5372/wt/eventsourcing/src/main/java/org/axonframework/eventsourcing/eventstore/AnnotationBasedTagResolver.java, /Users/afanasyev/.cache/af-5372/wt/eventsourcing/src/test/java/org/axonframework/eventsourcing/eventstore/AnnotationBasedTagResolverTest.java, /Users/afanasyev/.cache/af-5372/evidence/</files>
  <precondition>`/Users/afanasyev/.cache/af-5372` does not exist; `refs/heads/enhancement/5372/resolve-record-component-once` does not exist in the clone and `git -C /Users/afanasyev/Development/AxonFramework ls-remote origin refs/heads/enhancement/5372/resolve-record-component-once` prints nothing; the clone's main working tree is clean; both JDK homes exist.</precondition>
  <read_first>
    - `C`: `git show upstream/main:<RU>` lines 570-620 (`deduplicateRecordFields`, `collectMethodsAndFields`, `collectMatchingMethodsAndFields`)
    - `C`: `git show upstream/main:<AR>` (whole, about 260 lines; `taggedMembersOf`, `taggedMemberOf`, `getMemberIdentifierName`, `assertValidTagMethod`)
    - `C`: `git show upstream/main:<AT>` lines 1-110 (imports, `RecordTests`) and the `anEventMessage` helper at the end
    - `C`: `git show upstream/main:<RT>` lines 415-475 (`CollectAnnotatedMethodsAndFieldsTest`)
    - `C`: `git show upstream/main:modelling/src/main/java/org/axonframework/modelling/entity/annotation/AnnotatedEntityMetamodel.java` lines 310-350 and 600-610 (the two helper callers, for the behaviour statement)
  </read_first>
  <action>
A. Guard and pre-code search (ADR-0013 steps 1 and 2). Confirm the precondition. Create `E` and write
`E/guard-baseline.txt` with the lines `REFS=<refs checksum>`, `WORKTREES=<worktree checksum>` (both computed exactly as
in the verify, before anything else changes), `PLANNING_REFS=421e1757166f55a19d058a55745c00ef0f274180` and
`PLANNING_WORKTREES=ceefdd08486acd22932a4a6b19a98934c0423c39`. A difference from the planning values is not a stop
(another session may have worked in the clone); name it in the SUMMARY. Run `git -C C fetch upstream` (only that
remote; never fetch into or push to `origin`) and append `BASE=<sha of upstream/main>`. Then, GET and read-only GraphQL
only, into `E/search-precode.log`: `gh issue view 5372 -R AxonIQ/AxonFramework --json state,assignees,milestone,comments`
(still open and assigned to the author, and no comment newer than the maintainer's of 2026-12-09T11:47:11Z that changes
the request); `gh pr list -R AxonIQ/AxonFramework --state open --search 5372`; and the open pull requests whose files
include `ReflectionUtils.java` or `AnnotationBasedTagResolver.java` (known at planning: #5332, sealed-type hunks of
`ReflectionUtils` only). A new maintainer comment that changes the request, or an open or draft pull request that fixes
#5372 or changes `collectMatchingMethodsAndFields` or `taggedMembersOf`, stops the plan with a checkpoint before any
code.

B. Worktree. `git -C C worktree add --no-track -b BR /Users/afanasyev/.cache/af-5372/wt upstream/main` (no upstream
tracking config on the new branch).

C. Red (orchestrator decision: tracer tests first). In `W`, add the four tests of the context to `RT` and `AT` only,
leaving the main code untouched. Run
`JAVA_HOME=J21 ./mvnw -B -V -o -pl common,eventsourcing -am test -Dtest='ReflectionUtilsTest,AnnotationBasedTagResolverTest' -Dsurefire.failIfNoSpecifiedTests=false -Dmaven.test.failure.ignore=true`
into `E/red-base.log`, whose header is `HEAD=<BASE>`, `UPSTREAM=<BASE>`, then
`WORKTREE_CHANGES=<git status --porcelain paths, sorted, comma-joined>` (exactly `RT` and `AT`), then the command; the
failure-ignore flag lets both modules run. Expected: exactly the three red tests of the context fail (assertion
failures), the guard test passes. If any red test passes on the base, or another test fails, stop and report (stop
condition: the tracer is not red on main).

D. Green. Implement the design of the context in `RU` (with the Javadoc), commit `RU` and `RT` as commit 1
`[#5372] Keep a record field whose accessor does not match the filter`, with a body that says the helper dropped every
record field that had a same-named accessor, before the filter ran, so a field matched by the filter whose explicit
accessor is not matched disappeared (javac puts a component annotation only on the field when the accessor is declared
explicitly), and that the filter now runs first. Then implement the resolver part in `AR` (with the class Javadoc
paragraph), commit `AR` and `AT` as commit 2 `[#5372] Resolve a tagged record component once`, with a body that says
the resolver now collects its tagged members through the helper, so a tagged record component is one member read once,
the accessor's tags win when both carry `@EventTag`, and the field stays tagged when only it does. Both bodies wrapped
at 72 columns, trailer last. Produce one per-commit build log for each of the two commits (context, "Per-commit
build"). In the commit-2 log both test classes report zero failures.
  </action>
  <verify>
    <automated>C=/Users/afanasyev/Development/AxonFramework; R=/Users/afanasyev/.cache/af-5372; W=$R/wt; E=$R/evidence; G=$E/guard-baseline.txt; BR=enhancement/5372/resolve-record-component-once; TR='Co-Authored-By: Claude Opus 5.5 <noreply@anthropic.com>'; RU=common/src/main/java/org/axonframework/common/ReflectionUtils.java; RT=common/src/test/java/org/axonframework/common/ReflectionUtilsTest.java; AR=eventsourcing/src/main/java/org/axonframework/eventsourcing/eventstore/AnnotationBasedTagResolver.java; AT=eventsourcing/src/test/java/org/axonframework/eventsourcing/eventstore/AnnotationBasedTagResolverTest.java; k() { awk 'END {print NR}'; }; nc() { grep -v -E '^[[:space:]]*(//|\*|/\*)'; }; test -s "$G" && B=$(sed -n 's/^BASE=//p' "$G") && test -n "$B" && RH=$(git -C "$C" for-each-ref --format='%(objectname) %(refname)' refs/heads) && test "$(printf '%s\n' "$RH" | grep -v " refs/heads/${BR}\$" | shasum | cut -c1-40)" = "$(sed -n 's/^REFS=//p' "$G")" && WL=$(git -C "$C" worktree list --porcelain) && test "$(printf '%s\n' "$WL" | grep -E '^(worktree|HEAD)' | paste - - | grep -v '/af-5372/' | shasum | cut -c1-40)" = "$(sed -n 's/^WORKTREES=//p' "$G")" && ST=$(git -C "$C" status --porcelain) && test -z "$ST" && LR=$(git -C "$C" ls-remote origin "refs/heads/${BR}") && test -z "$LR" && TK=$(git -C "$W" config --get "branch.${BR}.remote" || true) && test -z "$TK" && test "$(git -C "$W" symbolic-ref --short HEAD)" = "$BR" && WS=$(git -C "$W" status --porcelain) && test -z "$WS" && U=$(git -C "$C" rev-parse upstream/main) && MBS=$(git -C "$W" merge-base HEAD upstream/main) && test "$MBS" = "$U" && NM=$(git -C "$W" rev-list --count --merges "${U}..HEAD") && test "$NM" -eq 0 && NC=$(git -C "$W" rev-list --count --no-merges "${U}..HEAD") && test "$NC" -eq 2 && H1=$(git -C "$W" rev-parse HEAD) && C1=$(git -C "$W" rev-parse HEAD~1) && F1=$(git -C "$W" diff --name-only "$U" "$C1") && test "$(printf '%s\n' "$F1" | sort | paste -sd, -)" = "${RU},${RT}" && F2=$(git -C "$W" diff --name-only "$C1" "$H1") && test "$(printf '%s\n' "$F2" | sort | paste -sd, -)" = "${AR},${AT}" && SJ=$(git -C "$W" log --format=%s "${U}..HEAD") && test "$(printf '%s\n' "$SJ" | grep -v '^\[#5372\] ' | k)" -eq 0 && MB=$(git -C "$W" log --format=%B "${U}..HEAD") && test "$(printf '%s\n' "$MB" | awk 'length > 72' | k)" -eq 0 && for c in "$C1" "$H1"; do CB=$(git -C "$W" log -1 --format=%B "$c") && test "$(printf '%s\n' "$CB" | grep -v '^$' | tail -1)" = "$TR" && f="$E/commit-${c}.log" && test "$(sed -n 1p "$f")" = "HEAD=$c" && test "$(tail -1 "$f")" = 'exit 0' && grep -q 'BUILD SUCCESS' "$f" && grep -q 'checkstyle' "$f" || exit 1; done && FH="$E/commit-${H1}.log" && grep -q -E 'Tests run: [0-9]+, Failures: 0, Errors: 0, Skipped: 0, .*-- in org\.axonframework\.eventsourcing\.eventstore\.AnnotationBasedTagResolverTest$' "$FH" && grep -q -E 'Tests run: [0-9]+, Failures: 0, Errors: 0, Skipped: 0, .*-- in org\.axonframework\.common\.ReflectionUtilsTest$' "$FH" && L=$E/red-base.log && test "$(sed -n 1p "$L")" = "HEAD=$B" && test "$(sed -n 3p "$L")" = "WORKTREE_CHANGES=${RT},${AT}" && test "$(tail -1 "$L")" = 'exit 0' && for n in recordFieldIsKeptWhenItsAccessorDoesNotMatchTheFilter shouldEvaluateTaggedRecordComponentOnce shouldResolveTagOnlyFromAccessorWhenComponentAndExplicitAccessorAreAnnotated; do grep -q -E "\.${n} -- Time elapsed: .*<<< FAILURE!" "$L" || exit 1; done && test "$(grep -E '\.shouldResolveTagFromFieldWhenExplicitAccessorIsNotAnnotated -- Time elapsed: .*<<< (FAILURE|ERROR)!' "$L" | k)" -eq 0 && grep -q -E 'Tests run: [0-9]+, Failures: 2, Errors: 0, Skipped: 0, .*-- in org\.axonframework\.eventsourcing\.eventstore\.AnnotationBasedTagResolverTest$' "$L" && grep -q -E 'Tests run: [0-9]+, Failures: 1, Errors: 0, Skipped: 0, .*-- in org\.axonframework\.common\.ReflectionUtilsTest$' "$L" && TA=$(grep -o -E 'Tests run: [0-9]+, Failures: [0-9]+, Errors: 0, Skipped: 0, .*-- in org\.axonframework\.eventsourcing\.eventstore\.AnnotationBasedTagResolverTest$' "$L" | cut -d, -f1) && TB=$(grep -o -E 'Tests run: [0-9]+, Failures: [0-9]+, Errors: 0, Skipped: 0, .*-- in org\.axonframework\.eventsourcing\.eventstore\.AnnotationBasedTagResolverTest$' "$FH" | cut -d, -f1) && test -n "$TA" && test "$TA" = "$TB" && AS=$(git -C "$W" show "${H1}:${AR}") && test "$(printf '%s\n' "$AS" | nc | grep -o -F 'ReflectionUtils.fieldsOf(payloadType)' | k)" -eq 0 && test "$(printf '%s\n' "$AS" | nc | grep -o -F 'ReflectionUtils.methodsOf(payloadType)' | k)" -eq 0 && test "$(printf '%s\n' "$AS" | nc | grep -o -F 'collectMatchingMethodsAndFields' | k)" -ge 1 && test "$(printf '%s\n' "$AS" | nc | grep -o -F 'assertValidTagMethod(' | k)" -ge 2 && RS=$(git -C "$W" show "${H1}:${RT}") && test "$(printf '%s\n' "$RS" | grep -o -F 'void recordFieldIsKeptWhenItsAccessorDoesNotMatchTheFilter()' | k)" -eq 1 && TS=$(git -C "$W" show "${H1}:${AT}") && for n in shouldEvaluateTaggedRecordComponentOnce shouldResolveTagFromFieldWhenExplicitAccessorIsNotAnnotated shouldResolveTagOnlyFromAccessorWhenComponentAndExplicitAccessorAreAnnotated; do test "$(printf '%s\n' "$TS" | grep -o -F "void ${n}()" | k)" -eq 1 || exit 1; done  # baselines at planning (upstream main 0640e63a64, R absent). Guard values are the ones the executor records first in guard-baseline.txt (planning: refs 421e1757, worktrees ceefdd08) [HEAD=present EXPECT==present GUARD MUTATION: another branch, worktree or the main tree changed by this run]; fork branch [HEAD=absent EXPECT==absent GUARD MUTATION: a push]; tracking config [HEAD=absent EXPECT==absent GUARD MUTATION: upstream tracking set]; merge-base equals the fetched upstream main [HEAD=absent EXPECT==present]; merges on the branch [HEAD=absent EXPECT==0 GUARD MUTATION: a merge instead of a rebase]; new commits [HEAD=absent EXPECT==2]; commit 1 holds exactly RU and RT [HEAD=absent EXPECT==present]; commit 2 holds exactly AR and AT [HEAD=absent EXPECT==present GUARD MUTATION: a fix outside the four planned files]; subjects without the [#5372] prefix [HEAD=absent EXPECT==0]; body lines over 72 columns [HEAD=absent EXPECT==0]; trailer and own passing build log per commit [HEAD=absent EXPECT==present]; zero failures of both classes in the head commit log [HEAD=absent EXPECT==present]; red log at the base with only RT and AT changed [HEAD=absent EXPECT==present]; the three red tests fail on the base [HEAD=absent EXPECT==present]; failure lines of the guard test on the base [HEAD=absent EXPECT==0]; resolver class failures on the base [HEAD=absent EXPECT==2]; ReflectionUtilsTest failures on the base [HEAD=absent EXPECT==1]; same resolver test count on base and head, 29 on main and 32 expected [HEAD=absent EXPECT==present]; fieldsOf(payloadType) in non-comment resolver lines [HEAD=1 EXPECT==0]; methodsOf(payloadType) in non-comment resolver lines [HEAD=1 EXPECT==0]; collectMatchingMethodsAndFields in the resolver [HEAD=0 EXPECT>=1]; assertValidTagMethod( in the resolver [HEAD=2 EXPECT>=2 GUARD MUTATION: method validation dropped]; each new test method, counted per name [HEAD=0 EXPECT==1]</automated>
  </verify>
  <done>The branch holds two [#5372] commits on the fetched upstream main, the helper commit and the resolver commit,
each with its own passing JDK 21 build; the red log shows the three red tests failing and the guard test passing on the
base with only the test files changed; nothing was pushed and the author's other work in the clone is untouched.</done>
</task>

<task type="auto">
  <name>Task 2: Every upstream gate on the final head, including coverage, Qodana with a planted probe and the local CodeRabbit loop (ADR-0013 steps 1, 3, 4 and the second amendment of 2026-12-06)</name>
  <files>/Users/afanasyev/.cache/af-5372/evidence/, /Users/afanasyev/.cache/af-5372/qodana-wt, /Users/afanasyev/.cache/af-5372/idea/, /Users/afanasyev/.cache/af-5372/qodana/, /Users/afanasyev/.cache/af-5372/scripts/</files>
  <precondition>Task 1 passed its verify; `docker info` succeeds (start colima with `colima start` if it does not); `MISE_ENV=upstream mise which coderabbit`, run in /Users/afanasyev/Development/axon5-dcb-courses, resolves to a logged-in CLI; `/Users/afanasyev/Applications/IntelliJ IDEA.app/Contents/bin/format.sh` exists.</precondition>
  <read_first>
    - `/Users/afanasyev/Development/axon5-dcb-courses/qodana.yaml` (the `linter:` image, read at run time)
    - `/Users/afanasyev/.cache/af-5326/idea/idea.properties` and the first three lines of `/Users/afanasyev/.cache/af-5326/evidence/qodana.log` (the earlier formatter config and Qodana invocation; adapt paths to `R`, never reuse those directories)
    - `docs/tooling.md` section "Upstream pull request review"
  </read_first>
  <action>
Every log of this task names the final head `H` of `W`. Any later commit change (fold or sync) makes the affected logs
stale: rerun them, and the verify enforces it through the `HEAD=` lines.

A. Sync (ADR-0013 step 1). `git -C C fetch upstream`. If `upstream/main` moved past the merge base of `W`, rebase `W`
onto it (local and unpublished, so a rebase is right; a conflict: `git rebase --abort` and stop with a checkpoint
naming the files), rerun the per-commit builds, and re-check that #5332 or any new upstream change did not touch the
two helper methods or `taggedMembersOf`.

B. Formatter (step 3). Write `R/idea/idea.properties` with `idea.config.path`, `idea.system.path`, `idea.log.path` and
`idea.plugins.path` under `R/idea`. Run `IDEA_PROPERTIES=R/idea/idea.properties "<format.sh>" -dry -s
W/axon_code_style.xml` on `RU`, `RT`, `AR` and `AT` of `W` into `E/format.log` (header, output, `exit <status>`). Only
the lines the branch adds are judged (new-side line numbers from `git -C W diff -U0 <U> HEAD`): for every file
reported as needing reformatting, run the formatter without `-dry` on that file in a throwaway copy of the head (a
detached worktree at `Q` serves, restored with `git -C Q checkout -- <file>` afterwards), take its `git diff -U0`,
count the added lines of the branch that fall inside a formatter hunk, and append the hunks. Append
`ADDED_LINES_REFORMATTED=<n>` as the last line. Above 0: fix those added lines in their introducing commit (fold) and
rerun; untouched legacy formatting is never reformatted.

C. Coverage of the changed lines. Run
`JAVA_HOME=J21 ./mvnw -B -V -o -Pcoverage -pl common,eventsourcing -am test -Dtest='ReflectionUtilsTest,AnnotationBasedTagResolverTest' -Dsurefire.failIfNoSpecifiedTests=false org.jacoco:jacoco-maven-plugin:0.8.16:report -Djacoco.dataFile=target/jacoco-ut.exec`
and confirm in the output that `common` and `eventsourcing` each loaded their own `target/jacoco-ut.exec` (if the
relative path does not resolve per module, run the report per module with its absolute path). A script
`R/scripts/changed-line-coverage.py` (run with `python3 -I`) reads the new-side line numbers of `RU` and `AR` from
`git -C W diff -U0 <U> HEAD`, looks each up in the `sourcefile` of `common/target/site/jacoco/jacoco.xml` and
`eventsourcing/target/site/jacoco/jacoco.xml`, skips lines without a `line` element (not executable), and prints
`COVERED_CHANGED_LINES=<n>`, one `UNCOVERED <file>:<line> mi=<..> mb=<..>` line per executable changed line with a
missed instruction or branch, and `UNCOVERED_CHANGED_LINES=<m>`. `E/coverage.log` holds the header, the Maven output,
the script output and `exit <status of both>`. An uncovered changed line gets a test in the introducing commit (fold).

D. Qodana (step 4, memory qodana-recommended-skips-tests). Copy, never move,
`/Users/afanasyev/.cache/af-5326/qodana/cache/.m2` into `R/qodana/cache/.m2` if absent. Create `Q` with
`git -C C worktree add --detach R/qodana-wt <H>` if B did not. Probe first: in `Q` add an unused private method named
`qodanaPlantedProbe` to `AT`, commit it on the detached head (a dangling commit, never on a branch), run the scan into
`E/qodana-probe.log` (header `HEAD=<probe commit>`), confirm the log reports the probe, then
`git -C Q checkout --detach <H>`. The scan: `docker run --rm --user 501:20` with `Q` at `/data/project`, `C/.git`
mounted at its own absolute path, `R/qodana/cache` at `/data/cache`, `R/qodana/results` at `/data/results` (emptied
before each run), the image of the `linter:` line of our `qodana.yaml`, and
`scan --profile-path /data/project/.idea/inspectionProfiles/Project_Default.xml --diff-start=<merge base> --print-problems --property=idea.headless.enable.statistics=false`.
The real run on `H` goes to `E/qodana.log` and must report `Analysis results: 0 problem detected`. Fix every finding at
its cause in its introducing commit (fold) and rerun; a finding that only a suppression, a baseline or a change outside
`RU`, `RT`, `AR` and `AT` could remove stops the task with a checkpoint that lists it (stop condition; the author
decides, as for earlier reflection-only fixtures).

E. Local CodeRabbit loop (ADR-0013 second amendment of 2026-12-06 and the version rule of 2026-12-08; memory
local-coderabbit-findings-predict-public). In /Users/afanasyev/Development/axon5-dcb-courses resolve
`CODERABBIT=$(MISE_ENV=upstream mise which coderabbit)`. Before every run, `"$CODERABBIT" --version` must print
`0.9.7` (the pin of `mise.upstream.toml`); otherwise run `MISE_ENV=upstream mise install --force http:coderabbit` there
and check again; never run its update command and never pass an API key or a config option. In `W`, after
`git fetch upstream` and with the branch synced: `"$CODERABBIT" review --committed --base-commit <full merge base>
--plain` (add `--fresh` on run 1) into `E/coderabbit-run-<n>.txt`. Right after each run print the version again and
restore the pin the same way if it changed. Append `run=<n> head=<sha> version=<printed before> after=<printed after>
unresolved=<k>` to `E/coderabbit-runs.log`. Triage every finding into `E/coderabbit-triage.txt` (run, file, severity,
finding, disposition, commit, and the OSS or Free mode from the run's mode line). A finding fixable inside `RU`, `RT`,
`AR` or `AT` without changing the planned behaviour is fixed in its introducing commit (fold; a test that fails
without the fix for a defect). Every other finding, including one the executor believes wrong, is never declined by
the executor: stop the loop and return a checkpoint that lists it with its trade-off for the author (stop condition).
`k` counts findings neither fixed nor handed over. Rerun after fixes until a run on the current head leaves `k` at 0.
At the Free limit ("Review limit reached") wait in the background until the reset, never in a foreground loop. If two
runs in a row each bring new findings, stop and return a checkpoint with the list before a third (memory
token-budget-awareness).

F. Final builds on `H` (after the last fold; a later fold reruns B to F as needed): `E/verify-jdk21.log` with
`JAVA_HOME=J21 ./mvnw -B -V -o -pl common,eventsourcing,modelling,test -am verify` (tests and checkstyle; modelling
holds the helper's other caller, test holds `ChildEntityEventTaggingTest`); `E/test-jdk25.log` with
`JAVA_HOME=J25 ./mvnw -B -V -o -pl common,eventsourcing -am test -Dtest='ReflectionUtilsTest,AnnotationBasedTagResolverTest' -Dsurefire.failIfNoSpecifiedTests=false`;
`E/javadoc-jdk21.log` with `JAVA_HOME=J21 ./mvnw -B -V -o -pl common,eventsourcing -am -Pjavadoc package -DskipTests`.
Read the test totals (run, failures, errors, skipped) of the two test classes and of the whole verify for Task 3.
Finally confirm with `git -C C ls-remote origin refs/heads/BR` that the fork has no such branch.
  </action>
  <verify>
    <automated>C=/Users/afanasyev/Development/AxonFramework; R=/Users/afanasyev/.cache/af-5372; W=$R/wt; Q=$R/qodana-wt; E=$R/evidence; G=$E/guard-baseline.txt; BR=enhancement/5372/resolve-record-component-once; k() { awk 'END {print NR}'; }; RH=$(git -C "$C" for-each-ref --format='%(objectname) %(refname)' refs/heads) && test "$(printf '%s\n' "$RH" | grep -v " refs/heads/${BR}\$" | shasum | cut -c1-40)" = "$(sed -n 's/^REFS=//p' "$G")" && WL=$(git -C "$C" worktree list --porcelain) && test "$(printf '%s\n' "$WL" | grep -E '^(worktree|HEAD)' | paste - - | grep -v '/af-5372/' | shasum | cut -c1-40)" = "$(sed -n 's/^WORKTREES=//p' "$G")" && ST=$(git -C "$C" status --porcelain) && test -z "$ST" && LR=$(git -C "$C" ls-remote origin "refs/heads/${BR}") && test -z "$LR" && WS=$(git -C "$W" status --porcelain) && test -z "$WS" && U=$(git -C "$C" rev-parse upstream/main) && H=$(git -C "$W" rev-parse HEAD) && MBS=$(git -C "$W" merge-base HEAD upstream/main) && test "$MBS" = "$U" && NC=$(git -C "$W" rev-list --count --no-merges "${U}..HEAD") && test "$NC" -eq 2 && C1=$(git -C "$W" rev-parse HEAD~1) && for c in "$C1" "$H"; do f="$E/commit-${c}.log" && test "$(sed -n 1p "$f")" = "HEAD=$c" && test "$(tail -1 "$f")" = 'exit 0' && grep -q 'BUILD SUCCESS' "$f" || exit 1; done && hd() { test "$(sed -n 1p "$E/$1")" = "HEAD=$H" && test "$(sed -n 2p "$E/$1")" = "UPSTREAM=$U"; } && hd verify-jdk21.log && test "$(tail -1 "$E/verify-jdk21.log")" = 'exit 0' && grep -q 'BUILD SUCCESS' "$E/verify-jdk21.log" && test "$(grep 'BUILD FAILURE' "$E/verify-jdk21.log" | k)" -eq 0 && grep -q 'Java version: 21' "$E/verify-jdk21.log" && grep -q -F -- '-pl common,eventsourcing,modelling,test -am verify' "$E/verify-jdk21.log" && for t in ReflectionUtilsTest AnnotationBasedTagResolverTest PolymorphicAnnotatedEntityMetamodelTest ChildEntityEventTaggingTest; do grep -q -E "Tests run: [0-9]+, Failures: 0, Errors: 0, .*-- in org\.axonframework\..*\.${t}\$" "$E/verify-jdk21.log" || exit 1; done && hd test-jdk25.log && test "$(tail -1 "$E/test-jdk25.log")" = 'exit 0' && grep -q 'BUILD SUCCESS' "$E/test-jdk25.log" && grep -q 'Java version: 25' "$E/test-jdk25.log" && grep -q -E 'Tests run: [0-9]+, Failures: 0, Errors: 0, Skipped: 0, .*-- in org\.axonframework\.common\.ReflectionUtilsTest$' "$E/test-jdk25.log" && grep -q -E 'Tests run: [0-9]+, Failures: 0, Errors: 0, Skipped: 0, .*-- in org\.axonframework\.eventsourcing\.eventstore\.AnnotationBasedTagResolverTest$' "$E/test-jdk25.log" && hd javadoc-jdk21.log && test "$(tail -1 "$E/javadoc-jdk21.log")" = 'exit 0' && grep -q 'BUILD SUCCESS' "$E/javadoc-jdk21.log" && test "$(grep -i 'warning' "$E/javadoc-jdk21.log" | grep -E 'ReflectionUtils|AnnotationBasedTagResolver' | k)" -eq 0 && hd coverage.log && test "$(tail -1 "$E/coverage.log")" = 'exit 0' && grep -q -x 'UNCOVERED_CHANGED_LINES=0' "$E/coverage.log" && CV=$(sed -n 's/^COVERED_CHANGED_LINES=//p' "$E/coverage.log") && test "$CV" -ge 1 && hd format.log && test "$(tail -1 "$E/format.log")" = 'ADDED_LINES_REFORMATTED=0' && for f in ReflectionUtils.java ReflectionUtilsTest.java AnnotationBasedTagResolver.java AnnotationBasedTagResolverTest.java; do grep -q "/${f}[.][.][.]" "$E/format.log" || exit 1; done && test "$(sed -n 2p "$E/qodana-probe.log")" = "UPSTREAM=$U" && grep -q 'qodanaPlantedProbe' "$E/qodana-probe.log" && PS=$(sed -n 1p "$E/qodana-probe.log" | cut -d= -f2) && test -n "$PS" && test "$PS" != "$H" && PB=$(git -C "$C" for-each-ref --contains "$PS" refs/heads) && test -z "$PB" && QH=$(git -C "$Q" rev-parse HEAD) && test "$QH" = "$H" && QS=$(git -C "$Q" status --porcelain) && test -z "$QS" && hd qodana.log && test "$(tail -1 "$E/qodana.log")" = 'exit 0' && grep -q "Inspecting with the 'Project Default' profile" "$E/qodana.log" && grep -q 'Analysis results: 0 problem detected' "$E/qodana.log" && test "$(grep -v ' version=0\.9\.7 ' "$E/coderabbit-runs.log" | k)" -eq 0 && tail -1 "$E/coderabbit-runs.log" | grep -q -E "^run=[0-9]+ head=${H} version=0\.9\.7 after=[0-9.]+ unresolved=0\$" && test -s "$E/coderabbit-triage.txt" && CRB=$(cd /Users/afanasyev/Development/axon5-dcb-courses && MISE_ENV=upstream mise which coderabbit) && CRV=$("$CRB" --version) && test "$CRV" = '0.9.7'  # baselines at planning (R absent, upstream main 0640e63a64). Guards as in Task 1 [HEAD=present EXPECT==present GUARD MUTATION: another branch, worktree, the main tree or a push]; commit count [HEAD=absent EXPECT==2 GUARD MUTATION: an extra fix commit instead of a fold]; passing per-commit log for every final commit [HEAD=absent EXPECT==present]; JDK 21 verify log on H with exit 0, Java 21, the PL command and zero-failure lines for the four named classes [HEAD=absent EXPECT==present]; BUILD FAILURE lines in it [HEAD=absent EXPECT==0]; JDK 25 test log on H [HEAD=absent EXPECT==present]; javadoc log on H [HEAD=absent EXPECT==present]; javadoc warnings naming the changed classes [HEAD=absent EXPECT==0]; uncovered changed lines [HEAD=absent EXPECT==0]; covered changed lines [HEAD=absent EXPECT>=1]; added lines reformatted [HEAD=absent EXPECT==0]; four files named in the formatter log [HEAD=absent EXPECT==present]; probe reported, on a dangling commit [HEAD=absent EXPECT==present]; Q back at H and clean [HEAD=absent EXPECT==present]; Qodana on H with the Project Default profile and 0 problems [HEAD=absent EXPECT==present]; CodeRabbit runs not started on 0.9.7 [HEAD=absent EXPECT==0]; last run on H with 0 unresolved [HEAD=absent EXPECT==present]; installed CLI prints 0.9.7 [HEAD=present EXPECT==present GUARD MUTATION: the CLI replaced itself and was not restored]</automated>
  </verify>
  <done>On the final head, synced to the fetched upstream main, the JDK 21 verify of common, eventsourcing, modelling
and test, the JDK 25 run of the changed test classes and the javadoc build pass; every changed executable line is
covered; no added line needs reformatting; Qodana with the committed IDE profile, its scope proven by a dangling
probe, reports 0 problems; the last local CodeRabbit run on that head leaves nothing unresolved and every finding was
fixed in its commit or handed to the author; the CLI is back on 0.9.7; nothing was pushed.</done>
</task>

<task type="auto">
  <name>Task 3: Search right before drafting, record the prepared fix and the body draft in UP-0020, and brief the orchestrator's fresh reviewers</name>
  <files>docs/upstream/0020-record-component-tag-resolved-twice.md, /Users/afanasyev/.cache/af-5372/review/REVIEW-BRIEF.md, /Users/afanasyev/.cache/af-5372/review/pr-body.md</files>
  <precondition>Task 2 passed its verify, so the evidence directory holds the final head's logs; `gh auth status` succeeds.</precondition>
  <read_first>
    - `docs/upstream/0020-record-component-tag-resolved-twice.md` (whole, 443 lines)
    - `docs/upstream/0001-decision-capture-extension-point.md` lines 97-160 and 251-330
    - `docs/templates/upstream-record.md` lines 95-115
    - `/Users/afanasyev/.cache/af-5372/evidence/coderabbit-runs.log`, `coderabbit-triage.txt`, and the test totals of `verify-jdk21.log` and `test-jdk25.log` (grep, not whole)
  </read_first>
  <action>
A. Search right before the text (ADR-0013 amendments of 2026-12-06 and 2026-12-08), GET and read-only GraphQL only, on
the execution day, keeping every command line and hit count in `E/search.log`: `gh search issues` and `gh search prs`
with `--repo AxonIQ/AxonFramework` in all states for each of `collectMatchingMethodsAndFields`,
`deduplicateRecordFields`, `AnnotationBasedTagResolver`, `"record component"`, `"EventTag record"` and `5372`;
`gh pr list -R AxonIQ/AxonFramework --state open --limit 200 --json number,title,isDraft,files` filtered for
`ReflectionUtils.java`, `ReflectionUtilsTest.java`, `AnnotationBasedTagResolver`, `EventTag.java` and
`AnnotatedEntityMetamodel.java`; `gh issue view 5372 -R AxonIQ/AxonFramework --json comments,assignees,milestone`;
`gh api repos/AxonIQ/AxonFramework --jq .has_discussions`; and the Axoniq forum through
`curl -s 'https://discuss.axoniq.io/search.json?q=<term>'` for `collectMatchingMethodsAndFields` and `EventTag record`.
No write of any kind. Name every hit that relates to records, the helper or the resolver with how it differs (known:
#4777 and #3975 merged; #5332 open, sealed-type hunks of `ReflectionUtils`; #4948 open, `AnnotatedEntityMetamodel`,
untouched by this fix; #5387 open, the Kotlin resolver, no overlap). A competing pull request or a new maintainer
comment that changes the request stops the task with a checkpoint.

B. Body. Write `R/review/pr-body.md`: the exact publishable body, one line per paragraph and per list item (GitHub
renders every newline), plain ASCII, every statement checked against the final head and the logs. Order:
`Resolves #5372`; a paragraph saying that, as suggested in the issue, the resolver now collects its tagged members
through `ReflectionUtils.collectMatchingMethodsAndFields`, so the field and the accessor of a tagged record component
are one member and `resolve` reads it once, and that a plain record resolves the same tags as before; a paragraph on
the helper change (the filter now runs before a record field is dropped, so a field is dropped only when its accessor
also matches; why: an explicit accessor without `@EventTag` gets no annotation from javac, so the component lost its
tag; `collectMethodsAndFields` returns the same members as before); a short list of the behaviour changes (a record
whose component and explicit accessor both carry `@EventTag` now yields only the accessor's tags, with the issue's
upper-casing example, also when the keys differ; `AnnotatedEntityMetamodel.hasEntityMembers`, the helper's other
filtered caller, now also counts an `@EntityMember` record component whose explicit accessor is not annotated); one
sentence offering the alternative that leaves `ReflectionUtils` unchanged (the resolver adds back a tagged record field
whose accessor is not tagged) if the maintainers prefer it; a verification line naming the new tests and
`./mvnw -pl common,eventsourcing,modelling,test -am verify` on JDK 21 plus the changed test classes on JDK 25; and as
the last line, its own paragraph, `_Prepared with an AI coding agent; I reviewed and approved the text before posting._`.
Self-contained for maintainers who do not know this repository: no record or decision ids, no path or link into this
repository or the planning directory, no handle mention outside backticks, no internal option labels, no other AI
line. Title: `Resolve a tagged record component once in AnnotationBasedTagResolver`.

C. Record (Edit tool, scoped edits; existing text stays byte-identical apart from `updated:`):
- Front matter `updated:` becomes the execution day; `status` stays `reported` and `upstream` unchanged.
- Prior reports: add one paragraph for the search of A (day, where, each query verbatim, results, the pre-code check of
  Task 1 A).
- Add `## Local CodeRabbit review` between `## Prior reports` and `## Upstream issue draft`, per the template and the
  UP-0001 example: one intro paragraph (binary, command, base, mode and how it was read, version checks and restores)
  and one bullet `- Run <n>, <day>: head <10-char sha>, ...` per line of `coderabbit-runs.log`, each finding with its
  resolution (fixed in which commit, or handed to the author), or "no findings".
- Append after the last line of the record, as subsections of the issue-draft section:
  `### Fix pull request for AxonIQ/AxonFramework#5372 (<day>)`: the maintainer reply of 2026-12-09 (quoted, the
  assignment, the milestone Release 5.5.0); that ADR-0013 makes the prepared pull request the answer; the design with
  its reason (the filter ran after the dedup, so no predicate could keep the field; the helper's intent and #4777);
  Option B as the fallback if the maintainer objects; the outcome table of the four issue records on main and on the
  branch; both behaviour changes and the `initializeChildren` observation; branch, base SHA, the two commit SHAs and
  subjects, head SHA; red then green with the failing test names; the gates with results and test totals; that nothing
  is pushed or posted and what follows (the orchestrator's fresh-agent review, the author's approval, then push, pull
  request and the record's move of `upstream` and Prior reports).
  Then `### Pull request draft for AxonIQ/AxonFramework#5372 (<day>)`: a Target note (the branch, the 10-character head
  and base SHAs), a Publication note (one line per paragraph and list item, footer its own paragraph, base `main`, CLA
  signed, labels and milestone set by the maintainers), the `Title:` line, `<!-- prettier-ignore -->` and a
  four-backtick `markdown` block whose content equals `R/review/pr-body.md` byte for byte.

D. Brief. Write `R/review/REVIEW-BRIEF.md` for the fresh reviewers the orchestrator dispatches. Inputs only, no result
of this plan and no pointer to our reasoning: the issue URL `https://github.com/AxonIQ/AxonFramework/issues/5372`
(with its comments); the worktree `W`, the branch, and the command `git -C W diff <base>..HEAD`; `R/review/pr-body.md`
and its title. Rules: read-only (no edit, commit, checkout or worktree in the clone; probes only in a fresh
`mktemp -d` under `R/review/`; Maven only as `-o ... test` in `W`, one build at a time, never `install`); GitHub only
for reading; do not open this repository's records or planning files, the research or the evidence directory; the
upstream `CLAUDE.md` and code style apply. Round types the orchestrator names: a review round (defects of the diff
against the issue, tests that prove each promised outcome, upstream conventions, behaviour changes not named) and the
final review after the last sync (also every claim of the body against the code). Output: findings as major, minor or
nit with file and line and the probe that shows each, ending with the line `MAJOR_FINDINGS=<n>`.

E. Checks in this repository on the record: `mise x -- ./gradlew checkUpstreamRecords spotlessCheck --console=plain`
(fix a Prettier finding with `spotlessApply`), `mise x -- editorconfig-checker`,
`mise x -- typos --isolated --config _typos.toml --force-exclude <record>` and
`mise x -- vale --no-global --config .vale.ini <record>`. Commit only the record:
`docs(upstream): prepare the UP-0020 fix pull request`, a short body, and as last line
`Co-Authored-By: Claude Opus 5.5 <noreply@anthropic.com>`; no `owner/repo#N` reference and no URL in the message. Do not
commit the SUMMARY (the quick workflow's orchestrator does).
  </action>
  <verify>
    <automated>RC=docs/upstream/0020-record-component-tag-resolved-twice.md; RV=/Users/afanasyev/.cache/af-5372/review; W=/Users/afanasyev/.cache/af-5372/wt; E=/Users/afanasyev/.cache/af-5372/evidence; TODAY=$(date +%F); HP='### Pull request draft for AxonIQ/AxonFramework#5372 ('; FP='### Fix pull request for AxonIQ/AxonFramework#5372 ('; FT='_Prepared with an AI coding agent; I reviewed and approved the text before posting._'; TR='Co-Authored-By: Claude Opus 5.5 <noreply@anthropic.com>'; k() { awk 'END {print NR}'; }; ne() { awk 'NF {n++} END {print n + 0}'; }; x() { awk -v p="$1" '$0 == p {n++} END {print n + 0}'; }; hx() { awk -v h="$1" 'index($0, h) == 1 {n++} END {print n + 0}' "$RC"; }; S() { awk -v h="$HP" 'index($0, h) == 1 {s = 1} s' "$RC"; }; D() { S | awk '/^````markdown$/ {f = 1; next} f && /^````$/ {exit} f'; }; P() { D | awk '/^```/ {c = !c; next} !c'; }; N() { S | awk '/^````markdown$/ {exit} 1' | tr '\n' ' '; }; OLD=$(git cat-file -p b5fe5dcc8e3cd0deb1ea6d93029a765e3da5735e) && test -n "$OLD" && RM=$(diff <(printf '%s\n' "$OLD") "$RC" | grep '^<') && test "$(printf '%s\n' "$RM" | ne)" -eq 1 && printf '%s\n' "$RM" | grep -q '^< updated: ' && test "$(x "updated: \"${TODAY}\"" < "$RC")" -eq 1 && test "$(x 'status: "reported"' < "$RC")" -eq 1 && test "$(x '## Local CodeRabbit review' < "$RC")" -eq 1 && p=$(grep -n -x '## Prior reports' "$RC" | cut -d: -f1) && l=$(grep -n -x '## Local CodeRabbit review' "$RC" | cut -d: -f1) && u=$(grep -n -x '## Upstream issue draft' "$RC" | cut -d: -f1) && test "$p" -lt "$l" && test "$l" -lt "$u" && PR=$(awk '/^## Prior reports$/ {f = 1; next} /^## / {f = 0} f' "$RC") && printf '%s\n' "$PR" | grep -q -F "$TODAY" && printf '%s\n' "$PR" | grep -q 'gh search' && RN=$(ne < "$E/coderabbit-runs.log") && test "$RN" -ge 1 && test "$(awk '/^## Local CodeRabbit review$/ {f = 1; next} /^## / {f = 0} f && /^- Run [0-9]+, / {n++} END {print n + 0}' "$RC")" -eq "$RN" && test "$(hx "$FP")" -eq 1 && test "$(hx "$HP")" -eq 1 && test "$(x '````markdown' < "$RC")" -eq 2 && test "$(x '````' < "$RC")" -eq 2 && test "$(S | awk '/^````markdown$/ {print prev; exit} {prev = $0}')" = '<!-- prettier-ignore -->' && test "$(awk '/^Title: / {n++} END {print n + 0}' "$RC")" -eq 2 && HF=$(git -C "$W" rev-parse HEAD) && HS=$(printf '%s' "$HF" | cut -c1-10) && test "$(N | grep -o -F "$HS" | k)" -ge 1 && test "$(N | grep -o -F 'enhancement/5372/resolve-record-component-once' | k)" -ge 1 && test -z "$(diff <(D) "$RV/pr-body.md")" && test "$(D | awk 'NF' | head -1)" = 'Resolves #5372' && test "$(D | awk 'NF' | tail -1)" = "$FT" && test "$(P | grep -o -F 'collectMatchingMethodsAndFields' | k)" -ge 1 && test "$(P | grep -o -F 'hasEntityMembers' | k)" -ge 1 && test "$(D | grep -o -F -- '-pl common,eventsourcing,modelling,test -am verify' | k)" -ge 1 && test "$(D | grep -E 'UP-[0-9]{4}|ADR-[0-9]|docs/upstream|[.]planning|a[a]nbrn|axon5-dcb|261209|/Users/|[.]cache/|T-sfx|Generated with|claude[.]com|Option [AB]' | k)" -eq 0 && test "$(D | perl -ne 'chomp; $n++ if /[^\x20-\x7E]/; END { print $n + 0, "\n" }')" -eq 0 && test "$(P | sed 's/`[^`]*`//g' | grep '@' | k)" -eq 0 && BF=$RV/REVIEW-BRIEF.md && test -s "$BF" && grep -q -F 'https://github.com/AxonIQ/AxonFramework/issues/5372' "$BF" && grep -q -F 'enhancement/5372/resolve-record-component-once' "$BF" && grep -q -F 'pr-body.md' "$BF" && grep -q -i 'read-only' "$BF" && grep -q 'MAJOR_FINDINGS' "$BF" && test "$(grep -E 'BUILD SUCCESS|problem detected|ADDED_LINES_REFORMATTED|UNCOVERED|Option [AB]|RESEARCH|coderabbit-run' "$BF" | k)" -eq 0 && mise x -- vale --no-global --config .vale.ini "$RC" | grep -Eq '(^|[^0-9])0 errors, 0 warnings' && mise x -- typos --isolated --config _typos.toml --force-exclude "$RC" && mise x -- editorconfig-checker "$RC" && mise x -- ./gradlew checkUpstreamRecords spotlessCheck --console=plain -q && CN=$(git show --name-only --format= HEAD) && test "$(printf '%s\n' "$CN" | awk 'NF' | sort | paste -sd, -)" = "$RC" && CM=$(git log -1 --format=%B) && test "$(printf '%s\n' "$CM" | awk 'NF' | tail -1)" = "$TR" && test "$(printf '%s\n' "$CM" | grep -E '[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+#[0-9]+|https?://' | k)" -eq 0 && RS=$(git status --porcelain -- "$RC") && test -z "$RS"  # baselines at planning on blob b5fe5dcc (443 lines): removed lines versus that blob, only the updated line [HEAD=0 EXPECT==1 GUARD MUTATION: editing published text or the log]; updated line with the execution day, 2026-12-07 at planning [HEAD=0 EXPECT==1]; status reported [HEAD=1 EXPECT==1 GUARD MUTATION: a status change]; Local CodeRabbit review section between Prior reports and Upstream issue draft [HEAD=0 EXPECT==1]; Prior reports with the day and gh search [HEAD=absent EXPECT==present]; one run bullet per runs-log line [HEAD=absent EXPECT==present]; fix subsection [HEAD=0 EXPECT==1]; draft subsection [HEAD=0 EXPECT==1]; four-backtick opening fences [HEAD=1 EXPECT==2 GUARD MUTATION: Prettier shortening a fence]; closing fences [HEAD=1 EXPECT==2]; prettier-ignore right before the new fence [HEAD=absent EXPECT==present]; Title lines [HEAD=1 EXPECT==2]; notes name the head SHA and the branch [HEAD=absent EXPECT==present]; record block equals pr-body.md [HEAD=absent EXPECT==present]; first body line Resolves #5372 and footer last [HEAD=absent EXPECT==present]; body names collectMatchingMethodsAndFields, hasEntityMembers and the verify command [HEAD=absent EXPECT>=1]; internal references, option labels or a tool line in the body [HEAD=absent EXPECT==0]; non-ASCII body lines [HEAD=absent EXPECT==0]; bare at-signs outside code [HEAD=absent EXPECT==0]; brief inputs [HEAD=absent EXPECT==present]; results or reasoning leaked into the brief [HEAD=absent EXPECT==0]; Vale, typos, editorconfig-checker, checkUpstreamRecords and spotlessCheck pass [HEAD=present EXPECT==present GUARD MUTATION: a check broken by the edit]; the last commit holds only the record with the trailer and no reference or URL [HEAD=absent EXPECT==present]</automated>
  </verify>
  <done>UP-0020 carries the dated GET-only search, a Local CodeRabbit review section with every run, the fix subsection
with design, behaviour changes, fallback, SHAs and gate results, and a verbatim body draft that equals `pr-body.md`;
the brief lets the orchestrator dispatch the fresh reviewers without our reasoning; the repository checks pass and only
the record is committed.</done>
</task>

</tasks>

## Source coverage

| Source | Item | Covered by |
|---|---|---|
| GOAL | Resolver stops evaluating a tagged record component twice, using `collectMatchingMethodsAndFields` | Task 1 C-D (tests and fix), Task 2 F |
| GOAL | Keep the explicit-unannotated-accessor case tagged, tests for both cases | Task 1 tests (guard and the three red tests) |
| GOAL | Parity with existing tests | Task 1 tests in each file's own style; JDK 21 verify of four modules |
| GOAL | New worktree under `/Users/afanasyev/.cache/af-5372`, branch from upstream main, clone and other worktrees untouched | Task 1 A-B, guards in every verify |
| GOAL | Gates: Maven JDK 21 and 25, formatter, Qodana with IDE profile and probe, changed-line coverage, local CodeRabbit loop (0.9.7, version before and after) | Task 2 A-F |
| GOAL | Every CodeRabbit finding fixed or listed for the author | Task 2 E (stop condition), Task 3 C |
| GOAL | Fresh-agent review of the diff by a reviewer without our reasoning | Task 3 D brief; dispatch by the orchestrator (executor has no agent tool) |
| GOAL | Search right before drafting, short body with the ADR-0013 footer, recorded in UP-0020 | Task 3 A-C |
| GOAL | Push nothing, post nothing, stop after drafting | Guards (ls-remote), Task 3 E commits only the record |
| REQ | UPS-01 record kept complete | Task 3 C |
| REQ | UPS-03 prepared upstream PR, published only after approval | Tasks 1-3; publication out of scope |
| RESEARCH | Option A design, `assertValidTagMethod` kept, no `@EventTag` target change, keys via `findAllAnnotationAttributes` | Context "Design", Task 1 D, Task 1 verify |
| RESEARCH | Behaviour changes to disclose (both-tagged, mixed keys, `hasEntityMembers`) | Task 3 B and C |
| RESEARCH | Pitfalls: #5332 and #5387 overlap, sync before verifying | Task 1 A, Task 2 A, Task 3 A |
| ORCHESTRATOR | Option A, Option B fallback; branch, subjects, trailer; red then green | Context, Task 1 C-D, Task 3 C |
| CONSTRAINT | Stop and report: tracer not red; fix needs more files; gate needs suppression or baseline; CodeRabbit finding out of scope | Task 1 C, context Design, Task 2 D and E |

Planner contributions: the API coverage detector ran on this plan body and returned `detected: false` (the task
integrates no external API; the GitHub and forum calls are read-only searches), so no COVERAGE.md is written; the assumption-delta and schema-push detectors have no roadmap phase or ORM
file to scan for a quick task and do not fire; the security contribution is the threat model below (ASVS level 1,
blocking at high).

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| local clone to GitHub fork and upstream | a push or a post would publish unapproved work |
| this run to the author's other work | the clone holds other branches, a main working tree and ten other worktrees |
| Qodana container to the clone | the container mounts the clone's git directory read-write for the detached worktree |
| local CLI to the CodeRabbit service | the patch leaves the machine for review; the login stays in the home directory |
| record and body to upstream readers | the body is later posted verbatim to maintainers |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-sfx-01 | Elevation of privilege | a push of the branch to the fork or upstream | high | mitigate | No push or post in any task; the branch is created with `--no-track`; every verify asserts that `git ls-remote origin` has no such branch and that no tracking remote is configured |
| T-sfx-02 | Tampering | the author's other branches, main working tree and worktrees | high | mitigate | Refs and worktree checksums recorded first in `guard-baseline.txt` are re-checked in every verify together with a clean main tree; own work lives only under `/Users/afanasyev/.cache/af-5372` |
| T-sfx-03 | Tampering | Qodana container writes through the mounted object store of the clone | medium | mitigate | The probe commit is dangling and checked to be on no branch; `Q` is checked back at the head and clean; the guards above re-check refs and worktrees after the scans |
| T-sfx-04 | Information disclosure | CodeRabbit CLI credentials and binary | medium | mitigate | Login stays in the home directory; no API key or config option; the binary prints 0.9.7 before each run and is restored after a self-replacement; the verify checks the installed version |
| T-sfx-05 | Information disclosure | GitHub and forum searches | low | mitigate | GET and read-only GraphQL only (`gh search`, `gh pr list`, `gh issue view`, `gh api` reads, forum search JSON); no personal data in queries |
| T-sfx-06 | Repudiation | unverified claims in the body | medium | mitigate | Every body statement is checked against the final head and the logs; the record block must equal `pr-body.md`; the orchestrator's fresh-agent review checks every claim before the author sees the text |
| T-sfx-SC | Tampering | package installs | low | accept | No npm, pip or cargo install; the CodeRabbit CLI is pinned with checksums in `mise.upstream.toml` and `mise.upstream.lock`, the Qodana image by digest in `qodana.yaml` |
</threat_model>

<verification>
- Task 1 verify: guards hold; two [#5372] commits on the fetched upstream main, split into the helper and the resolver
  commit, each with its own passing JDK 21 build; red on the base for the three red tests with the guard test passing;
  the resolver uses the helper and keeps method validation.
- Task 2 verify: on the final head, JDK 21 verify of four modules, JDK 25 run of the changed test classes, javadoc,
  changed-line coverage, formatter, Qodana with a proven probe and the last CodeRabbit run (0.9.7, 0 unresolved) pass.
- Task 3 verify: the record keeps its existing text, gains the search, the CodeRabbit section, the fix subsection and a
  body draft equal to `pr-body.md` that is self-contained and ends with the footer; the brief carries inputs only; the
  repository checks pass and only the record is committed.
</verification>

<success_criteria>
- The fix branch is ready for the orchestrator's fresh-agent review and the author's approval, with nothing published.
- Red then green is shown: the double evaluation and the both-tagged case fail on main and pass on the branch, and the
  promised explicit-accessor case stays tagged on both.
- Every upstream gate passed on the final head, and every local CodeRabbit finding is fixed or handed to the author.
- UP-0020 records the invitation, the search, the CodeRabbit runs, the prepared fix and the body draft verbatim.
</success_criteria>

<output>
Create `.planning/quick/261209-sfx-prepare-the-upstream-fix-pull-request-fo/261209-sfx-SUMMARY.md` with `status:
complete` in its front matter (do not commit it), listing the base and final head SHAs, both commits, the red and green
test results, the gate results with test totals and the covered line count, every CodeRabbit run with its findings and
dispositions (and any finding handed to the author with its trade-off), the guard values against the planning values,
the decisions taken (test fixtures, Javadoc wording, any fold), and the paths of `REVIEW-BRIEF.md` and `pr-body.md` for
the orchestrator's fresh-agent review.
</output>
