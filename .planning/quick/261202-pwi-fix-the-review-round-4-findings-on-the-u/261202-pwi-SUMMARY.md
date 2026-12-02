---
phase: quick-261202-pwi
plan: 01
subsystem: upstream-contributions
tags: [upstream, axon-framework, pull-request, review-round-4, UP-0004]
status: complete
requires: [quick-261202-ogg]
provides:
  - UP-0004 pull request body with the four round-4 fixes
  - reworded first commit of enhancement/5328/event-tag-property-access (local, not pushed)
  - review round 4 log paragraph in the record
affects: [UP-0004, ADR-0013 step 6]
tech-stack:
  added: []
  patterns: [empty amend! commit plus non-interactive rebase --autosquash, JMH-free interleaved-fork benchmark]
key-files:
  created: []
  modified:
    - docs/upstream/0004-tag-resolver-value-classes.md
decisions:
  - "D-01 held: with axon-kotlin a getter exception reaches the caller wrapped in InvocationTargetException on upstream main and as is on the branch, for a String and a value class property, through Property.getValue and PropertyBasedEntityIdResolver"
  - "D-05 verdict ORDER RESOLVE overlapping: the per-read cost sentence says the difference stayed within the noise, without a number"
  - "D-03 confirmed: axon_code_style.xml sets no Java indentation option, so IntelliJ's 4-space default applies"
  - "REVIEW-BRIEF.md unchanged: no statement in it became false"
metrics:
  duration: "about 35 min"
  completed: "2026-12-02"
actuals:
  tokens: 5400  # chars/4: record diff ~1950, commit-1 message ~430, probe/benchmark/helper sources ~3000
  tasks: 3
  commits: 1
commits: 1
plan_head_before: 825c5b6d107e8840984451b08a1cb00420555516
plan_head_after: ff754680f4c1a52dbff404e6ec7efe680738fa27
---

# Phase quick-261202-pwi Plan 01: Fix the review round 4 findings on the UP-0004 pull request Summary

All four round-4 findings fixed: the getter-rethrow clause (users paragraph and Kotlin strategy item), a per-read cost
sentence backed by a JMH-free benchmark (verdict: overlapping, so "noise"), the formatting note naming
`axon_code_style.xml` and `CONTRIBUTING.md`, and commit 1's fourth paragraph reworded through an empty `amend!` commit
and `rebase --autosquash`; new head `c810d847a2`, nothing pushed.

## Clone snapshot

Before (Task 1 A, 2026-12-02 ~19:05 +07): main tree on `enhancement/5328/tag-resolver-property-access-strategy` at
`02a61bbd5f`, clean, empty stash; `W` on `NB` at `57de7086a5` clean; `Q` and `X` detached at `57de7086a5` clean;
af-5350 `wt` and `qodana-wt` at `ca8f376338`, af-qodana `wt` at `02a61bbd5f`; six non-NB refs SHA-1 `e60080f6...`;
`review6-todo.md` SHA-1 `3c967e5f...`; `changed-files.txt` SHA-1 `e1da9290...`; `L`, `P`, `FM`, `SC` absent.

After (Task 2 I and after Task 3): identical except `NB` at `c810d847a20d166a5db0a70b5ae8482a972ca838`, `W`, `Q` and
`X` at that commit and clean; six non-NB refs SHA-1 still `e60080f6...`; todo SHA-1 unchanged; origin has no
`enhancement/5328/*` head. `FM` (`fmt-pwi`) was never needed and not created.

## Upstream and GitHub reads

- Fetch 1 (Task 1 B): `upstream/main` = `24867d5533` (saved as `cap/upstream-task1.txt`).
- Fetch 2 (Task 2 A): `upstream/main` = `38ec72fd61b50c05a84bdc442fa98f63b4817caf`; changes since `24867d5533` only
  `messaging/.../CommandExecutionException.java` and `messaging/.../QueryExecutionException.java`, none of the 17 files.
  Proceeded on `24867d5533` as the plan says; `cap/upstream.txt` now holds the second value.
