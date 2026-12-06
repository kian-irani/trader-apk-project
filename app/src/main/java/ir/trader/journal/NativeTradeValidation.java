package ir.trader.journal;

/** Shared product rules for manual journal entries; this class never submits broker orders. */
public final class NativeTradeValidation {
    private NativeTradeValidation() { }

    public static String validate(Double volume, Double entry, Double stop, Double target,
                                   String direction, Double risk, Double planR, Double resultR) {
        if (!positive(volume) || !positive(entry) || !positive(stop)) {
            return "حجم، قیمت ورود و حد ضرر باید عدد مثبت باشند.";
        }
        if (target != null && !positive(target)) {
            return "حد سود را خالی بگذار یا عدد مثبت وارد کن.";
        }
        if (risk != null && (!Double.isFinite(risk) || risk <= 0 || risk > 100)) {
            return "ریسک باید بیشتر از صفر و حداکثر ۱۰۰ درصد باشد.";
        }
        if (planR != null && (!Double.isFinite(planR) || planR <= 0)) {
            return "Plan R باید خالی یا عدد مثبت باشد.";
        }
        if (resultR != null && !Double.isFinite(resultR)) {
            return "Result R باید خالی یا عدد معتبر (با امکان مقدار منفی) باشد.";
        }
        if ("Buy".equals(direction)) {
            if (!(stop < entry)) return "در معامله Buy، حد ضرر باید پایین‌تر از ورود باشد.";
            if (target != null && !(target > entry)) {
                return "در معامله Buy، حد سود باید بالاتر از ورود باشد.";
            }
        } else if ("Sell".equals(direction)) {
            if (!(stop > entry)) return "در معامله Sell، حد ضرر باید بالاتر از ورود باشد.";
            if (target != null && !(target < entry)) {
                return "در معامله Sell، حد سود باید پایین‌تر از ورود باشد.";
            }
        } else {
            return "جهت معامله معتبر نیست.";
        }
        return null;
    }

    private static boolean positive(Double value) {
        return value != null && Double.isFinite(value) && value > 0;
    }
}
