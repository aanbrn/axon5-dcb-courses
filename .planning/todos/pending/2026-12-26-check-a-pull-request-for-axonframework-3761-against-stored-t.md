---
created: 2026-12-26T08:03:09.000Z
title: Check a pull request for AxonFramework 3761 against stored tags
area: upstream
severity: minor
files:
  - docs/upstream/0004-tag-resolver-value-classes.md
  - "upstream AxonIQ/AxonFramework: modelling/src/main/java/org/axonframework/modelling/annotation/AnnotationBasedEntityIdResolver.java"
---

## Problem

Once AxonIQ/AxonFramework#3761 makes `@TargetEntityId` support Kotlin value classes, an entity can miss the events it has
stored, and a duplicate command is accepted. UP-0004 holds the results behind this, the draft of a comment and why it was
not posted (section "Comment on AxonIQ/AxonFramework#3761 that was not posted").

Condition that brings this back: AxonIQ/AxonFramework#3761 has a pull request, or a maintainer has started a design for
it.

## Solution

1. Run the probe before any comment, on the code of the pull request, or on an emulation of the design. Store an event
   with the tag that core writes today, then send the command for the same id again. Do it for an id with the `toString()`
   that Kotlin generates, one whose `toString()` returns the value and one that adds a prefix, with the tag resolver of
   core and with the one of AxonIQ/AxonFramework#5387.
2. Record the result in UP-0004.
3. Only when an entity misses its stored events, prepare a comment from the draft with the `upstream-contribution` skill.
   The author approves it before it is posted.
4. Complete this todo and drop its row in the table "Waits on outside people" of the work plan.