- `gh` calls (all `--method GET`, exit 0): `pulls/4995` -> `open true fcd62f6b81... 2026-11-27T01:52:09Z`;
  `issues/4995/comments` -> 2 entries (latest 2026-11-27T01:52:09Z); `pulls/4995/reviews` -> 1 (2026-09-01);
  `pulls/4995/comments` -> 1 (2026-09-01). Nothing newer than 2026-11-27T01:52:09Z.

## Getter-exception probe (finding 1, D-01)

| Case | base ext | old head ext | new head ext | base noext = old head noext = new head noext |
|------|----------|--------------|--------------|-----------------------------------------------|
| ThrowingGetter GETVALUE (gated) | EXC InvocationTargetException cause=IllegalStateException | EXC IllegalStateException | same as old head | EXC PropertyAccessException cause=IllegalStateException |
| ThrowingGetter IDRES (gated) | EXC InvocationTargetException cause=IllegalStateException | EXC IllegalStateException | same | EXC PropertyAccessException cause=IllegalStateException |
| ThrowingGetter TAG (observed) | TAGS id=fieldValue | EXC TagResolutionException | same | base: TAGS id=fieldValue; heads: EXC TagResolutionException |
| ThrowingValueClassGetter GETVALUE (gated) | EXC InvocationTargetException cause=IllegalStateException | EXC IllegalStateException | same | VALUE String:NOPROP |
| ThrowingValueClassGetter IDRES (gated) | EXC InvocationTargetException cause=IllegalStateException | EXC IllegalStateException | same | EXC TargetEntityIdMemberMismatchException |
| ThrowingValueClassGetter TAG (observed) | TAGS courseId=x | EXC TagResolutionException | same | TAGS courseId=x |

The TAG results match the existing affected-cases item on throwing getters.

## Read path (finding 4, D-05)

`cap/readpath.txt`: all eight literals found. Base: `AnnotationBasedTagResolver.java` line 144 `getMemberValue(member,
payload)` per resolution -> `ReflectionUtils.getFieldValue` (lines 101-104, `ensureAccessible(field)` and `field.get`)
on the `Field` cached per payload type; base `KotlinReflectProperty.getValue` line 48 `kProperty.call(target)` without
unwrapping. Branch: `fieldReader` (lines 204-209) caches `property::getValue` per payload type, read per resolution at
line 232 (`taggedMember.reader().read(payload)`); `KotlinReflectProperty.getValue` line 103 `unwrapInvocationTarget {
kProperty.call(target) }` for a non-value-class property, `unwrapInvocationTarget` at lines 314-319; without the
extension `MethodAccessedProperty.getValue` line 54 `method.invoke`, wrapping `InvocationTargetException` in
`PropertyAccessException`. Matches D-05.

## Benchmark (finding 4)

`evidence/pwi/bench-summary.txt` (Temurin 21, `-Xms512m -Xmx512m`, 3 interleaved forks, 5 warm-up + 10 measured
iterations of 1,000,000 calls, ns/op):

```
SUM base-ext FIELDGET median=6.6 lo=6.6 hi=6.7
SUM base-ext PROPGET median=20.3 lo=20.0 hi=24.5
SUM base-ext RESOLVE median=115.5 lo=94.0 hi=131.5
SUM base-noext FIELDGET median=6.7 lo=6.6 hi=7.1
SUM base-noext PROPGET median=7.2 lo=7.1 hi=13.4
SUM base-noext RESOLVE median=135.5 lo=124.0 hi=169.5
SUM h-ext FIELDGET median=6.6 lo=6.6 hi=6.6
SUM h-ext PROPGET median=13.0 lo=12.8 hi=13.7
SUM h-ext RESOLVE median=202.9 lo=129.9 hi=242.2
SUM h-noext FIELDGET median=6.6 lo=6.6 hi=10.2
SUM h-noext PROPGET median=8.6 lo=7.2 hi=10.2
SUM h-noext RESOLVE median=124.9 lo=102.6 hi=161.8
ORDER RESOLVE overlapping
DIFF RESOLVE h-ext-minus-base-ext=87.4
```

