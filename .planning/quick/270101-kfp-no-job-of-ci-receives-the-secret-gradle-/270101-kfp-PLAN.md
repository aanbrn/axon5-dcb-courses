---
phase: quick-270101-kfp
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - .github/workflows/ci.yml
  - .github/actions/setup-gradle-ci/action.yml
  - docs/adr/0040-workflow-hardening-rules.md
  - docs/adr/0016-ci-dependency-downloads.md
  - docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md
  - docs/tooling.md
  - .planning/codebase/INTEGRATIONS.md
autonomous: true
requirements: [INFRA-10, DOC-03]

estimate:
  tokens: 12000
  raw_tokens: 24000
  tasks: 1
  confidence: high

must_haves:
  truths:
    - "No job that runs pull-request code receives a secret of the repository: the auditor persona of zizmor reports one secret outside an environment, the token of settings-drift.yml, where it reported six"
    - "The five jobs that had the key (build, integration-test, functional-test, compose-smoke, doctor) pass in the CI run of the pull request without it, and Gradle stores an encrypted configuration cache in each of them"
    - "setup-gradle-ci has no input for the key, so a job that still passes one fails actionlint"
    - "ADR-0040 decides that no job that runs pull-request code gets a secret of the repository. Its options, consequences, review duty and dated note agree with that. The note says that the task recommended the change and that the merge of its pull request is the author's approval, which is true before and after the merge"
    - "No live text says that the workflows read a second secret, or reasons with a configuration-cache entry that a run restores from main"
    - "The secret still exists in the GitHub settings when the task ends. Its removal is a named step after the merge"
  artifacts:
    - path: ".github/workflows/ci.yml"
      provides: "Five Gradle jobs without a secret"
      contains: "uses: ./.github/actions/setup-gradle-ci"
    - path: ".github/actions/setup-gradle-ci/action.yml"
      provides: "The Gradle setup with one input, cache-read-only"
      contains: "cache-provider: basic"
    - path: "docs/adr/0040-workflow-hardening-rules.md"
      provides: "The rule on secrets, the former rule with its reason, and the evidence"
      contains: "**Secrets.** A job that runs pull-request code gets no secret of the repository"
  key_links:
    - from: ".github/workflows/ci.yml"
      to: ".github/actions/setup-gradle-ci/action.yml"
      via: "the uses lines of six jobs; actionlint compares the inputs they pass with the inputs of the action"
      pattern: "uses: \\./\\.github/actions/setup-gradle-ci"
    - from: "docs/adr/0016-ci-dependency-downloads.md"
      to: "docs/adr/0040-workflow-hardening-rules.md"
      via: "the note of 2027-01-01 names the owner of the rule on secrets"
      pattern: "rule on secrets of \\[ADR-0040\\]"
---

<!-- planner-discipline-allow: GRADLE_ENCRYPTION_KEY -->
<!-- planner-discipline-allow: cache-encryption-key -->

<objective>
Five jobs of `ci.yml` hand the secret `GRADLE_ENCRYPTION_KEY` to Gradle while they run the code of a pull request. The
key encrypts the configuration cache, and no run ever passes that cache on, so the secret protects nothing. After this
task no job receives it.

Purpose: code of a pull request, such as a new version of a dependency, finds no secret of the repository.

Output: `ci.yml` and `setup-gradle-ci` without the key, ADR-0040 with the wider rule, and four texts that no longer
describe the key.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.claude/skills/verify-before-commit/SKILL.md
@.github/workflows/ci.yml
@.github/actions/setup-gradle-ci/action.yml
@docs/adr/0040-workflow-hardening-rules.md

Planning made every edit of this plan in a scratch copy of ba70a7d6. There actionlint, zizmor in three personas and the
lint steps typos, vale, editorconfig, latin-script, link-anchors, link-cycles and claude-md-citations passed. The workflow
files of this plan also passed zizmor online, in the default and the pedantic persona. Prettier 3.10.3 accepts the six changed files that Spotless formats. Not run:
Gradle and the other lint steps.
</context>

<proof>
The proof holds, so this plan changes the files. It was made on 2027-01-01 from these sources.

**The action**, `gradle/actions` at the pinned commit e8fca55a592a1b6a1217db26eec54c8faaf5aceb:

- `sources/src/cache-service-basic.ts` saves and restores `caches` and `wrapper` of the Gradle user home and nothing else.
  It ignores the cache options that hold the key.
- With this provider the key has one effect, in `sources/src/gradle-user-home.ts`: it becomes the environment variable
  `GRADLE_ENCRYPTION_KEY` of every later step of the job. The bundled `dist/setup-gradle/main/index.js` agrees.
- `docs/setup-gradle.md` describes the key under Enhanced Caching only.

**Gradle 9.9.4**, the version of the wrapper:

- The configuration cache lies in `.gradle/configuration-cache` of the root project, outside the Gradle user home. No
  script or build file of this repository moves it.
- A key from the environment wins. Without one Gradle makes a random key and keeps it in `caches/9.9.4/cc-keystore` of the
  user home. The cache is encrypted either way, and nothing else in Gradle uses the key.

