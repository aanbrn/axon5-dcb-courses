---
phase: quick-261231-rat
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - scripts/doctor.sh
  - scripts/test-doctor.sh
  - docs/upstream/0011-colima-aaaa-dns.md
  - docs/upstream/0012-docker-containerd-platform-export.md
  - docs/adr/0008-container-images-with-buildpacks.md
  - docs/adr/0034-doctor-diagnoses-the-environment.md
  - docs/tooling.md
  - .claude/skills/spike-findings-axon5-dcb-courses/references/container-images.md
  - .planning/spikes/CONVENTIONS.md
  - .planning/spikes/MANIFEST.md
  - .github/workflows/ci.yml
autonomous: true
requirements: [TOOL-03, UPS-01, UPS-02]

estimate:
  tokens: 20000
  raw_tokens: 40000
  tasks: 2
  confidence: high

must_haves:
  truths:
    - "On colima, `scripts/doctor.sh` prints no `colima` check and no advice about DNS servers, whatever the colima configuration says"
    - "`scripts/doctor.sh` still says that it reached colima, through the context and through a `DOCKER_HOST` on any socket of colima, and still prints `colima start` for a stopped one"
    - "The tooling page, the ADRs, the skill, the spike conventions and the requirements of the spike manifest ask nobody to set or replace DNS servers"
    - "The spike conventions name the command `./gradlew doctor` for Testcontainers on colima, and no `tc.host` setting"
    - "The spike conventions and the spike manifest accept the containerd image store from Docker Engine 29.9.0 on, as UP-0012 and ADR-0008 do"
    - "UP-0011 is closed as `workaround-removed` and says that the slow lookups were a temporary local DNS problem and no defect of colima"
    - "`checkUpstreamRecords` passes: no marker UP-0011 is left in the sources"
  artifacts:
    - path: "docs/upstream/0011-colima-aaaa-dns.md"
      provides: "The closed record with the cause, the reason against the advice and the approved decision"
      contains: "no defect of colima"
    - path: "scripts/doctor.sh"
      provides: "The diagnosis without the check of colima's DNS servers"
      contains: "The path of the socket still names colima"
    - path: "scripts/test-doctor.sh"
      provides: "The tests of the behaviour that stays"
      contains: "work/docker.sock"
  key_links:
    - from: "docs/adr/0008-container-images-with-buildpacks.md"
      to: "docs/upstream/0011-colima-aaaa-dns.md"
      via: "the section Local prerequisites cites the record for the reason"
      pattern: "UP-0011"
    - from: "docs/adr/0034-doctor-diagnoses-the-environment.md"
      to: "docs/upstream/0011-colima-aaaa-dns.md"
      via: "the update note cites the record for the removed check"
      pattern: "UP-0011"
---

<objective>
`scripts/doctor.sh` warns when the configuration of colima lists no DNS servers, and prints a command that sets some. The
reason was a stall of name lookups that spike 005 saw once. It never came back, and on 2026-12-31 the author confirmed
that it was a temporary local problem of the DNS configured on that machine. Other servers only hid it, and the advice
can break a machine that depends on its own servers, for example behind a company network or a VPN.

After this task the check and the advice are gone from every live text, and UP-0011 is closed as no defect of colima.

Purpose: doctor gives no advice that can break the network of a developer.
Output: a shorter doctor script with its tests, the closed record, and the texts that named the check.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.claude/skills/verify-before-commit/SKILL.md
@scripts/doctor.sh
@scripts/test-doctor.sh
@docs/upstream/0011-colima-aaaa-dns.md
</context>

<planning_decisions>

**The order.** 261231-iik is verified on 6815ecb2. One of its truths is that doctor still checks the DNS configuration of
colima, which this task removes on purpose. The report is committed as c9cf3943, after main with pull request #404 was
merged into the lane. The patches apply to that commit, and "Proven in planning" below says which check ran where.

**The decision.** On 2026-12-31 the agent proposed to remove the check and the advice and to close the record, and the
author approved it.

**The status of UP-0011 is `workaround-removed`.** ADR-0013 defines it as "the workaround is gone from the code and the
Removal criteria are met". The record already names two criteria for this case: the cause is identified, or the author
no longer wants the warning. Both hold, so the status fits as it is defined, and no new one is needed. `wont-fix` does
not fit: it is for an upstream that declines, and it keeps the markers. The status alone does not say that colima had no
defect, so the title and the first section say it. `workaround` stays `true`, as in UP-0006 and UP-0012. The section
Prior reports is new, because the check requires it for every status but `open`.

