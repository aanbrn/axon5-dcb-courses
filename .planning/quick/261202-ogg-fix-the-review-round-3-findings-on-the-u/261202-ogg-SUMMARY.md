---
phase: quick-261202-ogg
plan: 01
subsystem: upstream-records
tags: [upstream, axon-framework, pull-request, review-round, tdd, rebase]
status: complete
requires:
  - 261202-jsh (review round 2 fixes, branch head 50bae3c231)
provides:
  - Fix of the field-hiding regression in AnnotationBasedTagResolver, folded into commit 5 with red-green tests
  - Page fixes (Enum.name() clause, named-module condition) folded into commit 7; commit 1 loses the word "only"
  - Local branch enhancement/5328/event-tag-property-access at 57de7086a5 (not pushed)
  - UP-0004 pull request body with all six round-3 findings fixed, Target note and Review round 3 paragraph
affects:
  - docs/upstream/0004-tag-resolver-value-classes.md
tech-stack:
  added: []
  patterns:
    - amend! commits plus a non-interactive rebase --autosquash on an unchanged base
    - probe against same-reactor classpaths at base, old head and new head, with and without the Kotlin extension
key-files:
  created:
    - .planning/quick/261202-ogg-fix-the-review-round-3-findings-on-the-u/261202-ogg-SUMMARY.md
  modified:
    - docs/upstream/0004-tag-resolver-value-classes.md
    - /Users/afanasyev/.cache/af-5328/wt/eventsourcing/src/main/java/org/axonframework/eventsourcing/eventstore/AnnotationBasedTagResolver.java
    - /Users/afanasyev/.cache/af-5328/wt/eventsourcing/src/test/java/org/axonframework/eventsourcing/eventstore/AnnotationBasedTagResolverTest.java
    - /Users/afanasyev/.cache/af-5328/wt/docs/reference-guide/modules/events/pages/event-publishing.adoc
    - /Users/afanasyev/.cache/af-5328/wt/docs/reference-guide/modules/extensions/pages/kotlin/reflection.adoc
decisions:
  - "D-02: read a tagged field directly only when the resolved property is a DirectlyAccessedProperty and the field is not public (narrower than the reviewer's every-DirectlyAccessedProperty rule), so public tagged fields keep the read commit 2 makes accessible; no Property API change"
  - "D-03: commit 1 loses only the word 'only'; commits 5 and 7 messages get insertions only; commits 2, 3, 4 and 6 keep their messages"
  - "D-04: the admonition accessor item gets the same Enum.name() clause as the body item"
  - "D-05: PropertyBasedEntityIdResolver, PropertySequencingPolicy and AnnotatedEntityModelRoutingKeyMatcher read a hidden public field by name on upstream main as on the branch; pre-existing, not changed"
  - "D-06: the declaring-class and accessor claims stay; the resolver class Javadoc and fieldReader Javadoc name the new direct-read case"
  - "D-07: the body says 'co-author' without name, handle or email; the gate forbids the Co-authored-by trailer key, the name and the email domain"
metrics:
  duration: "about 25 min (17:59 to 18:25 +07)"
  completed: "2026-12-02"
  tasks: 3
estimate:
  tokens: 200000
actuals:
  tokens: 6700
  tasks: 3
  commits: 1
plan_head_before: f07e0a0764ec9ee27be61225ca540618114298c5
plan_head_after: f87063b5099955b32301782a019c53ea2eff7ec1
---

# Phase quick-261202-ogg Plan 01: Fix the review round 3 findings on the UP-0004 upstream pull request Summary

A non-public `@EventTag` field that hides a public superclass field or an interface constant is now tagged with its
own value again. The fix reads such a field directly when the strategies resolve it only to a
`DirectlyAccessedProperty`. It was proven red-green at the old head and folded into `[#5328] Read tagged fields
through the PropertyAccessStrategy`. The two page fixes went into commit 7, and commit 1 lost the word "only". The
branch was autosquashed onto the unchanged base `24867d5533`, from head `50bae3c231` to `57de7086a5`. The UP-0004 body
carries all six findings and a dated Review round 3 paragraph. Nothing was pushed.

