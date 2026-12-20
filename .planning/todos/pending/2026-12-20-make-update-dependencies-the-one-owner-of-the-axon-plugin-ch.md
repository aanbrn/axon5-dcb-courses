---
created: 2026-12-20T12:00:00.000Z
title: Make update-dependencies the one owner of the Axon plugin checksum steps
area: ci
severity: minor
files:
  - .claude/skills/update-dependencies/SKILL.md:119-122
  - .qodana/axon-plugin.properties:8-10
---

## Problem

The steps to update the checksum of the Axon Framework IntelliJ plugin are owned by
`.claude/skills/update-dependencies/SKILL.md:119-122`, and copied into the pin file
`.qodana/axon-plugin.properties:8-10`. This breaks question 2 of ADR-0029. ADR-0029 audit T-61.

## Solution

Keep the facts (version, checksum, source) in the pin file and drop the steps.

Verification: `scripts/qodana.sh` still verifies the plugin; `mise x -- scripts/lint.sh`. The pin file is never exempt
from the governance label: the pull request needs it. Size S.
