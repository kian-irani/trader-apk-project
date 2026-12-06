(function (root, factory) {
  const api = factory();
  if (typeof module === 'object' && module.exports) module.exports = api;
  if (root) root.TradeRules = api;
})(typeof globalThis !== 'undefined' ? globalThis : this, function () {
  'use strict';

  const finite = value => typeof value === 'number' && Number.isFinite(value);

  function validate(input, defaultRisk) {
    if (!input || typeof input !== 'object' || Array.isArray(input)) {
      return { ok: false, error: 'اطلاعات معامله معتبر نیست.' };
    }
    const volume = input.volume;
    const entry = input.entry;
    const sl = input.sl;
    const direction = input.direction;
    const tp = input.tp == null ? 0 : input.tp;
    const risk = input.risk == null ? defaultRisk : input.risk;
    const planR = input.planR == null
      ? (tp > 0 && finite(entry) && finite(sl) && entry !== sl
        ? Math.abs(tp - entry) / Math.abs(entry - sl) : 0)
      : input.planR;
    const resultR = input.resultR == null ? null : input.resultR;

    if (!finite(volume) || volume <= 0 || !finite(entry) || entry <= 0
        || !finite(sl) || sl <= 0) {
      return { ok: false, error: 'حجم، قیمت ورود و حد ضرر باید عدد مثبت باشند.' };
    }
    if (!finite(tp) || tp < 0 || (input.tpProvided === true && tp <= 0)) {
      return { ok: false, error: 'حد سود را خالی بگذار یا عدد مثبت وارد کن.' };
    }
    if (!finite(risk) || risk <= 0 || risk > 100) {
      return { ok: false, error: 'ریسک باید بیشتر از صفر و حداکثر ۱۰۰ درصد باشد.' };
    }
    if (!finite(planR) || (input.planRProvided === true && planR <= 0)) {
      return { ok: false, error: 'Plan R باید خالی یا عدد مثبت باشد.' };
    }
    if (resultR !== null && !finite(resultR)) {
      return { ok: false, error: 'Result R باید خالی یا عدد معتبر (با امکان مقدار منفی) باشد.' };
    }

    if (direction === 'Buy') {
      if (!(sl < entry)) return { ok: false, error: 'در معامله Buy، حد ضرر باید پایین‌تر از ورود باشد.' };
      if (tp > 0 && !(tp > entry)) return { ok: false, error: 'در معامله Buy، حد سود باید بالاتر از ورود باشد.' };
    } else if (direction === 'Sell') {
      if (!(sl > entry)) return { ok: false, error: 'در معامله Sell، حد ضرر باید بالاتر از ورود باشد.' };
      if (tp > 0 && !(tp < entry)) return { ok: false, error: 'در معامله Sell، حد سود باید پایین‌تر از ورود باشد.' };
    } else {
      return { ok: false, error: 'جهت معامله معتبر نیست.' };
    }

    return {
      ok: true,
      volume,
      entry,
      sl,
      tp,
      risk,
      planR,
      resultR,
      status: resultR === null ? 'pending_result' : 'closed'
    };
  }

  function isClosed(entry) {
    return !!entry && typeof entry.r === 'number' && Number.isFinite(entry.r);
  }

  function closed(entries) {
    return Array.isArray(entries) ? entries.filter(isClosed) : [];
  }

  return { validate, isClosed, closed };
});
