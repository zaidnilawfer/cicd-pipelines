# Roadmap

## Reusable workflows
- [x] Node.js CI
- [x] Docker build → Trivy scan → GHCR push
- [x] Java/Maven CI with test reports and JaCoCo coverage
- [x] Python CI (ruff, pytest, coverage)
- [ ] Terraform plan on PR (posts plan as a comment) and apply on main with OIDC
- [ ] Deploy to Kubernetes (kubectl/kustomize with environment approvals)
- [ ] Deploy to AWS ECS via OIDC role (no static keys)

## Security
- [ ] CodeQL analysis workflow
- [ ] Dependency review on pull requests
- [ ] SBOM generation (Syft) and image signing (Cosign keyless)
- [x] Gitleaks secret scanning

## Release engineering
- [ ] Semantic versioning with release-please and automated changelog
- [ ] Composite action for common setup steps
- [ ] Matrix builds across Node versions (Python matrix done)
- [ ] Example Java service (Spring Boot) consuming the Maven workflow (plain Java library example done)
