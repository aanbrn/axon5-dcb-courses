---
id: "UP-0011"
product: "colima"
product-version: "0.10.3"
status: "workaround-removed"
workaround: true
upstream: []
reported: null
updated: "2026-12-31"
---

# UP-0011: Go programs on colima once resolved names slowly, a temporary local DNS problem and no defect of colima

## Symptom

In spike 005, a Go program in a container on colima waited about 10 seconds for every name lookup. The first
`bootBuildImage` of this repository failed, because Cloud Native Buildpacks (a Go tool) reported
`unable to get dependency BellSoft Liberica JRE` and `lookup github.com: i/o timeout`, while `busybox` resolved the same
name at once.

This was seen once and never again, and it is no defect of colima: the DNS configured on that machine had a temporary
local problem (see Root cause).

The product key `colima` is a host tool without a pinned key in this repository, so the dependency-update advisory
never matches this record.

## Minimal reproduction

There is none. On 2026-11-25 a throwaway profile of colima 0.10.3 (macOS 27.2.1, Apple Silicon, `vz` VM, Docker
runtime), created without the user template and without DNS servers of its own, did not show the stall. A Go program
that calls `net.LookupHost("github.com")` ran in a `golang:1.25-alpine` container, three times in each of three
variants: with the default settings, with `network.address: true` and with a `dnsHosts` entry. The first lookup of each
variant took 103 to 132 ms and the other two about 2 to 3 ms, and none failed.

## Root cause

A temporary local problem of the DNS configured on the machine of the spike. The author confirmed it on 2026-12-31. In
the spike the query for IPv6 addresses (AAAA) got no answer in time, and a Go program waits for that answer as well as
for the one with the IPv4 addresses.

This record first suspected the DNS forwarder that is built into colima. The throwaway profile used the same forwarder
and had no stall.

## Workaround

None is needed. Quick task 261231-rat removed the one that this repository had on 2026-12-31:

- `scripts/doctor.sh`: the `colima` check warned when the colima configuration listed no DNS servers, printed a command
  that sets some, and carried `UPSTREAM: UP-0011`. The whole check is gone.

Other DNS servers hid the local problem and did not solve it. The advice can also do harm, because a machine can depend
on the servers that it has, for example behind a company network or a VPN.

## Removal criteria

The cause of the stall is known, or the author decides that the warning is no longer wanted.

Decision (2026-12-31): the criteria are met. The author confirmed the cause. The agent proposed to remove the check with
its advice and to close this record, and the author approved it.

## How to verify removal

No workaround is left to verify. When a container on colima resolves names slowly, look for the cause in the DNS
configured on that machine.

## Prior reports

- On 2026-11-23 the search ran in `abiosoft/colima` and in `lima-vm/lima`, whose virtual machine colima uses. The queries
  are not recorded. No report described this stall. Related, but different:
  [#1275](https://github.com/abiosoft/colima/issues/1275) is about IPv6 addresses with `network.address: true` on a
  dual-stack host, and `#711`, `#785` and `#1260` of colima are general DNS reports.
- On 2026-11-25 the search ran in the open and closed issues of `abiosoft/colima`, with the queries `AAAA` and
  `dns timeout go`, and `#1275` was looked at again. No new report described this stall.
  [#1370](https://github.com/abiosoft/colima/issues/1370) is about `.internal` names.

Nothing was published in either project, and there is no defect to report.
