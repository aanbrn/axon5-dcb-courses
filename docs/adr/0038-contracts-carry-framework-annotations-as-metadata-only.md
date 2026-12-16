---
status: "accepted"
date: "2026-12-16"
decision-makers: ["repository author"]
---

# ADR-0038: The contracts carry framework annotations as metadata only

## Context and Problem Statement

The contracts modules that ADR-0009 lays out hold the messages that every service and the BFF share. A message describes
itself to the frameworks with annotations: Axon reads the name, version and tags of a message from them, and Jackson
reads from one which case of a sealed command result it is. The question is how much framework a contracts module may
carry.

## Considered Options

- Framework annotations as `compileOnly` metadata in the contracts (chosen), versus pure Kotlin contracts with names and
  tags registered in the services, versus deciding by spike.

## Decision Outcome

Chosen option: "framework annotations as `compileOnly` metadata in the contracts", because a message keeps its name,
version and tags on its own type while the contracts carry no framework at runtime.

- **Metadata only (D-04, D-44).** The contracts may carry Axon and Jackson annotations, with the libraries as
  `compileOnly` dependencies, so a contracts module has no framework at runtime. `ContractsArchitectureTest` enforces it
  with this scope: Spring is banned in every source set, while Axon and Jackson imports are banned in `src/main` only,
  restricted to the annotation packages. A contracts build script may declare an Axon or Jackson library as
  `compileOnly`, `testImplementation` or `testRuntimeOnly`, never as `implementation`, `api` or `runtimeOnly`.

### Confirmation

- `ContractsArchitectureTest` in `:architecture-rules` checks the import rules and the allowed configurations in the
  contracts build scripts. `check` runs it with every other suite.

## Pros and Cons of the Options

### `compileOnly` annotations

- Good, because the contracts carry names, versions and tags as metadata and no framework at runtime.
- Bad, because the contracts compile against the framework, so a rule is needed to keep any other import out.
- Pure Kotlin contracts would register names and tags in the services, away from the types they describe. Deciding by spike
  was not needed: the spikes confirmed that the annotations work as metadata (spike 002).
