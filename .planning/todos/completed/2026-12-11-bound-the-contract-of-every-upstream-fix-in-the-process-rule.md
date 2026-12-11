---
created: 2026-12-11T02:06:05.753Z
title: Bound the contract of every upstream fix in the process rules
area: tooling
severity: major
files:
  - docs/adr/0013-upstream-records-and-workaround-markers.md
  - .claude/skills/upstream-contribution/SKILL.md:51
  - docs/upstream/0004-tag-resolver-value-classes.md:1193-1197
  - .planning/quick/261210-sdr-review-upstream-pr-5387-on-its-own-merit/FINDINGS.md:63
completed: 2026-12-11
status: completed
---

## Problem

An upstream fix keeps drifting into ever more exotic cases because its contract is stated as a list of what is
supported, with nothing saying what holds for everything else. Each new edge case found by a reviewer then reads as a
broken promise. The UP-0004 Kotlin tag resolver shows the drift: the author narrowed its contract on 2026-12-08 (remove
exotic cases, fix the typical ones, reject the rest, including companion object properties); on 2026-12-10 the merit
review of AxonIQ/AxonFramework#5387 triaged F-05 as "keep the rejection, it is the contract", yet the session's
recommended bundle carried option b (support companion object members) without saying that it widened the contract,
and the author accepted the bundle; on 2026-12-11 a local CodeRabbit question about payloads that are themselves value
classes reopened the stream of Kotlin edge cases. The skill already says "Prefer parity with core and documented
limitations over exotic cases", but nothing in the process forces its use.

## Solution

Start right after quick task 261211-axc, as a quick task that amends ADR-0013 and the upstream-contribution skill:

1. Every UP record of an upstream fix holds an explicit "Contract" section: what the fix does differently from core,
   and the boundary rule "everything else behaves as core", plus any rejection where core would give a silent wrong
   result.
2. Every review finding on an upstream fix is triaged against that contract first, with an "inside contract?" column
   in the findings table. A finding outside the boundary is answered by documentation under the boundary rule, never by
   code.
3. Widening the contract is a separate author decision: the approval message lists such an item on its own, marked
   "widens the contract", and never puts it in a recommended bundle.
4. "Behaves as core" means the fix promises nothing beyond core, not that it copies every behaviour of core. Where the
   fix has its own code path, a behaviour of core is first checked for intent: its documentation, its tests and whether
   its result makes sense. Intended behaviour is matched; incidental behaviour is neither copied nor counted as a
   missing parity. Such a questionable behaviour of core is raised with the maintainers as a question, after the
   author's approval, instead of being copied silently, since they may not know about it.

Also add a "Contract" section to UP-0004 that records the support of companion object members (commit `3b2ab8b047` of
#5387) as a deliberate widening confirmed by the author on 2026-12-11, and the boundary sentence added to the guide and
the KDoc by `f7814d5629` (formerly `18594a5815`). The reason recorded for the companion support is consistency inside
the contract, not parity: without it, a payload with a companion member is tagged while it has no value class property
(it is handed to core) and fails once one is added (it takes the resolver's own path).

Candidate question for the maintainers under rule 4, to be decided by the author: `AnnotationBasedTagResolver` reads
static members, because `ReflectionUtils.fieldsOf` and `methodsOf` do not filter them out, and its tests cover no
static member (checked at `a43b1e85c1` on 2026-12-11). Whether tags on static members, which have one value for every
event of the type and in Kotlin come from companion object members placed in the outer class, are intended is unknown.

## Outcome (2026-12-11)

Done by quick task 261211-q1r.

- Rules 1 to 4 landed in the ADR-0013 amendment of 2026-12-11 (its first four bullets: Contract of a fix, Triage
  against the contract, Widening the contract, Behaves as core), in the section Contract of
  `docs/templates/upstream-record.md` and in the working steps of the upstream-contribution skill.
- UP-0004 has its section Contract, with the companion widening of `3b2ab8b047`, marked `widens the contract`, and the
  boundary of `f2ec1bb865`, which replaced `f7814d5629` (formerly `18594a5815`) before publication.
- The other open fix pull requests (UP-0001, UP-0020, UP-0022 and UP-0025) get their section Contract under the
  transition rule of the amendment.
- The candidate question for the maintainers was already published before this task, as comment 7609591810 on #5387 on
  2026-12-11, and UP-0004 records it, so this part was already done and nothing went upstream.
- Overlap with the pending todo on an explicit contract for `AnnotationBasedTagResolver`: that todo proposes the
  contract of core itself (probe matrix, classification, one proposal to the maintainers) and gives rule 4 a ready map.
  It stays pending and unchanged, and its `files:` list still names this todo's pending path.
