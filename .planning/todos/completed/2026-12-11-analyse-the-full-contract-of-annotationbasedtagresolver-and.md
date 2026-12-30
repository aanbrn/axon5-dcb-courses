---
created: 2026-12-11T02:47:28.435Z
title: Propose an explicit contract for AnnotationBasedTagResolver from an analysis of its gray zones
area: docs
severity: major
files:
  - docs/upstream/0004-tag-resolver-value-classes.md
  - docs/upstream/0020-record-component-tag-resolved-twice.md
  - docs/upstream/0032-tag-resolver-contract.md
  - .planning/todos/pending/2026-12-11-bound-the-contract-of-every-upstream-fix-in-the-process-rule.md
completed: 2026-12-30
status: completed
---

## Problem

The core `AnnotationBasedTagResolver` has no explicit contract. That only became a problem with
AxonIQ/AxonFramework#5328 and #5387 (UP-0004), where a second resolver has to repeat its behaviour: every incidental
behaviour of core then reads as a promise, and gray zones surface one at a time as side effects of reviews, such as
static members, which `ReflectionUtils.fieldsOf` and `methodsOf` do not filter out and which core's tests do not cover
(2026-12-11). Maintainers get a stream of separate questions instead of one picture, and the Kotlin resolver has no firm
ground for its boundary rule "supports nothing beyond core". #5372 and #5392 (UP-0020) are not about the contract: they
remove duplicate work for a tagged record component, whose tags were already correct.

Why the cases keep coming, as the author put it on 2026-12-11: without a contract, core accepts whatever JVM reflection
returns, which already admits exotic cases in Java (static members, an explicit record accessor with another value,
bridge methods, arrays or `Optional` as values). Kotlin puts a compiler between the source and the JVM, and each of its
features adds JVM members the user does not see (mangled value class getters, companion members placed in the class,
static methods of a value class payload, the boxed getter of `@JvmExposeBoxed`, `@JvmName`, interface default bridges),
so the set grows with every language feature and compiler version. The proposal is therefore descriptive: it asks the
maintainers to document and test the current behaviour of core so that it becomes a promise, and proposes nothing that
works today for removal or rejection, because users may rely on it and a breaking change is not acceptable in 5.x. Each
gray zone is an "is this intended?" question first, and any narrowing is the maintainers' decision alone (deprecation,
major version); if a list of member kinds is kept, everything outside it behaves as today, unspecified (author decision
of 2026-12-11).

## Solution

Run as a quick task after quick task 261211-axc and before the todo "Bound the contract of every upstream fix in the
process rules", whose rule 4 (check core behaviour for intent before matching it) then gets a ready map.

1. Probe matrix at the upstream merge base: member kinds, inheritance and overriding, bridge and synthetic methods,
   value types, keys, failures, with Java and Kotlin payloads.
2. Classify each behaviour as intended (documented or tested in core, meaningful result), incidental or undefined.
3. Search existing issues and forum threads first (ADR-0030), then draft one short proposal to the maintainers to
   write down the contract of `AnnotationBasedTagResolver` (which members it reads, how values become tags, which keys,
   what it rejects and how): the current behaviour as the draft contract, described and not narrowed, and a short list
   of the main gray zones, each with the question "is this intended?", no defect claims, and an offer to document and
   test the agreed contract; any narrowing (deprecation, major version) is the maintainers' to decide. Publication only
   after the author's approval.

The goal, as agreed with the author on 2026-12-11: the exotic cases that keep surfacing around #5387 all come from the
missing explicit contract of `AnnotationBasedTagResolver`, so the fix is to propose that contract, not to answer each
case. Until then, an exotic finding on #5387 is answered by its boundary rule (it supports nothing beyond core) and
points at this proposal, without a new change.

Publication, as agreed with the author on 2026-12-11: no comment on #5372, which is an optimization and not a contract
question, and nothing that could read as if #5392 were incomplete. By the author decision of 2026-12-11 the proposal
goes to a discussion topic on discuss.axoniq.io: a plain human post with a short list of the main gray zones as "is this
intended?" questions and an offer to document and test the agreed contract, published only after the fresh-agent and
Codex reviews and the author's approval.

Candidate gray zones, hypotheses until probed: a record whose explicitly declared accessor is tagged with the same key
as its component and returns another value gets both values (observed in UP-0020); static members (verified: read,
untested); the boxed getter that `@JvmExposeBoxed` adds to a value class property (verified on 2026-12-11: core tags the
property twice, once with the mangled key and the underlying value and once with the property name and the value class);
arrays, probably not expanded like an `Iterable` and tagged with the array's `toString()`; `Optional` and other
wrappers; nested collections and `null` entries of a `Map`; methods overridden in a subclass and tagged in both; bridge
methods; the default key of a getter method versus a field; synthetic and private members, outer-instance fields of
inner classes.

The static-member question stays in the comment on #5387 (it decides the companion support there now); the analysis
refers to it.

## Outcome (2026-12-11, steps 1 and 2)

Steps 1 and 2 were done by quick task 261211-slz. UP-0032 (`docs/upstream/0032-tag-resolver-contract.md`) holds the
probe matrix of 54 cases at `a43b1e85c1` on Temurin 21, two identical runs, and the classification of 30 behaviours: 11
intended, 11 incidental and 8 undefined, each with its evidence. The record follows the descriptive framing of
2026-12-11: its analysis states facts only, and its section Upstream issue draft holds the target, a discussion topic on
discuss.axoniq.io, the framing (document and test the current behaviour, nothing proposed for removal or rejection) and
one "is this intended?" question per gray zone. What remains is step 3: the draft of the post, the fresh-agent and Codex
reviews and the author's approval. The todo stays pending until then.

## Waiting for the answer (2026-12-18)

Step 3 was published on 2026-12-11 as forum topic 6865. Quick task 261218-k0p prepared a reply to its only answer
that invites the Axon Framework team to the topic without pressing, because the review of #5387 raised some of its
cases. #5387 does not wait for the topic: it goes to the `protected` hook in core once smcvb agrees, which keeps the
reflection behaviour in one place, core (author decision of 2026-12-18; UP-0004 Next steps). This todo comes back when
the team answers in topic 6865: then follow the agreed contract in the documentation and tests of both resolvers
(UP-0032).

## Answered (2026-12-21)

The team answered in topic 6865 on 2026-12-21. `docs/upstream/0032-tag-resolver-contract.md` (UP-0032) records the
answer and the reply.

## Published (2026-12-28)

The issues #5432 to #5436 and the pull request AxonIQ/AxonFramework#5437 are published, and UP-0032 records them. The
table "Waits on outside people" of `.planning/notes/2026-12-20-full-work-plan-to-phase-4.md` says what brings this todo
back.

## The docs are merged (2026-12-29)

AxonIQ/AxonFramework#5437 is merged, and `smcvb` fixes the five issues in AxonIQ/AxonFramework#5439, so no fix is left
for this project (UP-0032). The todo stays pending until #5439 is merged and #5387 has taken it in (UP-0004), because
only then do both resolvers follow the agreed contract.

## Closed (2026-12-30)

Closed in quick task 261230-kre. AxonIQ/AxonFramework#5439 was merged on 2026-12-29, and #5387 took it in on the same
day (UP-0032, UP-0004), so core and the Kotlin resolver of #5387 follow the agreed contract. The release with it is a
row of the table "Waits on outside people" of `.planning/notes/2026-12-20-full-work-plan-to-phase-4.md`.
