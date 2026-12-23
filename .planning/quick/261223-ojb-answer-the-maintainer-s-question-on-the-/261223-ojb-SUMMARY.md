---
phase: quick-261223-ojb
plan: 01
status: complete
completed: 2026-12-24
---

# Quick task 261223-ojb: the answer to the question of smcvb on the opt-in issue

All three tasks are done. At the author's decision, the title and the body of AxonIQ/AxonFramework#5421 were replaced
and one comment answers `smcvb`, after three more review rounds; see the second deviation below.

## Decisions as executed

- D-01: the probe worktree of the clone on the local branch `local/5421-reply-samples` at commit `2fc8151f90`, on top of
  the published head `241723f188` of #5387, with `AnnotationBasedEventCriteriaResolver` taken whole from `50db4a25e3`.
  Never pushed; the branch of #5387 and every other branch and worktree of the clone are unchanged.
- D-02: three sample files and `ReplySamples5421ProbeTest` with ten cases. Every hypothesis held. The `@TargetEntityId`
  way cannot load an entity registered with `DwellingId` (`MissingRepositoryException` for a `String` id), so the
  `*-target` cases register the entity with `String` and the `*-idproperty` cases with `DwellingId`. The injected entity
  is nullable (`Dwelling?`), as in the probes of MateuszNaKodach: a non-null parameter fails with
  `EntityNotFoundException` before the first event.
- D-03: the run of record with the Kotlin daemon off left no process; a short run without `-am` was discarded because it
  took `eventsourcing` from the local Maven repository without the probe change.
- D-04: the UP-0004 section, with the heading `### Question of `smcvb` on ...`: Vale rejects the bare login, so the
  heading and the gates of the plan put it in a code span (deviation, Rule 3).
- D-05 to D-09: the reply, two review rounds, the GET-only reads and the publication plan, as the record section shows.

## Result lines of the run of record

```text
REPLY| core-plain-target | entity id type String
REPLY| core-plain-target | stored tag dwellingId=xyz | 1
REPLY| core-plain-target | build xyz twice | ACCEPTED REJECTED
REPLY| today-criteria-idproperty | entity id type DwellingId
REPLY| today-criteria-idproperty | stored tag dwellingId=DwellingId(raw=xyz) | 1
REPLY| today-criteria-idproperty | build xyz twice | ACCEPTED REJECTED
REPLY| wanted-plain-target | entity id type String
REPLY| wanted-plain-target | stored tag dwellingId=xyz | 1
REPLY| wanted-plain-target | build xyz twice | ACCEPTED REJECTED
REPLY| core-plain-idproperty | entity id type DwellingId
REPLY| core-plain-idproperty | stored tag dwellingId=xyz | 2
REPLY| core-plain-idproperty | build xyz twice | ACCEPTED ACCEPTED
REPLY| today-plain-target | entity id type String
REPLY| today-plain-target | stored tag dwellingId=DwellingId(raw=xyz) | 2
REPLY| today-plain-target | build xyz twice | ACCEPTED ACCEPTED
REPLY| today-tostring-idproperty | entity id type DwellingId
REPLY| today-tostring-idproperty | stored tag dwellingId=xyz | 1
REPLY| today-tostring-idproperty | build xyz twice | ACCEPTED REJECTED
REPLY| wanted-plain-idproperty | entity id type DwellingId
REPLY| wanted-plain-idproperty | stored tag dwellingId=xyz | 1
REPLY| wanted-plain-idproperty | build xyz twice | ACCEPTED REJECTED
REPLY| today-plain-idproperty | entity id type DwellingId
REPLY| today-plain-idproperty | stored tag dwellingId=DwellingId(raw=xyz) | 1
REPLY| today-plain-idproperty | build xyz twice | ACCEPTED REJECTED
REPLY| today-criteria-target | entity id type String
REPLY| today-criteria-target | stored tag dwellingId=DwellingId(raw=xyz) | 1
REPLY| today-criteria-target | build xyz twice | ACCEPTED REJECTED
REPLY| today-tostring-target | entity id type String
REPLY| today-tostring-target | stored tag dwellingId=xyz | 1
REPLY| today-tostring-target | build xyz twice | ACCEPTED REJECTED
```

