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
import java.text.NumberFormat;
import java.util.Locale;

/** Read-only native trading overview; all trade edits remain in the existing journal screen. */
public final class NativeTradingDashboard extends ScrollView {
    private final int ink = Color.rgb(232, 239, 245);
    private final int muted = Color.rgb(151, 169, 184);
    private final int surface = Color.rgb(23, 36, 49);
    private final int accent = Color.rgb(55, 214, 190);
    private final int positive = Color.rgb(67, 207, 151);
    private final int negative = Color.rgb(255, 112, 112);
    private final LinearLayout openRows;
    private final LinearLayout recentRows;
    private final TextView date;
    private final TextView todaySummary;
    private final TextView winRate;
    private final TextView riskState;
    private final TextView emptyOpen;
    private final TextView emptyRecent;
    private final Runnable onNewTrade;

    public NativeTradingDashboard(Context context, Runnable onDetails, Runnable onNewTrade) {
        super(context);
        this.onNewTrade = onNewTrade;
        setFillViewport(true);
        setBackgroundColor(Color.rgb(11, 20, 32));
        setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        setClipToPadding(false);
        setPadding(dp(16), dp(18), dp(16), dp(24));

        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        addView(root, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));

        root.addView(text("ترید و ژورنال", 21, ink, true), params(LayoutParams.MATCH_PARENT, dp(36)));
        date = text("در حال دریافت تاریخ…", 12, muted, false);
        root.addView(date, params(LayoutParams.MATCH_PARENT, dp(26)));

        LinearLayout summary = card();
        todaySummary = text("امروز: —", 16, accent, true);
        winRate = text("نرخ برد امروز: —", 13, ink, false);
        riskState = text("وضعیت ریسک: —", 13, muted, true);
        summary.addView(todaySummary, params(LayoutParams.MATCH_PARENT, dp(34)));
        summary.addView(winRate, params(LayoutParams.MATCH_PARENT, dp(28)));
        summary.addView(riskState, params(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
        root.addView(summary, params(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));

        root.addView(text("پوزیشن‌های باز", 16, ink, true), params(LayoutParams.MATCH_PARENT, dp(34)));
        emptyOpen = text("پوزیشن بازی ثبت نشده است.", 12, muted, false);
        root.addView(emptyOpen, params(LayoutParams.MATCH_PARENT, dp(30)));
        openRows = new LinearLayout(context);
        openRows.setOrientation(LinearLayout.VERTICAL);
        openRows.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        root.addView(openRows, params(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));

        root.addView(text("معاملات اخیر", 16, ink, true), params(LayoutParams.MATCH_PARENT, dp(34)));
        emptyRecent = text("هنوز معامله بسته‌شده‌ای در ژورنال نیست.", 12, muted, false);
        root.addView(emptyRecent, params(LayoutParams.MATCH_PARENT, dp(30)));
        recentRows = new LinearLayout(context);
        recentRows.setOrientation(LinearLayout.VERTICAL);
        recentRows.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        root.addView(recentRows, params(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));

        Button newTrade = new Button(context);
        newTrade.setText("ثبت معامله جدید");
        newTrade.setTextSize(14);
        newTrade.setTextColor(Color.rgb(11, 29, 34));
        newTrade.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        newTrade.setAllCaps(false);
        newTrade.setBackground(round(accent, 14));
        newTrade.setMinHeight(dp(52));
        newTrade.setOnClickListener(v -> this.onNewTrade.run());
        LinearLayout.LayoutParams np = params(LayoutParams.MATCH_PARENT, dp(54));
        np.topMargin = dp(18);
        root.addView(newTrade, np);

        Button details = new Button(context);
        details.setText("باز کردن فرم کامل ترید و تصاویر");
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
            JSONArray open = data.optJSONArray("open");
            JSONArray recent = data.optJSONArray("recent");
            if (open == null || recent == null || open.length() > 10 || recent.length() > 5) return;
            if (data.optString("date", "").length() > 40
                    || data.optString("riskStatus", "").length() > 180) return;
            for (int i = 0; i < open.length(); i++) {
                JSONObject item = open.optJSONObject(i);
                if (item == null || item.optString("symbol", "").length() > 24
                        || item.optString("direction", "").length() > 12
                        || item.optString("window", "").length() > 40) return;
            }
            for (int i = 0; i < recent.length(); i++) {
                JSONObject item = recent.optJSONObject(i);
                if (item == null || item.optString("symbol", "").length() > 24
                        || item.optString("direction", "").length() > 12
                        || item.optString("window", "").length() > 40) return;
            }
            date.setText(value(data, "date", "—"));
            todaySummary.setText("امروز: " + integer(data, "todayCount") + " رکورد · "
                    + integer(data, "todayClosedCount") + " بسته‌شده · "
                    + integer(data, "todayPendingCount") + " در انتظار · "
                    + decimal(data, "todayR") + "R");
            winRate.setText("نرخ برد امروز: " + integer(data, "todayWinRate") + "٪ · پوزیشن باز: "
                    + open.length());
            String risk = value(data, "riskStatus", "محدودیت ریسک: نامشخص");
            riskState.setText(risk);
            riskState.setTextColor(data.optBoolean("stopped", false) ? negative
                    : data.optBoolean("warning", false) ? Color.rgb(255, 190, 90) : muted);

            openRows.removeAllViews();
            for (int i = 0; i < open.length(); i++) {
                JSONObject item = open.optJSONObject(i);
                LinearLayout row = card();
                row.addView(text(value(item, "symbol", "—") + " · "
                        + value(item, "direction", "—") + " · " + value(item, "window", "—"),
                        13, ink, true), params(LayoutParams.MATCH_PARENT, dp(30)));
                row.addView(text("ورود " + value(item, "entry", "—") + " · SL "
                        + value(item, "sl", "—") + " · TP " + value(item, "tp", "—")
                        + " · ریسک " + value(item, "risk", "—") + "٪", 11, muted, false),
                        params(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
                openRows.addView(row, params(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
            }
            emptyOpen.setVisibility(open.length() == 0 ? View.VISIBLE : View.GONE);

            recentRows.removeAllViews();
            for (int i = 0; i < recent.length(); i++) {
                JSONObject item = recent.optJSONObject(i);
                boolean pending = item.isNull("resultR");
                double result = item.optDouble("resultR", 0);
                LinearLayout row = card();
                row.addView(text(value(item, "symbol", "—") + " · "
                        + value(item, "direction", "—") + " · " + value(item, "window", "—"),
                        13, ink, true), params(LayoutParams.MATCH_PARENT, dp(28)));
                TextView resultView = text(value(item, "date", "—") + " · "
                        + (pending ? "در انتظار نتیجه" : decimal(item, "resultR") + "R"),
                        12, pending ? muted : result >= 0 ? positive : negative, true);
                row.addView(resultView, params(LayoutParams.MATCH_PARENT, dp(26)));
                recentRows.addView(row, params(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
            }
            emptyRecent.setVisibility(recent.length() == 0 ? View.VISIBLE : View.GONE);
        } catch (Exception ignored) {
            // Keep the last valid trading snapshot if a malformed payload arrives.
        }
    }

    private String integer(JSONObject data, String key) {
        return NumberFormat.getIntegerInstance(new Locale("fa", "IR")).format(data.optInt(key, 0));
    }

    private String decimal(JSONObject data, String key) {
        double value = data.optDouble(key, 0);
        if (Double.isNaN(value) || Double.isInfinite(value)) return "—";
        return String.format(Locale.US, "%.2f", value);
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
