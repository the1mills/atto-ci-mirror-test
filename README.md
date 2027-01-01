# atto-ci-mirror-test

Mirror-test repo (different GitHub account from `atto-open-infra`).

When a source repo has no workflow, no runner, or no Actions minutes, its
merged tree is mirrored here on a temporary branch (`mirror/<source-repo>`)
and this workflow builds it with this repo's own token/minutes. No secrets
are shared across orgs/accounts: the tree is copied via git, not checked out
from the source repo.

## Daily parameter order check

`daily-parameter-order.yml` runs every day at 11:17 UTC on the newest `main` of
the public atto-lang compilers: Rust, JS, LLVM, Graal, .NET and Cranelift. Each
must run the twelve shared programs in which `int a` and `a: int` mean the same
parameter. It checks the compilers out directly and uses no secrets.

To run it now: `gh workflow run daily-parameter-order.yml -R the1mills/atto-ci-mirror-test`.
