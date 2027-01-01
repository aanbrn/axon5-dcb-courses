---
phase: quick-270101-fvw
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - docs/tooling.md
  - .github/workflows/settings-drift.yml
  - .planning/todos/completed/2026-12-20-document-the-ci-secrets-and-how-to-rotate-them.md
  - .planning/todos/pending/2026-12-20-document-the-ci-secrets-and-how-to-rotate-them.md
files_deleted:
  - .planning/todos/pending/2026-12-20-document-the-ci-secrets-and-how-to-rotate-them.md
autonomous: true
requirements: [TOOL-01, CICD-08]

estimate:
  tokens: 10000
  raw_tokens: 20000
  tasks: 1
  confidence: high

must_haves:
  truths:
    - "A maintainer whose Settings drift run fails with HTTP 401 finds in docs/tooling.md what to choose for the new token, how to store it from their own terminal and how to see in the log of a run that it works"
    - "The section names every secret that a workflow reads and no other: SETTINGS_READ_TOKEN and GRADLE_ENCRYPTION_KEY"
    - "For each secret the section says which workflow reads it, what happens when it is missing, and what happens when it expires or that it never does"
    - "The section takes no run for a proof that it is not: a drift run counts only when its log says that the settings were compared, and a CI run only shows that Gradle accepted the key"
    - "A drift run without the token still succeeds, and its notice sends the reader to the section instead of a plan; a run with a refused token still fails"
    - "Neither a value nor an expiry date of a token is written down, and nobody read, set or listed a secret for this task"
  artifacts:
    - path: "docs/tooling.md"
      provides: "The how-to for the person who creates or renews a secret of CI"
      contains: "## CI secrets"
    - path: ".github/workflows/settings-drift.yml"
      provides: "The pointer to the how-to, in the header comment and in the notice of a skipped run"
      contains: "See CI secrets in docs/tooling.md."
    - path: ".planning/todos/completed/2026-12-20-document-the-ci-secrets-and-how-to-rotate-them.md"
      provides: "The closed todo"
      contains: "Closed in quick task 270101-fvw on 2027-01-01."
  key_links:
    - from: ".github/workflows/settings-drift.yml"
      to: "docs/tooling.md"
      via: "the header comment and the notice name the section CI secrets"
      pattern: "CI secrets"
    - from: "docs/tooling.md"
      to: ".github/workflows/settings-drift.yml"
      via: "the reader checks a new token by starting this workflow"
      pattern: "gh workflow run settings-drift\\.yml"
    - from: "docs/tooling.md"
      to: ".github/workflows/ci.yml"
      via: "the reader checks a new key by starting this workflow"
      pattern: "gh workflow run ci\\.yml"
---

<objective>
When a secret of CI expires or has to be replaced, the maintainer finds on one page what to do, and can tell afterwards
that it worked.

Purpose: on 2026-12-20 the token of the settings drift check was about to expire, and the steps to renew it had to be
pieced together from a plan of phase 1. ADR-0048 puts a procedure that only a person carries out in the documentation
for people.

Output: the section "CI secrets" at the end of `docs/tooling.md`, a header comment and a notice in
`settings-drift.yml` that point to it, and the closed todo.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.claude/skills/verify-before-commit/SKILL.md
@docs/tooling.md
@.github/workflows/settings-drift.yml
@.planning/todos/pending/2026-12-20-document-the-ci-secrets-and-how-to-rotate-them.md
</context>

<planning_decisions>

**The secrets.** A search of `.github/` for `secrets.` gives two names and no other form (no `secrets: inherit`, no
`secrets[...]`). There is no reusable workflow. The composite actions cannot read a secret: `setup-gradle-ci` gets the
key from five jobs of `ci.yml` as an input. The other tokens are `github.token`, which nobody creates.

**What the todo did not know.**

| The todo                                                   | The code of today                                                                                   |
| ---------------------------------------------------------- | --------------------------------------------------------------------------------------------------- |
| The comment of `settings-drift.yml` cites the plan.        | The notice of a skipped run cites it too, and a reader of the log sees only that. Both change.      |
| `GRADLE_ENCRYPTION_KEY` needs a rotation procedure.        | It does, but it never expires, and the jobs run without it. The section says so.                    |
| `gh run watch --exit-status` proves the new token.         | It does not. A run without the secret succeeds too, a failed run can mean that only the settings differ, and without a run number the command fails when the run has already ended. The section opens the run by its link and reads the log. |

