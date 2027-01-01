---
phase: quick-270101-fvw
plan: 01
subsystem: infra
tags: [github-actions, secrets, docs]

requires: []
provides:
  - "Section \"CI secrets\" in docs/tooling.md: how to create, renew and check the two secrets of CI"
  - "settings-drift.yml points to that section in its header comment and in the notice of a skipped run"
affects: [ci, tooling-docs]

actuals:
  tokens: 1757
  tasks: 1
  commits: 1
plan_head_before: 2ae86446224331f655d8ed26d791972c50ef461a
plan_head_after: 0c437a9810eb189225cf89e80e8fd457d20647c1

tech-stack:
  added: []
  patterns: []

key-files:
  created:
    - .planning/todos/completed/2026-12-20-document-the-ci-secrets-and-how-to-rotate-them.md
  modified:
    - docs/tooling.md
    - .github/workflows/settings-drift.yml

key-decisions:
  - "None beyond the plan: its texts were applied word for word"

requirements-completed: [TOOL-01, CICD-08]

coverage:
  - id: D1
    description: "docs/tooling.md has the section \"CI secrets\" for SETTINGS_READ_TOKEN and GRADLE_ENCRYPTION_KEY"
    verification:
      - kind: other
        ref: "second automated command of Task 1: the secrets that .github reads equal the secrets named in the section"
        status: pass
    human_judgment: true
    rationale: "Only the author says whether the section is clear (ADR-0044), and the steps that need a real token or a real key were not carried out"
  - id: D2
    description: "A skipped drift run prints a notice that names the section, and no plan is cited under .github"
    verification:
      - kind: other
        ref: "third automated command of Task 1: the step of the workflow, run without a token"
        status: pass
    human_judgment: false
  - id: D3
    description: "The todo is closed and moved to .planning/todos/completed/"
    verification:
      - kind: other
        ref: "fourth automated command of Task 1"
        status: pass
    human_judgment: false

duration: 3min
completed: 2027-01-01
status: complete
---

# Quick Task 270101-fvw: CI secrets section Summary

**`docs/tooling.md` now says how to create, renew and check `SETTINGS_READ_TOKEN` and `GRADLE_ENCRYPTION_KEY`, and
`settings-drift.yml` sends the reader there instead of to a phase plan.**

## Performance

- **Duration:** about 3 min
- **Started:** 2027-01-01T05:11:20Z
- **Completed:** 2027-01-01T05:13:31Z
- **Tasks:** 1
- **Files modified:** 3

## Accomplishments

- The section "CI secrets" is the last section of `docs/tooling.md`.
- The header comment and the skipped-run notice of `settings-drift.yml` name the section.
- The todo is closed with the closing note of the plan.

## Task Commits

1. **Task 1: Write the section on the CI secrets and point the drift workflow to it** - `0c437a98` (docs)

## Decisions Made

None - followed plan as specified.

## Deviations from Plan

None in the files: the texts of the plan were applied word for word.

Not run, by the rules of the batch (the machine is shared, and the orchestrator runs these once on the merged branch):

- `mise x -- ./gradlew spotlessCheck checkToolingInventory --console=plain`
- the whole `env -u GH_TOKEN mise x -- scripts/lint.sh`, that is, its step `shell-tests-and-isolation`

The pre-commit hook of the repository ran as usual on the commit. Its `format` job runs the Spotless IDE hook through
Gradle on the staged files and reported `IS CLEAN`. That is narrower evidence than `spotlessCheck` and does not replace
it.

## Reading the section as the maintainer

Read as the person whose drift run has just failed: the symptom is in the first sentence, the four steps follow in
order, and step 4 names what each log line means. Nothing was changed. Claims that need a real token or key were not
tried: whether GitHub offers to regenerate a token, and the error for a token with too few permissions. The text is
worded to hold either way. Read on the side: `ci.yml` has the `workflow_dispatch` trigger that
`gh workflow run ci.yml` needs, and the script prints the `no drift` and `drift:` lines that the section names.

## The five questions of ADR-0029

**`docs/tooling.md`**

1. One purpose: yes. It tells a person how to set up and run the tooling of the repository, and the new section fits,
   because a credential belongs to running a tool.
2. Rules written only here: yes for the steps of creating, renewing and checking a secret. The section also describes
   what the drift job does without the secret, which the workflow owns and its header comment states in one sentence.
   The plan chose this so that the reader does not have to read YAML.
