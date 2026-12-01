---
created: 2026-11-30T06:30:00.000Z
title: Check the CICD-02 image build on the containerd image store
area: tooling
severity: minor
files:
  - docs/upstream/0012-docker-containerd-platform-export.md
---

## Problem

The UP-0012 removal rests on an export observed on Docker 29.10.0; the 29.5.2 control did not reproduce the defect, and the project's own image build has never run on the containerd store. Locally, `doctor` warns for the containerd store below 29.9.0 (quick task 261125-a09; review IN-02 of 2026-11-25).

## Solution

Phase 6, CICD-02 acceptance: run `./gradlew bootBuildImage` and the web image task on the containerd image store, on an engine of Docker 29.9.0 or newer, and require the image job to run on such an engine or on the classic store. When CICD-02 is planned, add the check to its acceptance criteria and cite it from the decision paragraph of docs/upstream/0012-docker-containerd-platform-export.md.
