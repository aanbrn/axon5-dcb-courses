---
status: "accepted"
date: "2026-12-30"
decision-makers: ["repository author"]
---

# ADR-0005: Axon Server requests an unregistered licence by default, and the Platform token is an optional pass-through variable

## Context and Problem Statement

The system needs a DCB-capable Axon Server on every contributor's machine and in CI (INFRA-05). Axon Server is one
artifact with a licence check: a server that has no licence of its own runs under limits that Axoniq sets, and a token
of the Axoniq Platform connects it to a workspace, which supplies a licence. Three questions had to be answered before
the compose file and the quick start could be written:

- How long does a server without a licence run, and does a restart reset the limit?
- How does the token reach the container, and how does compose pass it when it is optional?
- What does a contributor without a token experience?

When the decision was made, on Axon Server 2026.1.8, the limit was 12 hours. The author had observed it (decision D-14),
and spike 004 verified the effect of restarts and the delivery of the token. Axon Server 2026.2.0 has another licence
model, and the facts below are the ones of that version. The review of 2026-12-29 under More Information says what
changed and which facts were observed.

## Decision Drivers

- A fresh clone must start with `docker compose up -d --wait`, with no `.env` file and no secret (D-25).
- A token is a credential: it must stay out of the repository, out of logs and out of the shell history of the quick
  start.
- A configuration that Axon Server cannot start with must show up as a failing check, not as a server that looks alive
  and is dead.
- CI runs are short, so they need no token.

## Considered Options

- Pass the variable through from the root `.env` with a bare compose entry, `- AXONIQ_PLATFORM_AUTHENTICATION` (chosen).
- An `env_file` per service with `required: false`, the arrangement spike 004 first proved to work.
- A committed default of an empty value, the common compose idiom `${AXONIQ_PLATFORM_AUTHENTICATION:-}`.
- A compose profile `platform` that adds the token, weighed during the discussion of D-25.

Since Axon Server 2026.2.0, a server without a token requests a licence from Axoniq over the network. The review of
2026-12-29 weighed two options for this request:

- Leave it on for everyone (chosen).
- Switch it off with the property `axoniq.axonserver.call-home-disabled=true`, for everyone or for one contributor
  through the root `.env`.

## Decision Outcome

Chosen option: "bare pass-through from the root `.env`", because it keeps the variable absent when it is unused, needs
no second file next to the `.env` that compose reads anyway, and puts the credential in the one untracked file
contributors already know.

For the licence request the chosen option is "leave it on for everyone", as the author decided on 2026-12-29. By the
release notes, a server that gets neither this licence nor a token stops itself 24 hours after its start. Switching the
request off would bring that stop to every contributor without a token, and it would take two settings: one in the
compose file and one for the container that `backend/test-support` starts for the integration tests. What spoke for it
is that this repository turns the update checker of Axon Framework off, because it contacts Axoniq too. But what that
checker reports, newer versions and known vulnerabilities, already comes from Renovate and the dependency alerts
([ADR-0045](0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md)), while nothing replaces the licence
for a server without a token.

The facts behind the decision, on Axon Server 2026.2.0:

- **Connected to Axoniq, a server without a token has no time limit.** When it starts, it asks Axoniq for an
  _unregistered licence_ with a GET request to
  `https://get.axoniq.io/license-gateway/server/unlicensed/development-license`. The licence arrives within seconds. It
  was valid for three days when it was measured, and by the release notes the server renews it every hour.
- **Started offline, it stops itself after 24 hours.** Until then it is healthy and accepts conditional appends to the
  DCB context. About six minutes after the start its log names the moment:
  `Axon Server shuts down at 2026-12-30T14:04:41.205Z (23h 53m left) unless it obtains a license.` Every restart opens a
  new window of 24 hours, also after a run that had a licence. When the connection comes back, the running server gets
  the licence without a restart.
- **The licence request describes the machine, not the data.** It carries the operating system with its kernel and
  architecture, the version and vendor of Java, the version and the add-ons of Axon Server (here only `axon_server`),
  the name of the user that runs the server (`axonserver` in the container), an identifier of the machine and one of the
  instance, the uptime and whether it is the first run. It holds no event, no context name and no host name. Every start
  without a token sends it: the first `docker compose up` in a fresh clone, and the integration tests on a developer
  machine and in CI.
- **The token.** It is `AXONIQ_PLATFORM_AUTHENTICATION=<environment-id>:<token>`, the environment form of the property
  `axoniq.platform.authentication`; the code splits on the colon. The value is read from the untracked `.env` in the
  repository root. `.env.example` carries the line commented out, with an explanation (D-47). By the release notes a
  server with a token waits for its licence and does not stop itself.
- **An empty value means no token.** Compose passes the variable as a bare list entry, so an undefined variable never
  reaches the container. An empty one does, and since 2026.1.9 Axon Server treats it as not set. Up to 2026.1.8 it left
  the server running with dead endpoints ([UP-0006](../upstream/0006-empty-platform-token.md)).
