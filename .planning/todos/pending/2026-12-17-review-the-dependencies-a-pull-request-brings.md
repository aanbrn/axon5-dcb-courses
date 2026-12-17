---
created: 2026-12-17T11:00:00.000Z
title: Review the dependencies a pull request brings
area: ci
severity: major
files:
  - .github/workflows/
  - docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md
---

## Problem

ADR-0045 makes Dependabot alerts cover the JVM dependencies, but only for the graph that `main` submits. A pull request
that adds a dependency, or moves one to a version that an advisory covers, passes every check, and the alert appears only
after the merge. ADR-0045 also does not say how the author learns about a new alert: the first one (Guava, quick task
261217-cas) was found by hand. The author has since enabled email notifications for Dependabot alerts in the GitHub
settings.

## Solution

1. Add `actions/dependency-review-action` to the pull request checks, pinned by commit SHA, with the least permissions,
   so a pull request that brings a vulnerable version fails. Decide the severity threshold and whether the check is
   required through `ci-success`.
2. The review compares the dependency graphs of base and head, and the Gradle graph is submitted from `main` only. Find
   out how the action sees the Gradle graph of a pull request (a submission from the pull request in the same workflow,
   the action's wait for snapshots, or the documented pattern of `gradle/actions`), without giving a pull request from a
   fork a write token.
3. Extend ADR-0045 with both questions it left open: how a new alert reaches the author (GitHub notifications, not CI,
   because an advisory arrives independently of any push) and how a pull request is kept from bringing a vulnerable
   version.