**Where each statement of the section comes from.** Checked on 2027-01-01.

| Statement                                                    | Proof                                                                                                                                                                  |
| ------------------------------------------------------------ | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Without the token the run succeeds with a notice             | The step of the workflow, run locally with an empty `GH_TOKEN`: the notice and exit 0                                                                                  |
| With an expired token it fails with the quoted text          | The same step with a made-up token: `gh: Bad credentials (HTTP 401)` and exit 1. GitHub refuses an expired token the same way                                           |
| `no drift` and `drift:` both mean that the token works        | `scripts/github-settings.sh` prints either line only after every request has succeeded, and a skipped run never reaches the script                                      |
| Warnings about settings that are not visible are normal      | The log of the scheduled run of 2026-12-28, which succeeded: eight such warnings, then `no drift in the visible settings`. The script says why                          |
| `gh workflow run` prints a link to its run                   | The help and the source of gh 2.108.0, the release that `mise.toml` pins. In the rare case without a link it prints the command that lists the runs                      |
| `gh secret set` confirms what it stored                      | The source of the same release: a line with the name of the secret and the repository                                                                                  |
| No pull request waits for the workflow                       | Its triggers, and `.github/rulesets/main.json`                                                                                                                         |
| Repository and permissions of the token                      | Plan 01-14 of phase 1, which created it                                                                                                                                |
| `gh secret set` asks for the value, and takes it from a pipe | `gh secret set --help`, and the source of the command: it asks only in a terminal and drops the newline at the end                                                     |
| The command for the key                                      | `docs/setup-gradle.md` of gradle/actions at the commit that `setup-gradle-ci` pins                                                                                     |
| Without the key Gradle makes its own                         | The action exports the key only when it got one (`gradle-user-home.ts`), and Gradle 9.9.4 then takes a key from its keystore (`EncryptionKind.kt`, `KeyStoreKeySource.kt`) |
| A new key costs only the stored configuration cache          | The Gradle manual, Configuration Cache Requirements: with another key Gradle does not reuse the cached configurations                                                   |
| A key that Gradle cannot use fails the build                 | `DefaultEncryptionService.kt` of Gradle 9.9.4: "Error loading encryption key from ..." No log says which key a run used, so the section claims only that Gradle accepted it |

Two points could not be proven without a real token, so the section is worded to stay true either way: whether GitHub
offers to regenerate a token, which its documentation does not describe, and which error a token with too few permissions
gets.

**Owners (ADR-0029).** The place of a how-to for a person: ADR-0048. What a job does without the secret: the workflow.
Which jobs may hold a secret: ADR-0040. The cache of CI: ADR-0016. The section states none of their reasons. The comment
of the workflow keeps only what its own job does, and the section owns the steps. `.planning/codebase/INTEGRATIONS.md`
names both secrets as a map and says nothing about their renewal, so it stays.

**The place (question 5).** Compared: `.github/CONTRIBUTING.md`, which contributors read, who cannot set a secret here;
ADR-0040, which decides and holds no steps; `docs/tooling.md`, which already tells a person how to sign in to GitHub,
Codex and CodeRabbit. The section stands last, after the two other sections for the maintainer, because it is needed
least often. The introduction of the page stays true: a credential belongs to running a tool.

**Governed.** `.github/workflows/settings-drift.yml` is governed by `.github/**`, so the pull request needs the label
`governance-approved`. `docs/tooling.md` and the todo are not governed.

**Tested in a scratch clone with the patch below:** the lint steps `zizmor` (with its online audits), `actionlint`,
`typos`, `vale`, `editorconfig`, `latin-script`, `link-anchors`, `link-cycles` and `claude-md-citations` pass, Prettier
in the pinned version accepts both files, zizmor offline with the pedantic persona (a review duty of ADR-0040) finds
nothing, and the step behaves as the table says.

**GSD detectors of plan:pre.** API coverage: `detected: false` on this plan. Assumption delta: skipped, because a quick
task has no section in the roadmap. Schema gate: no schema file. Security: the threat model below.
</planning_decisions>

<tasks>

