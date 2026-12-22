---
name: triage-ci-failures
description: How a failed GitHub Actions run of this repository is triaged, by reading the conclusion of each step and the raw log through the API, re-running a failed job on the same commit before the failure counts as a flake, and re-running a failed Gradle wrapper validation run on main before Scorecard. Use it when a check of a pull request fails, when a CI run on main fails, and when a debug session starts from a failed CI run.
---

# Triage CI failures

Follow this skill when a run of a GitHub Actions workflow of this repository fails, on a pull request or on `main`,
before you fix the failure or call it a flake.

- Read the conclusion of a step from the step list of the jobs API
  (`gh api repos/{owner}/{repo}/actions/jobs/<job id>`), because a raw log shows the command of a step, not its name.
  Read a raw log through `gh api` with `--allow-escape-sequences`.
- Before treating a failure as an infrastructure flake, re-run the failed job on the same SHA. Success confirms the
  flake. A failure with the same signature (for example the HTTP 429 text of a rate limit) is that cause again. A
  failure without it refutes the diagnosis, so handle it as a defect.
- After a failed run of the Gradle wrapper validation workflow on `main`, re-run it (`gh run rerun <id>`), then start
  the Scorecard workflow (`gh workflow run scorecard.yml`), whose wait job finds the successful re-run. The headers of
  `.github/workflows/gradle-wrapper-validation.yml` and `.github/workflows/scorecard.yml` give the design. Reason: quick
  task 261211-k1a.
- Reason: plan 02-30.