**The upstream issue draft goes.** There is nothing to report, and its proposed fix was the same advice. The table of
the clean run becomes one sentence. The measured values stay in `02-26-SUMMARY.md`.

**What stays in `check_docker`.** The `docker` line and its fix need to know only whether the engine is colima, so the
recognition through `DOCKER_HOST` stays. The profile name served only the removed check, and so did `DOCKER_CONTEXT`.

**No test of behaviour that stays is dropped.** The suite goes from 448 to 433 assertions: 17 about the check go, 2 come.

| Case today | Afterwards |
|---|---|
| `colima without dns`, `colima with the containerd snapshotter`, `unreadable colima configuration` | gone, they test only the check |
| `DOCKER_HOST of another colima profile` | the socket `work/docker.sock` joins the loop, which checks the `docker` line |
| `DOCKER_HOST on .colima/...`, `DOCKER_HOST of another engine`, `Docker Desktop`, `healthy local state`, `--ci` | stay without the assertion on the check |
| `docker stopped`, `DOCKER_HOST of a stopped colima`, every `image-store` case | unchanged |

The removal gets no test of its own: a test that a deleted check stays deleted guards against nothing that happens. For
the same reason Task 1 is not marked `tdd`. The one-time proof stands in its verify block.

**Searched, and changed:** the eleven files above. **Searched, no change needed:** `docs/local-runtime.md`, ADR-0013,
ADR-0031, ADR-0053, UP-0015, UP-0040, `docs/templates/upstream-record.md` and `scripts/upstream/` (they name colima only
as a product without a version key, or use UP-0011 as the id of a made-up record in a test), `tooling/doctor`, the map
documents in `.planning/codebase`, `PROJECT.md`, `REQUIREMENTS.md`, `ROADMAP.md`, the pending todos and the notes. No
source of a generated section of `.claude/CLAUDE.md` changes, so nothing is regenerated.

**`.planning/spikes/CONVENTIONS.md` and the requirements in `MANIFEST.md` change, the spikes do not.** GSD reads both
before every new spike and lets no spike contradict them, so they are live guidance. Three of their lines are wrong:

- The line of the conventions on what to avoid loses its warning of the DNS forwarder of colima. It also rejects Docker's
  containerd image store without a limit, while UP-0012 and ADR-0008 accept that store from Docker Engine 29.9.0 on. The
  line now names only older engines.
- The requirement on the local Docker in the manifest loses its `network.dns` part. The classic store that it asks for
  gets the same limit.
- The line of the conventions that gives `tc.host=unix:///var/run/docker.sock` for Testcontainers on colima finishes
  261231-iik. That task showed that the setting does nothing without a link at that path, and its verifier found this
  line as a leftover. The line now points to the command that `./gradlew doctor` prints, because the probe owns the
  settings.

The README of spike 005, the table of the manifest and the wrap-up summary tell what was done then and stay.

**Owners (ADR-0029).** UP-0011 owns the cause and the reason against the advice. ADR-0008 owns what the repository asks
of the local machine, and ADR-0034 what doctor does. Each cites the record in one sentence and does not tell the cause
again. The plan adds no class, no field that holds state and no helper, so question 5 needs no written answer for code.
No file gets a new purpose. The file name of UP-0011 keeps its slug, because the planning history links to it.

**Governed files.** Two: `scripts/doctor.sh` and `.github/workflows/ci.yml`. Edit them with the Edit tool only, and stop
and report when a prompt is declined. The pull request needs the label `governance-approved`, which 261231-iik needs
too. No file is deleted or renamed.

**Private data.** Write no address of a DNS server into a commit message or the summary, and do not quote the deleted
fixture of `make_local_state` there.

**GSD detectors of plan:pre.** API coverage and assumption delta: a quick task has no roadmap phase, and the task
integrates no API and generalises nothing. Schema gate: no path matches an ORM pattern. Security: the threat model
below, ASVS level 1, blocking on high.

**Proven in planning**, in scratch copies with these patches. A first round ran on 6815ecb2. The review of the plan then
changed patches C, E, F and H, and the checks of those texts ran again on c9cf3943. The commits between the two change
no file of this plan.

- `bash scripts/test-doctor.sh` in the first round: 433 passed, 0 failed. Without the patches 448 passed, 0 failed.
  Patches A and B have not changed since.
