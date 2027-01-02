---
status: "accepted"
date: "2027-01-02"
decision-makers: ["repository author"]
---

# ADR-0038: The contracts carry framework annotations as metadata only

## Context and Problem Statement

The contracts modules that ADR-0009 lays out hold the messages that every service and the BFF share. A message describes
itself to the frameworks with annotations: Axon reads the name, version and tags of a message from them, and Jackson
reads from an annotation which case of a sealed command result it is. The question is how much framework a contracts
module may carry.

## Decision Drivers

- The contracts are shared by every service and by the BFF, so a framework in them would reach every consumer.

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

### Consequences

- Good, because a consumer receives annotations and nothing else from the contracts, so no service inherits Axon or
  Jackson through them.
- Bad, because the rule is looser than the strictest reading of "no framework in the contracts". The invariant is that
  the contracts carry no framework at runtime, and the test classpath does not reach a consumer. Test scope is allowed
  for any Axon or Jackson library in a contracts build script, which is broader than the one package a test needs today:
  the kernel's vector test reads the TypeID YAML vectors with `tools.jackson.dataformat.yaml`.

### Confirmation

- `ContractsArchitectureTest` in `:backend-rules` checks the import rules and the allowed configurations in the
  contracts build scripts. `check` runs it with every other suite.

## Pros and Cons of the Options

### `compileOnly` annotations

- Good, because the contracts carry names, versions and tags as metadata and no framework at runtime.
- Bad, because the contracts compile against the framework, so a rule is needed to keep any other import out.
- Pure Kotlin contracts would register names and tags in the services, away from the types they describe. Deciding by spike
  was not needed: the spikes confirmed that the annotations work as metadata (spike 002).

## More Information

- Until 2026-12-16 this decision was part of ADR-0009, which keeps the repository layout and the project naming. Quick
  task 261216-doc moved it here because it changes for dependency-policy reasons, not layout reasons (ADR-0029, rule 1);
  it supersedes that part of ADR-0009, the rules are stated in their current form and no decision changed.
- Decisions: D-04 and D-44 of Phase 2. Requirement: INFRA-02.
- The author accepted the looser scope of the contracts rules (imports banned in `src/main` only, test-scope
  declarations allowed) on 2026-11-23, when the Konsist suite of plan 02-11 was reviewed.
- Tighten the test-scope allowance if a contracts module ever needs a test library beyond the one the vector test uses.
- Updated on 2027-01-02 (quick task 270102-hno): no decision changed. The KDoc of `ContractsArchitectureTest` cites this
  record and no longer repeats it, so the clause that named its wording is gone.
