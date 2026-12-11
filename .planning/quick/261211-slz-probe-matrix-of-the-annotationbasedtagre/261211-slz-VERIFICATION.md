---
phase: quick-261211-slz
verified: 2026-12-11T15:30:00Z
status: passed
score: 8/8 must-haves verified
covered_files:
  - .planning/quick/261211-slz-probe-matrix-of-the-annotationbasedtagre/261211-slz-PLAN.md
  - .planning/quick/261211-slz-probe-matrix-of-the-annotationbasedtagre/261211-slz-SUMMARY.md
  - .planning/todos/pending/2026-12-11-analyse-the-full-contract-of-annotationbasedtagresolver-and.md
  - docs/upstream/0032-tag-resolver-contract.md
covered_digest: "v4:sha256:f415dae8eef05aeac9275763f10d7b8c6019fe9abf960346219190b5180f90fe"
behavior_unverified: 0
overrides_applied: 0
---

# Quick Task 261211-slz: Verification Report

**Goal:** Probe matrix of the `AnnotationBasedTagResolver` gray zones at `a43b1e85c1`, classification (intended, incidental, undefined) with evidence, record UP-0032 in the descriptive framing, todo amended and not closed, forum post not drafted.
**Verified:** 2026-12-11
**Status:** passed (with two non-blocking warnings on classification judgment)
**Re-verification:** No, initial verification

## Observable Truths

