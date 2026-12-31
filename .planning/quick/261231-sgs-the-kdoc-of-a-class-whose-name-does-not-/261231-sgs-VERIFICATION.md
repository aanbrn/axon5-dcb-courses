---
phase: quick-261231-sgs
verified: 2026-12-31T14:54:27Z
status: passed
score: 7/7 must-haves verified
covered_files:
  - ".claude/CLAUDE.md"
  - ".planning/codebase/CONVENTIONS.md"
  - ".planning/quick/261231-sgs-the-kdoc-of-a-class-whose-name-does-not-/261231-sgs-PLAN.md"
  - ".planning/quick/261231-sgs-the-kdoc-of-a-class-whose-name-does-not-/261231-sgs-SUMMARY.md"
  - "backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfigurationEnhancer.kt"
  - "backend/serialization-jackson/src/test/kotlin/io/github/aanbrn/courses/serialization/JsonRoundTripTest.kt"
  - "docs/adr/0030-upstream-publication-after-reviews-and-approval.md"
covered_digest: "v4:sha256:ff26a3fa96be2b6aafb54b706eb934021e5c33ba772ae1a6713f7543b9e26224"
behavior_unverified: 0
overrides_applied: 0
re_verification:
  previous_status: gaps_found
  previous_score: 6/7
  gaps_closed:
    - "The KDoc of RecorderGuard says what happens without it"
  gaps_remaining: []
  regressions: []
---

# Quick task 261231-sgs: Verification Report

**Goal:** (1) the KDoc conventions hold one narrow rule, that the KDoc of a class says why it exists when its name does
not tell, and `.claude/CLAUDE.md` carries its first line; (2) the classes of the repository follow it, `RecorderGuard`
with a true reason and `CourseDraft` gone without a lost test; (3) ADR-0030 allows a habit of this repository in an
upstream project where it contradicts neither the rules nor the style there.

**Status:** passed. **Re-verification:** yes, after commits `d87c6c2a` and `be3917be`.

All three parts of the goal are done. The author has not seen the final texts yet. The plan lists that under "Steps of
the orchestrator", as a step before the merge, and this status does not stand in for it.

## Goal Achievement

| #   | Truth                                                                       | Status   | Evidence |
| --- | --------------------------------------------------------------------------- | -------- | -------- |
| 1   | The conventions ask a class why it exists when its name does not tell       | VERIFIED | `.planning/codebase/CONVENTIONS.md`, list "KDoc": one new bullet between the rules for a test class and for a decision model |
| 2   | The rule names the kinds of classes and excludes simple ones                | VERIFIED | Same bullet: workaround, precaution, adapter, wrapper, test fixture; `Created` needs nothing. `Created` and `AppendBarrier` have the KDoc that the bullet says |
| 3   | The first line stands in `.claude/CLAUDE.md` and is complete by itself      | VERIFIED | One added line; `scripts/lint.sh claude-md`: 7 sections equal what the generator writes |
| 4   | `RecorderGuard` says what happens without it; no start without a recorder   | VERIFIED | The KDoc agrees with every trial. See "The reason of RecorderGuard" |
| 5   | The JSON tests use `CreateCourse`; `CourseDraft` is gone; no test is lost   | VERIFIED | Same 33 test names before and after; `JsonRoundTripTest` 33 run, 0 failed, 0 skipped; no `CourseDraft` outside `.planning` |
| 6   | ADR-0030 allows such a habit and keeps the rules of the target first        | VERIFIED | The sentence stands in the paragraph on whose rules apply; `checkAdrs` passes |
| 7   | Each rule is written in one place and no live text contradicts it            | VERIFIED | See "Contradictions" |

**Score:** 7/7.

## The reason of RecorderGuard

The KDoc now says:

> Without it an application that builds no storage engine at start would start without a recorder, because the decision
> capture asks for the recorder only when the engine is first built.

The SUMMARY names the same condition: the guard matters only for an application that builds no storage engine at start.
Both are true. Two earlier versions of the sentence were too wide, the first of them in the wording that I had suggested.

The trials ran in copies of the lane outside the repository, removed afterwards. The guard registration was taken out in
all of them.

| Setup, guard removed, no recorder                               | Result |
| --------------------------------------------------------------- | ------ |
| Nothing registered                                              | starts |
| A query handler only                                            | starts |
| A command handler subscribed after start                        | starts, the subscription then fails for lack of a recorder |
| One plain command handler, no entity                            | fails at start |
| Plain configurer with the four slices                           | fails at start |
| Spring application, recorder bean removed (`componentTest`)     | fails at start, 13 of 13 tests |
| A subscribing event processor only                              | fails at start |
| A pooled streaming event processor only                         | fails at start |
| A subscribing event processor that reads its own event source   | fails at start |

Each failure is `ComponentNotFoundException` for `DecisionRecorder`. The Spring control run with the recorder kept
passes. The three setups that start build no storage engine at start, and every setup that fails builds it there. No code
of the service other than the capture and the guard asks for the recorder.

**For the author, not a gap.** The guard changes the outcome only for an application that builds no storage engine at
start. Such an application has no decision to capture there. Whether the guard is worth keeping is a separate question.
Removing it would also touch the test `an application without a decision recorder does not start` and the example in the
new conventions bullet.

No other live text repeats the old reason. The enhancer KDoc, `ARCHITECTURE.md`, `CLAUDE.md` and `CONVENTIONS.md` say
only that a missing recorder stops the start, which is true. The plan and `02-09-SUMMARY.md` hold the old reason as
records.

## A sample of classes of my own

