package ir.trader.journal;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.Locale;

/** Read-only native performance summary; detailed analytics remain in the journal reports screen. */
public final class NativeReportsDashboard extends ScrollView {
    private final int ink = Color.rgb(232, 239, 245);
    private final int muted = Color.rgb(151, 169, 184);
    private final int surface = Color.rgb(23, 36, 49);
    private final int accent = Color.rgb(55, 214, 190);
    private final int positive = Color.rgb(67, 207, 151);
    private final int negative = Color.rgb(255, 112, 112);
    private final TextView date;
    private final TextView total;
    private final TextView winRate;
    private final TextView net;
    private final TextView expectancy;
    private final TextView profitFactor;
    private final TextView drawdown;
    private final TextView recent;
    private final LinearLayout windows;
    private final TextView empty;

    public NativeReportsDashboard(Context context, Runnable onDetails) {
        super(context);
        setFillViewport(true);
        setBackgroundColor(Color.rgb(11, 20, 32));
        setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        setClipToPadding(false);
        setPadding(dp(16), dp(18), dp(16), dp(24));

        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        addView(root, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));

        root.addView(text("گزارش عملکرد", 21, ink, true), params(LayoutParams.MATCH_PARENT, dp(36)));
        date = text("در حال دریافت تاریخ…", 12, muted, false);
        root.addView(date, params(LayoutParams.MATCH_PARENT, dp(26)));

        LinearLayout summary = card();
        total = text("تعداد معاملات: —", 14, ink, true);
        winRate = text("نرخ برد: —", 13, muted, false);
        net = text("جمع R: —", 15, accent, true);
        expectancy = text("Expectancy: —", 12, muted, false);
        profitFactor = text("Profit Factor: —", 12, muted, false);
        drawdown = text("حداکثر Drawdown: —", 12, muted, false);
        summary.addView(total, params(LayoutParams.MATCH_PARENT, dp(30)));
        summary.addView(winRate, params(LayoutParams.MATCH_PARENT, dp(27)));
        summary.addView(net, params(LayoutParams.MATCH_PARENT, dp(30)));
        summary.addView(expectancy, params(LayoutParams.MATCH_PARENT, dp(25)));
        summary.addView(profitFactor, params(LayoutParams.MATCH_PARENT, dp(25)));
        summary.addView(drawdown, params(LayoutParams.MATCH_PARENT, dp(25)));
        root.addView(summary, params(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));

        recent = text("۳۰ روز اخیر: —", 13, accent, true);
        LinearLayout recentCard = card();
        recentCard.addView(recent, params(LayoutParams.MATCH_PARENT, dp(30)));
        root.addView(recentCard, params(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));

        root.addView(text("عملکرد به تفکیک پنجره", 16, ink, true),
                params(LayoutParams.MATCH_PARENT, dp(36)));
        empty = text("برای نمایش آمار، معاملات ژورنال را ثبت کن.", 12, muted, false);
        root.addView(empty, params(LayoutParams.MATCH_PARENT, dp(30)));
        windows = new LinearLayout(context);
        windows.setOrientation(LinearLayout.VERTICAL);
        windows.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        root.addView(windows, params(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));

        Button details = new Button(context);
        details.setText("باز کردن گزارش کامل و تحلیل‌ها");
        details.setTextSize(14);
        details.setTextColor(Color.rgb(11, 29, 34));
        details.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        details.setAllCaps(false);
        details.setBackground(round(accent, 14));
        details.setMinHeight(dp(52));
        details.setOnClickListener(v -> onDetails.run());
        LinearLayout.LayoutParams bp = params(LayoutParams.MATCH_PARENT, dp(54));
        bp.topMargin = dp(18);
        root.addView(details, bp);
    }

    public void update(String json) {
        try {
            JSONObject data = new JSONObject(json == null ? "{}" : json);
            JSONArray groups = data.optJSONArray("windows");
            if (groups == null || groups.length() > 6 || data.optString("date", "").length() > 40
                    || data.optString("profitFactor", "").length() > 16) return;
            for (int i = 0; i < groups.length(); i++) {
                JSONObject group = groups.optJSONObject(i);
                if (group == null || group.optString("name", "").length() > 40) return;
            }
            date.setText(value(data, "date", "—"));
            total.setText("بسته‌شده: " + data.optInt("totalTrades", 0)
                    + " · در انتظار نتیجه: " + data.optInt("pendingCount", 0));
            winRate.setText("نرخ برد: " + data.optInt("winRate", 0) + "٪");
            double netR = number(data, "netR");
            net.setText("جمع R: " + decimal(data, "netR") + "R");
            net.setTextColor(netR >= 0 ? positive : negative);
            expectancy.setText("Expectancy: " + decimal(data, "expectancy") + "R");
            profitFactor.setText("Profit Factor: " + value(data, "profitFactor", "—"));
            drawdown.setText("حداکثر Drawdown: −" + decimal(data, "drawdown") + "R");
            recent.setText("۳۰ روز: " + data.optInt("monthTrades", 0) + " بسته‌شده · "
                    + data.optInt("monthPendingCount", 0) + " در انتظار · "
                    + decimal(data, "monthNetR") + "R");
            windows.removeAllViews();
            for (int i = 0; i < groups.length(); i++) {
                JSONObject group = groups.optJSONObject(i);
                LinearLayout row = card();
                row.addView(text(value(group, "name", "—") + " · "
                        + group.optInt("count", 0) + " معامله", 13, ink, true),
                        params(LayoutParams.MATCH_PARENT, dp(28)));
                TextView result = text(decimal(group, "netR") + "R · برد "
                        + group.optInt("winRate", 0) + "٪", 12,
                        number(group, "netR") >= 0 ? positive : negative, true);
                row.addView(result, params(LayoutParams.MATCH_PARENT, dp(26)));
                windows.addView(row, params(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
            }
            empty.setVisibility(groups.length() == 0 ? View.VISIBLE : View.GONE);
        } catch (Exception ignored) {
            // Keep the last valid report snapshot if a malformed payload arrives.
        }
    }

    private double number(JSONObject data, String key) {
        double value = data.optDouble(key, 0);
        return Double.isNaN(value) || Double.isInfinite(value) ? 0 : value;
    }

    private String decimal(JSONObject data, String key) {
        return String.format(Locale.US, "%.2f", number(data, key));
    }

    private String value(JSONObject data, String key, String fallback) {
        String result = data.optString(key, fallback);
        return result == null || result.trim().isEmpty() ? fallback : result;
    }

    private LinearLayout card() {
        LinearLayout view = new LinearLayout(getContext());
        view.setOrientation(LinearLayout.VERTICAL);
        view.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        view.setPadding(dp(14), dp(9), dp(14), dp(9));
        view.setBackground(round(surface, 16));
        return view;
    }

    private TextView text(String value, float size, int color, boolean bold) {
        TextView view = new TextView(getContext());
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        view.setGravity(Gravity.CENTER_VERTICAL | Gravity.RIGHT);
        view.setTextDirection(View.TEXT_DIRECTION_RTL);
        if (bold) view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return view;
    }

    private GradientDrawable round(int color, int radius) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(dp(radius));
        return shape;
    }

    private LinearLayout.LayoutParams params(int width, int height) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(width, height);
        p.bottomMargin = dp(8);
        return p;
    }

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
