# CI/CD Pipelines

![node-api](https://github.com/zaidnilawfer/cicd-pipelines/actions/workflows/node-api.yml/badge.svg)
![log-analyzer](https://github.com/zaidnilawfer/cicd-pipelines/actions/workflows/log-analyzer.yml/badge.svg)
![ticket-pricing](https://github.com/zaidnilawfer/cicd-pipelines/actions/workflows/ticket-pricing.yml/badge.svg)
![Secret scan](https://github.com/zaidnilawfer/cicd-pipelines/actions/workflows/secret-scan.yml/badge.svg)
![CodeQL](https://github.com/zaidnilawfer/cicd-pipelines/actions/workflows/codeql.yml/badge.svg)
![Lint](https://github.com/zaidnilawfer/cicd-pipelines/actions/workflows/lint.yml/badge.svg)
![GitHub Actions](https://img.shields.io/badge/GitHub%20Actions-reusable%20workflows-2088FF)

A library of **reusable GitHub Actions workflows** for building, testing,
scanning and shipping containerised services, plus example services that
consume them. The aim is the "golden pipeline" pattern: an application repo
calls a few shared workflows instead of copy-pasting YAML.

## Reusable workflows

| Workflow | What it does |
| --- | --- |
| [`reusable-node-ci.yml`](.github/workflows/reusable-node-ci.yml) | Installs dependencies (lockfile-aware), runs lint if configured, runs tests |
| [`reusable-maven-ci.yml`](.github/workflows/reusable-maven-ci.yml) | `mvn verify` with dependency caching, so JaCoCo coverage rules gate the build. Test counts and line coverage go to the job summary, and reports are uploaded as artifacts. |
| [`reusable-codeql.yml`](.github/workflows/reusable-codeql.yml) | CodeQL static analysis with the `security-extended` queries over a language matrix. Results go to the repo's Security tab. |
| [`reusable-secret-scan.yml`](.github/workflows/reusable-secret-scan.yml) | Gitleaks over the **full git history** (or just the working tree), with redacted logs and a SARIF report. A self-test proves it still detects secrets. |
| [`reusable-python-ci.yml`](.github/workflows/reusable-python-ci.yml) | Ruff lint and format check, pytest across a Python version matrix, coverage gate, JUnit and coverage artifacts |
| [`reusable-docker-build.yml`](.github/workflows/reusable-docker-build.yml) | Builds with Buildx and the GHA cache, scans with **Trivy** before pushing, tags by SHA/branch/`latest`, pushes to GHCR |

## Pipeline flow

```mermaid
flowchart LR
    A[push / PR] --> B[Node CI<br/>install · lint · test]
    B --> C[Docker build<br/>Buildx + cache]
    C --> D{Trivy scan<br/>CRITICAL?}
    D -- found --> X[fail build]
    D -- clean --> E{main branch?}
    E -- yes --> F[push to GHCR<br/>sha · main · latest]
    E -- no --> G[stop: PR checks only]
```

## Using a workflow from another repo

```yaml
jobs:
  ci:
    uses: zaidnilawfer/cicd-pipelines/.github/workflows/reusable-node-ci.yml@main
    with:
      working-directory: .

  image:
    needs: ci
    uses: zaidnilawfer/cicd-pipelines/.github/workflows/reusable-docker-build.yml@main
    permissions:
      contents: read
      packages: write
    with:
      context: .
      image-name: ${{ github.repository }}
      push: ${{ github.ref == 'refs/heads/main' }}
```

## Examples

- [`examples/node-api`](examples/node-api): a zero-dependency Node.js service
  with tests, graceful shutdown and a hardened image. Its pipeline is
  [`node-api.yml`](.github/workflows/node-api.yml).
- [`examples/log-analyzer`](examples/log-analyzer): a Python CLI that
  summarises nginx access logs and can fail a pipeline when the 5xx rate is
  too high. It's tested on Python 3.10, 3.12 and 3.13 with a 90% coverage
  floor via [`log-analyzer.yml`](.github/workflows/log-analyzer.yml).
- [`examples/ticket-pricing`](examples/ticket-pricing): a Java 17 library that
  prices ticket orders with `BigDecimal` and capped discounts. It has JUnit 5
  parameterized tests and a JaCoCo 90% line-coverage rule, and runs through
  [`ticket-pricing.yml`](.github/workflows/ticket-pricing.yml).

## Practices applied

- **Scan before push.** The image is built and loaded locally, scanned, and
  only pushed if it's clean, so vulnerable images never reach the registry.
- **Fix, don't suppress.** When Trivy flagged critical CVEs in npm bundled
  with the base image, the runtime image was slimmed instead of the findings
  being ignored ([commit history](https://github.com/zaidnilawfer/cicd-pipelines/commits/main)).
- **Least-privilege tokens.** `contents: read` by default, and
  `packages: write` only on the job that pushes.
- **Path filters + concurrency.** Pipelines only run when relevant files
  change, and superseded runs are cancelled.
- **Secrets are scanned across history.** Deleting a leaked key in a later commit
  doesn't remove it from git, so Gitleaks scans every commit. A self-test job plants a
  random fake token in a temp directory (never committed) and fails if it isn't
  caught, so a misconfigured scanner can't quietly pass.
- **Static analysis on every change and weekly.** CodeQL scans the Node, Python and
  Java examples and the workflow files themselves, so injection-prone patterns
  like untrusted `${{ github.event.* }}` inside `run:` get flagged. The weekly run
  applies newly released queries to code that hasn't changed.
- **actionlint** checks every workflow file.

See the [roadmap](ROADMAP.md) for upcoming pipelines.