The plan's table was left out. Read for the rule: `KotlinTagResolver`, `UuidGeneratorIdentifierFactory`,
`CommandOverloadedException`, `ConflictRetryingCommandBus`, `DecisionCaptureEngine`, `IdempotencyTagResolver`,
`IdempotencyMetadataProvider`, `AttemptCounter`, `CommandOutcomes`, `AppendBarrier`, `ArrivalBarrier`,
`CommandServiceFixture`, `CommandServiceTestApplication`, `TestIds`, `ClockedUuidV7Generator`, `IgnorableSamples`,
`LateVisibilityEngine`, `ScriptedBus`, `FakeDocker`, `GradleFixture`, `ClasspathProperty`, `PluginClasspath`,
`TestKitHome`, `MavenCentralMirrorSwitch`, `ExecutableOnPath`, `GitIgnoredPaths`, `ExcludedDirectories`,
`StaleSuppressionWork`, `CourseThenStudent`, `StudentThenCourse`, `Results`, `Flow`. I also skimmed the first lines of
the KDoc of the other classes of `backend/`, `tooling/` and `build-logic/`.

No further class breaks the rule. Each name tells the reason, or the KDoc, the enclosing class or the test names do.

## Contradictions

- KDoc rule: the other KDoc bullets of the conventions, `.github/CONTRIBUTING.md` and ADR-0029 do not speak against it.
  The first line of the rule stands only in its owner and in the generated copy.
- ADR-0030: the four upstream skills say that the rules of the target win on the terms of ADR-0030. That stays true,
  because the new sentence applies only where nothing contradicts. The style bullet of `contribute-to-axoniq` ("says
  what the class does and how it is used") does not forbid a sentence on why.

## Attributions

| Statement in the ADR-0030 note                                               | Verdict |
| ---------------------------------------------------------------------------- | ------- |
| The author said that some rules may be used in other projects when they do not contradict the rules there | True, matches the author's message |
| That the style of the target counts too comes from the agent                 | True, the message names rules only |
| The comment of `WithoutBoxMethod` was rewritten to say that it is a precaution | True: the pushed head `b87991de24` of AxonFramework#5387 says so, and the author's message speaks of the rewrite |
| It first said only what the class is, and the author asked whether a maintainer would see why it exists | True, as confirmed by the coordinating session, which has the chat. The author asked, translated: "Are our comments in the code enough for the reviewer to see why we added this class?", and the comment was rewritten after that. I did not see this message myself |

The conventions bullet carries no attribution. That the author proposed the rule, and that the narrow form and the
wording are the agent's, stands only in the plan, and nothing says otherwise.

## Review questions of ADR-0029, whole artifacts

| Artifact | 1 purpose | 2 one owner | 3 links | 4 name | 5 place |
| -------- | --------- | ----------- | ------- | ------ | ------- |
| `CONVENTIONS.md` | yes | new bullet yes; older bullets not audited one by one | yes | yes | yes |
| `.claude/CLAUDE.md` | yes | yes, generated copy | yes | yes | yes |
| `CommandServiceConfigurationEnhancer.kt` | no, older: it also holds `ConflictRetryExecutor` | yes | yes | yes | no, older: the same class belongs in `retry/`, pending todo of 2026-12-20 |
| `JsonRoundTripTest.kt` | yes | yes | yes | no, older: many of its tests check that bad input is refused, not a round trip | yes |
| ADR-0030 | yes | yes | yes | yes | yes |

Question 5, written lines: the change adds no class, no field that holds state and no helper. It removes `CourseDraft`.
Moved and added texts:

- Reason of `RecorderGuard`: compared the comment at the registration and the KDoc of the class. A reader of the class
  meets only the KDoc, and `ConflictRetryExecutor` beside it keeps its reason there too.
- KDoc rule: compared ADR-0035 and `detekt.yml` (form of KDoc only), `CONTRIBUTING.md` (one line for contributors) and
  the conventions, where the rules for KDoc content already stand and which every session loads through `CLAUDE.md`.
- Sentence on habits: compared the upstream skills (procedure) and the Working Rules of `CLAUDE.md`. ADR-0030 already
  decides whose rules apply.
- Tests: the three tests stay in their class, under their names.

## Checks run

On `32cc2cb6`, the content of the first verification:

| Command | Result |
| ------- | ------ |
| `gradlew :serialization-jackson:test checkAdrs architectureTest` | BUILD SUCCESSFUL, outputs from the cache |
| The same test tasks and `checkAdrs` with `--rerun` | `:serialization-jackson:test` 40 run, `architectureTest` 52, 79 and 21 run, 0 failed |
| `:command-service:test --rerun --tests '*DecisionCaptureTest'` | 6 run, 0 failed |
| `scripts/lint.sh claude-md` | passed, tree unchanged |

The later commits, up to `be3917be`, change a KDoc and the SUMMARY only. On them only the trials of the `RecorderGuard`
section are mine. The coordinating session reports that the checks of `:command-service`, `architectureTest`, the
coverage rules and `spotlessCheck` passed on this content, and that Qodana runs separately.

## Other findings

- **Info, answered.** The new sentence of ADR-0030 has no date beside it. The coordinating session keeps it as is,
  because the dated note in More Information names the event.
- **Info, older.** See the two "no" rows of the review questions.

## Human Verification Required

None for the goal. The plan's step before the merge stays with the coordinating session: show the author the bullet, the
KDoc of `RecorderGuard`, and the sentence and note of ADR-0030.

---

_Verified: 2026-12-31T14:54:27Z_
_Verifier: Claude (gsd-verifier)_
