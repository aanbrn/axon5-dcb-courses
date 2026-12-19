# Vendored skill: dynamic-consistency-boundaries

`SKILL.md` and `references/` are a byte for byte copy of the upstream skill and are never edited here. This README is
the project's provenance record and not part of the upstream skill. Claude Code loads the skill as a project skill, and
GSD maps it to agents through `agent_skills` (ADR-0004).

## Source

- Repository: https://github.com/AxonIQ/AxonFramework
- Path: `.claude/skills/dynamic-consistency-boundaries`
- Commit: `f521585912e2915d086158f62e1e6e2c351ae39b` of 2026-06-16
- Licence: Apache-2.0 (the repository's `LICENSE.txt`; the text is in `LICENSES/Apache-2.0.txt`, and `REUSE.toml` and
  `NOTICE` record it)
- Approval: by the repository author on 2026-11-25 (ADR-0014, Vendored skill)

## Why vendored

AxonIQ does not publish the skill in its marketplace `AxonIQ/agent-skills`. Once a marketplace publishes it, a plugin
pinned by commit replaces this directory and the copy is deleted (ADR-0014).

## Version caveat

The skill is written against the framework's main branch (5.5.0-SNAPSHOT at the pinned commit), while the project takes its
Axon Framework version from the `axon` key of `gradle/libs.versions.toml`. Where it disagrees with the `spike-findings-axon5-dcb-courses`
skill or an ADR, those win. Paths such as `examples/university-java/` refer to the Axon Framework repository.

## Verify

The blob ids that this command prints for every file but this README:

```shell
git ls-files -s -- .claude/skills/dynamic-consistency-boundaries
```

equal those of the pinned commit on GitHub:

```shell
gh api 'repos/AxonIQ/AxonFramework/git/trees/f521585912e2915d086158f62e1e6e2c351ae39b:.claude/skills/dynamic-consistency-boundaries?recursive=1' --jq '.tree[] | select(.type == "blob") | [.sha, .path] | @tsv'
```

## Update

No Renovate manager tracks this skill, and ADR-0014 gives the reasons in the bullet Updates of its section Vendored
skill. To update the copy, ask Claude Code to check the DCB skill for a new upstream commit. Claude Code follows the
steps of the update-dependencies skill, which also says when to check, shows you the upstream change and waits for your
approval of the new commit in the pull request.
