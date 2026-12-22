---
name: write-codebase-map
description: How a document of the codebase map is written in this repository, by starting from the committed document, keeping the lines that others rely on and citing the owner of a rule instead of restating it. Use it when a gsd-codebase-mapper writes or updates a map document in /gsd-map-codebase, when a map document is edited by hand, and when the diff of a regenerated map is checked.
---

# Write the codebase map

Follow this skill for every document of the codebase map, the `.planning/codebase/` directory that
`/gsd-map-codebase` writes. It tells a mapper, and anyone who edits the map by hand, how to write a document so that it
describes this repository and states no rule that another artifact owns.

## Why

- Discuss-phase, the planner and the executors read the map as their picture of the code (ADR-0004, mapper decision).
- Three documents, the conventions, the stack and the architecture document, are the sources of generated sections of
  `.claude/CLAUDE.md`, which every session reads (ADR-0028).
- The map is regenerated at the start of every phase (ADR-0004).
- A mapper writes each document from its template. It reads neither the committed document nor the owners of the rules,
  so a regeneration brought back copies of rules that other artifacts own and dropped the lines that were routed by hand.
  A copy drifts when its owner changes (ADR-0029, rule 2).

## 1. Start from the committed document

Before you write a document, read its committed version from git at `HEAD`. The Refresh choice of `/gsd-map-codebase`
deletes the directory before the mappers run, so the working tree has nothing to read.

Carry over every line that the code still bears out:

- the lines that cite an owner;
- the rules that the map owns, because no other artifact states them;
- the lines that another artifact points to. A `git grep` for the `.planning/codebase/` path outside `.planning/` finds
  them.

Change a line where the code changed, add what is new, and drop only what the code no longer bears out.

## 2. Cite, do not restate

A line that touches a rule which another artifact owns names the rule's title, the owner's ID and the check that
enforces it where one exists. It keeps what only this repository can say: classes, files, checks and line references. It
drops the body of the rule: its conditions, exceptions, steps and reasons (ADR-0029, rule 2).

Put the citation on the first line of its bullet, because the generator copies only that line into the generated
sections (ADR-0028). A rule that no other artifact states belongs to the map and stays as written.

## 3. Find the owner

Search a key phrase of the rule with `git grep` in `docs/adr/`, `docs/`, `.planning/PROJECT.md`, the project skills and
the hand-written part of `.claude/CLAUDE.md`. When an ADR says that a rule moved, cite where it is now.

## 4. Lists of project skills

A list of the repository's project skills is a mention, so cite ADR-0043, which owns which skills the repository holds,
and list none (ADR-0029, choosing the direction of a link). A line that uses a rule a skill owns cites that skill like
any other owner.

## 5. Name the owner of a version or a value

Name the owner of a version instead of the number: its catalog key in `gradle/libs.versions.toml`, or the file that
pins it (INFRA-09), such as `.java-version`, `gradle/wrapper/gradle-wrapper.properties`, `governance/gsd-version`,
`qodana.yaml` or the action pin of a workflow. Name the file and the setting that own any other value instead of
copying it, such as a coverage bound, the allowed licences or the ADRs that exist. A copied value goes stale with the
next change of its owner (ADR-0029, rule 2). A release that an upstream record or an ADR is about, such as the release
that fixed a defect, is cited by the record's ID. A quoted code comment stays word for word, its numbers included.
A concern in `CONCERNS.md` may state the value that it analyses, with the file and setting that own it, because the
concern is about that value, and each map refresh judges the concern again; a measurement such as a line count or a
timing stays as measured.
