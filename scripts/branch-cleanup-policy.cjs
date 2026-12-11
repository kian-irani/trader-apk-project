'use strict';

const SHA1 = /^[0-9a-f]{40}$/i;

/** Retry only rate-limit and server failures, and only within the bounded attempt budget. */
function shouldRetryGitHubRequest(error, attempt, maxAttempts = 3) {
  return Boolean(
    error
    && (error.status === 429 || error.status >= 500)
    && Number.isInteger(attempt)
    && Number.isInteger(maxAttempts)
    && attempt < maxAttempts
  );
}

/** A missing ref is a benign race: skip it without attempting deletion. */
function isMissingGitHubRef(error) {
  return Boolean(error && error.status === 404);
}

/**
 * Find a merged PR that proves the exact current same-repository branch tip
 * was squash-merged into this repository's canonical main branch.
 *
 * Reachability of merge_commit_sha is checked separately against main.
 */
function findSafeSquashMergePr({
  ownerRepo,
  branch,
  openHeads,
  mergedPullRequests,
}) {
  if (!ownerRepo || !branch || !branch.name || !branch.commit?.sha) return null;
  if (branch.name === 'main' || branch.protected === true) return null;
  if (openHeads instanceof Set && openHeads.has(branch.name)) return null;

  return (mergedPullRequests || []).find((pull) => (
    Boolean(pull?.merged_at)
    && pull.base?.ref === 'main'
    && pull.base?.repo?.full_name === ownerRepo
    && pull.head?.repo?.full_name === ownerRepo
    && pull.head?.ref === branch.name
    && pull.head?.sha === branch.commit.sha
    && SHA1.test(pull.merge_commit_sha || '')
  )) || null;
}

/**
 * Compare merge_commit_sha...main. With the merge commit as base and main as
 * head, only 'ahead' or 'identical' with zero commits behind proves ancestry.
 */
function isMergeCommitReachableFromMain(comparison) {
  return Boolean(
    comparison
    && comparison.behind_by === 0
    && (comparison.status === 'ahead' || comparison.status === 'identical')
  );
}

/**
 * The legacy cleanup path may delete only a branch with no commits ahead of
 * main and an explicitly empty file diff. Missing/partial compare data fails
 * closed and preserves the ref.
 */
function isFullyContainedInMain(comparison) {
  return Boolean(
    comparison
    && comparison.ahead_by === 0
    && Array.isArray(comparison.files)
    && comparison.files.length === 0
  );
}

module.exports = {
  isMissingGitHubRef,
  shouldRetryGitHubRequest,
  findSafeSquashMergePr,
  isFullyContainedInMain,
  isMergeCommitReachableFromMain,
};
