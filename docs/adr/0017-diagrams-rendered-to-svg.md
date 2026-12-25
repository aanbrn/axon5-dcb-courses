---
status: "accepted"
date: "2026-12-25"
decision-makers: ["repository author (decision D-36 of phase 03)"]
---

# ADR-0017: Documentation diagrams are rendered to stamped SVG with a pinned mermaid-cli and embedded through `<picture>`

## Context and Problem Statement

Event Modeling pages (DOC-05), and later C4, sequence and state diagrams, are diagrams as code. The Event Modeling
diagram type, Mermaid `eventmodeling`, needs Mermaid 11.15 or newer. GitHub and IntelliJ IDEA bundle an older Mermaid, so
a fenced `mermaid` block of that type does not render there, and GitHub also overlays a toolbar on every Mermaid block
that covers part of a wide diagram. The slice template of Phase 2 used such a block, and nobody ever checked that it
rendered; the first real page would have shown a code listing or an error instead of a diagram.

The pages are the public specification of the slices, so the diagram must look the same in the GitHub web view, in the IDE
preview and in the Docusaurus site of a later phase, in a light and in a dark colour scheme, and a diagram that no longer
matches its source must fail the build.

## Decision Drivers

- The diagram renders the same everywhere a page is read, with no dependence on the Mermaid version of the viewer.
- The renderer is pinned by tag and digest like every other container image, and Renovate keeps it current.
- The check that keeps the SVGs honest runs in `check` and CI, on every laptop and runner, so it must not need Docker.
- One pipeline serves every documentation diagram, not only slices.
- Light and dark colour schemes both read well.

## Considered Options

- Native fenced `mermaid` blocks.
- Rendered SVG, with a drift check that renders again and compares bytes.
- Rendered SVG that carries a stamp of its source and renderer, with a drift check that compares the stamp (chosen).
- PlantUML.

## Decision Outcome

Chosen option: "rendered SVG that carries a stamp of its source and renderer, with a drift check that compares the
stamp", because it is the only option that renders identically in every viewer and also keeps the drift check free of
Docker and of byte-identical rendering across processor architectures.

- The Mermaid source of a diagram lives in a `.mmd` file next to its page. `./gradlew renderDiagrams` renders every
  `docs/**/*.mmd` to `<name>-light.svg` and `<name>-dark.svg` with the official `mermaid-cli` image, pinned by tag and
  multi-architecture index digest in the version catalog (`image-mermaid-cli`) and tracked by Renovate. The task is
  cacheable. Both variants come from one read of the source.
- The first line of every SVG is a stamp comment holding the SHA-256 of the source, the image reference and the SHA-256
  of the SVG bytes after that line. Both SVGs are committed.
- A page embeds the dark variant in a `<picture>` element with a `prefers-color-scheme: dark` source, the light variant
  as the `<img>` with alt text, and a "Source" link to the `.mmd` file. No page relies on the built-in Mermaid rendering of
  GitHub or the IDE. `docs/templates/event-model-slice.md` is fixed accordingly and says so.
- `./gradlew checkDiagrams` is part of `check` and compares facts, not rendered bytes: it fails, naming the file and the
  reason, when a source changed, an SVG was edited by hand, a variant is missing, the image in the catalog changed, an
  SVG has no source or an SVG has no stamp.

### Consequences

- Good, because a diagram renders the same in the GitHub web view, in the IDE and on a site, in both colour schemes.
- Good, because `checkDiagrams` needs neither Docker nor identical output across architectures, so it cannot fail on a
  laptop for a reason that has nothing to do with the diagram.
- Good, because one pipeline serves every later diagram: a new `.mmd` file is rendered and checked without a build
  change.
- Bad, because rendering needs Docker, so a contributor who edits a diagram needs a Docker-compatible engine. Only
  `renderDiagrams` needs it; reading, checking and building do not.
- Bad, because generated SVGs are committed and show up in a pull request as large single-line diffs. The stamp makes a
  stale or hand-edited file visible, and the source link points a reviewer to the `.mmd` that matters.
- Bad, because the rendering of a diagram can differ in details between processor architectures. The runs on arm64 were
  byte-identical to each other (research of phase 03), and the stamp design does not require cross-architecture identity,
  so a render on one architecture is never reported as drift on another. The cost is that a committed SVG reflects the
  architecture of whoever rendered it last.

### Confirmation

`checkDiagrams` runs in `check` and in the required CI jobs that run `build`. `DiagramsFunctionalTest` (build-logic
`functionalTest` suite) pins every failure reason of the check and the arguments of the render with a fake `docker`
script, so no test needs Docker. Revisit the decision when GitHub renders Mermaid 11.15 or newer without an overlapping
toolbar over the diagram, and the IDE preview does too: native blocks then render everywhere, and the pipeline can shrink
to a plain Mermaid block with no SVG, no stamp and no image to pin.

## Pros and Cons of the Options

### Native fenced `mermaid` blocks

- Good, because there is nothing to render, commit or pin, and the diagram is diffable text.
- Bad, because GitHub and IntelliJ IDEA bundle a Mermaid older than 11.15, so `eventmodeling` does not render there.
- Bad, because GitHub overlays a toolbar on the block, and no colour scheme control exists.

### Rendered SVG, with a drift check that renders again and compares bytes

- Good, because any difference between source and committed file is caught, whatever caused it.
- Bad, because the check needs Docker in `check`, so every contributor and every job that runs `check` needs a container
  engine.
- Bad, because it requires the renderer to be byte-identical across architectures, which is not proven for an arm64
  laptop against an amd64 runner. A pin of the platform to amd64 would remove the variance and slow every laptop down by
  emulation.

### Rendered SVG that carries a stamp of its source and renderer (chosen)

- Good, because the check compares a source hash, an image reference and a content hash, which is Docker-free and
  architecture-independent.
- Good, because a hand-edited SVG fails the content hash, so the file cannot silently drift from what the renderer made.
- Bad, because the check proves that the SVG was rendered from this source by this image, not that rendering it again
  gives the same bytes. A renderer that behaves differently under the same image reference is outside what it can see; the
  image is pinned by digest for that reason.

### PlantUML

- Good, because it is mature and renders to SVG without Mermaid.
- Bad, because it has no Event Modeling diagram type, so the swimlane notation with time frames would be drawn by hand.
- Bad, because it needs a Java renderer or a server of its own next to the Mermaid used for the other diagrams of the
  documentation, which adds a second toolchain to pin and check.

## More Information

- `RenderDiagrams`, `CheckDiagrams`, `DiagramStamp` and `DiagramVariant` in
  `build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/diagrams/` implement the decision.
- `docs/event-model/register-student.md` is the first page that follows the fixed template.
- The renderer is a container image but not a Compose image, so it is excluded from `compose/versions.env`
  (`ComposeVersions.NON_COMPOSE_IMAGES`).
- Updated on 2026-12-25 (quick task 261225-kyb): no decision changed. The KDoc of `RenderDiagrams`, `CheckDiagrams` and
  `DiagramStamp` no longer repeats the reasons of this record.
