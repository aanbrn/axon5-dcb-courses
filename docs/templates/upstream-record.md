---
id: "UP-NNNN"
product: "<catalog version key, mise tool key, mise, gradle, java, node or action:<owner>/<repo>>"
product-version: "<version>"
status: "open"
workaround: true
upstream: []
reported: null
updated: "YYYY-MM-DD"
---

<!--
Template for a record in docs/upstream/. Copy it to docs/upstream/NNNN-<slug>.md (four digits, lowercase slug),
replace every placeholder, and delete this comment. `./gradlew checkUpstreamRecords` validates the result.

Front matter: only flat `key: value` lines and lists, on one line or in the multi-line form Prettier writes for a long
list, are accepted, with double-quoted or bare strings, `true`, `false` and `null`. All eight keys are required and `id`
must be UP-NNNN with the file's number.

Product key: name the key that the dependency-update advisory (ADR-0031) matches, that is a version alias of
gradle/libs.versions.toml, a tool key of mise.toml, `mise` for the mise version (the top-level `min_version` of
mise.toml), or `gradle`, `java`, `node`, or `action:<owner>/<repo>` for a GitHub action. A record whose product has no
pinned key, such as colima, never matches the advisory; that is fine, say so in the Symptom section.

Status lifecycle: open -> reported -> fixed-upstream -> workaround-removed, or wont-fix.
- open: found and recorded, not yet reported upstream.
- reported: moving here needs the issue or pull request URL in `upstream` and the date in `reported`, and the Prior
  reports section; the check fails without them. A link to an existing upstream issue counts, with that issue's opening
  date.
- fixed-upstream: a released version contains the fix; the workaround is still in the code.
- workaround-removed: the workaround is gone from the code, no marker is left and the Removal criteria are met.
- wont-fix: upstream declined. A wont-fix record with `workaround: true` keeps its markers, because the workaround is
  now permanent.
Every status but open also needs the Prior reports section below; the check fails without it, and fails an empty one in
any status.

Workaround and markers: a record with `workaround: true` and any status but workaround-removed needs at least one
`UPSTREAM: UP-NNNN` comment (with the record's own number) next to the workaround in the code or configuration. A
record with `workaround: false`, or with status workaround-removed, has none. List every marker location in the
Workaround section.

Publication: ADR-0030 decides how an upstream text or patch for this record is searched for, reviewed, approved and
published, and how a maintainer's response is answered. Keep tokens, local paths with user names, e-mail addresses and
other private data out of the record and the draft.
-->

# UP-NNNN: <short title of the defect>

## Symptom

What goes wrong and where it was observed: the product and version, the exact error text and the impact on this
repository.

## Minimal reproduction

The smallest steps, code or repository link that show the defect on a clean checkout.

## Root cause

Why it happens, with a link to the upstream source line or documentation when there is one. Link a source line at the
release tag of the version the record names (for example `axon-5.4.2`), or at a full commit SHA when the code is in no
release yet, never at a branch, so the link still shows the cited line after upstream moves on. The analysis stays here
and not in the issue draft (ADR-0030).

## Workaround

What this repository does about it.

- `path/to/File.kt`: the code carrying `UPSTREAM: UP-NNNN`, one bullet per marker location.

## Removal criteria

The observable upstream change that makes the workaround unnecessary, for example a released version that contains
the fix.

## How to verify removal

A concrete command or test that proves the defect is gone once the workaround is removed.

## Prior reports

For each publication (the issue, the forum topic, a comment, the pull request) give the date, where the search ran (the
project's issues, pull requests, discussions and forum), the queries, and the result, with a link to each related report
and how it differs from this defect. When no search was recorded, say so plainly instead of inventing one.

## Contract

The contract of the upstream fix that this repository prepares; ADR-0030 says when the section is required and who
confirms it. Delete it for a record without such a fix. Core is the upstream code that the fix builds on or replaces. As
bullets:

- each difference from core;
- the boundary rule that everything else behaves as core, as the documentation of the fix states it, with its commit;
- each rejection that the fix adds where core would give a silent wrong result;
- each change of the contract, with the author's decision and its date, a widening marked `widens the contract`;
- each open question to the maintainers about the intent of a core behaviour, linked once asked.

## Local CodeRabbit review

The local CodeRabbit CLI reviews of the patch; ADR-0030 says when they run and who confirms the section. Delete it for a
record whose pull request needs no such review. One entry per review run, with:

- the date and the CLI version that `coderabbit --version` printed right before the run;
- the upstream repository, the base revision (the full SHA passed to `--base-commit`) and the reviewed head;
- the mode, OSS or Free, and how it was determined;
- every finding with whether it is inside the contract (section Contract) and with its resolution: fixed with the
  commit, or kept by the author's decision with the date and where the pull request answers it. A run without findings
  says so.

## Upstream issue draft

Optional. The issue text for the upstream maintainers, filled from `docs/templates/upstream-issue.md`.
