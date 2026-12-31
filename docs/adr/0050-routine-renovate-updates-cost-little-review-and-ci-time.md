---
status: "accepted"
date: "2026-12-31"
decision-makers:
  [
    "repository author (D-12 of phase 01)",
    "repository author (decision of 2026-12-01 on the rebases, recorded by quick task 261230-8si)",
    "repository author (decision of 2026-12-26 on the updates of Renovate itself, recorded by quick task 261226-14i)",
    "repository author (decision of 2026-12-27 on the patch updates of mise itself, recorded by quick task 261227-87b)",
    "repository author (agreement of 2026-12-31 that an update with a check by hand waits for a person, quick task 261231-j7n)",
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

The merge of an update costs CI time as well. The `main` ruleset requires an up-to-date branch, so by default Renovate
rebases every open pull request of its own whenever `main` moves, and each rebase runs every CI job again. On
2026-12-01, when the build-logic TestKit suite took about 14 minutes of such a run, these runs filled the queue ahead of
the project's own pull requests.

The question is how much review time and CI time a routine update may cost, its merge included.

## Considered Options

- As before: a minor update of `npm:renovate` waits for a review, and every new version runs CI when it arrives.
- No review for a minor update of `npm:renovate`, and a schedule for the tool inside the group "dev tools".
- No review for a minor update of `npm:renovate`, and a branch of its own with one window a night (chosen).
- For mise itself: a review of every update, as before, versus no review for a patch update (chosen).
- For an update that another ADR asks somebody to check by hand: it merges itself like the rest of its kind, as before,
  versus it waits for a person (chosen).
- For the open pull requests of Renovate when `main` moves: a rebase of all of them, its default, versus a rebase only
  on a conflict for those that wait for a person (chosen).

## Decision Outcome

Chosen option: "no review for a minor update of `npm:renovate`, and a branch of its own with one window a night",
because the required Lint job fails when a release breaks the validator, and because one window takes in the releases of
the whole day.

For mise itself, the chosen option is "no review for a patch update", because every required job that uses mise installs
exactly the version in `min_version`, so its checks run on the new release.

For an update with a check by hand, the chosen option is "it waits for a person", because nobody reads a pull request
that merges itself. detekt 2.0.0-alpha.8 merged itself on 2026-12-18, nine minutes after its pull request was opened,
and the check that ADR-0035 asks for ran only on 2026-12-31.

For the open pull requests, the chosen option is "a rebase only on a conflict for those that wait for a person", because
only an automatic merge needs a branch that is always up to date.

**Review time.** Five kinds of updates are routine and merge themselves once the required checks pass:

- digest updates of GitHub Actions (D-12);
- patch updates of the tools in `mise.toml` (D-12);
- patch updates of mise itself, the `min_version` of the same file;
- patch updates of the formatting and analysis tools (D-12), detekt excepted;
- minor updates of `npm:renovate`.

Every other update waits for a person, a major update of `npm:renovate` included, and so does every security pull
request ([ADR-0045](0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md)).

An update merges itself only when no ADR asks for a check by hand on it. Three dependencies wait for this reason,
although their kind is in the list: detekt ([ADR-0035](0035-detekt-rule-set-and-stale-suppression-gate.md)) and the two
MCP servers, which are mise tools ([ADR-0014](0014-claude-code-skills-and-mcp-servers.md)). detekt has a group of its
own, and so have the two servers together. In a group with other tools, such an update would hold them back, or it would
merge unread when it joins a pull request that is already set to merge.

mise [numbers its releases by date](https://mise.jdx.dev/contributing.html), `YYYY.M.PATCH`, so a patch update stays
within one month. The first release of a month is a minor update and the first of a year a major one, so both wait for a
person, with the one exception that Consequences names.

**CI time of the `npm:renovate` updates.** Renovate opens, updates and rebases their pull requests, major updates
included, only from 18:00 to 22:59 UTC and on a branch of their own:

- The hosted Renovate looks at an active repository
  [at least every four hours](https://docs.renovatebot.com/mend-hosted/job-scheduling/), so a window of five hours holds
  at least one run.
- Renovate takes the schedule of a branch from one of its updates. Inside the group "dev tools" the window would hold
  back the other tools or have no effect, so this tool has a branch of its own.
- The window does not hold back a security pull request, and the cooldown of
  [ADR-0046](0046-seven-day-renovate-cooldown-and-its-exceptions.md) stays as it is.

**CI time when `main` moves.** Renovate rebases a pull request that waits for a person, a security pull request
included, only when it conflicts with `main` (`rebaseWhen: "conflicted"`):

- A pull request that merges itself keeps the default, `auto`, and is rebased whenever it falls behind, because platform
  automerge merges only an up-to-date branch. The window above still holds for `npm:renovate`.
- A group pull request that is opened with both an update that merges itself and one that waits for a person does not
  merge itself, and it is rebased like its first update. One that is already set to merge stays set when an update that
  waits joins it, because Renovate 45.44.5 has no step that switches the automatic merge off.
- `prHourlyLimit` and `prConcurrentLimit` stay at the defaults of Renovate, because neither limits rebases: the first
  limits how fast pull requests are created, the second how many are open. `commitHourlyLimit` also limits
  the automatic rebases, though not a requested one or a security pull request, and is the next step if CI still queues.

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
- Good, because a new version of detekt now waits for a person, who can run its check first.
- Bad, because every new version of detekt now needs a person, and the two groups add pull requests.
- Good, because at most four pull requests of `npm:renovate` a night, by the release times of December 2026, replace up
  to six a day.
- Good, because a merge to `main` no longer runs CI again for most open Renovate pull requests that wait for a person.
  The exceptions are one that conflicts and a group whose first update merges itself.
- Bad, because a pull request that waits for a person usually sits behind `main`, with checks that ran on an older base,
  so it has to be rebased before its merge.
- Bad, because a pull request of `npm:renovate` that is still open when `main` moves outside the window waits for the
  next night, or for a person who requests the rebase: the `main` ruleset requires an up-to-date branch.

### Confirmation

- The `renovate` step of `scripts/lint.sh` validates `renovate.json5`. It does not check which updates merge themselves
  or when a pull request is rebased, so the package rules and the text above change together.
- On 2026-12-01 a local lookup with the pinned Renovate 44.259.1 gave `conflicted` to the updates that wait for a person
  and left `auto` on the one that merges itself. The summary of quick task 261201-vdf holds the run.
- On 2026-12-26 the pinned Renovate 45.43.1 resolved the package rules before and after the change for every dependency
  of the repository and every update type: only the branches of `npm:renovate` changed, and its security branch did not.
  The plan of quick task 261226-14i holds the script.
- On 2026-12-27 the pinned Renovate 45.44.0 repeated the comparison for the change on mise itself: only its patch
  updates changed. The plan of quick task 261227-87b holds the script.
- On 2026-12-31 the pinned Renovate 45.44.5 repeated it for detekt and the MCP servers: only their updates changed. The
  plan of quick task 261231-j7n holds the script.
- No script can check that every update with a check by hand waits, because the triggers of the ADRs are prose. The ADR
  template reminds the writer of a trigger, and the `update-dependencies` skill searches the triggers for each update
  that a person merges. On 2026-12-31 the plan of quick task 261231-j7n compared every kind in the list with the
  triggers of that day: only detekt and the MCP servers broke the rule. A digest update of a GitHub action stays in the
  list, although triggers name the workflows, because each action is pinned to an exact release.

## More Information

- D-12 stood only in the planning documents of phase 01 and in comments of `renovate.json5`. This record takes it over
  and adds the decision on `npm:renovate`.
- Updated on 2026-12-27 (quick task 261227-87b): the author decided on 2026-12-27 that the patch updates of mise itself
  merge themselves. The list names `mise.toml` for the tools too, as the package rule now does, which changes no update.
- Updated on 2026-12-30 (quick task 261230-8si): no decision changed. The rebase rule of quick task 261201-vdf stood in
  the Notes of `docs/tooling.md`, in a comment of `renovate.json5` and in a row of `.planning/PROJECT.md`, and no record
  owned it. It stands here and not in [ADR-0046](0046-seven-day-renovate-cooldown-and-its-exceptions.md), which decides
  how old an update has to be and holds the settings of Renovate that follow from that: the rule limits the CI time of
  an update, and it depends on the list of updates that merge themselves.
- Updated on 2026-12-31 (quick task 261231-j7n): the agent recommended the rule for updates with a check by hand, and
  the author agreed. The advisory of [ADR-0031](0031-dependency-update-advisory-for-upstream-workarounds.md) could not
  catch the update of detekt: it names upstream records and not the triggers of ADRs, and it stops no merge.
- Revisit when a minor update of Renovate or a patch update of mise breaks something that the required checks do not
  catch, or when the releases of Renovate become rare enough for the group "dev tools".
