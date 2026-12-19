---
phase: quick-261219-bpa
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - scripts/qodana.sh
  - scripts/test-qodana.sh
  - docs/adr/0018-qodana-profile-and-axon-framework-plugin.md
  - docs/tooling.md
  - .planning/quick/261219-bpa-make-the-qodana-ci-job-robust-against-a-stalled-image-downlo/261219-bpa-SUMMARY.md
autonomous: true

must_haves:
  truths:
    - "Before the analysis, scripts/qodana.sh pulls exactly the image that qodana.yaml pins, read through the launcher's existing validated `linter` value, unless the engine already holds that reference; each attempt is bounded by QODANA_PULL_TIMEOUT_SECONDS (default 300 s), a failed or timed-out first attempt is followed at once by exactly one more, and the analysis then starts with `--pull never`, so the bounded pull is the only pull (D-01, D-02, D-03)"
    - "When both attempts fail, the launcher exits 1 before any analysis with a message that names the reference, the two attempts and QODANA_PULL_TIMEOUT_SECONDS; a malformed or zero QODANA_PULL_TIMEOUT_SECONDS exits 2 before any work with a message that names the variable and never its value (D-03)"
    - "scripts/test-qodana.sh proves every case of the pull stage offline, with a fake docker first on PATH, the real `timeout` and the launcher started under `env -i`; the stall cases end well before the fake's 30-second sleep, and neither script contains the real digest of qodana.yaml (D-02, D-05)"
    - "ADR-0018 ends with the amendment `### Bounded image pull`: the incident of run 50421535917, the options, the outcome with the default and its measured basis, consequences, confirmation and revisit triggers; the Local run bullet of docs/tooling.md names QODANA_PULL_TIMEOUT_SECONDS and links that section without the value or the reason; qodana.yaml and .github/workflows/ci.yml are unchanged (D-01, D-04, D-06)"
    - "On the real engine, with the local image removed: a run with a 1-second bound ends after two cut attempts with exit 1 and no analysis, and a run with the default pulls the image (its duration recorded against the bound) and the gate exits 0 with zero problems; the full scripts/lint.sh exits 0 on the final commit (D-07)"
  artifacts:
    - path: "scripts/qodana.sh"
      provides: "The bounded, once-retried pull of the validated pinned reference and the analysis with `--pull never`"
      contains: "QODANA_PULL_TIMEOUT_SECONDS"
    - path: "scripts/test-qodana.sh"
      provides: "Offline cases of the pull stage with a fake docker under env -i"
      contains: "both pulls stall"
    - path: "docs/adr/0018-qodana-profile-and-axon-framework-plugin.md"
      provides: "The owner of the bounded pull decision and its reasons"
      contains: "### Bounded image pull"
    - path: "docs/tooling.md"
      provides: "The Local run bullet that names the variable and points to the ADR"
      contains: "adr/0018-qodana-profile-and-axon-framework-plugin.md#bounded-image-pull"
    - path: ".planning/quick/261219-bpa-make-the-qodana-ci-job-robust-against-a-stalled-image-downlo/261219-bpa-SUMMARY.md"
      provides: "Placement, rule owners with the ADR-0029 review, real-engine evidence, notes for the orchestrator, verification"
      contains: "## Real-engine evidence"
  key_links:
    - from: "scripts/qodana.sh"
      to: "qodana.yaml"
      via: "the existing sed read of `linter:` checked against LINTER_PATTERN, the one reader of the pin; the pull, the presence check and `docker run` all use that one value"
    - from: "scripts/test-qodana.sh"
      to: "scripts/qodana.sh"
      via: "env -i runs of the launcher on fixture projects with a fake docker first on PATH and a pre-verified plugin zip in the case's work dir"
    - from: "docs/tooling.md"
      to: "docs/adr/0018-qodana-profile-and-axon-framework-plugin.md"
      via: "the Markdown link to #bounded-image-pull in the Local run bullet of the section Qodana"
    - from: ".github/workflows/ci.yml"
      to: "scripts/qodana.sh"
      via: "the unchanged `Run Qodana` step, which now gets the bounded pull through the launcher with no workflow change"
---

<objective>
Make a stalled download of the Qodana image a retry within minutes, and a lasting registry outage a clear failure,
instead of a pull that nothing bounds short of the 60-minute job timeout (D-03).

Today `docker run` in `scripts/qodana.sh` pulls the missing image implicitly. On 2026-12-19, attempt 1 of the Qodana job
of PR 209 (run 50421535917) spent its whole `Run Qodana` step, 00:55:55 to 01:12:37, mostly in that pull, with two
layers stalled on Docker Hub, until it was cancelled; the rerun pulled the same digest in 18 seconds, and main had
pulled it in 19 seconds 50 minutes earlier (run 50415107867). The launcher gets a separate pull stage before the
analysis: it pulls exactly the validated reference that `qodana.yaml` pins, bounds each attempt, retries once, fails
with a clear message after two attempts, and starts the analysis with `--pull never` (D-01 to D-03). A shell test proves
it offline (D-05), ADR-0018 records the decision and its reasons, and the tooling page cites it (D-06). The whole change
is verified on the real engine and by the full lint (D-07).

Purpose: the required `qodana` gate must fail only for reasons that belong to the change, and a stall must not cost
the author an hour of waiting. Local runs share the launcher, so they get the same bound.

Output: the pull stage in `scripts/qodana.sh` with its cases in `scripts/test-qodana.sh`; the ADR-0018 amendment
`### Bounded image pull`; one sentence with a link in the Local run bullet of `docs/tooling.md`; the SUMMARY.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/STATE.md
@.claude/CLAUDE.md
@scripts/qodana.sh
@scripts/test-qodana.sh
@qodana.yaml
@docs/adr/0018-qodana-profile-and-axon-framework-plugin.md
@docs/adr/0016-ci-dependency-downloads.md
@docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md
@docs/templates/adr.md
@.claude/skills/verify-touched-modules/SKILL.md
@.claude/skills/writing-for-readers/SKILL.md

