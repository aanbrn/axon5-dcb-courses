---
status: diagnosed
trigger: "Renovate opens Docker digest pull requests before the seven-day cooldown, although renovate.json5 sets minimumReleaseAge \"7 days\" and internalChecksFilter \"strict\""
goal: find_root_cause_only
created: 2026-12-09
updated: 2026-12-09
---

## Current Focus

hypothesis: CONFIRMED. The cooldown holds for Docker digest and pinDigest updates; only the `renovate/stability-days`
  status is wrong. Renovate evaluates minimumReleaseAge twice. The lookup stage (where `internalChecksFilter: strict` acts)
  ages a digest/pinDigest update against Docker Hub `tag_last_pushed` of the newest version matching the current value
  and holds it for 7 days + 30 min buffer. The branch stage (which posts `renovate/stability-days`) reads
  `upgrade.releaseTimestamp`, which Renovate never fills for digest/pinDigest updates, and with the default
  `minimumReleaseAgeBehaviour: timestamp-required` a missing timestamp is "pending" on every run, forever.
  Upstream: renovatebot/renovate#45236 (open), fix PR renovatebot/renovate#46645 (open, review required); not fixed in
  45.23.2 or main on 2026-12-09.
test: done (see Evidence)
expecting: n/a
next_action: return ROOT CAUSE FOUND to the orchestrator (diagnose only; fix goes through a separate quick task)
known_pattern_candidate: none (knowledge-base.md has no Renovate cooldown entry)
bug_class: Bohrbug (deterministic: every digest-only branch gets pending on every run)
falsifiable_prediction: after 2026-12-09T08:48Z (eclipse-temurin:25-jre re-pushed 2026-12-02T08:18:32Z + 7 d + 30 min)
  the next Renovate run adds the eclipse-temurin pin back to #28 (title back to "pin dependencies"), unless the tag is
  re-pushed again first; its stability status stays pending.
reasoning_checkpoint:
  hypothesis: "renovate/stability-days stays pending on digest/pinDigest PRs because the branch-stage check in
    lib/workers/repository/update/branch/status-checks.ts reads upgrade.releaseTimestamp, which lookup never sets for
    digest/pinDigest updates, and minimumReleaseAgeBehaviour defaults to timestamp-required"
  confirming_evidence:
    - "#35 status re-set to pending 2026-12-08T01:18Z when its tag was 14.6 days old; #28 re-set pending 2026-12-02T10:02Z
      with the axonserver tag 9 days old: the branch check is not age-based"
    - "45.20.1 source: only lookup/generate.ts sets update.releaseTimestamp (versioned updates); digest.ts line 81 says the
      digest age input is deliberately not stored in update.releaseTimestamp"
    - "#27 (versioned spring-boot update) has stability-days success"
    - "upstream #45236 describes the identical mechanism with three independent reports (44.12.0, 44.11.4, Mend 44.257.3)"
  falsification_test: "a digest-only PR whose stability-days turns green while minimumReleaseAge is set and the
    behaviour is timestamp-required"
  fix_rationale: "a branch-stage-only setting (statusCheckWhen.minimumReleaseAge=never for docker digest/pinDigest) stops
    the false signal without touching the lookup-stage hold; timestamp-optional would also weaken the lookup hold"
  blind_spots: "Mend job logs not available; the eclipse-temurin tag_last_pushed on 2026-11-28 is overwritten by the
    2026-12-02 push, so the first #28 creation cannot be re-aged; Mend run cadence unknown"
  candidate_causes:
    - "code: Renovate branch stage does not propagate the digest age (upstream #45236)"
    - "config: minimumReleaseAge applies to digest/pinDigest with the default timestamp-required behaviour"
    - "data: Docker Hub tag_last_pushed missing or wrong (eliminated: present and consistent)"
    - "environment: Mend-hosted Renovate version without the digest age check (eliminated: check present since 2026-07-30,
      in 44.262.1 and 45.x)"
  and_gate: "yes: the permanent pending needs the code gap AND a minimumReleaseAge with timestamp-required on digest
    updates; either alone does not produce it"

## Symptoms

expected: With `minimumReleaseAge: "7 days"` and `internalChecksFilter: "strict"` at the top level of `renovate.json5` (both present since phase 01, commit 2717e34), Renovate creates no branch and no pull request while `renovate/stability-days` is pending (Renovate docs, key-concepts/minimum-release-age.md, "internalChecksFilter=strict").