## Searches

- 11:28Z: REST issue search (issues and pull requests updated since 2026-12-22, five queries), the files of the six pull
  requests updated since then, the Axoniq forum with a control, the discussions page (no results for the control either,
  so it shows nothing). Found only #5421, #5387, #5392 and #5411 (closed, unrelated). No competing report or change.
- 13:23Z: #5421 unchanged (one comment, the question); #5302, the only pull request updated since, changes no tagging.

## Review findings

Both rounds are in the record section with their dispositions. Round 1: Opus fact (5 findings, all fixed), Codex fact
(5: 3 fixed, 2 declined), Claude reader and Codex reader (fixed: what the opt-in does, the "#5421 builds on it"
sentence, why `@TargetEntityId` yields a `String`, the registrations; declined: cutting the origin, the mention and the
disclosure). Round 2 (fact passes only, the HIGH fix of round 1 rewrote the order): Opus found no wrong fact and two
clarity points, Codex one wording point rated HIGH; all fixed in place without a third round.

## For the author

- Caveat: the "wanted" cases emulate the opt-in with core's tag resolver and an unboxing in the default criteria; the
  reply describes the wanted behaviour and names no API.
- Process note: after the second Opus pass the hygiene check counted two new Kotlin daemons (pids 46902 and 53778, both
  started at 20:20 local time). They belong to Gradle (Kotlin daemon client 2.4.21 from the Gradle cache), from the build
  of another lane; the Opus pass ran no code. They were left running, as agreed. The clone part of the check passed.

## Verification

- Task 1 verify block: ALL GATES PASSED.
- Task 2 structure gates (parts 1 and 2): passed after each draft change.
- Full Task 2 verify block: ALL GATES PASSED (full lint: 18 of 18 steps passed).

## Deviation at the author's review

The author found the reviewed reply hard to follow and chose the short form: the comparison of today and the wanted
state, two Kotlin blocks, no registrations, no `idProperty`, no criteria. The three gates that demanded the removed
parts (`reply-shows-the-criteria-builder-remedy`, `id-types-in-the-result-lines`, `reply-states-the-id-type-*`) were
removed from the plan and the verify scripts at that decision; every other gate is unchanged.

## Second deviation: the rewrite of the issue

The short reply was never posted. Working it out with the author showed that the problem behind #5421 had not been
stated (one rule for value-class ids with and without their own `toString()`) and that `@TargetEntityId` belongs to
AxonIQ/AxonFramework#3761 (UP-0005), which `smcvb` opened. At the author's decision on 2026-12-23 and 2026-12-24 the
publication grew from one comment to a new title, a new body and one comment; the texts went through three review
rounds with the Opus and Codex fact passes and both reader passes, and the probes `TargetEntityIdProbeTest`,
`CourseIdReviewProbeTest`, `OwnToStringProbeTest`, `OwnToStringMetadataProbeTest` (clone, never pushed) and a standalone
`kotlin-metadata-jvm` probe in the scratchpad. UP-0004, section `### Rewrite of AxonIQ/AxonFramework#5421 and the reply
to smcvb (2026-12-24)`, holds the texts, the facts, the findings with their dispositions and the publication plan. The
gates of the plan were written for the reply alone and were not rerun on the new texts; the record is checked by
`checkUpstreamRecords`, `spotlessCheck` and the lint.

## Publication

- `gh issue edit 5421 --repo AxonIQ/AxonFramework --title ... --body-file ...` and
  `gh issue comment 5421 --repo AxonIQ/AxonFramework --body-file ...`, approved by the author on 2026-12-24.
- The comment is [8002265251](https://github.com/AxonIQ/AxonFramework/issues/5421#issuecomment-8002265251), posted at
  17:31:29Z on 2026-12-23 (UTC).
- Read-back with GET: the title, the body and the comment equal the approved files; the issue keeps the label
  `Status: Information Required` and has two comments.
