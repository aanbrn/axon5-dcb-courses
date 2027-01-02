# Axon Server Runtime (Compose, DCB Context, Hostname, Licence)

## Requirements

- Spike code lives in `.planning/spikes/`, built by a standalone Gradle build whose versions come from the main catalog.
- The local Docker prerequisites follow ADR-0008 (section Local prerequisites).

## How to Build It

1. **Service definition** as the spike verified it (Axon Server 2026.1.8, `-nonroot` image). ADR-0011 (section The
   runtime) and ADR-0005 decide the project's service in `compose/infra.yaml` and win where it differs:

   ```yaml
   axonserver:
     image: ${AXONSERVER_IMAGE}      # the catalog entry `image-axonserver`, through compose/versions.env
     hostname: axonserver            # fixed: the node name is persisted in the control DB
     environment:
       AXONIQ_AXONSERVER_STANDALONE_DCB: "true"   # creates the DCB `default` context at boot
       AXONIQ_AXONSERVER_DEVMODE_ENABLED: "true"
     env_file:
       - path: ./axonserver.env      # gitignored; holds AXONIQ_PLATFORM_AUTHENTICATION=<id>:<token>
         required: false
     healthcheck:
       test: ["CMD", "curl", "-fsS", "-o", "/dev/null", "http://localhost:8024/actuator/health"]
       interval: 5s
       timeout: 3s
       retries: 30
       start_period: 10s
     ports: ["8024:8024", "8124:8124"]
     volumes: [as-data:/axonserver/data, as-events:/axonserver/events, as-log:/axonserver/log]
   ```

2. **Clients** need no hostname tricks (ADR-0011, bullet DCB context without an init container):
   `axon.axonserver.servers=axonserver:8124` inside compose,
   `localhost:8124` from the IDE. A single node answers `sameConnection`, so the client never dials the advertised
   `axonserver` name; after a server restart it reconnects through the configured routing server
   (`forceReconnectThroughServers=true`, the default).
3. Dependants use `depends_on: {axonserver: {condition: service_healthy}}`.
4. Disable the AF5 update checker in compose and CI: `AXONIQ_UPDATE_CHECKER_DISABLED=true`
   (`axoniq.update-checker.disabled`); it phones home by default.
5. **Licence**: ADR-0005 owns what a server without a licence does, with and without a connection to Axoniq, and the
   delivery of a Platform token.
6. Tests use `AxonServerContainer(<pinned image>).withDevMode(true).withDcbContext(true)` (it POSTs
   `/v2/cluster/init?dcb=true` with a cross-process lock).

## What to Avoid

- An init container that calls `/v2/cluster/init`, and a random container hostname: ADR-0011 (bullet DCB context
  without an init container) rules both out.
- A shell `/dev/tcp` healthcheck: the image's `/bin/sh` is dash. `curl` exists.
- Trusting `GET /v1/public/context` `dcbContext` on an image before 2026.1.9: it reports `false` even for the DCB
  context (UP-0013). Prove DCB functionally (tag-based sourcing).
- Injecting `EventStorageEngine` by type in Spring: two beans (engine and `SnapshotStore`) — qualify by name.
- Probing licence enforcement with fake tokens.

## Constraints

- A server without a token reports `maxApplications: 1, maxContexts: 1, maxUsers: 2`, but differently named apps
  connected and appended concurrently: the application limit is enforced neither in 2026.1.8 (three apps) nor in
  2026.2.0 (four).
- The token's form and variable are ADR-0005's (bullet The token). Axon Server binds it with
  `@ConfigurationProperties("axoniq.platform")`, default host `axonserver.console.axoniq.io`.
- Stored event type format: `namespace.Name#version` (e.g. `courses.CourseCreated#1`); sourcing returns a trailing
  `TerminalEventMessage` entry that consumers must filter.
- Not observed: the stop of a server without a licence at its deadline (no soak, per D-14).

## Origin

Synthesized from spikes: 003, 004
Source files available in: .planning/spikes/003-axon-server-compose-dcb-hostname/,
.planning/spikes/004-axon-server-licence-restart-token/
