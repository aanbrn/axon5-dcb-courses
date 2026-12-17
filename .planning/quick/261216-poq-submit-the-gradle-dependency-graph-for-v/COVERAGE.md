# API Coverage — GitHub dependency graph

> Full coverage by default. Opt-outs are explicit, reasoned decisions.

| capability | decision | reason |
|---|---|---|
| dependency-snapshot-submission | INTEGRATE | POST dependency-graph/snapshots, called only by the pinned gradle/actions/dependency-submission in the submit job on every push to main |
| sbom-export | INTEGRATE | GET dependency-graph/sbom, the post-merge check that the submitted Maven packages are in the graph |
| dependabot-alerts-read | INTEGRATE | GET dependabot/alerts, read by Renovate vulnerabilityAlerts and by the post-merge cross-check against the advisory database |
| dependency-review-compare | OPT-OUT | Pull requests do not submit a graph: a fork cannot get the write permission and Renovate pull requests change versions; ADR-0045 records the rejected option |
