package ir.trader.journal;

import android.content.Context;
import android.graphics.Color;
import android.content.res.ColorStateList;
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
import java.util.Locale;
import java.util.HashMap;
import java.util.Map;

/** Native checklist controls backed by the existing WebView/localStorage event handlers. */
public final class NativeChecklistDashboard extends ScrollView {
    public interface OnChecklistToggleListener {
        void onToggle(String groupId, int itemIndex, boolean checked);
    }
    private final int ink = Color.rgb(232, 239, 245);
    private final int muted = Color.rgb(151, 169, 184);
    private final int surface = Color.rgb(23, 36, 49);
    private final int accent = Color.rgb(55, 214, 190);
    private final LinearLayout groups;
    private final TextView date;
    private final TextView progress;
    private final TextView empty;
    private final OnChecklistToggleListener onToggle;
    private final Map<String, LinearLayout> groupViews = new HashMap<>();
    private final Map<String, TextView> groupCountViews = new HashMap<>();
    private final Map<String, Integer> groupTotals = new HashMap<>();
    private final Map<String, java.util.List<CheckBox>> groupBoxes = new HashMap<>();

    public NativeChecklistDashboard(Context context, Runnable onDetails, OnChecklistToggleListener onToggle) {
        super(context);
        this.onToggle = onToggle;
        setFillViewport(true);
        setBackgroundColor(Color.rgb(11, 20, 32));
        setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        setClipToPadding(false);
        setPadding(dp(16), dp(18), dp(16), dp(24));

        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        addView(root, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));

        root.addView(text("چک‌لیست‌های روزانه", 21, ink, true),
                params(LayoutParams.MATCH_PARENT, dp(36)));
        date = text("در حال دریافت تاریخ…", 12, muted, false);
        root.addView(date, params(LayoutParams.MATCH_PARENT, dp(26)));

        LinearLayout summary = card(context);
        progress = text("در حال دریافت وضعیت…", 15, accent, true);
        summary.addView(progress, params(LayoutParams.MATCH_PARENT, dp(34)));
        root.addView(summary, params(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));

        empty = text("هنوز اطلاعات چک‌لیست دریافت نشده است.", 13, muted, false);
        empty.setGravity(Gravity.CENTER);
        root.addView(empty, params(LayoutParams.MATCH_PARENT, dp(54)));

        groups = new LinearLayout(context);
        groups.setOrientation(LinearLayout.VERTICAL);
        groups.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        root.addView(groups, params(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));

