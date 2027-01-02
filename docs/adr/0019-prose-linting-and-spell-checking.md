---
status: "accepted"
date: "2027-01-02"
decision-makers: ["repository author (decision of 2026-11-27, quick task 261127-d2o)"]
---

# ADR-0019: Vale lints the documentation prose, typos checks the spelling and a letter check keeps every file English

## Context and Problem Statement

No gate checked prose, spelling or terminology. The project's value is the precise explanation of Dynamic Consistency
Boundaries, so terminology drift (`AxonServer`, `Axon-Server`, two spellings of the vendor name) and plain misspellings
in the documentation are a quality risk of their own. The constraints that apply:

- Every tool is pinned through `mise.toml` with `locked = true`, and the configuration of every required gate is a
  governed path (ADR-0041).
- The repository has no npm toolchain yet; the first `package.json` arrives with the frontend in Phase 5.
- The gate must be low-noise: a gate that reports hundreds of findings on the existing text is switched off sooner or
  later.
- Prettier owns the layout of Markdown, so a prose gate checks words and not formatting.
- A lint run must be fast enough for the pre-commit hook and must not run code that is fetched at lint time.

## Decision Drivers

- Terminology is enforced by a project vocabulary, not by convention.
- The gate is reproducible and offline: exact versions, checksums and no downloads at lint time.
- Few findings on correct text; every disabled rule has a recorded reason.
- One entry point for the hook and for CI, so a pass locally means a pass in CI.

## Considered Options

- Vale with one style package (chosen): a prose linter with a vocabulary, per-rule levels and per-path scopes, shipped
  as one binary.
- textlint: it needs Node and an npm plugin supply chain, and the repository has no `package.json` yet.
- LanguageTool: a Java server that is heavy to run and noisy on technical prose.
- Harper: young and focused on editor use; revisit for the editor only.
- markdownlint: it checks Markdown structure, which overlaps Prettier.
- For spelling, typos (chosen): a dictionary of known misspellings that understands identifiers, in one binary.
- For spelling, cspell: it needs npm, and its word-list approach is noisy on identifiers.
- For spelling, codespell: it needs Python and is less aware of identifiers.
- For the style, the Google style (chosen) against the Microsoft style. Over the 41 documents in scope at adoption,
  Google raised 42 errors that are not spelling errors, 39 of them from `Google.Quotes`, which is switched off below;
  Microsoft raised 422, 364 of them from `Microsoft.Contractions`, which demands contractions at error level.
- For the scope, a section header that lists the documents to lint (chosen) against `IgnoredPaths`, a key of Vale since
  3.29.0 that lists the paths to leave out.
- For distribution, vendoring the style at a pinned release with checksum and blob verification (chosen) against Vale's
  package download in the hook or in CI, which at adoption ran unpinned third-party content at lint time. Since 3.29.0
  Vale can pin a package to the digest of its archive, which could replace the copy or stand beside it.

## Decision Outcome

Chosen: Vale with Vale core and the Google style, and typos, both gating the pre-commit hook and the CI Lint job, from
exact pins in `mise.toml` with checksums in `mise.lock`. At adoption these were Vale 3.28.1, the style v0.7.2 and typos
1.52.2, the newest releases that had passed the cooldown of
[ADR-0046](0046-seven-day-renovate-cooldown-and-its-exceptions.md).

**Scope of Vale.** The section header of `.vale.ini` selects `README.md`, `docs/**/*.md` and `.github/**/*.md`; the
planning artifacts under `.planning/` and the agent files under `.claude/` are never linted. The scope lives in this one
governed place: both entry points pass every Markdown file and Vale lints only the matched ones. Both run
`vale --no-global --no-skip --config .vale.ini`. The global Vale configuration and every other configuration file name
are ignored, and the run fails when a rule or a setting cannot run.

`IgnoredPaths` is not set. It keeps a file out of the lint even when the command names it, and no file needs that today.
A verbatim text of a third party is kept out by its place. A code of conduct, for example, can stand in the repository
root: GitHub finds it there, and of the files in the root the section header selects only `README.md`. Linting every
Markdown file and leaving paths out with the key would catch a new document outside `docs/` and `.github/` at once. But
on 2027-01-01, apart from the files of Claude Code and GSD, the section header left out only two documents: `AGENTS.md`,
which is written for an agent, and `config/vale/README.md`.

**Distribution of the style.** The Google style stays a copy in the repository, and `.vale.ini` sets no `Packages`. Vale
can also install a package that is pinned to the digest of its archive, with the command `vale sync`. Such a pin helps
in neither place:

- Instead of the copy, every new worktree and every CI Lint job would have to download the style before its first lint,
  and a pull request with a new release would show a new address and digest instead of the changed rules.
- Beside the copy, it would replace only the checksum and the extraction commands of an update, and it would not guard
  the copy. A lint run compares the pin only with the record that `vale sync` leaves in the tree and git ignores, so in
  a new checkout a pin and a copy of different releases pass.