Batch decisions (from the batch item text; D-NN are this plan's labels):

- D-01: Decide where the pull lives by ADR-0018, ADR-0016 and the comment above the `qodana` job. Decided: in
  `scripts/qodana.sh`, not in a step of `.github/workflows/ci.yml`. Reasons, all read at planning: the comment above
  the job says the image is pinned once in `qodana.yaml` and that `scripts/qodana.sh` runs it exactly as a local run
  does, and the launcher's header says the same from its side, so the launcher owns how the image is obtained and run;
  the `linter:` value comes from pull request content and the launcher already validates it with `LINTER_PATTERN`
  before Docker starts, so a CI step would be a second reader of that value with its own validation; a CI step would
  leave local runs, the GSD post-merge gate included (ADR-0004), with the unbounded pull; ADR-0016 decides the Gradle
  downloads of the five Gradle jobs, and its consequences already say that the `qodana` job is outside them; the
  workflow header's reason why the `qodana` job takes no step retry (a retry would repeat the analysis) stays true,
  because only the pull is retried. Consequence: `.github/workflows/ci.yml` needs no change, and no CI policy goes
  into an inline `run:` body.
- D-02: The image reference is read from `qodana.yaml` only, through the launcher's existing `linter` value; it is
  never repeated. The test uses its own fixture reference of the accepted form, never the real digest, so a Renovate
  bump of the pin never touches it.
- D-03: A separate pull before the analysis, with a bounded time per attempt and one retry, so a stall becomes a retry
  and a lasting outage fails with a clear message; the analysis never starts its own pull.
- D-04: Governed paths are edited with the Edit tool only. Of the files this plan changes, `scripts/qodana.sh` is
  governed (`governance/governed-paths.txt`, entry `scripts/qodana.sh`). `scripts/test-qodana.sh`, `docs/adr/**` and
  `docs/tooling.md` are not (the list's comment keeps shell tests outside `scripts/governance` out). `qodana.yaml` and
  `.github/workflows/ci.yml` are governed and stay unchanged. The pull request needs the `governance-approved` label;
  the orchestrator handles it.
- D-05: The pull logic is tested by a shell test that starts the launcher with `env -i` and an explicit allowlist
  (Build Rules of `.claude/CLAUDE.md`), in `scripts/test-qodana.sh`, the test beside the script.
- D-06: ADR-0018 records the reason in a dated amendment; `docs/tooling.md` cites it and does not restate it.
- D-07: Verification: the shell tests, actionlint, zizmor, shellcheck, a local `scripts/qodana.sh` run that shows the
  gate still passes, and the full `scripts/lint.sh`.

Planner's decisions within the item (recorded so the executor does not re-decide them; each serves D-03):

- Presence first: when `docker image inspect` finds the validated reference on the engine, the launcher pulls
  nothing. A local run with the image keeps working offline and sends no registry request, as the implicit pull of
  `docker run` did. A GitHub runner starts with no images, so CI always pulls.
- The bound: `timeout --foreground <seconds> docker pull <reference>`. GNU `timeout` on the runner and the
  FreeBSD-derived `/usr/bin/timeout` of macOS 27 on the author's machine both take `--foreground` and exit 124 when the
  bound ends the command. `--foreground` signals the command directly and keeps it in the terminal's process group, so
  Ctrl-C still reaches the pull, and the launcher starts no background process that could outlive it.
  `scripts/ci/dump-java-processes.sh` already uses `timeout`, and its test runs in the local lint. A missing `timeout`
  is refused next to the Docker check, in the form of the `curl` and `unzip` refusals.
- The default bound is 300 s per attempt, overridable with `QODANA_PULL_TIMEOUT_SECONDS`, a positive integer validated
  first. Basis measured at planning: the healthy pull took 19 s on main (run 50415107867, 00:04:18 to 00:04:37) and 18
  s in the rerun of run 50421535917; the registry manifests of the pinned digest list 1,006,203,610 bytes of compressed
  layers for linux/amd64 and 1,002,128,112 for linux/arm64 (`docker manifest inspect --verbose` on the
  `repository@digest` form, layer sizes summed with jq); the image is 2,795,465,617 bytes on the local engine. So 300 s
  is about 15 times a healthy runner pull, and the download alone fits it at about 27 Mbit/s (8 x 1,006,203,610 bits
  in 300 s); a slower connection sets the variable, which the failure message names.
- The second attempt starts at once, with no delay, and there is never a third. A success prints one line with the
  elapsed seconds, so a CI log shows the pull time at a glance; a run whose image is present prints nothing about it.
- Exit statuses: 1 when two attempts fail (like every other refusal of the launcher, and the verify-touched-modules
  skill already reads any status other than 0 and 255 as a launcher or Docker failure); 2 for a malformed variable,
  like the usage error.
- Measured at planning on Docker 29.10 (colima, overlay2): `docker pull` and `docker image inspect` accept the
  tag-and-digest form of the pin as it stands in `qodana.yaml`, and `docker run` has `--pull`.

Rule owners this plan touches (ADR-0029: each rule written once, the others point to its owner):

- The bounded pull, its default and its reasons: the new amendment of ADR-0018. The launcher's header states what the
  script does and names the variable with its default (a fact about its own interface, as the header of
  `scripts/ci/retry-on-rate-limit.sh` does for its delay) and cites ADR-0018 for the why. The tooling page names the
  variable for a local reader and links the amendment, with no value and no reason.
- The image pin: `qodana.yaml` ("The only place the image is pinned"); unchanged.
- The accepted form of the `linter:` value: `LINTER_PATTERN` in the launcher; unchanged.
- The IDE parity rule of the image tag: ADR-0018, section The guard and the IDE; untouched.
- The step retry and mirror of the Gradle jobs: ADR-0016; untouched, cited by ID in the amendment as a reason.
- How a shell test starts a repository script: the Build Rules of `.claude/CLAUDE.md`, enforced by the `shell-tests`
  step of `scripts/lint.sh`; followed, not restated.
- The governed list: `governance/governed-paths.txt` with ADR-0041; untouched.
- How to wait for the Qodana gate and read its exit status: the verify-touched-modules skill; followed, not edited.

Other planning notes:

- Sibling 261219-bp9 amends ADR-0029 and the Working Rules and may touch `docs/tooling.md` (section Reviews) and add
  Kotlin architecture tests. No sibling is a prerequisite, so `depends_on` is empty and the coordinator orders a
  shared file. Find every place by content, never by line number. The sibling may run Qodana at the same time, so
  every local Qodana run of this plan uses a work directory of its own under `$HOME` (skill section 3).
- `.planning/STATE.md` is not edited: the orchestrator adds the quick-task row. Prettier is never run with `--write`
  on `.planning/`; `docs/` and the scripts are formatted with `spotlessApply` (shfmt for `*.sh`, Prettier with
  `proseWrap: preserve` for Markdown, so no paragraph reflows).
- Shell rules of `.claude/CLAUDE.md` (Module Design): bash 3.2, shellcheck-clean with no directive that switches a
  check off, every input variable validated first with a message that names the variable and not its value.
- Project skills configured for planners (`spike-findings-axon5-dcb-courses`, `dynamic-consistency-boundaries`,
  `axoniq-app-dev`) do not apply: this item changes a shell launcher, its test, one ADR and one documentation page,
  no Axon or DCB code.
</context>

<checkpoint_detectors>
Planner contributions of plan:pre, run at planning time:

- API coverage (`workflow.api_coverage_gate`): `api-coverage.cjs --json` over the item text returned
  `{"detected": false, "signals": []}` (exit 1, a real negative). The item integrates no external API or SDK; pulling
  a pinned container image is not an API integration. No coverage matrix.
- Assumption delta (`workflow.assumption_delta`): `gsd-tools query assumption-delta scan 261219-bpa --json` returned
  `{"skipped": true, "reason": "phase_unresolved"}`, because a quick item has no ROADMAP phase section; the checkpoint
  does not fire. The change keeps one pinned image and one reader of it, so no singular-to-plural shift either.
- Schema push detection (`workflow.schema_push_detection`): no file of any ORM schema pattern is in scope. No push
  task.
- Security (`security_asvs_level` 1, `security_block_on` high): the threat model below; no threat reaches high after
  its mitigation.
</checkpoint_detectors>

<!-- planner-discipline-allow: 300 -->
<!-- planner-discipline-allow: 600 -->

<tasks>

<task type="tracer" tdd="true">
  <name>Task 1: Pull the pinned image with a bounded time per attempt and one retry before the analysis, proven end to end by the shell test</name>
  <files>scripts/test-qodana.sh, scripts/qodana.sh</files>
  <read_first>scripts/qodana.sh (whole), scripts/test-qodana.sh (whole), qodana.yaml (the `linter:` line and its comment), scripts/ci/retry-on-rate-limit.sh and scripts/ci/test-retry-on-rate-limit.sh (the form of a fake command with scripted runs and of input validation), the Build Rules and the shell bullets of Module Design in .claude/CLAUDE.md, the header paragraph on dependency downloads and the `qodana` job with its comment in .github/workflows/ci.yml, the verify-touched-modules skill</read_first>
  <behavior>
    Every case runs the launcher on a fixture project under `env -i`, offline, with a fake `docker` first on PATH and the real `timeout`. Case names are exact, because the verify gates read them from the test output:
    - "image present": the fake reports the reference as present; no pull; the analysis starts once with `--pull never` and the fixture reference; exit 0.
    - "first pull succeeds": one pull of exactly the fixture reference; a success line with elapsed seconds; analysis with `--pull never`; exit 0.
    - "first pull stalls": with QODANA_PULL_TIMEOUT_SECONDS=1, attempt 1 sleeps 30 s, attempt 2 succeeds; the output announces the bound and the second attempt; two pulls; analysis; exit 0; the case ends in well under 30 s.
    - "first pull fails": attempt 1 exits 1, attempt 2 succeeds; two pulls; analysis; exit 0.
    - "both pulls fail": both attempts exit 1; exactly two pulls; no analysis; exit 1; the message names the fixture reference and QODANA_PULL_TIMEOUT_SECONDS.
    - "both pulls stall": with QODANA_PULL_TIMEOUT_SECONDS=1, both attempts sleep 30 s; exactly two pulls; no analysis; exit 1; the case ends in well under 30 s.
    - "malformed pull timeout": QODANA_PULL_TIMEOUT_SECONDS=abc; exit 2; the message names the variable and not `abc`; the fake docker was never called.
    - "zero pull timeout": QODANA_PULL_TIMEOUT_SECONDS=0; exit 2; the message names the variable; the fake docker was never called.
    - The 30 existing cases of the schema stage keep passing unchanged.
  </behavior>
  <action>
Prove the whole path in one slice: the pin read once from `qodana.yaml`, the bounded and once-retried pull, and the
analysis that never pulls on its own, tested through the real launcher (D-02, D-03, D-05).

1. RED, in `scripts/test-qodana.sh` (not governed):
   a. Header: say that the cases cover two stages, the schema stage as today and the image stage with a fake `docker`,
      and that still no case starts a container or touches the network.
   b. A fixture builder for the image stage that starts from the existing `fresh` and then: replaces the `linter:`
      line with a fixture reference of the accepted form (repository `jetbrains/qodana-jvm-community`, year.minor
      `2000.1`, a made-up 64-character hexadecimal digest), never the real pin (D-02); writes
      `.qodana/axon-plugin.properties` with the one allowed id `io.axoniq.ide.intellij`, a made-up dotted version and
      the SHA-256 of a tiny zip that the builder makes with `zip` from a temporary directory holding `IdeaPlugin/lib/`,
      and places that zip as `plugins/<id>-<version>.zip` in the case's work directory, so the launcher finds a
      verified zip and never calls `curl`; and writes a fake `docker` into a bin directory of the case. The fixture has
      no `.qodana/entry-points.xml`, so the launcher runs no `git`.
   c. The fake `docker`, generated per case with the case directory written into it (no extra variable passes through
      the launcher's environment): `image inspect` exits 0 when the case marks the image present and 1 otherwise;
      `pull` counts its runs, records its arguments, and per run either exits 0, exits 1, or replaces itself with
      `sleep 30` through `exec`, so the bound's signal reaches the sleeping process and nothing holds the test's output
      pipe afterwards; `run` records its arguments one per line and exits 0; any other call records itself and exits 1.
   d. A runner for these cases that starts the launcher with `env -i` and exactly: `PATH` with the case's bin directory
      first, `HOME` and `TMPDIR` inside the test's temporary directory, the case's `QODANA_WORK_DIR`, and
      `QODANA_PULL_TIMEOUT_SECONDS` only in the cases that set it. It records output, exit status and elapsed seconds
      (`SECONDS`).
   e. The cases of the behavior block, with exactly those names in their pass and fail lines, asserting through the
      fake's records (number of pulls, the pulled argument equal to the fixture reference, whether and with which
      arguments `run` happened, `--pull` followed by `never`) and through the output and the exit status.
   Run `bash scripts/test-qodana.sh`: the new cases fail, because the launcher has no pull stage yet. Commit the test
   alone with a subject starting `test(261219-bpa):`.
2. GREEN, in `scripts/qodana.sh` with the Edit tool only (governed, D-04):
   a. Directly after the usage check, validate `QODANA_PULL_TIMEOUT_SECONDS`: default 300; accept only a positive
      integer without a leading zero; otherwise exit 2 with a message that names the variable and never its value.
   b. Next to the Docker check, refuse when `timeout` is not on PATH, in the form of the `curl` and `unzip` refusal.
   c. A function with one job, making the engine hold the validated reference, called after the plugin stage and
      before the analysis-cache step. It takes the existing `linter` value, already checked against `LINTER_PATTERN`;
      the existing `sed` line stays the one reader of `qodana.yaml` (D-02). When `docker image inspect` finds the
      reference (output discarded), it returns. Otherwise it announces on standard error that it pulls the reference
      with at most N seconds per attempt, runs `timeout --foreground` with the bound around `docker pull` of the
      reference, and on success prints one line with the elapsed seconds. On a failure it says whether the bound ended
      the attempt (status 124) or `docker pull` failed with its status, announces one more attempt and runs it at once
      the same way. When the second attempt fails too, it exits 1 with a message that names the reference, says that two
      attempts failed and the registry may be unavailable, and tells to rerun later or to raise
      `QODANA_PULL_TIMEOUT_SECONDS` on a slow connection. Never a third attempt, no delay, no background process.
      Messages print only fixed text, numbers and the validated reference, which matches a strict pattern, so the log
      cannot carry a workflow command.
   d. `exec docker run` gains `--pull never` (D-03); its other flags and arguments stay as they are.
   e. Header: one short paragraph saying that before the analysis the launcher pulls the pinned image unless the
      engine holds it, bounds each attempt by `QODANA_PULL_TIMEOUT_SECONDS` (default 300), tries once more after a
      failed or timed-out attempt, and runs the analysis with `--pull never`, that it needs `timeout`, and that ADR-0018,
      section Bounded image pull, gives the reasons; extend the exit-status sentence with 1 (a refusal, or no image
      after two attempts) and 2 (a usage error or a malformed variable). State no reason in the header.
   f. Change nothing else: the schema stage, the entry points, the linter check, the plugin stage, the cache rule and
      every comment outside the header paragraph and the exit-status sentence stay byte for byte.
   Write for bash 3.2, and fix every shellcheck finding in the code, never with a directive.
3. Run `mise x -- ./gradlew spotlessApply --console=plain`, then the verify lines, each on its own. Commit the launcher
   with a subject starting `feat(261219-bpa):`. A later fix is a new commit; amend nothing.
  </action>
  <verify>
    <automated>F=$(git log --format=%H --reverse --grep=261219-bpa) || F='READ OF THE LOG FAILED'; F=$(printf '%s\n' "$F" | head -n 1); BASE_REV=$(git rev-parse --verify -q "${F}^" 2>/dev/null) || BASE_REV=HEAD; D=$(mktemp -d); bash scripts/test-qodana.sh >"$D/t.log" 2>&1; echo "exit $?"; echo "$D/t.log"; tail -n 1 "$D/t.log" # [EXPECT exit 0]
sed -nE 's/^summary: ([0-9]+) passed, ([0-9]+) failed$/\1/p' "$D/t.log" # [HEAD=30 EXPECT>30]
sed -nE 's/^summary: ([0-9]+) passed, ([0-9]+) failed$/\2/p' "$D/t.log" # [HEAD=0 EXPECT==0 GUARD MUTATION: a failing case of either stage]
for c in 'image present' 'first pull succeeds' 'first pull stalls' 'first pull fails' 'both pulls fail' 'both pulls stall' 'malformed pull timeout' 'zero pull timeout'; do if grep -q -F "ok   - $c" "$D/t.log" && ! grep -q -F "FAIL - $c" "$D/t.log"; then :; else echo "missing: $c"; fi; done | wc -l | tr -d ' ' # [HEAD=8 EXPECT==0]
P=$(sed -nE 's/^linter:.*@sha256:([0-9a-f]{64}).*/\1/p' qodana.yaml); [ -n "$P" ] || echo 'READ OF THE PIN FAILED'; cat scripts/qodana.sh scripts/test-qodana.sh | grep -c -F "$P" # [HEAD=0 EXPECT==0 GUARD MUTATION: repeat the pinned digest in the launcher or the test]
cat scripts/qodana.sh scripts/test-qodana.sh | grep -c 'shellcheck disable' # [HEAD=0 EXPECT==0 GUARD MUTATION: silence a shellcheck finding with a directive]
mise x -- shellcheck scripts/qodana.sh scripts/test-qodana.sh; echo "exit $?" # [EXPECT exit 0]
bash scripts/qodana.sh a b >/dev/null 2>&1; echo $? # [HEAD=2 EXPECT==2 GUARD MUTATION: break the usage check]
git diff --quiet "$BASE_REV" -- qodana.yaml .github/workflows/ci.yml; echo $? # [HEAD=0 EXPECT==0 GUARD MUTATION: edit the governed pin or workflow]
G=$(git log --format= --name-only --grep=261219-bpa "$BASE_REV"..HEAD) || G='READ OF THE LOG FAILED'; printf '%s\n' "$G" | sed '/^$/d' | sort -u | grep -c -v -x -E 'scripts/(test-)?qodana\.sh|\.planning/quick/261219-bpa-[^/]+/261219-bpa-(PLAN|SUMMARY)\.md' # [HEAD=0 EXPECT==0 GUARD MUTATION: commit another file in Task 1]
mise x -- ./gradlew spotlessCheck --console=plain # [EXPECT BUILD SUCCESSFUL]</automated>
  </verify>
  <done>
`scripts/test-qodana.sh` has the eight named cases of the image stage beside the 30 unchanged schema-stage cases, and
all pass on the committed launcher: a present image is not pulled, a stalled or failed first attempt is followed by
exactly one more within the bound, two failures end with exit 1 and the named message before any analysis, a bad
variable ends with exit 2 before any work, and every analysis starts with `--pull never` and the reference from
`qodana.yaml`. The real digest is in neither script, shellcheck and spotlessCheck pass, `qodana.yaml` and `ci.yml` are
unchanged, and the task's commits hold only the two scripts.
  </done>
</task>

<task type="auto">
  <name>Task 2: Record the bounded pull in ADR-0018 and point the Local run bullet of the tooling page to it</name>
  <files>docs/adr/0018-qodana-profile-and-axon-framework-plugin.md, docs/tooling.md</files>
  <read_first>docs/adr/0018-qodana-profile-and-axon-framework-plugin.md (whole, especially the amendments Gradle version freshness and Pinned Claude Code settings schema, whose form the new one follows), docs/adr/0016-ci-dependency-downloads.md (Decision Outcome and Consequences), docs/templates/adr.md (the comment on `date`), docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md (Scope and owner, the four rules), the section Qodana of docs/tooling.md (the bullet Local run), the launcher header and the pull function as committed by Task 1, the writing-for-readers skill</read_first>
  <action>
Give the decision its owner and let the tooling page point to it (D-06).

1. Invoke the `writing-for-readers` skill and follow it for every sentence of this task. Readers: for the amendment, a
   contributor who changes the launcher, the image pin or the `qodana` job and must keep the pull bounded and single;
   for the tooling sentence, a developer whose first local run, or first run after an image bump, meets a slow pull.
2. Confirm the facts the text states before writing them. With `gh` (read-only): the step `Run Qodana` of attempt 1 of
   run 50421535917 ran from 00:55:55 to 01:12:37 and was cancelled, attempt 2 passed, and the pulls of run 50415107867
   on main and of attempt 2 took 19 s and 18 s (the timestamps of `Pulling from` and `Status: Downloaded newer image`
   in the Qodana job logs). Re-measure the compressed layer sizes with `docker manifest inspect --verbose` on the
   `repository@digest` form of the pin. State a fact only as measured; where a value differs from the planning context,
   write the measured one and note the difference in the SUMMARY. The two stalled layers come from the attempt-1 log
   that the author read; GitHub keeps no log of the cancelled attempt that `gh` returns, so say that the step was
   cancelled after about 17 minutes in the pull and cite the run, without layer ids.
3. ADR-0018:
   a. Front matter: `date:` the execution day (`date +%F`), because an amendment and a new date go together (the ADR
      template). Keep `status` and `decision-makers`.
   b. Append at the end of the file a section `### Bounded image pull`, in the form of the two amendments before it,
      wrapped by hand at 120 columns, starting "Amendment of (execution day), at the author's request (quick task
      261219-bpa):" and one sentence of the outcome. Then, in this order:
      - The problem: `docker run` pulled the missing image implicitly, nothing bounded that pull short of the job's
        60-minute timeout, and the incident with the confirmed facts of step 2; a lasting stall would have ended as a
        timeout with no message.
      - Options considered, each with its reason: a step of the `qodana` job that pulls first, in a tested script
        (rejected: a second reader of a value that comes from pull request content and that the launcher validates,
        and local runs, the GSD gate included, would keep the unbounded pull); rerunning the whole step on failure
        (rejected: a stall is no failure exit, and a rerun repeats the analysis, the reason the `qodana` job already
        takes no step retry); a shorter job timeout (rejected: it turns a stall into a failure and never into a retry);
        relying on Docker's own download retries (rejected: they did not end the stall of the incident); chosen: the
        launcher pulls. Say in one sentence that the pull belongs to the launcher that local runs share, so this ADR
        owns it, while ADR-0016 decides the Gradle downloads of the CI jobs (plain-text ID, no link).
      - The outcome: the presence check and why (offline local runs, no registry request); `timeout --foreground`
        with the reasons of the planning context (both platforms, status 124, Ctrl-C, no background process) and the
        refusal when it is missing; the default of 300 s with its measured basis (the healthy pull times and the
        compressed size, so the download alone fits at about 27 Mbit/s, about 15 times a healthy runner pull); the
        variable for a slower connection; the immediate second attempt and never a third; exit 1 with the message after
        two failures and exit 2 for a malformed variable; `--pull never` on the analysis, so the bounded pull is the
        only pull; the success line with the elapsed seconds; `qodana.yaml` and the workflow unchanged.
      - Consequences: good (a stall costs one bound before the retry, a lasting outage ends after two bounds with a
        message instead of the job timeout, local runs get the same bound, a local run with the image works offline,
        every CI log shows the pull time); bad (a first local pull on a connection slower than about 27 Mbit/s needs
        the variable, `timeout` is a new host prerequisite of the local run, a CI run still pulls the image every time
        because a runner starts without images, and an outage now costs up to two bounds before the failure).
      - Confirmation: the eight cases of `scripts/test-qodana.sh` in words, and the real-engine runs of Task 3 with
        their results, which Task 3 adds to this section once measured.
      - Revisit: when Docker gains its own pull timeout; when the healthy pull time on a runner or the compressed
        size of the image changes by an order of magnitude; when the image moves to another registry or a mirror
        serves it; when the year.minor of the image changes and the image grows.
      Add no Markdown link; write ADR and run IDs as plain text. Change no existing line of the ADR except `date:`.
4. `docs/tooling.md`, section Qodana, bullet Local run: append one sentence at its end that says the launcher pulls
   the image itself before the analysis, with a bounded time per attempt and one retry, links
   `adr/0018-qodana-profile-and-axon-framework-plugin.md#bounded-image-pull`, and says to set
   `QODANA_PULL_TIMEOUT_SECONDS` to the seconds one attempt may take when a first pull on a slow connection needs
   longer. No default value, no reason, no mechanism. Change no other line of the page; the last line of the bullet
   may change and up to three lines may be added. Do not reflow the paragraph.
5. Run `mise x -- ./gradlew spotlessApply --console=plain`, then the verify lines, each on its own. Fix every Vale or
   typos finding in the text (no future tense, no first person, "for example" instead of the Latin abbreviation),
   never with a rule change. Commit both files in one commit with a subject starting `docs(261219-bpa):`.
  </action>
  <verify>
    <automated>A=docs/adr/0018-qodana-profile-and-axon-framework-plugin.md; T=docs/tooling.md; F=$(git log --format=%H --reverse --grep=261219-bpa) || F='READ OF THE LOG FAILED'; F=$(printf '%s\n' "$F" | head -n 1); BASE_REV=$(git rev-parse --verify -q "${F}^" 2>/dev/null) || BASE_REV=HEAD
grep -c '^### Bounded image pull$' "$A" # [HEAD=0 EXPECT==1]
awk '/^### Bounded image pull$/{f=1} f' "$A" | tr '\n' ' ' | grep -o -E -e '50421535917|50415107867|261219-bpa|QODANA_PULL_TIMEOUT_SECONDS|--pull never|timeout --foreground|ADR-0016|Revisit|Confirmation' | sort -u | wc -l | tr -d ' ' # [HEAD=0 EXPECT==9]
awk '/^### Bounded image pull$/{f=1; next} f && /^#{1,3} /' "$A" | wc -l | tr -d ' ' # [HEAD=0 EXPECT==0 GUARD MUTATION: place the amendment before another section]
grep -c "^date: \"$(date +%F)\"$" "$A" # [HEAD=0 EXPECT==1]
X=$(git show "$BASE_REV:$A") || X=''; { [ -n "$X" ] || echo 'READ OF THE BASE FAILED'; printf '%s\n' "$X" | grep -v '^date: ' | sed '/^$/d' | while IFS= read -r l; do grep -q -x -F -- "$l" "$A" || echo lost; done; } | wc -l | tr -d ' ' # [HEAD=0 EXPECT==0 GUARD MUTATION: reword an existing line of ADR-0018]
grep -c -F '](' "$A" # [HEAD=2 EXPECT==2 GUARD MUTATION: add a Markdown link to the ADR]
awk '/^## Qodana$/{f=1; next} /^## /{f=0} f' "$T" | grep -c -F 'QODANA_PULL_TIMEOUT_SECONDS' # [HEAD=0 EXPECT==1]
awk '/^## Qodana$/{f=1; next} /^## /{f=0} f' "$T" | grep -c -F 'adr/0018-qodana-profile-and-axon-framework-plugin.md#bounded-image-pull' # [HEAD=0 EXPECT==1]
awk '/^## Qodana$/{f=1; next} /^## /{f=0} f' "$T" | grep -c -w -E '300|600|124' # [HEAD=0 EXPECT==0 GUARD MUTATION: restate the default or a mechanism on the tooling page]
N=$(git diff --numstat "$BASE_REV" -- "$T") || N='0 0 READ OF THE DIFF FAILED'; printf '%s\n' "$N" | awk 'NF {ok = ($2 <= 1 && $1 >= 1 && $1 <= 4)} END {print ok + 0}' # [HEAD=0 EXPECT==1 GUARD MUTATION: reflow or reword another line of the tooling page]
R=build/reports/governance/adrs.txt; rm -f "$R"; mise x -- ./gradlew checkAdrs --console=plain; if [ -f "$R" ]; then grep -c . "$R"; else echo 'REPORT MISSING'; fi # [HEAD=0 EXPECT==0 GUARD MUTATION: break the front matter of ADR-0018]
mise x -- ./gradlew spotlessCheck checkToolingInventory --console=plain # [EXPECT BUILD SUCCESSFUL]
mise x -- scripts/lint.sh editorconfig typos vale latin-script link-cycles # [EXPECT exit 0]</automated>
  </verify>
  <done>
ADR-0018 ends with the amendment `### Bounded image pull`, which states the confirmed incident, the four rejected
options and the chosen one, the outcome with the measured basis of the 300-second default, consequences, confirmation
and revisit triggers, carries the execution day, lost no existing line and gained no link. The Local run bullet of the
tooling page names `QODANA_PULL_TIMEOUT_SECONDS` and links the amendment, with no value or mechanism, and no other line
of the page changed. checkAdrs reports nothing, and spotlessCheck, checkToolingInventory and the prose lint steps pass.
  </done>
</task>

<task type="auto">
  <name>Task 3: Prove the pull on the real engine, run the Qodana gate and the full lint, and write the SUMMARY</name>
  <files>docs/adr/0018-qodana-profile-and-axon-framework-plugin.md, .planning/quick/261219-bpa-make-the-qodana-ci-job-robust-against-a-stalled-image-downlo/261219-bpa-SUMMARY.md</files>
  <read_first>the verify-touched-modules skill (sections 3, 4, 6 and 7), scripts/qodana.sh and the amendment of ADR-0018 as committed, docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md (section Confirmation, the three questions), .planning/quick/261218-ts7-give-the-zizmor-token-rule-one-owner-in-adr-0036-and-reduce/261218-ts7-SUMMARY.md (the form of the review and the notes)</read_first>
  <action>
Prove on the real engine what the fake cannot: that the real Docker CLI ends when the bound signals it, that a pull by
the pinned reference works, that `--pull never` finds the pulled image, and that the default fits the author's
connection; then close the item (D-07).

1. Work directory: `QODANA_WORK_DIR` set to a directory of your own under `$HOME`, for example
   `$HOME/.cache/axon5-dcb-courses/qodana-261219-bpa`, because the sibling of this batch may run Qodana at the same
   time (skill section 3). Read the reference from `qodana.yaml` with the launcher's own `sed` expression.
2. Remove the local copy of the pinned image: take its id from `docker image inspect` on the reference and run
   `docker image rm` on that id, without force. When the removal fails because a container uses the image, skip steps
   3 and the timing part of step 4, record why, and run step 4 on the present image, which still proves the skipped
   pull and `--pull never`.
3. Bounded failure on the real engine: run `scripts/qodana.sh` with no argument and `QODANA_PULL_TIMEOUT_SECONDS=1`,
   with its output in a log under a fresh `mktemp -d` directory. Expect exit 1, two announced attempts that the bound
   ended (status 124), the final message, and no analysis. Then check with `docker image inspect` whether the image is
   absent, and record it.
4. The gate with the default: run `scripts/qodana.sh` with no argument and no pull variable, as skill section 4 says
   for a run that can outlast the shell tool's timeout (a log that ends with the exit status, waited on without a
   self-matching loop, with an upper bound; a fresh work directory also downloads the Gradle home in the container).
   Expect the pull announcement, one success line with the elapsed seconds, the analysis, "0 problem detected" and
   exit 0. When the pull needs a second attempt or fails at the default, do not raise the default: restore the image
   with a run that sets the variable higher, and report the measured pull time in the SUMMARY as a finding for the
   author, because the default would not fit their connection. Any exit other than 0 and 255 is a launcher or Docker
   failure: report the plan as blocked with the log (skill section 3). Exit 255 means findings, which a change of
   shell and Markdown files cannot cause: report it as a finding outside the item.
