---
status: "accepted"
date: "2026-12-16"
decision-makers:
  [
    "repository author (decision of 2026-12-02, recorded in ADR-0003 by quick task 261202-9ls, moved by quick task 261216-dob, 2026-12-16)",
  ]
---

# ADR-0037: The main ruleset binds administrators and requires no approval

## Context and Problem Statement

`main` is protected by the `main` ruleset. It is declared in `.github/rulesets/main.json`, applied with the settings
script (GH-06), and it requires a pull request, squash merging, linear history and the two required contexts,
`ci-success` and `governance-success`. The repository has one maintainer, who opens and merges every pull request.

Until 2026-12-02 the ruleset declared one bypass actor, the repository admin role (`RepositoryRole` 5, bypass mode
`pull_request`). An administrator could therefore merge a pull request whose required contexts had failed or never
reported. OpenSSF Scorecard's Branch-Protection check (code-scanning alert #1, score 4) warned about five settings: the
rules did not apply to administrators, stale review dismissal was off, and no approval, code-owner review or approval of
the last push was required.

The question is which bypass and review settings the ruleset declares.

## Decision Drivers

- Nobody merges a pull request whose required contexts failed or never reported, administrators included.
- The one maintainer can still merge every pull request.
- A Scorecard warning is answered where one maintainer can answer it.

## Considered Options

- The admin role keeps its pull-request bypass, versus no bypass actor (chosen).
- A required approval with code-owner review and approval of the most recent push, as tier 2 of the Branch-Protection
  check asks, versus no required approval of any kind (chosen).
- Approvals that stay valid after a new push, versus stale approvals dismissed on push (chosen).

## Decision Outcome

Chosen option: "no bypass actor, stale approvals dismissed on push and no required approval of any kind", because
nobody, administrators included, merges past a failed or missing required context, and the one maintainer can still
merge every pull request.

`.github/rulesets/main.json` declares three settings:

- `bypass_actors` is an empty list, so the rules and both required contexts apply to administrators too.
- `required_approving_review_count` is 0, and `require_code_owner_review` and `require_last_push_approval` are false.
  GitHub does not accept an author's approval of their own pull request, and with no bypass any required approval would
  block every pull request of the one maintainer.
- `dismiss_stale_reviews_on_push` is true. It changes no merge while no approval is required, and takes effect once
  approvals are.

A change of these settings is a change of that file. It takes effect when the author applies it with
`scripts/apply-github-settings.sh --apply --only ruleset` after the merge; until then the Settings drift workflow
reports the difference.

### Consequences

- Good, because `ci-success` and `governance-success` bind everyone, administrators included
  ([ADR-0001](0001-workflow-permissions-and-required-checks.md) owns the two required contexts).
- Bad, because a required context that cannot pass could be worked around only by an administrator editing the ruleset
  for the time being, and the project never bypasses a required check, so that edit is no way to merge. Every
  `pull_request` workflow runs from the pull request's own tree
  ([ADR-0003](0003-governance-gate-trust-boundary.md)), so a pull request that repairs a broken workflow or gate script
  runs the repaired version and can turn its own contexts green. An outage of an outside service is waited out.
- Bad, because the Branch-Protection score stays 4 and alert #1 stays open and is not dismissed. The decision answers
  two of its five warnings, administrators and stale review dismissal. Scorecard scores its tiers in order and counts a
  tier only when every earlier tier is fully met
  ([Branch-Protection](https://github.com/ossf/scorecard/blob/main/docs/checks.md#branch-protection)). Tier 2 asks for
  at least one required approval and for approval of the most recent push, which a single maintainer cannot give, and
  both settings this decision changed belong to tier 5.

### Confirmation

- `.github/rulesets/main.json` declares the settings.
- `scripts/test-apply-github-settings.sh`, which the shell-tests step of `scripts/lint.sh` runs in the Lint job, proves
  that a bypass actor on the live ruleset, a live ruleset without the `bypass_actors` field and switched-off stale
  review dismissal are each reported as drift.
- The Settings drift workflow compares the live ruleset with the declared one every Monday and on every push to `main`
  that touches the ruleset or the settings script.

## More Information

- The requirement GH-06 listed a bypass for administrators until this decision.
- The author decided these settings on 2026-12-02 (quick task 261202-9ls). ADR-0003 recorded them until quick task
  261216-dob moved them here on 2026-12-16, so that each ADR has one reason to change (ADR-0029). This ADR supersedes
  that part of ADR-0003.
- Revisit when a second person gets merge rights. A required approval, code-owner review and approval of the most recent
  push then become meaningful, and they are what raises the Branch-Protection score.
