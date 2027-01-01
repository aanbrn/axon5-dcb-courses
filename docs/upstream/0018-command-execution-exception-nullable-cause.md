---
id: "UP-0018"
product: "axon"
product-version: "5.4.2"
status: "fixed-upstream"
workaround: true
upstream: ["https://github.com/AxonIQ/AxonFramework/issues/5350", "https://github.com/AxonIQ/AxonFramework/pull/5359"]
reported: "2026-11-29"
updated: "2027-01-01"
---

# UP-0018: The constructors of CommandExecutionException require a cause, although its base class accepts none

## Symptom

A command handler that wants to fail with a `CommandExecutionException` that carries details but no cause cannot do it
from Kotlin. Kotlin 2.4.21 treats `JSpecify` annotations strictly by default, as it has since
[Kotlin 2.1.0][kotlin-21], so passing `null` as the cause fails to compile without any compiler flag: the parameter is a
non-null `Throwable`. Java callers are unaffected, because `javac` ignores the annotations. This repository also sets
`-Xjspecify-annotations=strict` and `allWarningsAsErrors`, which changes nothing here. The base class
`HandlerExecutionException` accepts a nullable cause, so the restriction belongs to the subclass alone.

The impact here is the typed overload of [ADR-0024](../adr/0024-bounded-conflict-retry-and-typed-overload.md). It must
carry no cause, because the Axon Server connector copies the message of every cause into the error it sends to the
caller and classifies the error by the cause chain (T-03-10, see
[UP-0003](0003-remote-conflict-classification.md)). So the overload cannot be a `CommandExecutionException`. The
dispatcher still receives a `CommandExecutionException`, which the connector rebuilds from the error code and the
details, so a caller sees no difference.

Observed with Axon Framework 5.4.2.

## Minimal reproduction

```kotlin
class Overloaded : CommandExecutionException("Too busy", null, mapOf("attempts" to 2))
```

Compiled on 2026-11-29 with `kotlinc` 2.4.21 (JRE 25.0.5.1) on macOS against `axon-messaging` and `axon-common` 5.4.2
only, with no compiler flag, the call reports the error below. With `-Xjspecify-annotations=strict` the error is the
same. The same call compiles with `javac` 25.0.5.1, and a Kotlin class that extends `HandlerExecutionException` with a
`null` cause compiles against the same classpath.

```text
error: null cannot be a value of a non-null type 'Throwable'.
```

## Root cause

The package `org.axonframework.messaging.commandhandling` is `@NullMarked`
([line 20][package-info]), and all four constructors of `CommandExecutionException` declare `Throwable cause` without
`@Nullable` ([lines 36-101][command-exception]). The abstract base
`org.axonframework.messaging.core.HandlerExecutionException` declares `@Nullable Throwable cause` on every constructor
that takes one ([lines 70-135][handler-exception]), and its `getDetails` methods do not depend on a cause.

The sibling `QueryExecutionException` is inconsistent: its two-argument constructor declares `@Nullable Throwable cause`
([line 41][query-exception-nullable]), and `SimpleQueryBus` calls it with a literal `null`
([lines 229-230][simple-query-bus]), but the other three do not ([lines 53, 68 and 94][query-exception-plain]).

Before pull request #4251 none of the three classes annotated a cause (checked at `85b8852`, the parent of its squash
commit). Pull request #4251, titled `[#3816] Adopt JSpecify nullability annotations - Nullmarked` and squash-merged on
2026-03-05 as `fe22bc9`, marked the `commandhandling`, `queryhandling` and `core` packages `@NullMarked` and, in the
same change, added `@Nullable` to the cause of every `HandlerExecutionException` constructor of the time and of the
two-argument `QueryExecutionException` constructor, which `SimpleQueryBus` already called with `null`, but to no
`CommandExecutionException` constructor. Pull request #4867, titled "Support detail conversion for
`HandlerExecutionException`" and merged on 2026-08-05, annotated the `details` parameters and added a constructor with a
`Converter` to each of the three classes. It changed no existing cause, and its new constructors repeat the split
(nullable cause on the base class, non-null on both subclasses); its description names the aim that users throw a custom
`CommandExecutionException` or `QueryExecutionException` with domain-specific details from their handlers. The open
#5208 (for #4949, last updated on 2026-11-19) adds a constructor with a `VersionedType` to both subclasses, with a
non-null cause on `CommandExecutionException` and a nullable one on `QueryExecutionException`. No stated reason for the
difference was found in these pull requests or in #3816. The constructors are unchanged on `main` and on `axon-5.4.x` as
of 2026-11-29 (research).

