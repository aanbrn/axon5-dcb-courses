---
status: "proposed"
date: "YYYY-MM-DD"
decision-makers: ["<name>"]
consulted: []
informed: []
---

<!--
Template for an architecture decision record in docs/adr/. It follows MADR 4.0.0 (https://adr.github.io/madr/). Copy it
to docs/adr/NNNN-<slug>.md (four digits, numbered from 0001 without gaps, lowercase slug), replace every placeholder
and delete this comment. `./gradlew checkAdrs` validates the result.

Front matter: keep the flat shape above, with double-quoted strings. `checkAdrs` reads it with the parser that it shares
with `checkUpstreamRecords` (`FrontMatter` in build-logic, ADR-0013) and fails on any line outside that parser's subset.
`status`, `date` and `decision-makers` are required; `consulted` and `informed` are optional.
- status: one of proposed, accepted, rejected, deprecated, or `superseded by ADR-NNNN`, where that ADR exists.
- date: YYYY-MM-DD, the day the decision was last updated. An update note under More Information and a new date go
  together. `scripts/adr/check-coming-from-aggregates.sh` leaves this line out when it compares the front matter with a
  base commit.
- decision-makers: who made the decision, for example the repository author and the decision identifier.

Title: `# ADR-NNNN: <short title>` carries the file's number.

Required sections: Context and Problem Statement, Considered Options and Decision Outcome. Decision Drivers, Pros and
Cons of the Options and More Information are optional, so a small decision can stay small: name the problem, list the
options that were actually weighed, in the discussion, the research or a spike (the chosen one included), and no option
that no source weighed, and state the outcome with its consequences. Keep Decision Drivers when the choice is a
trade-off between named forces, Pros and Cons of the Options when the options need a closer comparison, and More
Information for evidence, links and the criteria that make you revisit the decision.

Coming from aggregates: add this level-3 subsection when the decision departs from what an aggregate-based design would
do, and leave it out when an aggregate design would decide the same way, as for most tooling and infrastructure
decisions. Then the Context has neither `### Coming from aggregates` nor `### In this project`. When the subsection is
there, it is the first part of Context and Problem Statement, and the heading `### In this project` follows it and holds
the rest of the Context. It is written for a developer who knows Axon Framework 4 aggregates (one aggregate per entity,
one stream each, version conflicts, sagas) and has not met DCB terms such as tag, criteria, consistency marker, append
condition, sourcing or consistency boundary. It takes two to four short paragraphs and tells one concrete moment of the
courses domain: how an aggregate design models it, what visibly goes wrong, and what the DCB design does. Every DCB term
is avoided or explained in plain words where it appears. It reads on its own: it cites no decision, upstream, gap or ADR
identifier and points to no other section of the ADR. When DCB adds a cost that an aggregate design does not have, show
that cost the same way: the moment, what aggregates give for free, and what DCB has to add. Aggregates are not a
Considered Option, because the project excludes them. The ADR tells its scenario in words; diagrams, code and the
comparison across scenarios belong to the documentation (DOC-07, DOC-08).
`scripts/adr/check-coming-from-aggregates.sh <ADR file>`, run from the repository root, checks the placement, the room
and that the subsection reads on its own. The author alone confirms that the subsection is clear for its reader by
reading it before the ADR is accepted (ADR-0044).

Confirmation says how compliance with the decision is checked (a test, a Gradle check, a review duty). Put the
criteria for revisiting the decision there or under More Information. When the evidence is still a spike or a manual run
and no test checks the decision yet, Confirmation says so and names the check that is to follow. A bound that the
decision derives (a limit, a count, a timeout) has the values measured against it beside its derivation, in the
Decision Outcome or under More Information, so a reader sees the margin.

A criterion can ask for a check by hand when a dependency gets a new version. An update of that dependency must then not
merge itself (ADR-0050): when the list there covers it, change the list and `renovate.json5` too. Write the criterion
with the word "revisit" and the name of the dependency, so that a search finds it.
-->

# ADR-NNNN: <short title of the problem and its solution>

## Context and Problem Statement

### Coming from aggregates

<only for a decision that departs from aggregate practice: the moment, how an aggregate design models it, what goes
wrong and what DCB does; delete this subsection and the heading In this project otherwise>

### In this project

What forces the decision: the situation, the problem in two or three sentences, and the constraints that apply.

## Decision Drivers

- <a force or requirement that shapes the choice>

## Considered Options

- <the first option>
- <the second option>

## Decision Outcome

Chosen option: "<option>", because <the reason, ideally tied to the decision drivers>.

### Consequences

- Good, because <a positive consequence>.
- Bad, because <a negative consequence or a residual risk>.

### Confirmation

How the decision is verified, for example a test, a Gradle check or a review rule.

## Pros and Cons of the Options

### <the first option>

- Good, because <an argument>.
- Bad, because <an argument>.

### <the second option>

- Good, because <an argument>.
- Bad, because <an argument>.

## More Information

Evidence, links and the criteria under which this decision should be revisited.
