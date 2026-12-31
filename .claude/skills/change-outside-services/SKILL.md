---
name: change-outside-services
description: How the session changes GitHub or a third-party service on the author's behalf, with the exact read-only dry-run delta in a blocking decision first, the approved change applied by the session with secret values typed only by the author, and a read-only check afterwards. Use it before changing a GitHub setting, an issue, a comment or a pull request from outside the repository, or anything on a third-party service, and when a plan or task holds such a change.
---

# Change GitHub or a third-party service

Follow this skill whenever the session changes something outside this repository on the author's behalf.

- Present the exact read-only dry-run delta of the change in a blocking decision.
- After the author approves, apply the approved change yourself. The author types only secret values, at a prompt or
  piped from their generator, and you never print or store them.
- Then verify read-only and record each item as done, or as `orchestrate-gsd` ("External waits") says when it waits on
  an outside event.
- Reason: plan 01-14; author decision of 2026-12-14.
- A script that manages the settings of a platform takes the shape of `scripts/github-settings.sh`: the desired state is
  committed JSON, the default mode only reads, and only the apply mode writes, then reads again and fails while a
  difference remains. Its test puts a fake client first on `PATH` and proves that the reading modes only read.