- `scripts/lint.sh` with the steps typos, vale, editorconfig, link-cycles and link-anchors on c9cf3943: 5 passed. Vale
  names no changed file. The steps shellcheck, actionlint and reuse passed in the first round.
- `./gradlew checkUpstreamRecords checkAdrs checkToolingInventory :spotlessCheck` passes on c9cf3943.
- The three searches of Task 2 find 10, 10 and 1 lines on c9cf3943 without the patches, and none with them.
- `checkUpstreamRecords` fails with only the record changed, and with only the marker removed. So both change in one
  commit.
- The changed script on this machine: `ok  docker: colima reachable through context colima`, and no `colima` check.
- Not run: `./gradlew build`, `architectureTest`, the other lint steps. No Qodana run is needed, because no Kotlin or
  Gradle file changes.

</planning_decisions>

<patches>

After each task compare `git hash-object <file>` with this table. Another value means a difference from the proven text:
find it before you commit.

| File | Hash of the result |
|---|---|
| `scripts/doctor.sh` | `9d838897c25b` |
| `scripts/test-doctor.sh` | `e58bc46e98c6` |
| `docs/upstream/0011-colima-aaaa-dns.md` | `9640425298f6` |
| `docs/upstream/0012-docker-containerd-platform-export.md` | `4d947eeaaf98` |
| `docs/adr/0008-container-images-with-buildpacks.md` | `0983e484e2ef` |
| `docs/adr/0034-doctor-diagnoses-the-environment.md` | `b1c10e85ca95` |
| `docs/tooling.md` | `216eb458e9e0` |
| `.claude/skills/spike-findings-axon5-dcb-courses/references/container-images.md` | `4f796e5d203b` |
| `.planning/spikes/CONVENTIONS.md` | `5bf709927e92` |
| `.planning/spikes/MANIFEST.md` | `475d64f882fb` |
| `.github/workflows/ci.yml` | `605453680984` |

### Patch A: `scripts/doctor.sh` (governed)

A1. The state that `check_docker` sets:

```diff
-# Set by check_docker: whether the engine answered, the name of the docker context of the engine in use and the engine's
-# server version.
+# Set by check_docker: whether the engine answered and its server version.
 DOCKER_OK=false
-DOCKER_CONTEXT=''
 DOCKER_SERVER_VERSION=''
```

A2. The recognition of colima in `check_docker`:

```diff
-  # DOCKER_HOST overrides every context, and docker then shows `default`. The socket of colima still names its profile,
-  # whose context is `colima` for the profile `default` and `colima-<profile>` for any other. The profile `default` also
-  # has a socket directly in ~/.colima.
+  # DOCKER_HOST overrides every context, and docker then shows `default`. The path of the socket still names colima:
+  # every profile has one in ~/.colima/<profile>, and the profile `default` has a second one directly in ~/.colima.
   if [[ -n ${DOCKER_HOST:-} ]]; then
     via=DOCKER_HOST
-    if [[ $DOCKER_HOST =~ ^unix://.*/\.colima/(([^/]+)/)?docker\.sock$ ]]; then
-      context=colima
-      if [[ ${BASH_REMATCH[2]:-default} != default ]]; then context=colima-${BASH_REMATCH[2]}; fi
-    fi
+    if [[ $DOCKER_HOST =~ ^unix://.*/\.colima/([^/]+/)?docker\.sock$ ]]; then context=colima; fi
   fi
-  DOCKER_CONTEXT=$context
```

A3. Delete the 53 lines from `# The awk program that reads the facts of a colima.yaml that this check needs: ...` up to
the blank line after the closing brace of `check_colima`. They hold the awk program `COLIMA_AWK`, the marker UP-0011 and
the function. `check_image_store` is then followed by one blank line and the comment of `check_testcontainers_config`.

A4. In `main`, delete the line `  check_colima`.

### Patch B: `scripts/test-doctor.sh`

B1. `make_local_state` writes no colima configuration. Its comment, its `mkdir` and its `printf` change:

```diff
-# its manifest, the pinned version, `.mcp.json`, a `.env` with a token, a colima configuration, Testcontainers
-# settings, install records for the two plugins that `.claude/settings.json` enables, a `.planning/config.json` whose
-# `review.default_reviewers` names codex, and a git repository that tracks `.claude/settings.json`.
+# its manifest, the pinned version, `.mcp.json`, a `.env` with a token, Testcontainers settings, install records for the
+# two plugins that `.claude/settings.json` enables, a `.planning/config.json` whose `review.default_reviewers` names
+# codex, and a git repository that tracks `.claude/settings.json`.
```

