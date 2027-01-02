---
created: 2026-12-07T06:18:42.843Z
title: Re-enable Gradle lock file maintenance with a seven-day cooldown when Gradle lockfiles land
area: tooling
severity: minor
files:
  - renovate.json5
  - docs/adr/0046-seven-day-renovate-cooldown-and-its-exceptions.md
---

## Problem

Quick task 261207-hwp turned off Renovate lock file maintenance for the `gradle` manager (a `packageRule` with
`enabled: false`). Renovate 45 creates a lock file maintenance update for every Gradle build file, even though the
repository has no `gradle.lockfile`. Those updates share the `renovate/lock-file-maintenance` branch with the mise update.
A lock file maintenance update has no release timestamp, so with a minimum release age and the default
`minimumReleaseAgeBehaviour=timestamp-required`, `renovate/stability-days` stays pending forever. That kept PR #20
pending from 2026-11-23.

The same task moved the cooldown for mise lock file maintenance into mise itself (`minimum_release_age` in
`mise.toml`). Gradle has no release-age cooldown of its own, so lifting the minimum release age for Gradle lock file
maintenance would drop the cooldown of ADR-0046 for its locked versions.

## Solution

When Phase 6 introduces Gradle dependency locking (`gradle.lockfile`), decide how Gradle lock file maintenance keeps the
cooldown of ADR-0046 before turning it back on. Options to weigh: a separate branch or schedule for Gradle lock file
maintenance with a manual age review, or Renovate's `minimumReleaseAgePackageManagerSync` if it gains Gradle support.
Then remove the `enabled: false` rule, update the `renovate.json5` comments and ADR-0046, and confirm that
the first Gradle lock file maintenance PR reaches green `renovate/stability-days`.