The project's own material passes a `null` cause to `CommandExecutionException`: the reference-guide example
`InventoryAutomation.java` (lines 36 to 44 at `axon-5.4.2`) and `CommandExecutionExceptionTest` (line 38). Both compile
because `javac` ignores the annotations, and neither can be written that way in Kotlin (second independent review,
2026-11-29).

[package-info]: https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/messaging/src/main/java/org/axonframework/messaging/commandhandling/package-info.java#L20
[command-exception]: https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/messaging/src/main/java/org/axonframework/messaging/commandhandling/CommandExecutionException.java#L36-L101
[handler-exception]: https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/messaging/src/main/java/org/axonframework/messaging/core/HandlerExecutionException.java#L70-L135
[query-exception-nullable]: https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/messaging/src/main/java/org/axonframework/messaging/queryhandling/QueryExecutionException.java#L41
[query-exception-plain]: https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/messaging/src/main/java/org/axonframework/messaging/queryhandling/QueryExecutionException.java#L53-L94
[simple-query-bus]: https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/messaging/src/main/java/org/axonframework/messaging/queryhandling/SimpleQueryBus.java#L229-L230
[kotlin-21]: https://kotlinlang.org/docs/whatsnew21.html

## Workaround

`CommandOverloadedException` extends `HandlerExecutionException` and passes `null` as the cause, instead of extending
`CommandExecutionException`. Nothing on the handling side checks for `CommandExecutionException` by type, and the
dispatcher always receives a `CommandExecutionException` that the connector rebuilds, so the behaviour is the same.

- `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/CommandOverloadedException.kt`: the
  class carrying `UPSTREAM: UP-0018`.

## Removal criteria

An Axon Framework release in which the constructors of `CommandExecutionException` accept a nullable cause. The release
notes or the `@Nullable` annotations in the source of the class show it. 5.5.0-RC1 of 2026-12-31 is the first such
release and 5.4.4 is not one. By the author's decision, the workaround waits for the final 5.5.0.

## How to verify removal

Make `CommandOverloadedException` extend `CommandExecutionException` again, with a `null` cause, remove the marker, and
run
`mise x -- ./gradlew :command-service:test --tests '*ConflictRetryTest' :command-service:integrationTest --tests '*OverloadIntegrationTest'`.
The class compiles under the strict mode, the overload keeps no cause, and its details still read `CommandOverloaded`
after the Axon Server hop.

## Prior reports

