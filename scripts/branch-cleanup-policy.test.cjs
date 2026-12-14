'use strict';

const test = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');

const {
  findSafeSquashMergePr,
  isMissingGitHubRef,
  shouldRetryGitHubRequest,
  isFullyContainedInMain,
  isMergeCommitReachableFromMain,
} = require('./branch-cleanup-policy.cjs');

const OWNER_REPO = 'kian-irani/trader-apk-project';
const BRANCH_SHA = 'ae1cc7bd6c20d9c8c05e43840344505dad78ea6e';
const MERGE_SHA = '97a654cecc08009ca2d74b2af69d7f99824b27a5';

function fixture(overrides = {}) {
  const branch = {
    name: 'fix/today-loading-empty-state-20261209',
    protected: false,
    commit: { sha: BRANCH_SHA },
    ...overrides.branch,
  };
  const pull = {
    number: 235,
    merged_at: '2026-12-09T08:34:12Z',
    merge_commit_sha: MERGE_SHA,
    base: { ref: 'main', repo: { full_name: OWNER_REPO } },
    head: {
      ref: branch.name,
      sha: BRANCH_SHA,
      repo: { full_name: OWNER_REPO },
    },
    ...overrides.pull,
  };
  return {
    ownerRepo: OWNER_REPO,
    branch,
    openHeads: new Set(),
    mergedPullRequests: [pull],
    ...overrides,
  };
}

test('retries only bounded rate-limit and server failures', () => {
  assert.equal(shouldRetryGitHubRequest({ status: 429 }, 1), true);
  assert.equal(shouldRetryGitHubRequest({ status: 500 }, 2), true);
  assert.equal(shouldRetryGitHubRequest({ status: 503 }, 3), false);
  assert.equal(shouldRetryGitHubRequest({ status: 404 }, 1), false);
  assert.equal(shouldRetryGitHubRequest({ status: 403 }, 1), false);
  assert.equal(shouldRetryGitHubRequest({ status: 500 }, 1, 1), false);
});

test('treats a disappeared ref as a skip condition, not a retry or delete signal', () => {
  assert.equal(isMissingGitHubRef({ status: 404 }), true);
  assert.equal(isMissingGitHubRef({ status: 500 }), false);
  assert.equal(isMissingGitHubRef(null), false);
});

test('accepts an exact same-repository branch tip from a merged PR to main', () => {
  const input = fixture();
  assert.equal(findSafeSquashMergePr(input).number, 235);
});

test('matches the exact current branch tip to the merged PR head without an inventory', () => {
  assert.equal(findSafeSquashMergePr(fixture()).number, 235);
  assert.equal(findSafeSquashMergePr(fixture({
    branch: { commit: { sha: 'c20c61c0dfb340108b8ab5db982b86214c415be9' } },
  })), null);
  assert.equal(findSafeSquashMergePr(fixture({
    pull: { head: { ref: 'fix/today-loading-empty-state-20261209', sha: 'c20c61c0dfb340108b8ab5db982b86214c415be9', repo: { full_name: OWNER_REPO } } },
  })), null);
});

test('preserves main, protected branches and branches used by open PRs', () => {
  assert.equal(findSafeSquashMergePr(fixture({ branch: { name: 'main' } })), null);
  assert.equal(findSafeSquashMergePr(fixture({ branch: { protected: true } })), null);
  assert.equal(findSafeSquashMergePr(fixture({
    openHeads: new Set(['fix/today-loading-empty-state-20261209']),
  })), null);
});

test('requires a merged PR targeting this repository main', () => {
  assert.equal(findSafeSquashMergePr(fixture({ pull: { merged_at: null } })), null);
  assert.equal(findSafeSquashMergePr(fixture({ pull: { base: { ref: 'release', repo: { full_name: OWNER_REPO } } } })), null);
  assert.equal(findSafeSquashMergePr(fixture({ pull: { base: { ref: 'main', repo: { full_name: 'other/project' } } } })), null);
});

