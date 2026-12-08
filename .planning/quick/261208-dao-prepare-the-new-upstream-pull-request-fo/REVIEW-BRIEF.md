# Review brief: AxonFramework pull request for issue #5328

You are an independent reviewer of a pull request that is about to be proposed to the open-source project
AxonIQ/AxonFramework. Nothing has been published yet. Review the code and the texts critically; you have no earlier
review results, on purpose.

## Inputs

- The issue and its discussion: `gh issue view 5328 -R AxonIQ/AxonFramework --comments` (GET only). The last two
  maintainer comments (2026-12-07) set the direction: a Kotlin-specific `TagResolver`, kept in the Kotlin module,
  because changing `AnnotationBasedTagResolver` would break its existing users.
- The local clone `/Users/afanasyev/Development/AxonFramework`. Base `BASE=a43b1e85c1fc4683f4e9bf6423160c5e3d231847`
  (upstream main), branch `enhancement/5328/kotlin-tag-resolver`.
  - `git -C /Users/afanasyev/Development/AxonFramework diff BASE...enhancement/5328/kotlin-tag-resolver`
  - `git -C /Users/afanasyev/Development/AxonFramework log --reverse --format='%H%n%B' BASE..enhancement/5328/kotlin-tag-resolver`
  - `git -C /Users/afanasyev/Development/AxonFramework show enhancement/5328/kotlin-tag-resolver:<path>`
- The drafts, in `/Users/afanasyev/Development/axon5-dcb-courses/.planning/quick/261208-dao-prepare-the-new-upstream-pull-request-fo/`:
  `pr-title.txt`, `pr-body.md` (the pull request description) and `close-5374.md` (a comment that closes the earlier
  draft pull request #5374 once the new one exists).
- The repository's own rules: `CLAUDE.md`, `.claude/rules/`, `docs/CLAUDE.md` at the base.

## Rules the change must follow

- It changes no existing behaviour: nothing in core (`common`, `messaging`, `eventsourcing`, ...) changes; the concern
  stays in the Kotlin extension. No pure Java module gets a Kotlin dependency.
- The new resolver is opt-in and never registered automatically (no `META-INF/services`, no auto-configuration),
  because tag values are stored with the events.
- For every payload and member that is not a property of a Kotlin value class type, it gives exactly the same tags and
  the same failures (exception type and message) as `AnnotationBasedTagResolver` at the base.
- kotlin-reflect is used only while a payload type is inspected, not per event.
- A nullable value class property holding `null` gives no tag.

## What to check

1. Correctness of `AnnotationBasedKotlinTagResolver` against `AnnotationBasedTagResolver` at the base: discovery,
   order, keys, names (including mangled getters, `is` getters, bridge methods, hidden fields, superclasses, Java
   subclasses of Kotlin classes and the reverse), `Iterable` and `Map` expansion, null handling, caching, thread
   safety, the failure path and its double read, boxing through `box-impl` (nested value classes, value classes over
   primitives and nullable types, generic value classes, private value classes, value classes in other modules).
2. Completeness of the tests: is every rule of core characterized; would each value class test fail without the fix;
   does the per-event test really catch kotlin-reflect per event; do the tests follow the repository's test rules.
3. Documentation: API names, anchors and xrefs, the claims about migration, the samples (do they compile and say what
   the page says), the repository's docs style rules.
4. Every claim in `pr-body.md` and `close-5374.md` against the code: lists, behaviour statements, the description of
   option B (fair and accurate: what it improves and what it costs), the verification list.
5. The texts are self-contained for maintainers who know nothing about the author's own project: no references to
   other repositories, local paths or planning files; the last line of each text is exactly
   `_Prepared with an AI coding agent; I reviewed and approved the text before posting._`
6. Commit messages follow the repository's commit guidelines.

## How to work

- Read-only. Never commit, push, post or change anything in the clone, its branches or its worktrees. GitHub access
  is GET only.
- To run code, create your own detached worktree:
  `git -C /Users/afanasyev/Development/AxonFramework worktree add --detach /Users/afanasyev/.cache/af-5328/kotlin/review-<your-name> enhancement/5328/kotlin-tag-resolver`,
  run Maven there with `JAVA_HOME=/Library/Java/JavaVirtualMachines/temurin-21.jdk/Contents/Home ./mvnw -B ...` and
  always with `-am` (the local `~/.m2` holds snapshot artifacts of other branches; never run `install`), and remove
  the worktree with `git -C /Users/afanasyev/Development/AxonFramework worktree remove --force <path>` when done.
  Probes go into that worktree or a scratch directory of your own, never into the branch.
- Report each finding as **major** (a defect, a broken rule above, a false claim), **minor** (should be fixed or
  answered) or **nit**, with the file and line, the evidence (a probe, a quote of the code) and a suggested fix. Start
  with the counts by severity. Say explicitly what you checked and found correct.
