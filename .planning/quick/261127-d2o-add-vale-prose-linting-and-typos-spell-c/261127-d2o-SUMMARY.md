---
phase: quick-261127-d2o
plan: 01
subsystem: tooling
tags: [vale, typos, prose-lint, spell-check, governance, lefthook, ci, adr]
requires: []
provides:
  - "Vale 3.28.1 and typos 1.52.2 pinned and locked, gating the pre-commit hook and the CI Lint job"
  - "Google Vale style v0.7.2 vendored byte for byte under config/vale/styles/Google"
  - "Courses vocabulary and the Courses.Axoniq rule; _typos.toml with five narrow exceptions"
  - "ADR-0019; Phase 3 ADR reservations moved to ADR-0020..ADR-0024"
affects: [03-19, 03-20, 03-23, docs, ci]
tech-stack:
  added: [vale 3.28.1, typos 1.52.2, Google Vale style v0.7.2]
  patterns: ["vendored style, no runtime downloads", "scope selected by the .vale.ini section header", "typos --isolated --config"]
key-files:
  created:
    - .vale.ini
    - _typos.toml
    - config/vale/README.md
    - config/vale/styles/Google/
    - config/vale/styles/Courses/Axoniq.yml
    - config/vale/styles/config/vocabularies/Courses/accept.txt
    - config/vale/styles/config/vocabularies/Courses/reject.txt
    - docs/adr/0019-prose-linting-and-spell-checking.md
  modified:
    - mise.toml
    - mise.lock
    - REUSE.toml
    - NOTICE
    - .editorconfig-checker.json
    - build-logic/src/main/kotlin/courses.root.gradle.kts
    - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/FormattingFunctionalTest.kt
    - governance/governed-paths.txt
    - .claude/settings.json
    - lefthook.yml
    - .github/workflows/ci.yml
    - docs/tooling.md
decisions:
  - "Vale 3.28.1 with Vale core and the Google style v0.7.2 vendored (no runtime downloads) lints README.md, docs/**/*.md and .github/**/*.md; typos 1.52.2 checks every tracked file except the commented exclusions"
  - "Governed: .vale.ini, config/vale/styles/Google/**, config/vale/styles/Courses/**, _typos.toml; the vocabulary is not governed (author decision 4)"
  - "Prose writes Axoniq; Courses.Axoniq flags AxonIQ outside GitHub organisation paths and the vocabulary accepts the name in any case so the rule is its only check"
  - "Gradle and Renovate are case-insensitive vocabulary entries because Vale checks front matter values and TokenIgnores does not reach them"
metrics:
  duration: "about 1h45m"
  completed: "2026-11-27"
  tasks: 3
  files: 120
status: complete
actuals:
  tokens: 150000
  tasks: 3
  commits: 3
plan_head_before: 1b2d834b8d97e220d43fcfa5e06f4c4c82797e40
plan_head_after: def223913c0836d589ff35a8276394cee082a212
---

# Phase quick-261127-d2o Plan 01: Vale and typos as gated checks Summary

Vale 3.28.1 (Google style vendored at v0.7.2, project vocabulary and an Axoniq rule) and typos 1.52.2 now gate the
pre-commit hook and the CI Lint job, with zero findings over their full scopes, governed configuration and ADR-0019.

## Commits

- `27b21b9` build: pins, lock, vendored Google style, `.vale.ini`, vocabulary, `_typos.toml`, REUSE and NOTICE, formatting
  boundary with its functional test, governance entries and ask rules, tooling inventory rows (Task 1, tracer).
- `d19c7ec` docs: every finding resolved (Task 2).
- `def2239` ci: lefthook jobs, Lint job steps, `docs/tooling.md` section, ADR-0019, Phase 3 ADR renumbering (Task 3).

## Provenance and verification results