5. Add the measured results to the Confirmation paragraph of `### Bounded image pull` in ADR-0018 (the pull time of
   step 4 against the bound, the two cut attempts and the exit status of step 3, the image state after it, or the
   reason a step was skipped), and only there. Run `mise x -- ./gradlew checkAdrs spotlessCheck --console=plain` and
   commit with a subject starting `docs(261219-bpa):`.
6. Run the full lint after that commit, because its `eol` step skips while tracked files differ from `HEAD`:
   `mise x -- scripts/lint.sh` in the foreground with a tool timeout of 20 minutes and its output in a log under a
   fresh `mktemp -d` directory; print only the log path and its last lines, and read the whole log only after a
   failure. It runs actionlint, zizmor, shellcheck and every shell test with the `env -i` check (D-05, D-07). Paste no
   zizmor output into the SUMMARY (it carries emoji) and never a token.
7. SUMMARY at the output path, in the summary template's form, with these sections in this order:
   - `## Placement`: why the launcher and not a workflow step (D-01), in a few sentences.
   - `## Rule owners and ADR-0029 review`: the rule owners of the planning context, confirmed on the result, and the
     three yes-or-no questions of ADR-0029's Confirmation for ADR-0018 with its new section, for `scripts/qodana.sh`
     (one responsibility per function, the pin read once, no dependency that points back), for
     `scripts/test-qodana.sh` and for the section Qodana of the tooling page, each starting with the artifact's purpose
     in one sentence. A "no" is a finding with a one-line proposal. No verdict on whether a text is clear: the author
     alone confirms that.
   - `## Real-engine evidence`: steps 2 to 4 with their commands, exit statuses, the pull time and the image state.
   - `## Notes for the orchestrator`: the quick-task row to add to `.planning/STATE.md`; that `scripts/qodana.sh` is
     governed, so the pull request needs the `governance-approved` label; that the `qodana` job of the batch pull
     request is the first CI proof of the pull path on a runner, whose log should show the announcement, the success
     line with the elapsed seconds and the analysis; that a GitHub runner starts without images, so CI pulls the image
     on every run, which this item does not change; whether the sibling 261219-bp9 changed a file this item reads;
     any measured value that differs from the planning context; any finding outside the item.
   - `## Verification`: every command of Tasks 1 to 3 with its result, in the form of section 7 of the
     verify-touched-modules skill.
   Whether the SUMMARY is committed by this executor or by the orchestrator follows the dispatch constraints.
  </action>
  <verify>
    <automated>A=docs/adr/0018-qodana-profile-and-axon-framework-plugin.md; S=.planning/quick/261219-bpa-make-the-qodana-ci-job-robust-against-a-stalled-image-downlo/261219-bpa-SUMMARY.md; L=$(sed -nE 's/^linter:[[:space:]]+([^[:space:]]+).*/\1/p' qodana.yaml); [ -n "$L" ] || echo 'READ OF THE PIN FAILED'