`actuals.tokens` is chars/4 over the realized diffs: 14,075 chars in this repository plus 12,572 chars on the branch
from `50bae3c231` to `57de7086a5`. The large gap to the estimate comes from the estimate, which also covered the
evidence runs. The diffs alone are small.

## Snapshot before (Task 1 A, all equal to the planning facts)

- Clone main tree: on `enhancement/5328/tag-resolver-property-access-strategy` at `02a61bbd5f5f742b6885d33d85fa000256b25927`, clean, empty stash.
- `W` on `NB` at `50bae3c231` (clean); `Q` and `X` detached at `50bae3c231` (clean).
- Foreign worktrees: `af-5350/wt` on `enhancement/5350/nullable-execution-exception-cause` at `ca8f376338`, `af-5350/qodana-wt` detached at `ca8f376338`, `af-qodana/wt` detached at `02a61bbd5f`.
- Six non-NB refs SHA-1 `e60080f66f917ef16950f18df4e0d4a68bb41a4e`; `review6-todo.md` SHA-1 `3c967e5f...`; `changed-files.txt` SHA-1 `e1da9290...` (17 files).
- `L`, `P`, `FM`, `SC` absent. Messages of h1, h5, h7 with SHA-1 `db4bd36b`, `6a258435`, `8121aca8`.

## Snapshot after

- `NB` at `57de7086a5848a3c902707857bb12f07aff60e9c`; `W`, `Q`, `X` all at it and clean. Main tree unchanged (`02a61bbd5f`, clean, empty stash).
- Six non-NB refs checksum unchanged (`e60080f6`); foreign worktrees at their planning HEADs; `review6-todo.md` unchanged.
- `git ls-remote --heads origin 'refs/heads/enhancement/5328/*'`: empty both times (nothing pushed).

## Upstream and GitHub reads

- `upstream/main` at `24867d5533d803e8a057ee393a03da2b5269a527` at both fetches (did not move); `upstream-names.txt` empty.
- The four GET reads (stderr to /dev/null), all unchanged since 261202-jsh:

