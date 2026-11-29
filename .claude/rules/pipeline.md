---
description: CI, main ruleset, SonarQube and branch conventions
paths:
  - ".github/**"
---

# Pipeline

- **EVT-187** Polyrepo in the `pulse-pass` GitHub organization, `main` only.
- **EVT-188** PRs come from `feature/<ID>-<slug>`; merge commits only (squash and rebase disabled).
- **EVT-189** `main` ruleset: active on the default branch, no bypass, blocks deletion and force push.
- **EVT-190** The ruleset requires a PR (0 approvals, merge method `merge`).
- **EVT-191** The ruleset requires every CI job to pass (`lint`, `unit-tests`, `integration-tests`, `sonar`, `build`).
- **EVT-192** It can be created with `gh api -X POST repos/pulse-pass/<repo>/rulesets`.
- **EVT-193** SonarQube Cloud: organization `pulse-pass` (Free plan), project `pulse-pass_<repo>` with GitHub Actions analysis.
- **EVT-194** `SONAR_TOKEN` is an organization secret shared by all repositories.
- **EVT-195** Workflows: `pull-request.yml` (name `CI`) and `publish.yml` (name `Publish`, never "release").
- **EVT-196** Third-party actions are pinned by full commit SHA (Sonar rule S7637) with the version in a comment; `actions/*` may use tags. That version is the only comment allowed in workflows.
- **EVT-197** The `sonar` job runs with `-Dsonar.qualitygate.wait=true`, so a failed quality gate fails the job and skips `build`.
- **EVT-198** Pipeline: PR with lint (Checkstyle) → unit tests (JaCoCo) → integration tests (through `service-start.sh test`) → SonarQube Cloud → image build.
- **EVT-199** On merge: version from the commits, `vX.Y.Z` tag and image on GHCR.
