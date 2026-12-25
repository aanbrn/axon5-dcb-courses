# Handoff of quick task 261224-ooj

Verdict of Task 1 step 1 (GET at about 12:30Z on 2026-12-24): scope unchanged. #5392 open, not a draft, head
724ebe0656a6d0c1433732de33a0083c64f3fd14 on the pull request and on origin, mergeable state dirty, last update
08:56:41Z. Review 6458130240 (smcvb, CHANGES_REQUESTED); comments 5044155577, 5044184102, 5044199123 (reply in thread
4966572661), 5044249028. No other new activity on #5392 or #5372.

## Removed release-notes points and the live body (Task 1 step 3)

| Removed point | Where the live body makes it |
|---------------|------------------------------|
| Intro: the tags change in these cases; tags are stored with each event, so events before and after can differ; check the criteria | the paragraph "Events stored before this change keep the tags they were stored with, ..." |
| Item 1: a record component whose accessor also carries `@EventTag` is read once through it; `null`/empty accessor gives no tags | Behaviour changes, bullet 1 |
| Item 2: a single-pass `Iterable` with two or more keys gives tags for every key | Behaviour changes, bullet 3 |
| Item 3: a method tagged on a declaration and an override, or on a generic or covariant override with its bridge method, is called once | paragraph 1 (a method declared by an interface or superclass and by its override was invoked once per declaration), paragraph 2 (methods are grouped by the method the JVM dispatches to, `ReflectionUtils.dispatchTarget`, which is where a bridge method goes) and bullet 2 (a member read once yields one value) |