- mise.lock gained only the `[[tools.typos]]` and `[[tools.vale]]` blocks (insertions only); the eight checksums equal the
  plan's table and the GitHub release asset digests. `mise install` installed both; `vale --version` prints 3.28.1 and
  `typos --version` prints 1.52.2.
- Linux-x64 archives downloaded into scratch directories: SHA-256 equals the lock entries (vale `068954ad...`, typos
  `3b13d129...`). `gh attestation verify` with the default predicate and with `--repo` returned 404 / "no attestations
  found": the attestations that exist are GitHub release attestations (predicate `in-toto.io/attestation/release/v0.2`),
  not build provenance. `gh release verify-asset v3.28.1 <archive> -R vale-cli/vale` and
  `gh release verify-asset v1.52.2 <archive> -R crate-ci/typos` both printed "Verification succeeded" (archive digest
  matches the attested release assets, tag resolved to `58f0dbfb...` and `6b8d5532...`). No file changed.
- Google style: `Google.zip` SHA-256 `c1f61ae1c4cee3f2c2ffb2912fbbdff48a02c0e47e114dfd6435b15438171d97` as expected. The
  archive has 40 entries, one of which is the `Google/` directory entry, so 39 files extract (36 rules, `meta.json`,
  `vocab.txt`, `LICENSE`); the plan's check `ls config/vale/styles/Google | wc -l` prints 40 is off by one and prints 39.
  All 39 blobs equal the tree of tag commit `a52f66760a243816c8004d3b57399d62100ebf18` (`Google/LICENSE` equals the root
  `LICENSE`), checked on the working tree before the commit and on the committed tree after. No rule extends `script`
  or `metric`.

## Finding counts

Vale, `--output line` over all tracked Markdown, at the end of Task 1 (with the `Courses.Axoniq` rule and the initial
vocabulary): 196 lines, namely Vale.Spelling 99, Vale.Terms 57, Courses.Axoniq 34, Google.Will 4, Google.LyHyphens 2
(the plan expected about 140; the Axoniq rule and Vale.Terms reported each prose occurrence twice, and a refined token
reduced the Axoniq reports to 29 before Task 2 started). typos at the end of Task 1: 6. After Task 2: Vale 0, typos 0.

## Vocabulary

`accept.txt` has 75 entries (47 exact, 28 case-insensitive); `reject.txt` has 2 (`AxonServer`, `Axon-Server`).

- Product, tool and person names, exact case: actionlint, Awaitility, Axon Framework, Axon Server, codespell, colima,
  Corepack, Crockford, cspell, detekt, Develocity, Docker Compose, Dokka, Dynamic Consistency Boundar(y|ies), Edsger,
  Gathier, gitleaks, GSD, IntelliJ, Javadoc, Justfile, JVMs, KDoc, Konsist, Kotest, Kotlin, Kover, ktfmt, lefthook,
  Liberica, Liskov, logback, mise, Paketo, POMs, Qodana, Ryuk, shadcn, shellcheck, shfmt, Structurizr, taplo, Temurin,
  Testcontainers, textlint, TypeID, zizmor.
- Generic words, `(?i)`: automerge, buildpack, classpath, configurer, decompile, diffable, dotfile, healthcheck, heredoc,
  lexing, recompile, rescan, subagent, subproject, subshell, swimlane, todo, unvetted, upcaster, vendoring.
- Names accepted in any case on purpose: Axoniq (the Courses.Axoniq rule is its only check; with an exact entry
  `Vale.Terms` flagged URLs and `AxonIQ/<repo>` paths that `TokenIgnores` could not hide), Gradle and Renovate (the
  `product` front matter value of upstream records is the literal `gradle` or `npm:renovate`, Vale checks front matter
  values, and neither `TokenIgnores` nor `BlockIgnores` reaches them), grype, syft, trivy and pipx and uv (tool names
  that the docs write as command names).
- Vendor checks of casing: colima is written `Colima` in the README heading and `colima` for the command; the repository's
  dominant prose form is lowercase and the plan prescribes it, so the entry is exact lowercase (one sentence-start
  `Colima's` in `docs/upstream/0011` was reworded). logback is written lowercase in its own README body ("About logback"),
  so the entry is exact lowercase.
