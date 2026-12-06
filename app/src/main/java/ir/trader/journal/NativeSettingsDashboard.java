package ir.trader.journal;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import java.text.DateFormat;
import java.util.Date;

/** Fully native Android settings and permission center. */
public final class NativeSettingsDashboard extends ScrollView {
    public interface Listener {
        void onRequestAppNotifications();
        void onOpenMtNotificationAccess();
        void onAutoJournalChanged(boolean enabled);
        void onClearPendingQueue();
        void onOpenHealthConnectSettings();
        void onHealthAutoSyncChanged(boolean enabled);
        void onImportHealthSleep();
        void onReviewOnboarding();
        void onOpenTradingSettings();
        void onOpenSleepSettings();
    }

    private final int ink = Color.rgb(232, 239, 245);
    private final int muted = Color.rgb(151, 169, 184);
    private final int surface = Color.rgb(23, 36, 49);
    private final int accent = Color.rgb(55, 214, 190);
    private final Listener listener;
    private final TextView appNotificationStatus;
    private final TextView mtPermissionStatus;
    private final TextView mtQueueStatus;
    private final Button clearQueueButton;
    private final TextView healthStatus;
    private final Switch autoJournal;
    private final Switch healthAutoSync;
    private final Button healthImport;
    private final TextView healthImportStatus;

    public NativeSettingsDashboard(Context context, Listener listener) {
        super(context);
        this.listener = listener;
        setFillViewport(true);
        setBackgroundColor(Color.rgb(11, 20, 32));
        setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        setClipToPadding(false);
        setPadding(dp(16), dp(18), dp(16), dp(26));

        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        addView(root, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));

        root.addView(text("تنظیمات برنامه", 22, ink, true), params(MATCH, dp(40)));
        root.addView(text("مدیریت دسترسی‌ها و اتصال سرویس‌ها", 12, muted, false), params(MATCH, dp(28)));

        LinearLayout notifications = card(context);
        notifications.addView(heading("اعلان‌های برنامه"), params(MATCH, dp(30)));
        appNotificationStatus = text("در حال بررسی مجوز اعلان…", 12, muted, false);
        notifications.addView(appNotificationStatus, params(MATCH, WRAP));
        notifications.addView(actionButton("فعال‌سازی / مدیریت اعلان‌های برنامه", () -> listener.onRequestAppNotifications()), params(MATCH, dp(48)));
        root.addView(notifications, params(MATCH, WRAP));

        LinearLayout mt = card(context);
        mt.addView(heading("MetaTrader 5 · ژورنال خودکار"), params(MATCH, dp(30)));
        mtPermissionStatus = text("در حال بررسی Notification Listener…", 12, muted, false);
        mt.addView(mtPermissionStatus, params(MATCH, WRAP));
        mt.addView(actionButton("فعال‌سازی / مدیریت دسترسی اعلان‌های MT5", () -> listener.onOpenMtNotificationAccess()), params(MATCH, dp(48)));
        autoJournal = new Switch(context);
        autoJournal.setText("ثبت خودکار معاملات از اعلان MT5");
        autoJournal.setTextColor(ink);
        autoJournal.setTextSize(13);
        autoJournal.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        autoJournal.setPadding(0, dp(8), 0, dp(8));
        mt.addView(autoJournal, params(MATCH, dp(56)));
        autoJournal.setOnCheckedChangeListener((button, checked) -> listener.onAutoJournalChanged(checked));
        mt.addView(text("ثبت خودکار به‌صورت پیش‌فرض خاموش است و فقط با روشن‌کردن آگاهانه این سوییچ فعال می‌شود. خاموش‌کردن آن، اعلان‌های قبلی را حذف نمی‌کند.", 11, muted, false), params(MATCH, WRAP));
        mtQueueStatus = text("اعلان‌های ذخیره‌شده: ۰ · هنوز اعلانی دریافت نشده", 12, muted, false);
        mt.addView(mtQueueStatus, params(MATCH, WRAP));
        clearQueueButton = actionButton("پاک‌سازی اعلان‌های ذخیره‌شده", () -> listener.onClearPendingQueue());
        clearQueueButton.setEnabled(false);
        clearQueueButton.setAlpha(.45f);
        mt.addView(clearQueueButton, params(MATCH, dp(48)));
        root.addView(mt, params(MATCH, WRAP));

