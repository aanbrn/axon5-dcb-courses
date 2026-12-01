---
status: resolved
trigger: "expected: mise-action installs every locked tool in CI (Lint, Doctor and other jobs) from GitHub Releases with the checksums in mise.lock; actual: intermittent \"Checksum mismatch\" when mise downloads GitHub release assets on ubuntu runners, a different tool and a different Actual hash on each failure (taplo 0.10.0, editorconfig-checker 4.0.2, lefthook 2.2.2), while the upstream assets match mise.lock (editorconfig-checker asset digest 44efaef3... verified locally) and a rerun passes; errors: \"Failed to install github:editorconfig-checker/editorconfig-checker@4.0.2: lockfile entry ... Checksum mismatch for file ~/.local/share/mise/downloads/editorconfig-checker/4.0.2/editorconfig-checker-linux-amd64.tar.gz: Expected: sha256:44efaef3ed14c6ab52eb87481d78e5e5c204796dccf26e2f4598a61ba17f8003 Actual: sha256:2395f9b3...\" (runs 46584003494, 46584090890, 46576946029, and job 142495187862 at 08:14 with Actual fd04f298...; Doctor job 142495187913 lefthook Actual 54af1933...), mise cache not found on those runs; timeline: first seen 2026-12-01 04:36 UTC, four or more failures on PR branches in the following hours, with mise 2026.11.11 and 2026.11.13 and mise-action v5.2.10 and v5.3.0; repro: intermittent, cold mise cache in a GitHub Actions job running jdx/mise-action; rerun passes"
created: 2026-12-01T10:10:00Z
updated: 2026-12-01T18:45:00Z
---

## Current Focus