Every claim of the body stays true at the head; the Verification line ("`AnnotationBasedTagResolverModuleTest`, which
fails without the export check") still holds, since the assumption skips only where no compiler exists. No body draft.
The bridge method is not named in the body; the fact passes decide whether that is a gap.

## State 2026-12-24T12:45Z

- H=798fd0cc15baf7a4625803161b09aca4d7bee983 (C)
- merge commit=bf60f343e06f580ef6c02024b1ac7560fc076c06, A=17d9cbac3d50f0fad937e3f07067c5f74b1d467f, B=7e05e2c8d9584bb96e2fafe9085ec82854e748e9, C=798fd0cc15baf7a4625803161b09aca4d7bee983
- MB=8f1497e83b3a1419d26878fb749f31700563121b, upstream/main=8f1497e83b3a1419d26878fb749f31700563121b, origin=724ebe0656a6d0c1433732de33a0083c64f3fd14
- Evidence: quicktest-ooj.log (JDK 21, 41 + 1 tests pass), javap-targetgroup-798fd0cc15baf7a4625803161b09aca4d7bee983.txt, skip-probe-head.log (1 skipped,
  BUILD SUCCESS), skip-probe-before.log (1 failure, "This test needs a JDK"), both with --limit-modules on the forked
  command line, vale-ooj.json (nothing on line 14). worktrees-before-ooj.txt saved.
- CodeRabbit runs: none yet in this task. Open findings: none yet.
- Drafts naming a SHA: reply-5044155577 and reply-5044199123 (A 17d9cbac3d), reply-5044184102 (B 7e05e2c8d9),
  reply-5044249028 (C 798fd0cc15).
- Next: Task 2 (per-commit builds, verify on JDK 21, JDK 25 tests, formatter, Qodana, CodeRabbit run 23).

## State 2026-12-24T13:40Z (after the fold of the release-note wording)

- The author found the first item unlike the other notes. Reworked after reading the file and smcvb's own edits
  (c60114b189, 949fa1a7ec, fe100b9e31 "Fine tune bs", db7cc1019d "Mention PR number for details"): one sentence in the
  form "X now Y, where Z in 5.4." with the issue-link prefix, no "See PR" sentence. Folded into A with
  `fixup=amend` and `rebase --autosquash bf60f343e0`; P stays an ancestor; origin unchanged.
- H=95edd2c25b5f433e9475af5c5cbf0c9e4d4c8831 (C), merge commit=bf60f343e06f580ef6c02024b1ac7560fc076c06,
  A=e4389cf5efffc0162bc6a3011eff8f384c046451, B=74f38e46b33e3e1b9c0d6a951434855f3dfa6f48
- Invalidated by the fold: every per-commit build, verify on JDK 21, JDK 25 tests, javap, skip probe, formatter, Vale,
  Qodana (the run in progress checks the old head) and CodeRabbit run 23 (old head). All rerun at the new head.
- Drafts updated: A e4389cf5ef, B 74f38e46b3, C 95edd2c25b.
- Next: rerun the gates, CodeRabbit run 24, then the fact and reader passes.

## State 2026-12-24T14:30Z (release notes left to the maintainers)

- The author decided to remove the whole release-notes addition: the right place and form cannot be told from the file,
  and the maintainers write the release notes. Commit A (19d90390c8) now makes the page equal to main; the pull request
  no longer touches it. B bc05062bde, C 4c6fa18351 (HEAD). P is an ancestor; origin unchanged; nothing pushed.
- All gate evidence predates this fold; gates and reviews run once after the author agrees on the content.

## Closing state

The times of the earlier state blocks are approximate. A first version merged `main` and ended at `4c6fa18351`. It was
never pushed. Its local backup is the branch `backup/5372-with-merge`. It was replaced on 2026-12-24 after the author
observed that the merge was only needed for the release-notes conflict.

- Fork branch on origin: `724ebe0656a6d0c1433732de33a0083c64f3fd14`, unchanged. Nothing is pushed or posted.
- Local head: `130a8a4522fa55bd30d31e1686adcea5aa87f475`. After `724ebe0656` come:
  - `b8fe994bf8`, A;
  - `3185ffa643`, B;
  - `130a8a4522`, C.
- Against `0640e63a64` the pull request changes three Java files (608+/31-), with the same Java as `4c6fa18351`.
  `git merge-tree` with `8f1497e83b` reports no conflict.
- Evidence lives in `/Users/afanasyev/.cache/af-5372/evidence/`. Each file names the commit it ran on:
  - `build-<sha>.log` for A, B and C;
  - `verify-jdk21-130a8a4522…log`;
  - `tests-jdk25-130a8a4522…log`;
  - `javap-targetgroup-130a8a4522…txt`;
  - `skip-probe-130a8a4522…log`, where the test is skipped;
  - `skip-probe-3185ffa643…log`, where it fails;
  - `format-130a8a4522…diff`;
  - `coderabbit-130a8a4522…log`, run 25: one unverified finding, refuted by the code;
  - `qodana-130a8a4522…log` and its `.sarif.json`: only the planted probe.

## Approval message for the author

1. What each comment gets:
   - 5044155577: the release-notes paragraph is dropped (A).
   - 5044184102: both methods are moved into `TargetGroup` (B).
   - Thread 4966572661: the `Iterable` item is removed (A).
   - 5044249028: `assumeThat` (C).
   - The review comment is a one-line thanks.
2. `git log --oneline 724ebe0656..130a8a4522`, and the diffs:
   - A removes 15 lines from `major-releases.adoc`;
   - B is a pure move, 22+/22-;
   - C changes two lines.
3. The drafts in `drafts/`, quoted as they would be posted.
4. Findings: `findings.md`. Among them is CodeRabbit run 25's unverified finding, which the code refutes.
5. For the author's eye:
   - The removal of every release-notes line.
   - MateuszNaKodach's thread 4966572436 still holds the old reply "Added in c4dd063f8b". The recommendation is no new
     reply.
   - The CodeRabbit block of the body still says that the release notes describe the tag changes. The choice is to
     wait for CodeRabbit to regenerate it after the push, or to edit the body before the replies.
   - Codex raised points that are kept out of this round:
     - the module-access sentence of the body;
     - a runtime without `java.compiler`;
     - the module name, which the fixture writes twice.
6. The publication plan: `publication-plan.md`.
