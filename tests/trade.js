'use strict';
const assert = require('node:assert/strict');
const implementations = [
  ['Web', require('../web/trade.js')],
  ['Android', require('../app/src/main/assets/trade.js')]
];

const validBuy = {
  volume: 0.013, entry: 2000, sl: 1990, tp: 0, tpProvided: false,
  direction: 'Buy', risk: null, riskProvided: false,
  planR: null, planRProvided: false, resultR: null
};

function test(name, fn) {
  for (const [platform, TradeRules] of implementations) {
    try { fn(TradeRules); process.stdout.write('PASS ' + platform + ' ' + name + '\n'); }
    catch (error) { process.stderr.write('FAIL ' + platform + ' ' + name + ': ' + error.message + '\n'); process.exitCode = 1; }
  }
}

test('buy trade without target and pending result is valid', TradeRules => {
  const result = TradeRules.validate(validBuy, 0.5);
  assert.equal(result.ok, true);
  assert.equal(result.tp, 0);
  assert.equal(result.risk, 0.5);
  assert.equal(result.planR, 0);
  assert.equal(result.resultR, null);
  assert.equal(result.status, 'pending_result');
});

test('sell trade with target and negative result R is valid', TradeRules => {
  const result = TradeRules.validate({
    volume: 0.01, entry: 2000, sl: 2010, tp: 1980, tpProvided: true,
    direction: 'Sell', risk: 1, planR: 2, resultR: -1
  }, 0.5);
  assert.equal(result.ok, true);
  assert.equal(result.status, 'closed');
  assert.equal(result.resultR, -1);
});

test('buy stop must be below entry', TradeRules => {
  assert.equal(TradeRules.validate({...validBuy, sl: 2000}, 0.5).ok, false);
  assert.equal(TradeRules.validate({...validBuy, sl: 2001}, 0.5).ok, false);
});

test('buy target must be above entry when provided', TradeRules => {
  assert.equal(TradeRules.validate({...validBuy, tp: 1999, tpProvided: true}, 0.5).ok, false);
  assert.equal(TradeRules.validate({...validBuy, tp: 2000, tpProvided: true}, 0.5).ok, false);
});

test('sell stop and target must be on the correct sides', TradeRules => {
  const base = {...validBuy, direction: 'Sell', sl: 2010, tp: 0};
  assert.equal(TradeRules.validate({...base, sl: 1999}, 0.5).ok, false);
  assert.equal(TradeRules.validate({...base, tp: 2001, tpProvided: true}, 0.5).ok, false);
  assert.equal(TradeRules.validate({...base, tp: 2000, tpProvided: true}, 0.5).ok, false);
});

test('zero risk or plan R entered explicitly is rejected', TradeRules => {
  assert.equal(TradeRules.validate({...validBuy, risk: 0, riskProvided: true}, 0.5).ok, false);
  assert.equal(TradeRules.validate({...validBuy, planR: 0, planRProvided: true}, 0.5).ok, false);
});

test('blank risk uses configured default and blank plan R auto-calculates', TradeRules => {
  const result = TradeRules.validate({...validBuy, tp: 2020, tpProvided: true}, 0.75);
  assert.equal(result.ok, true);
  assert.equal(result.risk, 0.75);
  assert.equal(result.planR, 2);
});

test('explicit zero target is rejected but blank target is allowed', TradeRules => {
  assert.equal(TradeRules.validate({...validBuy, tp: 0, tpProvided: true}, 0.5).ok, false);
  assert.equal(TradeRules.validate({...validBuy, tp: 0, tpProvided: false}, 0.5).ok, true);
});

test('result R may be negative, zero or pending but not non-finite', TradeRules => {
  assert.equal(TradeRules.validate({...validBuy, resultR: -2}, 0.5).ok, true);
  assert.equal(TradeRules.validate({...validBuy, resultR: 0}, 0.5).ok, true);
  assert.equal(TradeRules.validate({...validBuy, resultR: Infinity}, 0.5).ok, false);
});

test('pending results are excluded from closed-trade statistics', TradeRules => {
  const entries = [{r: 1}, {r: -0.5}, {r: null}, {}, {r: 0}];
  assert.deepEqual(TradeRules.closed(entries), [{r: 1}, {r: -0.5}, {r: 0}]);
  assert.equal(TradeRules.isClosed({r: null}), false);
});

test('volume precision is not guessed from a broker-specific lot step', TradeRules => {
  assert.equal(TradeRules.validate({...validBuy, volume: 0.013}, 0.5).ok, true);
});
