---
created: 2026-12-22T14:15:54.592Z
title: Correct what UP-0006 and UP-0013 say about an Axon Server tracker
area: docs
severity: minor
files:
  - docs/upstream/0006-empty-platform-token.md:100
  - docs/upstream/0006-empty-platform-token.md:109
  - docs/upstream/0013-axon-server-dcb-context-flag.md:70
  - docs/upstream/0013-axon-server-dcb-context-flag.md:78
  - docs/upstream/0015-conflict-read-before-visibility.md (Prior reports, Upstream issue draft)
---

## Problem

UP-0006 and UP-0013 say that Axon Server has no public issue tracker. On 2026-12-22 (quick task 261222-qan)
`AxonIQ/axonserver-issues` was found public with issues switched on, but every one of its 27 issues is a dependency
vulnerability entry from one contributor and none is a report from a user, so the author chose the Axoniq forum for
UP-0015. The two records now state a fact that no longer holds as written.

## Solution

End state: both records say that the repository exists, that it holds no user reports (as checked on its date), and
that Axon Server problems are reported on the forum, citing the Prior reports of UP-0015 instead of restating the check
(ADR-0029). Proof: `./gradlew checkUpstreamRecords` and the lint steps for docs pass.