```diff
-    "$repo/.claude/scripts/changeset" "$dir/home/.colima/default"
+    "$repo/.claude/scripts/changeset"
```

Delete the two-line `printf` statement that writes `"$dir/home/.colima/default/colima.yaml"`.

B2. In the case `healthy local state`, delete `assert_out "healthy local state" "^ok  colima: "`, and change
`(image-store|colima|gsd|` to `(image-store|gsd|` in its last assertion.

B3. The section heading becomes the first line below. Under it, delete everything from the first `fresh` up to the
comment `# The containerd image store needs Docker 29.9.0 or newer`, which are the three cases of the check.

```text
# --- the image store and Docker Desktop ------------------------------------------------------------
```

B4. The case `Docker Desktop`:

```diff
-# Another engine than colima has no colima configuration to check.
+# Docker Desktop is recognised by its context.
 fresh
 echo desktop-linux >"$ENV/docker-context"
-rm -r "$ENV/home/.colima"
 run_doctor "$ENV"
 assert_code "Docker Desktop" 0
 assert_out "Docker Desktop" "^ok  docker: Docker Desktop reachable through context desktop-linux"
-assert_out "Docker Desktop" "^skip  colima: the engine is not colima"
```

B5. The cases of `DOCKER_HOST`:

```diff
-# profile `default` has two sockets.
-for socket in default/docker.sock docker.sock; do
+# profile `default` has two sockets, and every other profile, such as `work`, has one.
+for socket in default/docker.sock docker.sock work/docker.sock; do
   fresh
   echo default >"$ENV/docker-context"
   EXTRA_ENV="DOCKER_HOST=unix:///Users/someone/.colima/$socket"
   run_doctor "$ENV"
   assert_out "DOCKER_HOST on .colima/$socket" \
     "^ok  testcontainers-config: DOCKER_HOST set \\(unix\\), tc\\.host set, Ryuk enabled"
   assert_out "DOCKER_HOST on .colima/$socket" "^ok  docker: colima reachable through DOCKER_HOST, server 29\\.0\\.0"
-  assert_out "DOCKER_HOST on .colima/$socket" "^ok  colima: network\\.dns lists 2 servers"
 done
 
-fresh
-echo default >"$ENV/docker-context"
-mv "$ENV/home/.colima/default" "$ENV/home/.colima/work"
-EXTRA_ENV="DOCKER_HOST=unix:///Users/someone/.colima/work/docker.sock"
-run_doctor "$ENV"
-assert_out "DOCKER_HOST of another colima profile" "^ok  colima: network\\.dns lists 2 servers"
-
 fresh
 echo default >"$ENV/docker-context"
 EXTRA_ENV="DOCKER_HOST=unix:///run/user/1000/docker.sock"
 run_doctor "$ENV"
 assert_out "DOCKER_HOST of another engine" "^ok  docker: engine reachable through DOCKER_HOST, server 29\\.0\\.0"
-assert_out "DOCKER_HOST of another engine" "^skip  colima: the engine is not colima"
```

B6. The section `--ci`:

```diff
-# The local-only checks are skipped, so a tree without any GSD, token, MCP or colima state passes.
+# The local-only checks are skipped, so a tree without any GSD, token or MCP state passes.
 fresh
-rm -r "$ENV/repo/.claude/gsd-file-manifest.json" "$ENV/repo/.env" "$ENV/home/.colima" "$ENV/bin/claude"
+rm -r "$ENV/repo/.claude/gsd-file-manifest.json" "$ENV/repo/.env" "$ENV/bin/claude"
```

```diff
-for check in gsd gsd-defaults gsd-capabilities mcp platform-token colima claude-code claude-plugins codex git; do
+for check in gsd gsd-defaults gsd-capabilities mcp platform-token claude-code claude-plugins codex git; do
```

### Patch C: `docs/upstream/0011-colima-aaaa-dns.md`, the whole new content

````markdown
---
id: "UP-0011"
product: "colima"
product-version: "0.10.3"
status: "workaround-removed"
workaround: true
upstream: []
reported: null
updated: "2026-12-31"
---

# UP-0011: Go programs on colima once resolved names slowly, a temporary local DNS problem and no defect of colima

## Symptom

