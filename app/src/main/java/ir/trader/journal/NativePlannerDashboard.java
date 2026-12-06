package ir.trader.journal;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import org.json.JSONArray;
import org.json.JSONObject;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import java.util.Locale;

/** Native overview of today's planner schedule with completion backed by existing WebView storage. */
public final class NativePlannerDashboard extends ScrollView {
    public interface OnPlannerDoneListener {
        void onSetDone(String taskKey, boolean done);
    }

    private final int ink = Color.rgb(232, 239, 245);
    private final int muted = Color.rgb(151, 169, 184);
    private final int surface = Color.rgb(23, 36, 49);
    private final int accent = Color.rgb(55, 214, 190);
    private final LinearLayout taskList;
    private final TextView date;
    private final TextView summary;
    private final TextView empty;
    private final Runnable onDetails;
    private final OnPlannerDoneListener onDone;
    private final List<CheckBox> doneBoxes = new ArrayList<>();
    private final Map<String, CheckBox> doneBoxesByKey = new HashMap<>();
    private String lastSnapshot = "";

    public NativePlannerDashboard(Context context, Runnable onDetails, OnPlannerDoneListener onDone) {
        super(context);
        this.onDetails = onDetails;
        this.onDone = onDone;
        setFillViewport(true);
        setBackgroundColor(Color.rgb(11, 20, 32));
        setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        setClipToPadding(false);
        setPadding(dp(16), dp(18), dp(16), dp(24));

        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        addView(root, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));

        TextView heading = text("برنامه روزانه", 21, ink, true);
        root.addView(heading, params(LayoutParams.MATCH_PARENT, dp(36)));
        date = text("در حال دریافت تاریخ…", 12, muted, false);
        root.addView(date, params(LayoutParams.MATCH_PARENT, dp(26)));

        LinearLayout summaryCard = card(context);
        summary = text("در حال دریافت فعالیت‌ها…", 14, accent, true);
        summaryCard.addView(summary, params(LayoutParams.MATCH_PARENT, dp(32)));
        root.addView(summaryCard, params(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));