docker image inspect "$L" >/dev/null 2>&1; echo $? # [EXPECT==0: the default run restored the image]
awk '/^### Bounded image pull$/{f=1} f' "$A" | awk '/Confirmation/{f=1} f' | grep -c -E '[0-9]+ s|skipped' # [HEAD=0 EXPECT>=1]
for h in '## Placement' '## Rule owners and ADR-0029 review' '## Real-engine evidence' '## Notes for the orchestrator' '## Verification'; do grep -q -x -F -- "$h" "$S" 2>/dev/null || echo "missing: $h"; done | wc -l | tr -d ' ' # [HEAD=5 EXPECT==0]
for k in governance-approved 50421535917 QODANA_PULL_TIMEOUT_SECONDS 'exit 0' 261219-bp9; do grep -q -F -- "$k" "$S" 2>/dev/null || echo "missing: $k"; done | wc -l | tr -d ' ' # [HEAD=5 EXPECT==0]
R=build/reports/governance/adrs.txt; rm -f "$R"; mise x -- ./gradlew checkAdrs --console=plain; if [ -f "$R" ]; then grep -c . "$R"; else echo 'REPORT MISSING'; fi # [HEAD=0 EXPECT==0 GUARD MUTATION: break the amendment while adding the measured results]
D=$(mktemp -d); mise x -- scripts/lint.sh >"$D/lint.log" 2>&1; echo "exit $?"; echo "$D/lint.log"; tail -n 3 "$D/lint.log" # [EXPECT exit 0 on the final commit; a local fallback is reported in the SUMMARY with its notice]</automated>
  </verify>
  <done>