<task type="auto">
  <name>Task 1: Write the section on the CI secrets and point the drift workflow to it</name>
  <files>docs/tooling.md, .github/workflows/settings-drift.yml, .planning/todos/completed/2026-12-20-document-the-ci-secrets-and-how-to-rotate-them.md, .planning/todos/pending/2026-12-20-document-the-ci-secrets-and-how-to-rotate-them.md</files>
  <read_first>
    - docs/tooling.md, its last two sections
    - .github/workflows/settings-drift.yml, whole
    - the pending todo
  </read_first>
  <action>
1. Change `docs/tooling.md` and `.github/workflows/settings-drift.yml` exactly as the section patch below shows, each with
   the file tools. The workflow is governed: when its prompt is declined, stop and report.
2. Move the todo with `git mv` from `.planning/todos/pending/` to `.planning/todos/completed/`, under the same name. Add
   `completed: 2027-01-01` and `status: completed` as the last two lines of its front matter, and the text of the section
   closing_note below at its end, after an empty line.
3. Never run `gh secret` or another command that reads, sets or lists a secret, and start no workflow.
4. Read the section once more as the maintainer whose drift run has just failed, and answer the five questions of ADR-0029
   for both files in the SUMMARY.
5. Commit the files as one commit, with the message
   `docs(tooling): say how to create and renew the secrets of CI (quick task 270101-fvw)`, then run the commands below.
   Leave `.planning/STATE.md` to the orchestrator.
  </action>
  <verify>
    <automated>P=$(awk '/^```diff$/{f=1;next} /^```$/{f=0} f' .planning/quick/270101-fvw-docs-tooling-md-has-one-short-section-on-the-secrets-of-ci-t/270101-fvw-PLAN.md) && test -n "$P" && printf '%s\n' "$P" | patch -p1 -R -f -F0 --dry-run # both files hold the texts of the plan word for word [HEAD=1 EXPECT==0 @64e53b54]</automated>
    <fails_when>non-zero exit, with a line "N out of N hunks failed" for a text of the section, the comment or the notice that is missing or differs</fails_when>
    [VALIDATED: bash -n exit 0]
    Observed: exit 1 on the lane today, exit 0 in the scratch clone with the change.
    <automated>W=$(grep -rhoE 'secrets\.[A-Za-z_]+' .github | sed 's/^secrets\.//' | sort -u) && test -n "$W" && ! grep -rnE 'secrets(\[|: *inherit)' .github && S=$(sed -n '/^## CI secrets$/,/^## /p' docs/tooling.md | grep -oE '[A-Z]+(_[A-Z]+)+' | sort -u) && diff <(printf '%s\n' "$W") <(printf '%s\n' "$S") # the secrets of the workflows are the secrets of the section [HEAD=1 EXPECT==0 @64e53b54]</automated>
    <fails_when>non-zero exit: a line with "<" names a secret that a workflow reads and the section leaves out, a line with ">" one that no workflow reads, or a printed line of `.github` passes secrets in another form</fails_when>
    [VALIDATED: bash -n exit 0]
    Observed: exit 1 on the lane today, exit 0 and no output in the scratch clone with the change.
    <automated>R=$(ruby -ryaml -e 'puts YAML.load_file(ARGV[0])["jobs"]["drift"]["steps"].last["run"]' .github/workflows/settings-drift.yml) && N=$(printf '%s\n' "$R" | env -i PATH="$PATH" GH_TOKEN= bash -e -o pipefail) && printf '%s\n' "$N" && test "$N" = '::notice::Settings drift check skipped: the SETTINGS_READ_TOKEN secret does not exist. See CI secrets in docs/tooling.md.' # the step of the workflow, run without a token [HEAD=1 EXPECT==0 @64e53b54]</automated>
    <fails_when>non-zero exit: the workflow is no valid YAML, the step fails without a token, or the printed notice still names a plan</fails_when>
    [VALIDATED: bash -n exit 0]
    Observed: exit 1 on the lane today with the old notice, exit 0 with the new one in the scratch clone.
    <automated>T=2026-12-20-document-the-ci-secrets-and-how-to-rotate-them.md && test ! -e ".planning/todos/pending/$T" && grep -x 'completed: 2027-01-01' ".planning/todos/completed/$T" && grep -x 'status: completed' ".planning/todos/completed/$T" && grep -x '## Solution' ".planning/todos/completed/$T" && grep -x 'Closed in quick task 270101-fvw on 2027-01-01.' ".planning/todos/completed/$T" # [HEAD=1 EXPECT==0 @64e53b54]</automated>
    <fails_when>non-zero exit, or fewer than four printed lines: the todo is still pending, lost its text, or is not closed</fails_when>
    [VALIDATED: bash -n exit 0]
    Observed: exit 1 and no output on the lane today, exit 0 and four lines in the scratch clone with the change.
    <automated>mise x -- ./gradlew spotlessCheck checkToolingInventory --console=plain</automated>
    <fails_when>non-zero exit, or no "BUILD SUCCESSFUL" line: a changed file is not formatted, or the tool table no longer matches `mise.toml`</fails_when>
    [VALIDATED: bash -n exit 0]
    <automated>env -u GH_TOKEN mise x -- zizmor --offline --no-progress --persona=pedantic .github/workflows .github/actions && env -u GH_TOKEN mise x -- scripts/lint.sh # GH_TOKEN of this session is outdated; without it the tools use the login of gh</automated>
    <fails_when>non-zero exit, no "No findings to report" from the first command, or a summary line that does not say "0 failed"</fails_when>
    [VALIDATED: bash -n exit 0]
  </verify>
  <done>A maintainer can renew either secret of CI and check the new value with the section alone, a skipped drift run sends
  its reader there, no file under `.github` cites a plan any more, the todo is closed, and every command above ends with 0
  on the commit.</done>