- Possessives of accepted names (`subagent's`, `buildpack's`, `Qodana's`) pass without extra entries.

## `_typos.toml` exceptions

All five are `extend-ignore-re` patterns, each proved with `git grep` to match nothing but its finding:

| Pattern | Silences |
| --- | --- |
| `` `-Pagent` `` | `.claude/CLAUDE.md:151`, the Gradle project property `-Pagent` (`Pagent`) |
| `mis-set` | spike findings README line 75 (`mis`) |
| `are ANDed` | `UnsubscribeStudentSlice.kt:46` KDoc (`Ded`) |
| `tools\.jackson\.databind\.ser\.std\.` | `CoursesJsonModule.kt:18-19` imports (`ser`) |
| `clea\\\\nup` | `scripts/governance/test-ask-governed-merge.sh:429`, a deliberately mangled test input (`clea`) |

The exclusions are the plan's list (`/.planning/`, the vendored DCB skill, `/config/vale/styles/Google/`, the TypeID
vectors, `/LICENSES/`, both lockfile locations, `compose/versions.env`, rendered SVGs, `CHANGELOG.md`, `*.jar`).

## Level changes beyond the plan's table, and inline Vale comments

- No level change beyond the Task 1 table.
- One Vale comment pair, in `docs/upstream/0013-axon-server-dcb-context-flag.md`: `<!-- vale Vale.Spelling = NO -->` and
  `= YES` around the draft heading `### Axon Server 2026.1.8: GET /v1/public/context reports dcbContext false for ...`,
  because the heading is the published forum title verbatim and names `dcbContext` as plain text. The same word is code
  formatted in the record's own title (line 15) and in the link label (line 79).
- No `vale off` marker anywhere.
- Axoniq normalisation (orchestrator note 2): 29 prose occurrences rewritten in 11 files; one quoted IDE label (`Report to
  AxonIQ`, ADR-0018) kept verbatim in a code span. The upstream records changed only outside the posted text (record
  title, symptom sentence, "Target" paragraphs, maintainer attribution).

## Probe outputs (never committed)

- `docs/` and `.github/` probe "The AxonServer stores teh events.": `Vale.Avoid` (AxonServer) and `Vale.Spelling` (teh),
  exit 1 each; the same text in `.planning/`: 0 files linted, exit 0.
- `zz-typos-probe.txt` "recieve": exit 2; the same word in `.planning/`: exit 0.
- Offline: the Vale binary with `HTTPS_PROXY` and `HTTP_PROXY` pointing at a closed port linted `docs/tooling.md` with no
  network error (exit 0).
- Hook: staging a `docs/zz-probe.md` with the probe sentence and running `lefthook run pre-commit --no-auto-install`
  failed the `typos` and `vale` jobs; unstaged and deleted, `git status` clean.

## Verification

- `./gradlew :build-logic:functionalTest --tests ...FormattingFunctionalTest`: all 13 tests pass, including the new
  `a vendored Vale style is never formatted` (red first, then green).
- `./gradlew build -x :build-logic:functionalTest`, `checkClaudeAskRules checkToolingInventory checkAdrs checkNotice
  checkUpstreamRecords`, `reuse lint`, `editorconfig-checker`: pass.
- Every Lint-job step run locally through `mise x --` on the committed tree: actionlint, zizmor (online, with the
  token), shellcheck, editorconfig-checker, reuse, typos, Vale, the renormalisation snippet, the Renovate config
  validator, `docker compose config --quiet` and the shell tests all pass.
- Qodana: `scripts/qodana.sh` on the final commit ran (Docker answered, colima): 0 problems detected, exit 0, so no
  exclusion of the vendored style in `qodana.yaml` was needed and `qodana.yaml` is unchanged.
