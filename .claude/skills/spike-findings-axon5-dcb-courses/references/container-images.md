# Container Images with Paketo (Frontend nginx and Boot Services)

## Requirements

- The local Docker prerequisites follow ADR-0008 (section Local prerequisites).
- Spike code lives in `.planning/spikes/`, built by a standalone Gradle build whose versions come from the main catalog.

## How to Build It

1. **Boot service** — `bootBuildImage` (default builder `paketobuildpacks/builder-noble-java-tiny`, multi-arch; Docker
   found from the active docker context, no `docker {}` block). ADR-0008 (section Boot images) owns the settings and
   wins where this spike snippet differs:

   ```kotlin
   tasks.bootBuildImage {
       environment.set(mapOf(
           "BP_JVM_VERSION" to "25",
           "BPE_DEFAULT_BPL_JVM_THREAD_COUNT" to "50",
           "BPE_DEFAULT_BPL_JAVA_NMT_ENABLED" to "false",
           "BPE_DELIM_JAVA_TOOL_OPTIONS" to " ",
           "BPE_PREPEND_JAVA_TOOL_OPTIONS" to "-XX:ReservedCodeCacheSize=64M",
           "BP_HEALTH_CHECKER_ENABLED" to "true",
           "BP_OCI_DESCRIPTION" to "…",
           "BP_IMAGE_LABELS" to "io.github.aanbrn.courses.env.SERVER_PORT=8080 …",
       ))
       buildpacks.set(listOf("urn:cnb:builder:paketo-buildpacks/java", "docker.io/paketobuildpacks/health-checker:<pin>"))
   }
   ```

   Result: arm64-native, non-root `1002:1001`, `created=1980-01-01`, ~350 MB, starts in 1.5 s. At `-m 512m`:
   `-Xmx302955K` (vs `-Xmx122731K` with the 240M default code cache).
2. **Frontend**: ADR-0008 (section Frontend image) owns how the image is built and on which run image.
3. **Custom `nginx.conf`**: ADR-0008 (section Frontend image) owns what it contains, and the buildpack renders it at
   launch. The full verified file is `.planning/spikes/005-paketo-web-and-boot-images/web-custom/nginx.conf`.
4. **Compose health checks** (RES-07) work as ADR-0008 (section Boot images) says, with `THC_PATH` set to
   `/actuator/health/readiness` for services and `/healthz` for the UI.
5. **Env defaults** (INFRA-17) are documented as ADR-0008 (section Boot images) says, through the Image Labels
   buildpack, part of the java composite.
6. **Pins** of the builder, run and buildpack images: ADR-0008 (section Boot images, INFRA-09).

## What to Avoid

- The `BPE_DEFAULT_JAVA_TOOL_OPTIONS`, `-XX:+ExitOnOutOfMemoryError`, `BPE_DEFAULT_THC_*` and health-checker traps:
  ADR-0008 (section Boot images). Through `docker exec` the health checker probes `/` and gets 404, and a group
  without `BP_HEALTH_CHECKER_ENABLED=true` fails with "No buildpack groups passed detection".
- **Generated nginx config** (`BP_WEB_SERVER_*` and an include file): ADR-0008 (Pros and Cons of the Options).
- nginx on `ubuntu-noble-run-tiny`: ADR-0008 (section Frontend image).
- `uwsgi_temp_path`/`scgi_temp_path`: unknown directives in the buildpack's nginx build.
- The Paketo sample `mime.types`: ADR-0008 (Pros and Cons of the Options).
- `builder-jammy-base`: amd64 only.
- The `pack` CLI: ADR-0008 (Pros and Cons of the Options).

## Constraints

- **colima DNS** and the **Docker 29 containerd image store**: ADR-0008 (section Local prerequisites, UP-0011 and
  UP-0012) and the `doctor` checks.
- Memory calculator fails fast when fixed regions exceed the limit (e.g. 200 threads at 512 MB), instead of OOMing.
- SSE: events arrived every 0.5 s through nginx with `proxy_buffering off`; ADR-0008 (section Frontend image) says
  why `off` stays and what was not exercised.
- Build times on colima: Boot image ~4 min cold / ~20 s warm; nginx image ~10 s warm.

## Origin

Synthesized from spikes: 005
Source files available in: .planning/spikes/005-paketo-web-and-boot-images/
