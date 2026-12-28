# atto-ci-mirror-test

Mirror-test repo (different GitHub account from `atto-open-infra`).

When a source repo has no workflow, no runner, or no Actions minutes, its
merged tree is mirrored here on a temporary branch (`mirror/<source-repo>`)
and this workflow builds it with this repo's own token/minutes. No secrets
are shared across orgs/accounts: the tree is copied via git, not checked out
from the source repo.