In spike 005, a Go program in a container on colima waited about 10 seconds for every name lookup. The first
`bootBuildImage` of this repository failed, because Cloud Native Buildpacks (a Go tool) reported
`unable to get dependency BellSoft Liberica JRE` and `lookup github.com: i/o timeout`, while `busybox` resolved the same
name at once.

This was seen once and never again, and it is no defect of colima: the DNS configured on that machine had a temporary
local problem (see Root cause).

The product key `colima` is a host tool without a pinned key in this repository, so the dependency-update advisory
never matches this record.

## Minimal reproduction

There is none. On 2026-11-25 a throwaway profile of colima 0.10.3 (macOS 27.2.1, Apple Silicon, `vz` VM, Docker
runtime), created without the user template and without DNS servers of its own, did not show the stall. A Go program
that calls `net.LookupHost("github.com")` ran in a `golang:1.25-alpine` container, three times in each of three
variants: with the default settings, with `network.address: true` and with a `dnsHosts` entry. The first lookup of each
variant took 103 to 132 ms and the other two about 2 to 3 ms, and none failed.

## Root cause

A temporary local problem of the DNS configured on the machine of the spike. The author confirmed it on 2026-12-31. In
the spike the query for IPv6 addresses (AAAA) got no answer in time, and a Go program waits for that answer as well as
for the one with the IPv4 addresses.

This record first suspected the DNS forwarder that is built into colima. The throwaway profile used the same forwarder
and had no stall.

## Workaround

None is needed. Quick task 261231-rat removed the one that this repository had on 2026-12-31:

- `scripts/doctor.sh`: the `colima` check warned when the colima configuration listed no DNS servers, printed a command
  that sets some, and carried `UPSTREAM: UP-0011`. The whole check is gone.

Other DNS servers hid the local problem and did not solve it. The advice can also do harm, because a machine can depend
on the servers that it has, for example behind a company network or a VPN.

## Removal criteria

The cause of the stall is known, or the author decides that the warning is no longer wanted.

Decision (2026-12-31): the criteria are met. The author confirmed the cause. The agent proposed to remove the check with
its advice and to close this record, and the author approved it.

## How to verify removal

No workaround is left to verify. When a container on colima resolves names slowly, look for the cause in the DNS
configured on that machine.

## Prior reports

