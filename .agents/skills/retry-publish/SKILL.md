---
name: retry-publish
description: Recover a failed Publish run of MCIdentity. Use when a release/{version} pull request was merged but a package, the tag or the GitHub release is missing.
metadata:
  tags: agents/skill area/release
  related: "ci-pipeline 0001-publish-and-tag-from-release-branch"
  updated: "2026-12-24"
---

# Retry a Failed Publish

Outcome: the merged version has its packages, its tag and its GitHub release.

## When to Use

- The Publish or Release workflow failed after a `release/{version}` pull request was merged.

## Prerequisites

- GitHub Packages refuses a second upload of the same version, and Publish stops when the tag `v{version}` exists. So find out first what is already there.

## Steps

Find the row that fits:

| What exists | What to do |
|---|---|
| No package, no tag | Fix the cause. Then run the Publish workflow by hand on `master` (`workflow_dispatch`). |
| The packages, but no tag | Do not run Publish again. Ask the owner to create the tag `v{version}` on the merge commit. |
| The packages and the tag, but no release | Run the Release workflow again. |
| The run says that the versions differ | The branch name and `project-version` in `gradle.properties` are not the same. Correct them in a new `release/{version}` pull request. |

When the workflow cannot run at all, the owner can publish from a computer: set `GITHUB_ACTOR` and `GITHUB_TOKEN` (a token with `write:packages`) as environment variables, never in a file, run `./gradlew publish` on the merge commit, then create the tag.

## Verification

- The tag `v{version}` exists on the remote.
- The packages `io.github.mcoriax:mcidentity-api`, `-common` and `-bukkit` have the version.
- The GitHub release has `MCIdentity-{version}.jar`.
