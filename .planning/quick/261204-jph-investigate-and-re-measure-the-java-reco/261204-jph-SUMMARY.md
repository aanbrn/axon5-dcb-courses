---
phase: quick-261204-jph
plan: 01
subsystem: upstream-pr-draft
tags: [upstream, jmh, hotspot, c2-inlining, tag-resolver, java-record]
requires: []
provides:
  - "Diagnosis of the Java record cost on Temurin 25 (bimodal base, stable slow head)"
  - "Avoidability trial with a measured candidate and a proposal for the author"
affects: [docs/upstream/0004-tag-resolver-value-classes.md]
status: stopped
stop_reason: "DECISION avoidable a: the accessor-once trial is faster than the head at 99%; the plan stops with a proposal for the author, the branch unchanged, Task 3 not run (per D-04)"
key-files:
  created:
    - /Users/afanasyev/.cache/af-5328/evidence/jph/cap/diagnosis.txt
    - /Users/afanasyev/.cache/af-5328/evidence/jph/cap/decision.txt
    - /Users/afanasyev/.cache/af-5328/evidence/jph/proposal.txt
    - /Users/afanasyev/.cache/af-5328/evidence/jph/jph-summary-tr.txt
  modified: []
decisions:
  - "D-01 to D-08 of the plan followed; the cost is avoidable in the branch code, so no re-measurement and no text change"
metrics:
  duration: "about 35 minutes"
  completed: "2026-12-04"
commits: 0
plan_head_before: 750cf62b2349810a281c76deb250093f6a16cc27
plan_head_after: 750cf62b2349810a281c76deb250093f6a16cc27
actuals:
  tokens: 120000
  tasks: 2
  commits: 0
---

# Phase quick-261204-jph Plan 01: Java record cost on Temurin 25 Summary

**Stopped on the planned avoidable stop: the Java record's extra cost is a HotSpot inlining decision on the stream
pipeline that `AnnotationBasedTagResolver.resolve` builds per call, and a shadow-class trial that reads a record's
tagged component once (accessor-once) is 89.3 ns +/- 11.0 faster than the head at 99%; a proposal for the author is in
`/Users/afanasyev/.cache/af-5328/evidence/jph/proposal.txt`, nothing in the branch, the clone, the pull request draft or
this repository changed.**

The author decides (the plan stop, per D-04); a later task would change the branch, add tests, re-measure and update the
text. Task 3 (body and record text) was not run, so there is no commit in this repository and the Java record
sentence in the unpublished pull request draft is still the old one ("no significant difference" for records on JDK 21
and JDK 25), which the evidence below shows to be wrong for JDK 25.

## Performance

- **Duration:** about 35 minutes (started 14:35 +07, ended 15:09 +07, 2026-12-04)
- **Tasks:** Task 1 (tracer, diagnosis) done and verified; Task 2 (trial) done and verified up to the stop; Task 3 not run
- **Files modified in this repository:** none (evidence and trial files live under `/Users/afanasyev/.cache/af-5328/`)

## State observations (D-08)

- Start: `git ls-remote upstream refs/heads/main` and local `upstream/main` = `1f080bdd915bd2744cbe486dd46a9f7e64fcf9a0`;
  branch worktree `W` at `c3ecd4a9cb2c7f0c222b816af7ed8cf63e80e9ec` with the same seven commits as the final review and the
  17 files; `X` detached at `1f080bdd91`; both clean.
- End: upstream main still `1f080bdd91`; no `enhancement/5328/*` head on origin (empty ls-remote, no push); the six refs other
  than the branch keep checksum `e60080f6`; branch at `c3ecd4a9cb`; seven worktrees as at planning; main, `W` and `X`
  clean; todo file and changed-files list checksums unchanged. The re-observation before the re-measurement did not apply
  (the plan stopped before it).
- Not reproduced from the plan: nothing; every stop condition other than the avoidable one stayed quiet (state unmoved,
  census reproduced, cause explained).

## Census (D-02), `evidence/jph/census.txt`

72 FORK lines, reproduced exactly:

```
COUNT 21 base fast=6 slow=18
COUNT 21 head fast=1 slow=23
COUNT 25 base fast=10 slow=2
COUNT 25 head fast=0 slow=12
GAP fastmax=145.1 slowmin=164.9
```

