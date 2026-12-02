# OpenSSF Best Practices badge, "passing" level: draft answers for aanbrn/axon5-dcb-courses

Prepared 2026-12-02 against `origin/main` (head `#52`, "ci(ruleset): apply the main ruleset to administrators...").

Updated 2026-12-02 by quick task 261202-ar2, which adds the README section and `.github/CONTRIBUTING.md`; the three
affected rows, the summary and G-1 and G-2 describe the state once that change is on `main`.

**Criteria source.** The authoritative criteria file
[`criteria/criteria.yml`](https://github.com/coreinfrastructure/best-practices-badge/blob/main/criteria/criteria.yml) and the
English texts in
[`config/locales/en.yml`](https://github.com/coreinfrastructure/best-practices-badge/blob/main/config/locales/en.yml) of
`coreinfrastructure/best-practices-badge`, fetched on 2026-12-02. Level `0` (passing) has **67 active criteria**; none is
marked `future` or `obsolete`. The columns below come from that file: level (MUST / SHOULD / SUGGESTED), whether N/A is
allowed, and whether a URL is required for "Met" (`met_url_required`).

**Passing rule.** Every MUST must be Met or (where allowed) N/A. A SHOULD may be Unmet only with a justification. A
SUGGESTED may be Unmet freely. A criterion marked "URL required" needs a URL in the justification to count as Met. N/A on
`documentation_*`, `release_notes*` and `static_analysis` needs a justification; `static_analysis` needs a justification
for Met too.

**Base URL used below:** `https://github.com/aanbrn/axon5-dcb-courses` (shortened to `REPO` only in this note; every
link in the tables is written out in full).

## Summary

| Section        | Criteria | Met | Unmet | N/A |
| -------------- | -------: | --: | ----: | --: |
| Basics         |       13 |  13 |     0 |   0 |
| Change Control |        9 |   5 |     2 |   2 |
| Reporting      |        8 |   7 |     0 |   1 |
| Quality        |       13 |  13 |     0 |   0 |
| Security       |       16 |  12 |     0 |   4 |
| Analysis       |        8 |   5 |     1 |   2 |
| **Total**      |   **67** |**55**| **3** | **9** |

Unmet by level: 3 SUGGESTED (`version_semver`, `version_tags`, `dynamic_analysis`).

**Once this change is on `main`, every MUST is Met or N/A, so the project qualifies for "passing".** `release_notes`
still rests on an N/A whose official condition fits only loosely (G-3). See
[Blocking gaps](#blocking-gaps-and-smallest-fixes).

## Project-level fields

| Field                    | Value                                                                                                                                                                                                                                                                                                                                                      |
| ------------------------ | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Name                     | Axon 5 DCB Courses                                                                                                                                                                                                                                                                                                                                         |
| Description              | A reference implementation of the classic "students subscribe to courses" domain built on Axon Framework 5 with Dynamic Consistency Boundaries (DCB) instead of aggregates. It is a learning example engineered to production-grade standards (architecture, code, tests, documentation, CI/CD) for developers moving from Axon 4 aggregates to DCB. |
| Entry language           | English                                                                                                                                                                                                                                                                                                                                                    |
| Homepage URL             | https://github.com/aanbrn/axon5-dcb-courses (there is no separate website; the GitHub "Website" field is empty)                                                                                                                                                                                                                                            |
| Repository URL           | https://github.com/aanbrn/axon5-dcb-courses                                                                                                                                                                                                                                                                                                                |
| License (SPDX)           | MIT (the Gradle wrapper files stay Apache-2.0, as recorded in `REUSE.toml`; the form wants the project licence, so enter `MIT`)                                                                                                                                                                                                                         |
| Implementation languages | Kotlin, Shell (GitHub language statistics: Kotlin about 1.39 MB, Shell about 0.46 MB; the build scripts are Gradle Kotlin DSL)                                                                                                                                                                                                                            |
| CPE                      | leave empty                                                                                                                                                                                                                                                                                                                                                |

Note: the GitHub repository has an empty "About" description and no homepage. The badge form does not read them, but
filling the description in makes `description_good` stronger on the repository page itself.

---

## Basics

### Basic project website content

| Id | Level | N/A allowed | URL required | Verdict | Justification (ready to paste) | Evidence |
| --- | --- | --- | --- | --- | --- | --- |
| `description_good` | MUST | no | no | **Met** | The README opens with a short description: a reference implementation of the "students subscribe to courses" domain on Axon Framework 5 that enforces business rules across several entities with Dynamic Consistency Boundaries instead of aggregates, aimed at developers moving from Axon 4. | https://github.com/aanbrn/axon5-dcb-courses/blob/main/README.md |
| `interact` | MUST | no | no | **Met** | The README explains how to obtain the software (`git clone` and the quick start), how to give feedback (the GitHub issue tracker for bugs and enhancement requests, private vulnerability reporting through the security policy for vulnerabilities) and how to contribute (the contributing guide). | https://github.com/aanbrn/axon5-dcb-courses/blob/main/README.md#feedback-and-contributing, https://github.com/aanbrn/axon5-dcb-courses/blob/main/.github/CONTRIBUTING.md |
| `contribution` | MUST | no | **yes** | **Met** | The contributing guide describes the process: an issue first for anything beyond a small fix, then a fork and a pull request against `main` with the pull request template filled in and a Conventional Commits title. Every pull request is squash-merged and must pass the required `ci-success` and `governance-success` checks. A change to a governed path also needs the maintainer's `governance-approved` label. | https://github.com/aanbrn/axon5-dcb-courses/blob/main/.github/CONTRIBUTING.md#propose-a-change |
| `contribution_requirements` | SHOULD | no | **yes** | **Met** | The contributing guide lists what a contribution must meet: `./gradlew build` passes (formatting by Spotless with ktfmt, detekt, the compiler with warnings as errors, every test suite and the coverage bounds), the Qodana gate reports nothing, findings are fixed rather than hidden, new behaviour comes with tests, documentation is updated, files carry REUSE licence information, dependencies have an allowed licence, commits follow Conventional Commits and everything is in English. | https://github.com/aanbrn/axon5-dcb-courses/blob/main/.github/CONTRIBUTING.md#requirements-for-a-contribution, https://github.com/aanbrn/axon5-dcb-courses/blob/main/.github/PULL_REQUEST_TEMPLATE.md |

### FLOSS license

| Id | Level | N/A allowed | URL required | Verdict | Justification (ready to paste) | Evidence |
| --- | --- | --- | --- | --- | --- | --- |
| `floss_license` | MUST | no | no | **Met** | The project is released under the MIT licence. Third-party Axoniq Framework modules it uses are under Axoniq's own terms; they are dependencies, not part of the project's code, and are listed with their terms in NOTICE. | https://github.com/aanbrn/axon5-dcb-courses/blob/main/LICENSE, https://github.com/aanbrn/axon5-dcb-courses/blob/main/NOTICE |
| `floss_license_osi` | SUGGESTED | no | no | **Met** | MIT is an OSI-approved licence. | https://opensource.org/license/mit |
| `license_location` | MUST | no | **yes** | **Met** | The licence is in the top-level LICENSE file; the repository is REUSE compliant, with the licence texts in LICENSES/. | https://github.com/aanbrn/axon5-dcb-courses/blob/main/LICENSE |

### Documentation

| Id | Level | N/A allowed | URL required | Verdict | Justification (ready to paste) | Evidence |
| --- | --- | --- | --- | --- | --- | --- |
| `documentation_basics` | MUST | yes | no | **Met** | The README and the quick start explain how to install the tools (mise), build (`./gradlew build`), start the local runtime (`docker compose up -d --wait`), run the tests and stop it. Secure use is covered: all ports are bound to the loopback interface, development passwords are defaults and not secrets, and SECURITY.md states that the first version has no authentication and must not be exposed. | https://github.com/aanbrn/axon5-dcb-courses/blob/main/README.md, https://github.com/aanbrn/axon5-dcb-courses/blob/main/docs/quick-start.md, https://github.com/aanbrn/axon5-dcb-courses/blob/main/docs/tooling.md, https://github.com/aanbrn/axon5-dcb-courses/blob/main/.github/SECURITY.md |
| `documentation_interface` | MUST | yes | no | **Met** | The external interface is the set of commands and events. Each one is documented in KDoc in the contracts modules, the event model pages describe every command, event and rule per slice, and generated catalogues list the business rules and rejection codes. There is no REST API yet. | https://github.com/aanbrn/axon5-dcb-courses/tree/main/docs/event-model, https://github.com/aanbrn/axon5-dcb-courses/blob/main/docs/catalogues/business-rules.md, https://github.com/aanbrn/axon5-dcb-courses/blob/main/docs/catalogues/rejection-codes.md, https://github.com/aanbrn/axon5-dcb-courses/tree/main/backend/contracts |

Note on `documentation_basics`: the README now links `docs/quick-start.md` from its Quick start section (G-1), which
makes the answer easier for a reviewer to verify.

### Other

| Id | Level | N/A allowed | URL required | Verdict | Justification (ready to paste) | Evidence |
| --- | --- | --- | --- | --- | --- | --- |
| `sites_https` | MUST | no | no | **Met** | The project site and repository are on GitHub and are served only over HTTPS. | https://github.com/aanbrn/axon5-dcb-courses |
| `discussion` | MUST | no | no | **Met** | Discussion happens in GitHub issues and pull requests, which are public, searchable, addressable by URL and open to anyone with a GitHub account. | https://github.com/aanbrn/axon5-dcb-courses/issues, https://github.com/aanbrn/axon5-dcb-courses/pulls |
| `english` | SHOULD | no | no | **Met** | All documentation, code, commit messages and discussion are in English, and reports in English are welcome. | https://github.com/aanbrn/axon5-dcb-courses/blob/main/README.md |
| `maintained` | MUST | no | no | **Met** | The project is actively developed: pull requests are merged several times a week, Renovate keeps dependencies current and CI runs on every change. | https://github.com/aanbrn/axon5-dcb-courses/commits/main, https://github.com/aanbrn/axon5-dcb-courses/pulls?q=is%3Apr+is%3Amerged |

## Change Control

### Public version-controlled source repository

| Id | Level | N/A allowed | URL required | Verdict | Justification (ready to paste) | Evidence |
| --- | --- | --- | --- | --- | --- | --- |
| `repo_public` | MUST | no | no | **Met** | The source is in a public Git repository on GitHub. | https://github.com/aanbrn/axon5-dcb-courses |
| `repo_track` | MUST | no | no | **Met** | Git records what changed, who changed it and when; every change reaches `main` through a reviewed, squash-merged pull request. | https://github.com/aanbrn/axon5-dcb-courses/commits/main |
| `repo_interim` | MUST | no | no | **Met** | Every intermediate change is public: each pull request and its commits are visible before and after merging, and `main` is the integration branch between releases. | https://github.com/aanbrn/axon5-dcb-courses/pulls?q=is%3Apr |
| `repo_distributed` | SUGGESTED | no | no | **Met** | The project uses Git. | https://github.com/aanbrn/axon5-dcb-courses |

### Unique version numbering

| Id | Level | N/A allowed | URL required | Verdict | Justification (ready to paste) | Evidence |
| --- | --- | --- | --- | --- | --- | --- |
| `version_unique` | MUST | no | no | **Met** | No release has been published yet; the supported version is `main`, and each state of it is identified uniquely by its Git commit id. Releases will use semantic version tags (`vX.Y.Z`) created by release-please. | https://github.com/aanbrn/axon5-dcb-courses/blob/main/.github/SECURITY.md, https://github.com/aanbrn/axon5-dcb-courses/commits/main |
| `version_semver` | SUGGESTED | no | no | **Unmet** | No release exists yet. Semantic Versioning through release-please is planned for the first release. | — |
| `version_tags` | SUGGESTED | no | no | **Unmet** | No release exists yet, so there are no release tags. release-please will create a `vX.Y.Z` tag for each release. | https://github.com/aanbrn/axon5-dcb-courses/tags |

### Release notes

| Id | Level | N/A allowed | URL required | Verdict | Justification (ready to paste) | Evidence |
| --- | --- | --- | --- | --- | --- | --- |
| `release_notes` | MUST | yes (justification required) | **yes** (for Met) | **N/A** (see risk G-3) | No release has been published: the project is a learning reference that users run from a clone of `main`, with no packages or images published. Release notes (a CHANGELOG and GitHub Releases generated by release-please) will accompany the first release. | https://github.com/aanbrn/axon5-dcb-courses/releases (empty), https://github.com/aanbrn/axon5-dcb-courses/blob/main/.github/SECURITY.md |
| `release_notes_vulns` | MUST | yes (justification required) | no | **N/A** | There are no releases and therefore no release notes, and no publicly known vulnerability has been reported against the project. | https://github.com/aanbrn/axon5-dcb-courses/security/advisories |

## Reporting

### Bug-reporting process

| Id | Level | N/A allowed | URL required | Verdict | Justification (ready to paste) | Evidence |
| --- | --- | --- | --- | --- | --- | --- |
| `report_process` | MUST | no | **yes** | **Met** | Bugs and enhancement requests are reported in the GitHub issue tracker; vulnerabilities are reported privately as described in SECURITY.md. | https://github.com/aanbrn/axon5-dcb-courses/issues |
| `report_tracker` | SHOULD | no | no | **Met** | The project uses GitHub Issues to track individual issues. | https://github.com/aanbrn/axon5-dcb-courses/issues |
| `report_responses` | MUST | no | no | **Met** | The repository is new (created November 2026) and no bug report from users has been filed yet; reports will be acknowledged as they arrive. | https://github.com/aanbrn/axon5-dcb-courses/issues?q=is%3Aissue |
| `enhancement_responses` | SHOULD | no | no | **Met** | No enhancement request from users has been filed yet; requests will be answered as they arrive. | https://github.com/aanbrn/axon5-dcb-courses/issues?q=is%3Aissue |
| `report_archive` | MUST | no | **yes** | **Met** | All issues and pull requests, open and closed, stay publicly searchable on GitHub. | https://github.com/aanbrn/axon5-dcb-courses/issues?q=is%3Aissue |

Note: the only issue so far is the Renovate "Dependency Dashboard" (#5); there are no human bug or enhancement reports.
"No reports received" is the usual answer for `report_responses` (no N/A is allowed there).

### Vulnerability report process

| Id | Level | N/A allowed | URL required | Verdict | Justification (ready to paste) | Evidence |
| --- | --- | --- | --- | --- | --- | --- |
| `vulnerability_report_process` | MUST | no | **yes** | **Met** | SECURITY.md describes how to report a vulnerability, what a report should contain, the scope and the response targets. | https://github.com/aanbrn/axon5-dcb-courses/blob/main/.github/SECURITY.md |
| `vulnerability_report_private` | MUST | yes | **yes** | **Met** | Vulnerabilities are reported privately through GitHub private vulnerability reporting, which is enabled for the repository and reached over HTTPS. | https://github.com/aanbrn/axon5-dcb-courses/security/advisories/new, https://github.com/aanbrn/axon5-dcb-courses/blob/main/.github/SECURITY.md |
| `vulnerability_report_response` | MUST | yes | no | **N/A** | No vulnerability has been reported in the last 6 months. The published target is an acknowledgement within 7 days and an assessment within 14 days. | https://github.com/aanbrn/axon5-dcb-courses/blob/main/.github/SECURITY.md |

## Quality

### Working build system

| Id | Level | N/A allowed | URL required | Verdict | Justification (ready to paste) | Evidence |
| --- | --- | --- | --- | --- | --- | --- |
| `build` | MUST | yes | no | **Met** | The Gradle wrapper builds, checks and tests the whole project from source with `./gradlew build`. | https://github.com/aanbrn/axon5-dcb-courses/blob/main/README.md, https://github.com/aanbrn/axon5-dcb-courses/blob/main/settings.gradle.kts |
| `build_common_tools` | SUGGESTED | yes | no | **Met** | The build uses Gradle with the Kotlin DSL and a version catalog. | https://github.com/aanbrn/axon5-dcb-courses/blob/main/gradle/libs.versions.toml |
| `build_floss_tools` | SHOULD | yes | no | **Met** | The build tools are all FLOSS: Gradle, OpenJDK (Temurin), the Kotlin compiler, Spotless with ktfmt, detekt and Kover. | https://github.com/aanbrn/axon5-dcb-courses/blob/main/docs/tooling.md |

Caveat for `build_floss_tools` (maintainer decision, not pasted): the build tools are FLOSS, but the build downloads
Axoniq Framework libraries under commercial terms (free for development and CI) and the integration tests start Axon
Server, which is not FLOSS. The criterion asks about tools, so "Met" is defensible; if you prefer full transparency, add
one sentence: "Some runtime libraries (Axoniq Framework) and Axon Server are not FLOSS; see NOTICE and ADR-0012."

### Automated test suite

| Id | Level | N/A allowed | URL required | Verdict | Justification (ready to paste) | Evidence |
| --- | --- | --- | --- | --- | --- | --- |
| `test` | MUST | no | no | **Met** | The project has JUnit test suites at several levels (unit, component, integration, architecture and Gradle TestKit functional tests), all MIT-licensed in the repository. The README and quick start show how to run them (`./gradlew build`, `./gradlew test`), and the CI workflow runs them on every pull request. | https://github.com/aanbrn/axon5-dcb-courses/blob/main/docs/quick-start.md, https://github.com/aanbrn/axon5-dcb-courses/blob/main/.github/workflows/ci.yml, https://github.com/aanbrn/axon5-dcb-courses/blob/main/docs/adr/0010-test-levels-as-jvm-test-suites.md |
| `test_invocation` | SHOULD | no | no | **Met** | Tests run with the standard Gradle tasks: `./gradlew test` for unit tests and `./gradlew check` or `./gradlew build` for every suite. | https://github.com/aanbrn/axon5-dcb-courses/blob/main/docs/quick-start.md |
| `test_most` | SUGGESTED | no | no | **Met** | Kover enforces coverage in CI: at least 80% line and 70% branch coverage for the whole backend, and 95% line and 90% branch coverage for the core decision code. The bounds only move up. | https://github.com/aanbrn/axon5-dcb-courses/blob/main/build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage/CoverageTiers.kt |
| `test_continuous_integration` | SUGGESTED | no | no | **Met** | GitHub Actions runs the build, all test suites, coverage and linters on every pull request and on every push to `main`; merging requires the checks to pass. | https://github.com/aanbrn/axon5-dcb-courses/blob/main/.github/workflows/ci.yml, https://github.com/aanbrn/axon5-dcb-courses/blob/main/.github/rulesets/main.json |

### New functionality testing

| Id | Level | N/A allowed | URL required | Verdict | Justification (ready to paste) | Evidence |
| --- | --- | --- | --- | --- | --- | --- |
| `test_policy` | MUST | no | no | **Met** | New functionality must come with automated tests: the pull request template requires it, and the coverage bounds enforced in CI fail a change that adds untested code. | https://github.com/aanbrn/axon5-dcb-courses/blob/main/.github/PULL_REQUEST_TEMPLATE.md |
| `tests_are_added` | MUST | no | no | **Met** | The most recent major change, the command walking skeleton (pull request #36), added unit, component and integration tests for each new command slice, and later fixes added regression tests. | https://github.com/aanbrn/axon5-dcb-courses/pull/36, https://github.com/aanbrn/axon5-dcb-courses/pull/41, https://github.com/aanbrn/axon5-dcb-courses/tree/main/backend/command-service/src |
| `tests_documented_added` | SUGGESTED | no | no | **Met** | The pull request template, which every change proposal uses, contains the item "Tests are added or updated". | https://github.com/aanbrn/axon5-dcb-courses/blob/main/.github/PULL_REQUEST_TEMPLATE.md |

### Warning flags

| Id | Level | N/A allowed | URL required | Verdict | Justification (ready to paste) | Evidence |
| --- | --- | --- | --- | --- | --- | --- |
| `warnings` | MUST | yes | no | **Met** | The Kotlin compiler runs with all warnings as errors and strict JSR-305 and JSpecify nullability; detekt with type resolution, Qodana, shellcheck, actionlint and zizmor lint the code and workflows. | https://github.com/aanbrn/axon5-dcb-courses/blob/main/build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts, https://github.com/aanbrn/axon5-dcb-courses/blob/main/.github/workflows/ci.yml |
| `warnings_fixed` | MUST | yes | no | **Met** | Warnings fail the build, so none can be merged: compiler warnings are errors, detekt runs without a baseline and Qodana has a fail threshold of zero. | https://github.com/aanbrn/axon5-dcb-courses/blob/main/qodana.yaml, https://github.com/aanbrn/axon5-dcb-courses/blob/main/config/detekt/detekt.yml |
| `warnings_strict` | SUGGESTED | yes | no | **Met** | The project is maximally strict: warnings are errors, there are no baselines, every suppression must carry a reason and a build check fails on suppressions that no longer silence anything. | https://github.com/aanbrn/axon5-dcb-courses/blob/main/build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts |

## Security

### Secure development knowledge

| Id | Level | N/A allowed | URL required | Verdict | Justification (ready to paste) | Evidence |
| --- | --- | --- | --- | --- | --- | --- |
| `know_secure_design` | MUST | no | no | **Met** | The maintainer applies secure design principles, for example least privilege for CI (workflows default to no permissions and elevate per job), fail-safe defaults (local ports bound to loopback only) and a documented trust boundary for the governance gate. | https://github.com/aanbrn/axon5-dcb-courses/blob/main/docs/adr/0001-workflow-permissions-and-required-checks.md, https://github.com/aanbrn/axon5-dcb-courses/blob/main/docs/adr/0003-governance-gate-trust-boundary.md |
| `know_common_errors` | MUST | no | no | **Met** | The maintainer knows the common vulnerability classes for this kind of software (injection, missing authentication or authorisation, supply-chain and CI workflow attacks) and their mitigations: validated value types for all command input, pinned and checksum-verified tools and actions, workflow auditing with zizmor and CodeQL, and secret scanning. | https://github.com/aanbrn/axon5-dcb-courses/blob/main/docs/adr/0022-valid-by-construction-command-values.md, https://github.com/aanbrn/axon5-dcb-courses/blob/main/.github/workflows/ci.yml |

These two are self-attestations by the maintainer; the evidence only supports them.

### Use basic good cryptographic practices

The software does not implement security mechanisms (no authentication, no TLS of its own, no keys). It uses
cryptography only for a SHA-256 command fingerprint (idempotency) via the JDK's `MessageDigest`, and `SecureRandom` for
the random bits of UUIDv7 identifiers.

| Id | Level | N/A allowed | URL required | Verdict | Justification (ready to paste) | Evidence |
| --- | --- | --- | --- | --- | --- | --- |
| `crypto_published` | MUST | yes | no | **Met** | The only cryptographic algorithm used is SHA-256, a published and reviewed standard, through the JDK. | https://github.com/aanbrn/axon5-dcb-courses/blob/main/backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/idempotency/CommandFingerprint.kt |
| `crypto_call` | SHOULD | yes | no | **Met** | Cryptographic functions come from the JDK (`MessageDigest`, `SecureRandom`); the project implements none itself. | https://github.com/aanbrn/axon5-dcb-courses/blob/main/backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/idempotency/CommandFingerprint.kt |
| `crypto_floss` | MUST | yes | no | **Met** | All cryptography comes from OpenJDK, which is FLOSS. | https://github.com/aanbrn/axon5-dcb-courses/blob/main/.java-version |
| `crypto_keylength` | MUST | yes | no | **N/A** | The software has no security mechanism that uses keys. | — |
| `crypto_working` | MUST | yes | no | **Met** | No broken algorithm is used; the only hash is SHA-256. | https://github.com/aanbrn/axon5-dcb-courses/blob/main/backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/idempotency/CommandFingerprint.kt |
| `crypto_weaknesses` | SHOULD | yes | no | **Met** | No algorithm or mode with known serious weaknesses (such as SHA-1) is used. | https://github.com/aanbrn/axon5-dcb-courses/blob/main/backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/idempotency/CommandFingerprint.kt |
| `crypto_pfs` | SHOULD | yes | no | **N/A** | The software implements no key agreement protocol. | — |
| `crypto_password_storage` | MUST | yes | no | **N/A** | The software does not authenticate users and stores no passwords. | https://github.com/aanbrn/axon5-dcb-courses/blob/main/.github/SECURITY.md |
| `crypto_random` | MUST | yes | no | **N/A** | The software generates no cryptographic keys or nonces. (The random bits of its identifiers come from `SecureRandom`.) | https://github.com/aanbrn/axon5-dcb-courses/blob/main/backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/Version7UuidGenerator.kt |

### Secured delivery against man-in-the-middle (MITM) attacks

| Id | Level | N/A allowed | URL required | Verdict | Justification (ready to paste) | Evidence |
| --- | --- | --- | --- | --- | --- | --- |
| `delivery_mitm` | MUST | no | no | **Met** | The software is delivered only from GitHub over HTTPS or SSH. Build tools are pinned and verified: mise checks downloads against committed checksums, the Gradle wrapper is validated in CI, and actions and images are pinned by digest. | https://github.com/aanbrn/axon5-dcb-courses/blob/main/mise.lock, https://github.com/aanbrn/axon5-dcb-courses/blob/main/.github/workflows/gradle-wrapper-validation.yml |
| `delivery_unsigned` | MUST | no | no | **Met** | No hash is fetched over HTTP; checksums are committed in the repository (mise.lock, the Gradle wrapper properties, image digests) and checked locally. | https://github.com/aanbrn/axon5-dcb-courses/blob/main/mise.lock, https://github.com/aanbrn/axon5-dcb-courses/blob/main/gradle/wrapper/gradle-wrapper.properties |

### Publicly known vulnerabilities fixed

| Id | Level | N/A allowed | URL required | Verdict | Justification (ready to paste) | Evidence |
| --- | --- | --- | --- | --- | --- | --- |
| `vulnerabilities_fixed_60_days` | MUST | no | no | **Met** | There are no known unpatched vulnerabilities. Dependabot alerts are enabled with no open alerts, and Renovate opens security updates immediately. | https://github.com/aanbrn/axon5-dcb-courses/blob/main/renovate.json5, https://github.com/aanbrn/axon5-dcb-courses/security |
| `vulnerabilities_critical_fixed` | SHOULD | no | no | **Met** | Security updates skip Renovate's release cooldown and get a `security` label, so critical fixes are proposed as soon as they are published. | https://github.com/aanbrn/axon5-dcb-courses/blob/main/renovate.json5 |

### Other security issues

| Id | Level | N/A allowed | URL required | Verdict | Justification (ready to paste) | Evidence |
| --- | --- | --- | --- | --- | --- | --- |
| `no_leaked_credentials` | MUST | no | no | **Met** | gitleaks scans the full history in CI and in a pre-commit hook, and GitHub secret scanning with push protection is enabled. The only credentials in the repository are local development defaults in `.env.example`, which protect nothing. | https://github.com/aanbrn/axon5-dcb-courses/blob/main/.github/workflows/ci.yml, https://github.com/aanbrn/axon5-dcb-courses/blob/main/.env.example |

## Analysis

### Static code analysis

| Id | Level | N/A allowed | URL required | Verdict | Justification (ready to paste) | Evidence |
| --- | --- | --- | --- | --- | --- | --- |
| `static_analysis` | MUST | yes (justification required) | no (justification required for Met) | **Met** | detekt (with type resolution) and Qodana JVM Community (IntelliJ inspections) analyse all Kotlin code on every pull request and block the merge on any finding. CodeQL analyses the GitHub Actions workflows, zizmor audits workflow security and shellcheck checks the shell scripts. | https://github.com/aanbrn/axon5-dcb-courses/blob/main/.github/workflows/ci.yml, https://github.com/aanbrn/axon5-dcb-courses/blob/main/.github/workflows/codeql.yml, https://github.com/aanbrn/axon5-dcb-courses/blob/main/qodana.yaml |
| `static_analysis_common_vulnerabilities` | SUGGESTED | yes | no | **Met** (weak, see note) | CodeQL's security queries and zizmor look for common vulnerabilities in the CI workflows, such as script injection and untrusted checkouts. | https://github.com/aanbrn/axon5-dcb-courses/blob/main/.github/workflows/codeql.yml, https://github.com/aanbrn/axon5-dcb-courses/blob/main/docs/adr/0002-codeql-kotlin-analysis.md |
| `static_analysis_fixed` | MUST | yes | no | **Met** | Static analysis findings block the merge, so none are open; code scanning shows no open code vulnerabilities (only OpenSSF Scorecard posture findings). | https://github.com/aanbrn/axon5-dcb-courses/security/code-scanning |
| `static_analysis_often` | SUGGESTED | yes | no | **Met** | Static analysis runs on every pull request and every push to `main`, and CodeQL also runs weekly. | https://github.com/aanbrn/axon5-dcb-courses/blob/main/.github/workflows/ci.yml |

Note on `static_analysis_common_vulnerabilities`: CodeQL for Kotlin is switched off because its extractor finds no
sources in this Kotlin 2.4 build (upstream record UP-0010), so no vulnerability-focused tool reads the Kotlin code today.
Since the criterion is only SUGGESTED, marking it **Unmet** with that reason is the more conservative answer; it does
not affect "passing". Restoring CodeQL for Kotlin when UP-0010 is resolved makes it clearly Met.

### Dynamic code analysis

| Id | Level | N/A allowed | URL required | Verdict | Justification (ready to paste) | Evidence |
| --- | --- | --- | --- | --- | --- | --- |
| `dynamic_analysis` | SUGGESTED | no | no | **Unmet** | No fuzzer or scanner is used yet. The test suites run in CI, with a branch coverage bound of 70% for the whole backend and 90% for the core decision code. | https://github.com/aanbrn/axon5-dcb-courses/blob/main/build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage/CoverageTiers.kt |
| `dynamic_analysis_unsafe` | SUGGESTED | yes | no | **N/A** | The project is written in Kotlin and shell, which are memory-safe. | — |
| `dynamic_analysis_enable_assertions` | SUGGESTED | no | no | **Met** | Tests run with JVM assertions enabled (the Gradle default), and the code checks its preconditions with Kotlin `require` and `check`, which are always active. | https://github.com/aanbrn/axon5-dcb-courses/blob/main/build-logic/src/main/kotlin/courses.test-suites.gradle.kts |
| `dynamic_analysis_fixed` | MUST | yes | no | **N/A** | No dynamic analysis tool beyond the test suites is run, so no vulnerability has been found that way. | — |

Note on `dynamic_analysis`: the criterion accepts "an automated test suite with at least 80% branch coverage". If the
measured whole-backend branch coverage in the "Integration tests and coverage" job summary is 80% or more, the answer can
be **Met** with that number. I could not read the measured value from the CI log, only the enforced bounds.

---

## Blocking gaps and smallest fixes

Each fix touches repository files and has to go through a GSD workflow (for example `/gsd-quick`). README.md and a new
CONTRIBUTING.md may be governed paths (see `governance/governed-paths.txt`).

### G-1. `interact` (MUST, Unmet): the README does not say how to give feedback or contribute

**Status:** addressed by quick task 261202-ar2: the README has a "Feedback and contributing" section and links
`docs/quick-start.md`.

Smallest change (as proposed before the fix): a "Feedback and contributing" section in `README.md`, for example:

> - **Get it:** clone the repository and follow the [quick start](docs/quick-start.md).
> - **Report a bug or request an enhancement:** open an issue at https://github.com/aanbrn/axon5-dcb-courses/issues.
> - **Report a vulnerability:** privately, as described in [SECURITY.md](.github/SECURITY.md). Never in a public issue.
> - **Contribute:** see [CONTRIBUTING.md](.github/CONTRIBUTING.md).

The same edit adds the missing README link to `docs/quick-start.md`, which strengthens `documentation_basics`.

### G-2. `contribution` (MUST, Unmet, URL required) and `contribution_requirements` (SHOULD, Unmet, URL required)

**Status:** addressed by quick task 261202-ar2: the guide is `.github/CONTRIBUTING.md`, not a file at the root, because
GitHub reads `.github/` first, Vale already lints it and the governance gate covers it.

Smallest change (as proposed before the fix): a short `CONTRIBUTING.md`. Content:

1. **Process.** Open an issue first for anything larger than a small fix. Changes are proposed as pull requests against
   `main` and are squash-merged. The pull request template must be filled in. Merging requires the `ci-success` and
   `governance-success` checks; changes to governed files also need the `governance-approved` label from the maintainer.
2. **Requirements for acceptable contributions.** `./gradlew build` passes locally (Spotless with ktfmt, detekt,
   compiler warnings as errors, all test suites and the coverage bounds); new behaviour comes with tests; the Qodana gate
   passes; documentation is updated; every file carries REUSE licence information; commit messages and pull request
   titles follow Conventional Commits; everything is in English; no suppressions or baselines without a documented
   reason. Link `docs/tooling.md` for the tool setup.
3. **Licence of contributions.** Contributions are accepted under the MIT licence of the project (inbound = outbound).
4. **Security.** Vulnerabilities go through SECURITY.md, never through issues or pull requests.

Optional, not required: issue templates under `.github/ISSUE_TEMPLATE/` (bug report, enhancement) with a `config.yml`
link to the security advisory form.

### G-3. `release_notes` (MUST): the N/A answer is a risk

The official N/A condition is "results not intended for reuse in multiple locations AND continuous delivery". This
project has no releases at all, so the honest answer is "no release yet"; reviewers usually accept that for a project
without releases, but the wording does not match exactly. Two options:

- **Keep N/A** with the justification above (no release published; release-please will generate the CHANGELOG and
  GitHub Releases from the first release). No change needed now; revisit as soon as the first release is cut.
- **Make it Met** before applying: add the release-please configuration (`release-please-config.json`,
  `.release-please-manifest.json` and its workflow, planned in requirement GH-05) and publish a first release, for
  example `v0.1.0`, whose GitHub Release notes summarise the work so far. This also turns `version_semver` and
  `version_tags` from Unmet into Met.

### Not blocking, but worth doing

- Fill in the GitHub repository "About" description (and optionally a homepage URL). It is empty today.
- `dynamic_analysis` (SUGGESTED): check the measured branch coverage; at 80% or more it is Met.
- `static_analysis_common_vulnerabilities` (SUGGESTED): restore CodeQL for Kotlin when UP-0010 allows it.
- After the badge is granted, add the badge to the README; the open Scorecard alert `CIIBestPracticesID` then clears.
