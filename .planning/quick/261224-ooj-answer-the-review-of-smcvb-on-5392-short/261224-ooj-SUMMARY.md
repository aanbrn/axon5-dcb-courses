---
phase: quick-261224-ooj
plan: 01
status: complete
completed: 2026-12-24
---

# Summary of quick task 261224-ooj

The answer to the review of `smcvb` on AxonIQ/AxonFramework#5392 is prepared and not published.

## Upstream branch

The branch is `enhancement/5372/resolve-record-component-once`. Its published head `724ebe0656` is still the head on
origin. Three local commits follow it:

- `b8fe994bf8`: removes the whole release-notes addition. The author decided on 2026-12-24 to leave release notes to the
  maintainers, so this supersedes the plan's one-line item. Without the addition the pull request no longer conflicts
  with `main`, so the merge of `main` from a first version was dropped before any push.
- `3185ffa643`: moves `preferredReadMember` and `isReadableWithoutSetAccessible` into `TargetGroup`. The bodies are
  unchanged; one Javadoc is rewrapped for the deeper indent.
- `130a8a4522`: `assumeThat` instead of `assertThat` for the system compiler.

Against the merge base `0640e63a64` the pull request now changes only the three Java files. `git merge-tree` with
`8f1497e83b` reports no conflict.

## Gates on 130a8a4522

UP-0020 holds the evidence. All gates pass:

- per-commit builds;
- verify on JDK 21 and the tests on JDK 25;
- `javap`;
- the skip probe, on the head and on `3185ffa643`;
- the formatter;
- CodeRabbit run 25, with one unverified finding that the code refutes;
- Qodana, which reports only the planted probe.

Qodana 2026.3.1 RC hangs with the Maven 3.10.3 wrapper of `main`, which was bisected. The branch keeps 3.10.2, so the
scan needed no change.

## Reviews

- The Opus and Codex fact passes found no defect.
- Both reader passes led to two wording changes.
- `findings.md` holds every finding with its disposition.

## Deviations

- The release notes are removed instead of shortened (author decision).
- Vale on the release notes no longer applies.
- No merge of `main`: it was only needed for the release-notes conflict (author's observation).