## Diagnosis runs (Task 1 G to K)

- dx (PrintCompilation and PrintInlining, Temurin 25, Kotlin extension, Java record): 8 head forks (all slow, 170.0 to
  172.3 ns) and 8 base forks (3 fast 126.2, 127.1, 129.7; 5 slow 171.0 to 188.5); no extra base rounds needed.
- ea0 (`-XX:-DoEscapeAnalysis`): base 146.4 to 147.2 ns (4 of 4 below 155), head 193.8 to 197.2 ns (4 slow).
- Flags: `-XX:InlineSmallCode=7500` (the mapped flag of "already compiled into a big method", three times the default
  2500): base 196.4 to 202.7, head 195.1 to 202.5, all 8 forks slow (more inlining, slower). Then the decision itself was
  forced: `-XX:CompileCommand=inline,java.util.AbstractList$RandomAccessSpliterator::forEachRemaining`: base 125.2 to
  125.9 (4 of 4 fast), head 128.2 to 129.2 (4 of 4 fast).
- Inlining diff (`cap/jit-diff.txt`): `FORKS BF=3 BS=5 HF=0 HS=8`; PAIR BF BS n=2, BS BF n=48, BF HS n=48, HS BF n=33,
  BS HS n=91, HS BS n=32. The two lines of BF BS are `AnnotationBasedTagResolver::resolve (65 bytes) failed to inline:
  already compiled into a big method` once clean and once with the text doubled: they are the interleaving of the
  compile threads' text output, not a real separating decision (PrintInlining lines of different compile threads are
  mixed in the log; the resolve-chain lines of the other pairs are stream pipeline constructors and reflection setup
  present on one side only for the same reason). The clean evidence is a LogCompilation run (below).
- LogCompilation (extra, not in the plan; `cap/lg/*.xml`, `cap/lg-diff.txt`; 6 fast and 1 slow base fork, 2 head forks):
  the C2 compile of the benchmark method inlines `resolve` and its whole stream pipeline; the one decision that differs
  is `java.util.AbstractList$RandomAccessSpliterator::forEachRemaining (62 bytes)`: inlined in the fast forks, `already
  compiled into a big method` in the slow base fork and in both head forks. The compiled instructions of
  `forEachRemaining` are 2920 to 3160 bytes in the fast forks and 3384 to 3488 in the slow ones, because its own compile
  inlined the flatMap mapper lambda only in the slow forks. Slow forks allocate 992 or 1024 bytes per resolution against
  960 in the fast ones.

### `cap/diagnosis.txt` (whole)

```
MODES 21 base fast=6 slow=18; 21 head fast=1 slow=23; 25 base fast=10 slow=2; 25 head fast=0 slow=12; GAP fastmax=145.1 slowmin=164.9
DX 25 base fast=3 slow=5 head fast=0 slow=8
EA0 25 base fast=4 slow=0 head fast=0 slow=4
FLAG -XX:InlineSmallCode=7500 base fast=0 slow=4 head fast=0 slow=4
FLAG -XX:CompileCommand=inline,java.util.AbstractList$RandomAccessSpliterator::forEachRemaining base fast=4 slow=0 head fast=4 slow=0
BIMODALITY In the C2 compile of the benchmark method that inlines AnnotationBasedTagResolver::resolve and its whole stream pipeline (LogCompilation trees of six fast and one slow base fork and of two head forks, files cap/lg), the one decision that differs is java.util.AbstractList$RandomAccessSpliterator::forEachRemaining (62 bytes): it is inlined in the fast forks and fails with "already compiled into a big method" in the slow base fork and in both head forks, and the slow forks allocate 32 bytes (two forks 64 bytes) more per resolution than the 960 bytes of the fast ones (PAIR BF BS and PAIR BF HS of jit-diff.txt carry the resolve and forEachRemaining decisions; the compiled instructions of forEachRemaining are 2920 to 3160 bytes in the fast forks and 3384 to 3488 in the slow ones, because its own compile inlined the flatMap mapper lambda only in the slow forks).
HEAD All 20 head forks of the census and of the dx runs on Temurin 25 are slow (head fast=0 of 20, 168.8 to 174.8 ns against 171.0 to 188.5 ns of the slow base forks) and both head forks with a compile log show the slow decision, so the head sits in the base's slow mode and its second accessor call costs nothing measurable there, but when the decision is forced (fl2) the head forks take 128.2 to 129.2 ns against 125.2 to 125.9 ns of the base, so the second accessor call costs about 3 ns where the pipeline is inlined and the forced decision removes the 45 ns that the head otherwise shows.
CONFIRMED yes
CAUSE explained
CAUSE-TERMS RandomAccessSpliterator::forEachRemaining; already compiled into a big method; 32 bytes
```

