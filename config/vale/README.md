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

The gates never download anything at lint time: the style is pinned to one release, reviewable in a pull request and
available offline (ADR-0019). Vale's own package download is not used, and `.vale.ini` sets no `Packages` key.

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

1. Find the newest release that is at least seven days old, the cooldown that Renovate enforces. If it is `v0.7.2`,
   there is nothing to do.

   ```shell
   gh release list -R vale-cli/Google
   ```

2. Read the change at `https://github.com/vale-cli/Google/compare/v0.7.2...<new>`: a rule that changed its type or
   level, and any new rule, matter most. Get the author's approval of the new release in the pull request.
3. Download `Google.zip` of the new release into an empty directory, check that the archive holds only rules of the
   types above, delete `styles/Google/` and extract the archive from the repository root:

   ```shell
   unzip -q <empty directory>/Google.zip -d config/vale/styles
   ```

4. Run the verification above against the new tag commit, and update the release, date, tag commit and checksum in this
   file.
5. Review the levels in `.vale.ini` against changed and new rules (every Google rule is an error, a warning or off, each
   switched-off rule with a reason), then run both gates over the whole scope as `docs/tooling.md` (section Prose and
   spelling) describes.

Check whenever Renovate proposes a Vale update. No Renovate manager tracks the style, for the reason `docs/tooling.md`
gives for the vendored DCB skill.

## Vocabulary

`styles/config/vocabularies/Courses/accept.txt` holds the canonical spellings of product names and the accepted domain
terms, one regular expression per line, sorted case-insensitively without the `(?i)` prefix. An exact entry such as
`Axon Server` makes `Vale.Terms` enforce its case everywhere, sentence starts included, and a `(?i)` entry accepts a
word in any case: a generic word such as `buildpack`, a name whose lowercase form is also a literal value, such as
`gradle` in the front matter of an upstream record (Vale checks front matter values, and `TokenIgnores` does not reach
them), and `Axoniq`, whose only check is the `Courses.Axoniq` rule. `reject.txt` holds the forms that are always wrong, which `Vale.Avoid` reports. Commands, paths, flags and
identifiers belong in code spans, which Vale does not check, and not in the vocabulary.
