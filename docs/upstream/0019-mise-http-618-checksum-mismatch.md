---
id: "UP-0019"
product: "mise"
product-version: "2026.11.13"
status: "workaround-removed"
workaround: false
upstream: ["https://github.com/jdx/mise/issues/16284", "https://github.com/jdx/mise/pull/16283"]
reported: "2026-11-30"
updated: "2027-01-01"
---

# UP-0019: mise saves a GitHub CDN error page with status 618 as the download and fails the checksum

## Symptom

Since 2026-12-01, CI jobs that install the pinned tools through `jdx/mise-action` with a cold mise cache sometimes fail
with a checksum mismatch on a GitHub release asset. The message, wrapped here:

```text
Failed to install github:editorconfig-checker/editorconfig-checker@4.0.2: lockfile entry for
editorconfig-checker@4.0.2 on linux-x64 locks
https://github.com/editorconfig-checker/editorconfig-checker/releases/download/v4.0.2/editorconfig-checker-linux-amd64.tar.gz:
Checksum mismatch for file
~/.local/share/mise/downloads/editorconfig-checker/4.0.2/editorconfig-checker-linux-amd64.tar.gz:
Expected: sha256:44efaef3ed14c6ab52eb87481d78e5e5c204796dccf26e2f4598a61ba17f8003
Actual: sha256:2395f9b3077a0be68ffdc989a044af9c59e3370f92764ecb5a398fd056970920
```

Each failure hits a small, rarely downloaded asset (lefthook 2.2.2, taplo 0.10.0, editorconfig-checker 4.0.2) with a
different `Actual` hash. The download ends after about 100 ms, the `Expected` value matches the digest that GitHub
publishes for the asset, and a rerun of the job passes. Observed with mise 2026.11.11 and 2026.11.13 (mise-action
v5.2.10 and v5.3.0) on the `ubuntu-26.04` runner image 20261122.9.1: on 2026-12-01, 6 of the first 74 cold-cache jobs
of the day failed, 7 of about 389 downloads. From 2026-11-25 to 2026-11-30, 132 cold-cache jobs with about 555
downloads, on the same mise and image, had none.

Impact on this repository: about one CI run in three needs a rerun before `ci-success` passes, and a Renovate automerge
stalls on each such failure. No tool is installed with wrong content, because `mise.lock` pins a checksum for every
asset and mise rejects the file.

The product `mise` is the key that the dependency-update advisory reports when `min_version` in `mise.toml` changes.

## Minimal reproduction

The mise half is deterministic with mise 2026.11.16, the newest Homebrew release on 2026-12-01. An isolated mise home
installs an `http:` tool, with the `sha256` checksum of a small archive, from a local server whose first answer is
status 618 with a 211-byte HTML page and whose later answers are the archive:

```toml
[tools."http:demo"]
version = "1.0.0"
url = "http://127.0.0.1:<port>/demo-1.0.0.tar.gz"
checksum = "sha256:<checksum of the archive>"
bin_path = "bin"
```

`mise install` sends one request and fails without a retry, with `Checksum mismatch` and the checksum of the 618 page
as `Actual`. A page with another request ID gives another `Actual`, and a second `mise install` in the same home
downloads again and succeeds.

The GitHub half is intermittent. On 2026-12-01 at 10:21 UTC, a request for
`https://github.com/editorconfig-checker/editorconfig-checker/releases/download/v4.0.2/editorconfig-checker-linux-amd64.tar.gz`,
sent without following redirects, got a cached `302` whose `date` header was five and a half minutes old. Its `location`
on `release-assets.githubusercontent.com` carried a signed token that had expired 32 seconds earlier, and following it
returned status 618 with a 430-byte Varnish page titled `618 jwt:expired`. The same requests for the lefthook and taplo
assets returned the archives with status 200 despite their expired tokens.

## Root cause

Two conditions meet. GitHub: since about 2026-11-30, github.com sometimes answers a release download with a cached
redirect whose signed `release-assets.githubusercontent.com` link, valid for 300 seconds, has already expired, and the
CDN answers that link with the nonstandard status 618 and a small error page that carries a request ID. It hits rarely
downloaded assets on the first request after an idle period; the next request gets a fresh redirect. Unrelated projects
have reported the same answer since 2026-11-30.

mise: up to 2026.11.16, its HTTP client treats only 4xx and 5xx statuses as errors, so it saves the 618 page as the
download and only the checksum verification against `mise.lock` notices; its `http_retries` never sees an error to
retry. jdx/mise#16284, opened on 2026-11-30, reports it. jdx/mise#16283 makes mise retry any status outside 100 to 599
like a 5xx error, and mise 2026.12.0, released on 2026-12-01, contains it.

## Workaround

None, by the author's decision of 2026-12-01: a failed job is rerun until Renovate brings mise 2026.12.0 or later, which
its seven-day cooldown admits on 2026-12-08. Raising `min_version` before then would break the cooldown and would make
the local Homebrew mise 2026.11.16 refuse the project, and a CI retry of `mise install` would be a temporary workaround
in the governed workflow files. No file carries a marker for this record.

## Removal criteria

`min_version` in `mise.toml` is 2026.12.0 or later, which a Renovate pull request brings after the cooldown, and the CI
jobs that install the tools pass on that version.

Result (2027-01-01): the criteria are met. `min_version` has been at 2026.12.0 or later since 2026-12-08
(pull request #104), and the jobs install the tools on these versions without a checksum mismatch (see the result
below). There was no workaround and no marker to remove.

## How to verify removal

On the Renovate pull request that sets `min_version` to 2026.12.0 or later, the Build, Functional tests (build-logic),
Lint, Doctor and Secret scan jobs install the tools with a cold cache (their logs show `mise cache not found`) and pass.
Because the failure hit only about one cold-cache job in twelve, a green run alone is weak evidence, and a later
checksum mismatch on mise 2026.12.0 or later would mean that the root cause above is wrong. The direct check is the
local 618 reproduction above with mise 2026.12.0 or later: the first answer is retried and the install succeeds.

Result (2027-01-01): the logs of 236 cold-cache jobs from 50 CI runs on mise 2026.12.0 to 2026.12.17 show no checksum
mismatch, where the old rate would have given about 20. They show no 618 answer either, so the proof of the fix is the
local reproduction: mise 2026.12.23 retried the 618 page and installed the archive.

## Prior reports

No search for an existing report was recorded at the time. The record reports through two existing items instead of
opening a new report: the issue [jdx/mise#16284](https://github.com/jdx/mise/issues/16284), opened on 2026-11-30 by
someone else and closed on 2026-12-01, and the pull request [jdx/mise#16283](https://github.com/jdx/mise/pull/16283),
which fixes it. Nothing is published to either. Where and with which queries they were found, and on which day, are not
recorded.

## Upstream issue draft

Not needed: jdx/mise#16284 (opened 2026-11-30, closed 2026-12-01) reports the defect, and jdx/mise#16283 fixes it.
