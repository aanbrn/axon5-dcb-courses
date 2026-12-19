# Vale configuration

`styles/Google/` is a byte for byte copy of the Google style for Vale and is never edited here. `styles/Courses/` and
`styles/config/vocabularies/Courses/` are the project's own rules and vocabulary. This README is the project's
provenance record for the vendored style and is not part of it. The rules and levels that apply are in `.vale.ini` at
the repository root, and the decision is ADR-0019.

## Source

- Repository: https://github.com/vale-cli/Google (formerly `errata-ai/Google`)
- Release: `v0.7.2` of 2026-11-12, asset `Google.zip` with SHA-256
  `c1f61ae1c4cee3f2c2ffb2912fbbdff48a02c0e47e114dfd6435b15438171d97`
- Tag commit: `a52f66760a243816c8004d3b57399d62100ebf18`
- Licence: MIT, "Copyright (c) 2018 - 2019 Joseph Kato"; the text is in `styles/Google/LICENSE` and
  `LICENSES/MIT.txt`, and `REUSE.toml` and `NOTICE` record it
- Approval: by the repository author on 2026-11-27

The style holds 36 rules of the types existence, substitution, conditional and capitalization, plus `meta.json`, an
empty `vocab.txt` and the licence. It has no script or metric rule, so it runs no code.

## Why vendored

Vendoring instead of Vale's package download is the decision of ADR-0019, so `.vale.ini` sets no `Packages` key.

## Verify

The checksum of the release archive:

```shell
gh release download v0.7.2 -R vale-cli/Google -p Google.zip -D <empty directory>
shasum -a 256 <empty directory>/Google.zip
```

prints the SHA-256 above. The blob ids that this command prints for every file below `styles/Google`:

```shell
git ls-files -s -- config/vale/styles/Google
```

equal those of the tag commit on GitHub, where the paths below `Google/` are the same and `Google/LICENSE` is the
repository's root `LICENSE`:

```shell
gh api 'repos/vale-cli/Google/git/trees/a52f66760a243816c8004d3b57399d62100ebf18?recursive=1' --jq '.tree[] | select(.type == "blob") | [.sha, .path] | @tsv'
```

## Update

No Renovate manager tracks the style. To update it, ask Claude Code to check the Google style for a new release. Claude
Code follows the steps of the update-dependencies skill, which also says when to check, and shows you the upstream
change. You approve the new release in the pull request and add the `governance-approved` label, because the style is a
governed path (ADR-0019).

## Vocabulary

`styles/config/vocabularies/Courses/accept.txt` and `reject.txt` hold one regular expression per line, sorted
case-insensitively without the `(?i)` prefix. ADR-0019 decides which terms go into each file, in which form, and which
belong in code spans instead: the Vocabulary and Vendor name paragraphs of its Decision Outcome and its Consequences.