        LinearLayout health = card(context);
        health.addView(heading("سلامت و خواب · Health Connect"), params(MATCH, dp(30)));
        healthStatus = text("در حال بررسی وضعیت Health Connect…", 12, muted, false);
        health.addView(healthStatus, params(MATCH, WRAP));
        health.addView(actionButton("مدیریت دسترسی خواندن خواب", () -> listener.onOpenHealthConnectSettings()), params(MATCH, dp(48)));
        healthAutoSync = new Switch(context);
        healthAutoSync.setText("همگام‌سازی خودکار هنگام بازشدن برنامه");
        healthAutoSync.setTextColor(ink);
        healthAutoSync.setTextSize(13);
        healthAutoSync.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        healthAutoSync.setPadding(0, dp(8), 0, dp(8));
        health.addView(healthAutoSync, params(MATCH, dp(56)));
        healthAutoSync.setOnCheckedChangeListener((button, checked) -> listener.onHealthAutoSyncChanged(checked));
        healthImport = actionButton("واردکردن خواب ۳۰ روز اخیر", () -> listener.onImportHealthSleep());
        health.addView(healthImport, params(MATCH, dp(48)));
        healthImportStatus = text("هنوز واردسازی خواب انجام نشده است.", 11, muted, false);
        health.addView(healthImportStatus, params(MATCH, WRAP));
        health.addView(text("فقط زمان شروع و پایان خواب خوانده می‌شود. کیفیت و یادداشت‌ها را خودت ثبت می‌کنی. اپ‌های سلامت باید داده را به Health Connect همگام کرده باشند.", 11, muted, false), params(MATCH, WRAP));
        root.addView(health, params(MATCH, WRAP));

        LinearLayout general = card(context);
        general.addView(heading("تنظیمات عمومی"), params(MATCH, dp(30)));
        general.addView(actionButton("مرور و ویرایش راه‌اندازی اولیه", () -> listener.onReviewOnboarding()), params(MATCH, dp(48)));
        general.addView(actionButton("تنظیمات بازار و مدیریت ریسک", () -> listener.onOpenTradingSettings()), params(MATCH, dp(48)));
        general.addView(actionButton("تنظیمات خواب و روتین", () -> listener.onOpenSleepSettings()), params(MATCH, dp(48)));
        general.addView(text("منطقه زمانی نسخه فعلی: Asia/Tehran · قابل تغییر در نسخه بعدی", 11, muted, false), params(MATCH, WRAP));
        root.addView(general, params(MATCH, WRAP));
    }

    public void updateState(boolean notificationsAllowed, boolean listenerAllowed, boolean autoJournalEnabled,
                            int queuedNotificationCount, long lastReceivedAt,
                            String healthState, boolean healthPermissionGranted, boolean healthAutoEnabled,
                            String healthImportSummary) {
        appNotificationStatus.setText(notificationsAllowed
                ? "مجوز اعلان‌های برنامه فعال است."
                : "مجوز اعلان‌های برنامه فعال نیست؛ برای یادآورها فعالش کن.");
        appNotificationStatus.setTextColor(notificationsAllowed ? accent : muted);

        mtPermissionStatus.setText("Notification Listener: " + (listenerAllowed ? "فعال" : "فعال نشده")
                + " · Auto Journal: " + (autoJournalEnabled ? "روشن" : "خاموش"));
        mtPermissionStatus.setTextColor(listenerAllowed ? accent : muted);
        String lastReceived = lastReceivedAt > 0
                ? DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(new Date(lastReceivedAt))
                : "هنوز اعلانی دریافت نشده";
        mtQueueStatus.setText("اعلان‌های ذخیره‌شده: " + queuedNotificationCount + " · آخرین دریافت: " + lastReceived);
        clearQueueButton.setEnabled(queuedNotificationCount > 0);
        clearQueueButton.setAlpha(queuedNotificationCount > 0 ? 1f : .45f);

        autoJournal.setOnCheckedChangeListener(null);
        autoJournal.setChecked(autoJournalEnabled);
        autoJournal.setOnCheckedChangeListener((button, checked) -> listener.onAutoJournalChanged(checked));

        healthStatus.setText(healthState == null ? "وضعیت Health Connect مشخص نیست." : healthState);
        healthStatus.setTextColor(healthPermissionGranted ? accent : muted);
        healthImportStatus.setText(healthImportSummary == null || healthImportSummary.isEmpty()
                ? "هنوز واردسازی خواب انجام نشده است." : healthImportSummary);
        healthAutoSync.setEnabled(healthPermissionGranted);
        healthAutoSync.setOnCheckedChangeListener(null);
        healthAutoSync.setChecked(healthAutoEnabled);
        healthAutoSync.setOnCheckedChangeListener((button, checked) -> listener.onHealthAutoSyncChanged(checked));
        healthImport.setEnabled(healthPermissionGranted);
        healthImport.setAlpha(healthPermissionGranted ? 1f : .45f);
    }

    private TextView heading(String value) {
        return text(value, 15, accent, true);
    }

    private LinearLayout card(Context context) {
        LinearLayout view = new LinearLayout(context);
        view.setOrientation(LinearLayout.VERTICAL);
        view.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        view.setPadding(dp(15), dp(12), dp(15), dp(12));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(surface);
        bg.setCornerRadius(dp(18));
        view.setBackground(bg);
        return view;
    }

    private Button actionButton(String label, Runnable action) {
        Button button = new Button(getContext());
        button.setText(label);
        button.setTextSize(12);
        button.setTextColor(ink);
        button.setAllCaps(false);
        button.setGravity(Gravity.CENTER);
        button.setBackground(round(Color.rgb(36, 55, 71), 12));
        button.setMinHeight(dp(44));
        button.setOnClickListener(v -> action.run());
        return button;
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