`PROPERTY KotlinReflectProperty` with the extension, `MethodAccessedProperty` without it; `TAGS courseId=c-1` in all 12
forks. Note for the author: the overlap is narrow (lowest h-ext fork 129.9 against highest base-ext fork 131.5), and two
of the three h-ext RESOLVE forks were much slower, with high max values; the isolated read with the extension is faster
on the branch (13.0) than on the base (20.3), both above `Field.get` (6.6). The body follows the D-05 rule ("noise");
the record paragraph gives all numbers.

## Indentation sources (finding 2, D-03)

`cap/indent-sources.txt`: `JAVA_INDENT_OPTIONS=0`, `TOP_INDENT_OPTIONS=0`, `CONTRIBUTING_4_SPACES=1` (`CONTRIBUTING.md`
lines 31-32). Formatter output `cap/q-format.diff` on the new head: 0 added lines starting with a tab, 85 added lines
starting with 4 spaces, byte-identical (apart from `index` lines) to the 261202-ogg formatter diff.

## Commit 1 message (finding 3, D-04)

Before (paragraph 4, sentence 1): "The following commits for #5328 let AnnotationBasedTagResolver read tagged fields
through PropertyAccessStrategy, and read a field directly when no strategy resolves its property or resolving it
throws."

After: "Fixing #5328 means letting AnnotationBasedTagResolver read tagged fields through PropertyAccessStrategy, and
read a field directly when no strategy resolves its property or resolving it throws." The rest of the message
(subject, paragraphs 2-3, tail of paragraph 4, both trailers) is unchanged; paragraph 4 re-wrapped at 72 columns, no
line starts with `#`.

- Old head `H` = `57de7086a5848a3c902707857bb12f07aff60e9c`
- `amend!` commit = `e97de3f36a393017015557dbcf1565657d090de1` (empty, parent `H`) = pre-rebase head
- After `git -C W rebase --autosquash 24867d5533` (no stop):
  1. `fc56f9c08e17f17c8b42cbd27a4d05cfaa5f2988` Let KotlinReflectPropertyAccessStrategy defer to other strategies
  2. `aadf38ba9254d4bce2a109a67f20aa488c22655a`
  3. `0153ce78eab5dd4cd2673d46409341ecbc26b9e1`
  4. `5dce860893576472892b61b2890c03c5bcc1996e`
  5. `53e696195ac6462d16b9d2f465db0f462359413f`
  6. `a247c103be8bb711b24998152dbb3efa01f81c9e`
  7. `c810d847a20d166a5db0a70b5ae8482a972ca838` (new head `N`, tree `08e456bd...`)
- Range-diff: `1:!1: 2:=2: ... 7:=7:`; subjects SHA-1 `56c43b9c...`, trees SHA-1 `334aa134...`, messages 2-7 SHA-1
  `3b98f99b...` all unchanged; no file changed since `H`.

## Body changes (Task 3)

- Users paragraph: "..., private Kotlin properties become readable, and an exception thrown by a getter is rethrown as
  is instead of wrapped in an `InvocationTargetException`; static no-argument methods ..."
- Supporting commits item 4: inserted "It also rethrows the exception of a getter as is, rather than wrapped in an
  `InvocationTargetException`." after "as described above."
- "What changes": inserted "The value is still read on every resolution, and with `axon-kotlin` a tagged Kotlin
  property that is not a value class is now read through the `call` of `kotlin-reflect` instead of `Field.get`; in a
  rough measurement without JMH on JDK 21, the difference in the time to resolve the tags of such a payload stayed
  within the noise of that measurement."
