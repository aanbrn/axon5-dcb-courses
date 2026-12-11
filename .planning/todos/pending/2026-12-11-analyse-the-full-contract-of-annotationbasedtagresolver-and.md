---
created: 2026-12-11T02:47:28.435Z
title: Analyse the full contract of AnnotationBasedTagResolver and raise its gray zones
area: docs
severity: major
files:
  - docs/upstream/0004-tag-resolver-value-classes.md
  - docs/upstream/0020-record-component-tag-resolved-twice.md
  - .planning/todos/pending/2026-12-11-bound-the-contract-of-every-upstream-fix-in-the-process-rule.md
---

## Problem

Gray zones of the core `AnnotationBasedTagResolver` surface one at a time as side effects of reviews: a record
component tagged twice (AxonIQ/AxonFramework#5372, fixed by #5392) and, on 2026-12-11, static members, which
`ReflectionUtils.fieldsOf` and `methodsOf` do not filter out and which core's tests do not cover. Issue #5372 was
narrow for that reason. Maintainers get a stream of separate questions instead of one picture, and the Kotlin resolver
(#5387, UP-0004) has no firm ground for its boundary rule "everything else behaves as core".

## Solution

Run as a quick task after quick task 261211-axc and before the todo "Bound the contract of every upstream fix in the
process rules", whose rule 4 (check core behaviour for intent before matching it) then gets a ready map.

1. Probe matrix at the upstream merge base: member kinds, inheritance and overriding, bridge and synthetic methods,
   value types, keys, failures, with Java and Kotlin payloads.
2. Classify each behaviour as intended (documented or tested in core, meaningful result), incidental or undefined.
3. Search existing issues and forum threads first (ADR-0013), then draft one short text for the maintainers: a table
   with one row per gray zone, its probe and the question "is this intended?", no defect claims, an offer to fix what
   they call unintended; details collapsed. Publication only after the author's approval.

Candidate gray zones, hypotheses until probed: static members (verified: read, untested); arrays, probably not expanded
like an `Iterable` and tagged with the array's `toString()`; `Optional` and other wrappers; nested collections and
`null` entries of a `Map`; methods overridden in a subclass and tagged in both; bridge methods; the default key of a
getter method versus a field; synthetic and private members, outer-instance fields of inner classes.

The static-member question stays in the comment on #5387 (it decides the companion support there now); the analysis
refers to it.