| #   | Truth                                                                                                          | Status     | Evidence                                                                                                                                                                                                                                                                                              |
| --- | -------------------------------------------------------------------------------------------------------------- | ---------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| 1   | 54-case probe at the merge base on Temurin 21, twice, identical output, evidence kept outside the repo          | VERIFIED   | `cases-2.txt` has 54 `CASE` lines, `cmp cases-2.txt cases-3.txt` is equal, `mvn-2.log` starts `HEAD=a43b1e85c1...` and ends `exit 0`, `Java version: 21.0.13.1`. Merge base re-derived: `git merge-base upstream/main origin/enhancement/5328/kotlin-tag-resolver` = `a43b1e85c1...`.            |
| 2   | UP-0032 is a valid record with the required sections, none of the forbidden ones                                | VERIFIED   | Front matter `UP-0032`, `axon`, `5.5.0-SNAPSHOT` (matches `<revision>` of root pom at the SHA), `open`, `workaround: false`. Sections: Symptom to How to verify removal, Prior reports, Upstream issue draft; no Contract, no CodeRabbit section. `checkUpstreamRecords` passes. No `UPSTREAM(UP-0032` marker anywhere. |
| 3   | Matrix holds one row per case with verbatim observations; classification covers every case with D-06 classes   | VERIFIED   | A script compared field 2 (observed) and field 6 (members) of each of the 54 `cases-2.txt` lines with its matrix row: 0 mismatches. Classification has 30 behaviours (11 intended, 11 incidental, 8 undefined, matches the SUMMARY), every one of the 54 case IDs appears in at least one row.        |
| 4   | Descriptive framing: nothing proposed for removal or rejection, no closed list, narrowing only by maintainers   | VERIFIED   | grep for reject, remov, forbid, disallow, deprecat, closed list, enumerat: every hit is an exception message, the section names "Removal criteria"/"How to verify removal", a description of `Tag` rejecting null, #4735's own proposal, or the framing paragraph that says nothing is proposed for removal. The analysis states facts only; the 19 "is this intended?" questions sit in Upstream issue draft. 19 non-intended rows equal 19 questions (static-members refers to comment 7609591810). |
| 5   | Drift check, Prior reports, publication target, forum post not drafted                                          | VERIFIED   | Drift paragraph dated 2026-12-11 with the commit per file; Prior reports lists queries and counts, refers to comment 7609591810 without re-asking; target is a discussion topic on discuss.axoniq.io; status line "not drafted yet". Independent GET re-run: `AnnotationBasedTagResolver` 12 hits, `EventTag` 36 hits, `EventTag override` 1 hit (#5372), #4735 title and state as stated, forum search for `AnnotationBasedTagResolver` 0 topics. |
| 6   | Todo stays pending with framing, forum target, `files:` entry and Outcome section                               | VERIFIED   | File is still under `todos/pending/`; Problem and Solution carry the descriptive framing; publication paragraph names the forum topic; `files:` lists `0032-tag-resolver-contract.md`; `## Outcome` names 261211-slz, UP-0032 and `a43b1e85c1`.                                                       |
| 7   | Clone ends unchanged; nothing but read-only upstream requests                                                   | VERIFIED   | Fresh `fp.sh` fingerprint of the clone equals `fp-before.txt` byte for byte (also equals `fp-after.txt`); `worktree list` has no `probe-slz`, no prunable entry; `/Users/afanasyev/.cache/af-5328/probe-slz` is gone; `git status --porcelain` of the clone is empty. The SUMMARY lists only GET and read-only GraphQL calls; no ref or probe file exists in the clone. |
| 8   | Gates: `checkUpstreamRecords spotlessCheck`, `scripts/lint.sh`, no local paths, no code/Gradle/governed change  | VERIFIED   | `mise x -- ./gradlew checkUpstreamRecords spotlessCheck --console=plain`: BUILD SUCCESSFUL. `mise x -- scripts/lint.sh`: 11 steps, 11 passed, 0 failed (shell-tests 70 passed). grep for `/Users/`, `afanasyev`, `.cache`, `scratchpad`, `/tmp/` in the record and the todo: no hit. `git diff cc2eb558 HEAD --stat` shows only the record and the todo. |

**Score:** 8/8 truths verified

## Spot-checks against the code at `a43b1e85c1`

Read with `git show a43b1e85c1:<path>` (read-only). Line ranges of the permalinks `resolver-javadoc` (43-90), `resolver-resolve` (103-114), `resolver-members` (116-129), `resolver-values` (141-189), `resolver-blank-key` (191-193), `resolver-valid-method` (195-209), `resolver-name` (211-233), `event-tag-*`, `guide-tagging` (212-254), `tag-record`, `reflection-*` (222-253, 273-305, 367-372, 448-457) and the test ranges all match the code and cover the symbol they cite. All permalinks use the full 40-character SHA. Test names cited (`shouldResolveTagsFromRecord`, `shouldResolveTagsFromFieldsAndMethods`, `shouldHandleComplexTypes`, `shouldCreateTagsFromCollection`, `shouldSkipTagsWithNullValue`, `shouldUseMapKeysWhenNoAnnotationKeyProvided`, `shouldHandleNullKeysAndValues`, `shouldThrowExceptionForVoidMethod`, `shouldThrowExceptionForMethodWithParameters`, `shouldStripGetPartFromGetterMethods`, `shouldResolveAllFieldsAndMethodsRegardlessOfVisibility`) exist in `AnnotationBasedTagResolverTest`.

Independent re-run: I wrote my own small Java probe (own payload classes, scratch directory outside the clone and its worktrees) and ran it on Temurin 21 against the already compiled classes of the existing worktree `base-wt` at the same SHA (read-only, nothing written there). 15 rows were reproduced exactly:

| Case | My run                                                            | Matrix                                  |
| ---- | ----------------------------------------------------------------- | --------------------------------------- |
| A5   | `[get=g, getaway=w, uRL=u]`                                       | same                                    |
| A8   | `[id=i]`                                                          | same                                    |
| B1   | `[KIND=k]`                                                        | same                                    |
| B3   | `[RED=RED]` for payload `GREEN`                                   | same                                    |
| G5   | `[k2=v2]`                                                         | same                                    |
| G6   | `[m=v0, m=v2]`                                                    | same                                    |
| G8   | `TagResolutionException`, cause "A Tag's value cannot be null"    | same                                    |
| G2   | `[o1=Optional[x], o2=Optional.empty]`                             | same                                    |
| E3   | `[a=sub, b=sub]`, calls=2                                         | same                                    |
| F2   | `[id=impl]`, calls=3                                              | same                                    |
| E4   | `[id=base, id=sub]`                                               | same                                    |
| G9   | `[id=]`                                                           | same                                    |
| F4   | `[own=o]`                                                         | same                                    |
| G1   | array text with identity hash code                                | same shape                              |
| D2   | `[courseId=C-1, courseId=c-1]`, calls=1                           | same                                    |

The 54-row comparison of `cases-2.txt` with the record (0 mismatches) covers the Kotlin rows, which I did not re-run (Kotlin 2.5 module build not repeated; the `javap` evidence is kept with the other evidence).

## Intended classifications and their evidence

Eleven rows are classified intended; each cites a Javadoc sentence, a guide section or a core test that exists at the SHA (verified above): field-and-method-tags, default-keys, invalid-tag-methods, private-members, record-components, interface-default-methods, nested-collections, null-elements-and-entries, use-site-targets, jvm-name, value-class-payload-members.

## Warnings (non-blocking)

1. `interface-default-methods` (intended) rests on `PersonEvent` in the integration tests (a default method with `@EventTag`, `PersonEvent.java` lines 22-29 verified). It is implicit coverage: no core unit test names the behaviour. It meets the plan's evidence sources (a test outside `extensions/` that names `EventTag`) but is weaker than a direct test.
2. `value-class-payload-members` (K10, intended) applies the Javadoc rule "no parameters" mechanically to a compiler-generated static method (`getUpper-impl(String)`). D-06 rule 1 asks for a meaningful result; a failed resolution for a property that has no parameter in the Kotlin source is arguably a gray zone, and it has no "is this intended?" question in the draft. The classification is defensible as written and does not touch any claim of the goal; the maintainers' review of the post draft (step 3) is the place to reconsider it.

## Anti-patterns

No debt markers (TBD, FIXME, XXX) in the two changed files. No stub content: the record is complete and verified against the code.

## Gaps Summary

None. The goal is achieved: the matrix and classification exist, are accurate against the code at the SHA, the framing is descriptive, the todo is amended and still pending, the forum post is not drafted, and the clone is byte-identical to its state before the task.

---

_Verified: 2026-12-11_
_Verifier: Claude (gsd-verifier)_