        Button details = new Button(context);
        details.setText("باز کردن و ویرایش چک‌لیست‌ها");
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
            JSONArray sections = data.optJSONArray("groups");
            if (sections == null || sections.length() > 6) return;
            int validatedItems = 0;
            for (int i = 0; i < sections.length(); i++) {
                JSONObject section = sections.optJSONObject(i);
                if (section == null) return;
                String title = section.optString("title", "");
                String groupId = section.optString("id", "");
                JSONArray items = section.optJSONArray("items");
                if (!groupId.matches("c[0-5]") || title.length() > 80
                        || items == null || items.length() > 30) return;
                validatedItems += items.length();
                if (validatedItems > 100) return;
                for (int j = 0; j < items.length(); j++) {
                    JSONObject item = items.optJSONObject(j);
                    if (item == null) return;
                    String label = item.optString("label", "");
                    if (label.trim().isEmpty() || label.length() > 180
                            || item.optInt("index", -1) != j
                            || !item.has("checked") || !(item.opt("checked") instanceof Boolean)) return;
                }
            }
            String dateValue = data.optString("date", "—");
            if (dateValue.length() > 40) return;
            date.setText(value(data, "date", "—"));
            groups.removeAllViews();
            groupViews.clear(); groupCountViews.clear(); groupTotals.clear(); groupBoxes.clear();
            int total = 0, done = 0, visibleGroups = 0;
            {
                for (int i = 0; i < sections.length(); i++) {
                    JSONObject section = sections.optJSONObject(i);
                    if (section == null) continue;
                    String title = value(section, "title", "چک‌لیست");
                    JSONArray items = section.optJSONArray("items");
                    if (items == null || items.length() == 0) continue;
                    LinearLayout group = card(getContext());
                    LinearLayout header = new LinearLayout(getContext());
                    header.setOrientation(LinearLayout.HORIZONTAL);
                    header.setGravity(Gravity.CENTER_VERTICAL);
                    header.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
                    TextView heading = text(title, 14, ink, true);
                    header.addView(heading, new LinearLayout.LayoutParams(0, dp(30), 1f));
                    int groupDone = 0;
                    for (int j = 0; j < items.length(); j++) {
                        JSONObject item = items.optJSONObject(j);
                        if (item != null && item.optBoolean("checked", false)) groupDone++;
                    }
                    TextView count = text(NumberFormat.getInstance(new Locale("fa", "IR"))
                            .format(groupDone) + "/" + NumberFormat.getInstance(new Locale("fa", "IR"))
                            .format(items.length()), 11, accent, true);
                    header.addView(count, params(LayoutParams.WRAP_CONTENT, dp(30)));
                    group.addView(header, params(LayoutParams.MATCH_PARENT, dp(34)));
                    final String stableGroupId = section.optString("id", "");
                    java.util.List<CheckBox> boxes = new java.util.ArrayList<>();
                    for (int j = 0; j < items.length(); j++) {
                        JSONObject item = items.optJSONObject(j);
                        if (item == null) continue;
                        String label = value(item, "label", "");
                        if (label.isEmpty()) continue;
                        final int itemIndex = item.optInt("index", j);
                        CheckBox checkbox = new CheckBox(getContext());
                        checkbox.setText(label);
                        checkbox.setTextSize(12);
                        checkbox.setTextColor(item.optBoolean("checked", false) ? muted : ink);
                        checkbox.setTextDirection(View.TEXT_DIRECTION_RTL);
                        checkbox.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
                        checkbox.setMinHeight(dp(44));
                        checkbox.setButtonTintList(ColorStateList.valueOf(accent));
                        checkbox.setChecked(item.optBoolean("checked", false));
                        bindCheckBox(checkbox, stableGroupId, itemIndex);
                        boxes.add(checkbox);
                        group.addView(checkbox, params(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
                    }
                    groups.addView(group, params(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
                    groupViews.put(stableGroupId, group);
                    groupCountViews.put(stableGroupId, count);
                    groupTotals.put(stableGroupId, items.length());
                    groupBoxes.put(stableGroupId, boxes);
                    total += items.length();
                    done += groupDone;
                    visibleGroups++;
                }
            }
            refreshProgress();
            empty.setVisibility(visibleGroups == 0 ? View.VISIBLE : View.GONE);
        } catch (Exception ignored) {
            // Keep the last valid checklist snapshot on malformed bridge input.
        }
    }

    public void setItemChecked(String groupId, int itemIndex, boolean checked) {
        java.util.List<CheckBox> boxes = groupBoxes.get(groupId);
        if (boxes == null || itemIndex < 0 || itemIndex >= boxes.size()) return;
        CheckBox box = boxes.get(itemIndex);
        if (box.isChecked() == checked) return;
        box.setOnCheckedChangeListener(null);
        box.setChecked(checked);
        box.setTextColor(checked ? muted : ink);
        bindCheckBox(box, groupId, itemIndex);
        refreshProgress();
    }

    private void bindCheckBox(CheckBox checkbox, String groupId, int itemIndex) {
        checkbox.setOnCheckedChangeListener((button, isChecked) -> {
            button.setTextColor(isChecked ? muted : ink);
            refreshProgress();
            if (onToggle != null) onToggle.onToggle(groupId, itemIndex, isChecked);
        });
    }

    private void refreshProgress() {
        int total = 0, done = 0, visibleGroups = 0;
        for (Map.Entry<String, LinearLayout> entry : groupViews.entrySet()) {
            String id = entry.getKey();
            LinearLayout group = entry.getValue();
            int groupTotal = groupTotals.containsKey(id) ? groupTotals.get(id) : 0;
            int groupDone = 0;
            for (int i = 1; i < group.getChildCount(); i++) {
                View child = group.getChildAt(i);
                if (child instanceof CheckBox && ((CheckBox) child).isChecked()) groupDone++;
            }
            TextView count = groupCountViews.get(id);
            if (count != null) count.setText(NumberFormat.getInstance(new Locale("fa", "IR"))
                    .format(groupDone) + "/" + NumberFormat.getInstance(new Locale("fa", "IR"))
                    .format(groupTotal));
            total += groupTotal;
            done += groupDone;
            visibleGroups++;
        }
        progress.setText(NumberFormat.getInstance(new Locale("fa", "IR")).format(done)
                + " از " + NumberFormat.getInstance(new Locale("fa", "IR")).format(total)
                + " مورد انجام شده · " + NumberFormat.getInstance(new Locale("fa", "IR"))
                .format(visibleGroups) + " گروه");
    }

    private String value(JSONObject data, String key, String fallback) {
        String result = data.optString(key, fallback);
        return result == null || result.trim().isEmpty() ? fallback : result;
    }

    private LinearLayout card(Context context) {
        LinearLayout view = new LinearLayout(context);
        view.setOrientation(LinearLayout.VERTICAL);
        view.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        view.setPadding(dp(14), dp(10), dp(14), dp(10));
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
