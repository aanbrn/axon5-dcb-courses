---
status: "accepted"
date: "2026-12-30"
decision-makers:
  [
    "repository author (decision D-32 and the section on the dependency-update advisory of ADR-0013, moved by quick task 261216-ano, 2026-12-16)",
  ]
---

# ADR-0031: A dependency update names the upstream workarounds that it may make removable

## Context and Problem Statement

A workaround for an upstream defect is temporary. Its record says when it can go: the Removal criteria section of a
record, which [ADR-0013](0013-upstream-records-and-workaround-markers.md) defines. The criteria are usually met outside
this repository, by a new version of the product that the workaround covers for.

The author who reviews a version bump, whether Renovate opened it or a hand did, cannot be expected to remember which
workarounds depend on the product that moved. The question is how a dependency update reminds the author of the
workarounds it may make removable, without noise and without write access (UPS-04).

## Decision Drivers

- A dependency update surfaces the workarounds it might make removable, without noise and without write access.

## Considered Options

- A targeted CI check on pull requests that prints the affected records in the job summary and as a warning annotation
  (chosen).
- A pull request comment.
- A static note in the Renovate pull request body.

## Decision Outcome

Chosen option: "a targeted CI check with job summary and annotation", because it needs read-only permission, posts
nothing and names only the records that the change touches, so the reminder comes at the moment a dependency moves.

The check reads the records of [ADR-0013](0013-upstream-records-and-workaround-markers.md): their `product` key, their
`status` and their Removal criteria section.

`scripts/upstream/changed-dependencies.sh`, run by the `Upstream records advisory` job of `ci.yml`, compares the pinned
versions between the base and the head revision: the keys of the catalog and of the `[tools]` table of `mise.toml`, the
mise version (`min_version` of `mise.toml`, reported as the key `mise`), the Gradle wrapper, `.java-version`,
`.nvmrc` and the `uses:` lines of the workflows and of the local actions they call. For each record that is not settled
(ADR-0013) and whose `product` equals a changed key, it prints the removal criteria in the job summary and as a warning
annotation. It has read-only permissions, never fails on a match and posts no comment.

When a key changed, it reads the records from the export of the Gradle task `exportUpstreamRecords` (ADR-0013), so a
record added in the same change is judged as merged. A record that fails the check, an export without a value that the
script needs and a failed git command fail the job and never look like "no record affected". In what the script
writes, record text is escaped so that it cannot inject a workflow command. A base that is not in the checkout, as after
a force push, skips the advisory with exit 0, because the job sits under the required `ci-success`.

The mise version is a key of its own because the advisory first compared only the `[tools]` table of `mise.toml`. A pull
request that bumps mise changed no key, so a record about mise itself, such as UP-0019, never showed (debug session
`ci-tool-download-checksum`, 2026-12-01).

### Consequences

- Good, because a Renovate or hand-made version bump shows which workarounds to re-test, with their removal criteria, in
  the pull request.
- Bad, because the advisory matches version keys, so a record about a product without a pinned key (colima, GSD) never
  matches, and the record says so itself.
- Good, because the reminder of ADR-0013 names every record that is fixed upstream while its workaround remains,
  whatever its product, which covers the records the advisory cannot match.
- Bad, because the job sets up Java and Gradle, so it takes longer than the script alone, and a version change that
  breaks the build logic fails it together with the `build` job.

### Confirmation

- `scripts/upstream/test-changed-dependencies.sh` runs with the other shell tests in CI, and the `Upstream records advisory`
  job runs the script on every pull request.

## Pros and Cons of the Options

### A targeted CI check with job summary and annotation

- Good, because it needs read-only permission, posts nothing and shows only the records that the change touches.
- Bad, because it is visible only to someone who opens the job or the pull request checks.

### A pull request comment

- Good, because it sits in the conversation of the pull request.
- Bad, because it needs write permission on pull requests, which the workflows avoid, and a comment from a job is one more
  thing to maintain.

### A static note in the Renovate pull request body

- Good, because it needs no job.
- Bad, because it is not tied to what the change touches, so it cannot name the records that the update affects.

## More Information

- Decision D-32 and the requirement UPS-04.
- This ADR supersedes the section on the dependency-update advisory of ADR-0013. Quick task 261216-ano moved that section
  here on 2026-12-16, so that each ADR has one reason to change (ADR-0029).
- Update of 2026-12-26 (quick task 261226-q85): the script read the front matter of the records by rules of its own. It
  now reads the export of the check that owns those rules (ADR-0029), always compares with `HEAD`, and fails when a read
  fails. Which statuses settle a record now stands in ADR-0013 alone. What it reports did not change.
- Updated on 2026-12-30 (quick task 261230-oqs): no decision changed. The pins of `setup-gradle` and `mise-action` moved
  from the workflows into local actions, so the script reads the `uses:` lines below `.github/actions/` too.
- Revisit the advisory when records matching a product without a pinned key become common (then a key for it is needed).
