'use strict';

const test = require('node:test');
const assert = require('node:assert/strict');

const {
  findSafeSquashMergePr,
  hasRecordedExactSha,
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
    inventoryText: `Recorded branch tip: ${BRANCH_SHA}`,
    ...overrides,
  };
}

test('accepts an exact same-repository branch tip from a merged PR to main', () => {
  const input = fixture();
  assert.equal(findSafeSquashMergePr(input).number, 235);
});

test('requires a full standalone 40-character SHA in the committed inventory', () => {
  assert.equal(hasRecordedExactSha(`tip=${BRANCH_SHA}`, BRANCH_SHA), true);
  assert.equal(hasRecordedExactSha(`tip=x${BRANCH_SHA}y`, BRANCH_SHA), false);
  assert.equal(hasRecordedExactSha(BRANCH_SHA.slice(1), BRANCH_SHA), false);
  assert.equal(hasRecordedExactSha(BRANCH_SHA, 'not-a-sha'), false);
  assert.equal(findSafeSquashMergePr(fixture({ inventoryText: BRANCH_SHA.slice(1) })), null);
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