**The workflows.** The caches are the two directories above, `caches/modules-2` of the TestKit home, the Gradle home of
Qodana and the tools of mise. The list of caches on GitHub shows no other. No artifact holds
`.gradle/configuration-cache`. An artifact of `**/build/reports/**` can hold an HTML report of the configuration cache: one
of five downloaded report artifacts did, from a failed functional-test run. Gradle writes that report as plain text with or
without the key, so the key never protected it, and this change does not affect it.

**The runs.** In the logs of ten successful runs of `ci.yml` from 2026-12-31 and 2027-01-01, five of them on `main`, Gradle
stored a new configuration-cache entry 60 times and reused none. `qodana`, `upstream-records` and the `generate` job of
`dependency-submission.yml` never had the key, and Gradle stores its entry there too.

**The history.** The key and `cache-provider: basic` came together in phase 1, commit 2717e341 of 2026-11-22. That commit
is the pull request of the phase and no quick task. Basic was chosen for its MIT licence, because the enhanced provider is
proprietary. So the key has protected nothing since its first day.

**What changes for a run without the key:**

- Gradle makes its own key in each job. A second Gradle call of the same job finds it again.
- The fixture builds of `functional-test` change too. `GradleFixture.runner` passes the environment of the test JVM to
  every TestKit build, so these builds use the CI key today. Afterwards they use a key that Gradle keeps in the TestKit
  home. All fixture builds of a run share that home, so a test that builds twice and expects a reused entry still gets it.
- The next Gradle home that `main` saves also holds such a key, and every later run restores it. That key opens nothing,
  because no configuration cache leaves a runner. The cache entry of today should hold none, because the job that saved
  it had the key. Then each job makes its own until a change of the build files brings a new entry.
- The variable is gone from the environment of every build script, plugin and test.
- Cache hits and results stay the same. So should the duration, because no run reused an entry before.

**The weakest point.** No run of `functional-test` on CI has worked without the key yet. On the maintainer's workstation,
which has no such variable and whose TestKit homes hold keystores that Gradle made, the same builds ran in parallel: four
forks with an empty TestKit home on Gradle 9.9.3, and the four lanes of today on Gradle 9.9.4 (ADR-0033, More
Information). The pull request closes the gap: `ci.yml` and the actions are inputs of that suite, so it runs there without
the key, in a TestKit home that holds nothing but restored modules.
</proof>

<planning_decisions>

**Owners.** ADR-0040 owns the rule on secrets in workflows, and only it changes a decision. ADR-0016 owns the cache of CI
and ADR-0045 the dependency graph. Both keep their decisions and get corrected sentences and a dated note.
`docs/tooling.md` is the page for people who set a secret (ADR-0048), so the key leaves it. ADR-0029 gives the review
questions.

**The change of ADR-0040.** Until now the record forbade a secret to reporting jobs only, because the other Gradle jobs
received the key. That reason is gone, so the option it rejected becomes the rule. Options, Consequences, Confirmation and
the revisit criteria follow. The measurement of 2026-12-16 and the notes of earlier days stay, because they are dated.
`decision-makers` stays too.

The note has to be true before and after the merge, because nobody edits it in between. So it says that the task
recommended the change and that the merge of its pull request is the author's approval. No text says that the decision is
still open, and none says that the author has approved it.

**The sentence of ADR-0016 on the fingerprint.** It says that the mirror script adds the same to the configuration-cache
fingerprint on `main` and on pull requests. Its source, plan 02-31, gives one purpose: entries that `setup-gradle`
restores from `main` stay reusable. No run restores one, and inside a job the script is installed once, so the sentence
supports nothing today. It goes, as the same words in the driver on reproducibility do, and the dated note says so. The
reason before it stays: with one definition the step cannot drift between jobs.

**One task, one commit.** `verify-before-commit` counts a check for a commit only when it ran on exactly the content of
that commit. With two commits Gradle would have to run before each. One commit after all checks needs one run, and no
commit in between holds ADRs that contradict each other. The edits are exact, so seven files fit in one task.

**Alternatives.**

| Alternative                              | Why not                                                                                                                                            |
| ---------------------------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------- |
| Keep the key                             | It protects nothing, and the code of every pull request from a branch of this repository can read it                                               |
| Use the enhanced provider with the key   | The provider is proprietary, and keeping the state of a project is a beta behind a Develocity trial                                                |
| Add a check for the rule                 | The rule is a review duty, as ADR-0040 says. A new secret shows in the diff of a governed file, which the maintainer reads before the label. No failure so far asks for more |

