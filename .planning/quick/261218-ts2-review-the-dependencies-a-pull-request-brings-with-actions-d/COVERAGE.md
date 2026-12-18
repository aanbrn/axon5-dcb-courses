# API Coverage — GitHub dependency review (actions/dependency-review-action v5.0.1, dependency graph REST API)

> Full coverage by default. Opt-outs are explicit, reasoned decisions.

| capability | decision | reason |
|---|---|---|
| vulnerability-check | INTEGRATE | the review fails on every added version that an advisory covers (D-04) |
| fail-on-severity | INTEGRATE | set to low: fail on what would raise a Dependabot alert after the merge (D-04) |
| fail-on-scopes | INTEGRATE | set to runtime, development, unknown; the Gradle version is submitted in scope development (D-04) |
| repo-token | INTEGRATE | the default job token with contents: read only (D-01) |
| base-ref / head-ref | INTEGRATE | taken from the pull_request event, the same pair the wait script compares (D-03) |
| dependency-graph compare endpoint | INTEGRATE | the wait script reads its snapshot-warnings header and checks the body shape (D-03) |
| dependency submission endpoint | INTEGRATE | gradle/actions posts the pull request graph from branches of the repository (D-02) |
| allow-ghsas | OPT-OUT | no advisory is admitted; only the author's decision adds an entry, as for a dismissed alert (D-04) |
| license-check, allow-licenses, deny-licenses, allow-dependencies-licenses | OPT-OUT | ADR-0012 owns the licence policy through checkDependencyLicences; a second owner would read other data (D-05) |
| deny-packages / deny-groups | OPT-OUT | explicitly out of scope: no rule of this repository denies a package by name |
| comment-summary-in-pr | OPT-OUT | needs pull-requests: write; the job log and job summary carry the result (D-05) |
| retry-on-snapshot-warnings / -timeout | OPT-OUT | replaced by the tested wait script, which fails instead of proceeding after its bound (D-03) |
| warn-only | OPT-OUT | the review is a required gate and must fail (D-01) |
| show-openssf-scorecard / warn-on-openssf-scorecard-level | OPT-OUT | third-party lookup on every run with warnings that no rule here acts on (D-05) |
| show-patched-versions | OPT-OUT | not needed: the advisory link of each finding names the patched versions (D-05) |
| config-file / external-repo-token | OPT-OUT | the inline inputs in ci.yml are the one place of the configuration |
| outputs (dependency-changes, vulnerable-changes, invalid-license-changes, denied-changes, comment-content) | OPT-OUT | not needed: no later step consumes them |