On the real engine the bounded failure ended after two cut attempts with exit 1 and no analysis, and the run with the
default pulled the image, recorded its pull time against the bound and passed the gate with zero problems (or the
SUMMARY says which step was skipped and why). The Confirmation of the amendment holds those results, checkAdrs reports
nothing, the full `scripts/lint.sh` exited 0 on the final commit, and the SUMMARY has its five sections with the
placement, the owners and the review, the real-engine evidence, the notes and the verification.
  </done>
</task>

</tasks>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| pull request content to the launcher | `qodana.yaml` comes from the pull request; its `linter:` value now drives a pull as well as the run |
| runner to Docker Hub | The image download crosses the network to a registry that can stall or fail |
| launcher output to the CI log | Messages that print the reference land in a GitHub Actions log, which reads workflow commands |
| environment to the launcher | `QODANA_PULL_TIMEOUT_SECONDS` comes from the caller's environment |
| executor to the local engine | Task 3 removes and re-pulls the author's local copy of the image |
| repository to the public | The launcher, its test, ADR-0018 and the tooling page become public on merge |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-261219-bpa-01 | Tampering | pulled image reference | high | mitigate | The pull, the presence check and the run use only the `linter` value after the existing `LINTER_PATTERN` check (fixed repository, year.minor tag, 64-hex digest), so no other image can be pulled; the test asserts that the pulled argument equals the fixture reference, and the existing intact case still refuses a malformed linter before Docker |
| T-261219-bpa-02 | Denial of service | stalled or failing pull | medium | mitigate | Every attempt is bounded by `timeout --foreground`, at most two attempts run, and two failures end with exit 1 and a message; the stall cases prove the bound with the real `timeout` on macOS and in the CI Lint job; Task 3 proves it with the real Docker CLI |
| T-261219-bpa-03 | Denial of service | an unbounded pull by the analysis | medium | mitigate | `docker run --pull never`, asserted by every case that reaches the analysis and exercised by the real gate run of Task 3 |
| T-261219-bpa-04 | Tampering | workflow commands in the log | low | mitigate | Messages print only fixed text, numbers and the validated reference, which cannot contain a workflow command; Docker's own output is unchanged |
| T-261219-bpa-05 | Tampering | malformed pull variable | low | mitigate | Validated first as a positive integer; exit 2 with a message that names the variable and never its value; two cases prove it |
| T-261219-bpa-06 | Elevation of privilege | governed launcher | medium | mitigate | `scripts/qodana.sh` is edited with the Edit tool only and the pull request needs the `governance-approved` label; the scope gate allows only the planned files; `qodana.yaml` and `ci.yml` have a no-diff gate |
| T-261219-bpa-07 | Denial of service | the author's local image | low | accept | Task 3 removes the image without force (a container in use blocks it) and its default run pulls it back; the image is a public, re-downloadable cache |
| T-261219-bpa-08 | Repudiation | provenance of the change | low | mitigate | ADR-0018's dated amendment names 261219-bpa and the incident run; the SUMMARY records the real-engine evidence |
| T-261219-bpa-SC | Tampering | npm/pip/cargo installs | low | accept | No package-manager install is planned; every tool runs from the existing `mise.lock` pins or the host |
</threat_model>