hypothesis: CONFIRMED - since about 2026-11-30 github.com sometimes answers a release download with a cached 302 whose signed release-assets link has expired; the CDN then answers status 618 "jwt:expired" with a small Varnish error page, and mise <= 2026.11.16 (CI runs 2026.11.11/2026.11.13) treats 618 as success, saves the page as the artifact and fails the mise.lock checksum. Fixed upstream in mise 2026.12.0 (jdx/mise#16283), released 2026-12-01T07:13Z.
test: done - CI history (onset on one day across two mise versions on an unchanged image), upstream issue/PR, local reproduction with mise 2026.11.16 against a 618 server
expecting: n/a
author_decision_1: "Option C (2026-12-01): no code or workflow change; rerun failed jobs until Renovate's mise 2026.12.0 PR (about 2026-12-08). Add a docs/upstream record for jdx/mise#16284 with workaround: false so the upstream-records advisory reminds us when the mise bump lands; validate it (checkUpstreamRecords, editorconfig-checker, typos, vale, reuse lint); then KB entry and move to resolved/. Commits on new branch gsd/phase-4-ci-tool-download-checksum from main, explicit paths only, no push."
blocker_resolved: "The advisory compared only the [tools] keys of mise.toml, so a Renovate mise bump (top-level min_version) produced no key. Resolved by author decision 2 (option B): extend the advisory."
author_decision_2: "Option B (2026-12-01): add docs/upstream/0019 (product mise, fixed-upstream, workaround false, upstream jdx/mise#16284 and #16283) from the draft with the variant-B sentences and the end-state plan (the mise bump PR moves the record to workaround-removed once CI passes on mise >= 2026.12.0); extend scripts/upstream/changed-dependencies.sh so a changed top-level min_version of mise.toml is the key `mise`, with test cases (a min_version bump names a mise record; a [settings] change still matches nothing); update the matching sentences in ADR-0013 and docs/templates/upstream-record.md. CI workflow and mise version unchanged. Same branch, checks, KB entry and move to resolved/ as decision 1."
next_action: "none - resolved. Content commit 3bf38e5 on branch gsd/phase-4-ci-tool-download-checksum (not pushed). Follow-up owned by the mise bump pull request: once its tool-installing jobs pass on mise >= 2026.12.0, set UP-0019 to workaround-removed (plan written in the record's Removal criteria, which the advisory prints on that pull request)."
bug_class: Heisenbug/Mandelbug (transient, non-deterministic; rerun passes) - SBFL not applicable (no test suite for CI tool install)
known_pattern_candidate: none (knowledge-base.md has no checksum/download entry)

reasoning_checkpoint:
  hypothesis: "The CI checksum mismatches happen because GitHub's release-asset CDN answers a stale cached redirect with status 618 and a ~0.2-0.4 KB error page, and mise 2026.11.11/2026.11.13 accepts any status outside 4xx/5xx as success, writes that page as the download and hashes it against mise.lock."
  confirming_evidence:
    - "Onset is time-bound, not version-bound: 64 clean cold installs on mise 2026.11.11 and image 20261122.9.1 from 2026-11-25 to 2026-11-30, then 6 failing jobs on 2026-12-01 on both 2026.11.11 and 2026.11.13 with the same image; upstream reports of the same failure start 2026-11-30 evening UTC."
    - "Failing downloads finish in 73-154 ms, first among all tools, and only rarely downloaded assets fail (lefthook 2.2.2, taplo 0.10.0, editorconfig-checker 4.0.2) - matching the stale-redirect mechanism documented in jdx/mise#16284 (hits less popular assets and the first request)."
    - "Local reproduction: mise 2026.11.16 given a 618 answer with a Varnish-style body fails with exactly 'Checksum mismatch ... Actual: <sha256 of the error body>' after one request, without retrying, and a per-request id in the body yields a different Actual each time - the CI pattern."
    - "mise 2026.12.0 release notes and PR #16283 name this exact failure ('mise used to save that error body as the download, so the install failed later with a checksum mismatch')."
  falsification_test: "A failing CI install of mise >= 2026.12.0 showing 'Checksum mismatch' (rather than a retried 618 or 'HTTP status 618 is not a valid response') would refute it; so would a MISE_VERBOSE CI log of a mismatch showing a 200 status for the asset."
  fix_rationale: "mise >= 2026.12.0 rejects statuses outside 100-599 and retries them like a 5xx; the retry re-requests the github.com URL and gets a fresh redirect, which removes the failure at its cause. A CI-level retry of `mise install` reaches the same fresh redirect from outside mise (the bad file is not reused, shown locally), but is a workaround."
  blind_spots: "No CI log captured the HTTP status of a failing download (mise logs at info level), so the 618 status in our runs is inferred from the matching signature; it was observed directly from this machine for editorconfig-checker v4.0.2 (430-byte page with a per-request id), not from a GitHub-hosted runner. mise 2026.12.0 was not run here (running a downloaded binary was refused by the sandbox), so its behaviour with this mise.lock - including the 2026.11.15 github: checksum-list hardening - is unverified until CI runs it. GitHub may fix the stale redirect on its side at any time, which would end the failures without any change."
  candidate_causes:
    - "environment: GitHub release CDN stale signed redirect answering 618 (external trigger, started about 2026-11-30)"
    - "code: mise <= 2026.11.16 HTTP status check treats 618 as success and saves the error body (jdx/mise#16284, fixed in 2026.12.0)"
    - "config: none - mise.lock checksums are correct; the cold mise cache on every CI job only raises the exposure"
  and_gate: "yes - the failure needs both the external stale-redirect 618 (absent before 2026-11-30, so the same mise ran clean) and mise's acceptance of a nonstandard status (with mise 2026.12.0 the 618 is retried). Removing either condition removes the failure; the project controls only the second."

## Symptoms

expected: jdx/mise-action installs every locked tool in CI (Lint, Doctor and other jobs) from GitHub Releases, and each download matches the checksum in mise.lock.
actual: Intermittent "Checksum mismatch" when mise downloads GitHub release assets on ubuntu runners. Each failure hits a different tool with a different Actual hash (taplo 0.10.0, editorconfig-checker 4.0.2, lefthook 2.2.2). The upstream assets match mise.lock (editorconfig-checker v4.0.2 linux-amd64 asset digest sha256:44efaef3... verified locally by download and by the GitHub asset API). A rerun of the same commit passes.
errors: "Failed to install github:editorconfig-checker/editorconfig-checker@4.0.2: lockfile entry for editorconfig-checker@4.0.2 on linux-x64 locks https://github.com/editorconfig-checker/editorconfig-checker/releases/download/v4.0.2/editorconfig-checker-linux-amd64.tar.gz: Checksum mismatch for file ~/.local/share/mise/downloads/editorconfig-checker/4.0.2/editorconfig-checker-linux-amd64.tar.gz: Expected: sha256:44efaef3ed14c6ab52eb87481d78e5e5c204796dccf26e2f4598a61ba17f8003 Actual: sha256:2395f9b3077a0be68ffdc989a044af9c59e3370f92764ecb5a398fd056970920". Further cases: run 46584090890 (lefthook 2.2.2, Actual 7f14c602...), run 46576946029 (taplo 0.10.0, Actual 876d7c15...), job 142495187862 at 08:14 (editorconfig-checker, Actual fd04f298...), Doctor job 142495187913 (lefthook Actual 54af1933... and editorconfig-checker). The logs show "mise cache not found" on those runs.
reproduction: Intermittent; a GitHub Actions job running jdx/mise-action with a cold mise cache. A rerun passes.
started: First seen 2026-12-01 04:36 UTC; four or more failures on PR branches in the following hours, with mise 2026.11.11 and 2026.11.13 and mise-action v5.2.10 and v5.3.0.

## Eliminated

- hypothesis: a regression in a newer mise version (2026.11.13 after 2026.11.11) or in mise-action v5.3.0
  evidence: the failure hits mise 2026.11.11 with mise-action v5.2.10 as well; 2026.11.11 ran 64 clean cold installs on 2026-11-25..30; the upstream maintainer confirms the 618 handling predates 2026.11.15 and the local repro fails the same way on 2026.11.16
  timestamp: 2026-12-01T10:17:00Z

- hypothesis: the ubuntu-26.04 runner image (20261122.9.1) changed the network path
  evidence: the same image ran from 2026-11-25 with dozens of clean cold installs; failures start on 2026-12-01 without an image change
  timestamp: 2026-12-01T10:17:00Z

- hypothesis: wrong or stale checksums in mise.lock
  evidence: Expected values match the GitHub asset digests; the same entries install fine in other jobs and on rerun
  timestamp: 2026-12-01T10:17:30Z

- hypothesis: transparent gzip decoding of `.gz` assets (Content-Encoding) changes the bytes
  evidence: decoding is deterministic, but the Actual hash differs on every failure; editorconfig-checker (.tar.gz) and lefthook (.gz) fail alike while other .tar.gz assets pass
  timestamp: 2026-12-01T10:12:00Z

- hypothesis: concurrent installs inside one mise process mix up downloads (jdx/mise#16287, per-invocation staging changed in 2026.11.15)
  evidence: CI runs 2026.11.11/2026.11.13, which predate that change; the maintainer could not reproduce #16287 in 300 runs and closed it as the 618 cause; the local repro shows a single-tool install failing the same way
  timestamp: 2026-12-01T10:17:30Z

## Evidence

- timestamp: 2026-12-01T10:11:00Z
  checked: knowledge-base.md (Phase 0)
  found: no entry about checksums, mise or tool downloads
  implication: no known pattern; open investigation

- timestamp: 2026-12-01T10:12:00Z
  checked: first-attempt job logs of every CI run with a failure since 2026-11-25 (gh api actions/jobs/<id>/logs)
  found: six checksum-mismatch failures, all on 2026-12-01 and all on image ubuntu-26.04 20261122.9.1 - 04:36:40 job 142401689071 taplo (mise 2026.11.13), 05:38:36 job 142425307527 editorconfig-checker (2026.11.11), 05:40:16 job 142425595450 lefthook (2026.11.11), 08:13:57 job 142495187913 lefthook + editorconfig-checker (2026.11.13), 08:14:20 job 142495187862 editorconfig-checker (2026.11.13), 08:16:44 job 142495580758 lefthook (2026.11.13). Every Actual hash differs (editorconfig-checker 2395f9b3, fd04f298, 3c8ebc12; lefthook 7f14c602, 54af1933, b9fe30ef; taplo 876d7c15). The Nov 30 20:48 Lint/Doctor failures and the Gradle job failures are unrelated ("not in the lockfile", BUILD FAILED).
  implication: the body differs every time, so it is not a deterministic transform (such as transparent gzip decoding of a .gz asset); something truncates or replaces the download

- timestamp: 2026-12-01T10:12:30Z
  checked: per-tool timings in the failing mise install output
  found: the failing tool is always the first (or second) tool to finish, in 73-154 ms, before larger downloads; a successful editorconfig-checker install takes about 187 ms including extraction, the failed one 73 ms in job 142495187862. Only small GitHub release assets fail (lefthook .gz, taplo .gz, editorconfig-checker .tar.gz); 15+ other GitHub-hosted assets in the same jobs succeed.
  implication: the failing download ends early, which fits a short or truncated body rather than a corrupted full-size body

- timestamp: 2026-12-01T10:14:00Z
  checked: mise release notes v2026.11.8..v2026.12.0 (gh release view -R jdx/mise), PR jdx/mise#16283, issues jdx/mise#16284, #16285, #16287
  found: mise v2026.12.0 (published 2026-12-01T07:13:29Z) fixes exactly this: "GitHub's release CDN sometimes answers with the nonstandard status `618 jwt:expired`. mise used to save that error body as the download, so the install failed later with a checksum mismatch ... Any status outside 100-599 is now retried like a 5xx error" (PR #16283, merged 2026-12-01T01:38Z, files crates/mise-util/src/http.rs + tests). Issue #16284 (2026-11-30 22:47Z): with MISE_ALWAYS_KEEP_DOWNLOAD=1 the kept file was a 431-byte Varnish HTML page "Error 618 jwt:expired"; reqwest only treats 4xx/5xx as errors, so mise wrote the body and failed on verification. Comment by the reporter: github.com answers a release download URL with a 302 to release-assets.githubusercontent.com carrying a JWT valid for 300 s and caches that 302; when nobody requested the asset from that frontend for over five minutes, the next request gets the stale redirect and the CDN answers 618; the request after that gets a fresh redirect. It hits less popular assets and the first request of a CI run. The maintainer states the status handling predates 2026.11.15 (reports on 2026.11.14, 2026.10.25 and macOS too); #16285 (ubuntu-26.04 image 20261122.9.1, mise-action v5.3.0, "a different tool failed on each run") and #16287 ("Actual hash matches none of the release's assets, no prefix of the correct asset ... re-running passed") were closed as the same cause.
  implication: every observed symptom is explained - small, rarely downloaded assets (lefthook 2.2.2 .gz, taplo 0.10.0 .gz, editorconfig-checker 4.0.2) fail; the "download" ends in ~100 ms because it is a ~0.4 KB error page; the Actual hash varies because the Varnish page carries a per-request id; the failure hits mise 2026.11.11 and 2026.11.13 alike; a rerun passes because it gets a fresh redirect. Both CI mise versions (2026.11.11, 2026.11.13) and the local one (2026.11.16) lack the fix.

- timestamp: 2026-12-01T10:16:00Z
  checked: local reproduction with the installed mise 2026.11.16 (scratchpad repro/run.sh + repro/server618.py) - an isolated mise home installs an `http:` tool with a sha256 checksum from a local server whose first answer is status 618 with a 211-byte Varnish-style HTML body carrying a random XID, and every later answer is the real archive
  found: attempt 1 fails in 58 ms with "Checksum mismatch ... Expected: sha256:a92c7cd3... Actual: sha256:5cb612d3...", and the server logged exactly one request whose 618 body hashes to 5cb612d3... (the Actual value); a second run of the server gives a different Actual (f9019bf0...) because the XID differs. mise's default `http_retries = 3` did not retry. Attempt 2 (a second `mise install` in the same mise home) re-downloads and succeeds.
  implication: confirms the mise half of the mechanism on our side: mise <= 2026.11.16 takes a 618 answer for the artifact, hashes the error body and fails with exactly the CI message; a per-request id in the body gives a different Actual every time; a plain second `mise install` recovers because the bad file is not reused

- timestamp: 2026-12-01T10:17:00Z
  checked: the mise-related lines of all 572 Build/Functional/Lint/Doctor/Secret-scan job logs of CI runs (every attempt) created since 2026-11-25 (scratchpad jobs.tsv, mise/*.txt, tabulate.py)
  found: every one of these jobs installs with a cold mise cache ("mise cache not found"). 2026-11-25..2026-11-30 - 132 cold installs, about 555 archive downloads, zero checksum mismatches, 64 of them with mise 2026.11.11 on image ubuntu-26.04 20261122.9.1. 2026-12-01 from 04:30 UTC - 74 cold installs, 6 failing jobs, 7 mismatched downloads out of about 389 (2 failures on mise 2026.11.11, 4 on 2026.11.13, all on image 20261122.9.1).
  implication: the onset is external and time-bound: the same mise version on the same image ran clean for five days and started failing on 2026-12-01, the day the upstream reports appeared (2026-11-30 evening UTC). Roughly 1 in 12 cold-cache jobs fails since then.

- timestamp: 2026-12-01T10:17:30Z
  checked: mise.lock checksums against the GitHub asset API digests
  found: lefthook_2.2.2_Linux_x86_64.gz 2b8d7fd5... and editorconfig-checker-linux-amd64.tar.gz 44efaef3... match the asset digests; taplo 0.10.0 has no API digest (old release), but the same lockfile entry installs fine in every other job
  implication: mise.lock is correct; the Expected side of every mismatch is right and only the downloaded bytes are wrong

- timestamp: 2026-12-01T10:19:30Z
  checked: run attempts since the onset (2026-12-01 04:30 UTC) that ran at least one mise install
  found: 5 of 17 run attempts had at least one checksum-mismatch job, so `ci-success` failed on about one CI run in three
  implication: the cost of waiting for the cooldown is roughly a third of all CI runs needing a manual rerun until mise 2026.12.0 lands (the Renovate cooldown admits it at 2026-12-08 07:13 UTC); Renovate automerge stalls on each such failure

- timestamp: 2026-12-01T10:19:30Z
  checked: fix options against project policy - renovate.json5 (top-level minimumReleaseAge "7 days", CICD-04; the only deliberate exception is vulnerability fixes), governance/governed-paths.txt (mise.toml, mise.lock and .github/** are governed), ADR-0013 (a workaround needs a docs/upstream record and UPSTREAM markers), mise 2026.12.0 breaking changes (removed `env.mise.*`, `_.file = { value }`, `shorthands_file`; the `ubi:` backend was removed in 2026.11.15), jdx/mise-action v5.3.0 inputs (no install-retry input; its own bootstrap download already retries statuses >= 500, so 618 there is retried)
  found: the repository uses none of the removed config forms and no `ubi:` tool; mise 2026.12.0 is under one day old (published 2026-12-01T07:13Z), so bumping to it now breaks the 7-day cooldown; 2026.11.15 also hardened `github:` installs ("fails when no checksum list it can read names the asset"), which is untested with this mise.lock; a CI-level retry needs `install: false` plus an own retried `mise install --locked` step in each of the five mise-action call sites of ci.yml (Build, Functional tests, Lint, Doctor, Secret scan) and an upstream record
  implication: every code fix touches governed paths and either breaks the cooldown policy or adds a temporary workaround; this is an author decision, not an agent one

- timestamp: 2026-12-01T10:20:00Z
  checked: live behaviour of github.com for our own assets (scratchpad repro/stale-redirect.sh, github.com pinned to 140.82.121.4, curl without following redirects)
  found: the request at 10:16:12 UTC for editorconfig-checker v4.0.2 editorconfig-checker-linux-amd64.tar.gz got `HTTP/2 302` with `date: Tue, 01 Dec 2026 10:05:42 GMT` - a redirect cached for 10.5 minutes, so its 300-second signed link had expired about five minutes earlier; lefthook 2.2.2 and taplo 0.10.0 got fresh redirects (dates 10:16:12/10:16:13)
  implication: the stale cached redirect that leads to 618 is live today for one of the exact assets that failed in CI

- timestamp: 2026-12-01T10:22:00Z
  checked: the second round of the same experiment after 330 s idle (10:21:44-10:21:49 UTC): request each asset again without following, decode the JWT in the Location, then follow it once
  found: all three got a cached 302 dated 10:16:12/10:16:13 whose JWT had expired 32-36 s earlier (exp 1796120472, now 1796120504). Following it gave, for editorconfig-checker-linux-amd64.tar.gz, `status 618`, 430 bytes, sha256 c7d87258... - a Varnish page "<title>618 jwt:expired</title> ... Error 54113 ... Details: cache-iad-kiad7000193-IAD 1796120505 408021543 ... Varnish cache server". lefthook (5880107 bytes, sha256 2b8d7fd5... = mise.lock) and taplo (5116068 bytes, sha256 8fe196b8... = mise.lock) still got 200 despite the expired token.
  implication: directly observed, on one of our exact failing assets: github.com hands out an expired signed redirect and the CDN answers 618 with a 430-byte page; the page carries a timestamp and a request id, so its sha256 differs on every occurrence - exactly the "different Actual every time" in CI. Enforcement is per CDN node, so the failure is intermittent and hits whichever small asset is first after an idle window.

- timestamp: 2026-12-01T10:21:44Z
  checked: GitHub issue search for "618 jwt:expired"; the rerun (attempt 2) of the failing Lint job 142425307527 (job 142480324361)
  found: unrelated projects report the same GitHub answer from 2026-11-30T23:24Z onward (dsx-ai-factory/nvke, microsoft/vcpkg-tool "Retry HTTP 618 (expired signed link of a GitHub release download)", lutris/lutris, hexide-io/HexIDE, chidionyema/idp). The rerun also started with "mise cache not found" and installed editorconfig-checker 4.0.2 in 530 ms (a real download).
  implication: the trigger is a GitHub-wide change that began late on 2026-11-30; a rerun passes because it gets a fresh redirect, not because of a warm cache

- timestamp: 2026-12-01T10:20:20Z
  checked: Homebrew's mise formula (formulae.brew.sh API) and the local mise
  found: Homebrew stable is 2026.11.16; the local mise is 2026.11.16 from Homebrew. A scratch project with `min_version = "2026.12.0"` makes the local mise fail every command with "mise ERROR mise version 2026.12.0 is required, but you are using 2026.11.16 / self-update is disabled for this install, update mise the same way you installed it".
  implication: option A (min_version = 2026.12.0) would make the author's local mise refuse the project (and with it the lefthook hooks and the `mise x` MCP servers) until Homebrew ships 2026.12.0 or mise is updated outside Homebrew; a CI-only version would split the single source of the mise version (INFRA-09)

- timestamp: 2026-12-01T17:30:00Z
  checked: whether a docs/upstream record can make the upstream-records advisory fire on the Renovate mise bump - scripts/upstream/changed-dependencies.sh (collect_changed_keys, AWK_TOML), its tests, the ci.yml upstream-records job, and a run of the script on the real Renovate mise bump (`scripts/upstream/changed-dependencies.sh c5680d3^ c5680d3`)
  found: the script diffs `[versions]` of the catalog, `[tools]` of mise.toml, the wrapper, .java-version, .nvmrc and workflow `uses:` lines; lines before the first TOML section header are skipped, so the top-level `min_version` (the only place the mise version lives, read by every mise-action step in ci.yml and bumped by Renovate - commit c5680d3 changed only that line) is never a key. The run on c5680d3 printed "No dependency version changed." and "No upstream records affected." (exit 0). The script's tests never change `min_version`. scripts/doctor.sh lists only fixed-upstream records whose markers remain, so a `workaround: false` record never appears there either.
  implication: author decision 1 ("record so the advisory reminds us when the mise bump lands") cannot be met by a record alone; either accept a record the advisory does not match (the template's colima case) or extend the advisory to report `min_version` as the key `mise` - a new decision for the author

- timestamp: 2026-12-01T17:32:00Z
  checked: governance/governed-paths.txt, docs/templates/upstream-record.md, build-logic UpstreamRecordCheck.kt, the existing records, gh issue/pr/release view for jdx/mise#16284, #16283 and v2026.12.0
  found: docs/upstream/** and scripts/upstream/** are listed as outside the governed boundary (the check reads records as data; the advisory never fails), so the edit hook is not expected to ask for either; the check validates keys, status, lifecycle and sections but not the product name; UP-0019 is the next free id on every local and remote branch; #16284 created 2026-11-30T22:47:09Z and closed 2026-12-01T01:38:54Z, #16283 merged 2026-12-01T01:38:52Z, v2026.12.0 published 2026-12-01T07:13:29Z
  implication: proposed front matter - product "mise", product-version "2026.11.13", status "fixed-upstream" (a released version contains the fix), workaround false, upstream [#16284, #16283], reported "2026-11-30" (the existing issue's opening date), updated "2026-12-01"; draft written to the scratchpad

- timestamp: 2026-12-01T18:05:00Z
  checked: the extended advisory (scripts/upstream/changed-dependencies.sh with AWK_TOML reading the top-level lines for an empty section name and `mise` reported when min_version differs) on real history
  found: `changed-dependencies.sh c5680d3^ c5680d3` (the Renovate bump 2026.11.11 -> 2026.11.13) now prints "Changed keys: `mise`" (before the change: "No dependency version changed."); `228b791^ 228b791` (a [tools] bump) is unchanged (`npm:renovate`, `zizmor`, UP-0009); after the commit, `c5680d3^ HEAD` names UP-0019 with its Removal criteria and a warning annotation
  implication: the record shows on the pull request that bumps mise; the [tools] comparison is untouched

- timestamp: 2026-12-01T18:06:00Z
  checked: revert check of the advisory change - the new test-changed-dependencies.sh run against main's changed-dependencies.sh (scratchpad mutant/)
  found: 66 passed, 4 failed - exactly the four new min_version-bump assertions (names the key mise, names the mise record, prints its removal criteria, emits the warning); with the change 70 passed, 0 failed
  implication: the new cases detect the gap they guard; the comment-on-min_version and [settings] cases pin the no-false-positive side

- timestamp: 2026-12-01T18:40:00Z
  checked: every check named by author decision 2 on the staged content, whose tree (242f397) equals the committed tree of 3bf38e5
  found: Gradle checkUpstreamRecords, checkAdrs (--rerun), spotlessCheck and :tooling:architecture:architectureTest (--rerun; docs/adr changed) BUILD SUCCESSFUL; CI lint steps shellcheck, editorconfig-checker, reuse lint, typos, vale exit 0 (vale 0 warnings after rewording two Google.Ranges warnings in the record); the CI "Run shell tests" set exits 0 (10 suites, upstream suite 70 passed); scripts/adr/shape-check.sh on ADR-0013 prints "shape: FAIL (4)" with exit 1, identical to its output on main's ADR-0013 - the four failing checks require a `### Coming from aggregates` subsection, which ADR-0013 (a tooling ADR) has never had and the ADR template says such ADRs omit; reads-on-its-own and no-aggregates-option pass. Qodana not required (no Kotlin or Gradle file changed)
  implication: all applicable gates pass; the shape check does not apply to ADR-0013 and its result is unchanged by this change

## Resolution

root_cause: Two contributing causes (AND-gate). (1) environment, external - since about 2026-11-30 github.com sometimes serves a cached 302 for a release download whose signed release-assets.githubusercontent.com link (JWT valid 300 s) has already expired; following it returns the nonstandard status 618 "jwt:expired" with a small Varnish HTML page that carries a per-request id. It hits rarely downloaded assets on the first request after five idle minutes. (2) code, in mise <= 2026.11.16 (CI runs 2026.11.11 and 2026.11.13) - the HTTP status check only rejects 4xx/5xx, so the 618 page is saved as the artifact, hashed against mise.lock and reported as "Checksum mismatch" with a different Actual every time; mise's http_retries never sees an error to retry. Fixed upstream in mise 2026.12.0 (jdx/mise#16283, issue #16284), released 2026-12-01T07:13Z.
fix: "No code fix for the download itself (author decisions 1 and 2, option C plus B): CI and the mise version stay unchanged and failed jobs are rerun until Renovate brings mise >= 2026.12.0 (cooldown ends 2026-12-08). Added the upstream record docs/upstream/0019-mise-http-618-checksum-mismatch.md (product mise, fixed-upstream, workaround false, upstream jdx/mise#16284 and #16283) with the end-state plan: the mise bump pull request moves it to workaround-removed once its tool-installing jobs pass. Extended scripts/upstream/changed-dependencies.sh so a changed top-level min_version of mise.toml is the changed key `mise` (AWK_TOML reads the top-level lines for an empty section name), so the record shows in the advisory of that pull request; new cases in scripts/upstream/test-changed-dependencies.sh; matching sentences in ADR-0013 (date 2026-12-01, amendment note) and docs/templates/upstream-record.md."
verification:
  scope: "The CI checksum mismatch itself is not fixed in this repository by the author's decision (wait for mise >= 2026.12.0 through Renovate, rerun failed jobs). The verified code change is the advisory extension that makes UP-0019 show on that mise bump."
  target_test: { result: pass, detail: "scripts/upstream/test-changed-dependencies.sh 70 passed, 0 failed; cases 'a min_version bump names the key mise / names the mise record / prints the removal criteria / emits a warning annotation', 'a [settings] change is no mise version change', 'a comment on min_version is no mise version change'" }
  mutation_check: { result: pass, reason_if_skipped: "no Stryker for shell; replaced by a manual revert mutant", mutant_killed: "main's changed-dependencies.sh (no min_version handling) fails the 4 new bump assertions; a 'read every section for an empty section name' mutant would survive (no realistic min_version key inside a table), documented" }
  no_op_deletion: { result: pass, deletion_justified_by_rca: n/a, detail: "additive diff: one BEGIN line in AWK_TOML, one line in collect_changed_keys, comments" }
  adjacent_tests: { result: pass, suites_run: ["CI shell test set (10 suites)", "checkUpstreamRecords", "checkAdrs", "spotlessCheck", ":tooling:architecture:architectureTest", "shellcheck", "editorconfig-checker", "reuse lint", "typos", "vale"] }
  revert_and_reconfirm: { result: pass, bug_returned_on_revert: true, fixed_on_reapply: true, detail: "advisory gap: main's script prints 'No dependency version changed.' for c5680d3; the branch prints 'Changed keys: `mise`' and UP-0019. The CI download failure is not reproducible on demand and is not claimed fixed" }
  shape_check_adr_0013: "shape: FAIL (4), identical to main; the check targets ADRs with a `### Coming from aggregates` subsection, which ADR-0013 does not have"
  guardrail_verdict: accepted_debt
  debt_justification: "Author decisions 1 and 2 (2026-12-01): no workaround for the CI failure; the upstream fix (mise 2026.12.0) arrives through Renovate after the 7-day cooldown (2026-12-08). The advisory change itself passes every signal."
prevention:
  five_whys:
    environment_branch: "Why did CI download an error page? GitHub served a cached redirect with an expired signed link and the CDN answered 618 (external change from about 2026-11-30). Why could that reach us? Every CI job installs tools with a cold mise cache, so each job makes first requests for rarely downloaded assets - exactly the requests that get the stale redirect."
    code_branch: "Why did mise accept it? Its HTTP client treated only 4xx/5xx as errors, so a nonstandard 618 was saved as the artifact. Why was it not retried? mise's http_retries never saw an error. Fixed upstream in 2026.12.0."
    process_branch: "Why would the fix not surface on its own? The upstream-records advisory compared only [tools] of mise.toml, so a record about mise itself could not be matched on the bump that brings the fix - closed by this change."
  why_not_caught: "No gate existed for this class: the failure is external and transient; mise.lock checksums worked as designed and turned silent corruption into a loud failure. The advisory gap (mise version not a key) had no test case because the script's tests never changed min_version."
  recurrence_guard: "scripts/upstream/test-changed-dependencies.sh cases 'a min_version bump names the mise record' and 'a [settings] change is no mise version change' (the advisory now keys the mise version as `mise`); docs/upstream/0019-mise-http-618-checksum-mismatch.md shows on every mise bump with its removal plan; KB pattern: an intermittent checksum mismatch with a different Actual on every run and a sub-200 ms download is a replaced body (error page), not a corrupted artifact - check the HTTP status with the asset's upstream and the mise version's status handling first"
files_changed: [scripts/upstream/changed-dependencies.sh, scripts/upstream/test-changed-dependencies.sh, docs/upstream/0019-mise-http-618-checksum-mismatch.md, docs/adr/0013-upstream-records-and-workaround-markers.md, docs/templates/upstream-record.md]