3. Links point to owners: yes. The two new links go to the token page of GitHub and to the documentation of the Gradle
   action. The section names `settings-drift.yml` and `ci.yml` as commands that it runs to check a value. The workflow
   comment names the section in turn, as the owner of the renewal steps. Neither of the two is a Markdown link, and
   `link-cycles` finds no cycle.
4. Name states the purpose: yes, "CI secrets".
5. Right place: yes. Compared `.github/CONTRIBUTING.md` (read by contributors, who cannot set a secret here), ADR-0040
   (decides which jobs hold a secret and holds no steps) and `docs/tooling.md` (already tells a person how to sign in to
   GitHub, Codex and CodeRabbit). The section stands last, after the two other sections for the maintainer.

**`.github/workflows/settings-drift.yml`**

1. One purpose: yes, the read-only drift check.
2. Rules written only here: yes. The renewal steps are not in the file, only the pointer to their owner.
3. Links point to owners: yes, the section owns the steps. The citation of plan 01-14 is gone from both places.
4. Name states the purpose: yes, unchanged.
5. Right place: yes. The pointer stands where a reader meets the secret: in the header comment for a reader of the file,
   and in the notice for a reader of the log, who sees only that.

No new function or test case.

## Verification

All on commit `0c437a98`.

1. First automated command of Task 1: exit 0, both files patch back with no failed hunk.

   ```bash
   P=$(awk '/^```diff$/{f=1;next} /^```$/{f=0} f' .planning/quick/270101-fvw-docs-tooling-md-has-one-short-section-on-the-secrets-of-ci-t/270101-fvw-PLAN.md) && test -n "$P" && printf '%s\n' "$P" | patch -p1 -R -f -F0 --dry-run
   ```

2. Second automated command: exit 0, no output.

   ```bash
   W=$(grep -rhoE 'secrets\.[A-Za-z_]+' .github | sed 's/^secrets\.//' | sort -u) && test -n "$W" && ! grep -rnE 'secrets(\[|: *inherit)' .github && S=$(sed -n '/^## CI secrets$/,/^## /p' docs/tooling.md | grep -oE '[A-Z]+(_[A-Z]+)+' | sort -u) && diff <(printf '%s\n' "$W") <(printf '%s\n' "$S")
   ```

3. Third automated command: exit 0, the step printed the new notice.

   ```bash
   R=$(ruby -ryaml -e 'puts YAML.load_file(ARGV[0])["jobs"]["drift"]["steps"].last["run"]' .github/workflows/settings-drift.yml) && N=$(printf '%s\n' "$R" | env -i PATH="$PATH" GH_TOKEN= bash -e -o pipefail) && printf '%s\n' "$N" && test "$N" = '::notice::Settings drift check skipped: the SETTINGS_READ_TOKEN secret does not exist. See CI secrets in docs/tooling.md.'
   ```

4. Fourth automated command: exit 0, four lines.

   ```bash
   T=2026-12-20-document-the-ci-secrets-and-how-to-rotate-them.md && test ! -e ".planning/todos/pending/$T" && grep -x 'completed: 2027-01-01' ".planning/todos/completed/$T" && grep -x 'status: completed' ".planning/todos/completed/$T" && grep -x '## Solution' ".planning/todos/completed/$T" && grep -x 'Closed in quick task 270101-fvw on 2027-01-01.' ".planning/todos/completed/$T"
   ```

5. `env -u GH_TOKEN mise x -- zizmor --offline --no-progress --persona=pedantic .github/workflows .github/actions`:
   exit 0, "No findings to report" (18 ignored, 6 suppressed).
6. `env -u GH_TOKEN mise x -- scripts/lint.sh --skip shell-tests-and-isolation`: exit 0, 19 steps, 19 passed, 0 failed.
   Vale printed 5 warnings and 0 errors, all in files that this task does not change.
7. Not run: the Gradle command and the step `shell-tests-and-isolation` named under "Deviations from Plan".

No Qodana run: no Kotlin or Gradle file changed. No `gh secret` command ran, no workflow was started, and no value or
expiry date is written anywhere.

## User Setup Required

None - no external service configuration required.

## Next Phase Readiness

The pull request changes a governed path (`.github/workflows/settings-drift.yml`), so it needs the label
`governance-approved`.

## Self-Check: PASSED

- `docs/tooling.md`, `.github/workflows/settings-drift.yml` and the completed todo exist in commit `0c437a98`.
- Commit `0c437a98` is an ancestor of HEAD. It deletes no file: the todo is a rename.
- The section holds no date, no token and no lifetime in days.