actual: Four open Docker digest pull requests of the repository aanbrn/axon5-dcb-courses carry `renovate/stability-days` = pending ("Updates have not met minimum release age requirement"):
- #28 pinDigest `docker.axoniq.io/axoniq/axonserver`, created 2026-11-28T02:42Z, status last updated 2026-12-02T10:02Z.
- #35 digest `docker.axoniq.io/axoniq/axonserver:2026.1.8-nonroot`, created 2026-11-30T20:47Z, status last updated 2026-12-08T01:18Z.
- #67 digest `postgres:18.7`, created 2026-12-03T23:34Z, status last updated 2026-12-08T01:18Z; Docker Hub `tag_last_pushed` of `library/postgres:18.7` read on 2026-12-09 is 2026-11-26T16:08Z, older than seven days, yet the status is still pending.
- #99 digest `jetbrains/qodana-jvm-community:2026.3`, created 2026-12-08T01:18Z; Docker Hub `tag_last_pushed` 2026-11-30T22:51Z.
#27 (spring-boot v4.2.0, gradle) has `renovate/stability-days` = success.

errors: none; only the pending status check.

timeline: since the first such pull request on 2026-11-28. Versioned updates behave as configured: #111 (npm renovate 45.8.0 -> 45.11.2, uv) and #112 (jdx/mise-action v5.4.0 -> v5.5.0) were created on 2026-12-08 about 23:05Z, seven days after their 2026-12-01 releases, with newer versions listed as Pending.

reproduction: the next Mend Renovate GitHub App run on these images. The Mend job logs on developer.mend.io need a browser login and are not available. The Renovate version the app runs can be read from the Dependency Dashboard issue or PR footers.

## Constraints

- Diagnose only (goal find_root_cause_only): no change to `renovate.json5` or any other repository file; the fix goes through a separate quick task after the author decides.
- GitHub: GET requests only; do not tick Dependency Dashboard or PR checkboxes, do not comment.
- Sources: renovatebot/renovate source and docs on GitHub (match the version the app runs), Docker Hub and registry APIs (anonymous GET), `renovate.json5` and `docs/tooling.md` of this repository.
- Questions to answer: (1) why `strict` does not hold back digest and pinDigest updates; (2) why #67 stays pending although its tag is older than seven days; (3) which config change makes the cooldown hold for Docker digests, including registries without release timestamps such as `docker.axoniq.io`, without silently waiving it (the repository rule: a release inside the cooldown is adopted only as an exception approved by the author and listed in docs/tooling.md Notes).

## Eliminated