- Grep gates: `grep -cE '^(vale|typos) = ' mise.toml` 2; `mise.lock` blocks 2; governed entries 4 and ask rules 4 (the
  plan's three `config/vale/**` entries became four narrower ones per author decision 4); `Packages` key 0; `sync`
  guard 0 in both files; ADR-0019 title 1; Phase 3 counts: `0019` 0 in 03-19, 03-23 and ROADMAP.md and 1 in 03-20,
  `0024` 3 in 03-19, 12 in 03-20 and 1 in ROADMAP.md. `.planning`, `.claude`, `backend` and `scripts` are unchanged
  between the Task 1 and Task 2 commits.
- `scripts/doctor.sh` needed no change: its tool check reads `mise ls --current`, so the two new pins are covered.

## Deviations from Plan

### Auto-fixed issues

**1. [Rule 3 - Blocking] Release attestation verification command**
- **Found during:** Task 1 step 1
- **Issue:** `gh attestation verify` returns 404 for these archives because the attestations are release attestations.
- **Fix:** verified with `gh release verify-asset` instead; same trust result, no file changed.

**2. [Rule 1 - Bug] Plan count for the vendored style files**
- **Issue:** the plan expects 40 files; the archive's 40 entries include the directory, so 39 files exist.
- **Fix:** none needed beyond recording it; the blob comparison covers all 39.

**3. [Rule 1 - Bug] Functional test shape**
- **Issue:** asserting `UP_TO_DATE` for `spotlessPrettierCheck` cannot hold, because the ancestor directories
  `config/vale` and `config/vale/styles` are tracked inputs and appear as added.
- **Fix:** the test runs both checks, then `spotlessApply`, and asserts the vendored files are byte-identical afterwards.

**4. [Rule 1 - Bug] Courses.Axoniq token and vocabulary entry**
- **Issue:** `TokenIgnores` in the `.vale.ini` section hid `AxonIQ/<repo>` in prose but not in bare URLs, and exact
  `Axoniq` made `Vale.Terms` duplicate every report.
- **Fix:** the rule token excludes a following path character, the vocabulary entry is `(?i)Axoniq`, and the unneeded
  `TokenIgnores` key was removed.

**5. [Rule 1 - Bug] Front matter literals**
- **Issue:** Vale lints front matter values and no ignore key reaches them (`product: "gradle"`, `npm:renovate`).
- **Fix:** `(?i)Gradle` and `(?i)Renovate` vocabulary entries (see Vocabulary).

**6. [Rule 3 - Blocking] Editing a governed file with `sed`**
- During the work one `sed -i` on `.vale.ini` was attempted and denied by the permission classifier; the edit was redone
  with the Edit tool. No governed file was written by shell after that.

### Plan items adjusted by orchestrator notes (not deviations)

Governed paths and ask rules use `config/vale/styles/Google/**` and `config/vale/styles/Courses/**` instead of
`config/vale/**`; the prose is normalised to Axoniq with a project rule.

## Deferred Issues

- Stale ADR numbers in executed or reference documents that the plan does not list: `03-09-PLAN.md` lines 54-55 and
  `03-RESEARCH.md` line 1114 still name ADR-0018..ADR-0022 and ADR-0023 in their pre-renumbering form. Left as written
  (historical records); plan 03-25's reservation of ADR-0023 was already superseded by quick task 261126-pf1.

## Known Stubs

None.

## Threat Flags

None. The only network access added is the two release downloads through mise (checksums locked), covered by T-d2o-01.

## Self-Check: PASSED

- `.vale.ini`, `_typos.toml`, `config/vale/README.md`, `config/vale/styles/Courses/Axoniq.yml`, both vocabulary files and
  `docs/adr/0019-prose-linting-and-spell-checking.md` exist; 39 vendored Google files are tracked.
- Commits `27b21b9`, `d19c7ec` and `def2239` are ancestors of HEAD; the commit count since `plan_head_before` is 3.
