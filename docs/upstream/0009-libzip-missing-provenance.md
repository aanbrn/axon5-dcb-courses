---
id: "UP-0009"
product: "npm:renovate"
product-version: "44.252.8"
status: "reported"
workaround: true
upstream: ["https://github.com/yarnpkg/berry/issues/7182"]
reported: "2026-06-08"
updated: "2027-01-01"
---

# UP-0009: `@yarnpkg/libzip@3.2.2`, pulled by Renovate, was published without provenance

## Symptom

mise installs the `npm:renovate` tool with npm's `trustPolicy=no-downgrade`, which refuses a package whose release
lost the provenance attestation that an earlier release had. Renovate depends transitively on `@yarnpkg/libzip`, whose
releases 3.2.0 and 3.2.1 carry npm provenance attestations while 3.2.2 does not, so the install of Renovate fails the
trust policy with a downgrade error for `@yarnpkg/libzip@3.2.2`.

## Minimal reproduction

No repository is needed, only the public npm registry:

```sh
for version in 3.2.1 3.2.2; do
  printf '%s: ' "$version"
  curl -fsS "https://registry.npmjs.org/@yarnpkg%2flibzip/$version" | jq -c '.dist.attestations'
done
```

Version 3.2.1 prints an attestations object, 3.2.2 prints `null` (checked on 2026-11-23: the registry also shows 3.2.2
as the latest release, published by a person and not by the release bot that published 3.2.0 and 3.2.1). Installing a
package that depends on 3.2.2 with a trust policy that rejects provenance downgrades then fails: a commenter on the
upstream issue reports `ERR_PNPM_TRUST_DOWNGRADE` for `@yarnpkg/libzip@3.2.2` from `pnpm dlx renovate` with the trust
policy `no-downgrade`.

## Root cause

Yarn's lead maintainer (`arcanis` on npm) published 3.2.2 by hand, without the provenance that the release bot adds. A
[comment of 2026-12-28][comment] on the upstream issue says why: the automatic publishing was broken on the day of the
release. The issue itself names another cause, a release commit whose `.yarnrc.yml` lacked `npmPublishProvenance: true`,
but that commit, `2eb9830716`, is on the main branch and has the setting. The release is the newest one, so every
Renovate version that depends on `libzip` with a compatible range resolves it.

[comment]: https://github.com/yarnpkg/berry/issues/7182#issuecomment-8154915282

## Workaround

An exact-version exception in the mise trust policy, approved by the author:

- `mise.toml`: `trust_policy_excludes = ["@yarnpkg/libzip@3.2.2"]` on the `npm:renovate` entry, carrying
  `UPSTREAM: UP-0009`. The exception names one version, so a later `libzip` release without provenance is rejected
  again.

## Removal criteria

Either of these makes the exception unnecessary:

- `@yarnpkg/libzip` publishes a release newer than 3.2.2 with provenance, and Renovate's dependency range resolves it
  (the upstream issue suggests exactly such a patch release), or
- a Renovate release stops depending on `@yarnpkg/libzip@3.2.2`.

## How to verify removal

Remove `trust_policy_excludes` from the `npm:renovate` entry in `mise.toml` and run
`mise install npm:renovate`. The exception is no longer needed when the install succeeds with the trust policy active,
and `curl -fsS https://registry.npmjs.org/@yarnpkg%2flibzip | jq -r '."dist-tags".latest'` names a version whose
`.dist.attestations` is not `null`.

## Prior reports

No search for an existing report was recorded at the time. The record reports through the existing issue
[yarnpkg/berry#7182](https://github.com/yarnpkg/berry/issues/7182), opened on 2026-06-08 by someone else, instead of
opening a new one. Nothing is published to it. Where and with which queries #7182 was found, and on which day, are not
recorded.

## Upstream issue draft

Not needed: `https://github.com/yarnpkg/berry/issues/7182` (opened 2026-06-08, open) is this defect, with the
verification command and a suggested fix. Add a reaction or a comment only after the author approves it
(plan 02-22).
