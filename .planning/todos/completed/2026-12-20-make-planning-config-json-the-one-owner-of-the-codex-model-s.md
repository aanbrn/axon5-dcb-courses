---
created: 2026-12-20T12:00:00.000Z
title: Make .planning/config.json the one owner of the Codex model settings
area: tooling
severity: minor
files:
  - .planning/config.json:157
  - .planning/config.json:163
  - .claude/skills/independent-reviews/SKILL.md:36
  - .claude/skills/independent-reviews/SKILL.md:60
  - .claude/skills/independent-reviews/SKILL.md:101
  - docs/adr/0004-gsd-configuration.md:425
  - docs/adr/0004-gsd-configuration.md:441-449
  - docs/tooling.md:31
  - docs/tooling.md:649-653
completed: 2026-12-21
status: completed
---

## Problem

The Codex model, effort and context window are configured in `.planning/config.json` (keys `review.models.codex`,
`effort.codex`, `context_window_tokens.codex`, `:157`, `:163`), but the values are written in three more places, against
question 2 of ADR-0029:

- `.claude/skills/independent-reviews/SKILL.md:60` and `:101` "--model gpt-6.2-sol -c model_reasoning_effort=high"
  (admitted at `:36`);
- `docs/adr/0004-gsd-configuration.md:425`;
- `docs/tooling.md:649-653`, which also restates the lane limits of `docs/adr/0004-gsd-configuration.md:441-449` and
  names a CLI release ("codex-cli 0.177.4 refuses ...") on a page whose rule at `:31` is "Versions are never written in
  this document".

ADR-0029 audit T-08.

## Solution

The skill's commands read model and effort from the config with `jq` instead of literals; ADR-0004 names the keys, not
the values; the tooling page drops the limits paragraph, because ADR-0004 owns it.

Verification: run the skill's Codex command once with the values read from the config; `./gradlew checkGsdConfigPolicy`;
`mise x -- scripts/lint.sh`; `git grep -n gpt-6.2-sol` finds only `.planning/config.json` and records. Size S.

## Outcome

Done in quick task 261221-hto (2026-12-21). Both Codex commands of the skill read the model and the effort with
`gsd_run query config-get`, chosen over the `jq` of the Solution because the project runs every step that a GSD verb
covers through that verb. ADR-0004 names the `review` keys without their values and carries an update note. The limits
paragraph of the tooling page is gone: its CLI input limit moved into the window bullet of ADR-0004, and the page and
the orchestrate-gsd skill cite the ADR-0004 decision for the limits. Outside the records, the model value stays only in
`.planning/config.json` and in its policy copy `governance/gsd-config-policy.json`, which `checkGsdConfigPolicy`
compares with it, so the `git grep` of the Verification finds that copy by design. The plan and the summary are in
`.planning/quick/261221-hto-drop-the-back-mention-and-stale-cli-stamps-from-independent/`.
