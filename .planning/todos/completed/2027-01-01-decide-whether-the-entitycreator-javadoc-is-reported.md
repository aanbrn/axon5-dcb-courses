---
created: 2027-01-01T09:30:00.000Z
title: Decide whether the EntityCreator Javadoc is reported to AxonFramework
area: upstream
severity: minor
files:
  - docs/upstream/0014-entity-creator-without-events.md
completed: 2027-01-01
status: completed
---

## Problem

The Javadoc of `EntityCreator` says that a creator without a payload "will always initialize the entity, even if no
events are found in the stream". That is wrong since Axon Framework 5.3.0. UP-0014 proves it in its sections Minimal
reproduction and Root cause.

On 2027-01-01 the sentence was still in 5.4.4, in 5.5.0-RC1 and on `main`, and the searches in UP-0014 found no report
of it. AxonIQ/AxonFramework#5422 does not change it. Once a release contains #5422, UP-0014 closes, and nothing else
brings this finding back.

## Solution

The author decides whether it is reported, and how.

Recommendation: a short comment on #5422 while it is in review, because it already edits the guide page on the entity
creators. Once #5422 is merged or closed, a documentation issue instead. Follow `upstream-contribution` and
`contribute-to-axoniq`. When the author decides against a report, complete this todo with the reason.