</task>

</tasks>

<patch>

```diff
--- a/.github/workflows/settings-drift.yml
+++ b/.github/workflows/settings-drift.yml
@@ -5,11 +5,13 @@ name: Settings drift
 # check mode of the script issues GET requests only, and the token it receives is a read-only
 # fine-grained token. The workflow is deliberately not a required status check.
 #
-# Until the author creates the `SETTINGS_READ_TOKEN` secret (approval gate, plan 01-14) the job
-# prints a notice and succeeds. The repository variable `SETTINGS_DRIFT_SECTIONS` records, as
-# space-separated section names, which sections the author has applied while those are only some of
-# the sections that `scripts/github-settings.sh --help` names. The job passes each recorded name as
-# an `--only` option; when the variable is unset it passes none, and the script checks every section.
+# Without the `SETTINGS_READ_TOKEN` secret the job prints a notice and succeeds. The section
+# "CI secrets" of docs/tooling.md says how to create and renew the token.
+#
+# The repository variable `SETTINGS_DRIFT_SECTIONS` records, as space-separated section names,
+# which sections the author has applied while those are only some of the sections that
+# `scripts/github-settings.sh --help` names. The job passes each recorded name as an `--only`
+# option; when the variable is unset it passes none, and the script checks every section.
 on:
   schedule:
     - cron: "17 5 * * 1"
@@ -48,7 +50,7 @@ jobs:
           DRIFT_SECTIONS: ${{ vars.SETTINGS_DRIFT_SECTIONS }}
         run: |
           if [[ -z "${GH_TOKEN}" ]]; then
-            echo "::notice::Settings drift check skipped: the SETTINGS_READ_TOKEN secret does not exist yet. The author creates the read-only token at the approval gate (plan 01-14)."
+            echo "::notice::Settings drift check skipped: the SETTINGS_READ_TOKEN secret does not exist. See CI secrets in docs/tooling.md."
             exit 0
           fi
 
--- a/docs/tooling.md
+++ b/docs/tooling.md
@@ -364,3 +364,40 @@ checkout installs GSD for itself. Before you approve a new release, Claude Code
 changed in its hooks. After the pull request has merged, `scripts/doctor.sh` fails in every other checkout with
 "installed GSD <old> differs from `governance/gsd-version` <new>" and prints the reinstall command. Run it, then run
 `scripts/doctor.sh` again.
+
+## CI secrets
+
+You need this section when the Settings drift workflow fails with `Bad credentials (HTTP 401)` or skips its check
+because its secret is missing, or when you want to replace a secret. The workflows read two secrets, which the
+maintainer sets. Every other token in the workflows comes from GitHub itself.
+
+Run the commands in your own terminal, in your clone. Paste a value only at the prompt of `gh`, never into a chat or a
+file. `gh secret set` confirms that it has stored the secret, and `gh workflow run` prints a link to the run that it has
+started.
+
+**`SETTINGS_READ_TOKEN`** is a fine-grained personal access token. With it, `settings-drift.yml` reads the settings of
+the repository on GitHub every week and compares them with the ones declared in `.github/`. Without the secret the
+workflow succeeds, but it compares nothing and says so in a notice. When the token has expired, the workflow fails. No
+pull request waits for this workflow.
+
+1. On the GitHub page [Fine-grained tokens](https://github.com/settings/personal-access-tokens), generate a new token,
+   or regenerate the old one when its page offers that.
+2. Give a new token access to this repository only, and the permissions Administration and Metadata, both read-only. Its
+   name and its expiration date are up to you. Check that a regenerated token has the same access and no more.
+3. Copy the token, run `gh secret set SETTINGS_READ_TOKEN` and paste it at the prompt.
+4. Run `gh workflow run settings-drift.yml`, open the link and wait for the run to end. The log of its job, not the
+   green check mark, tells you whether the token works:
+   - `no drift`: the token works. Warnings that a setting is not visible to the token are normal.
+   - `drift:`: the token works, but the settings differ from the declared ones.
+   - `HTTP 401`: GitHub refused the token.
+   - Any other error: check the repository and the permissions of the token first.
+
+**`GRADLE_ENCRYPTION_KEY`** is a random key. Jobs of `ci.yml` pass it to Gradle, which encrypts its configuration cache
+with it. The key never expires. Without the secret Gradle makes a key of its own, and the jobs run as before. You can
+replace the key at any time, because Gradle then only builds its configuration cache again.
+
+1. Run `openssl rand -base64 16 | gh secret set GRADLE_ENCRYPTION_KEY`, which makes the key as the
+   [Gradle action](https://github.com/gradle/actions/blob/main/docs/setup-gradle.md#cache-encryption-key) recommends.
+   The value goes straight into the secret, and you never see it.
+2. Run `gh workflow run ci.yml`, open the link and wait for the run to end. When Gradle cannot use the stored key, the
+   run fails with `Error loading encryption key`. When the run succeeds, Gradle has accepted the key.
```