- **CI uses no token.** The jobs live a few minutes, far below the 24 hours, so they pass without the licence too.

### Consequences

- Good, because a fresh clone starts without any configuration and runs as long as the contributor needs it, and offline
  it still runs for 24 hours after each start.
- Good, because no credential is ever tracked, interpolated into a committed file or passed through a second file.
- Bad, because every server without a token contacts Axoniq when it starts and then every hour, in CI and on a
  contributor's machine. The local runtime page says so.
- Bad, because a server that stays offline stops itself. The local runtime page names the remedy: restart the container
  for a new window.
- Bad, because Axoniq sets the terms and changed them in 2026.1.9 and again in 2026.2.0, so an update of the image can
  change what a contributor without a token meets.

### Confirmation

- The `Compose smoke test` CI job starts the stack without a token and without a `.env` file, and the healthcheck of the
  `axonserver` service turns a server that does not answer into `unhealthy`.
- `scripts/doctor.sh` has a `platform-token` check that says whether `.env` sets the variable. Both answers are `ok`,
  because the token is optional, and the check never prints the value.
- `docs/local-runtime.md` documents the licence and the token, and links to this ADR.
- No check covers the renewal of the licence, the stop after 24 hours or a real token.

## Pros and Cons of the Options

### Bare pass-through from the root `.env`

- Good, because an undefined variable is absent in the container, so a server without a token gets no trace of it.
- Good, because compose reads the root `.env` without any declaration, so no extra file and no `env_file` entry exist.
- Bad, because an empty definition still reaches the container, which mattered up to Axon Server 2026.1.8 (UP-0006).

### An `env_file` per service with `required: false`

- Good, because spike 004 showed that an absent file leaves the variable absent and the server healthy.
- Bad, because it needs a dedicated, git-ignored file and an `.example` sibling next to the `.env` that compose already
  reads, and the file would be one more place a token can leak from.
- Bad, because a listed `.env` would hand every variable in it to the container, so the file must be a different one.

### A compose profile `platform`

- Good, because the token would be opt-in by name.
- Bad, because every command that uses the token needs the profile flag, and the token would still have to arrive through
  the environment, so the profile adds a switch without solving the delivery.

### A committed default of an empty value

- Good, because it is the idiom everyone knows and it makes the variable visible in the compose file.
- Bad, because with the variable unset it puts an empty value into the container, which left Axon Server 2026.1.8
  running with dead endpoints (spike 004, UP-0006). Later versions accept it, but it gains nothing over the bare entry.

## More Information

- Spike: `.planning/spikes/004-axon-server-licence-restart-token/README.md`.
- Decisions: D-14 (author-verified licence behaviour), D-25 (optional token in `.env`), D-47 (commented example line,
  bare pass-through). The review below ended two of their clauses, the warning of `doctor` for a missing token (D-25)
  and its failure for an empty one (D-47), because the 12 hours and the defect behind them are gone.
- Review of 2026-12-29 (quick task 261229-t45), when the image moved to 2026.2.0. Two triggers of this ADR had fired:
  Axoniq changed the licence model, and UP-0006 is fixed upstream. The decision stands. A connected server without a
  token no longer stops, so a contributor needs the token less than before, and the bare entry stays the shortest form
  that passes a token when there is one.
  - What changed: a server without a token stopped after 12 hours on 2026.1.8 and after 14 days on 2026.1.9. Since
    2026.2.0 it requests a licence over the network.
  - What was decided: the licence request stays on for everyone. Decision Outcome gives the reason.
  - Observed on the pinned image: the licence and its expiry date; the start, the appends and the logged deadline
    without a connection; the new deadline after a restart, with and without an earlier licence; the licence after the
    connection came back; the request, sent to a local listener through `axoniq.axonserver.license.unregistered.url`;
    the start and the appends with the calls switched off; the start with an empty and with a blank variable; and four
    applications connected at once, although the server reports `maxApplications: 1`.
  - Only in the release notes ([2026.2.0](https://docs.axoniq.io/axon-server-reference/v2026.2/rn-as-major-releases/),
    [2026.1.9](https://docs.axoniq.io/axon-server-reference/v2026.1/rn-as-minor-releases/)): the renewal every hour, the
    stop itself, the licence of a server with a token, that a server which had a licence stops 24 hours after that
    licence expired, and that a server with the calls switched off stops 24 hours after its start.
- Update of 2026-12-30 (quick task 261230-8si): no decision changed. The page for contributors that this record names is
  now `docs/local-runtime.md`. It was `docs/quick-start.md` before.
- Revisit this decision when Axoniq changes the licence model of a server without a token or what the licence request
  carries, or when a service of this repository has to run for more than 24 hours without a connection to Axoniq.