<verification>
- Launcher: `scripts/qodana.sh` pulls the validated pinned reference only when the engine lacks it, bounds each
  attempt, tries once more, fails with exit 1 and a named message after two attempts, validates the variable first
  (exit 2), and runs the analysis with `--pull never`; nothing else in the launcher changed.
- Test: `bash scripts/test-qodana.sh` passes with the eight named image-stage cases and the 30 schema-stage cases;
  neither script holds the real digest; shellcheck and spotlessCheck pass.
- Records: ADR-0018 ends with `### Bounded image pull` carrying the confirmed incident, options, outcome, consequences,
  confirmation with real-engine results and revisit triggers; the tooling page's Local run bullet names the variable
  and links it with no value; checkAdrs reports nothing.
- Unchanged: `qodana.yaml`, `.github/workflows/ci.yml`, every other ADR.
- Real engine: the bounded failure and the default run behave as expected, and the gate exits 0 with zero problems.
- `mise x -- scripts/lint.sh` exits 0 on the final commit (actionlint, zizmor, shellcheck, every shell test with the
  `env -i` check, the prose steps and link-cycles).
</verification>

<success_criteria>
- A stalled image download in the `qodana` job becomes a retry after one bound instead of an unbounded wait, and a
  lasting registry outage fails after two bounds with a message that says what happened and what to do.
- Local runs share the same bound, keep working offline when the image is present, and can raise the bound on a slow
  connection.
- The image reference is read once, from `qodana.yaml`; no workflow or pin changed.
- ADR-0018 owns the decision and its reasons; the tooling page and the launcher header point to it without restating
  them.
- Every verification of D-07 passed, on the real engine included.
</success_criteria>

<output>
Create `.planning/quick/261219-bpa-make-the-qodana-ci-job-robust-against-a-stalled-image-downlo/261219-bpa-SUMMARY.md` when done
</output>