</patch>

<closing_note>

```text
Closed in quick task 270101-fvw on 2027-01-01.

- `docs/tooling.md` has the section "CI secrets". It covers the two secrets that the workflows read.
- `settings-drift.yml` cited the plan in two places, its header comment and the notice of a skipped run. Both now name the
  section.
- `GRADLE_ENCRYPTION_KEY` never expires, and the jobs also run without it, so its renewal is never urgent.
```

</closing_note>

<threat_model>
Security: ASVS level 1, blocking threshold high.

## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| The person's terminal -> the secrets of the repository | A value crosses here once, when it is stored |
| The page -> the person who follows it | A wrong scope or command on the page becomes a real token |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-270101-fvw-01 | Information Disclosure | A value ends up in a chat, a file, the shell history or this repository | high | mitigate | The section has the token pasted at the hidden prompt of `gh` and pipes the key from its generator into `gh`; no command holds a value as an argument; the executor runs no `gh secret`; the gitleaks hook screens the commit |
| T-270101-fvw-02 | Elevation of Privilege | A renewed token gets more access than the drift check needs | medium | mitigate | Step 2 of the section names the one repository and the two read-only permissions, and no other |
| T-270101-fvw-03 | Tampering | The edit of the workflow changes what the job does | medium | mitigate | The patch touches a comment and one notice; the step runs without a token in the verification, zizmor and actionlint pass, and the governed path needs the label `governance-approved` |
| T-270101-fvw-SC | Tampering | npm/pip/cargo installs | low | accept | The plan installs nothing |
</threat_model>

<verification>
1. The commit changes exactly the files of `files_modified`.
2. The section holds no value, no expiry date and no lifetime of a token.
3. No Qodana run and no architecture suite: no Kotlin or Gradle file and no document that the architecture rules read
   changes.
4. The batch runs the whole `env -u GH_TOKEN mise x -- scripts/lint.sh` once more after its last commit and before the
   push.
5. Whether the section is clear, the author alone says, in the review of the pull request (ADR-0044).
</verification>

<success_criteria>
- The next time the token of the drift check expires, nobody opens a planning file to renew it.
</success_criteria>

<output>
Create `.planning/quick/270101-fvw-docs-tooling-md-has-one-short-section-on-the-secrets-of-ci-t/270101-fvw-SUMMARY.md` when done.
</output>