- On 2026-11-23 the search ran in `abiosoft/colima` and in `lima-vm/lima`, whose virtual machine colima uses. The queries
  are not recorded. No report described this stall. Related, but different:
  [#1275](https://github.com/abiosoft/colima/issues/1275) is about IPv6 addresses with `network.address: true` on a
  dual-stack host, and `#711`, `#785` and `#1260` of colima are general DNS reports.
- On 2026-11-25 the search ran in the open and closed issues of `abiosoft/colima`, with the queries `AAAA` and
  `dns timeout go`, and `#1275` was looked at again. No new report described this stall.
  [#1370](https://github.com/abiosoft/colima/issues/1370) is about `.internal` names.

Nothing was published in either project, and there is no defect to report.
````

### Patch D: `docs/upstream/0012-docker-containerd-platform-export.md`

```diff
-updated: "2026-12-06"
+updated: "2026-12-31"
```

```diff
-  and carried `UPSTREAM: UP-0012`. It now checks only `network.dns` (UP-0011).
+  and carried `UPSTREAM: UP-0012`. That check was removed on 2026-12-31 (UP-0011).
```

### Patch E: `docs/adr/0008-container-images-with-buildpacks.md`

```diff
-date: "2026-11-23"
+date: "2026-12-31"
```

```diff
-Two problems of the local engine broke the spike's first builds. Neither is part of the repository, so `doctor` checks the
-DNS setting and prints the fix, and reports the image store:
+Two problems on the local machine broke the spike's first builds. Neither is part of the repository:
 
-- **colima DNS.** In the spike, Go-based tools on a colima profile without explicit resolvers waited about 10 seconds
-  per lookup: the built-in forwarder appeared not to answer AAAA queries in time, and Go waits for both A and AAAA. So
-  the buildpacks timed out downloading the JRE. A clean profile did not reproduce it, and the cause is not established.
-  The workaround is explicit resolvers, `colima start --dns <resolver> --dns <resolver>`, which `doctor` checks.
-  Tracked as UP-0011.
+- **Slow name lookups.** The buildpacks timed out downloading the JRE. The cause was local to that machine, so the
+  repository asks for no DNS servers (UP-0011).
```

```diff
-- Bad, because the colima DNS workaround (UP-0011) is set by hand on each machine while the cause of the stall is
-  unknown.
```

```diff
-- `scripts/doctor.sh` has the `colima` check (DNS, carrying the `UPSTREAM` marker of UP-0011) and the `image-store`
-  check, which reports the active image store and warns when the containerd store runs on an engine older than 29.9.0.
+- `scripts/doctor.sh` has the `image-store` check, which reports the active image store and warns when the containerd
+  store runs on an engine older than 29.9.0.
```

```diff
-- Upstream records: [UP-0011](../upstream/0011-colima-aaaa-dns.md) (colima DNS, not yet reported) and
+- Upstream records: [UP-0011](../upstream/0011-colima-aaaa-dns.md) (slow name lookups, closed) and
   [UP-0012](../upstream/0012-docker-containerd-platform-export.md) (containerd image store, workaround removed).
-- Revisit the settings when Paketo changes the Liberica or health-checker buildpacks, when a Spring Boot or Paketo release
-  makes `BPE_DEFAULT_JAVA_TOOL_OPTIONS` work, and when UP-0011 lets the `colima` check of `doctor` go.
+- Updated on 2026-12-31 (quick task 261231-rat): `doctor` no longer checks the DNS servers of colima or advises to set
+  them. The agent proposed this and the closing of UP-0011, and the author approved it.
+- Revisit the settings when Paketo changes the Liberica or health-checker buildpacks, and when a Spring Boot or Paketo
+  release makes `BPE_DEFAULT_JAVA_TOOL_OPTIONS` work.
```

### Patch F: `docs/adr/0034-doctor-diagnoses-the-environment.md`

```diff
-date: "2026-12-21"
+date: "2026-12-31"
```

```diff
-  Platform token, colima and the Claude Code release. It then runs `./gradlew doctor`, which
+  Platform token and the Claude Code release. It then runs `./gradlew doctor`, which
```

```diff
-  sense on a developer machine (GSD, its defaults, MCP, the Platform token, colima and the Claude Code release) are
+  sense on a developer machine (GSD, its defaults, MCP, the Platform token and the Claude Code release) are
```

```diff
-- Upstream records: [UP-0011](../upstream/0011-colima-aaaa-dns.md) and
-  [UP-0012](../upstream/0012-docker-containerd-platform-export.md) (the colima and image-store checks of `doctor`,
+- Updated on 2026-12-31 (quick task 261231-rat): no decision of this record changed. `doctor` no longer checks the
+  DNS servers of colima, which the agent proposed and the author approved.
+  [UP-0011](../upstream/0011-colima-aaaa-dns.md) gives the reason.
+- Upstream record: [UP-0012](../upstream/0012-docker-containerd-platform-export.md) (the image-store check of `doctor`,
   ADR-0008).
```

### Patch G: `docs/tooling.md`

```diff
-- **DNS of colima.** Its configuration needs at least one resolver under `network.dns`
-  ([UP-0011](upstream/0011-colima-aaaa-dns.md)). `scripts/doctor.sh` warns when there is none and prints the command that
-  adds one.
```

```diff
-  installation with its global defaults and the project capabilities, the MCP servers, the Platform token, colima,
-  Claude Code and the project's plugins, the Codex CLI and git.
+  installation with its global defaults and the project capabilities, the MCP servers, the Platform token, Claude Code
+  and the project's plugins, the Codex CLI and git.
```

### Patch H: four single places

`.claude/skills/spike-findings-axon5-dcb-courses/references/container-images.md`:

```diff
-- **colima DNS** and the **Docker 29 containerd image store**: ADR-0008 (section Local prerequisites, UP-0011 and
-  UP-0012) and the `doctor` checks.
+- **Docker 29 containerd image store**: ADR-0008 (section Local prerequisites, UP-0012) and the `image-store` check of
+  `doctor`.
```

`.planning/spikes/CONVENTIONS.md`, the last three lines. The first change finishes 261231-iik:

```diff
-- Testcontainers via `~/.testcontainers.properties` (`tc.host=unix:///var/run/docker.sock`) on colima.
+- Testcontainers on colima needs environment variables. When it does not reach the engine, `./gradlew doctor` prints the
+  command that sets them.
-- Avoid: `pack` CLI and Docker's containerd image store for Paketo exports on the full noble run image
-  (moby#52193); colima's default DNS forwarder for Go-based tools (AAAA timeouts).
+- Avoid: `pack` CLI and, on a Docker Engine older than 29.9.0, Docker's containerd image store for Paketo exports on the
+  full noble run image (moby#52193, UP-0012).
```

`.planning/spikes/MANIFEST.md`, in the requirements of the idea `phase2-runtime-dcb-foundations`:

```diff
-- Local Docker (colima) runs with explicit `network.dns` and the classic image store (`containerd-snapshotter: false`); author-approved during spike 005.
+- Local Docker (colima) runs with the classic image store (`containerd-snapshotter: false`); author-approved during spike 005. On Docker Engine 29.9.0 or newer the containerd image store works too (UP-0012).
```

`.github/workflows/ci.yml` (governed), in the comment above the job `doctor`:

```diff
-  # sense on a developer machine (GSD, MCP servers, the Platform token, colima, Claude Code) report skip in `--ci`.
+  # sense on a developer machine (GSD, MCP servers, the Platform token, Claude Code) report skip in `--ci`.
```

</patches>

<tasks>

<task type="tracer">
  <name>Task 1: doctor neither checks nor advises DNS servers, and UP-0011 is closed</name>
  <files>scripts/doctor.sh, scripts/test-doctor.sh, docs/upstream/0011-colima-aaaa-dns.md</files>
  <precondition>The verification report of 261231-iik is committed on this branch.</precondition>
  <read_first>scripts/doctor.sh, scripts/test-doctor.sh, docs/upstream/0011-colima-aaaa-dns.md, docs/adr/0013-upstream-records-and-workaround-markers.md (section Records and markers)</read_first>
  <action>Apply patches A, B and C. `scripts/doctor.sh` is governed: use the Edit tool only, and stop and report when a prompt is declined. Keep the marker removal and the record in one commit, because `checkUpstreamRecords` fails on either alone. Do not touch the recognition of colima beyond patch A2: the `docker` check needs it for its text and its fix. Compare the three hashes of the table. Commit as `fix(doctor): stop checking and advising the DNS servers of colima`, with a body that names the cause (a temporary local problem, no defect of colima) and UP-0011.</action>
  <verify>
    <automated>bash scripts/test-doctor.sh</automated>
    <fails_when>non-zero exit, or a last line other than "433 passed, 0 failed"</fails_when>
    [VALIDATED: bash -n exit 0]
    <automated>mise x -- ./gradlew --no-watch-fs checkUpstreamRecords --console=plain</automated>
    <fails_when>non-zero exit, or no "BUILD SUCCESSFUL" line. A marker UP-0011 that is left, or an invalid record, fails it</fails_when>
    [VALIDATED: bash -n exit 0]
    <automated>out=$(DOCTOR_SKIP_GRADLE=1 bash scripts/doctor.sh || true); grep -q '^ok  docker: colima reachable' <<<"$out" && ! grep -qE '^(ok|warn|fail|skip)  colima:' <<<"$out"</automated>
    <fails_when>non-zero exit: colima does not run, so the command proved nothing, or the output still has a `colima` check. Lines of that check: [HEAD=1 EXPECT==0]</fails_when>
    [VALIDATED: bash -n exit 0]
    <automated>mise x -- scripts/lint.sh shellcheck editorconfig typos vale</automated>
    <fails_when>non-zero exit, with "lint: failed steps:" or "missing tool(s)" in the output</fails_when>
    [VALIDATED: bash -n exit 0]
  </verify>
  <done>The doctor tests end with `433 passed, 0 failed`, a run on colima reports the engine and nothing about DNS servers, the record is closed, and the record check passes on the commit.</done>
</task>

<task type="auto">
  <name>Task 2: every live text follows, and the gates pass</name>
  <files>docs/upstream/0012-docker-containerd-platform-export.md, docs/adr/0008-container-images-with-buildpacks.md, docs/adr/0034-doctor-diagnoses-the-environment.md, docs/tooling.md, .claude/skills/spike-findings-axon5-dcb-courses/references/container-images.md, .planning/spikes/CONVENTIONS.md, .planning/spikes/MANIFEST.md, .github/workflows/ci.yml</files>
  <read_first>The eight files at the places that the patches quote</read_first>
  <action>Apply patches D to H. `.github/workflows/ci.yml` is governed: use the Edit tool only, and stop and report when a prompt is declined. Change nothing else in it. Leave ADR-0029, the skill orchestrate-gsd, the finished spikes, phases and quick tasks and `.planning/STATE.md` alone. Compare the eight hashes of the table. Commit as `docs: drop the DNS advice for colima from every live text`, with a body that says that the Testcontainers line of the spike conventions finishes quick task 261231-iik. Then run the last command of the verify block on the committed content, in the foreground, with a timeout that covers all shell tests.</action>
  <verify>
    <automated>mise x -- ./gradlew --no-watch-fs checkAdrs checkUpstreamRecords checkToolingInventory architectureTest spotlessCheck --console=plain</automated>
    <fails_when>non-zero exit, or no "BUILD SUCCESSFUL" line</fails_when>
    [VALIDATED: bash -n exit 0]
    <automated>rc=0; git grep -nE 'DNS|--dns|network\.dns|UP-0011' -- scripts/doctor.sh docs/tooling.md .claude/skills .github .planning/spikes/CONVENTIONS.md || rc=$?; test "$rc" -eq 1</automated>
    <fails_when>non-zero exit: a line still matches, or git failed. Matching lines: [HEAD=10 EXPECT==0]</fails_when>
    [VALIDATED: bash -n exit 0]
    <automated>rc=0; git grep -nE 'colima. check|colima DNS workaround|<resolver>|Platform token, colima|colima and image-store|tc\.host|network\.dns' -- docs/adr/0008-container-images-with-buildpacks.md docs/adr/0034-doctor-diagnoses-the-environment.md .github/workflows/ci.yml .planning/spikes/CONVENTIONS.md .planning/spikes/MANIFEST.md || rc=$?; test "$rc" -eq 1</automated>
    <fails_when>non-zero exit: one of the five files still holds the old text, or git failed. Matching lines: [HEAD=10 EXPECT==0]</fails_when>
    [VALIDATED: bash -n exit 0]
    <automated>rc=0; git grep -n 'network\.dns' -- docs/upstream/0012-docker-containerd-platform-export.md || rc=$?; test "$rc" -eq 1</automated>
    <fails_when>non-zero exit: UP-0012 still says that the check reads the DNS setting, or git failed. Matching lines: [HEAD=1 EXPECT==0]</fails_when>
    [VALIDATED: bash -n exit 0]
    <automated>mise x -- scripts/lint.sh</automated>
    <fails_when>non-zero exit, with "lint: failed steps:" or "missing tool(s)" in the output</fails_when>
    [VALIDATED: bash -n exit 0]
  </verify>
  <done>No live text asks for DNS servers or names the check as existing, both ADRs carry their dated note, and the Gradle checks and the whole lint pass on the committed content.</done>
</task>

</tasks>

<threat_model>
Security: ASVS level 1, blocking threshold high.

## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| output of `scripts/doctor.sh` to the shell of a developer | the developer runs the printed fix |
| change to the doctor gate | the required CI job Doctor trusts what `scripts/doctor.sh` checks |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-rat-01 | Denial of Service | the printed advice that replaces the DNS servers of a machine | medium | mitigate | Patch A removes the advice, and Task 2 removes it from every live text |
| T-rat-02 | Tampering | a doctor gate with one check less | low | accept | The check was local-only, so the CI job always skipped it. Every other check and its tests stay |
| T-rat-03 | Information Disclosure | texts about the DNS of the author's machine | medium | mitigate | The texts name no server, and the summary and the commit messages must not either |
| T-rat-04 | Elevation of Privilege | edits of two governed files | medium | mitigate | Edit tool only, so the hooks of ADR-0015 ask the author, and the pull request needs the label |
| T-rat-SC | Tampering | npm/pip/cargo installs | low | accept | The plan installs no package and changes no dependency |
</threat_model>

<verification>
- Every verify command passes on exactly the content that is committed.
- `git status --porcelain` is empty after the last commit, except for the planning files of this task.
- Qodana is not run, because no Kotlin or Gradle file changes.
</verification>

<success_criteria>
- A developer on colima sees no check and no advice about DNS servers, and still sees that doctor reached colima.
- UP-0011 has the status `workaround-removed` and says plainly that colima had no defect.
- No live text of the repository tells anybody to set or replace DNS servers.
</success_criteria>

<output>
Create `.planning/quick/261231-rat-the-repository-no-longer-checks-or-advis/261231-rat-SUMMARY.md` when done, with the
Verification list of the `verify-before-commit` skill, the governed files that were touched and any prompt that was
declined. When the work adds a class, a field that holds state or a helper after all, give the written answer to
question 5 of ADR-0029 for each one: who nearby already does the same, and why this is not their job.
</output>
