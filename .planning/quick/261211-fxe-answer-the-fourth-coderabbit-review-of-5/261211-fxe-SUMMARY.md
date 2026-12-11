---
quick_id: 261211-fxe
status: complete
---

# Quick task 261211-fxe: summary

The answer to the fourth CodeRabbit review of AxonIQ/AxonFramework#5387 (review 6292889598, inline comment 4883082462,
and the follow-up 4883107110 in thread 4881477590) is prepared, reviewed and recorded in UP-0004, and the end of
open-gsd/gsd-core#7075 is recorded in UP-0024. Nothing was pushed or posted: publication waits for the author's
approval and is recorded through `/gsd-fast`.

## Task 1: the fix

- Live state read with GET only; #5387 unchanged since the author's posts, only the bot wrote. Path: continue. The 18
  synced paths are equal at `BASE` and live upstream `main`.
- Verification against `AnnotationBasedTagResolver` at `BASE` and the earlier probe: a wrapped `Iterable` and a
  wrapped `Map` with an explicit key were tagged per item or entry value under the key of a single value; a wrapped
  `Map` without a key used its entry keys, also through a getter or function; the Kotlin resolver tags the
  `toString()` of the value class.
- One `[#5328]` commit `8619ea95a4` on `f2ec1bb865` replaces line 105 of the Kotlin event sourcing page by three lines.
  Line 102 stays (decision with `AnnotationBasedTagResolver.java:122`, `:180-184`, `:187-193`). Resolver and tests
  unchanged.
- Gates green on the final tree; local CodeRabbit runs 22 to 24 without new findings.

## Task 2: texts and reviews

- Two reply drafts (threads 4883082462 and 4881477590); no body edit, because the body's migration bullet stays true.
- Fresh round 1: major 0, minor 3, nit 1, all fixed. Codex: four HIGH findings; two fixed (key wording, no tag count
  because `@EventTag` is `@Repeatable`), two answered without change (published lines 99-102 outside both comments,
  exotic cases outside the contract). Confirming round 2 at the author's request: major 0, minor 0, nit 3, all fixed.
- The commit was folded twice (`dbaee55391`, `b3623817ba`, `8619ea95a4`), each time gated and reviewed by CodeRabbit.

## Task 3: records

- Search right before the texts: nothing changed upstream.
- UP-0004: search paragraph, runs 22 to 24, subsection on the fourth review with the replies verbatim and the
  publication plan.
- UP-0024: approval and merge of #7075 (merge commit `691826ea50`), #7039 closed, #7158 and #7159, the self-test update
  of the orchestrating session after the author's approval, figures from the `output_excerpt` snapshot
  `gsd7075-output-excerpt.txt`; status stays `reported` until a GSD release contains the fix.

## Verification

`261211-fxe-VERIFICATION.md`: passed, 7 of 7 must-haves; all 30 automated verify lines, `checkUpstreamRecords
spotlessCheck` and `scripts/lint.sh` pass.

## Open points for the author's approval

- The guide lines refine the wording the author accepted (176 columns as one line, missing the explicit-key `Map`, not
  answering the getter follow-up); the final lines are in UP-0004.
- Line 102 kept, with its evidence; the second reply in thread 4881477590 states it and can be dropped.
- Codex findings F-03 and F-04 are answered without change under the boundary rule.
- New facts beyond the task description in UP-0024: #7159 merged at 05:35:10Z and closed #7158; the checks on
  `b8c1be17a4` failed too.

## Publication plan

Read #5387 again right before and stop on a new head, a maintainer response or a new CodeRabbit review; push
`8619ea95a4` as a fast-forward from `f2ec1bb865` without a force-push and check the head; post the reply in thread
4883082462, then the one in thread 4881477590, with paragraphs joined into one line and the words checked; read both
back; no command to CodeRabbit and no review request; record the publication through `/gsd-fast`.
