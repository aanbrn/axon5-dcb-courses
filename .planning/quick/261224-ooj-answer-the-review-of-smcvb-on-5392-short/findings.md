# Findings of quick task 261224-ooj

| Source | Finding | Severity | Disposition |
|--------|---------|----------|-------------|
| CodeRabbit run 23 (head `798fd0cc15`, superseded) | No findings | — | Rerun as run 24 at the final head |
| Reader pass, Opus and Codex | The review comment read as if the merge removed the release notes ("so the PR no longer ... touches the release notes") | — | Fixed: the merge is now named as resolving a conflict in the release notes |
| Reader pass, Opus | "so the test is skipped where no compiler is available" repeats the maintainer's own reason | — | Cut: the reply is "Done in 4c6fa18351." |
| Reader pass, Opus and Codex | The disclosure footer repeats on every short reply | — | Kept: ADR-0030 requires it on every upstream text |
| Reader pass, Opus | "all four points" and "no compiler" had to be guessed | — | Kept: the four threads are the four inline comments; the JDK remark is the maintainer's own |
| Opus fact pass F1 (MEDIUM) | The CodeRabbit summary in the live body says the release notes describe the tag changes, false once the PR no longer touches them | MEDIUM | Publication plan step 8: read the body back after CodeRabbit reviews the new head; if the bullet stays, show the author a body edit |
| Opus fact pass F2 (MEDIUM) | The Verification line of the body is not rerun at the new head | MEDIUM | Answered: the gates ran at `4c6fa18351` after the last fold (per-commit builds, verify on JDK 21, JDK 25 tests, skip probe, formatter; Qodana and CodeRabbit run 24 at the same head) |
| Opus fact pass F3 (LOW) | The bridge-method case is not named in words in the body | LOW | Kept: the body's rule ("the method the JVM dispatches to", "read once yields one value") covers it, and a test pins it |
| Opus fact pass F4 (LOW) | Nothing re-checks the SHAs of the drafts before posting | LOW | Fixed: publication plan step 3 checks each SHA against the pushed head |
| Opus fact pass F5 (LOW) | `isReadableWithoutSetAccessible` repeats part of `ReflectionUtils.isAccessible` | LOW | Kept: came with the PR, not with this round; smcvb asked only for the move |
| Opus fact pass F6 (LOW) | The merge commit alone renders the old paragraph inside the last list item | LOW | No action: A restores the page to main; the final tree is unaffected |
| CodeRabbit run 24 (head `4c6fa18351`, 0.9.9, `--fresh`) | No findings | — | — |
| Codex fact pass (HIGH) | The CodeRabbit summary in the body still claims release-notes documentation | — | Same as Opus F1: publication plan step 8; the author decides on a body edit if CodeRabbit does not rewrite it |
| Codex fact pass (MEDIUM) | The body's module-access sentence should say the readable declaration must itself be tagged | — | Kept, for the author's eye: an existing sentence that this round does not touch; within a tag resolver "declarations" are the tagged ones, and the reviewers did not ask |
| Codex fact pass (MEDIUM) | On a runtime without the `java.compiler` module, `ToolProvider` itself is missing, so the test errors before the assumption | — | Kept: every standard JRE image carries `java.compiler` (part of `java.se`) and lacks only `jdk.compiler`, which is the case smcvb named; the probe confirmed that case skips |
| Codex fact pass (LOW) | CodeRabbit's summary overstates "read once" for records | — | Kept: generated text, not ours; the body itself states the condition |
| Codex fact pass (LOW) | The module name is written twice in the module test fixture | — | Kept out of this round: present since an earlier commit and not asked for; for the author's eye |
| Codex fact pass (LOW) | Draft filenames carry IDs only | — | Declined: internal files; the publication plan maps each to its thread |
| Qodana (diff mode, committed `Project_Default.xml`, head `4c6fa18351`) | Only the two problems of the planted probe | — | Pass; both scanned commits use the 3.10.2 Maven wrapper because Qodana 2026.3.1 RC hangs in the Maven import with 3.10.3 (bisected) |
| Reader pass rerun, Opus (final drafts) | The review comment still left open what conflicted once the release notes were gone | — | Fixed: the comment says the merge came before the removal and that main's new 5.5 section conflicted with it |
| Reader pass rerun, Opus and Codex | Footer repeated; "all four points" had to be mapped to the summary ask | — | Kept: the footer is required on every upstream text; the four points are the four inline comments, and the summary ask is the first of them |
| Verifier | The approval message and a complete closing state block were missing from handoff.md | — | Fixed: handoff.md holds both |
| Verifier | The UP-0020 summary said Codex "found no defect" although it rated findings HIGH and MEDIUM | — | Fixed: the record names them and their dispositions |
| Verifier | The competing-work search in UP-0020 was narrower than the plan's | — | Fixed: searches on `AnnotationBasedTagResolver`, "record component", "5.5 release notes" and open `EventTag` issues recorded; nothing competes |
| Author (2026-12-24) | The merge of `main` was only needed for the release-notes conflict, which the removal already resolves | — | Fixed: the branch is rebuilt as `724ebe0656` + `b8fe994bf8` + `3185ffa643` + `130a8a4522` with no merge; identical Java changes, `git merge-tree` with `main` reports no conflict; all gates rerun on `130a8a4522`; the review comment drops the merge sentence |
| CodeRabbit run 25 (head `130a8a4522`, 0.9.9, `--fresh`) | Unverified: could `dispatchTarget` merge an annotated private `Base.getId()` with a public `Child.getId()`? | — | Refuted by the code: `dispatchTargetOnce` returns private and static methods unchanged (`ReflectionUtils.java:708-709` on main), so they stay separate groups; shown to the author |
