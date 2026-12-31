# Security policy

This repository is a learning and showcase reference implementation of Dynamic Consistency Boundaries on Axon
Framework 5. It is engineered to production standards, but it is a teaching reference and not a product: it has no
releases, no published images or packages and no deployment that anyone else runs. The first version deliberately has no
authentication or authorisation.

## Supported versions

| Version                                   | Supported |
| ----------------------------------------- | --------- |
| `main`                                    | Yes       |
| Every other branch, tag, fork or snapshot | No        |

When release-please publishes releases, the latest release is supported together with `main`.

## Reporting a vulnerability

Report a vulnerability privately through GitHub private vulnerability reporting:
<https://github.com/aanbrn/axon5-dcb-courses/security/advisories/new> (Security tab, "Report a vulnerability"). GitHub
describes the steps in
[Privately reporting a security vulnerability](https://docs.github.com/en/code-security/how-tos/report-and-fix-vulnerabilities/report-privately).

This is the only channel. Never report a vulnerability in a public issue, pull request, discussion, commit message or
forum post.

A useful report names:

- the affected files and the commit,
- the steps to reproduce it against a local checkout or a fork,
- the impact,
- a fix, if the reporter has one,
- whether the reporter wants to be credited.

## What to expect

One maintainer works on this repository in spare time, so the targets below are best effort. They count calendar days
from the report.

- **Acknowledgement** within 7 days.
- **Assessment** within 14 days: the report is confirmed or declined, with the reasons and a severity.
- **Fix** for a confirmed vulnerability on `main` within 90 days, sooner for a severe one. The reporter stays informed
  in the private advisory and is invited to review the fix.
- **Disclosure** through a published GitHub security advisory once the fix is on `main`. A CVE is requested through
  GitHub when the impact warrants one, and the reporter is credited unless they decline.

If no fix lands within 90 days, the maintainer and the reporter agree on a disclosure date.

## Scope

In scope is everything in this repository: the Kotlin services and libraries, the Gradle build and its build logic, the
GitHub Actions workflows and repository automation, the scripts, the Docker Compose files, and documentation that would
lead a reader into an insecure setup.

Not in scope:

- **The missing authentication and authorisation of the first version.** This is by design.
- **The development defaults of the local Docker Compose stack.** The stack publishes its ports on the loopback
  interface only (see
  [`compose/infra.yaml`](https://github.com/aanbrn/axon5-dcb-courses/blob/main/compose/infra.yaml)) and is meant for a
  developer machine. A weakness that reaches beyond that machine is in scope.
- **Anything that needs a production deployment.** There is none.
- **An advisory that is already published for a dependency version this repository pins.** It is public already.
  Dependabot alerts and Renovate security pull requests track it for the dependencies that the services ship, and
  [ADR-0045](https://github.com/aanbrn/axon5-dcb-courses/blob/main/docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md)
  lists what they leave out. A normal issue, or a pull request that bumps the version, is welcome.
- **Vulnerabilities of upstream projects.** The next section covers them.

## Vulnerabilities in upstream projects

An undisclosed vulnerability in Axon Framework, the Axoniq Framework, Axon Server, Spring Boot, the Spring Framework or
any other dependency belongs to that project. Report it through that project's own process, and not here or in public.

- **Spring:** follow <https://spring.io/security-policy>.
- **Axon Framework** (<https://github.com/AxonIQ/AxonFramework>), **the Axoniq Framework**
  (<https://github.com/AxonIQ/axoniq-framework>) and **Axon Server:** contact Axoniq privately through
  <https://www.axoniq.io/contact> and ask for a private channel before sharing details. Never use a public GitHub issue.
- **Any other dependency:** use its own security policy or Security tab. When it has none, ask its maintainers for a
  private channel first.

When the vulnerability also affects how this repository uses the dependency, report that here privately as well, so a
workaround can ship.

Defects in upstream projects that are not vulnerabilities follow
[ADR-0013](https://github.com/aanbrn/axon5-dcb-courses/blob/main/docs/adr/0013-upstream-records-and-workaround-markers.md):
an upstream record under `docs/upstream/` with markers at the workaround, published upstream after the author's
approval
([ADR-0030](https://github.com/aanbrn/axon5-dcb-courses/blob/main/docs/adr/0030-upstream-publication-after-reviews-and-approval.md)).
An upstream security defect gets a public record here only after the upstream project has disclosed it.

## Safe harbour

The maintainer treats good-faith security research that follows this policy as authorised and does not pursue or support
legal action against it. The conditions:

- Test only against your own local checkout or fork, never against other people's systems, accounts or data.
- Do not prove a workflow weakness by running it against this repository. Describe it, or prove it in a fork.
- Stop and report at once on reaching credentials or personal data.
- Keep the details private until the disclosure described above.

This statement speaks only for the maintainer of this repository, not for GitHub or upstream projects.

<!--
Keep this the only policy file: GitHub reads `.github/` before the root and `docs/`, and the Security-Policy check of
Scorecard reads only the first match. The check scores the links, the free text and the words about vulnerabilities and
disclosure, so keep the link to the private reporting form.
The links to other files are absolute, because GitHub also renders this policy outside the file view.
-->