- Formatting: "... rather than with the 4-space indentation of `axon_code_style.xml` and `CONTRIBUTING.md`:
  reformatting the added lines with that IntelliJ scheme would produce spaces, and spaces would either mix indentation
  within each file or require re-indenting both files completely. ..."
- Target note: `fc56f9c08e` and `c810d847a2`; `Review round 4 on 2026-12-02:` paragraph added after round 3;
  `updated:` already 2026-12-02. `REVIEW-BRIEF.md` unchanged (no statement became false).

## Evidence on the new head (Task 2)

- Build: `build-head.log` exit 0, no Axon jar from `~/.m2`, 6 reactor entries.
- Hiding probe: 12 CASE lines, ext and noext equal to `evidence/ogg/probe-n-*.log`; getter probe equal to the old head.
- Reproduction: base 2 MISMATCH (exit 2), head 2 MATCH (exit 0), head without extension 2 MISMATCH (exit 2).
- Each commit alone (`-pl PL -am verify -DskipTests`, J21): 7 x BUILD SUCCESS with checkstyle.
- JDK 21 verify: BUILD SUCCESS, Temurin 21.0.13.1, 8,093 tests, 0 failures, 682 skipped (same as 261202-ogg).
- JDK 25 changed classes: BUILD SUCCESS, Temurin 25.0.5.1, 110 tests, 0 failures (same as 261202-ogg).
- Formatter: same 7 files reported; `ADDED_LINES_REFORMATTED_JAVA=10`, `..._UNAPPROVED=0`, `..._KOTLIN=0`; `Q` restored.
- Qodana (jvm-community 2026.3, digest-pinned, scoped, `qodana.recommended`, diff from `24867d5533`): 0 problems.

## Verification

- Task 1 verify: exit 0 (run before Task 2's `upstream.txt` update).
- Task 2 verify: exit 0, re-run after Task 3: exit 0.
- Task 3 verify (incl. Vale, typos, editorconfig-checker, `checkUpstreamRecords`, `spotlessCheck`): exit 0.
- `git show --name-only --format= HEAD`: only `docs/upstream/0004-tag-resolver-value-classes.md`.

## Deviations from Plan

1. [Rule 3 - Blocking] `Bench.kt` first used `ReflectionUtils.getFieldValue<Any?>`, which does not compile (`R : Any`);
   changed to `<Any>` and recompiled all four configurations before any fork ran.
2. [Rule 3 - Blocking] Vale flagged "rethrown", "microbenchmark" and "ns" in the new record paragraph (outside the
   fence); reworded to "reaches the caller as is", "benchmark" and "nanoseconds". The body inside the fence keeps
   "rethrown" as the plan requires.
3. [Sandbox] `for-each-ref --format=%(objectname) %(refname)` unquoted was refused; the quoted form
   `'--format=%(objectname) %(refname)'` gives the same output. The plan's verify blocks were extracted to
   `SC/verify-task{1,2,3}.sh` (the first `<automated>` match was a mention in the context text).
4. `upstream/main` moved between the two fetches (`38ec72fd61`, two files outside the 17); per the plan, work stayed on
   `24867d5533`. The Task 1 logs carry `UPSTREAM=24867d5533...`, the Task 2 logs the new value; a later re-run of the
   Task 1 verify would fail on those `UPSTREAM=` lines only.

## Flags for the orchestrator

- Round 4 found no major finding, so ADR-0013 step 6 (control review, final sync, final review) is next; step 7 only
  after the author approves the final diff and text.
- The final sync will meet `upstream/main` at `38ec72fd61` or later.
- Benchmark verdict is a narrow "overlapping" (see above); the author may want to judge the "noise" wording.

## Self-Check: PASSED

- FOUND: `docs/upstream/0004-tag-resolver-value-classes.md` (commit `ff754680f4`)
- FOUND: `evidence/pwi/getter-h-ext.log`, `bench-summary.txt`, `pre-rebase-head.txt`, `cap/range-diff.txt`
- FOUND: `ff754680f4` in HEAD; `c810d847a2` is `NB` in the clone.
