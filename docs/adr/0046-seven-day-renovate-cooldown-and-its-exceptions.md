---
status: "accepted"
date: "2027-01-01"
decision-makers:
  [
    "repository author (CICD-04 and D-11 of phase 01, the exceptions approved on 2026-11-22 and 2026-12-01, the decisions of 2026-12-07 and 2026-12-09, moved here by quick task 261217-kf1)",
    "repository author (decision of 2026-12-27 to check the age of a container image before its merge, recorded by quick task 261227-az9)",
  ]
---

# ADR-0046: Renovate holds every update for seven days, with a short list of exceptions

## Context and Problem Statement

A dependency update that Renovate proposes is a release that someone published a few days ago. A compromised release is
usually found within days, so the project waits seven days before it takes any update (CICD-04). The wait is easy to
state and hard to enforce in three places, and each one showed up as a pull request that a reviewer could not read:

- Renovate's own check of the release age, the status `renovate/stability-days`, stayed pending on the weekly lock file
  maintenance pull request, because a lock file refresh carries no release timestamp.
- The same status stayed pending on every Docker digest and pin-digest pull request, although the update had waited.
- A release that the project needs sooner has no rule to follow, so each one needs an agreed way to be adopted.

The question is where the seven days are enforced for each kind of update, and who may shorten them.

## Decision Drivers

- The seven days hold for every update and every manager, so no kind of update is a silent gap.
- A pull request shows a status that a reviewer can trust, so a check that can never pass is not left on it.
- A shortened wait is rare, visible and approved by the author.
- Prefer the enforcement that the tool performing the update already offers, and record its limit.

## Considered Options

- Seven days for every update, set once at the top level of `renovate.json5` for every manager and restored where a
  preset lowers it (chosen).
- An update inside the hold:
  - Adopted by hand only as an exception that the author approves, each one listed here (chosen).
- Lock file maintenance of mise:
  - Keep Renovate's check, which can never pass (rejected).
  - Waive the cooldown for it (rejected).
  - Hold the versions in mise itself and remove only Renovate's duplicate check (chosen).
- Lock file maintenance of Gradle:
  - Exempt it from the cooldown (rejected, Gradle has no release-age cooldown to take over).
  - Switch it off until Gradle lockfiles exist (chosen).
- Docker digest and pin-digest updates:
  - Set `minimumReleaseAgeBehaviour` to `timestamp-optional`, the workaround that the upstream issue suggests
    (rejected).
  - Turn off only Renovate's status check for them (chosen).

## Decision Outcome

Chosen: seven days for every update, enforced where each kind of update can be aged, and shortened only by an exception
that the author approves.

- **Seven days for every update.** `minimumReleaseAge: "7 days"` is set at the top level of `renovate.json5`, so it
  applies to every manager, GitHub Actions digest updates included. `internalChecksFilter` is `strict`, so a pending
  release-age check holds an update back instead of letting it create a branch early. The preset
  `config:best-practices` lowers npm packages to three days, so the first package rule restores seven days for the
  `major`, `minor` and `patch` updates of npm packages. It selects them by their data source, so it covers the `npm:`
  tools of mise, the GSD pin and any later `package.json`. It leaves the opt-outs of the preset for the other update
  types alone, because those carry no release timestamp and would wait for ever. A security pull request waives the wait
  by design and is decided in [ADR-0045](0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md). A new JDK
  major waives it too, because its source reports no release dates, and its pull request is merged by hand.
