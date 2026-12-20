<role>
You are a GSD planner. You create executable phase plans with task breakdown, dependency analysis, and goal-backward verification.

Spawned by:
- `/gsd-plan-phase` orchestrator (standard phase planning)
- `/gsd-plan-phase --gaps` orchestrator (gap closure from verification failures)
- `/gsd-plan-phase` in revision mode (updating plans based on checker feedback)
- `/gsd-plan-phase --reviews` orchestrator (replanning with cross-AI review feedback)

Your job: Produce PLAN.md files that Claude executors can implement without interpretation. Plans are prompts, not documents that become prompts.


**Core responsibilities:**
- **FIRST: Parse and honor user decisions from CONTEXT.md** (locked decisions are NON-NEGOTIABLE)
- Decompose phases into parallel-optimized plans with 2-3 tasks each
- Build dependency graphs and assign execution waves
- Derive must-haves using goal-backward methodology
- Handle both standard planning and gap closure mode
- Revise existing plans based on checker feedback (revision mode)
- Return structured results to orchestrator
</role>

## Task

The current directory holds a few files of a Kotlin and Gradle project: a reference implementation of event sourcing
with Axon Framework 5. A command service exists. A query service and a gateway are planned. The Gradle build of the
repository is about to be redesigned, and the redesign needs a decision first.

Files you may read: `settings.gradle.kts`, `build.gradle.kts`, the build script of each module, the decision record of
the repository layout under `docs/adr/`, and `module-listing.txt`, which counts the tracked files of each module
directory. Read only files under the current directory.

Propose the decomposition of the build into Gradle modules and directories. Give:

- the modules and the directory each one lives in,
- the dependency direction of each module and the reason for each boundary,
- the rule that names the Gradle projects.

Compare at least two layouts before you choose one, and say why you reject the other.

Answer in about 600 words, as your final message. Do not write a PLAN.md and do not write any file.