test('requires a same-repository PR head and exact current branch tip', () => {
  assert.equal(findSafeSquashMergePr(fixture({
    pull: { head: { ref: 'fix/today-loading-empty-state-20261209', sha: BRANCH_SHA, repo: { full_name: 'fork/project' } } },
  })), null);
  assert.equal(findSafeSquashMergePr(fixture({
    branch: { commit: { sha: 'c20c61c0dfb340108b8ab5db982b86214c415be9' } },
  })), null);
  assert.equal(findSafeSquashMergePr(fixture({
    pull: { head: { ref: 'another-branch', sha: BRANCH_SHA, repo: { full_name: OWNER_REPO } } },
  })), null);
});

test('requires a valid merge commit SHA and reachability from main', () => {
  assert.equal(findSafeSquashMergePr(fixture({ pull: { merge_commit_sha: null } })), null);
  assert.equal(isMergeCommitReachableFromMain({ status: 'ahead', ahead_by: 4, behind_by: 0 }), true);
  assert.equal(isMergeCommitReachableFromMain({ status: 'identical', ahead_by: 0, behind_by: 0 }), true);
  assert.equal(isMergeCommitReachableFromMain({ status: 'behind', ahead_by: 0, behind_by: 4 }), false);
  assert.equal(isMergeCommitReachableFromMain({ status: 'diverged', ahead_by: 2, behind_by: 1 }), false);
  assert.equal(isMergeCommitReachableFromMain({ status: 'ahead', ahead_by: 4, behind_by: 1 }), false);
  assert.equal(isMergeCommitReachableFromMain(null), false);
});

test('legacy ancestry path fails closed unless comparison is fully contained', () => {
  assert.equal(isFullyContainedInMain({ ahead_by: 0, files: [] }), true);
  assert.equal(isFullyContainedInMain({ ahead_by: 1, files: [] }), false);
  assert.equal(isFullyContainedInMain({ ahead_by: 0, files: [{ filename: 'README.md' }] }), false);
  assert.equal(isFullyContainedInMain({ ahead_by: 0, files: null }), false);
  assert.equal(isFullyContainedInMain(null), false);
});

test('legacy archive tag workflow is disabled; safe topic cleanup remains guarded', () => {
  const archiveWorkflow = fs.readFileSync('.github/workflows/archive-legacy-branches.yml', 'utf8');
  const cleanupWorkflow = fs.readFileSync('.github/workflows/delete-merged-topic-branch.yml', 'utf8');
  const script = fs.readFileSync('scripts/branch-cleanup-once.py', 'utf8');

  assert.match(archiveWorkflow, /workflow_dispatch:/);
  assert.ok(archiveWorkflow.split('\\n').some((line) => line.trim() === 'contents: read'));
  assert.ok(archiveWorkflow.includes('Legacy archive tag creation is disabled'));
  assert.equal(archiveWorkflow.split('\\n').some((line) => line.trim() === 'push:'), false);
  assert.equal(archiveWorkflow.split('\\n').some((line) => line.trim() === 'pull_request:'), false);
  for (const forbidden of ['contents: write', 'refs/tags', 'branch-cleanup-once.py', 'deleteRef', '--method DELETE']) {
    assert.equal(archiveWorkflow.includes(forbidden), false, forbidden);
  }

  assert.ok(script.includes('Disabled: legacy branch archive/cleanup is retired'));
  assert.ok(script.includes('No tags or refs are created or deleted'));
  for (const forbidden of ['refs/tags/', 'refs/heads/', '--archive-only', 'gh api', 'deleteRef', '--method DELETE', 'git", "tag', 'git", "push']) {
    assert.equal(script.includes(forbidden), false, forbidden);
  }
  assert.ok(script.includes('TRANSIENT_GIT_NETWORK_ERRORS'));
  assert.ok(script.includes('is_transient_git_network_error'));

  const retryTests = fs.readFileSync('scripts/test-branch-cleanup-once.py', 'utf8');
  assert.match(retryTests, /test_transient_http2_failure_retries_with_http11_and_succeeds/);
  assert.match(retryTests, /test_transient_network_failures_stop_after_three_attempts/);
  assert.match(retryTests, /test_legacy_archive_command_is_disabled_without_running_git/);
  assert.match(cleanupWorkflow, /findSafeSquashMergePr/);
  assert.match(cleanupWorkflow, /legacyCandidates\\.has\\(branchName\\)/);
  assert.match(cleanupWorkflow, /github\\.rest\\.git\\.deleteRef/);
  assert.match(cleanupWorkflow, /shouldRetryGitHubRequest\\(error, attempt, 3\\)/);
});
