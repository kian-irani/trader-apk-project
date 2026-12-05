package ir.trader.journal;

import android.Manifest;
import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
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
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class MainActivity extends Activity {
    private static final String HOST = "appassets.androidplatform.net";
    private static final int PICK = 1, SAVE = 2;
    private WebView web;
    private ValueCallback<Uri[]> picker;
    private String pendingSave;
    private TextView toolbarTitle;
    private final TextView[] navItems = new TextView[5];
    private int currentSection = 0;
    private static final int[] NAV_DESTINATIONS = {0, 7, 1, 2, 5};
    private static final String[] NAV_LABELS = {"⌂\nخانه", "▦\nبرنامه", "☷\nچک‌لیست", "↗\nترید", "▤\nگزارش"};

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(11, 20, 32));
        getWindow().setNavigationBarColor(Color.rgb(11, 20, 32));
        LinearLayout shell = new LinearLayout(this);
        shell.setOrientation(LinearLayout.VERTICAL);
        shell.setBackgroundColor(Color.rgb(11, 20, 32));
        LinearLayout appBar = new LinearLayout(this);
        appBar.setGravity(Gravity.CENTER_VERTICAL);
        appBar.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        appBar.setPadding(dp(20), dp(10), dp(20), dp(10));
        appBar.setBackgroundColor(Color.rgb(17, 30, 44));
        toolbarTitle = new TextView(this);
        toolbarTitle.setText("خانه");
        toolbarTitle.setTextColor(Color.rgb(231, 240, 247));
        toolbarTitle.setTextSize(18);
        toolbarTitle.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        toolbarTitle.setTextDirection(View.TEXT_DIRECTION_RTL);
        toolbarTitle.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        appBar.addView(toolbarTitle, new LinearLayout.LayoutParams(-1, -2));
        shell.addView(appBar, new LinearLayout.LayoutParams(-1, dp(58)));
        web = new WebView(this);
        shell.addView(web, new LinearLayout.LayoutParams(-1, 0, 1f));
        shell.addView(buildBottomNavigation(), new LinearLayout.LayoutParams(-1, dp(66)));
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
                            + "'html.native-android body{max-width:none!important;padding:10px 14px 18px!important;margin:0!important;}"
                            + "html.native-android .app-header,html.native-android #nav,html.native-android .app-footer{display:none!important;}"
                            + "html.native-android #subnav{top:0!important;margin:0 0 12px!important;z-index:3!important;}"
                            + "html.native-android section{scroll-margin-top:8px!important;}'"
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
        askNotifications();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (hasAccess()) NotificationListenerService.requestRebind(new ComponentName(this, MtListener.class));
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
        bar.setPadding(dp(8), dp(6), dp(8), dp(6));
        bar.setBackgroundColor(Color.rgb(17, 30, 44));
        for (int i = 0; i < NAV_LABELS.length; i++) {
            final int index = i;
            TextView item = new TextView(this);
            item.setText(NAV_LABELS[i]);
            item.setGravity(Gravity.CENTER);
            item.setTextSize(11);
            item.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
            item.setPadding(dp(4), dp(4), dp(4), dp(4));
            item.setClickable(true);
            item.setFocusable(true);
            item.setOnClickListener(v -> navigateToSection(NAV_DESTINATIONS[index]));
            navItems[i] = item;
            bar.addView(item, new LinearLayout.LayoutParams(0, -1, 1f));
        }
        updateNativeNavigation(0);
        return bar;
    }

    private int groupForSection(int section) {
        if (section == 0) return 0;
        if (section >= 7) return 1;
        if (section == 1) return 2;
        if (section >= 2 && section <= 4) return 3;
        return 4;
    }

    private String titleForSection(int section) {
        String[] titles = {"خانه", "چک‌لیست", "ژورنال معاملاتی", "قوانین ترید",
                "پوزیشن‌ها", "آمار عملکرد", "تحلیل پیشرفته", "برنامه روزانه", "عادت‌ها", "ورزش"};
        return section >= 0 && section < titles.length ? titles[section] : "دستیار زندگی و ترید";
    }

    private void updateNativeNavigation(int section) {
        currentSection = Math.max(0, Math.min(9, section));
        if (toolbarTitle != null) toolbarTitle.setText(titleForSection(currentSection));
        int selected = groupForSection(currentSection);
        for (int i = 0; i < navItems.length; i++) {
            TextView item = navItems[i];
            if (item == null) continue;
            boolean active = i == selected;
            item.setTextColor(active ? Color.rgb(7, 42, 43) : Color.rgb(145, 167, 186));
            item.setBackground(active ? rounded(Color.rgb(37, 198, 181), 13) : null);
        }
    }

    private void navigateToSection(int section) {
        updateNativeNavigation(section);
        if (web != null) web.evaluateJavascript(
                "if(window.TraderApp&&window.TraderApp.navigate)window.TraderApp.navigate(" + section + ")", null);
    }

    @Override
    public void onBackPressed() {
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
        public String pending() {
            return MtListener.prefs(MainActivity.this).getString("q", "[]");
        }

        @JavascriptInterface
        public boolean hasAccess() {
            return MainActivity.this.hasAccess();
        }

        @JavascriptInterface
        public void openAccess() {
            startActivity(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS));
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