| Call | Result |
|------|--------|
| `gh api --method GET repos/AxonIQ/AxonFramework/pulls/4995 --jq '[.state, (.draft\|tostring), .head.sha, .updated_at] \| @tsv'` | `open true fcd62f6b8181aaf2ae8999d98d127eaac61fe9b9 2026-11-27T01:52:09Z` |
| `gh api --method GET --paginate .../issues/4995/comments --jq ...` | `5492276915` 2026-09-01, `7207641226` (the author's comment) 2026-11-27T01:52:09Z |
| `gh api --method GET --paginate .../pulls/4995/reviews --jq ...` | `5076617475` COMMENTED 2026-09-01 |
| `gh api --method GET --paginate .../pulls/4995/comments --jq ...` | `3902936605` 2026-09-01 |

No entry newer than 2026-11-27T01:52:09Z.

## Commits

Clone branch `enhancement/5328/event-tag-property-access` (local only):

- `amend!` commits on top of `H`: `6a99dae380584c72c033c323dc95774a365720e0` (commit 5: fix + tests),
  `46dfa89f63` (commit 7: pages), `322b64c15d93f9cd187ac79cce5260da61074026` (commit 1, empty, message only).
  Pre-rebase head `322b64c15d93f9cd187ac79cce5260da61074026`.
- After `git rebase --autosquash 24867d5533` (10 steps, no stop):

| # | New SHA | Subject | range-diff |
|---|---------|---------|-----------|
| 1 | `f8dabc6052f9a51e6b6c69215565bf20d358112c` | Let KotlinReflectPropertyAccessStrategy defer to other strategies | `!` (message: "only" removed) |
| 2 | `2e5f9a9d0f8a3933efaaf13081307eaaf1d3d2d7` | Make public fields of non-public types readable | `=` |
| 3 | `77b239279cad4a5faa9d22279ef3473620f3379f` | Ignore static methods as property accessors | `=` |
| 4 | `6b53abf5a838dce40fc82377ac379cf7b98ce283` | Read private and value class properties in the Kotlin strategy | `=` |
| 5 | `1b3ce3be76aafca78afc5b97949ae97e324ead0f` | Read tagged fields through the PropertyAccessStrategy | `!` (fix, tests, message insertions) |
| 6 | `85444f2e6d4683418a77979255f279248cea8790` | Verify how tagged Kotlin properties are read | `=` |
| 7 | `57de7086a5848a3c902707857bb12f07aff60e9c` | Document how tagged fields and properties are read | `!` (pages, message insertion) |

Subjects SHA-1 `56c43b9c` (unchanged), trees of commits 1-4 SHA-1 `3c3ec222` (unchanged), messages 2/3/4/6 SHA-1
`e8641603` (unchanged). Files changed since `H`: exactly `AR`, `AT`, `EP`, `RF`; since `U`: the 17 files.

This repository: `f87063b5099955b32301782a019c53ea2eff7ec1` `docs(quick-261202-ogg): fix the review round 3 findings in the UP-0004 pull request draft` (record only; brief unchanged).

## Hiding probe (`R/probe-ogg`, CASE lines)

Columns: base `24867d5533` with/without the extension, old head `50bae3c231` with/without, new head `57de7086a5`
with/without. Gated lines: all TAG lines at base (field values), at old head the two regression lines and the three
guards, at new head all TAG lines, IDRES of the two hiding payloads without the extension at base, both modes at old and
new head, and IDRES on the new head equal to the old head. Observed only: all IDRES at base with the extension (the
pre-existing NPE of the base Kotlin strategy on Java classes), the remaining IDRES lines, and KotlinIdHidingJavaField
at the old head.

| Case | base ext | base noext | old ext | old noext | new ext | new noext |
|------|----------|------------|---------|-----------|---------|-----------|
| PrivateIdHidingPublic TAG | id=subValue | id=subValue | **id=baseValue** | **id=baseValue** | id=subValue | id=subValue |
| PrivateIdHidingPublic IDRES | EXC NPE | String:baseValue | String:baseValue | String:baseValue | String:baseValue | String:baseValue |
| PrivateRegionHidingConstant TAG | region=fieldValue | region=fieldValue | **region=CONSTANT** | **region=CONSTANT** | region=fieldValue | region=fieldValue |
| PrivateRegionHidingConstant IDRES | EXC NPE | String:CONSTANT | String:CONSTANT | String:CONSTANT | String:CONSTANT | String:CONSTANT |
| PublicIdHidingPublic TAG | id=subValue | id=subValue | id=subValue | id=subValue | id=subValue | id=subValue |
| PublicIdHidingPublic IDRES | EXC NPE | String:subValue | String:subValue | String:subValue | String:subValue | String:subValue |
| PrivateIdUnderInheritedGetter TAG | id=subValue | id=subValue | id=baseGetterValue | id=baseGetterValue | id=baseGetterValue | id=baseGetterValue |
| PrivateIdUnderInheritedGetter IDRES | EXC NPE | String:baseGetterValue | String:baseGetterValue | String:baseGetterValue | String:baseGetterValue | String:baseGetterValue |
| Status TAG | name=fieldValue | name=fieldValue | name=ACTIVE | name=ACTIVE | name=ACTIVE | name=ACTIVE |
| Status IDRES | EXC NPE | String:ACTIVE | String:ACTIVE | String:ACTIVE | String:ACTIVE | String:ACTIVE |
| KotlinIdHidingJavaField TAG | id=subValue | id=subValue | **id=baseValue** | **id=baseValue** | id=subValue | id=subValue |
| KotlinIdHidingJavaField IDRES | EXC NPE | String:baseValue | String:baseValue | String:baseValue | String:baseValue | String:baseValue |

`EXC NPE` = `EXC NullPointerException cause=NullPointerException`. The kotlinc warning "this property hides Java field"
appeared as expected.

## Red and green (TDD, D-01)

- RED (`L/red.log`, `HEAD=<H>+tests`, JDK 21): BUILD FAILURE, no compilation error, 50 tests run, exactly 2 failures,
  both in `FieldAccessTests`: `shouldReadPrivateFieldHidingPublicFieldOfSuperclassDirectly` (was `baseValue`) and
  `shouldReadPrivateFieldHidingInterfaceConstantDirectly` (was `CONSTANT`). The four guards passed.
- GREEN (`L/green.log`, `HEAD=<H>+tests+fix`): BUILD SUCCESS, 50 tests, 0 failures; `FieldAccessTests` 21 tests, 0
  failures (from the surefire XML, `cap/green-nested.txt`); `archunit_store` untouched.
- Early formatter check (`L/format-early.log`): `ROUND_LINES_REFORMATTED=0`. `AR` is formatted well. In `AT` the
  formatter changes only 8 pre-existing `@interface` annotation lines that no round line touches.

## Changes per finding

1. Major, hiding regression. `AnnotationBasedTagResolver.fieldReader` now returns the direct field reader when
   `propertyOf` gives `null`, or when the new `readsHiddenField` holds: `property instanceof
   DirectlyAccessedProperty<?> && !Modifier.isPublic(field.getModifiers())`. The class Javadoc and the `fieldReader`
   Javadoc name the new case ("interface constant"). Six tests cover the two hiding cases and four guards: a public
   field without an accessor, a public field hiding a public field, a private field under an inherited getter, and an
   enum field named `name`. Commit 5's message got two insertions. The body's What-changes paragraph got the
   hidden-field sentence.
2. Minor, simpler route. The body's strategy paragraph has a sentence on why the simpler route does not help. With
   the property made accessible, `kotlin-reflect` still returns the instance wrapping `null`, and it still fails for the
   private nested, file-private and generic superclass cases. The 261202-jsh KR lines back this.
3. Minor, co-author. The #4995 paragraph says "the first commit credits the author of #4995 as a co-author". It names
   no person, handle or email.
4. Nit, `Enum.name()`. The body item and the admonition item (`EP`) both read "including inherited ones such as
   `Enum.name()`". The probe and the enum guard test back this.
5. Nit, formatting note. It now says "the 4-space indentation of the project code style (`CONTRIBUTING.md`)".
6. Nit, `reflection.adoc`. A new line says: "For a class in a named module, this requires the package of the class to
   be opened, either unconditionally or to both the Kotlin extension and `kotlin.reflect`; otherwise the strategy
   returns no property or reading it fails." Commit 7's message got the matching insertion.

## Evidence on the new head

- Reproduction: base 2 `MISMATCH` (exit 2), branch 2 `MATCH` (exit 0), branch without extension 2 `MISMATCH` (exit 2).
- Each commit alone (`commit-1..7.log`, `verify -DskipTests`, JDK 21): BUILD SUCCESS with checkstyle, all seven.
- `verify-jdk21.log`: BUILD SUCCESS on Temurin 21.0.13.1, 8,093 tests, 0 failures, 682 skipped. That is 8,087 plus the
  6 new tests.
- `test-jdk25.log`: BUILD SUCCESS on Temurin 25.0.5.1, 110 tests in the five changed classes, 104 plus 6.
- Formatter (`format.log`): the same 7 reported files as in round 2. The counts are
  `ADDED_LINES_REFORMATTED_JAVA=10`, `..._UNAPPROVED=0` and `..._KOTLIN=0`.
- Qodana for JVM Community 2026.3, image pinned by digest. It ran the `scoped` script with `qodana.recommended` and
  diff-start `24867d5533`. Result: "Analysis results: 0 problem detected", exit 0.
- The Task 1 verify passed with one gate substitution (deviation 1). The Task 2 verify passed both after Task 2 and
  again after Task 3. The Task 3 verify passed, covering Vale, typos, editorconfig-checker, `checkUpstreamRecords` and
  `spotlessCheck`.

## Updated PR body (inside the fence, as committed)

The excerpts below show the changed paragraphs and item. The rest of the body is unchanged.

- Item 2: "- Java fields, and Kotlin properties without the Kotlin extension, with a public `getX()` or `x()` method,
  including inherited ones such as `Enum.name()`, which are now tagged with the value of that method."
- What changes, the added sentence: "It also reads a non-public tagged field directly when the strategies resolve only
  a public field of the same name that the tagged field hides, such as a field of a superclass or an interface
  constant, so such a field is never tagged with the hidden value."
- Strategy paragraph, the added sentence: "The simpler route, making the property accessible and checking for `null`,
  does not cover these cases: with the property made accessible, `kotlin-reflect` still returns the instance wrapping
  `null`, which a `null` check does not catch, and still fails for the private nested, file-private and generic
  superclass cases."
- #4995 paragraph: "This keeps the pull request self-contained, and the first commit credits the author of #4995 as a
  co-author."
- Formatting: "... rather than with the 4-space indentation of the project code style (`CONTRIBUTING.md`): spaces
  would either mix indentation ..."

The Target note now names `f8dabc6052` and `57de7086a5`. The Review round 3 paragraph sits between round 2 and the
Publication note. `REVIEW-BRIEF.md` is unchanged, because none of its statements became false.

## Deviations from Plan

1. **[Rule 3, gate shape] Task 1 verify, nested-class console line.**
   - The check `grep -F 'AnnotationBasedTagResolverTest$FieldAccessTests' green.log | grep -q 'Failures: 0, Errors: 0'`
     cannot match. Surefire 3.6.1 prints nested JUnit classes under the outer class on the console: the red log also
     shows only `... -- in org.axonframework.eventsourcing.eventstore.AnnotationBasedTagResolverTest`.
   - I replaced that one check with the same result taken from the run's surefire XML: `cap/green-nested.txt` holds
     `AnnotationBasedTagResolverTest$FieldAccessTests Tests run: 21, Failures: 0, Errors: 0` and
     `SUITE tests=50 failures=0 errors=0`. The console line `Tests run: 50, Failures: 0, Errors: 0, Skipped: 0 ... --
     in ...AnnotationBasedTagResolverTest` is also present in `green.log`.
   - Every other check of the Task 1 verify ran verbatim and passed. The variant script is
     `/private/tmp/claude-501/-Users-afanasyev-Development-axon5-dcb-courses/32960070-5d37-4c23-89fc-32eb799b25b4/scratchpad/ogg/verify-t1-xml.sh`.
2. **[Rule 3] Surefire parser restricted.** The copied `surefire_failures.py` now reads only
   `TEST-*AnnotationBasedTagResolverTest*.xml`, as the plan's action E says. The original read every report, and
   stale reports of earlier runs lie in that directory.
3. **[Rule 1] Raw type avoided.** The `instanceof` check uses `DirectlyAccessedProperty<?>` instead of the raw type,
   to stay clear of raw-type inspections. The behaviour is identical.
4. **Task 3 wording to meet the gate.** The first draft of the round-3 paragraph wrote "named-module condition". The
   gate needs the literal phrase "named module", so the paragraph now says "the condition ... for a named module" and
   "for a class in a named module". The facts did not change.
5. **Commit ledger file not written.** The sandbox refused writing `gsd-plan-head-before-...` into the worktree's git
   dir, because the command named a git path. The plan base `f07e0a0764` is known from the dispatch, and
   `git rev-list --count f07e0a0764..HEAD` measured 1.
6. **This repository's commit amended once, before any merge.** The first message had over-long body lines. The amend
   only re-wrapped it, and the content is the same.

## Flags for the orchestrator

- Round 3 found a major finding, so review round 4 by a fresh agent with the unchanged `REVIEW-BRIEF.md` comes next.
  After it come the control review, the final sync and the final review (ADR-0013 step 6). Step 7 only follows after
  the author approves the final diff and text.
- No GitHub write happened. The only `gh` calls were the four GETs above. The only network git commands were two
  `fetch upstream main` and two `ls-remote`.

## Self-Check: PASSED

- The branch head `57de7086a5` and all seven commits exist in the clone (`cap/shas.txt`). The `amend!` SHAs are
  reachable by SHA.
- The commit `f87063b509` exists on `worktree-agent-a4028ab51c95dcbce` and touches only the record.
- The evidence logs `red.log`, `green.log`, `probe-*.log`, `repro-*.log`, `commit-1..7.log`, `verify-jdk21.log`,
  `test-jdk25.log`, `format.log` and `qodana.log` exist under `/Users/afanasyev/.cache/af-5328/evidence/ogg/`.
