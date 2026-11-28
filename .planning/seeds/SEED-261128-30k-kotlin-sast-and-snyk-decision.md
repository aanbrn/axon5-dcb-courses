---
id: SEED-261128-30k
status: dormant
planted: 2026-11-28
planted_during: Phase 3 (Command Walking Skeleton), wave 8 done
trigger_when: Planning CICD-05 (vulnerability scanning of dependencies and images, Phase 6), or UP-0010 (CodeQL Kotlin extractor) gets resolved
scope: small
---

# SEED-261128-30k: Close the Kotlin SAST gap and re-decide Snyk when CICD-05 is planned

When CICD-05 is planned, decide how Kotlin code gets security-focused static analysis (taint, injection and similar
data-flow findings), and re-check whether Snyk is still unnecessary.

## Why This Matters

On 2026-11-28 the author asked whether the project needs Snyk. The answer was no, with one open gap:

- **Covered or planned without Snyk:** dependency updates (Renovate), vulnerability alerts (Dependabot alerts),
  secrets (GitHub secret scanning with push protection, gitleaks), supply chain (OpenSSF Scorecard, SHA-pinned actions),
  dependency and image scanning (CICD-05: Trivy, Grype, `dependency-review-action`), SBOMs and signing (CICD-07).
  Snyk Open Source and Snyk Container would duplicate CICD-05, and Snyk fix PRs would duplicate Renovate.
- **Cost of Snyk:** a SaaS account and a token in CI secrets, a GitHub App with repository access, free-tier limits, and
  no token on fork pull requests. Every current tool is open source and runs without an account.
- **The gap:** CodeQL does not analyse the Kotlin sources today, because its extractor finds no sources in this Kotlin
  2.4.21 build (UP-0010). Qodana Community and detekt do no security taint analysis. Snyk Code supports Kotlin, so it is
  the one place where Snyk could add coverage, at the SaaS cost above.

## When to Surface

**Trigger:** planning CICD-05 (Phase 6, Containerised System), or earlier if UP-0010 is resolved upstream.

Questions to answer then:

1. Does CodeQL analyse the Kotlin sources now (UP-0010 status)? If yes, the gap is closed and Snyk stays out.
2. If not, is there an open-source Kotlin SAST option that fits the gates (fast, no account, SARIF upload)?
3. Only if neither works: is Snyk Code worth the account, token and fork-PR limits? Record the decision in an ADR.

## Scope Estimate

**Small** — a decision with evidence plus, at most, one CI job and its documentation.

## Breadcrumbs

- `.github/workflows/codeql.yml` — the CodeQL matrix and the UP-0010 marker
- `docs/upstream/0010-codeql-kotlin-extractor.md` — the upstream record for the extractor problem
- `docs/adr/0002-codeql-kotlin-analysis.md` — the CodeQL Kotlin spike result
- `.planning/REQUIREMENTS.md` — CICD-05 (scanning) and CICD-07 (SBOM, signing)
- `.planning/ROADMAP.md` — Phase 6 lists CICD-05

## Notes

Captured from a discussion with the author on 2026-11-28 ("Don't we need Snyk either?").