Note on the BIMODALITY line: its parenthesis points at the PAIR lines of `jit-diff.txt`, which are noisy as described
above; the decisive evidence is `cap/lg-diff.txt` and the forced-inline flag run. The plan's verify (which passed) does
not read that sentence.

Whether the head always falls on the slow side because of its extra reader code (`tagsFrom` 131 bytes against 124) is
not proven: the evidence shows the head slow in 20 of 20 forks and the decision as the separating one, nothing more.

## Trial (Task 2)

- Candidate a (accessor-once) only: the HEAD line of the diagnosis names no frame the branch added, so no candidate b.
- Trial source `probe-jph/trial/a/src/.../AnnotationBasedTagResolver.java`, diff `evidence/jph/trial-a.diff`, compiled by
  `javac --release 21` into `probe-jph/trial/a/out` (`trial-a-compile.log`, exit 0), put on the JMH classpath after
  the harness classes and before the head's; tag check `check-25-trial-a-ext.log` prints the same five PAYLOAD lines as
  the head's (`vo2` reference).
- `jph-summary-tr.txt` (whole):

```
JVM 25 25.0.5.1+2-LTS
LOAD 25 min=2.12 max=5.59
ALL 25 base-ext n=8 mean=128.4 ci99=3.7 min=125.4 max=133.0 alloc=968
MODE 25 base-ext fast k=8 n=8 share99=51.6-100.0 mean=128.4 ci99=3.7 min=125.4 max=133.0
MODE 25 base-ext slow k=0 n=8 share99=0.0-48.4 mean=- ci99=- min=- max=-
ALL 25 sync-ext n=8 mean=176.4 ci99=10.8 min=170.9 max=197.1 alloc=1000
MODE 25 sync-ext fast k=0 n=8 share99=0.0-48.4 mean=- ci99=- min=- max=-
MODE 25 sync-ext slow k=8 n=8 share99=51.6-100.0 mean=176.4 ci99=10.8 min=170.9 max=197.1
ALL 25 trial-a-ext n=8 mean=87.1 ci99=2.3 min=85.0 max=89.4 alloc=714
MODE 25 trial-a-ext fast k=8 n=8 share99=51.6-100.0 mean=87.1 ci99=2.3 min=85.0 max=89.4
MODE 25 trial-a-ext slow k=0 n=8 share99=0.0-48.4 mean=- ci99=- min=- max=-
GAP 25 fastmax=133.0 slowmin=170.9 ok
DIFF 25 ext sync-minus-base=48.0 ci99=10.9 ratio=1.37 verdict=slower
DIFF 25 ext trial-a-minus-base=-41.3 ci99=3.9 ratio=0.68 verdict=faster
DIFF 25 ext trial-a-minus-sync=-89.3 ci99=11.0 ratio=0.49 verdict=faster
```

- Decision (`cap/decision.txt`): `DECISION avoidable a`. Worth the author's attention: the candidate halves the work
  (one tagged member instead of two) and therefore also beats the base (-41.3 ns +/- 3.9), so it is an improvement of
  the record path beyond removing the head's extra cost; the base itself resolved the record through two members.

### `proposal.txt` (the author's decision, summarised; the whole text is in the file)

- CAUSE: the stream pipeline per call and the `forEachRemaining` inlining decision (above); the second accessor call
  costs about 3 ns where the pipeline is inlined; the record has two tagged members (field and accessor both carry the
  copied `@EventTag`).
- CANDIDATE: in `taggedMembersOf` skip a tagged record field when the record is not a Kotlin class, declares no public
  `get<Name>()`, and the component accessor carries equal tag keys (new private helpers `isReadThroughTaggedAccessor`,
  `isKotlinClass`, `hasPublicGetter`; diff in `trial-a.diff`).
- CONDITION: tags stay equal because the strategies read the field through that same accessor; one observable
  difference: a failing accessor is reported as `method: <name>` instead of `field: <name>` in the
  `TagResolutionException`.
