---
created: 2026-12-11T02:47:28.435Z
title: Propose an explicit contract for AnnotationBasedTagResolver from an analysis of its gray zones
area: docs
severity: major
files:
  - docs/upstream/0004-tag-resolver-value-classes.md
  - docs/upstream/0020-record-component-tag-resolved-twice.md
  - .planning/todos/pending/2026-12-11-bound-the-contract-of-every-upstream-fix-in-the-process-rule.md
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
so the set grows with every language feature and compiler version. The proposal should therefore define the contract
as a closed list of supported member kinds (a field, a method without parameters that returns a value, a record
component, ...) with one rule for everything else, not as "whatever reflection finds", so that new language features
do not widen it by themselves.

## Solution

Run as a quick task after quick task 261211-axc and before the todo "Bound the contract of every upstream fix in the
process rules", whose rule 4 (check core behaviour for intent before matching it) then gets a ready map.

1. Probe matrix at the upstream merge base: member kinds, inheritance and overriding, bridge and synthetic methods,
   value types, keys, failures, with Java and Kotlin payloads.
2. Classify each behaviour as intended (documented or tested in core, meaningful result), incidental or undefined.
3. Search existing issues and forum threads first (ADR-0013), then draft one short proposal to the maintainers to
   write down the contract of `AnnotationBasedTagResolver` (which members it reads, how values become tags, which keys,
   what it rejects and how): the intended behaviour as the draft contract, and a table with one row per gray zone, its
   probe and the question "is this intended?", no defect claims, an offer to document and test the agreed contract
   and to fix what they call unintended; details collapsed. Publication only after the author's approval.

The goal, as agreed with the author on 2026-12-11: the exotic cases that keep surfacing around #5387 all come from the
missing explicit contract of `AnnotationBasedTagResolver`, so the fix is to propose that contract, not to answer each
case. Until then, an exotic finding on #5387 is answered by its boundary rule (it supports nothing beyond core) and
points at this proposal, without a new change.

Publication, as agreed with the author on 2026-12-11: no comment on #5372, which is an optimization and not a contract
question, and nothing that could read as if #5392 were incomplete. Check `CONTRIBUTING` first for where AxonIQ wants
larger proposals (issue, forum or Discussions). Open one issue with the proposal, motivated by #5328 and #5387; offer to
move to the forum if the maintainers prefer a discussion there.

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
