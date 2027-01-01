---
name: independent-reviews
description: How the author's agent runs the independent reviews of a text or patch that GSD does not review, the fact pass of a fresh Claude agent, the Codex second opinion and the cold reader pass of both. Use it when an upstream issue, comment, forum post or pull request draft, an upstream patch or a decision document that puts options to the author is reviewed before the author sees it, when choosing the model of the fresh review agent, and when listing the findings of these reviews.
---

# Independent reviews

This skill holds the steps and commands of the reviews that a text or patch gets before the author sees it, when GSD
does not review it: a fact pass by a fresh Claude agent, a second opinion by Codex, and a cold reader pass by both. The
rules of these reviews stay with their owners, which this skill cites and does not restate:

- ADR-0030 (part Reviews) owns the decision that an upstream text or patch gets these reviews and that none replaces
  another.
- ADR-0044 owns how a finding counts, by its meaning, and says that the author alone confirms that a text is clear.
- ADR-0055 owns the decision to pin the Codex model and effort, and the approval of what goes to OpenAI.
- The `writing-for-readers` skill owns the brief, the reader line and the triage of the reader pass (section "Reader
  pass in the reviews").
- `docs/tooling.md`, section "Reviews", owns the setup of the Codex CLI.

When the Codex CLI is missing or not signed in, stop and ask the author to set it up as that section says.

## The reviewers

The fresh agent runs on Claude Opus by default: its fact passes are Agent calls with `model: "opus"`, and its reader
passes run `claude -p` with `--model opus` (the commands are under "Reader pass"). It runs on Claude Fable (`fable`)
only when the author asks for it.

The default comes from the review stage of UP-0035 (quick task 261214-ad2, 2026-12-14), where the fresh-agent passes ran
on Fable: each fact pass took about 130,000 to 180,000 tokens, there were three rounds, and together they hit the usage
limits too hard. The independence of the reviews does not suffer, because the second view comes from Codex, a model of
another family (ADR-0055). On those reviews Fable found the design-level problems and Codex found the task-level cases
that Fable missed, so Opus and Codex stay the independent pair at a lower cost.

This skill is the one place that names the model of the fresh agent, so a change of the model is made here. Codex runs
with the model and the reasoning effort that `review.models.codex` and `review.effort.codex` of `.planning/config.json`
pin (ADR-0055). The commands below read both from there, so a change of those keys needs no edit here.

## Fact pass

The fresh agent of ADR-0030 (part Reviews, bullet Fresh agent) checks the facts of an upstream text or patch, and a
decision document for the author gets the same pass on the same terms. Dispatch it as an Agent call with the model of
"The reviewers", and have it answer the review questions of ADR-0029 (Confirmation) about each whole artifact under
review. It gets the text, or a diff together with the path of every file that the diff creates or changes, so that it
reads each one whole, and the issue, but no earlier conclusions, and it verifies its findings with probes. Its findings
go into the summary of the task that applies the reviews, next to those of the other passes.

The brief of the fact pass, and of the Codex request, for an upstream issue draft asks the reviewer to check the facts,
to cut what a user who hit the problem would not write, and to add only what counts under ADR-0044. The brief quotes the
two sentences of that ADR (bullet Findings judged by their meaning) that say when a finding counts and what stays in the
record. Reason: on 2026-12-11 two review rounds whose brief asked for evidence turned the issue draft of UP-0031 into a
source analysis.

For a pull request description, a comment or an answer to a review, and for what a patch writes into the files, its
documentation included, both briefs also hold what the skill of the project says about how people write there, and the
examples that it links, quoted as data. They ask the reviewer to quote each place that does not fit them and to say what
would, to judge whether a text of the documentation stands in the right place, and to name each choice that neither the
skill, an example nor a rule of the project supports. Reason: no brief asked for it when the texts for
detekt/detekt#9993 were reviewed (UP-0035).

How the findings of this pass count is decided by ADR-0044.

## Codex second opinion

Run it in this repository's checkout, a linked worktree included, because it reads the model and the effort from
`.planning/config.json` with `gsd_run`. When `gsd_run` is not on `PATH`, define it with the resolver in
`.claude/gsd-core/references/gsd-run-resolver.md`.

```bash
REVIEW_DIR=$(mktemp -d)
CODEX_MODEL=$(gsd_run query config-get review.models.codex --raw)
CODEX_EFFORT=$(gsd_run query config-get review.effort.codex --raw)
# write the request to "$REVIEW_DIR/prompt.md"
codex exec --sandbox read-only --ephemeral --model "${CODEX_MODEL:?}" -c "model_reasoning_effort=${CODEX_EFFORT:?}" \
  --cd <directory> --output-last-message "$REVIEW_DIR/review.md" - <"$REVIEW_DIR/prompt.md"
```

`--sandbox read-only` confines the commands that Codex runs, `--ephemeral` keeps no session files on disk, `--cd` sets
the working directory (this repository's root for a draft, the upstream clone for a patch), `--output-last-message`
writes the review to a file, and `-` reads the request from standard input. `--model` and `-c model_reasoning_effort`
get the values of the GSD lane from `review.models.codex` and `review.effort.codex`, and `:?` stops the command when a
value comes back empty, as `config-get` returns it outside a GSD project. Pass no option that widens or bypasses the
sandbox, the approvals or the project trust.

The request holds:

- the draft, or for a patch the merge base to diff against and the pull request text;
- the instruction to verify every claim against the code and the record, to cite `path:line` and to rate each finding
  HIGH, MEDIUM or LOW;
- for an upstream issue draft, the brief of the fact pass above;
- for a pull request description, a comment, an answer to a review or a patch, the material and the questions that the
  fact pass above names for these texts;
- the instruction to answer the review questions of ADR-0029 (Confirmation) about each whole artifact that the draft or
  the patch creates or changes, with the absolute path of
  `docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md` in this repository's checkout, which the
  read-only sandbox can read from any directory;
- the sentence "Write the review in English: it is stored as a file of a repository.";
- the sentence "Never open, read, print or quote `.env` or any other git-ignored file that can hold secrets."

The instruction and both sentences are needed, because a run in an upstream clone does not see this repository's
`AGENTS.md`. Triage follows ADR-0030 (a finding is fixed or answered with a reason) and ADR-0044 (a finding counts by
its meaning). List the findings next to the fresh-agent findings in the summary of the task that applies the reviews.
The author sees the draft only after both reviews (ADR-0030).

## Reader pass

Besides the fact check, every text that these reviews cover gets a separate run of the fresh agent and of Codex that
reads it cold as its target reader. The `writing-for-readers` skill, section "Reader pass in the reviews", holds the
request (the brief and the reader line) and the triage rule. These are the commands:

```bash
REVIEW_DIR=$(mktemp -d); EMPTY=$(mktemp -d)
CODEX_MODEL=$(gsd_run query config-get review.models.codex --raw)
CODEX_EFFORT=$(gsd_run query config-get review.effort.codex --raw)
git -C "$EMPTY" init -q
# write the request to "$REVIEW_DIR/reader-prompt.md", and the Codex request (the same text plus the two sentences that
# every Codex request carries) to "$REVIEW_DIR/reader-prompt-codex.md"
(cd "$EMPTY" && claude -p --safe-mode --tools "" --no-session-persistence --model opus \
  "$(cat "$REVIEW_DIR/reader-prompt.md")" </dev/null) >"$REVIEW_DIR/reader-claude.md"
codex exec --sandbox read-only --ephemeral --model "${CODEX_MODEL:?}" -c "model_reasoning_effort=${CODEX_EFFORT:?}" \
  --cd "$EMPTY" --output-last-message "$REVIEW_DIR/reader-codex.md" - <"$REVIEW_DIR/reader-prompt-codex.md"
```

Run them in this repository's checkout, as the command above. The fresh agent runs in print mode, with no tools, in
safe mode (so no `CLAUDE.md`, skills, plugins, hooks or MCP servers), without session persistence and in an empty
working directory. Codex gets an empty directory that `git init` makes a repository, so the repository under review is
out of its reach and no option that bypasses a check is needed. Judge the findings of both passes by their meaning
(ADR-0044) and list the reader-pass findings next to the fact-pass findings. The author alone confirms the clarity of a
text (ADR-0044).