- BRANCH: unchanged; a later task would add the change, tests (tagged accessor, untagged accessor, other keys, public
  getter, Kotlin class), re-measure the record on JDK 25 and 21 with and without `axon-kotlin` and update the pull
  request body and the dated record; open question whether to widen the rule to a tagged field plus tagged getter of a
  non-record class (`JAVA_GETTER`).

## Verification

- `/private/tmp/claude-501/s/966244388832/scratchpad/jph/verify-task1.sh` (the Task 1 automated verify, copied
  verbatim): exit 0, run twice (once after Task 2).
- `/private/tmp/claude-501/s/966244388832/scratchpad/jph/verify-task2.sh` (the Task 2 automated verify; the
  re-measurement branch of the `if` is the inherent path and was not applicable): exit 0, run twice.
- `git status --short` of this repository clean before this file was written.

## Deviations from Plan

### Auto-fixed Issues

None for the plan's own gates.

### Additions and process notes (no plan gate changed)

**1. [Rule 3 - Blocking/extra evidence] LogCompilation runs and a second flag of a different kind**
- **Found during:** Task 1 H and I
- **Issue:** PrintInlining output of concurrent compile threads is interleaved in the log, so `jit-diff.txt` does not carry
  the separating decision cleanly; the mapped flag (`InlineSmallCode=7500`) moved no head fork into the fast mode.
- **Fix:** exploratory `-XX:+LogCompilation` runs (set `lg`, 7 base and 2 head forks, outside every verified set) and a
  second flag set `fl2` that forces the one separating decision with `-XX:CompileCommand=inline,...forEachRemaining`
  (a product option; the plan's mapping table names `InlineSmallCode` for this failure reason, `fl2` forces the decision
  itself), which moved 4 of 4 head forks into the fast mode (`CONFIRMED yes`). The J fallback (async-profiler) was not
  needed. `fl1` was first run alone, then deleted and run again together with `fl2` by one `fl.sh` call (same result).
- **Files:** `evidence/jph/jmh-lg-*`, `cap/lg/`, `cap/lg-diff.txt`, `scripts/lg.sh`, `scripts/lgtree.py`,
  `scripts/fesize.py`; none in a repository.

**2. Candidate source edited by a script, not the Write tool**
- The plan says to edit the copy of the source with the Write tool; the copy under `probe-jph/trial/a/src` was patched
  by `scripts/patch_a.py` (five exact-match replacements) to avoid retyping a 364-line file. The saved diff and the
  compiled class are those of the patched copy.

**3. Bounded foreground waits next to background runs**
- The long runs used `run_in_background` as required, but the agent has no idle primitive, so it also ran bounded
  `until`-style checks (at most 3 minutes each) on the exit line of the run log between notifications; no unbounded loop,
  no process-pattern polling.

## Known Stubs

None (no repository files created).

## Threat Flags

None (no new network endpoint, no auth path, no repository file).

## Flags for the orchestrator and the author

1. **The author decides on candidate a** (proposal in `evidence/jph/proposal.txt`): a branch change (accessor-once for
   records) beats the head by 89.3 ns and the base by 41.3 ns on JDK 25; a later task would implement it, test it,
   re-measure and update the text. Alternatively the original reword-only path (`inherent`) would apply only if the
   author declines the change; then Tasks 2 E and 3 are still to run (the 20 and 12 round re-measurement and the body
   text), and the body sentence that counts records among the cases with no significant difference stays wrong until then.
2. The pull request draft, `REVIEW-BRIEF.md` and the dated log are unchanged; a fresh final review (ADR-0013 step 6) and
   the author's approval before step 7 are still open and are not part of this plan.
3. No commit exists in this repository for this plan; the docs commit of this SUMMARY is the orchestrator's.

## Self-Check: PASSED

- FOUND: `/Users/afanasyev/.cache/af-5328/evidence/jph/cap/diagnosis.txt`, `cap/decision.txt`, `cap/jit-diff.txt`,
  `proposal.txt`, `jph-summary-tr.txt`, `census.txt`, `trial-a.diff` (all checked by the two verify scripts, exit 0)
- Commits: none expected (docs-only stop), `git rev-list --count 750cf62..HEAD` = 0
