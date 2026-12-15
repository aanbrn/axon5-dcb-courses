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

Product key: name the key the dependency-update advisory matches, that is a version alias of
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

Publication: an upstream issue is published, commented on or reacted to only after the author has explicitly
approved the draft (UPS-03). Until then the draft stays in this record. Keep tokens, local paths with user names and
e-mail addresses out of the record and the draft.
Search first: before any issue, discussion, forum post, comment or pull request goes to an upstream project, search that
project's issues, pull requests, discussions and forum for an existing report, and record the search in the Prior
reports section. Link an existing report and add to it instead of opening a duplicate. Write the draft so that
maintainers who do not know this repository understand it, have an independent fresh agent review it and Codex give a
second opinion before the author sees it (docs/tooling.md, section "Reviews"; ADR-0013, amendment of 2026-12-10), and end
every post with the AI-assistance footer that the published texts use. Answer maintainers in the issue
itself, as ADR-0013 prescribes under "Publication (UPS-03)".
Local CodeRabbit review: before a pull request goes to an upstream repository that runs CodeRabbit, a local CodeRabbit CLI
review of the patch runs inside the upstream clone, and each run is recorded in the section Local CodeRabbit review below
(ADR-0013, second amendment of 2026-12-06). Delete the section when the pull request goes to a repository without
CodeRabbit. `checkUpstreamRecords` does not check this section: the author confirms that it is present when approving the
final diff and text.
Contract: a record whose upstream fix pull request this repository prepares states the contract of the fix in the
section Contract below, from the first draft of the fix on (ADR-0013, amendment of 2026-12-11). Delete the section for a
record without such a fix. `checkUpstreamRecords` does not check this section either: the author confirms it when
approving the final diff and text.
A maintainer's response in the upstream issue, pull request or forum topic that contains a question, a request or a
decision awaiting the author's confirmation is answered there, not only logged in this record. One answer says what
was tried or decided and answers each of them; when the outcome takes noticeable time, a short acknowledgment comes
first and the outcome follows in a later comment. No answer states only thanks or what a cross-reference already
shows. Every statement is verified against the facts before posting, and each comment passes the same approval, as
ADR-0013 prescribes under "Publication (UPS-03)". A maintainer's suggestion of how to build a fix is the exception to
the acknowledgment: it is answered with the prepared pull request (ADR-0013, amendment of 2026-12-08).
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
release yet, never at a branch, so the link still shows the cited line after upstream moves on. The analysis stays here:
the issue draft carries at most one pointer to the likely place in the upstream code (ADR-0013, amendment of
2026-12-11).

## Workaround

What this repository does about it.

- `path/to/File.kt`: the code carrying `UPSTREAM: UP-NNNN`, one bullet per marker location.

## Removal criteria

The observable upstream change that makes the workaround unnecessary, for example a released version that contains
the fix.

## How to verify removal

A concrete command or test that proves the defect is gone once the workaround is removed.

## Prior reports

Required once the status leaves `open`: `checkUpstreamRecords` fails a record without it and fails an empty one. Optional
before. For each publication (the issue, the forum topic, a comment, the pull request) give the date, where the search
ran (the project's issues, pull requests, discussions and forum), the queries, and the result, with a link to each
related report and how it differs from this defect. When a report of the same problem exists, link it and add to it
instead of opening a duplicate. When no search was recorded, say so plainly instead of inventing one.

## Contract

Required for a record whose upstream fix pull request this repository prepares, from the first draft of the fix on, and
deleted otherwise (ADR-0013, amendment of 2026-12-11). `checkUpstreamRecords` does not check it: the author confirms it
when approving the final diff and text. Core is the upstream code that the fix builds on or replaces. As bullets:

- each difference from core;
- the boundary rule that everything else behaves as core, as the documentation of the fix states it, with its commit;
- each rejection that the fix adds where core would give a silent wrong result;
- each change of the contract, with the author's decision and its date, a widening marked `widens the contract`;
- each open question to the maintainers about the intent of a core behaviour, linked once asked.

## Local CodeRabbit review

Optional in the template, required by ADR-0013 before a pull request goes to an upstream repository that runs CodeRabbit,
and deleted otherwise. One entry per review run, with:

- the date and the CLI version that `coderabbit --version` printed right before the run, checked against the pin in
  `mise.upstream.toml` (ADR-0013, amendment of 2026-12-08);
- the upstream repository, the base revision (the full SHA passed to `--base-commit`) and the reviewed head;
- the mode, OSS or Free, and how it was determined;
- every finding with whether it is inside the contract (section Contract) and with its resolution: fixed with the
  commit, or kept by the author's decision with the date and where the pull request answers it (ADR-0013, second
  amendment of 2026-12-10 and amendment of 2026-12-11). A run without findings says so.

## Upstream issue draft

Optional. The issue text for the upstream maintainers, filled from `docs/templates/upstream-issue.md`.
