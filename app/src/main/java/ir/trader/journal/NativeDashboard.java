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
import org.json.JSONObject;

/** Read-only native home dashboard. All displayed values are supplied by the existing app UI. */
public final class NativeDashboard extends ScrollView {
    private final int ink = Color.rgb(232, 239, 245);
    private final int muted = Color.rgb(151, 169, 184);
    private final int surface = Color.rgb(23, 36, 49);
    private final int accent = Color.rgb(55, 214, 190);
    private final TextView clock;
    private final TextView date;
    private final TextView market;
    private final TextView nextLabel;
    private final TextView nextTitle;
    private final TextView nextTime;
    private final TextView sleep;
    private final TextView activities;
    private final TextView session;
    private final TextView sleepState;

    public NativeDashboard(Context context, Runnable onDetails) {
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

        TextView heading = text("نمای کلی امروز", 21, ink, true);
        root.addView(heading, params(WRAP, dp(36)));
        TextView subtitle = text("برنامه و وضعیت بازار به وقت تهران", 12, muted, false);
        root.addView(subtitle, params(WRAP, dp(28)));

        LinearLayout timeCard = card(context);
        clock = text("--:--", 38, ink, true);
        clock.setTextDirection(View.TEXT_DIRECTION_LTR);
        clock.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        date = text("در حال دریافت تاریخ…", 13, muted, false);
        timeCard.addView(clock, params(MATCH, dp(52)));
        timeCard.addView(date, params(MATCH, dp(28)));
        root.addView(timeCard, params(MATCH, WRAP));

        TextView marketTitle = text("وضعیت بازار", 13, accent, true);
        root.addView(marketTitle, params(WRAP, dp(32)));
        LinearLayout marketCard = card(context);
        market = text("در حال محاسبه پنجره بازار…", 13, ink, false);
        market.setGravity(Gravity.CENTER_VERTICAL);
        marketCard.addView(market, params(MATCH, WRAP));
        root.addView(marketCard, params(MATCH, WRAP));

        TextView focusHeading = text("اقدام بعدی", 13, accent, true);
        root.addView(focusHeading, params(WRAP, dp(38)));
        LinearLayout focusCard = card(context);
        nextLabel = text("اقدام بعدی", 11, muted, false);
        nextTitle = text("در حال دریافت برنامه…", 18, ink, true);
        nextTime = text("—", 13, accent, true);
        focusCard.addView(nextLabel, params(MATCH, dp(24)));
        focusCard.addView(nextTitle, params(MATCH, WRAP));
        focusCard.addView(nextTime, params(MATCH, dp(30)));
        root.addView(focusCard, params(MATCH, WRAP));

        TextView summaryHeading = text("خلاصه امروز", 13, accent, true);
        root.addView(summaryHeading, params(WRAP, dp(38)));
        LinearLayout summary = new LinearLayout(context);
        summary.setOrientation(LinearLayout.HORIZONTAL);
        summary.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        sleep = summaryValue(context, summary, "خواب برنامه‌ریزی‌شده");
        activities = summaryValue(context, summary, "فعالیت‌ها");
        session = summaryValue(context, summary, "سشن");
        root.addView(summary, params(MATCH, dp(108)));

        LinearLayout sleepCard = card(context);
        TextView sleepTitle = text("پیگیری خواب", 14, ink, true);
        sleepState = text("برای ثبت یا اصلاح خواب، جزئیات را باز کن.", 12, muted, false);
        sleepCard.addView(sleepTitle, params(MATCH, dp(26)));
        sleepCard.addView(sleepState, params(MATCH, WRAP));
        root.addView(sleepCard, params(MATCH, WRAP));

        Button details = new Button(context);
        details.setText("جزئیات برنامه، خواب و چک‌لیست");
        details.setTextSize(14);
        details.setTextColor(Color.rgb(11, 29, 34));
        details.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        details.setAllCaps(false);
        details.setBackground(round(accent, 14));
        details.setMinHeight(dp(52));
        details.setOnClickListener(v -> onDetails.run());
        LinearLayout.LayoutParams buttonParams = params(MATCH, dp(54));
        buttonParams.topMargin = dp(18);
        root.addView(details, buttonParams);
    }

    private TextView summaryValue(Context context, LinearLayout row, String label) {
        LinearLayout tile = new LinearLayout(context);
        tile.setOrientation(LinearLayout.VERTICAL);
        tile.setGravity(Gravity.CENTER_VERTICAL);
        tile.setPadding(dp(9), dp(8), dp(9), dp(8));
        tile.setBackground(round(surface, 14));
        TextView value = text("—", 15, ink, true);
        value.setGravity(Gravity.CENTER);
        TextView caption = text(label, 10, muted, false);
        caption.setGravity(Gravity.CENTER);
        tile.addView(value, params(MATCH, dp(35)));
        tile.addView(caption, params(MATCH, dp(28)));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(100), 1f);
        p.setMargins(dp(3), 0, dp(3), 0);
        row.addView(tile, p);
        return value;
    }

    public void update(String json) {
        try {
            JSONObject data = new JSONObject(json == null ? "{}" : json);
            clock.setText(value(data, "clock", "--:--"));
            date.setText(value(data, "date", "—"));
            market.setText(value(data, "market", "—"));
            nextLabel.setText(value(data, "nextLabel", "اقدام بعدی"));
            nextTitle.setText(value(data, "nextTitle", "برنامه‌ای ثبت نشده"));
            nextTime.setText(value(data, "nextTime", "—"));
            sleep.setText(value(data, "sleep", "—"));
            activities.setText(value(data, "activities", "—"));
            session.setText(value(data, "session", "—"));
            sleepState.setText(value(data, "sleepState", "برای ثبت یا اصلاح خواب، جزئیات را باز کن."));
        } catch (Exception ignored) {
            // Keep the last valid snapshot; malformed bridge data never clears the dashboard.
        }
    }

    private String value(JSONObject data, String key, String fallback) {
        String result = data.optString(key, fallback);
        return result == null || result.trim().isEmpty() ? fallback : result;
    }

    private LinearLayout card(Context context) {
        LinearLayout view = new LinearLayout(context);
        view.setOrientation(LinearLayout.VERTICAL);
        view.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        view.setPadding(dp(15), dp(12), dp(15), dp(12));
        view.setBackground(round(surface, 18));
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

    private static final int MATCH = LayoutParams.MATCH_PARENT;
    private static final int WRAP = LayoutParams.WRAP_CONTENT;
}
