<!--
Skeleton for an upstream issue, written for the maintainers of the product, who do not know this repository. Fill it
into the "Upstream issue draft" section of the record in docs/upstream/ and publish it only after the author has
approved it (UPS-03). It must contain no tokens, local paths with user names, e-mail addresses or other private data.
A forum draft is posted as ADR-0013 prescribes under "Publication (UPS-03)", never filled in one automated action.
Before drafting, search the project's issues, pull requests, discussions and forum for an existing report, and record the
search in the Prior reports section of the record; link an existing report and add to it instead of opening a duplicate.
An independent fresh agent reviews the draft before the author sees it, Codex gives a second opinion in addition
(docs/tooling.md, section "Reviews"; ADR-0013, amendment of 2026-12-10), and the posted text ends with the AI-assistance
footer, as ADR-0013 prescribes under "Publication (UPS-03)". Both reviewers are asked to check the facts, to cut what a
user who hit the problem would not write, and to add only what makes the meaning fuller or clearer for the reader, never
analysis or evidence chains, which stay in the record.
The text reads as a user who hit the problem would write it: the command or API, what happened, what was expected, the
steps and the output, and at most one pointer to the likely place. The analysis stays in the record (ADR-0013, amendment
of 2026-12-11). The scenario is verified end to end through the public API in the default configuration, and the entry
point a user takes is checked in the code. When the upstream project has an issue form, its layout wins and the
scenario opens its first free-text field.
-->

# <short summary of the defect>

## Where a user hits this

<a few sentences: the application, the public API or command the user calls, the setup, and what the user sees>

## Environment and versions

- Product and version: <for example Axon Framework 5.4.2>
- Related products and versions: <for example Axon Server 2026.1.8>
- JDK, operating system and build tool: <for example Temurin 25, Linux, Gradle 9.9.2>

## Steps to reproduce

1. <the first step>
2. <the next step>

When the steps need code, add the smallest code here, or a link to a minimal public repository, with nothing specific to
this project.

## Expected behavior

What should happen, with a link to the documentation that says so when there is one.

## Actual behavior

What happens instead: the output, with the exact error message or stack trace excerpt.

## Likely place

Optional. At most one pointer, such as one permalink, to where the defect probably sits, and one optional sentence that
offers to send a fix. The design of the fix stays in the record.