The issue [AxonIQ/AxonFramework#5350](https://github.com/AxonIQ/AxonFramework/issues/5350) was published on 2026-11-29.
The record shows the research of that day into the history of the constructors (section Root cause), and step 2 of the
pull request gate states that on 2026-11-29 a search of `AxonIQ/AxonFramework` for issues and for open and draft pull
requests that touch `CommandExecutionException`, `QueryExecutionException` or `HandlerExecutionException` had the open
pull request #5208 as its only hit; #5208 adds a `VersionedType` constructor to both exception classes for #4949 and is
not a competing fix. The queries of that search are not recorded, nor is it recorded whether it ran before the issue was
posted. No search was recorded for the comment of 2026-11-30 in which the author accepted the maintainer's invitation.

The search of step 2 ran again on 2026-12-01, before any code was written (section Upstream issue draft, "Progress on
2026-12-01"). It listed the open pull requests of `AxonIQ/AxonFramework`, drafts included, with their changed files,
and used `gh search` for `CommandExecutionException`, `QueryExecutionException` and `HandlerExecutionException` in open
pull requests and issues and in those updated or closed since 2026-11-29. The only pull request that touches the three
classes is #5208 (open, not a draft, not merged, last updated on 2026-11-19). The text search also found the open pull
request #3944, which changes none of the three files. The issue hits were #5350 itself, #4949 (the issue of #5208) and
the unrelated #1415, and none of the three files changed upstream since 2026-11-29. The pull request
[AxonIQ/AxonFramework#5359](https://github.com/AxonIQ/AxonFramework/pull/5359) followed on 2026-12-01 and names #5208 in
its description.

## Upstream issue draft

Target: `AxonIQ/AxonFramework`, as an enhancement request that follows the four headings of the upstream template
`2_enhancement_request.md`, asks whether the non-null cause is intended and offers a pull request if a change is
wanted.

Status on 2026-11-29: published as AxonIQ/AxonFramework#5350 (<https://github.com/AxonIQ/AxonFramework/issues/5350>)
after the author approved the text below, which was posted verbatim after two independent reviews. The issue type
is not set, because maintainers set it when they triage the issue. The pull request gate below still applies.

Maintainer response on 2026-11-30
([comment](https://github.com/AxonIQ/AxonFramework/issues/5350#issuecomment-7275199819)): the discrepancy is
"simply something we missed out on", the `CommandExecutionException` "should definitely follow the same nullability
flow" as its parent `HandlerExecutionException`, and a pull request is welcome if the author is up for the fix. The
answer names `CommandExecutionException` only; it does not mention the `QueryExecutionException` constructors that the
issue also proposed to annotate.

Status on 2026-11-30, before the comment below was posted: AxonIQ/AxonFramework#5350 is open, with the labels "Priority 4: Would" and "Ideal for
Contribution", the milestone "Release 5.5.0" and no assignee, and the maintainer response above was its only comment.
Nobody has linked a pull request to it. #5208 is still open, not a draft and not merged. The record stays `reported`,
because the lifecycle of ADR-0013 and of the record template has no state for an invited pull request. Author decision
of 2026-11-30: accept the invitation and ask to be assigned in a short comment. The comment was drafted under the
heading at the end of this record and posted there on 2026-11-30, after an independent review and the author's approval
(see the heading of the draft).

Maintainer response on 2026-12-01
([comment](https://github.com/AxonIQ/AxonFramework/issues/5350#issuecomment-7305927572)): the issue is assigned to the
author. The team's reviews focus on the open priority 1 pull requests of this repository and of Axoniq Framework, so
contributions wait for a review, and #5208 is not expected to land before the author works on this issue. The answer
does not object to covering the `QueryExecutionException` constructors as well. Author decision of 2026-12-01: no reply
in the issue, because the comment asks nothing; the pull request is the next contribution. The record stays `reported`.

Gate (author decision of 2026-11-29): no fork, no branch and no pull request before a maintainer has answered the issue.
The non-null cause may be deliberate, because #4251, which brought the package-level `@NullMarked`, annotated the causes
of `HandlerExecutionException` and of one `QueryExecutionException` constructor as nullable in the same change but left
`CommandExecutionException` without it, and the open #5208 repeats that split (see Root cause). The answer decides
whether a pull request is wanted at all and what it changes, so the steps below start only after that answer.
The gate opened on 2026-11-30: the maintainer's answer invited a pull request, so the plan recorded below applies,
starting with step 1 in a later task, and the CLA of step 7 still comes before publication.

Recorded pull request plan, one item per step of the ADR-0013 amendment of 2026-11-27, which applies only once the gate
above has opened:

1. **Fork.** Starts only after the maintainer's answer asks for or accepts a pull request. Clone the fork outside this
   repository and base a new branch on the upstream `main`. Sync it with upstream before every verification run and
   before publication.
2. **Search first.** Search `AxonIQ/AxonFramework` again for issues and for open and draft pull requests that touch
   `CommandExecutionException`, `QueryExecutionException` or `HandlerExecutionException`. On 2026-11-29 the only hit was
   #5208, which adds a `VersionedType` constructor to both exception classes for #4949, with a non-null cause on
   `CommandExecutionException` and a nullable one on `QueryExecutionException`, and is not a competing fix. The
   maintainer does not expect #5208 to land first (2026-12-01), so the pull request covers the existing constructors;
   if #5208 does merge first, cover its new `CommandExecutionException` constructor too, as the comment of 2026-11-30
   promised. Keep the diff to the annotation lines.
3. **The change.** Add `@Nullable` to the `cause` parameter of every `CommandExecutionException` constructor and of
   every `QueryExecutionException` constructor that lacks it (four and three in 5.4.2), using the
   `org.jspecify.annotations.Nullable` imports that both files already have. There is no behaviour change, because the
   base class already handles a null cause. An annotation-only change has no test that fails without it, so the
   evidence is the Kotlin reproduction compiling after the change. The maintainer's answer names
   `CommandExecutionException` only. The `QueryExecutionException` constructors that lack the annotation stay in scope,
   as the issue proposed, and the reply draft says so, which gives the maintainers a chance to object before the pull
   request.
4. **Code style.** Run the IntelliJ command-line formatter in dry-run mode with `axon_code_style.xml` and a separate IDE
   configuration directory, and judge only the lines the change adds.
5. **Inspection.** Run Qodana JVM Community with the `qodana.recommended` profile in diff mode on a separate
   `git worktree` of the fork.
6. **Review rounds.** Run independent review rounds until none finds a major defect, then a control review of the whole
   branch. Finish with a final review after the last rebase that also checks the pull request text against the code.
7. **Publication.** Push, open the pull request and comment only after the author approves the final diff and text, and
   end the text with the footer. The CLA that the upstream `CONTRIBUTING.md` requires comes first. After a release that
   contains the change, run the How to verify removal steps above.

Title: Should the constructors of `CommandExecutionException` accept a missing cause, as those of `HandlerExecutionException` do?

````markdown
### Enhancement Description

Should the constructors of `CommandExecutionException` accept a `null` cause, as those of its base class
`HandlerExecutionException` do? A command handler that wants to fail with application-specific `details` and no cause
chain cannot do so through `CommandExecutionException` from Kotlin today.

### Current Behaviour

Axon Framework 5.4.2. The package `org.axonframework.messaging.commandhandling` is `@NullMarked`
([source](https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/messaging/src/main/java/org/axonframework/messaging/commandhandling/package-info.java#L20)),
and all four constructors of `CommandExecutionException` declare `Throwable cause` without `@Nullable`
([source](https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/messaging/src/main/java/org/axonframework/messaging/commandhandling/CommandExecutionException.java#L36-L101)).
`HandlerExecutionException` declares `@Nullable Throwable cause` on every constructor that takes one
([source](https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/messaging/src/main/java/org/axonframework/messaging/core/HandlerExecutionException.java#L70-L135)).
`QueryExecutionException` has it on its two-argument constructor
([source](https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/messaging/src/main/java/org/axonframework/messaging/queryhandling/QueryExecutionException.java#L41)),
which `SimpleQueryBus` calls with `null`
([source](https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/messaging/src/main/java/org/axonframework/messaging/queryhandling/SimpleQueryBus.java#L229-L230)),
but not on the other three
([source](https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/messaging/src/main/java/org/axonframework/messaging/queryhandling/QueryExecutionException.java#L53-L94)).

The `@NullMarked` packages and the first of these annotations came with #4251 (for #3816), which in the same change
added `@Nullable` to the `HandlerExecutionException` causes and to that one `QueryExecutionException` constructor.
#4867 later added the `@Internal` converter constructors with the same split, and the open #5208 continues it: its new
`CommandExecutionException` constructor takes a non-null cause, its new `QueryExecutionException` constructor a
nullable one. I could not find a stated reason for the difference.

Java callers are unaffected, since `javac` ignores the annotations. Kotlin 2.4.21 (JSpecify strict by default since
Kotlin 2.1), with `axon-messaging` and `axon-common` 5.4.2 on the classpath, rejects:

```kotlin
import org.axonframework.messaging.commandhandling.CommandExecutionException

class Overloaded : CommandExecutionException("Too busy", null, mapOf("attempts" to 2))
```

```text
error: null cannot be a value of a non-null type 'Throwable'.
```

The reference guide uses a `null` cause in exactly this situation
([example](https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/docs/reference-guide/modules/messaging-concepts/examples/messagingconcepts/exceptionhandling/details/InventoryAutomation.java#L36-L44)),
as does `CommandExecutionExceptionTest`
([source](https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/messaging/src/test/java/org/axonframework/messaging/commandhandling/CommandExecutionExceptionTest.java#L38)),
so that example cannot be written in Kotlin as shown.

### Wanted Behaviour

First, a question: is the non-null `cause` of these constructors intended?

If it is not, annotate the `cause` parameter of the `CommandExecutionException` constructors, and of the
`QueryExecutionException` constructors that lack it, with `@Nullable`. Annotations do not change constructor
descriptors, and widening a parameter to nullable breaks no Java or Kotlin caller, so the change is source and binary
compatible.

If it is intended, a Javadoc note on these constructors would tell handler authors that a cause is required, and the
reference-guide example above would need a cause.

I am happy to contribute a pull request if a change is wanted.

### Possible Workarounds

Pass a placeholder cause, or extend the abstract `HandlerExecutionException` directly, which accepts a `null` cause.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
````

### Comment draft for AxonIQ/AxonFramework#5350 (2026-11-30)

Target: a comment on AxonIQ/AxonFramework#5350 that answers the maintainer's invitation of 2026-11-30. Published as
https://github.com/AxonIQ/AxonFramework/issues/5350#issuecomment-7280459478 on 2026-11-30, after two independent
reviews and the author's approval, with each prose paragraph joined into one line; the posted body was read back and
matches the approved text.

Revised on 2026-11-30 after an independent review, which the author accepted in full. The draft now also says that the
pull request will cover the new `CommandExecutionException` constructor of the open #5208 should that pull request be
merged first.

Publication note: the draft is hand-wrapped like the rest of the record so that diffs stay small. GitHub renders every
single newline in a comment as a line break (`<br>`), so each prose paragraph is joined into one line when the comment is
posted, and the footer stays its own paragraph.

<!-- prettier-ignore -->
````markdown
I would be glad to provide the fix. The pull request will add `@Nullable` to the `cause` parameter of the
`CommandExecutionException` constructors and, as proposed in the issue, of the `QueryExecutionException` constructors
that lack it; please say so if you would rather keep it to `CommandExecutionException`. If #5208 lands first, I will
annotate its new `CommandExecutionException` constructor as well. Could you assign this issue to me?

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
````

### Pull request draft for AxonIQ/AxonFramework#5350 (2026-12-01)

Target: a pull request to `AxonIQ/AxonFramework` `main` (the milestone of #5350 is "Release 5.5.0") from the branch
`enhancement/5350/nullable-execution-exception-cause` of the author's fork, which is not pushed yet. The branch holds
one commit, `ca8f376338` "[#5350] Accept a null cause in command and query execution exceptions", on upstream `main`
at `24867d5533`, the state of the last sync on 2026-12-01.

Progress on 2026-12-01: the search of step 2 ran again before any code was written. The open pull requests of
`AxonIQ/AxonFramework`, drafts included, were listed with their changed files, and `gh search` looked for
`CommandExecutionException`, `QueryExecutionException` and `HandlerExecutionException` in open pull requests and issues
and in those updated or closed since 2026-11-29. The only pull request that touches the three classes is #5208, still
open, not a draft and not merged (last updated on 2026-11-19); its diff confirms a non-null cause on its new
`CommandExecutionException` constructor and a nullable one on its new `QueryExecutionException` constructor. The text
search also found the open #3944, which changes none of the three files. The issue hits were #5350 itself, #4949 (the
issue of #5208) and the unrelated #1415, and none of the three files changed upstream since 2026-11-29. The commit
adds `@Nullable` to the `cause` of the four `CommandExecutionException` constructors and the three
`QueryExecutionException` constructors that lacked it, seven changed lines and nothing else. A Kotlin file
with the reproduction line of this record and a call of each changed constructor with a `null` cause failed to compile
with `kotlinc` 2.4.21 against `axon-messaging` built from the base, with 8 occurrences of the error above, and compiled
against the branch, both without flags and with `-Xjspecify-annotations=strict`; the classpath came from the same
Maven reactor build, with no Axon Framework artifact from the local Maven repository. On the branch,
`./mvnw -pl messaging -am verify` passed on Temurin 21.0.13.1, with the `checkstyle` check in all five modules and
6,443 tests run without failure (625 skipped), and `CommandExecutionExceptionTest` and `QueryExecutionExceptionTest`
passed on Temurin 25.0.5.1. The IntelliJ IDEA 2026.3 command-line formatter with `axon_code_style.xml` and a separate
IDE configuration directory found both changed files formatted well. Qodana for JVM 2026.3 (Community, the image of
this repository's `qodana.yaml`) in diff mode against the base, with the `qodana.recommended` profile, on a separate
worktree of the fork reported 0 problems. The modules of `extensions/kotlin` compile with Kotlin 2.4.21 and no
`-Xjspecify-annotations` option, so `JSpecify` is strict there and the draft offers a Kotlin compile-time test. The
author's CLA with Axoniq is signed (author statement of 2026-12-01).
Review round 1 on 2026-12-01 (a full review by a fresh agent) found no major defect; its two wording nits on the second
paragraph and on the #5208 paragraph were applied, and its optional nit to name #5208 in the commit message was left
out because the commit does not depend on #5208.
The control review and the final review on 2026-12-01 (one fresh agent) found no major defect: upstream `main` was
still at `24867d5533`, the commit merged without conflict, #5208 was still the only pull request touching the three
classes, and every sentence of the body matched the code and the issue. That completed step 6.
Step 7 on 2026-12-01: after the author approved the final diff and text, the branch was pushed to the author's fork and
pull request #5359 (<https://github.com/AxonIQ/AxonFramework/pull/5359>) was opened against `main` from commit
`ca8f376338`, with each prose paragraph and list item joined into one line; the posted body was read back and matches
the approved text. Later on 2026-12-01 the author reversed the decision of the publication note below and had the
"Generated with Claude Code" line removed from the bodies of #5359 and #5338, because the ADR-0013 footer already says
the text was prepared with an AI coding agent; both bodies now end with that footer alone. The record stays
`reported`, because the lifecycle has no state for an open fix pull request.
Fixed upstream on 2026-12-02: a maintainer merged #5359 into `main` as merge commit `38ec72fd61`, in the milestone
"Release 5.5.0", which closed #5350. The record moves to `fixed-upstream`. The workaround and its marker stay until an
Axon Framework release contains the fix, as the removal criteria say; 5.4.2, the version this repository uses, does not.
#5208 was still open on that day, so the note of the body on its new `CommandExecutionException` constructor still
applies to it.

Publication note: the draft is hand-wrapped like the rest of the record. GitHub renders every single newline in a pull
request description as a line break (`<br>`), so each prose paragraph and each list item is joined into one line when
the pull request is opened, code blocks keep their lines, and the footer stays its own paragraph. Author decision of
2026-12-01: like the author's earlier pull request #5338, the body carries the line "Generated with Claude Code" with
its robot emoji and link as its own paragraph directly before the footer; it is the only non-ASCII line of the body.

Title: Accept a `null` cause in the `CommandExecutionException` and `QueryExecutionException` constructors

<!-- prettier-ignore -->
````markdown
Resolves #5350

This adds `@Nullable` to the `cause` parameter of the four `CommandExecutionException` constructors and of the three
`QueryExecutionException` constructors that lacked it. Both classes now accept a `null` cause like
`HandlerExecutionException`, to which each of these constructors delegates and which already declares its cause
`@Nullable`. Nothing else changes.

As described in the issue, Kotlin reads the JSpecify annotations of the `@NullMarked` packages strictly, so it rejected
a `null` cause for these constructors, while Java callers were unaffected because `javac` ignores the annotations.

Annotations do not change constructor descriptors, and widening a parameter to nullable breaks no Java or Kotlin
caller, so the change is source and binary compatible and changes no behaviour.

The three `QueryExecutionException` constructors are included as proposed in the issue, so that all four agree with
its two-argument constructor, which already declares the cause `@Nullable`. They are easy to drop if you would rather
keep this to `CommandExecutionException`.

#5208 adds a `CommandExecutionException` constructor whose cause is not annotated; its new `QueryExecutionException`
constructor already has `@Nullable`. If this pull request is merged first, the new `CommandExecutionException`
constructor in #5208 needs the same annotation; if #5208 lands first, I will add it here.

Verification:

- The Kotlin snippet from the issue, plus a call of each changed constructor with a `null` cause, compiles with Kotlin
  2.4.21 against `axon-messaging` built from this branch, with and without `-Xjspecify-annotations=strict`. On the base
  commit, the same file reports the error from the issue for the snippet and for each of the seven constructors.
- `./mvnw -pl messaging -am verify` passes on JDK 21, and `CommandExecutionExceptionTest` and
  `QueryExecutionExceptionTest` pass on JDK 25.

There is no new test: the change has no runtime behaviour, and the existing Java tests already pass a `null` cause. If
you would like a compile-time guard, I can add a test to `extensions/kotlin` that constructs both exceptions with a
`null` cause and would not compile without these annotations.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
````
