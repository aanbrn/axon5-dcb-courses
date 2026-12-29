---
status: "accepted"
date: "2026-12-29"
decision-makers: ["repository author (amendment of ADR-0018 of 2026-12-19)"]
---

# ADR-0053: The Qodana launcher pulls its image with a time limit and one retry

## Context and Problem Statement

`scripts/qodana.sh` runs the Qodana gate, in CI and on a workstation alike, in the container image that `qodana.yaml`
pins.

`docker run` pulled the missing image on its own, and nothing bounded that pull short of the 60-minute timeout of the
`qodana` job. On 2026-12-19, attempt 1 of the Qodana job of run 50421535917 (pull request 209) spent its `Run Qodana`
step, 00:55:55 to 01:12:37 UTC, mostly in that pull and was cancelled after about 17 minutes. The rerun pulled the same
digest in 17 seconds, and run 50415107867 on `main` had pulled it in 18 seconds, 50 minutes before. A stalled download
is a fault of the registry that a second try removes, yet it cost the author most of an hour, and a lasting stall would
have ended as the job timeout, with no message that says what happened.

The question is who bounds the pull, and what happens when it stalls.

## Considered Options

- A step of the `qodana` job that pulls first, in a tested script. Rejected: it reads the `linter:` value a second time,
  and that value comes from pull request content, which the launcher already validates before Docker starts. Local runs,
  the post-merge gate of the GSD workflow among them, would also keep the unbounded pull.
- Rerunning the whole step on failure. Rejected: a stall is no failure exit, and a rerun repeats the analysis, which is
  why the `qodana` job already takes no step retry.
- A shorter timeout of the job. Rejected: it turns a stall into a failure and never into a retry.
- Relying on the download retries of Docker. Rejected: they did not end the stall of the incident.
- The launcher pulls the image before the analysis (chosen).

## Decision Outcome

Chosen option: "the launcher pulls the image before the analysis", because the pull belongs to the launcher that local
runs share. `scripts/qodana.sh` pulls the pinned image itself, with a time limit for each attempt and one retry, and the
analysis never starts a pull of its own. This record covers the image only: how the CI jobs retry their Gradle downloads
is decided in ADR-0016.

- The launcher pulls only when the engine does not hold the image, so a local run with the image works offline and sends
  no registry request, as the implicit pull of `docker run` did. A GitHub runner starts with no images, so CI always
  pulls.
- Each attempt runs `timeout --foreground <seconds> docker pull <reference>`. GNU `timeout` on the runner and the
  `timeout` of macOS take the same option and end with status 124 when the limit ends the command. `--foreground` signals
  the command directly and keeps it in the process group of the terminal, so Ctrl-C still reaches the pull, and the
  launcher starts no background process that could outlive it. A host without `timeout` is refused next to the check for
  Docker.
- The default limit is 300 seconds for one attempt, and `QODANA_PULL_TIMEOUT_SECONDS` sets another one. Basis: the
  healthy pulls took 17 and 18 seconds on a runner, the compressed layers of the pinned digest total 1,006,203,610 bytes
  for linux/amd64 and 1,002,128,112 for linux/arm64, and the image is 2,795,465,617 bytes on disk. So 300 seconds is
  more than 15 times a healthy runner pull, and the download alone fits it at about 27 Mbit/s (8 x 1,006,203,610 bits in
  300 seconds). A slower connection raises the variable, which the failure message names.
- A failed or timed-out attempt is followed at once by a second one, never by a third. A malformed or zero variable ends
  the launcher with status 2 before any work, and a message that names the variable and not its value. When both attempts
  fail, the launcher ends with status 1 and a message that names the reference and says that two attempts failed.
- The analysis runs with `--pull never`, so the bounded pull is the only pull.
- A successful pull prints one line with the elapsed seconds, so a CI log shows the pull time at a glance. A run whose
  image is present prints nothing about it.
- The reference comes from `qodana.yaml` only, through the `linter` value that the launcher validates already, so the
  pull, the presence check and the run use the same validated string. The bound needed no change of `qodana.yaml` or of
  the workflow.

### Consequences

- Good, because a stalled pull costs one time limit before the retry, and a lasting outage ends after two limits with a
  message instead of the job timeout.
- Good, because local runs share the bound, and a local run with the image still works offline.
- Good, because every CI log shows the pull time.
- Bad, because a first local pull on a connection slower than about 27 Mbit/s needs the variable.
- Bad, because `timeout` is a new prerequisite of the host that runs the launcher.
- Bad, because a CI run still pulls the image every time, since a runner starts without images.
- Bad, because an outage costs up to two time limits before the failure shows.

### Confirmation

Eight cases of `scripts/test-qodana.sh` run the launcher under `env -i` with a fake `docker` and the real `timeout`.
They prove that a present image is not pulled, that a first pull succeeds, that a stalled and a failed first pull are
followed by exactly one more, that two failed and two stalled pulls end with status 1 before any analysis, with the
stall cases far below the 30 seconds that the fake sleeps, and that a malformed and a zero variable end with status 2
before the fake is called. Every case that reaches the analysis checks `--pull never` and the reference. On the real
engine (Docker 29.10 on colima), with the local image removed, a run with a limit of 1 s ended after two attempts that
the limit cut, with status 1, the final message and no analysis, and the image was still absent. A run with the default
then pulled the image in 173 s of its 300 s limit, found it with `--pull never`, and the gate exited 0 with 0 problems
on the committed HEAD `1b7b2173`.

## More Information

- This decision was first recorded as an amendment of ADR-0018 on 2026-12-19, at the author's request (quick task
  261219-bpa). Quick task 261229-kng moved it here on 2026-12-29, because it changes with the download of the image and
  not with the Qodana profile (ADR-0029, rule 1). This ADR supersedes that part of ADR-0018. No decision changed.

Revisit:

- when Docker gains a time limit for a pull of its own;
- when the healthy pull time on a runner, or the compressed size of the image, changes by an order of magnitude;
- when the image moves to another registry, or a mirror serves it;
- when the year.minor of the image changes and the image grows.