- hypothesis: internalChecksFilter "strict" does not apply to digest/pinDigest updates, so they are raised before seven days
  evidence: every digest/pinDigest update in the four PRs entered its branch 7 d + 2-10 h after Docker Hub tag_last_pushed
    (#35 7d09h41m, axonserver pin in #28 7d09h41m, #67 7d07h26m, #99 7d02h26m); eclipse-temurin:25-jre re-pushed
    2026-12-02T08:18:32Z and Renovate removed its pin from #28 in the 10:02Z run; 45.20.1 and 44.262.1 source both have
    applyMinimumReleaseAgeToDigestUpdate setting pendingChecks under strict (upstream #44965/#44968, 2026-07-30).
  timestamp: 2026-12-09
- hypothesis: Docker Hub serves no or wrong release timestamps for these images (data)
  evidence: hub.docker.com tag API returns tag_last_pushed for postgres:18.7, qodana-jvm-community:2026.3 and
    axoniq/axonserver:2026.1.8-nonroot, each with the digest the PR proposes; the axonserver v2026.1.9 tag update
    (pushed 2026-12-07T14:35Z) is listed under Pending Status Checks, so the overridden lookup gets timestamps.
  timestamp: 2026-12-09
- hypothesis: the Mend app ran a Renovate version without the digest age check (environment)
  evidence: PR footers show 44.262.1, 45.5.0, 45.12.0, 45.20.1; GitHub compare shows commits 1247df7fc4 and 33f51391f0
    (digest and pinDigest age checks) are contained in 44.262.1.
  timestamp: 2026-12-09
- hypothesis: docker.axoniq.io digests cannot be aged because that registry has no timestamps
  evidence: since 9ae2d94 (2026-11-25) the overridePackageName rule sends the lookup to Docker Hub axoniq/axonserver,
    which reports tag_last_pushed; docker.axoniq.io itself is a Docker Hub proxy (auth realm auth.docker.io).
  timestamp: 2026-12-09

## Evidence

- timestamp: 2026-12-09
  checked: renovate-debug footers of PRs (base64)
  found: #28 created 44.262.1 / updated 45.5.0; #35 45.5.0; #67 45.12.0; #99 45.20.1; #27 created 44.262.1 updated 45.12.0
  implication: all versions contain the lookup-stage digest age check (added 2026-07-30)

- timestamp: 2026-12-09
  checked: GitHub statuses of PR heads (GET commits/{sha}/statuses)
  found: stability-days pending on #28 (set 2026-12-02T10:02Z), #35 (2026-12-08T01:18Z), #67 (2026-12-08T01:18Z), #99
    (2026-12-08T01:18Z); success on #27 (versioned). Required checks of the main ruleset are only ci-success and
    governance-success.
  implication: the pending status is not age-based (#35's tag was 14.6 days old when re-set to pending); it does not block
    merging

- timestamp: 2026-12-09
  checked: Docker Hub tag API (anonymous GET)
  found: postgres:18.7 digest 64c8b0d, tag_last_pushed 2026-11-26T16:08:07Z; qodana-jvm-community:2026.3 digest 68b958e,
    2026-11-30T22:51:59Z; axoniq/axonserver:2026.1.8-nonroot digest 9f7171b, 2026-11-23T11:05:53Z; 2026.1.9-nonroot
    2026-12-07T14:35:55Z; eclipse-temurin:25-jre 2026-12-02T08:18:32Z. The repository digests (eb63372, 5420d961,
    90a477bc) were committed 2026-11-22/25, before the re-pushes, so every PR is a real re-push of the same tag.
  implication: each PR's proposed digest is the tag's current digest; its age is measurable from tag_last_pushed

- timestamp: 2026-12-09
  checked: PR creation and branch timeline (issues/{n}/timeline, repo events)
  found: #35 created 2026-11-30T20:47:23Z (tag +7d09h41m); #67 2026-12-03T23:34:08Z (+7d07h26m); branch of #99 created
    2026-12-08T01:18:06Z (+7d02h26m). #28 was created 2026-11-28T02:42Z as "pin eclipse-temurin docker tag to 4ed132f";
    the axonserver pin joined at 2026-11-30T20:47:14Z (title "pin dependencies", +7d09h41m, same run as #35); at
    2026-12-02T10:02Z, 104 minutes after eclipse-temurin:25-jre was re-pushed, the eclipse-temurin pin was dropped and the
    title became the axonserver-only pin.
  implication: the lookup-stage hold works for digest and pinDigest: nothing entered a branch before tag_last_pushed +
    7 days, and a pin whose tag was re-pushed was taken out of the existing branch (generateBranchConfig removes pending
    upgrades from a branch that is not wholly pending). The symptom's "#28 axonserver created 2026-11-28" conflates the PR
    with its later content.

- timestamp: 2026-12-09
  checked: Renovate 45.20.1 source (tarball): lookup/index.ts, lookup/digest.ts, lookup/filter-checks.ts,
    updates/generate.ts, update/branch/index.ts, update/branch/status-checks.ts, util/minimum-release-age.ts
  found: lookup adds digest/pinDigest updates without releaseTimestamp; applyMinimumReleaseAgeToDigestUpdate ages them
    against newestMatchingVersionTimestamp (Docker Hub tag_last_pushed) and sets update.pendingChecks only under strict;
    the branch worker skips branch creation/update on pendingChecks. computeInternalChecksStatus (branch stage) calls
    checkMinimumReleaseAge(upgrade with behaviour ?? 'timestamp-required', upgrade.releaseTimestamp); the only writer of
    update.releaseTimestamp outside datasources is lookup/generate.ts (versioned updates). digest.ts line 81: "Not
    update.releaseTimestamp - that field means 'age of the new release' elsewhere". Missing timestamp + timestamp-required
    -> isPending -> stabilityStatus yellow -> setStability posts "Updates have not met minimum release age requirement".
  implication: two checks disagree for digest updates: lookup says aged (branch created), branch stage says never aged

- timestamp: 2026-12-09
  checked: Renovate docs key-concepts/minimum-release-age.md at 45.20.1
  found: digest updates are aged against the matched version's timestamp (Docker Hub tag_last_pushed, re-push restarts the
    delay); registries without timestamps (GHCR, Quay, ECR) are held indefinitely under timestamp-required; strict section
    claims no branch is created while stability-days does not pass.
  implication: the docs describe the lookup behaviour observed here; the status-check claim does not hold for digests

- timestamp: 2026-12-09
  checked: renovatebot/renovate issues and PRs (GET search, issue view)
  found: #45236 "minimumReleaseAge: branch-stage stability check leaves digest and lockFileMaintenance PRs permanently
    pending" (open since 2026-08-12, bucket:bug-fix), same mechanism, reproduced on 44.12.0, 44.11.4 (pinDigest) and
    Mend-hosted 44.257.3 with a Docker Hub image; fix PR #46645 "fix: correct release-age checks for digest updates" open,
    REVIEW_REQUIRED, last updated 2026-12-03. Latest release 45.23.2 (2026-12-08) and main still read
    upgrade.releaseTimestamp. Workaround in the issue: timestamp-optional for digest/pinDigest/lockFileMaintenance.
  implication: known upstream bug, no released fix; no upstream report needed, only a record

- timestamp: 2026-12-09
  checked: option definitions (lib/config/options/index.ts, scopes.ts) and consumers of stabilityStatus
  found: minimumReleaseAgeBehaviour has lookup scopes and is read by both stages (lookup digest check resolves package
    rules with matchUpdateTypes); statusCheckWhen ({minimumReleaseAge: always|failed|never}, mergeable, allowed in
    packageRules and updateType objects) is read only by setStability. stabilityStatus otherwise affects only
    prCreation not-pending/status-success and branch automerge, neither used for Docker images here. Docker datasource
    falls back from the Docker Hub tags API to the registry tag list without timestamps on any Hub API error
    (`getDockerHubTags().catch(getTags)`).
  implication: timestamp-optional (the upstream workaround) would also stop the lookup from holding digests with no
    timestamp (GHCR mermaid-cli, any Docker Hub image during a Hub API failure): a silent waiver with only a dashboard
    WARN. statusCheckWhen.minimumReleaseAge=never scoped to docker digest/pinDigest removes the false signal and leaves
    the hold untouched.

## Resolution

root_cause: Not a cooldown bypass. `internalChecksFilter: strict` holds Docker digest and pinDigest updates at the lookup
  stage, aged against Docker Hub `tag_last_pushed` (7 days + 30 min buffer); all four PRs' digests entered their branches
  only after that. The pending `renovate/stability-days` comes from Renovate's separate branch-stage check, which reads
  `upgrade.releaseTimestamp`; Renovate never sets it for digest/pinDigest updates, and the default
  `minimumReleaseAgeBehaviour: timestamp-required` turns the missing timestamp into "pending" on every run (upstream
  renovatebot/renovate#45236, unreleased fix PR #46645). AND-gate: code gap in Renovate; minimumReleaseAge with
  timestamp-required applying to digest updates.
fix: (proposal only, not applied) packageRule `{ matchDatasources: ["docker"], matchUpdateTypes: ["digest",
  "pinDigest"], statusCheckWhen: { minimumReleaseAge: "never" } }` with an upstream record and a docs/tooling.md Notes
  entry, removed once a Renovate release fixes #45236; do NOT adopt the upstream timestamp-optional workaround.
verification: diagnose only
files_changed: []

## Specialist Review

- reviewer: session manager (specialist_hint `general` maps to the `engineering:debug` skill, which this agent runtime
  cannot invoke; the load-bearing claims were re-checked inline against the 45.20.1 source instead)
- verdict: LOOKS_GOOD, with one caveat for the fix task
- confirmed: `statusCheckWhen` is a documented option (lib/config/options/index.ts, `scopes: sharedScopes`,
  `mergeable: true`, default `minimumReleaseAge: 'always'`); its `minimumReleaseAge` key is read only by `setStability`
  (update/branch/status-checks.ts:85), which returns before posting when the value is `never`. The branch-stage check
  passes `upgrade.releaseTimestamp` with `minimumReleaseAgeBehaviour ?? 'timestamp-required'` (status-checks.ts:214-217);
  inside lookup, `update.releaseTimestamp` is written only by lookup/generate.ts:40 (versioned updates); digest.ts:81
  documents that the digest age is deliberately not stored there.
- caveat: the branch config is the first sorted upgrade's config (updates/generate.ts:434-438, `...config.upgrades[0]`).
  In a branch that groups a docker digest/pinDigest upgrade with an upgrade the rule does not match (for example a
  "pin dependencies" group across managers), the rule's `statusCheckWhen` applies or not depending on which upgrade
  sorts first: either the false pending remains, or the truthful stability status of the other upgrade is hidden. The
  lookup-stage hold is unaffected in both cases. The fix task should check whether any docker digest/pinDigest update
  can share a branch with a non-matching update under the current grouping, and state the outcome in the
  docs/tooling.md note.