        TextView listHeading = text("فعالیت‌های امروز", 14, accent, true);
        root.addView(listHeading, params(LayoutParams.WRAP_CONTENT, dp(38)));
        taskList = new LinearLayout(context);
        taskList.setOrientation(LinearLayout.VERTICAL);
        taskList.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        root.addView(taskList, params(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
        empty = text("برای امروز فعالیتی در برنامه ثبت نشده است.", 13, muted, false);
        empty.setGravity(Gravity.CENTER);

        LinearLayout note = card(context);
        TextView noteTitle = text("مدیریت برنامه", 14, ink, true);
        TextView noteBody = text("برای افزودن یا ویرایش فعالیت‌ها، تغییر وضعیت‌های دیگر و مشاهده نمای هفتگی وارد جزئیات شو.", 12, muted, false);
        note.addView(noteTitle, params(LayoutParams.MATCH_PARENT, dp(28)));
        note.addView(noteBody, params(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
        root.addView(note, params(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));

        Button details = new Button(context);
        details.setText("مدیریت فعالیت‌ها و نمای هفتگی");
        details.setTextSize(14);
        details.setTextColor(Color.rgb(11, 29, 34));
        details.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        details.setAllCaps(false);
        details.setBackground(round(accent, 14));
        details.setMinHeight(dp(52));
        details.setOnClickListener(v -> this.onDetails.run());
        LinearLayout.LayoutParams bp = params(LayoutParams.MATCH_PARENT, dp(54));
        bp.topMargin = dp(18);
        root.addView(details, bp);
    }

    public void update(String json) {
        try {
            if (json == null || json.length() > 16384 || json.equals(lastSnapshot)) return;
            JSONObject data = new JSONObject(json);
            JSONArray tasks = data.optJSONArray("tasks");
            int count = tasks == null ? 0 : tasks.length();
            int active = data.optInt("activeIndex", -1);
            if (count > 40 || active < -1 || active >= count
                    || data.optString("date", "").length() > 40) return;
            for (int i = 0; i < count; i++) {
                JSONObject task = tasks.optJSONObject(i);
                if (task == null || task.optString("key", "").trim().isEmpty()
                        || task.optString("key", "").length() > 160
                        || task.optString("time", "").length() > 32
                        || task.optString("title", "").length() > 100
                        || task.optString("detail", "").length() > 180
                        || !validStatus(task.optString("status", "planned"))) return;
            }

            lastSnapshot = json;
            date.setText(value(data, "date", "—"));
            taskList.removeAllViews();
            doneBoxes.clear();
            doneBoxesByKey.clear();
            if (count == 0) {
                taskList.addView(empty, params(LayoutParams.MATCH_PARENT, dp(70)));
                refreshSummary();
                return;
            }

            for (int i = 0; i < count; i++) {
                JSONObject task = tasks.optJSONObject(i);
                String key = value(task, "key", "");
                String status = value(task, "status", "planned");
                boolean done = "done".equals(status);
                boolean current = i == active && !done;
                LinearLayout item = card(getContext());
                if (current) item.setBackground(round(Color.rgb(29, 62, 65), 16));

                TextView time = text(value(task, "time", "—"), 11, current ? accent : muted, true);
                time.setTextDirection(View.TEXT_DIRECTION_LTR);
                TextView title = text(value(task, "title", "فعالیت بدون عنوان"), 14,
                        done ? muted : ink, true);
                String detailText = value(task, "detail", "");
                item.addView(time, params(LayoutParams.MATCH_PARENT, dp(24)));
                item.addView(title, params(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
                if (!detailText.isEmpty()) {
                    item.addView(text(detailText, 11, muted, false),
                            params(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
                }
                if (current) {
                    item.addView(text("در حال انجام", 10, accent, true),
                            params(LayoutParams.MATCH_PARENT, dp(22)));
                } else if (done) {
                    item.addView(text("انجام‌شده", 10, accent, true),
                            params(LayoutParams.MATCH_PARENT, dp(22)));
                } else if (!"planned".equals(status)) {
                    item.addView(text(statusLabel(status), 10, muted, true),
                            params(LayoutParams.MATCH_PARENT, dp(22)));
                }

                CheckBox complete = new CheckBox(getContext());
                complete.setText("انجام شد");
                complete.setTextSize(12);
                complete.setTextColor(done ? accent : ink);
                complete.setTextDirection(View.TEXT_DIRECTION_RTL);
                complete.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
                complete.setMinHeight(dp(42));
                complete.setButtonTintList(ColorStateList.valueOf(accent));
                complete.setChecked(done);
                bindDoneBox(complete, key);
                doneBoxes.add(complete);
                doneBoxesByKey.put(key, complete);
                item.addView(complete, params(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));

                LinearLayout.LayoutParams ip = params(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
                ip.bottomMargin = dp(8);
                taskList.addView(item, ip);
            }
            refreshSummary();
        } catch (Exception ignored) {
            // Keep the last valid schedule if a malformed snapshot arrives.
        }
    }

    public void setDoneState(String taskKey, boolean done) {
        CheckBox box = doneBoxesByKey.get(taskKey);
        if (box == null || box.isChecked() == done) return;
        box.setOnCheckedChangeListener(null);
        box.setChecked(done);
        box.setTextColor(done ? accent : ink);
        bindDoneBox(box, taskKey);
        refreshSummary();
    }

    private void bindDoneBox(CheckBox box, String taskKey) {
        box.setOnCheckedChangeListener((button, checked) -> {
            button.setTextColor(checked ? accent : ink);
            refreshSummary();
            if (onDone != null) onDone.onSetDone(taskKey, checked);
        });
    }

    private void refreshSummary() {
        int done = 0;
        for (CheckBox box : doneBoxes) if (box.isChecked()) done++;
        int total = doneBoxes.size();
        summary.setText(NumberFormat.getInstance(new Locale("fa", "IR")).format(total)
                + " فعالیت · " + NumberFormat.getInstance(new Locale("fa", "IR")).format(done)
                + " انجام‌شده");
        empty.setVisibility(total == 0 ? View.VISIBLE : View.GONE);
    }

    private boolean validStatus(String status) {
        return "planned".equals(status) || "started".equals(status) || "done".equals(status)
                || "skipped".equals(status) || "cancelled".equals(status)
                || "rescheduled".equals(status);
    }

    private String statusLabel(String status) {
        switch (status) {
            case "started": return "شروع‌شده";
            case "skipped": return "ردشده";
            case "cancelled": return "لغوشده";
            case "rescheduled": return "نیازمند زمان‌بندی مجدد";
            default: return "برنامه‌ریزی‌شده";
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
        view.setPadding(dp(14), dp(11), dp(14), dp(11));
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
