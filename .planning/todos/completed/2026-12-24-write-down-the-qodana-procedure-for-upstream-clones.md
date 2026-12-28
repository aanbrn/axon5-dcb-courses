---
created: 2026-12-24T14:46:02.007Z
title: Write down the Qodana procedure for upstream clones
area: upstream
severity: minor
completed: 2026-12-28
status: completed
files:
  - .claude/skills/upstream-contribution/SKILL.md
  - docs/tooling.md
  - docs/upstream/0020-record-component-tag-resolved-twice.md
---

## Problem

ADR-0030 and `upstream-contribution` require a Qodana run for an upstream patch. The rule is the profile that the
upstream project commits and a planted probe that must be reported first. Nothing in the repository says how to run it.
The working command exists only in session scratch scripts.

On 2026-12-24 the answer to the review of AxonIQ/AxonFramework#5392 lost hours to improvised fixes. These were tried one
after another:

- the Maven wrapper;
- cache cleaning;
- the JDK table;
- `projectJDK`;
- an extra base commit.

None of them came from how Qodana had found the JDK on 2026-12-18. The author asked to stop improvising.

Facts found that day:

- The run that works mounts a scratch git worktree as the project. It holds the head plus one commit with the planted
  probe, an unused private method in a changed test. The run also mounts:
  - the clone's `.git` at the same path;
  - a persistent cache directory as `/data/cache`;
  - a results directory.
- It uses the image pinned in our `qodana.yaml` with these options:
  - `--profile-path /data/project/.idea/inspectionProfiles/Project_Default.xml`;
  - `--diff-start=<merge base>`;
  - `--print-problems`;
  - `--property=idea.headless.enable.statistics=false`;
  - `--user 501:20`.
- On the first run with an empty IDE cache, Qodana resolves the project JDK by itself ("Resolving missing SDKs",
  "Configuring SDK") and keeps it in the cache.
- Killing a run in the middle left the IDE cache in a state where the Maven import hung. The fix was to move the cache
  directories `263`, `config`, `idea` and `.idea` aside and keep `.m2`.
- Qodana 2026.3.1 RC hangs in "Project configuration" when the project uses the Maven 3.10.3 wrapper. It hangs in
  `QodanaReimportMavenProjects`, awaiting Maven import completion. This was bisected: `724ebe0656` passes with 3.10.2
  and hangs when only the wrapper is changed to 3.10.3. AxonIQ/AxonFramework `main` moved to 3.10.3 on 2026-12-24
  (`8f1497e83b`). The next upstream patch whose branch carries 3.10.3 will meet it.

## Solution

1. Place the procedure where ADR-0048 says a procedure for agents goes, probably the `upstream-contribution` skill with
   a pointer from `docs/tooling.md`, "Upstream pull request review". It holds the command, the probe commit, the cache,
   the rule never to kill a run mid-way, and the recovery. What only concerns AxonIQ, such as the limitation of step 3,
   goes to the `contribute-to-axoniq` skill.
2. Search the JetBrains Qodana tracker for the Maven 3.10.3 import hang. If nobody has reported it, decide with the
   author whether to report it, following ADR-0030.
3. Record the workaround in the same place as a known limitation: both scanned commits use the 3.10.2 wrapper. Add the
   condition that removes it, a Qodana image that imports a 3.10.3 project.

Done when the procedure lives at its owner and the scratch scripts are no longer the only copy. The hang must also be
either reported or recorded with its removal condition.

## Resolution

Quick task 261228-atk, 2026-12-28. The skill `upstream-contribution` holds the procedure in its section "Inspection of a
patch", and `contribute-to-axoniq` the workaround with Maven 3.10.2 in its block "Inspection". Both were run for
AxonIQ/AxonFramework#5338, and the run reported the planted probe. `docs/tooling.md` gets no pointer, because only an
agent runs the procedure (ADR-0048).

The hang needs no report of ours. JetBrains has it as IDEA-397101, fixed in IDEA 2026.3.2, and the skill names that
version as the condition that removes the workaround. The project met the hang a second time on 2026-12-28, because the
workaround stood only in UP-0020 and in this todo, and not where the run is prepared.
