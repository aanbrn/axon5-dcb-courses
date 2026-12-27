---
status: "accepted"
date: "2026-12-27"
decision-makers:
  [
    "repository author (D-12 of phase 01)",
    "repository author (decision of 2026-12-26 on the updates of Renovate itself, recorded by quick task 261226-14i)",
    "repository author (decision of 2026-12-27 on the patch updates of mise itself, recorded by quick task 261227-87b)",
  ]
---

# ADR-0050: Routine Renovate updates cost little review and CI time

## Context and Problem Statement

From 2026-12-16 to 2026-12-25, 30 merged pull requests of this repository moved the version of `npm:renovate` in
`mise.toml`, up to six in a day, and 25 of them were for this tool alone. Each one ran CI, and 13 were minor updates,
which waited for a person. Yet the tool only checks `renovate.json5`: it validates the file in the Lint job and on a
developer machine, and proves a change of it in local dry runs. The hosted Renovate, which opens the pull requests, does
not use it.

Such an update is routine: when it breaks something, a required check fails, so reading it first gains little. D-12 of
phase 01 already let three kinds of routine updates merge themselves, the patch updates of `npm:renovate` among them.

The question is how much review time and CI time a routine update may cost.

## Considered Options

- As before: a minor update of `npm:renovate` waits for a review, and every new version runs CI when it arrives.
- No review for a minor update of `npm:renovate`, and a schedule for the tool inside the group "dev tools".
- No review for a minor update of `npm:renovate`, and a branch of its own with one window a night (chosen).
- For mise itself: a review of every update, as before, versus no review for a patch update (chosen).

## Decision Outcome

Chosen option: "no review for a minor update of `npm:renovate`, and a branch of its own with one window a night",
because the required Lint job fails when a release breaks the validator, and because one window takes in the releases of
the whole day.

For mise itself, the chosen option is "no review for a patch update", because every required job that uses mise installs
exactly the version in `min_version`, so its checks run on the new release.

**Review time.** Five kinds of updates are routine and merge themselves once the required checks pass:

- digest updates of GitHub Actions (D-12);
- patch updates of the tools in `mise.toml` (D-12);
- patch updates of mise itself, the `min_version` of the same file;
- patch updates of the formatting and analysis tools (D-12);
- minor updates of `npm:renovate`.

Every other update waits for a person, a major update of `npm:renovate` included. The MCP servers are mise tools and
still wait ([ADR-0014](0014-claude-code-skills-and-mcp-servers.md)), and so does every security pull request
([ADR-0045](0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md)).

mise [numbers its releases by date](https://mise.jdx.dev/contributing.html), `YYYY.M.PATCH`, so a patch update stays
within one month. The first release of a month is a minor update and the first of a year a major one, so both wait for a
person, with the one exception that Consequences names.

**CI time.** Renovate opens, updates and rebases the pull requests of `npm:renovate`, major updates included, only from
18:00 to 22:59 UTC and on a branch of their own:

- The hosted Renovate looks at an active repository
  [at least every four hours](https://docs.renovatebot.com/mend-hosted/job-scheduling/), so a window of five hours holds
  at least one run.
- Renovate takes the schedule of a branch from one of its updates. Inside the group "dev tools" the window would hold
  back the other tools or have no effect, so this tool has a branch of its own.
- The window does not hold back a security pull request, and the cooldown of
  [ADR-0046](0046-seven-day-renovate-cooldown-and-its-exceptions.md) stays as it is.

### Consequences

- Good, because a minor update of Renovate needs no person as long as it changes nothing but versions.
- Bad, because a minor update that changes the dependencies in the lock file of the tool, not only their versions, still
  waits for the `governance-approved` label
  ([ADR-0041](0041-scope-of-the-governed-list-and-of-the-renovate-exemption.md)).
- Good, because a patch update of mise needs no person: eight were merged by hand from 2026-12-17 to 2026-12-26, and
  none of their CI runs failed.
- Bad, because `min_version` rises without notice, and an older local mise then runs no tool of the repository until it
  is upgraded by hand. The cooldown of ADR-0046 softens this: `min_version` names a release that is at least seven days
  old, so an upgrade to the newest release is enough for the next seven days.
- Bad, because a minor update of mise can still merge without a person: when the first release of a month passes the
  cooldown while a patch update is open, Renovate puts it on the same pull request, which is already set to merge. The
  required checks run on it too, which makes this acceptable. The minor updates of the other mise tools have the same
  exposure.
- Good, because at most four pull requests of `npm:renovate` a night, by the release times of December 2026, replace up
  to six a day.
- Bad, because a pull request of `npm:renovate` that is still open when `main` moves outside the window waits for the
  next night, or for a person who requests the rebase: the `main` ruleset requires an up-to-date branch.

### Confirmation

- The `renovate` step of `scripts/lint.sh` validates `renovate.json5`. It does not check which updates merge themselves,
  so the package rules and the list above change together.
- On 2026-12-26 the pinned Renovate 45.43.1 resolved the package rules before and after the change for every dependency
  of the repository and every update type: only the branches of `npm:renovate` changed, and its security branch did not.
  The plan of quick task 261226-14i holds the script.
- On 2026-12-27 the pinned Renovate 45.44.0 repeated the comparison for the change on mise itself: only its patch
  updates changed. The plan of quick task 261227-87b holds the script.

## More Information

- D-12 stood only in the planning documents of phase 01 and in comments of `renovate.json5`. This record takes it over
  and adds the decision on `npm:renovate`.
- Updated on 2026-12-27 (quick task 261227-87b): the author decided on 2026-12-27 that the patch updates of mise itself
  merge themselves. The list names `mise.toml` for the tools too, as the package rule now does, which changes no update.
- Revisit when a minor update of Renovate or a patch update of mise breaks something that the required checks do not
  catch, or when the releases of Renovate become rare enough for the group "dev tools".
