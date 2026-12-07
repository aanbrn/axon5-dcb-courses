---
created: 2026-11-30T06:30:00.000Z
title: Merge Renovate lock file maintenance PR #20
area: tooling
severity: minor
files: []
completed: 2026-12-07
status: completed
---

## Problem

Renovate automerge is off for these PRs, so they are merged by hand. PR #19 (dev tools) was merged on 2026-11-25. PR #20, lock file maintenance, is still open; earlier it had every check green except `renovate/stability-days`.

## Solution

Check PR #20 (rebase by Renovate if needed), then merge it by hand once its required checks are green; if the phase branch runs long, merge main into the phase branch afterwards.