For the same reason no Renovate manager tracks the style. Its pull request would change the pin and not the copy, and
the checks would pass with the old rules.

**Scope of typos.** Every tracked file except the exclusions of `_typos.toml`: the GSD planning artifacts, the vendored
copies (the DCB skill and the Google style), the TypeID test vectors, licence texts, generated files and lockfiles,
rendered diagrams, the changelog that release-please writes, and `*.jar` binaries. Both entry points run
`typos --isolated --config _typos.toml --force-exclude`, because without `--isolated` a nested configuration file is
discovered from each file's parents and can silence findings. The locale stays at the default `en`, which accepts the
British and American spellings; the prose is British and no variant rule exists. An upstream issue draft is the
exception: it keeps the conventions of the upstream project's issue template (decision of 2026-11-27, quick task
261127-d2o).

**Severity.** An error fails the hook and CI; a warning is shown and does not fail. Every rule of the Google style is an
error, a warning or off, and the reason for each deviation from the defaults is a comment in `.vale.ini`:

- Errors, at the defaults: `Vale.Spelling`, `Vale.Terms`, `Vale.Avoid`, `Vale.Repetition` and the Google rules for
  spacing, slang, exclamation marks, periods, optional plurals, times, Latin abbreviations (the prose writes "for
  example"), gender and gender bias. `Courses.Axoniq` is an error as well.
- Warnings: `Google.Will`, `Google.We`, `Google.FirstPerson`, `Google.HeadingPunctuation`, `Google.Ranges`,
  `Google.AltText`, `Google.LinkText`, `Google.TableHeadings`, `Google.TableHeadingPunctuation`, three rules lowered
  because their findings are a matter of taste or valid British usage (`Google.EmDash`, `Google.Units` and
  `Google.LyHyphens`), and two suggestion-level rules raised because they agree with how the documentation is written
  (`Google.Placeholders` and `Google.UIElements`).
- Off, with a reason each: the rules that prescribe American spelling, quote punctuation, American dates, the serial
  comma, Title Case or sentence case headings that MADR fixes, capital letters after colons, Google's product
  vocabulary, ordinals, ellipses and contractions, and the suggestion-level rules (acronyms, parentheses, passive voice,
  semicolons, anthropomorphism, timelessness, excessive claims and jargon), which raised 2,222 suggestions over the 41
  documents. Later suggestion-level rules are off where their advice does not fit: those on code samples, the case of
  list items, slashes, file types, the length of alternative text, phone numbers and labels in a user interface.

**Vocabulary.** `config/vale/styles/config/vocabularies/Courses/accept.txt` holds the canonical spellings of product
names as exact entries, so `Vale.Terms` enforces their case everywhere, and generic domain words as `(?i)` entries that
accept any case. `reject.txt` holds forms that are always wrong, such as `AxonServer`, which `Vale.Avoid` reports.
Commands, paths, flags and identifiers belong in code spans, where Vale checks neither spelling nor terms, and not in
the vocabulary.

**Vendor name.** The prose writes the vendor's name as "Axoniq", the spelling on the vendor's own website. The form `AxonIQ`
survives only in GitHub organisation paths such as `AxonIQ/AxonFramework`. The project rule `Courses.Axoniq` reports
`AxonIQ` in prose unless a path or URL segment character follows it, and the vocabulary accepts the name in any case so
that the rule is its only check.

**Governance.** `.vale.ini`, the vendored style `config/vale/styles/Google/**`, the project rules
`config/vale/styles/Courses/**` and `_typos.toml` are governed paths with one Claude Code ask rule each. The vocabulary
is not governed (author decision of 2026-11-27): adding a term needs no governance label, and a broad entry shows in the
reviewed diff like a suppression marker does.

Amendment of 2026-12-23 (decision D2 of quick task 261212-hgh of 2026-12-12, recorded by quick task 261222-x36): a
third gate, the `latin-script` step of `scripts/lint.sh`, checks by their letters that the artifacts are in English. It
flags a letter outside the Latin script. Its scope is wider than that of Vale and typos: every tracked file and file
name, with the planning artifacts under `.planning/` and the agent files under `.claude/` included. Vale and typos leave
those out because of generated noise, and this check has no such noise there. The text of conversations lands in the
planning artifacts, as decisions, quotes and todo titles, so a phrase in another language is likeliest there, and leaving
them out would blind the gate where it matters most. The content of a binary file, one that holds a NUL byte, is out of
scope.

### Consequences

- Good, because terminology is consistent and checked, and the pre-commit hook catches a misspelling before CI does.
- Good, because a lint run needs no network: the style is a pinned copy in the repository, and at adoption the run took
  about one second over the whole repository (0.3 s for 309 Markdown files with Vale and 1.1 s for 667 files with typos).
- Bad, because the vendored style is updated by hand, with the steps of the update-dependencies skill.
- Bad, because a product name that starts a sentence keeps its canonical case, so a name such as "mise" cannot be
  capitalised there.
- Bad, because `Vale.Terms` also reads the front matter values of a Markdown file and `TokenIgnores` does not reach
  them, so a name whose lowercase form is a literal value, such as `gradle` in an upstream record, is accepted in any
  case.
- Bad, because the scope lists the documents to check, so a new document outside `docs/` and `.github/` is not
  linted until someone adds it to the section header.

### Confirmation

The `typos` and `vale` steps of `scripts/lint.sh`, which the CI Lint job runs
([ADR-0036](0036-one-lint-script-for-local-and-ci-runs.md)), run both tools, and the lefthook pre-commit hook runs the
same two steps on the staged files. `checkClaudeGovernanceSettings` checks the ask rules of the governed configuration.
A deliberately misspelled word and a rejected term in a scratch file under `docs/` fail both entry points, and the same
text under `.planning/` passes. A line of `.vale.ini` that names a missing rule fails the `vale` step, because
the step passes `--no-skip`, which `scripts/test-lint.sh` checks. The hook runs Vale only when a Markdown file is
staged, so CI is the one that always notices such a line. These probes are never committed. The
`latin-script` step of `scripts/lint.sh`, with its cases in `scripts/lint/test-latin-script.sh`, confirms the amendment.

## More Information

- Research record of 2026-11-27: Vale 3.28.1 (published 2026-11-19), typos 1.52.2 (2026-11-11) and the Google style
  v0.7.2 (2026-11-12, MIT). The Vale release of 2026-11-26 is inside the cooldown. The vendor name was checked on
  https://www.axoniq.io/.
- Vale 3.27 installs tree-sitter grammars and non-English language models through its package download command; neither
  is needed for English Markdown, so nothing of the kind is vendored.
- Revisit this decision when Harper matures for editor use, and when the documentation site adds MDX in Phase 4 or 5.
  Revisit `IgnoredPaths` when a text that must not be linted has to live in a directory that the section header selects.
- Quick task 261127-d2o took this number, so the Phase 3 decision records that plan 03-20 reserves move to ADR-0020
  through ADR-0024.
- Updated on 2026-12-17 (quick task 261217-kf1): no decision changed. The exception for upstream issue drafts, decided
  on 2026-11-27 and until now stated only on the tooling page, is written in the Decision Outcome, and the page cites it
  (ADR-0029, rule 2).
- Updated on 2026-12-19 (quick task 261219-p72): no decision changed. The update steps of the vendored Google style
  moved from `config/vale/README.md` into the update-dependencies skill (ADR-0048). The README keeps the pinned release,
  the verification and a start line for people.
- Updated on 2026-12-29 (quick task 261229-kne): no decision changed. The pre-commit hook runs the `typos` and `vale`
  steps of `scripts/lint.sh` with `--staged` instead of a copy of each command, and `_typos.toml` and `.vale.ini` no
  longer describe the commands (ADR-0029, rule 2).
- Updated on 2026-12-30 (quick task 261230-9bo): the `vale` step passes `--no-skip`. Since Vale 3.33 a rule whose
  pattern does not finish within two seconds is skipped on that file with a warning, and the run fails only when that
  happens on more than three files. A setting that names a missing rule gives a warning too. Without the option the gate
  could therefore pass without having checked. The same task took in the Google style v0.8.0 with 14 new rules. Its four
  new warnings keep their level, and of its ten new suggestion-level rules two became warnings and eight are off. The
  statements on path exclusion, package pins and code spans describe Vale 3.33.1.
- Updated on 2027-01-01 (quick task 270101-i7b): two features of Vale 3.29.0 had passed the cooldown, `IgnoredPaths` and
  the digest of a package. Both were tried with Vale 3.33.1, and neither is used, for the reasons in the Decision
  Outcome.
  - `IgnoredPaths` works with the command of the `vale` step, for all files and for the staged ones. A misspelled word
    failed under `docs/` and passed under an ignored path that the command named. The Contributor Covenant 3.0, a likely
    code of conduct for GH-03, fails under `.github/` with two spelling errors and is not linted in the root.
  - `vale sync` refused an archive with another digest, and with the right one it wrote the same bytes as the copy. With
    the pin of the style v0.9.0 beside the copy of v0.8.0, the lint run of a new checkout passed.
- Updated on 2027-01-02 (quick task 270102-hko): no decision changed. The versions of the Decision Outcome are those of
  the adoption, because `mise.toml` and `config/vale/README.md` hold the present ones. `.vale.ini`, `_typos.toml`, the
  vendor name rule, `scripts/lint.sh` and `scripts/lint/latin-script.sh` cite this record and no longer repeat it. That
  the rule on Latin abbreviations agrees with the prose stood only in `.vale.ini`, and it stands here now.