**INFRA-10** asks for an "encrypted configuration cache", and 01-12-PLAN.md implemented it with this secret ("INFRA-10,
D-20"; D-20 is about Build Scans). Gradle encrypts the cache with its own key, so the words stay true and the requirement
is not touched. The note in ADR-0040 says so. The pull request tells it too, because the author owns the requirement.

**Governed files**, both through `.github/**`: `.github/workflows/ci.yml` and
`.github/actions/setup-gradle-ci/action.yml`. They are changed with the Edit tool only. When a prompt is declined, stop and
report. The pull request needs the label `governance-approved`.

**Texts that stay, on purpose:**

- `.planning/quick`, `phases`, `todos` and `debug` are records of their day.
- `.planning/STATE.md` names the key as live in a decision of phase 1. The file belongs to the orchestrator, and the block
  verification says how the line should read.
- The comments of `compose-smoke` and `doctor` in `ci.yml` say that no secret is involved. They become true.
- `scripts/upstream/changed-dependencies.sh` says that its job holds no secret (ADR-0040). That stays true.
- `settings-drift.yml` names the section "CI secrets" of `docs/tooling.md`, so its heading stays.

**Other branches.** Quick task 270101-ikl changes `scripts/**`, `governance/governed-paths.txt` and the Build Rules of
`.claude/CLAUDE.md`. This plan needs none of them. `INTEGRATIONS.md` is no source of `.claude/CLAUDE.md`, so nothing is
regenerated.

**No Qodana run.** No Kotlin, Java or Gradle file changes.

**GSD detectors of plan:pre.** API coverage: `detected: false` on this plan. Assumption delta: the phase query answers
`skipped: true, phase_unresolved`, because a quick task has no section in the roadmap. Its detector, run on this plan,
answers `detected: true` for five plain words ("second", "also", "alternative", "another", "chosen"). None of them turns
one of a thing into several: the change takes one of two secrets away. Schema gate: no schema file. Security: the threat
model below.
</planning_decisions>

<governed_texts>
**`.github/workflows/ci.yml`.** These two lines stand five times, always the same. Replace them, with their line ends, by
nothing (`replace_all`):

```yaml
        with:
          cache-encryption-key: ${{ secrets.GRADLE_ENCRYPTION_KEY }}
```

In the comment of `upstream-records`, old:

```yaml
  # records through the Gradle task `exportUpstreamRecords`, so the job sets up Java and Gradle. It gets no
  # `cache-encryption-key`, because a reporting job holds no secret (ADR-0040), and it never writes the cache, because a
  # home that holds only what one task resolves must not be the entry that the build jobs restore.
```

New:

```yaml
  # records through the Gradle task `exportUpstreamRecords`, so the job sets up Java and Gradle. It never writes the
  # cache, because a home that holds only what one task resolves must not be the entry that the build jobs restore.
```

**`.github/actions/setup-gradle-ci/action.yml`.** Remove these four lines of `inputs`:

```yaml
  cache-encryption-key:
    description: The key that encrypts the configuration cache. An action cannot read a secret, so the job passes it.
    required: false
    default: ""
```

And this last line of the step:

```yaml
        cache-encryption-key: ${{ inputs.cache-encryption-key }}
```
</governed_texts>

<patch>
The five files that are not governed. It applies to ba70a7d6 with `git apply`.

```diff
diff --git a/.planning/codebase/INTEGRATIONS.md b/.planning/codebase/INTEGRATIONS.md
--- a/.planning/codebase/INTEGRATIONS.md
+++ b/.planning/codebase/INTEGRATIONS.md
@@ -171,9 +171,8 @@ version comment on each `uses:` line names its version).
 **Secrets location:**
 - Local: untracked `.env` in the repository root (present; git-ignored through `.env` / `.env.*` with
   `!.env.example`). Compose reads it itself; it is never listed as an `env_file`.
-- CI: GitHub secrets `GRADLE_ENCRYPTION_KEY` (configuration-cache encryption in `setup-gradle`) and
-  `SETTINGS_READ_TOKEN` (read-only token for `settings-drift.yml`); repository variable `SETTINGS_DRIFT_SECTIONS`. CI
-  uses no Platform token and no registry login (images are pulled anonymously).
+- CI: GitHub secret `SETTINGS_READ_TOKEN` (read-only token for `settings-drift.yml`); repository variable
+  `SETTINGS_DRIFT_SECTIONS`. CI uses no Platform token and no registry login (images are pulled anonymously).
 
 ## Webhooks & Callbacks
 
diff --git a/docs/adr/0016-ci-dependency-downloads.md b/docs/adr/0016-ci-dependency-downloads.md
--- a/docs/adr/0016-ci-dependency-downloads.md
+++ b/docs/adr/0016-ci-dependency-downloads.md
@@ -1,6 +1,6 @@
 ---
 status: "accepted"
-date: "2026-12-30"
+date: "2027-01-01"
 decision-makers: ["repository author (gap G-02-1 decision, 2026-11-25; amendment decisions, 2026-12-17 and 2026-12-24)"]
 ---
 
@@ -28,8 +28,7 @@ repository reasons no more often than the shared infrastructure forces them to.
 - Local builds read exactly the repositories the settings files declare, and Renovate looks Maven dependencies up in the
   mirror first with the declared repositories behind it (amendment of 2026-12-24).
 - No weaker cache policy: the cache stays written from `main` only, and the provider stays `basic`.
-- Reproducibility: every run installs the same file with the same content, so configuration-cache entries restored from
-  `main` stay reusable.
+- Reproducibility: every run installs the same file with the same content.
 - The trust position of every download source is stated plainly.
 
 ## Considered Options
@@ -57,8 +56,7 @@ what local builds read or weakening the cache policy (amendment of 2026-12-24).
 - The local composite action `.github/actions/maven-central-mirror` installs the script into
   `${GRADLE_USER_HOME:-$HOME/.gradle}/init.d/`, and each Gradle job of `ci.yml` calls it after `setup-gradle`. A file
   there reaches every Gradle invocation of a job, including the one inside `scripts/doctor.sh --ci`, with no change to
-  any command line. One definition replaces a copy in each job, so the step cannot drift between jobs, and the init
-  script's contribution to the configuration-cache fingerprint is the same everywhere, on `main` and on pull requests.
+  any command line. One definition replaces a copy in each job, so the step cannot drift between jobs.
 - `scripts/ci/retry-on-rate-limit.sh` (plan 02-24) stays as the second line: it reruns a Gradle step once, after a delay,
   when Gradle reports HTTP 429 from whichever host answered.
 - `cache-provider: basic` and `cache-read-only` on pull requests stay as they are. Both stand once, in the local
@@ -272,3 +270,9 @@ rebased.
 - Updated on 2026-12-30 (quick task 261230-oqs): no decision changed. The jobs repeated the `setup-gradle` step with its
   cache settings; the step now stands once in `.github/actions/setup-gradle-ci`. An action cannot read a secret, so each
   job still passes the cache encryption key, and the advisory job passes none and asks for a read-only cache.
+- Updated on 2027-01-01 (quick task 270101-kfp): no decision changed. No job passes a cache encryption key any more, as
+  the rule on secrets of [ADR-0040](0040-workflow-hardening-rules.md) says. Two sentences counted on
+  configuration-cache entries that a run restores from `main`: the driver on reproducibility, and the one on the
+  composite action of the mirror, which said that the init script adds the same to the configuration-cache fingerprint
+  in every run. No run ever restored such an entry, because the `basic` provider saves only `caches` and `wrapper` of
+  the Gradle user home, so both sentences lost that part.
diff --git a/docs/adr/0040-workflow-hardening-rules.md b/docs/adr/0040-workflow-hardening-rules.md
--- a/docs/adr/0040-workflow-hardening-rules.md
+++ b/docs/adr/0040-workflow-hardening-rules.md
@@ -1,6 +1,6 @@
 ---
 status: "accepted"
-date: "2026-12-30"
+date: "2027-01-01"
 decision-makers:
   [
     "repository author (interim retrospective of phases 1-3 of 2026-12-14, recorded by quick task 261215-i6k, moved by quick task 261216-k8z)",
@@ -34,30 +34,30 @@ The question is which rules every workflow keeps beyond its grants, and how each
 ## Considered Options
 
 - Only the default persona of zizmor clean, as the `lint` job gates it.
-- No secret for any job that runs pull-request code.
 - Both the default and the pedantic persona clean, with the pedantic run as a review duty, the auditor-only findings
-  accepted, and rules for read-only reporting jobs, event values and log text (chosen).
+  accepted, and rules for secrets, read-only reporting jobs, event values and log text (chosen).
+- For secrets, no secret for any job that runs pull-request code (chosen), against no secret for read-only reporting
+  jobs only, which was the rule until 2027-01-01.
 
 ## Decision Outcome
 
-Chosen option: "both personas clean, with the rules for reporting jobs, event values and log text", because the
-pedantic persona reports what the default persona suppresses, and because the rule on secrets has to name the jobs it
-can hold for: the Gradle jobs of `ci.yml` other than the advisory job run pull-request code and need the optional
-cache encryption key.
+Chosen option: "both personas clean, with the rules for secrets, reporting jobs, event values and log text", because the
+pedantic persona reports what the default persona suppresses. The rule on secrets holds for every job that runs
+pull-request code, because none of them needs a secret.
 
-Six rules apply to every workflow:
+Seven rules apply to every workflow:
 
 - **zizmor personas.** Every workflow passes the default and the pedantic persona of zizmor with no finding. The `lint`
   job runs the default persona, so the pedantic run,
   `mise x -- zizmor --offline --no-progress --persona=pedantic .github/workflows .github/actions`, is a review duty of
-  every workflow change. Findings that only the auditor persona reports are accepted, today `secrets-outside-env` for
-  the optional cache encryption key that a job passes to the local action `setup-gradle-ci` through `with:` and for the
-  token of the settings drift check.
+  every workflow change. Findings that only the auditor persona reports are accepted, today one: `secrets-outside-env`
+  for the token of the settings drift check.
 - **Permissions and runs.** Each permission other than `contents: read` carries a one-line comment that says why, and
   each workflow sets a `concurrency` group.
+- **Secrets.** A job that runs pull-request code gets no secret of the repository, because that code could read it. The
+  job token is not meant: GitHub issues it for the job, and the grants of ADR-0001 limit it.
 - **Reporting jobs.** A read-only reporting job that runs pull-request code, such as the advisory job of the upstream
-  records, gets no secret, no permission beyond `contents: read` and posts no comment. The advisory job runs Gradle
-  without the optional cache encryption key.
+  records, gets no permission beyond `contents: read` and posts no comment.
 - **Event values.** In every workflow an event value reaches a `run:` script only through `env`, never as an expression
   inside `run:` (T-02-43).
 - **Log text.** A script that writes repository text or other untrusted text to the log of a workflow writes it behind a
@@ -72,12 +72,15 @@ Six rules apply to every workflow:
 
 - Good, because a workflow change meets the pedantic findings before merge although CI gates only the default persona.
 - Good, because no event value and no repository text in the log can turn into a script or a workflow command.
+- Good, because no code of a pull request, such as a new version of a dependency, can read a secret of the repository.
 - Good, because an owner who moves a tag or a branch cannot change the code that a workflow runs, and a new version
   arrives only as a pull request that changes the pin.
 - Bad, because the pedantic run is a review duty and not a gate, so a review that skips it lets a finding through.
-- Bad, because the two secrets that the auditor persona names stay outside a dedicated environment.
-- Bad, because the reporting-job rule does not cover the Gradle jobs other than the advisory job, which run
-  pull-request code with the optional cache encryption key.
+- Bad, because the token of the settings drift check, which the auditor persona names, stays outside a dedicated
+  environment.
+- Bad, because a run cannot keep its configuration cache for a later run, which would need a secret key. The key that
+  Gradle makes itself lies in the Gradle home that `main` saves and every job restores, so it would protect nothing
+  there.
 
 ### Confirmation
 
@@ -90,8 +93,9 @@ Three rules have an automated check and the rest are review duties.
   `unpinned-uses` audit of the pinned zizmor requires a full commit SHA for every action by default, and on a version
   comment that names another version than the pinned commit (`ref-version-mismatch`, which the step reports because it
   runs online with a token).
-- Review duty: the pedantic run, the accepted auditor findings, the shape of a reporting job, the injection test of a
-  new script and a missing version comment, which only the pedantic persona reports.
+- Review duty: the pedantic run, the accepted auditor findings, a secret in a job that runs pull-request code, the shape
+  of a reporting job, the injection test of a new script and a missing version comment, which only the pedantic persona
+  reports.
 
 No check runs the pedantic or the auditor persona.
 
@@ -105,20 +109,25 @@ No check runs the pedantic or the auditor persona.
 - Bad, because plan 01-12 met undocumented permissions and missing concurrency limits that only the pedantic persona
   reported, a standing requirement from earlier plans.
 
-### No secret for any job that runs pull-request code
-
-- Good, because it is one short rule with no exception to remember.
-- Bad, because the Gradle jobs of `ci.yml` other than the advisory job run pull-request code and receive the optional
-  cache encryption key, so the rule would be false for them from the day it was written (quick task 261215-i6k found
-  this in its first wording).
-
-### Both personas clean, with the rules for reporting jobs, event values and log text (chosen)
+### Both personas clean, with the rules for secrets, reporting jobs, event values and log text (chosen)
 
 - Good, because each rule names one failure that the phases met: an unexplained permission, piling runs, a token in a
   reporting job, an event value in a script, a log line read as a command.
 - Good, because the accepted auditor findings are named, so a new one stands out in review.
 - Bad, because the pedantic run depends on the review, as the Consequences say.
 
+### No secret for any job that runs pull-request code (chosen for secrets)
+
+- Good, because it is one short rule with no exception to remember.
+- Bad, because work that needs a secret has to run in a job of its own that no pull request starts.
+
+### No secret for read-only reporting jobs only
+
+- Good, because five other jobs of `ci.yml` received the cache encryption key, and the wider rule would have been false
+  for them. Quick task 261215-i6k chose this option for that reason.
+- Bad, because the key protected nothing (the update of 2027-01-01 below), and the rule left every job open that is not
+  a reporting job.
+
 ## More Information
 
 - Origin: the learnings of plans 01-09, 01-10, 01-12, 02-18 (threats T-02-42 and T-02-43) and 02-24, routed by the
@@ -129,8 +138,9 @@ No check runs the pedantic or the auditor persona.
 - Measured on 2026-12-16: the pedantic persona reports no finding, and the auditor persona reports six
   `secrets-outside-env` findings, five for the cache encryption key in `ci.yml` and one for the token of the settings
   drift check. Every workflow sets a `concurrency` group.
-- Revisit when a read-only reporting job needs a secret, a write permission or a comment, when the `lint` job gates on
-  the pedantic persona, or when the auditor persona reports a finding beyond the accepted ones.
+- Revisit when a job that runs pull-request code needs a secret, for example to keep the configuration cache between
+  runs, when a read-only reporting job needs a write permission or a comment, when the `lint` job gates on the pedantic
+  persona, or when the auditor persona reports a finding beyond the accepted ones.
 - The update of 2026-12-16 (quick task 261216-l5e) added a third form to the log rule, a decision of the author of the
   same day: a listing inside a `::stop-commands::` block whose token is random per run.
   `scripts/ci/functional-test-inputs.sh` already wrote its file listing that way (ADR-0033), while the rule named only a
@@ -148,3 +158,17 @@ No check runs the pedantic or the auditor persona.
   `setup-gradle-ci`. An action cannot read a secret, so each job that uses the key still names it, and `ci.yml` still
   shows which jobs hold it. Measured on that day with zizmor 1.33.1: no finding in the pedantic persona, and the same
   six findings in the auditor persona.
+- Updated on 2027-01-01 (quick task 270101-kfp): the rule on secrets changed. It covered read-only reporting jobs only,
+  because `build`, `integration-test`, `functional-test`, `compose-smoke` and `doctor` received the cache encryption
+  key. Now it covers every job that runs pull-request code, and no job gets the key. The task recommended the change,
+  and the merge of its pull request is the author's approval. The evidence of that day:
+  - The key encrypts the configuration cache of Gradle and nothing else. Gradle 9.9.4 keeps that cache in
+    `.gradle/configuration-cache` of the project. The `basic` provider of `setup-gradle`, which came in phase 1 together
+    with the key, saves only `caches` and `wrapper` of the Gradle user home
+    ([`cache-service-basic.ts`](https://github.com/gradle/actions/blob/e8fca55a592a1b6a1217db26eec54c8faaf5aceb/sources/src/cache-service-basic.ts)).
+    No other cache and no artifact of the workflows holds the directory.
+  - In the logs of ten runs of `ci.yml` Gradle stored a new configuration-cache entry 60 times and never reused one.
+  - Without the key Gradle makes one of its own. `qodana`, `upstream-records` and the `generate` job of the dependency
+    submission never had the key and run that way.
+  - INFRA-10 asks for an encrypted configuration cache. Gradle encrypts it with its own key too.
+  - zizmor 1.33.1 reports nothing in the default and the pedantic persona and one finding in the auditor persona.
diff --git a/docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md b/docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md
--- a/docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md
+++ b/docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md
@@ -1,6 +1,6 @@
 ---
 status: "accepted"
-date: "2026-12-30"
+date: "2027-01-01"
 decision-makers:
   [
     "repository author (quick tasks 261216-poq and 261217-cas, decisions of 2026-12-16 and 2026-12-17)",
@@ -124,8 +124,8 @@ Ten rules follow.
   defence for exactly that code. Its malicious-package detection, which only this option turns on, is experimental.
 - **The Gradle run.** `gradle.properties` is unchanged. The action runs the build once with its own flags, without
   isolated projects, without dependency verification and without configure-on-demand, and the build keeps its
-  configuration cache. The `generate` job does not pass the cache encryption key, so no configuration-cache entry is
-  restored and the plugin always sees a fresh configuration.
+  configuration cache. The cache that the `generate` job restores holds no configuration-cache entry, so the plugin
+  always sees a fresh configuration.
 
 ### Consequences
 
@@ -214,3 +214,7 @@ Ten rules follow.
   announced, so the test libraries that it brings neither ship nor raise alerts. The bullet "Test libraries that ship
   today" became "Test libraries stay out", its consequence and its revisit criterion are gone, and a check guards the
   rule. More Information no longer names the POM that declares the module, because UP-0037 does.
+- Updated on 2027-01-01 (quick task 270101-kfp): no decision changed. The bullet "The Gradle run" said that no
+  configuration-cache entry is restored because the job does not pass the cache encryption key. The reason is the `basic`
+  cache provider, which never saves such an entry, and no job has the key any more
+  ([ADR-0040](0040-workflow-hardening-rules.md)).
diff --git a/docs/tooling.md b/docs/tooling.md
--- a/docs/tooling.md
+++ b/docs/tooling.md
@@ -368,7 +368,7 @@ changed in its hooks. After the pull request has merged, `scripts/doctor.sh` fai
 ## CI secrets
 
 You need this section when the Settings drift workflow fails with `Bad credentials (HTTP 401)` or skips its check
-because its secret is missing, or when you want to replace a secret. The workflows read two secrets, which the
+because its secret is missing, or when you want to replace the secret. The workflows read one secret, which the
 maintainer sets. Every other token in the workflows comes from GitHub itself.
 
 Run the commands in your own terminal, in your clone. Paste a value only at the prompt of `gh`, never into a chat or a
@@ -391,13 +391,3 @@ pull request waits for this workflow.
    - `drift:`: the token works, but the settings differ from the declared ones.
    - `HTTP 401`: GitHub refused the token.
    - Any other error: check the repository and the permissions of the token first.
-
-**`GRADLE_ENCRYPTION_KEY`** is a random key. Jobs of `ci.yml` pass it to Gradle, which encrypts its configuration cache
-with it. The key never expires. Without the secret Gradle makes a key of its own, and the jobs run as before. You can
-replace the key at any time, because Gradle then only builds its configuration cache again.
-
-1. Run `openssl rand -base64 16 | gh secret set GRADLE_ENCRYPTION_KEY`, which makes the key as the
-   [Gradle action](https://github.com/gradle/actions/blob/main/docs/setup-gradle.md#cache-encryption-key) recommends.
-   The value goes straight into the secret, and you never see it.
-2. Run `gh workflow run ci.yml`, open the link and wait for the run to end. When Gradle cannot use the stored key, the
-   run fails with `Error loading encryption key`. When the run succeeds, Gradle has accepted the key.
```
</patch>

<tasks>

<task type="tracer">
  <name>Task 1: Give no secret to the jobs that run pull-request code, and decide it in ADR-0040</name>
  <files>.github/workflows/ci.yml, .github/actions/setup-gradle-ci/action.yml, docs/adr/0040-workflow-hardening-rules.md, docs/adr/0016-ci-dependency-downloads.md, docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md, docs/tooling.md, .planning/codebase/INTEGRATIONS.md</files>
  <read_first>.github/workflows/ci.yml, .github/actions/setup-gradle-ci/action.yml, docs/adr/0040-workflow-hardening-rules.md, the section "CI secrets" of docs/tooling.md, the blocks governed_texts and patch of this plan</read_first>
  <action>
    1. Edit ci.yml and then action.yml with the Edit tool, exactly as the block governed_texts says. Both are governed:
       never write them from the shell, and when a prompt is declined, stop and report. cache-read-only, the cache
       provider and every other line stay.
    2. Apply the block patch with the Edit tool, or write the diff to a temporary file outside the repository and run git
       apply. When a hunk does not fit because the file moved on, stop and report instead of fitting the text by guess.
       docs/tooling.md ends after the list of the answers of the drift check.
    3. Leave .planning/STATE.md to the orchestrator, and scripts/, governance/ and .claude/ as they are. Do not run gh
       secret, and change nothing on GitHub.
    4. Stage the seven files by name and run every check of verify except the lint. When a check makes you change a file,
       stage it and run all of them again, so that they ran on exactly the content of the commit.
    5. Commit the seven files in one commit:
       ci: pass no secret to the jobs that run pull-request code (quick task 270101-kfp).
    6. Run the lint on the commit, because it needs a clean tree. When a step is partial or skipped, the SUMMARY names it
       with the cause. A fix goes into a new commit, after the checks of step 4 on its content.
  </action>
  <verify>
    <automated>mise x -- actionlint</automated>
    <fails_when>non-zero exit, for example with `input "cache-encryption-key" is not defined in action` when a job still passes the key</fails_when>
    [VALIDATED: bash -n exit 0; passes on the edited copy, exit 1 with one leftover block]
    <automated>mise x -- zizmor --offline --no-progress .github/workflows .github/actions</automated>
    <fails_when>non-zero exit: a finding in the default persona</fails_when>
    [VALIDATED: bash -n exit 0; passes on the edited copy]
    <automated>mise x -- zizmor --offline --no-progress --persona=pedantic .github/workflows .github/actions</automated>
    <fails_when>non-zero exit: a finding in the pedantic persona</fails_when>
    [VALIDATED: bash -n exit 0; passes on the edited copy]
    <automated>set -o pipefail; mise x -- zizmor --offline --no-progress --no-exit-codes --persona=auditor --format=json .github/workflows .github/actions | jq -e '[.[] | select(.ignored | not) | [.ident, .locations[0].symbolic.key.Local.verbatim_path]] == [["secrets-outside-env", ".github/workflows/settings-drift.yml"]]' # [HEAD=6 EXPECT==1]</automated>
    <fails_when>non-zero exit, with "false" when the auditor persona reports any other set of findings than the one on the settings drift token, or without it when zizmor itself fails</fails_when>
    [VALIDATED: bash -n exit 0; passes on the edited copy, exit 1 at HEAD and with one secret put back, exit 4 without files]
    <automated>grep -q '^- [*][*]Secrets[.][*][*] A job that runs pull-request code gets no secret of the repository' docs/adr/0040-workflow-hardening-rules.md && grep -q '^Seven rules apply to every workflow:$' docs/adr/0040-workflow-hardening-rules.md && grep -q '^- Updated on 2027-01-01 (quick task 270101-kfp): the rule on secrets changed' docs/adr/0040-workflow-hardening-rules.md # [HEAD=absent EXPECT==present]</automated>
    <fails_when>non-zero exit: the rule, the number of rules or the dated note is missing</fails_when>
    [VALIDATED: bash -n exit 0; passes on the edited copy, exit 1 at HEAD]
    <automated>grep -rnE 'GRADLE_ENCRYPTION_KEY|cache-encryption-key' .github docs .planning/codebase; test $? -eq 1 # [HEAD=12 EXPECT==0]</automated>
    <fails_when>non-zero exit: a live text still names the key, with its line in the output, or a directory could not be read</fails_when>
    [VALIDATED: bash -n exit 0; passes on the edited copy, exit 1 at HEAD]
    <automated>mise x -- ./gradlew checkAdrs checkToolingInventory architectureTest spotlessCheck --console=plain --no-watch-fs</automated>
    <fails_when>non-zero exit, or no "BUILD SUCCESSFUL" line</fails_when>
    [VALIDATED: bash -n exit 0] Syntax only: planning ran no Gradle.
    <automated>env -u GH_TOKEN mise x -- scripts/lint.sh</automated>
    <fails_when>non-zero exit, or a partial or skipped step whose cause the SUMMARY does not record. The step zizmor runs the default persona online</fails_when>
    [VALIDATED: bash -n exit 0] Planning ran seven of its steps and no full lint.
  </verify>
  <done>No job of ci.yml passes the key, setup-gradle-ci has the one input cache-read-only, ADR-0040 holds the wider rule and its note, no live text describes the key, and every check except the lint passed on exactly the content of the one commit, the lint on the commit itself.</done>
</task>

</tasks>

<threat_model>
Security: ASVS level 1, blocking threshold high.

## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| pull request to runner | the Gradle jobs run build scripts, plugins, dependencies and tests that a pull request can change |
| runner to GitHub | caches and artifacts leave the runner, and later runs or readers of the repository get them |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-kfp-01 | Information Disclosure | the key in the environment of five jobs that run pull-request code | medium | mitigate | Task 1 removes it from the jobs and the input from the action. The check with the auditor persona is a gate of this task only. Afterwards the rule is a review duty, as ADR-0040 says, and no check finds a new secret by itself |
| T-kfp-02 | Information Disclosure | a configuration cache that leaves a runner and is opened with a key that Gradle made | low | accept | No cache and no artifact holds `.gradle/configuration-cache` (block proof). ADR-0040 names a job that wants to keep it as a reason to revisit |
| T-kfp-03 | Denial of Service | a Gradle job that fails without the key | medium | mitigate | The pull request runs all five jobs without it before the merge, the functional tests included |
| T-kfp-04 | Repudiation | a record that claims an approval which the author did not give | medium | mitigate | The note of ADR-0040 says that the task recommended the change and that the merge is the approval. No text says that the author has approved it |
| T-kfp-05 | Information Disclosure | the unused secret that stays in the GitHub settings | low | mitigate | The orchestrator removes it after the merge, with the author's approval (block verification) |
| T-kfp-SC | Tampering | npm/pip/cargo installs | low | accept | The plan installs no package and changes no dependency |
</threat_model>

<verification>
Before the push: every command of the verify block passes on the committed content, and the orchestrator reads the governed
diff, which for `.github` is 2 insertions and 18 deletions in two files.

In the record commit of this branch the orchestrator corrects the line of plan 01-14 in `.planning/STATE.md`. The line can
be true already at the merge, because it then says who reads the key and not whether the secret exists. Old:
`repository and security settings, governance-approved label and GRADLE_ENCRYPTION_KEY are live,`. New:
`repository and security settings and governance-approved label are live, GRADLE_ENCRYPTION_KEY was set and no job reads it since quick task 270101-kfp,`.
The rest of the line stays. It needs no change after the secret is removed.

The body of the pull request names the change of ADR-0040 as what the author decides with the merge, and holds this
sentence: "Plan 01-12 implemented INFRA-10 with this secret, and the requirement holds without it, because Gradle encrypts
the configuration cache with a key that it makes itself."

On the pull request:

- All required checks pass, and `functional-test` runs its suite instead of skipping it.
- This check of the CI run passes, with `RUN_ID` set to the run of `ci.yml`:

  <automated>set -euo pipefail; : "${RUN_ID:?set it to the CI run of the pull request}"; LOG="$(mktemp)"; trap 'rm -f "$LOG"' EXIT; env -u GH_TOKEN gh run view "$RUN_ID" -R aanbrn/axon5-dcb-courses --log > "$LOG"; if grep -q 'GRADLE_ENCRYPTION_KEY: ' "$LOG"; then echo 'a job still receives the key'; exit 1; fi; for job in 'Build' 'Integration tests and coverage' 'Functional tests (build-logic)' 'Compose smoke test' 'Doctor'; do awk -F '\t' -v job="$job" '$1 == job && /Configuration cache entry stored/ { found = 1 } END { exit !found }' "$LOG" || { echo "no stored entry in: $job"; exit 1; }; done</automated>
  <fails_when>non-zero exit, with "a job still receives the key", "no stored entry in:" and the job, or the error of gh or of an unset RUN_ID</fails_when>
  [VALIDATED: bash -n exit 0; run it with `bash -c` or from a file. Exit 1 on run 53107580223 of main, which has the key, on a log without the entry of one job, on an empty log and without RUN_ID; exit 0 on the log of that run without the key]

After the merge, by the orchestrator and by no task of this plan:

1. Wait for the green CI run of the merge commit on `main`, as the skill `merge-pull-request` says.
2. Remove the secret `GRADLE_ENCRYPTION_KEY` from the GitHub settings, with the author's approval and as the skill
   `change-outside-services` says. Do it only after step 1, so that a revert of the merge would still find the secret. A
   branch that was cut before the merge runs without a key then, and Gradle makes its own.

When the author does not want the change, the pull request is closed without a merge, and the secret stays.
</verification>

<success_criteria>
- No job that runs pull-request code receives a secret of the repository, and CI works as before.
- ADR-0040 decides that and keeps the former rule with its reason. Its note is true before and after the merge.
- Every live text agrees with it, and the removal of the secret has its place after the merge.
</success_criteria>

<output>
Create `.planning/quick/270101-kfp-no-job-of-ci-receives-the-secret-gradle-/270101-kfp-SUMMARY.md` when done, with the
Verification list of the `verify-before-commit` skill, the governed files that were touched and any prompt that was
declined. It also lists the two steps that the orchestrator still has to do, with their time:

- in the record commit of this branch, the line in `.planning/STATE.md`, with the new text of the block verification;
- after a green CI run of the merge commit on `main` and with the author's approval, the removal of the secret
  `GRADLE_ENCRYPTION_KEY` from the GitHub settings.
</output>
