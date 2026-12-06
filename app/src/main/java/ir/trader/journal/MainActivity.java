package ir.trader.journal;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.ComponentName;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.service.notification.NotificationListenerService;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.view.Gravity;
import android.widget.FrameLayout;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import org.json.JSONObject;
import org.json.JSONArray;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class MainActivity extends Activity {
    private static final String HOST = "appassets.androidplatform.net";
    private static final int PICK = 1, SAVE = 2;
    private WebView web;
    private HealthConnectBridge healthConnectBridge;
    private NativeDashboard nativeDashboard;
    private NativePlannerDashboard nativePlannerDashboard;
    private NativeChecklistDashboard nativeChecklistDashboard;
    private NativeTradingDashboard nativeTradingDashboard;
    private NativeReportsDashboard nativeReportsDashboard;
    private NativeSettingsDashboard nativeSettingsDashboard;
    private String healthConnectStateText = "در حال بررسی Health Connect…";
    private String healthImportStatusText = "هنوز واردسازی خواب انجام نشده است.";
    private boolean healthConnectReadPermission;
    private boolean showingReportsDetails;
    private boolean showingTradingDetails;
    private boolean showingChecklistDetails;
    private boolean showingHomeDetails;
    private boolean showingPlannerDetails;
    private ValueCallback<Uri[]> picker;
    private String pendingSave;
    private volatile String pendingPlannerDone;
    private volatile String pendingChecklistItem;
    private volatile String pendingNativeTrade;
    private TextView toolbarTitle;
    private TextView settingsButton;
    private View appBarView;
    private View bottomNavigationView;
    private final TextView[] navLabels = new TextView[5];
    private final NavIcon[] navIcons = new NavIcon[5];
    private final LinearLayout[] navContainers = new LinearLayout[5];
    private int currentSection = 0;
    private static final int[] NAV_DESTINATIONS = {0, 7, 1, 2, 5};
    private static final String[] NAV_LABELS = {"⌂\nخانه", "▦\nبرنامه", "☷\nچک‌لیست", "↗\nترید", "▤\nگزارش"};

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        healthConnectBridge = new HealthConnectBridge(getApplicationContext());
        getWindow().setStatusBarColor(Color.rgb(11, 20, 32));
        getWindow().setNavigationBarColor(Color.rgb(11, 20, 32));
        getWindow().getDecorView().setSystemUiVisibility(0);
        LinearLayout shell = new LinearLayout(this);
        shell.setOrientation(LinearLayout.VERTICAL);
        shell.setBackgroundColor(Color.rgb(11, 20, 32));
        LinearLayout appBar = new LinearLayout(this);
        appBar.setGravity(Gravity.CENTER_VERTICAL);
        appBar.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        appBar.setPadding(dp(20), dp(10), dp(20), dp(10));
        appBar.setBackgroundColor(Color.rgb(17, 30, 44));
        appBar.setElevation(dp(3));
        appBarView = appBar;
        toolbarTitle = new TextView(this);
        toolbarTitle.setText("خانه");
        toolbarTitle.setTextColor(Color.rgb(231, 240, 247));
        toolbarTitle.setTextSize(18);
        toolbarTitle.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        toolbarTitle.setTextDirection(View.TEXT_DIRECTION_RTL);
        toolbarTitle.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        appBar.addView(toolbarTitle, new LinearLayout.LayoutParams(0, -2, 1f));
        settingsButton = new TextView(this);
        settingsButton.setText("⚙");
        settingsButton.setTextSize(23);
        settingsButton.setTextColor(Color.rgb(75, 226, 204));
        settingsButton.setGravity(Gravity.CENTER);
        settingsButton.setContentDescription("تنظیمات برنامه");
        settingsButton.setFocusable(true);
        settingsButton.setClickable(true);
        settingsButton.setBackground(new RippleDrawable(ColorStateList.valueOf(Color.argb(55, 55, 214, 190)), null, rounded(Color.WHITE, 12)));
        settingsButton.setOnClickListener(v -> navigateToSection(10));
        appBar.addView(settingsButton, new LinearLayout.LayoutParams(dp(44), dp(44)));
        shell.addView(appBar, new LinearLayout.LayoutParams(-1, dp(62)));
        FrameLayout content = new FrameLayout(this);
        web = new WebView(this);
        content.addView(web, new FrameLayout.LayoutParams(-1, -1));
        nativeDashboard = new NativeDashboard(this, () -> openHomeDetails());
        nativeDashboard.setVisibility(View.GONE);
        content.addView(nativeDashboard, new FrameLayout.LayoutParams(-1, -1));
        nativePlannerDashboard = new NativePlannerDashboard(this, () -> openPlannerDetails(),
                (taskKey, checked) -> updatePlannerDone(taskKey, checked));
        nativePlannerDashboard.setVisibility(View.GONE);
        content.addView(nativePlannerDashboard, new FrameLayout.LayoutParams(-1, -1));
        nativeChecklistDashboard = new NativeChecklistDashboard(this, () -> openChecklistDetails(),
                (groupId, itemIndex, checked) -> updateChecklistItem(groupId, itemIndex, checked));
        nativeChecklistDashboard.setVisibility(View.GONE);
        content.addView(nativeChecklistDashboard, new FrameLayout.LayoutParams(-1, -1));
        nativeTradingDashboard = new NativeTradingDashboard(this, () -> openTradingDetails(),
                () -> openNativeTradeDialog());
        nativeTradingDashboard.setVisibility(View.GONE);
        content.addView(nativeTradingDashboard, new FrameLayout.LayoutParams(-1, -1));
        nativeReportsDashboard = new NativeReportsDashboard(this, () -> openReportsDetails());
        nativeReportsDashboard.setVisibility(View.GONE);
        content.addView(nativeReportsDashboard, new FrameLayout.LayoutParams(-1, -1));
        nativeSettingsDashboard = new NativeSettingsDashboard(this, new NativeSettingsDashboard.Listener() {
            @Override public void onRequestAppNotifications() { manageAppNotifications(); }
            @Override public void onOpenMtNotificationAccess() { openNotificationAccessSettings(); }
            @Override public void onAutoJournalChanged(boolean enabled) {
                setAutoJournalEnabledNative(enabled);
                evaluateApp("window.TraderApp&&window.TraderApp.setMtAutoJournalEnabled(" + enabled + ")");
            }
            @Override public void onClearPendingQueue() { confirmClearPendingMtNotifications(); }
            @Override public void onOpenHealthConnectSettings() { openHealthConnectSettings(); }
            @Override public void onHealthAutoSyncChanged(boolean enabled) {
                setHealthAutoSyncEnabledNative(enabled);
                evaluateApp("window.TraderApp&&window.TraderApp.setHealthConnectAutoSync(" + enabled + ")");
            }
            @Override public void onImportHealthSleep() { importHealthSleep(); }
            @Override public void onReviewOnboarding() { openWelcomeWizard(); }
            @Override public void onOpenTradingSettings() { navigateToSection(3); }
            @Override public void onOpenSleepSettings() { openSleepSettings(); }
        });
        nativeSettingsDashboard.setVisibility(View.GONE);
        content.addView(nativeSettingsDashboard, new FrameLayout.LayoutParams(-1, -1));
        shell.addView(content, new LinearLayout.LayoutParams(-1, 0, 1f));
        bottomNavigationView = buildBottomNavigation();
        shell.addView(bottomNavigationView, new LinearLayout.LayoutParams(-1, dp(76)));
        setContentView(shell);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(false);
        s.setMediaPlaybackRequiresUserGesture(false);
        web.addJavascriptInterface(new Bridge(), "Native");
        web.setWebViewClient(new WebViewClient() {
            // the bundled files are served from a private https address, so storage works like a normal site
            @Override
            public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest r) {
                Uri u = r.getUrl();
                if (!HOST.equals(u.getHost())) return null;
                String name = u.getLastPathSegment() == null ? "index.html" : u.getLastPathSegment();
                String type = name.endsWith(".js") ? "text/javascript" : name.endsWith(".png") ? "image/png"
                        : name.endsWith(".html") ? "text/html" : "application/json";
                try {
                    return new WebResourceResponse(type, "utf-8", getAssets().open(name));
                } catch (Exception e) {
                    return new WebResourceResponse("text/plain", "utf-8", null);
                }
            }

            // other links open in the browser, never inside the app (it has the Native bridge)
            @Override
            public void onPageFinished(WebView v, String url) {
                super.onPageFinished(v, url);
                if (url != null && url.startsWith("https://" + HOST + "/")) {
                    String js = "(function(){document.documentElement.classList.add('native-android');"
                            + "var s=document.createElement('style');s.textContent="
                            + "'html.native-android body{max-width:none!important;padding:12px 14px 28px!important;margin:0!important;font-size:15px!important;}"
                            + "html.native-android .app-header,html.native-android #nav,html.native-android .app-footer{display:none!important;}"
                            + "html.native-android #subnav{position:sticky!important;top:0!important;margin:0 -2px 14px!important;padding:8px 2px!important;z-index:6!important;background:var(--bg)!important;border-bottom:1px solid var(--ln)!important;}"
                            + "html.native-android #subnav button{min-height:40px!important;padding:7px 14px!important;border-radius:999px!important;}"
                            + "html.native-android section{scroll-margin-top:12px!important;}"
                            + "html.native-android h2{font-size:16px!important;margin:20px 2px 10px!important;}"
                            + "html.native-android .box{border-radius:18px!important;padding:16px!important;}"
                            + "html.native-android .row{border-radius:14px!important;margin-bottom:8px!important;padding:11px 13px!important;}"
                            + "html.native-android button,html.native-android select,html.native-android input:not([type=checkbox]),html.native-android textarea{min-height:46px!important;}"
                            + "html.native-android #toast{top:8px!important;z-index:8!important;}"
                            + "html.native-android .wrap{border-radius:14px!important;overflow-x:auto!important;}'"
                            + ";document.head.appendChild(s);})();";
                    v.evaluateJavascript(js, null);
                    v.evaluateJavascript("if(window.TraderApp&&window.TraderApp.syncNative)window.TraderApp.syncNative()", null);
                }
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                if (HOST.equals(r.getUrl().getHost())) return false;
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, r.getUrl()));
                } catch (Exception ignored) { }
                return true;
            }
        });
        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> cb, FileChooserParams p) {
                if (picker != null) picker.onReceiveValue(null);
                picker = cb;
                try {
                    startActivityForResult(p.createIntent(), PICK);
                } catch (Exception e) {
                    picker = null;
                    return false;
                }
                return true;
            }
        });
        web.loadUrl("https://" + HOST + "/index.html");
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (hasAccess()) NotificationListenerService.requestRebind(new ComponentName(this, MtListener.class));
        if (web != null) web.postDelayed(() -> web.evaluateJavascript(
                "window.TraderApp&&window.TraderApp.refreshSettings&&window.TraderApp.refreshSettings()", null), 250);
        refreshNativeSettingsDashboard();
    }

    @Override
    protected void onDestroy() {
        if (healthConnectBridge != null) healthConnectBridge.close();
        super.onDestroy();
    }



    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private GradientDrawable rounded(int color, int radiusDp) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(dp(radiusDp));
        return shape;
    }

    private LinearLayout buildBottomNavigation() {
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER);
        bar.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        bar.setPadding(dp(8), dp(7), dp(8), dp(7));
        bar.setBackgroundColor(Color.rgb(17, 30, 44));
        bar.setElevation(dp(8));
        for (int i = 0; i < NAV_DESTINATIONS.length; i++) {
            final int index = i;
            LinearLayout item = new LinearLayout(this);
            item.setOrientation(LinearLayout.VERTICAL);
            item.setGravity(Gravity.CENTER);
            item.setPadding(dp(3), dp(3), dp(3), dp(3));
            item.setClickable(true);
            item.setFocusable(true);
            item.setContentDescription(NAV_LABELS[i].replace("\n", " "));
            GradientDrawable mask = rounded(Color.WHITE, 14);
            item.setBackground(new RippleDrawable(
                    ColorStateList.valueOf(Color.argb(42, 55, 214, 190)), null, mask));
            item.setOnClickListener(v -> navigateToSection(NAV_DESTINATIONS[index]));

            NavIcon icon = new NavIcon(i);
            item.addView(icon, new LinearLayout.LayoutParams(dp(25), dp(25)));
            TextView label = new TextView(this);
            label.setText(NAV_LABELS[i].substring(NAV_LABELS[i].indexOf('\n') + 1));
            label.setTextSize(10);
            label.setGravity(Gravity.CENTER);
            label.setSingleLine(true);
            label.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
            LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, dp(18));
            labelParams.topMargin = dp(2);
            item.addView(label, labelParams);

            navContainers[i] = item;
            navIcons[i] = icon;
            navLabels[i] = label;
            bar.addView(item, new LinearLayout.LayoutParams(0,
                    LinearLayout.LayoutParams.MATCH_PARENT, 1f));
        }
        updateNativeNavigation(0);
        return bar;
    }

    private final class NavIcon extends View {
        private final int kind;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private boolean active;

        NavIcon(int kind) {
            super(MainActivity.this);
            this.kind = kind;
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dp(1.9f));
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
        }

        void setActive(boolean value) {
            if (active != value) {
                active = value;
                invalidate();
            }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            paint.setColor(active ? Color.rgb(55, 214, 190) : Color.rgb(145, 167, 186));
            float cx = getWidth() / 2f, cy = getHeight() / 2f;
            float u = dp(1f);
            canvas.save();
            canvas.translate(cx - 11 * u, cy - 11 * u);
            switch (kind) {
                case 0: { // Home
                    Path roof = new Path();
                    roof.moveTo(2*u, 10*u); roof.lineTo(11*u, 2*u); roof.lineTo(20*u, 10*u);
                    canvas.drawPath(roof, paint);
                    canvas.drawRoundRect(5*u, 9*u, 17*u, 20*u, 2*u, 2*u, paint);
                    canvas.drawLine(10*u, 20*u, 10*u, 14*u, paint);
                    break;
                }
                case 1: { // Planner
                    canvas.drawRoundRect(2*u, 4*u, 20*u, 20*u, 2*u, 2*u, paint);
                    canvas.drawLine(2*u, 9*u, 20*u, 9*u, paint);
                    canvas.drawLine(7*u, 2*u, 7*u, 6*u, paint);
                    canvas.drawLine(15*u, 2*u, 15*u, 6*u, paint);
                    canvas.drawLine(6*u, 13*u, 9*u, 13*u, paint);
                    canvas.drawLine(13*u, 13*u, 16*u, 13*u, paint);
                    break;
                }
                case 2: { // Checklist
                    for (int k = 0; k < 3; k++) {
                        float y = (5 + k*7) * u;
                        canvas.drawRoundRect(2*u, y-2*u, 6*u, y+2*u, 1*u, 1*u, paint);
                        canvas.drawLine(10*u, y, 20*u, y, paint);
                    }
                    break;
                }
                case 3: { // Trading
                    canvas.drawLine(3*u, 19*u, 3*u, 4*u, paint);
                    canvas.drawLine(10*u, 19*u, 10*u, 2*u, paint);
                    canvas.drawLine(17*u, 19*u, 17*u, 7*u, paint);
                    canvas.drawLine(1*u, 19*u, 21*u, 19*u, paint);
                    canvas.drawLine(1*u, 8*u, 5*u, 5*u, paint);
                    canvas.drawLine(5*u, 5*u, 8*u, 8*u, paint);
                    canvas.drawLine(8*u, 8*u, 13*u, 3*u, paint);
                    canvas.drawLine(13*u, 3*u, 18*u, 6*u, paint);
                    break;
                }
                default: { // Reports
                    canvas.drawLine(2*u, 20*u, 20*u, 20*u, paint);
                    canvas.drawRoundRect(3*u, 12*u, 7*u, 19*u, 1*u, 1*u, paint);
                    canvas.drawRoundRect(9*u, 7*u, 13*u, 19*u, 1*u, 1*u, paint);
                    canvas.drawRoundRect(15*u, 3*u, 19*u, 19*u, 1*u, 1*u, paint);
                    break;
                }
            }
            canvas.restore();
        }
    }

    private int groupForSection(int section) {
        if (section == 10) return -1;
        if (section == 0) return 0;
        if (section >= 7) return 1;
        if (section == 1) return 2;
        if (section >= 2 && section <= 4) return 3;
        return 4;
    }

    private String titleForSection(int section) {
        String[] titles = {"خانه", "چک‌لیست", "ژورنال معاملاتی", "قوانین ترید",
                "پوزیشن‌ها", "آمار عملکرد", "تحلیل پیشرفته", "برنامه روزانه", "عادت‌ها", "ورزش", "تنظیمات"};
        return section >= 0 && section < titles.length ? titles[section] : "دستیار زندگی و ترید";
    }

    private void updateNativeNavigation(int section) {
        currentSection = Math.max(0, Math.min(10, section));
        if (toolbarTitle != null) toolbarTitle.setText(titleForSection(currentSection));
        int selected = groupForSection(currentSection);
        for (int i = 0; i < navContainers.length; i++) {
            if (navContainers[i] == null) continue;
            boolean active = i == selected;
            navLabels[i].setTextColor(active ? Color.rgb(75, 226, 204) : Color.rgb(145, 167, 186));
            navIcons[i].setActive(active);
            navContainers[i].setBackground(new RippleDrawable(
                    ColorStateList.valueOf(Color.argb(55, 55, 214, 190)),
                    active ? rounded(Color.rgb(27, 65, 68), 14) : null,
                    rounded(Color.WHITE, 14)));
            navContainers[i].setSelected(active);
        }
        boolean showNativeHome = currentSection == 0 && !showingHomeDetails;
        boolean showNativePlanner = currentSection == 7 && !showingPlannerDetails;
        boolean showNativeChecklist = currentSection == 1 && !showingChecklistDetails;
        boolean showNativeTrading = currentSection == 2 && !showingTradingDetails;
        boolean showNativeReports = currentSection == 5 && !showingReportsDetails;
        boolean showNativeSettings = currentSection == 10;
        if (nativeDashboard != null) nativeDashboard.setVisibility(showNativeHome ? View.VISIBLE : View.GONE);
        if (nativePlannerDashboard != null) nativePlannerDashboard.setVisibility(showNativePlanner ? View.VISIBLE : View.GONE);
        if (nativeChecklistDashboard != null) nativeChecklistDashboard.setVisibility(showNativeChecklist ? View.VISIBLE : View.GONE);
        if (nativeTradingDashboard != null) nativeTradingDashboard.setVisibility(showNativeTrading ? View.VISIBLE : View.GONE);
        if (nativeReportsDashboard != null) nativeReportsDashboard.setVisibility(showNativeReports ? View.VISIBLE : View.GONE);
        if (nativeSettingsDashboard != null) nativeSettingsDashboard.setVisibility(showNativeSettings ? View.VISIBLE : View.GONE);
        if (web != null) web.setVisibility(showNativeHome || showNativePlanner || showNativeChecklist || showNativeTrading || showNativeReports || showNativeSettings ? View.GONE : View.VISIBLE);
        refreshNativeSettingsDashboard();
    }

    private void updatePlannerDone(String taskKey, boolean checked) {
        if (web == null || taskKey == null || taskKey.trim().isEmpty() || taskKey.length() > 160) return;
        try {
            JSONObject pending = new JSONObject();
            pending.put("key", taskKey);
            pending.put("checked", checked);
            pendingPlannerDone = pending.toString();
        } catch (Exception e) {
            if (nativePlannerDashboard != null) nativePlannerDashboard.setDoneState(taskKey, !checked);
            return;
        }
        web.evaluateJavascript("window.TraderApp&&typeof window.TraderApp.applyNativePlannerDone==='function'?window.TraderApp.applyNativePlannerDone():false;", result -> {
            pendingPlannerDone = null;
            if (!"true".equals(result)) {
                if (nativePlannerDashboard != null) nativePlannerDashboard.setDoneState(taskKey, !checked);
                Toast.makeText(this, "وضعیت فعالیت ذخیره نشد.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void openPlannerDetails() {
        showingPlannerDetails = true;
        updateNativeNavigation(7);
        if (web != null) web.evaluateJavascript(
                "if(window.TraderApp)window.TraderApp.navigate(7);var p=document.querySelector('#s7');if(p)p.scrollIntoView({behavior:'smooth',block:'start'});", null);
    }

    private void openReportsDetails() {
        showingReportsDetails = true;
        updateNativeNavigation(5);
        if (web != null) web.evaluateJavascript(
                "if(window.TraderApp)window.TraderApp.navigate(5);var p=document.querySelector('#s5');if(p)p.scrollIntoView({behavior:'smooth',block:'start'});", null);
    }

    private void openNativeTradeDialog() {
        new NativeTradeEntryDialog(this,
                (payload, callback) -> saveNativeTrade(payload, callback)).show();
    }

    private void saveNativeTrade(JSONObject payload, NativeTradeEntryDialog.SaveCallback callback) {
        if (web == null || payload == null) {
            callback.onResult(false);
            return;
        }
        pendingNativeTrade = payload.toString();
        web.evaluateJavascript("window.TraderApp&&typeof window.TraderApp.applyNativeTrade==='function'?window.TraderApp.applyNativeTrade():false;", result -> {
            pendingNativeTrade = null;
            boolean saved = "true".equals(result);
            if (saved) web.evaluateJavascript("if(window.TraderApp){window.TraderApp.navigate(2);}", null);
            callback.onResult(saved);
        });
    }

    private void openTradingDetails() {
        showingTradingDetails = true;
        updateNativeNavigation(2);
        if (web != null) web.evaluateJavascript(
                "if(window.TraderApp)window.TraderApp.navigate(2);var p=document.querySelector('#s2');if(p)p.scrollIntoView({behavior:'smooth',block:'start'});", null);
    }

    private void updateChecklistItem(String groupId, int itemIndex, boolean checked) {
        if (web == null || groupId == null || !groupId.matches("c[0-5]")
                || itemIndex < 0 || itemIndex >= 30) return;
        try {
            JSONObject pending = new JSONObject();
            pending.put("groupId", groupId);
            pending.put("index", itemIndex);
            pending.put("checked", checked);
            pendingChecklistItem = pending.toString();
        } catch (Exception e) {
            if (nativeChecklistDashboard != null) nativeChecklistDashboard.setItemChecked(groupId, itemIndex, !checked);
            return;
        }
        web.evaluateJavascript("window.TraderApp&&typeof window.TraderApp.applyNativeChecklistItem==='function'?window.TraderApp.applyNativeChecklistItem():false;", result -> {
            pendingChecklistItem = null;
            if (!"true".equals(result)) {
                if (nativeChecklistDashboard != null) nativeChecklistDashboard.setItemChecked(groupId, itemIndex, !checked);
                Toast.makeText(this, "تغییر چک‌لیست ذخیره نشد.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void openChecklistDetails() {
        showingChecklistDetails = true;
        updateNativeNavigation(1);
        if (web != null) web.evaluateJavascript(
                "if(window.TraderApp)window.TraderApp.navigate(1);var p=document.querySelector('#s1');if(p)p.scrollIntoView({behavior:'smooth',block:'start'});", null);
    }

    private void openHomeDetails() {
        showingHomeDetails = true;
        updateNativeNavigation(0);
        if (web != null) web.evaluateJavascript(
                "var p=document.querySelector('.sleep-panel');if(p)p.scrollIntoView({behavior:'smooth',block:'start'});", null);
    }

    private void navigateToSection(int section) {
        showingHomeDetails = false;
        showingPlannerDetails = false;
        showingChecklistDetails = false;
        showingTradingDetails = false;
        showingReportsDetails = false;
        if (section == 10) refreshNativeSettingsDashboard();
        updateNativeNavigation(section);
        if (web != null) web.evaluateJavascript(
                "if(window.TraderApp&&window.TraderApp.navigate)window.TraderApp.navigate(" + section + ")", null);
    }

    @Override
    public void onBackPressed() {
        if (currentSection == 10) {
            navigateToSection(0);
            return;
        }
        if (currentSection == 5 && showingReportsDetails) {
            showingReportsDetails = false;
            updateNativeNavigation(5);
            return;
        }
        if (currentSection == 2 && showingTradingDetails) {
            showingTradingDetails = false;
            updateNativeNavigation(2);
            return;
        }
        if (currentSection == 1 && showingChecklistDetails) {
            showingChecklistDetails = false;
            updateNativeNavigation(1);
            return;
        }
        if (currentSection == 7 && showingPlannerDetails) {
            showingPlannerDetails = false;
            updateNativeNavigation(7);
            return;
        }
        if (currentSection == 0 && showingHomeDetails) {
            showingHomeDetails = false;
            updateNativeNavigation(0);
            return;
        }
        int root = NAV_DESTINATIONS[groupForSection(currentSection)];
        if (currentSection != root) navigateToSection(root);
        else if (currentSection != 0) navigateToSection(0);
        else super.onBackPressed();
    }

    @Override
    protected void onActivityResult(int req, int result, Intent data) {
        if (req == PICK && picker != null) {
            picker.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(result, data));
            picker = null;
        }
        if (req == SAVE && result == RESULT_OK && data != null && pendingSave != null) {
            try (OutputStream out = getContentResolver().openOutputStream(data.getData())) {
                out.write(pendingSave.getBytes(StandardCharsets.UTF_8));
                Toast.makeText(this, "فایل ذخیره شد", Toast.LENGTH_SHORT).show();
            } catch (Exception e) {
                Toast.makeText(this, "ذخیره ناموفق بود", Toast.LENGTH_LONG).show();
            }
            pendingSave = null;
        }
    }

    private void setHealthImportStatusNative(String status) {
        healthImportStatusText = status == null ? "" : status.trim();
        refreshNativeSettingsDashboard();
    }

    private void sendHealthConnectStatus(String status, String message) {
        healthConnectStateText = message == null ? status : message;
        if ("error".equals(status) || "permission_required".equals(status)
                || "unavailable".equals(status) || "provider_update_required".equals(status)) {
            healthImportStatusText = healthConnectStateText;
        }
        if ("granted".equals(status)) {
            healthConnectReadPermission = true;
        } else if ("permission_required".equals(status) || "unavailable".equals(status)
                || "provider_update_required".equals(status)) {
            healthConnectReadPermission = false;
        }
        refreshNativeSettingsDashboard();
        if (web == null) return;
        String script = "window.TraderApp&&window.TraderApp.setHealthConnectStatus("
                + JSONObject.quote(status) + "," + JSONObject.quote(message) + ")";
        web.post(() -> web.evaluateJavascript(script, null));
    }

    private void setAutoJournalEnabledNative(boolean enabled) {
        MtListener.prefs(this).edit()
                .putBoolean(AutoJournalSettings.CONSENT_KEY, true)
                .putBoolean("auto_journal", enabled)
                .apply();
        refreshNativeSettingsDashboard();
    }

    private void confirmClearPendingMtNotifications() {
        android.content.SharedPreferences prefs = MtListener.prefs(this);
        JSONArray queue;
        try { queue = new JSONArray(prefs.getString("q", "[]")); }
        catch (Exception ignored) { queue = new JSONArray(); }
        final int count = queue.length();
        if (count == 0) {
            Toast.makeText(this, "صف اعلان ذخیره‌شده خالی است.", Toast.LENGTH_SHORT).show();
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle("پاک‌سازی اعلان‌های ذخیره‌شده؟")
                .setMessage("تعداد " + count + " اعلان ذخیره شده است. این کار آن‌ها را از صف دریافت حذف می‌کند و قابل بازگشت نیست. فقط در صورتی ادامه بده که رویدادهای لازم را بررسی یا ثبت کرده‌ای.")
                .setNegativeButton("انصراف", null)
                .setPositiveButton("پاک‌سازی", (dialog, which) -> {
                    if (!AutoJournalSettings.shouldClearQueue(true)) return;
                    MtListener.prefs(this).edit().putString("q", "[]").apply();
                    refreshNativeSettingsDashboard();
                    Toast.makeText(this, "اعلان‌های ذخیره‌شده پاک شدند.", Toast.LENGTH_SHORT).show();
                })
                .show();
    }

    private void setHealthAutoSyncEnabledNative(boolean enabled) {
        MtListener.prefs(this).edit().putBoolean("health_auto_sync", enabled).apply();
        refreshNativeSettingsDashboard();
    }

    private void refreshNativeSettingsDashboard() {
        if (nativeSettingsDashboard == null) return;
        boolean notificationsAllowed = Build.VERSION.SDK_INT < 33
                || checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED;
        android.content.SharedPreferences prefs = MtListener.prefs(this);
        boolean autoJournal = AutoJournalSettings.isEnabled(prefs::getBoolean);
        boolean healthAutoSync = prefs.getBoolean("health_auto_sync", false);
        JSONArray queue;
        try { queue = new JSONArray(prefs.getString("q", "[]")); }
        catch (Exception ignored) { queue = new JSONArray(); }
        long lastReceivedAt = 0L;
        for (int i = 0; i < queue.length(); i++) {
            JSONObject item = queue.optJSONObject(i);
            if (item != null) lastReceivedAt = Math.max(lastReceivedAt, item.optLong("time", 0L));
        }
        nativeSettingsDashboard.updateState(notificationsAllowed, hasAccess(), autoJournal,
                queue.length(), lastReceivedAt, healthConnectStateText, healthConnectReadPermission, healthAutoSync,
                healthImportStatusText);
    }

    private void evaluateApp(String script) {
        if (web != null) web.post(() -> web.evaluateJavascript(script, null));
    }

    private void openWelcomeWizard() {
        showingHomeDetails = true;
        navigateToSection(0);
        if (web != null) web.postDelayed(() -> evaluateApp("window.TraderApp&&window.TraderApp.openWelcomeFlow()"), 250);
    }

    private void openSleepSettings() {
        // Reveal the editable WebView details explicitly. navigateToSection(0)
        // resets showingHomeDetails and would leave the sleep form hidden behind
        // the native Home dashboard.
        showingHomeDetails = true;
        updateNativeNavigation(0);
        if (web != null) web.postDelayed(() -> evaluateApp(
                "if(window.TraderApp&&window.TraderApp.navigate)window.TraderApp.navigate(0);"
                        + "var p=document.querySelector('.sleep-panel');"
                        + "if(p)p.scrollIntoView({behavior:'smooth',block:'start'});"), 250);
    }

    private void refreshHealthConnectStatus() {
        if (healthConnectBridge == null) return;
        String availability = healthConnectBridge.availabilityStatus();
        if (!"available".equals(availability)) {
            if ("provider_update_required".equals(availability)) {
                sendHealthConnectStatus(availability, "برای استفاده از اطلاعات خواب باید Health Connect را نصب یا به‌روزرسانی کنی.");
            } else {
                sendHealthConnectStatus("unavailable", "Health Connect در این دستگاه در دسترس نیست؛ ثبت دستی خواب همچنان فعال است.");
            }
            return;
        }
        healthConnectBridge.hasSleepPermission(
                granted -> sendHealthConnectStatus(granted ? "granted" : "permission_required",
                        granted ? "اجازه خواندن خواب فعال است. فقط با زدن دکمه، ۳۰ روز اخیر وارد می‌شود."
                                : "برای خواندن خواب، دسترسی READ_SLEEP را در Health Connect انتخاب کن."),
                error -> sendHealthConnectStatus("error", "بررسی مجوز خواب ناموفق بود. دوباره تلاش کن."));
    }

    private void manageAppNotifications() {
        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            askNotifications();
            return;
        }
        try {
            Intent intent = new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS);
            intent.putExtra(Settings.EXTRA_APP_PACKAGE, getPackageName());
            startActivity(intent);
        } catch (Exception error) {
            try {
                startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.parse("package:" + getPackageName())));
            } catch (Exception ignored) {
                Toast.makeText(this, "بازکردن تنظیمات اعلان‌های برنامه ممکن نشد.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void openNotificationAccessSettings() {
        try {
            startActivity(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS));
        } catch (Exception error) {
            Toast.makeText(this, "بازکردن تنظیمات دسترسی اعلان‌ها ممکن نشد.", Toast.LENGTH_SHORT).show();
        }
    }

    private void openHealthConnectSettings() {
        Intent intent;
        if (Build.VERSION.SDK_INT >= 34) {
            intent = new Intent("android.health.connect.action.SHOW_HEALTH_PERMISSIONS");
            intent.putExtra(Intent.EXTRA_PACKAGE_NAME, getPackageName());
        } else {
            intent = new Intent("androidx.health.ACTION_HEALTH_CONNECT_SETTINGS");
        }
        try {
            startActivity(intent);
        } catch (Exception error) {
            try {
                startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.parse("package:" + getPackageName())));
            } catch (Exception ignored) {
                sendHealthConnectStatus("unavailable", "بازکردن تنظیمات Health Connect ممکن نشد.");
            }
        }
    }

    private void importHealthSleep() {
        if (healthConnectBridge == null) return;
        setHealthImportStatusNative("در حال خواندن اطلاعات خواب از Health Connect…");
        if (!"available".equals(healthConnectBridge.availabilityStatus())) {
            refreshHealthConnectStatus();
            return;
        }
        healthConnectBridge.hasSleepPermission(granted -> {
            if (!granted) {
                sendHealthConnectStatus("permission_required", "ابتدا دسترسی READ_SLEEP را در Health Connect فعال کن.");
                return;
            }
            long end = System.currentTimeMillis();
            long start = end - 30L * 24L * 60L * 60L * 1000L;
            healthConnectBridge.readSleepSessions(start, end, sessions -> {
                JSONArray rows = new JSONArray();
                try {
                    for (HealthConnectBridge.SleepSession session : sessions) {
                        JSONObject row = new JSONObject();
                        row.put("sourceId", session.getSourceId());
                        row.put("sourcePackage", session.getSourcePackage());
                        row.put("startEpochMs", session.getStartEpochMs());
                        row.put("endEpochMs", session.getEndEpochMs());
                        if (session.getStartOffsetSeconds() != null) row.put("startOffsetSeconds", session.getStartOffsetSeconds());
                        if (session.getEndOffsetSeconds() != null) row.put("endOffsetSeconds", session.getEndOffsetSeconds());
                        rows.put(row);
                    }
                } catch (Exception serializationFailure) {
                    sendHealthConnectStatus("error", "تبدیل داده‌های خواب ناموفق بود؛ دوباره تلاش کن.");
                    return;
                }
                if (web != null) {
                    String script = "window.TraderApp&&window.TraderApp.importHealthSleep("
                            + JSONObject.quote(rows.toString()) + ")";
                    web.post(() -> web.evaluateJavascript(script, null));
                } else {
                    sendHealthConnectStatus("error", "صفحه برنامه برای دریافت اطلاعات خواب آماده نیست؛ دوباره تلاش کن.");
                }
            }, error -> {
                if ("permission_required".equals(error)) {
                    sendHealthConnectStatus("permission_required", "دسترسی خواب در Health Connect هنگام خواندن لغو شد؛ دوباره مجوز را فعال کن.");
                } else {
                    sendHealthConnectStatus("error", "خواندن اطلاعات خواب ناموفق بود. دوباره تلاش کن.");
                }
            });
        }, error -> sendHealthConnectStatus("error", "بررسی مجوز خواب ناموفق بود. دوباره تلاش کن."));
    }

    private boolean hasAccess() {
        String on = Settings.Secure.getString(getContentResolver(), "enabled_notification_listeners");
        return on != null && on.contains(new ComponentName(this, MtListener.class).flattenToString());
    }

    private void askNotifications() {
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 3);
        }
    }

    private class Bridge {
        @JavascriptInterface
        public void sectionChanged(int section) {
            runOnUiThread(() -> updateNativeNavigation(section));
        }

        @JavascriptInterface
        public void dashboard(String json) {
            if (json == null || json.length() > 4096) return;
            runOnUiThread(() -> {
                if (nativeDashboard != null) nativeDashboard.update(json);
            });
        }

        @JavascriptInterface
        public void planner(String json) {
            if (json == null || json.length() > 16384) return;
            runOnUiThread(() -> {
                if (nativePlannerDashboard != null) nativePlannerDashboard.update(json);
            });
        }

        @JavascriptInterface
        public void reports(String json) {
            if (json == null || json.length() > 16384) return;
            runOnUiThread(() -> {
                if (nativeReportsDashboard != null) nativeReportsDashboard.update(json);
            });
        }

        @JavascriptInterface
        public void trading(String json) {
            if (json == null || json.length() > 16384) return;
            runOnUiThread(() -> {
                if (nativeTradingDashboard != null) nativeTradingDashboard.update(json);
            });
        }

        @JavascriptInterface
        public void checklist(String json) {
            if (json == null || json.length() > 16384) return;
            runOnUiThread(() -> {
                if (nativeChecklistDashboard != null) nativeChecklistDashboard.update(json);
            });
        }

        @JavascriptInterface
        public String consumePlannerDone() {
            String value = pendingPlannerDone;
            pendingPlannerDone = null;
            return value == null ? "" : value;
        }

        @JavascriptInterface
        public String consumeChecklistItem() {
            String value = pendingChecklistItem;
            pendingChecklistItem = null;
            return value == null ? "" : value;
        }

        @JavascriptInterface
        public String consumeNativeTrade() {
            String value = pendingNativeTrade;
            pendingNativeTrade = null;
            return value == null ? "" : value;
        }

        @JavascriptInterface
        public String pending() {
            return MtListener.prefs(MainActivity.this).getString("q", "[]");
        }

        @JavascriptInterface
        public boolean hasAccess() {
            return MainActivity.this.hasAccess();
        }

        @JavascriptInterface
        public boolean notificationsAllowed() {
            return Build.VERSION.SDK_INT < 33 || checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED;
        }

        @JavascriptInterface
        public void setAutoJournalEnabled(boolean enabled) {
            setAutoJournalEnabledNative(enabled);
        }

        @JavascriptInterface
        public boolean isAutoJournalEnabled() {
            android.content.SharedPreferences prefs = MtListener.prefs(MainActivity.this);
            return AutoJournalSettings.isEnabled(prefs::getBoolean);
        }

        @JavascriptInterface
        public void setHealthAutoSyncEnabled(boolean enabled) {
            setHealthAutoSyncEnabledNative(enabled);
        }

        @JavascriptInterface
        public boolean isHealthAutoSyncEnabled() {
            return MtListener.prefs(MainActivity.this).getBoolean("health_auto_sync", false);
        }

        @JavascriptInterface
        public void setOnboardingVisible(boolean visible) {
            runOnUiThread(() -> {
                if (visible) {
                    showingHomeDetails = true;
                    updateNativeNavigation(currentSection);
                }
                if (appBarView != null) appBarView.setVisibility(visible ? View.GONE : View.VISIBLE);
                if (bottomNavigationView != null) bottomNavigationView.setVisibility(visible ? View.GONE : View.VISIBLE);
            });
        }

        @JavascriptInterface
        public void finishOnboarding() {
            runOnUiThread(() -> {
                if (appBarView != null) appBarView.setVisibility(View.VISIBLE);
                if (bottomNavigationView != null) bottomNavigationView.setVisibility(View.VISIBLE);
                showingHomeDetails = false;
                if (currentSection == 0) updateNativeNavigation(0);
            });
        }

        @JavascriptInterface
        public void refreshHealthConnectStatus() {
            runOnUiThread(() -> MainActivity.this.refreshHealthConnectStatus());
        }

        @JavascriptInterface
        public void openHealthConnectSettings() {
            runOnUiThread(() -> MainActivity.this.openHealthConnectSettings());
        }

        @JavascriptInterface
        public void importHealthSleep() {
            runOnUiThread(() -> MainActivity.this.importHealthSleep());
        }

        @JavascriptInterface
        public void setHealthImportStatus(String status) {
            if (status == null || status.length() > 500) return;
            runOnUiThread(() -> setHealthImportStatusNative(status));
        }

        @JavascriptInterface
        public void openAccess() {
            runOnUiThread(() -> MainActivity.this.openNotificationAccessSettings());
        }

        @JavascriptInterface
        public void askNotify() {
            runOnUiThread(() -> askNotifications());
        }

        @JavascriptInterface
        public void notify(String text) {
            Notes.show(MainActivity.this, "ژورنال تریدر", text);
        }

        @JavascriptInterface
        public void setAlarms(String json) {
            try {
                MtListener.prefs(MainActivity.this).edit().putString("al", json).apply();
                Alarms.schedule(MainActivity.this, System.currentTimeMillis());
            } catch (Exception ignored) { }
        }

        @JavascriptInterface
        public void testAlarm() {
            Alarms.test(MainActivity.this);
        }

        @JavascriptInterface
        public void saveFile(String name, String type, String text) {
            runOnUiThread(() -> {
                pendingSave = text;
                startActivityForResult(new Intent(Intent.ACTION_CREATE_DOCUMENT)
                        .addCategory(Intent.CATEGORY_OPENABLE).setType(type).putExtra(Intent.EXTRA_TITLE, name), SAVE);
            });
        }
    }
}
