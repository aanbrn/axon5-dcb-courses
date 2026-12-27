---
id: "UP-0030"
product: "renovate"
product-version: "45.20.1"
status: "reported"
workaround: true
upstream: ["https://github.com/renovatebot/renovate/issues/45236", "https://github.com/renovatebot/renovate/pull/46645"]
reported: "2026-08-12"
updated: "2026-12-27"
---

# UP-0030: Renovate's branch-stage release-age check stays pending for good on Docker digest and pin-digest updates

## Symptom

The hosted Renovate (the Mend Renovate GitHub App; the footers of its pull requests show 44.262.1, 45.5.0, 45.12.0 and
45.20.1) posted the status `renovate/stability-days` as pending ("Updates have not met minimum release age requirement")
on every Docker digest pull request of this repository: [pull request 28](https://github.com/aanbrn/axon5-dcb-courses/pull/28)
(pin digest of the Axon Server image), [35](https://github.com/aanbrn/axon5-dcb-courses/pull/35) (digest of the Axon
Server tag `2026.1.8-nonroot`), [67](https://github.com/aanbrn/axon5-dcb-courses/pull/67) (digest of `postgres:18.7`, tag
pushed 2026-11-26T16:08Z) and [99](https://github.com/aanbrn/axon5-dcb-courses/pull/99) (digest of
`jetbrains/qodana-jvm-community:2026.3`, tag pushed 2026-11-30T22:51Z). Renovate set the status again on later runs and it
never turned green, while the versioned pull request [27](https://github.com/aanbrn/axon5-dcb-courses/pull/27) got
`success`. The configuration sets `minimumReleaseAge` to seven days and `internalChecksFilter` to strict.

The impact is a false signal only. Each digest entered its branch seven days and two to ten hours after the push of its
tag, so the cooldown held. The Temurin pin left pull request 28 after its tag was pushed again. The check is not a required
one. But a check that never passes teaches reviewers to ignore it.

The cooldown failed once: [pull request 336](https://github.com/aanbrn/axon5-dcb-courses/pull/336) opened on 2026-12-26,
37 minutes after the push of its digest. That is another defect than the one of this record: most likely Renovate aged
the digest by an older push time from its cache (ADR-0046, update of 2026-12-27).

The product `renovate` names the hosted Renovate, which no file of this repository pins: `npm:renovate` in `mise.toml`
is the local config validator, a separate install. So the dependency-update advisory never matches this record, and the
reminder of `checkUpstreamRecords` names the record once its status is `fixed-upstream` while its marker remains.

The upstream issue also names lock file maintenance. This repository's two lock file maintenance rules have their own
reasons (ADR-0046) and are not workarounds of this record.

## Minimal reproduction

A repository with any `minimumReleaseAge`, the default `minimumReleaseAgeBehaviour` and `internalChecksFilter` set to
strict, and a Docker Hub image that is referenced by tag and digest, where the tag is pushed again after the digest was
recorded. Once the push is older than the minimum release age, Renovate opens the digest pull request. Its
`renovate/stability-days` status is pending on that run and on every later one.

The upstream issue thread reports the same on Renovate 44.12.0 (a Docker Hub image and lock file maintenance, hosted),
44.11.4 (a GitHub Actions pin digest) and the hosted 44.257.3 (the Docker Hub image `bash:3.2.57`).

Local evidence, a lookup dry run of Renovate 45.11.2 (`renovate --platform=local --dry-run=lookup`, trace log) on a copy
of this repository, limited to the `custom.regex` and `docker-compose` managers: the Docker digest and pin-digest upgrades
(the Axon Server pin digest, the Axon Server `2026.1.8-nonroot` digest and the `postgres:18.7` digest) carry no
`releaseTimestamp`, which is the input the branch-stage check reads. The one versioned Docker upgrade, an Axon Server
patch release, carries one (2026-12-07T14:35:55Z). Without a package rule every upgrade has the default
`statusCheckWhen` value `always` for the release-age check.

## Root cause

Renovate checks the minimum release age twice.

- The lookup stage holds a digest or pin-digest update under `internalChecksFilter` set to strict, by ageing it against
  the timestamp of the newest matching version
  ([`lookup/index.ts` L486](https://github.com/renovatebot/renovate/blob/45.20.1/lib/workers/repository/process/lookup/index.ts#L486),
  [L628](https://github.com/renovatebot/renovate/blob/45.20.1/lib/workers/repository/process/lookup/index.ts#L628) and
  [L662](https://github.com/renovatebot/renovate/blob/45.20.1/lib/workers/repository/process/lookup/index.ts#L662), the
  function in [`lookup/digest.ts`](https://github.com/renovatebot/renovate/blob/45.20.1/lib/workers/repository/process/lookup/digest.ts#L52)).
  For Docker Hub that timestamp is the push time of the tag.
- The only writer of `update.releaseTimestamp` in the lookup stage handles versioned updates
  ([`lookup/generate.ts` L39-L41](https://github.com/renovatebot/renovate/blob/45.20.1/lib/workers/repository/process/lookup/generate.ts#L39-L41)).
  The comment in `lookup/digest.ts` says the digest age is deliberately not stored there
  ([L81-L84](https://github.com/renovatebot/renovate/blob/45.20.1/lib/workers/repository/process/lookup/digest.ts#L81-L84)).
- The branch stage checks each upgrade against `upgrade.releaseTimestamp` and the behaviour `timestamp-required` as its
  default
  ([`status-checks.ts` L208-L218](https://github.com/renovatebot/renovate/blob/45.20.1/lib/workers/repository/update/branch/status-checks.ts#L208-L218)).
  An upgrade without a timestamp is marked pending
  ([L289-L290](https://github.com/renovatebot/renovate/blob/45.20.1/lib/workers/repository/update/branch/status-checks.ts#L289-L290)
  and [L334-L337](https://github.com/renovatebot/renovate/blob/45.20.1/lib/workers/repository/update/branch/status-checks.ts#L334-L337)),
  so the stability status is yellow on every run.
- `setStability` posts that status, and it returns before posting only when `statusCheckWhen.minimumReleaseAge` is
  `never`
  ([`status-checks.ts` L84-L94](https://github.com/renovatebot/renovate/blob/45.20.1/lib/workers/repository/update/branch/status-checks.ts#L84-L94)).
  The option and its default are in
  [`options/index.ts` L484-L505](https://github.com/renovatebot/renovate/blob/45.20.1/lib/config/options/index.ts#L484-L505).

The two checks disagree for a digest: the lookup stage decides that it is old enough and creates the branch, and the
branch stage reports that it never aged. The upstream issue is
[renovatebot/renovate#45236](https://github.com/renovatebot/renovate/issues/45236). The open pull request
[renovatebot/renovate#46645](https://github.com/renovatebot/renovate/pull/46645) changes `minimum-release-age.ts`,
`lookup/digest.ts`, `lookup/index.ts` and `status-checks.ts` to carry the digest age to the branch stage.

## Workaround

A package rule in `renovate.json5` sets `statusCheckWhen` to `{ minimumReleaseAge: "never" }` for the `docker`
data source and the update types `digest` and `pinDigest`. Renovate then posts no `renovate/stability-days` status for
those updates. Nothing else changes: the lookup-stage hold does not read the option, `stabilityStatus` itself is not
touched, and this repository keeps `prCreation` at its default and automerges no Docker update, so the other readers of
`stabilityStatus` do not matter here. The reason for the missing status is written in
[ADR-0046](../adr/0046-seven-day-renovate-cooldown-and-its-exceptions.md) and in the Notes of `docs/tooling.md`, and the
pull request carries no note about it.

- Not `minimumReleaseAgeBehaviour` set to `timestamp-optional`, the workaround that the upstream issue suggests. The
  lookup stage reads the same setting, so it would also let a digest without a push time pass: the GHCR images, and any
  Docker Hub image while the Docker Hub tag API fails, because the Docker data source then falls back to the registry tag
  list, which has no timestamps
  ([`docker/index.ts` L1263-L1268](https://github.com/renovatebot/renovate/blob/45.20.1/lib/modules/datasource/docker/index.ts#L1263-L1268)).
  That would be a silent waiver of the seven days.
- Not `statusCheckWhen` set to `failed`. It returns early only for a green status, so a pending one is still posted.
- Grouped branches. Package rules apply to each upgrade, and a branch takes its settings from its first upgrade after
  sorting
  ([`updates/generate.ts` L435-L440](https://github.com/renovatebot/renovate/blob/45.20.1/lib/workers/repository/updates/generate.ts#L435-L440)).
  In a branch that groups a matching and a non-matching upgrade, the status follows whichever sorts first: either the
  false pending stays or the real status of the other upgrade is hidden. The lookup hold applies either way. The same
  trace run grouped the upgrades by branch and found no branch that mixes a Docker digest or pin-digest upgrade with
  another kind of upgrade, so the caveat has no effect today. The defaults of `pin` and `pinDigest` put every pin update
  into the shared branch "Pin Dependencies", and the GitHub Actions group rule regroups that manager's `pin`,
  `pinDigest` and `digest` updates. A mixed branch would appear if another manager produced `pin` updates outside that
  group (for example frontend `devDependencies` under `:pinDevDependencies`), or if a workflow `container:` or
  `services:` image existed, whose digest updates the GitHub Actions group rule would put next to action updates.
- A pending status that Renovate set before the rule stays on its head commit until Renovate pushes a new commit
  (the rebase or retry checkbox, a conflict or a newer digest), because Renovate posts nothing when the mode is `never`.

Marker location:

- `renovate.json5`: the comment above the package rule "Docker digest and pin-digest updates: no stability status
  check, ...", carrying `UPSTREAM: UP-0030`.

## Removal criteria

A Renovate release that contains a fix of renovatebot/renovate#45236 (the pull request 46645 or a successor), and the
hosted app running that release or a later one. Read the version the app runs from `updatedInVer` in the base64 JSON of
the `renovate-debug` comment at the end of the body of a Renovate pull request that was opened or updated afterwards. Then
the rule, its comment block, the sentences that point to it in the top-level and ordering comments of `renovate.json5`
and the Notes bullet of docs/tooling.md go, the digest part of ADR-0046 gets an update note, and this record moves to
`workaround-removed`.

## How to verify removal

With the rule removed on `main`, the next Docker digest pull request, or an open one after its rebase or retry checkbox
is ticked, shows `renovate/stability-days` as `success` once its digest is older than seven days:

```sh
gh api repos/aanbrn/axon5-dcb-courses/commits/<head sha>/statuses --jq '.[] | select(.context == "renovate/stability-days") | .state'
```

The first line printed is `success`.

## Prior reports

The search ran on 2026-12-09, with GET requests only, over the issues and pull requests of renovatebot/renovate in every
state (`gh search issues <words> --repo renovatebot/renovate --include-prs`, with `--state open` and `--state closed`,
limit 50; the words are matched as separate terms) and over its Discussions (GraphQL `search` of type `DISCUSSION`,
first 20). Renovate has no forum besides its Discussions. Queries and hit counts:

| Query                                                | Where                    | Hits (open / closed) |
| ---------------------------------------------------- | ------------------------ | -------------------- |
| `stability-days digest`                              | issues and pull requests | 3 / 6                |
| `minimumReleaseAge digest pending`                   | issues and pull requests | 6 / 7                |
| `pinDigest minimumReleaseAge`                        | issues and pull requests | 2 / 5                |
| `releaseTimestamp digest`                            | issues and pull requests | 15 / 47              |
| `repo:renovatebot/renovate minimumReleaseAge digest` | Discussions              | 23 in total          |
| `repo:renovatebot/renovate stability-days digest`    | Discussions              | 3 in total           |

The related items, each read by GET:

- [Issue 45236](https://github.com/renovatebot/renovate/issues/45236), open, opened 2026-08-12 by a Renovate maintainer
  from Discussion 45202, labels `minimumReleaseAge`, `audience:user` and `bucket:bug-fix`. It is this defect, with the
  root cause. It names Docker digest and lock file maintenance pull requests.
  [Discussion 45202](https://github.com/renovatebot/renovate/discussions/45202) (2026-08-10, "Request Help") is its
  origin.
- [Pull request 46645](https://github.com/renovatebot/renovate/pull/46645) "fix: correct release-age checks for digest
  updates", open, not a draft, review required, opened 2026-10-01 and updated 2026-12-03. It is the fix. The newest release
  on 2026-12-09 is 45.24.0 (2026-12-09T02:46Z), and the pull request is not merged.
- Pull requests [44965](https://github.com/renovatebot/renovate/pull/44965) and
  [44968](https://github.com/renovatebot/renovate/pull/44968), both merged on 2026-07-30, added the lookup-stage age
  check for digest and pin-digest updates. They are the hold that this repository relies on, and they do not touch the
  branch stage.
- Issues [38656](https://github.com/renovatebot/renovate/issues/38656) and
  [38659](https://github.com/renovatebot/renovate/issues/38659) (both open, October 2025), pull request
  [38658](https://github.com/renovatebot/renovate/pull/38658) (merged) and issue
  [37196](https://github.com/renovatebot/renovate/issues/37196) (open) are about the digest timestamp that the Docker
  data source reports. They concern the data source, not the branch-stage status.
- Issue [40288](https://github.com/renovatebot/renovate/issues/40288) (open) says the same for the update type `pin`, which
  has no release timestamp either.
- Pull request [44921](https://github.com/renovatebot/renovate/pull/44921) (open) reports the reasons of a pending status
  check. It refactors the same stability block but fixes none of this.
- Discussion [39058](https://github.com/renovatebot/renovate/discussions/39058) (2025-11-04) asks how digest updates
  should behave under `minimumReleaseAge`, before the lookup-stage fix. Discussion
  [45093](https://github.com/renovatebot/renovate/discussions/45093) is the same symptom for registries without
  timestamps, with a different cause. Discussion [47108](https://github.com/renovatebot/renovate/discussions/47108) asks
  for a more explanatory status text.

A debug session of 2026-12-09 also searched the Renovate issues and pull requests by GET before this record, but did not
record its queries. The record reports through the existing issue 45236, opened by a Renovate maintainer, instead of
opening a new one. Nothing is published: no comment, reaction or pull request goes upstream.

## Upstream issue draft

Not needed: renovatebot/renovate#45236 is this defect, with the root cause and a fix pull request. A comment or reaction
would be posted only after the author approves its text, and none is planned.
