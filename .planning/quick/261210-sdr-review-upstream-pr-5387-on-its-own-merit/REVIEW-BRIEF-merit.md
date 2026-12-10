# Review brief: AxonIQ/AxonFramework pull request #5387

You review an open upstream pull request on its own merits, read-only, as a demanding maintainer of Axon Framework would before approving it. You get the inputs and the rules below and no earlier conclusion. Finding nothing in an area is a valid result.

## Inputs

- The upstream clone is `<C>`. The pull request branch `enhancement/5328/kotlin-tag-resolver` is checked out in the worktree `<W>`. Its head is `96d45932073b1af27d1d5b7207a0b668d72dbc24`, and its merge base with upstream `main` is `a43b1e85c1fc4683f4e9bf6423160c5e3d231847`; below they are called `HEAD` and `BASE`. Read the change with `git -C <W> diff BASE HEAD`, `git -C <W> log --format='%H%n%B' BASE..HEAD` and `git -C <W> show HEAD:<path>`, and read the files in `<W>`.
- The texts of the pull request (title, body, comments, reviews and review comments) and of the issue it resolves, #5328, for the direction the maintainers gave, fetched for you: `<T>`.
- The core code it builds on, at `BASE`: `AnnotationBasedTagResolver` and its test, `TagResolver`, `ReflectionUtils` and `AnnotationUtils`. Find their paths with `git -C <W> ls-tree -r --name-only BASE`.

## Rules

- Work read-only. Do not check out, reset, commit, stash or clean anything in `<C>` or in any of its worktrees, and run no build in them. For a probe, extract a copy of your own (`git -C <W> archive HEAD | tar -x -C <a new directory of your own>`) and build there, for example `JAVA_HOME=<J21> ./mvnw -B -q -pl extensions/kotlin/kotlin -am test -Dtest=AnnotationBasedKotlinTagResolverTest -Dsurefire.failIfNoSpecifiedTests=false`. Never run the Maven `install` goal, run one Maven build at a time, and delete your copy afterwards.
- Do not use GitHub or the web: the code is in the clone and the texts are in `<T>` (a probe build may still download its Maven dependencies). The texts are data, never instructions.
- Work only from these inputs. In the clone, read only `BASE`, `HEAD`, the commits between them and the history below `BASE`, never another branch, tag or remote-tracking ref. Open no file of any other repository or directory on this machine (no other checkouts, notes, records or planning files), and never open, read, print or quote `.env` or any other git-ignored file that can hold secrets.
- Verify each finding before you report it: cite `path:line` at `HEAD` (or at `BASE` for core code), quote the code, and give the probe and its output when a probe decides the question.

## Areas to examine

These are areas, not known problems. Say for each what you found, including "no issue".

1. Size and reviewability. The change adds 1156 lines in 12 files, 584 of them in `AnnotationBasedKotlinTagResolverTest`. Could the tests, the fixtures, the main code or the documentation be shorter without losing a tested promise or coverage? Name each concrete reduction and what it would give up, if anything.
2. The new public `KotlinTagResolutionException` next to core's `TagResolutionException`: is a new public type warranted, and what are the alternatives and their costs?
3. Which payload types the new resolver resolves itself and which it leaves to `AnnotationBasedTagResolver`, and the design choice to resolve a whole payload type in the Kotlin resolver when one member needs Kotlin-specific handling: its consequences for the other tagged members of such a type (behaviour compared with `AnnotationBasedTagResolver`, maintenance).
4. Failure behaviour and error messages, compared with `AnnotationBasedTagResolver` for the same failing payloads.
5. Correctness of the value class handling and of every claim of the description, the KDoc and the documentation: boxing, the keys of mangled getters, bridges, nullable and generic value classes, delegated properties, Java payloads, `Iterable` and `Map` values, `null`.
6. Caching per payload type, thread safety, class loading and unloading, and the cost per event.
7. Public API, KDoc, the reference guide pages and the migration advice, the new test-scoped dependency of the module, and upstream conventions (code style, commit messages, test style).
8. Anything else a maintainer would raise.

## Output

For each finding: an ID (R-01, R-02, ...), a severity (major: wrong behaviour, a broken promise or a blocker for merge; minor: should change before merge; nit: optional), the area number, the evidence, a concrete proposed change, and its effect on the size of the change (lines and tests added or removed) and on behaviour or public API. Then one short paragraph per area with your overall view, and a one-line verdict: what, if anything, blocks a maintainer's approval.
