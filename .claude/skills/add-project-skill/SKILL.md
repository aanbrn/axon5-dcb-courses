---
name: add-project-skill
description: The steps of adding a project skill to the repository, from the author's admission through the .gitignore exception and the ADR-0043 entry to the regenerated .claude/CLAUDE.md. Use it whenever a task adds a project skill, whether a knowledge reconciliation routes a procedure to a new skill or any other task needs one.
---

# Add a project skill

ADR-0043 decides where a project skill lives and on what terms the author admits one. This skill holds the steps that
carry that decision out, and a task that adds a project skill carries out all of them in one change.

1. A project skill exists only by the author's decision, which ADR-0043 records in its section The rule. Ask for it
   before you write the skill, unless the task already carries it, as the approved table of a knowledge reconciliation
   does.
2. Name the skill without the `gsd-` prefix, because the GSD installer prunes entries with that prefix.
3. Write the description as one plain line, because the GSD generator mangles a folded one (UP-0024).
4. Change these places together: the exception of the skill in `.gitignore`, next to those of the other project skills
   and in their form, which ADR-0043 makes the one list of the tracked skills and the `claude-tracking` step of
   `scripts/lint.sh` checks; and ADR-0043, its admitted skills and a dated note under More Information.
5. Decide which GSD agents load the skill, because a new skill reaches an agent only through `agent_skills` (ADR-0004).
   Judge by what each agent does and name no agent out of habit. Then take one of two ways. Map the skill in
   `agent_skills` of `.planning/config.json` and in the same key of `governance/gsd-config-policy.json`, and give the
   reason in the agent table of ADR-0004. Or list the skill in `governance/unmapped-skills.txt` under the reason that no
   agent loads it. Both files are governed paths, so the pull request needs the `governance-approved` label, and the
   `skill-mapping` step of `scripts/lint.sh` fails until the skill is mapped or listed.
6. Answer the four review questions of ADR-0029, section Confirmation, about the new skill as a whole before it is
   committed.
7. Regenerate the whole `.claude/CLAUDE.md` with one plain `node .claude/gsd-core/bin/gsd-tools.cjs generate-claude-md`
   run and commit it. The `claude-md` step of `scripts/lint.sh` fails on any difference between the file and the
   generator's output, so the Project Skills table and the other generated sections come from one run, and the embed
   summaries of the generator are lossy (UP-0023).
