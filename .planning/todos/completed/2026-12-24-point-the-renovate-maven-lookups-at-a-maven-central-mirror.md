---
created: 2026-12-24T06:35:55.956Z
title: Point the Renovate Maven lookups at a Maven Central mirror
area: ci
severity: minor
files:
  - renovate.json5:19-25
  - docs/adr/0016-ci-dependency-downloads.md
  - scripts/ci/maven-central-mirror.init.gradle.kts
completed: 2026-12-24
status: completed
---

## Problem

Since 2026-12-23 Maven Central answers the shared IPs of the hosted Renovate (Mend) with HTTP 429. The job log of
2026-12-24 13:22 GMT+7 on developer.mend.io shows 429 on `detekt-core`, `foojay-resolver`, the Axon BOMs and others,
and lookups through `plugins.gradle.org/m2` reach Maven Central and fail the same way. Renovate then logs, for every
group branch, "A dependency lookup failed in this run - leaving the group branch unchanged": the guard applies to the
whole run, so even the `github-actions` group, whose own lookups all succeeded, is never rebased. The update of
`jdx/mise-action` (pull request #276) has waited since 2026-12-23 with `rebase-check` ticked, and the groups
`dev-tools`, `kotest` and `spring-boot` are frozen too. Single-dependency branches still move (#283 was rebased on
request).

CI met the same throttling and ADR-0016 answers it with Google's Maven Central mirror in a CI-only init script, while
`renovate.json5` keeps that script away from the gradle manager on purpose, so that Renovate reads only the
repositories that the settings files declare.

## Solution

Make the Renovate lookups of Maven artifacts go through the mirror of ADR-0016 first, with Maven Central and the
Gradle Plugin Portal behind it, so that plugin markers are still found; for example a package rule on the maven
datasource with `registryUrls`, or the rule of ADR-0016 extended to Renovate. Prove it with a local Renovate dry run
(or the Mend job log) that shows the lookups served by the mirror, plugin markers resolved, and no group branch left
unchanged for a lookup failure. Amend ADR-0016 where it says that Renovate reads only the declared repositories. If
the throttling ends first, the change is still worth it only when it recurs: record that decision instead.

## Outcome

Closed in quick task 261224-uh3 on 2026-12-24.

- A package rule of `renovate.json5` asks Google's Maven Central mirror first for every `maven` lookup, then Maven
  Central and the Gradle Plugin Portal. The gradle manager's `ignorePaths` is gone.
- Local lookup dry runs (Renovate 45.38.0, gradle and regex managers): 27 Maven packages looked up, the mirror asked
  first for all 27; the mirror served 26, the Plugin Portal 27, Maven Central 21. The one package the mirror lacks,
  `org.gradle.toolchains:foojay-resolver`, is served by the Plugin Portal itself. All 5 plugin markers resolved and
  Maven Central was skipped for each.
- With Maven Central disabled by a host rule: no warning, no failed lookup, the same proposals as the normal run.
- ADR-0016 is amended (amendment of 2026-12-24).
- The comments in the CI init script, `ci.yml` and `CiMavenMirrorFunctionalTest` no longer say that Renovate reads only
  the declared repositories.
- Open for the orchestrator: check the first hosted run after the merge (pull request #276 rebased, no group branch left
  unchanged).