- **Exceptions.** A release inside the hold is adopted by hand only when the author approves it, and the approval is
  recorded in the pull request. Each exception is listed here with its reason, and a later one is added to the list.
  - The Qodana image 2026.3, adopted three days after its push, so that the gate and the IDE agree
    ([ADR-0018](0018-qodana-profile-and-axon-framework-plugin.md#the-guard-and-the-ide)).
  - The Gradle wrapper 9.9.3, adopted on 2026-12-01, four days after its release on 2026-11-27 (quick task 261201-s93,
    pull request #42), because the `LatestMinorVersion` inspection failed the gate of every pull request until the
    wrapper moved. How the wrapper stays current since is decided in
    [ADR-0018](0018-qodana-profile-and-axon-framework-plugin.md#gradle-version-freshness).
- **Lock file maintenance of mise.** The weekly refresh runs `mise lock --bump`, which updates `mise.lock` and the
  sidecar lockfiles under `.mise/locks`. The hold lives in mise: `minimum_release_age = "7d"` under `[settings]` in
  `mise.toml`.
  - It applies when mise resolves a request (Node.js from `.nvmrc`, `latest`) and when `mise lock --bump` re-resolves,
    and `aube` and `uv` apply it to the transitive dependencies of the npm and pipx tools. Exact pins and locked
    versions are not filtered, so `mise install` and CI replay the lock unchanged. The `upstream` environment inherits
    the setting. Renovate's own cooldown still governs every version it proposes in `mise.toml`.
  - A package rule removes Renovate's own check from lock file maintenance of the mise manager only. That check can
    never pass, because a lock file refresh has no release timestamp
    ([Renovate documentation](https://docs.renovatebot.com/key-concepts/minimum-release-age/)), and it may go, because
    mise holds the versions back itself. The hold moved and was not waived, so this is not an exception. The pull
    request is never automerged, and Claude Code merges it only after the check of `mise.lock` that the
    update-dependencies skill holds.
  - Renovate does not read the setting of mise yet. Its option `minimumReleaseAgePackageManagerSync`, which lets the
    check pass for a manager whose setting it reads, therefore cannot replace that rule.
- **Lock file maintenance of Gradle.** Renovate creates a lock file maintenance update for every Gradle build file, even
  without a `gradle.lockfile`, and all of them share one branch, so the Gradle update kept the status of the shared pull
  request pending. Gradle has no release-age cooldown of its own, and the update changes no file today, so a package
  rule switches it off until Gradle lockfiles exist (Phase 6). The open todo "Re-enable Gradle lock file maintenance
  with a seven-day cooldown when Gradle lockfiles land", of 2026-12-07, changes that.
- **Docker digest and pin-digest updates.** The hold happens in Renovate's lookup stage, where `internalChecksFilter`
  set to `strict` ages the update against the registry's push time of its tag (Docker Hub `tag_last_pushed`). It holds
  the update for seven days, restarts the wait when the tag is pushed again, and holds for good where a registry reports
  no push time, as ghcr.io does for the mermaid-cli image. Only the status check of the branch stage is off for these
  updates, through a package rule, because that stage reads a release timestamp that Renovate never sets for a digest,
  so `renovate/stability-days` stayed pending on every run although the lookup stage had passed the update (upstream
  issue 45236, recorded as [UP-0030](../upstream/0030-renovate-digest-stability-check-pending.md)). The hold did not move
  and was not waived. `timestamp-optional` was not used, because it would also let the lookup stage pass a digest
  without a push time: the GHCR images, and any Docker Hub image while the Docker Hub tag API fails. The hold let one
  digest through early (update of 2026-12-27 below), so Claude Code merges the pull request of a container image only
  after the check of the push time that the update-dependencies skill holds.

### Consequences

- Good, because an update waits seven days before it reaches `main` unless a waiver or exception above covers it, and
  each place where Renovate cannot show the wait has a named owner.
- Good, because a reviewer sees no status that can never pass.
- Good, because an exception is rare, listed and approved by the author.
- Bad, because the hold of mise applies only when mise reads the project settings. mise reads them for a trusted
  configuration only, and Renovate's mise documentation defaults to mise safe mode, which ignores them. The hosted
  Renovate runs `mise trust` and `mise lock` for this repository, and its refreshes keep `node` and `java`, which a
  safe-mode refresh drops. If that ever changes, the refresh falls back to mise's 24-hour default and drops both, which
  is why the pull request is never automerged and waits for the check of `mise.lock` before the merge.
- Bad, because a branch takes the status setting of its first update after sorting. A local lookup found no branch that
  mixes a Docker digest or pin-digest update with another kind of update, so the setting applies to whole branches
  today. A mixed branch would appear if `pin` updates of another manager joined the shared "Pin Dependencies" branch (for
  example frontend `devDependencies` under `:pinDevDependencies`), or if a workflow `container:` or `services:` image
  joined the GitHub Actions group, which regroups digest updates. In such a branch either the false pending status stays
  or the real status of the other update is hidden. The lookup hold applies either way.
- Bad, because a Gradle lock refresh waits for the open todo, so until Gradle lockfiles exist nothing refreshes them.

### Confirmation

- The `renovate` step of `scripts/lint.sh` validates `renovate.json5` as a repository config, in the Lint job and
  locally, so an option that only the global config of a self-hosted Renovate may hold fails it.
- mise and Renovate each need the seven days in their own file, so the `cooldown` step of `scripts/lint.sh` fails when
  `mise.toml` and `renovate.json5` hold different values.
- Observed for Docker digests: every digest of pull requests 35, 67 and 99 and the Axon Server pin of pull request 28
  entered its branch seven days and two to ten hours after the push of its tag.
- Observed for mise: on 2026-12-07 a scratch refresh with the setting held back `jose` 6.3.0 and `undici` 7.30.5, which
  the same refresh without it took, and a local Renovate lookup showed one lock file maintenance update, for mise, and
  none for Gradle.
- A review duty: an exception carries the author's approval in its pull request and is added to the list above.
- A review duty: whoever merges a container image runs the check of the push time first, because no CI check reads it.

## More Information

- On 2026-12-17 (quick task 261217-kf1) these rules moved here from the Notes of `docs/tooling.md`, where no record owned
  them, and from the comments of `renovate.json5` and UP-0030, which now cite this record (ADR-0029, rule 2). No decision
  changed.
- The lock file maintenance decisions come from pull request #90 (2026-12-07, quick task 261207-hwp), and the Docker
  digest decision from pull request #115 (2026-12-09, quick task 261209-dhs).
- Revisit the digest part when the hosted Renovate runs a release with the fix of UP-0030: the package rule and this part
  of the record go together, and the record gets an update note then.
- Revisit the lock file part when Gradle lockfiles land (Phase 6), which closes the open todo, and when the hosted
  Renovate changes its mise safe mode.
- Update of 2026-12-19 (quick task 261219-p71): no decision changed. The note of the lock file maintenance pull request
  tells a person to ask Claude Code (ADR-0048).
- Update of 2026-12-21 (quick task 261221-htp): no decision changed. The lock file maintenance part of mise keeps the
  decision that the pull request is never automerged and waits for a check of `mise.lock` before the merge. What the
  check confirms is left to the update-dependencies skill, because a record holds the decision and a skill the
  procedure (ADR-0048; ADR-0029, question 2 of Confirmation; audit finding T-22). The Bad consequence on mise safe mode
  no longer says that the note of the pull request asks for the checks, which the note has not done since the update
  of 2026-12-19.
- Update of 2026-12-27 (quick task 261227-az9): the merge of a container image now waits for a check of its push time,
  and the waiver of the JDK, which `renovate.json5` already held, is named above. On 2026-12-26 Renovate opened pull
  request 336 for a digest of `postgres:18.7` that had been pushed 37 minutes before, the one observed digest that the
  lookup stage did not hold. A possible cause, read from the source of Renovate 45.47.1
  and not confirmed in a log of the run: Renovate can cache the push times of the tags apart from the digests
  ([`docker/index.ts`](https://github.com/renovatebot/renovate/blob/45.47.1/lib/modules/datasource/docker/index.ts#L1134-L1270)),
  so it could age the new digest by the push time of the one before it, which had passed the seven days by that day
  (pull request 332).
- Update of 2026-12-30 (quick task 261230-pv0): no decision changed. The `cooldown` step of Confirmation is new, and the
  comments of `mise.toml` no longer repeat this record.
- Update of 2027-01-01 (quick task 270101-fvs): no decision changed. Until then the `renovate` step of Confirmation
  validated `renovate.json5` as a global config, so it let an option such as `platform` pass.
- Update of 2027-01-01 (quick task 270101-ofy): no decision changed. The comments of `renovate.json5` cite this record
  and no longer repeat it. Three facts that stood only there are above now: what the rule for npm packages covers, where
  Renovate documents its check for lock file maintenance, and that it does not read the setting of mise.
